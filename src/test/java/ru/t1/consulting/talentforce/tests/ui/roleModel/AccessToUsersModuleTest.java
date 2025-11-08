package ru.t1.consulting.talentforce.tests.ui.roleModel;

import io.qameta.allure.*;
import org.junit.jupiter.api.*;
import ru.t1.consulting.talentforce.api.schema.role.request.EditRoleRequestModel;
import ru.t1.consulting.talentforce.api.schema.rolesPermissions.GlobalRolePermissions;
import ru.t1.consulting.talentforce.api.service.administration.Role;
import ru.t1.consulting.talentforce.db.model.UserModel;
import ru.t1.consulting.talentforce.pages.HomePage;
import ru.t1.consulting.talentforce.pages.users.UsersPage;
import ru.t1.consulting.talentforce.tests.BaseTest;
import ru.t1.consulting.talentforce.utils.annotation.Ui;

import static io.qameta.allure.Allure.step;
import static ru.t1.consulting.talentforce.steps.LoginSteps.openPage;

@Ui
@TmsLink("HRCRM-13765")
@Epic("Ролевая модель")
@Feature("Доступы к модулю")
@DisplayName("Доступ к модулю Пользователи")
@Story("Отображение модуля")
public class AccessToUsersModuleTest extends BaseTest {

    private static UserModel admin;
    private static UserModel user;
    private static String roleId;

    @BeforeAll
    public static void createTD() {
        admin = userManager.createAdmin();
        roleId = new Role(admin).saveRole("Access to users");
        user = userManager.createUser(roleId);
    }

    @AfterAll
    public static void cleanUp() {
        new Role(admin).deleteRole(roleId);
//        userManager.deleteRole(roleId);
        userManager.deleteUser(admin);
        userManager.deleteUser(user);
    }

    @Test
    @AllureId("28274")
    @Tag("Smoke")
    @DisplayName("Доступ к модулю Пользователи")
    public void accessToRequestsModule() {
        step("Подготовка роли", () -> {
            EditRoleRequestModel recruiter = EditRoleRequestModel.builder()
                    .record(roleId)
                    .returnRecord(roleId)
                    .userGlobalPermission(GlobalRolePermissions.AVAILABLE.getValue())
                    .build();
            new Role(admin).editRole(roleId, recruiter);
        });
        openPage(user, HomePage.class)
                .checkModule("Пользователи", true);
        openPage(UsersPage.class)
                .checkHeader();
    }

    @Test
    @AllureId("28275")
    @DisplayName("Отсутствие доступа к модулю Пользователи")
    public void noAccessToRequestsModule() {
        step("Подготовка роли", () -> {
            EditRoleRequestModel recruiter = EditRoleRequestModel.builder()
                    .record(roleId)
                    .returnRecord(roleId)
                    .userGlobalPermission(GlobalRolePermissions.BLOCKED.getValue())
                    .build();
            new Role(admin).editRole(roleId, recruiter);
        });
        openPage(user, HomePage.class)
                .checkModule("Пользователи", false);
        openPage(UsersPage.class)
                .checkOldNoAccess();
    }
}
