package ru.t1.consulting.talentforce.tests.ui.roleModel.rightsForCandidates;

import io.qameta.allure.AllureId;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.TmsLink;
import org.junit.jupiter.api.*;
import ru.t1.consulting.talentforce.api.schema.role.request.EditRoleRequestModel;
import ru.t1.consulting.talentforce.api.service.administration.Recovery;
import ru.t1.consulting.talentforce.api.service.administration.Role;
import ru.t1.consulting.talentforce.db.model.CandidateModel;
import ru.t1.consulting.talentforce.db.model.UserModel;
import ru.t1.consulting.talentforce.pages.candidates.CandidatePage;
import ru.t1.consulting.talentforce.tests.BaseTest;
import ru.t1.consulting.talentforce.utils.annotation.Priority;
import ru.t1.consulting.talentforce.utils.annotation.PriorityLevel;
import ru.t1.consulting.talentforce.utils.annotation.Ui;

import static com.codeborne.selenide.Selenide.page;
import static io.qameta.allure.Allure.step;
import static ru.t1.consulting.talentforce.steps.LoginSteps.openPage;

@Ui
@TmsLink("HRCRM-9304")
@Priority(PriorityLevel.MEDIUM)
@Epic("Ролевая модель")
@Feature("Права для кандидатов")
@DisplayName("Сохранить резюме")
public class SaveResumeTest extends BaseTest {

    private static UserModel admin;
    private static UserModel user;
    private static String roleId;
    private static CandidateModel candidate;

    @BeforeAll
    public static void preparedTD() {
        admin = userManager.createAdmin();
        roleId = userManager.createRole("Save resume");
        user = userManager.createUser(roleId);
        candidate = candidateManager.createCandidate();
        new Recovery(admin).clearRedisCache();
    }

    @AfterAll
    public static void deleteTD() {
        userManager.deleteRole(roleId);
        userManager.deleteUser(admin);
        userManager.deleteUser(user);
        candidateManager.deleteCandidate(candidate);
    }

    @BeforeEach
    public void initRole() {
        new Role(admin).commonRole(roleId);
    }

    @Test
    @AllureId("1089")
    @DisplayName("ТК1. Проверка доступа к сохранению резюме")
    public void saveResume() {
        new Role(admin).editRole(roleId);
        openPage(user, CandidatePage.class)
                .checkCandidateTable(true)
                .clickMassSelectButton()
                .selectRow(candidate.getName());
        page(CandidatePage.class)
                .clickMassActionButton()
                .checkVisibilityMassAction("Сохранить резюме", true);
    }

    @Test
    @AllureId("25044")
    @DisplayName("ТК2. Проверка отсутствия доступа к сохранению резюме")
    public void nonAccessToResumeExport() {
        step("Заблокировать сохранение резюме", () -> {
            EditRoleRequestModel recruiter = EditRoleRequestModel.builder()
                    .record(roleId)
                    .returnRecord(roleId)
                    .hrpacCandidatesSaveResume(null)
                    .build();
            new Role(admin).editRole(roleId, recruiter);
        });
        openPage(user, CandidatePage.class)
                .clickMassSelectButton()
                .selectRow(candidate.getName());
        page(CandidatePage.class)
                .clickMassActionButton()
                .checkVisibilityMassAction("Сохранить резюме", false);
    }
}
