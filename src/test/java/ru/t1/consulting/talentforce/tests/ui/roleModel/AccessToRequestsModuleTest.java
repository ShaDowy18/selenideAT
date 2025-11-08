package ru.t1.consulting.talentforce.tests.ui.roleModel;

import io.qameta.allure.AllureId;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.TmsLink;
import org.junit.jupiter.api.*;
import ru.t1.consulting.talentforce.api.schema.role.request.EditRoleRequestModel;
import ru.t1.consulting.talentforce.api.schema.rolesPermissions.GlobalRolePermissions;
import ru.t1.consulting.talentforce.api.service.administration.Role;
import ru.t1.consulting.talentforce.db.model.UserModel;
import ru.t1.consulting.talentforce.pages.HomePage;
import ru.t1.consulting.talentforce.pages.coordinations.CoordinationListPage;
import ru.t1.consulting.talentforce.pages.coordinations.RequestsListPage;
import ru.t1.consulting.talentforce.tests.BaseTest;
import ru.t1.consulting.talentforce.utils.annotation.Priority;
import ru.t1.consulting.talentforce.utils.annotation.PriorityLevel;
import ru.t1.consulting.talentforce.utils.annotation.Ui;

import static io.qameta.allure.Allure.step;
import static ru.t1.consulting.talentforce.steps.LoginSteps.openPage;

@Ui
@TmsLink("HRCRM-9108")
@Priority(PriorityLevel.MEDIUM)
@Epic("Ролевая модель")
@Feature("Доступы к модулю")
@DisplayName("Доступ к модулю Заявки")
public class AccessToRequestsModuleTest extends BaseTest {

    private UserModel admin;
    private UserModel user;
    private String roleId;

    @BeforeEach
    public void createTD() {
        admin = userManager.createAdmin();
        user = userManager.createUser();
        roleId = userManager.createRole("Access to requests");
        new Role(admin).editRole(roleId);
        userManager.setRole(user, roleId);
    }

    @AfterEach
    public void deleteUser() {
        userManager.deleteRole(roleId);
        userManager.deleteUser(admin);
        userManager.deleteUser(user);
    }

    @Test
    @AllureId("1091")
    @Tag("Smoke")
    @DisplayName("ТК1. Доступ к модулю Заявки")
    public void accessToRequestsModule() {
        openPage(user, HomePage.class)
                .checkModule("Заявки", true);
        openPage(RequestsListPage.class)
                .checkVisiblePage();
    }

    @Test
    @AllureId("25072")
    @DisplayName("ТК2. Отсутствие доступа к модулю Заявки")
    public void noAccessToRequestsModule() {
        step("Подготовка ТД", () -> {
            EditRoleRequestModel recruiter = EditRoleRequestModel.builder()
                    .record(roleId)
                    .returnRecord(roleId)
                    .hrpacCoordinationRequestsPermission(GlobalRolePermissions.BLOCKED.getValue())
                    .hrpacCoordinationPermission(GlobalRolePermissions.BLOCKED.getValue())
                    .build();
            new Role(admin).editRole(roleId, recruiter);
        });
        openPage(user, HomePage.class)
                .checkModule("Заявки", false);
        openPage(RequestsListPage.class)
                .checkNoAccess();
        openPage(HomePage.class)
                .checkModule("Согласования", false);
        openPage(CoordinationListPage.class)
                .checkNoAccess();
    }
}
