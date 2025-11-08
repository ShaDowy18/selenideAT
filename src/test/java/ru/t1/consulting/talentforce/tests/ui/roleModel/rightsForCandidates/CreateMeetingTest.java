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
@TmsLink("HRCRM-9481")
@Priority(PriorityLevel.MEDIUM)
@Epic("Ролевая модель")
@Feature("Права для кандидатов")
@DisplayName("Назначить встречу")
public class CreateMeetingTest extends BaseTest {

    private UserModel admin;
    private UserModel user;
    private String roleId;
    private CandidateModel candidate;

    @BeforeEach
    public void preparedTD() {
        admin = userManager.createAdmin();
        roleId = userManager.createRole("Create meeting");
        new Role(admin).editRole(roleId);
        user = userManager.createUser(roleId);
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
    @AllureId("1088")
    @DisplayName("ТК1. Проверка доступа к назначению встречи")
    public void accessToCreateMeeting() {
        openPage(user, CandidateViewPage.class, candidate.getId())
                .checkButtonVisibility("Событие", true)
                .clickCreateMeeting();
    }

    @Test
    @AllureId("1256")
    @DisplayName("ТК2. Проверка отсутствия доступа к назначению встречи")
    public void absenceOfAccessToCreateMeeting() {
        step("Заблокировать доступ к назначению встречи", () -> {
            EditRoleRequestModel recruiter = EditRoleRequestModel.builder()
                    .record(roleId)
                    .returnRecord(roleId)
                    .hrpacCandidatesCreateEvent(CommonRolePermission.NOT.getValue())
                    .build();
            new Role(admin).editRole(roleId, recruiter);
        });
        openPage(user, CandidateViewPage.class, candidate.getId())
                .checkButtonVisibility("Событие", false);
    }
}
