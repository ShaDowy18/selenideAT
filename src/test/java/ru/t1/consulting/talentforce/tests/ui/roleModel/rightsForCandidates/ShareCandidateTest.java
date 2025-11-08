package ru.t1.consulting.talentforce.tests.ui.roleModel.rightsForCandidates;

import io.qameta.allure.AllureId;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.TmsLink;
import org.junit.jupiter.api.*;
import ru.t1.consulting.talentforce.api.schema.role.request.EditRoleRequestModel;
import ru.t1.consulting.talentforce.api.schema.rolesPermissions.CommonRolePermission;
import ru.t1.consulting.talentforce.api.service.administration.Role;
import ru.t1.consulting.talentforce.db.model.CandidateModel;
import ru.t1.consulting.talentforce.db.model.UserModel;
import ru.t1.consulting.talentforce.pages.candidates.CandidateViewPage;
import ru.t1.consulting.talentforce.pages.elements.modalwindows.ModalWindow;
import ru.t1.consulting.talentforce.tests.BaseTest;
import ru.t1.consulting.talentforce.utils.annotation.Priority;
import ru.t1.consulting.talentforce.utils.annotation.PriorityLevel;
import ru.t1.consulting.talentforce.utils.annotation.Ui;

import static io.qameta.allure.Allure.step;
import static ru.t1.consulting.talentforce.steps.LoginSteps.openPage;

@Ui
@TmsLink("HRCRM-9477")
@Priority(PriorityLevel.LOW)
@Epic("Ролевая модель")
@Feature("Права для кандидатов")
@DisplayName("Поделиться")
public class ShareCandidateTest extends BaseTest {

    private UserModel admin;
    private UserModel user;
    private String roleId;
    private CandidateModel candidate;

    @BeforeEach
    public void preparedTD() {
        admin = userManager.createAdmin();
        user = userManager.createUser();
        roleId = userManager.createRole("Share candidate");
        new Role(admin).editRole(roleId);
        userManager.setRole(user, roleId);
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
    @AllureId("1083")
    @Disabled("HRCRM-10724")
    @DisplayName("ТК1. Проверка доступа к действию \"Поделиться\"")
    public void accessToShareCandidate() {
        openPage(user, CandidateViewPage.class, candidate.getId())
                .clickMenuItem()
                .checkActionVisibility("Поделиться", true)
                .selectActionInMenu("Поделиться");
        new ModalWindow("Поделиться");
    }

    @Test
    @AllureId("1258")
    @DisplayName("ТК2. Проверка отсутствия доступа к действию \"Поделиться\"")
    public void absenceOfAccessToShareCandidate() {
        step("Заблокировать доступа к действию \"Поделиться\"", () -> {
            EditRoleRequestModel recruiter = EditRoleRequestModel.builder()
                    .record(roleId)
                    .returnRecord(roleId)
                    .hrpacCandidatesShareCandidateInTelegram(CommonRolePermission.NOT.getValue())
                    .build();
            new Role(admin).editRole(roleId, recruiter);
        });
        openPage(user, CandidateViewPage.class, candidate.getId())
                .clickMenuItem()
                .checkActionVisibility("Поделиться", false);
    }
}
