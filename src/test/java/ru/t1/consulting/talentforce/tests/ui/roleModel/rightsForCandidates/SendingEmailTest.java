package ru.t1.consulting.talentforce.tests.ui.roleModel.rightsForCandidates;

import io.qameta.allure.AllureId;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.TmsLink;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import ru.t1.consulting.talentforce.api.schema.role.request.EditRoleRequestModel;
import ru.t1.consulting.talentforce.api.schema.rolesPermissions.CommonRolePermission;
import ru.t1.consulting.talentforce.api.service.administration.Role;
import ru.t1.consulting.talentforce.db.model.CandidateModel;
import ru.t1.consulting.talentforce.db.model.UserModel;
import ru.t1.consulting.talentforce.pages.candidates.CandidateViewPage;
import ru.t1.consulting.talentforce.tests.BaseTest;
import ru.t1.consulting.talentforce.utils.annotation.Priority;
import ru.t1.consulting.talentforce.utils.annotation.PriorityLevel;
import ru.t1.consulting.talentforce.utils.annotation.Ui;

import static io.qameta.allure.Allure.step;
import static ru.t1.consulting.talentforce.steps.LoginSteps.openPage;

@Ui
@TmsLink("HRCRM-9473")
@Priority(PriorityLevel.MEDIUM)
@Epic("Ролевая модель")
@Feature("Права для кандидатов")
@DisplayName("Отправить письмо")
public class SendingEmailTest extends BaseTest {

    private UserModel admin;
    private UserModel user;
    private String roleId;
    private CandidateModel candidate;

    @BeforeEach
    public void preparedTD() {
        admin = userManager.createAdmin();
        roleId = userManager.createRole("Send Email");
        new Role(admin).editRole(roleId);
        user = userManager.createUser(roleId);
        userManager.configureOutboundEmail(user);
        candidate = candidateManager.createCandidate();
    }

    @AfterEach
    public void deleteTD() {
        userManager.deleteRole(roleId);
        userManager.deleteUser(admin);
        userManager.deleteUser(user);
        candidateManager.deleteCandidate(candidate);
    }

    @Test
    @AllureId("1085")
    @DisplayName("ТК1. Проверка доступа к отправке письма")
    public void accessToSendingEmail() {
        openPage(user, CandidateViewPage.class, candidate.getId())
                .checkSendEmail(true)
                .clickSendEmail()
                .checkVisible(true);
    }

    @Test
    @AllureId("1253")
    @DisplayName("ТК2. Проверка отсутствия доступа к отправке письма")
    public void absenceOfAccessToSendingEmail() {
        step("Заблокировать доступ к отправке письма", () -> {
            EditRoleRequestModel recruiter = EditRoleRequestModel.builder()
                    .record(roleId)
                    .returnRecord(roleId)
                    .hrpacCandidatesSendMail(CommonRolePermission.NOT.getValue())
                    .build();
            new Role(admin).editRole(roleId, recruiter);
        });
        openPage(user, CandidateViewPage.class, candidate.getId())
                .checkSendEmail(false);
    }
}
