package ru.t1.consulting.talentforce.tests.ui.roleModel.rightsForCandidates;

import io.qameta.allure.AllureId;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.TmsLink;
import org.junit.jupiter.api.*;
import ru.t1.consulting.talentforce.api.schema.role.request.EditRoleRequestModel;
import ru.t1.consulting.talentforce.api.schema.rolesPermissions.GlobalRolePermissions;
import ru.t1.consulting.talentforce.api.service.administration.Recovery;
import ru.t1.consulting.talentforce.api.service.administration.Role;
import ru.t1.consulting.talentforce.db.model.CandidateModel;
import ru.t1.consulting.talentforce.db.model.UserModel;
import ru.t1.consulting.talentforce.pages.HomePage;
import ru.t1.consulting.talentforce.pages.candidates.CandidatePage;
import ru.t1.consulting.talentforce.pages.candidates.CandidateViewPage;
import ru.t1.consulting.talentforce.pages.elements.Alert;
import ru.t1.consulting.talentforce.tests.BaseTest;
import ru.t1.consulting.talentforce.utils.annotation.Priority;
import ru.t1.consulting.talentforce.utils.annotation.PriorityLevel;
import ru.t1.consulting.talentforce.utils.annotation.Ui;

import static io.qameta.allure.Allure.step;
import static ru.t1.consulting.talentforce.steps.LoginSteps.openPage;

@Ui
@TmsLink("HRCRM-9109")
@Priority(PriorityLevel.HIGH)
@Epic("Ролевая модель")
@Feature("Права для кандидатов")
@DisplayName("Доступ к модулю Кандидаты")
public class CandidatesModuleTest extends BaseTest {

    private UserModel admin;
    private UserModel user;
    private String roleId;
    private CandidateModel candidate;

    @BeforeEach
    public void createTD() {
        admin = userManager.createAdmin();
        roleId = userManager.createRole("Access to candidates");
        user = userManager.createUser(roleId);
        userManager.setRole(user, roleId);
        candidate = candidateManager.createCandidate();
    }

    @AfterEach
    public void deleteUser() {
        userManager.deleteRole(roleId);
        userManager.deleteUser(user);
        userManager.deleteUser(admin);
        candidateManager.deleteCandidate(candidate);
    }

    @Test
    @AllureId("1010")
    @Tag("Smoke")
    @DisplayName("ТК1. Доступ к модулю Кандидаты")
    public void accessToCandidatesModule() {
        step("Подготовка ТД", () -> new Role(admin).editRole(roleId));
        openPage(user, HomePage.class)
                .checkModule("Кандидаты", true);
        openPage(CandidatePage.class)
                .checkHeader();
        openPage(CandidateViewPage.class, candidate.getId())
                .checkCandidateFio(candidate);
    }

    @Test
    @AllureId("25047")
    @DisplayName("ТК2. Отсутствие доступа к модулю Кандидаты")
    public void noAccessToCandidatesModule() {
        step("Подготовка ТД", () -> {
            new Recovery(admin).clearRedisCache();
            EditRoleRequestModel recruiter = EditRoleRequestModel.builder()
                    .record(roleId)
                    .returnRecord(roleId)
                    .hrpacCandidatesPermission(GlobalRolePermissions.BLOCKED.getValue())
                    .build();
            new Role(admin).editRole(roleId, recruiter);
        });
        openPage(user, HomePage.class)
                .checkModule("Кандидаты", false);
        openPage(CandidateViewPage.class, candidate.getId())
                .checkOldNoAccess();
        new Alert().checkText("У Вас нет доступа к данной странице. Свяжитесь с вашим системным администратором для получения соответствующих прав.");
        openPage(CandidatePage.class)
                .checkOldNoAccess();
    }
}
