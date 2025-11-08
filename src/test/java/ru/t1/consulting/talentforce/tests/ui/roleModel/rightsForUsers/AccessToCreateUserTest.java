package ru.t1.consulting.talentforce.tests.ui.roleModel.rightsForUsers;

import io.qameta.allure.AllureId;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.TmsLink;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import ru.t1.consulting.talentforce.api.schema.role.request.EditRoleRequestModel;
import ru.t1.consulting.talentforce.api.service.administration.Role;
import ru.t1.consulting.talentforce.db.model.UserModel;
import ru.t1.consulting.talentforce.pages.HomePage;
import ru.t1.consulting.talentforce.pages.users.UsersEditPage;
import ru.t1.consulting.talentforce.pages.users.UsersPage;
import ru.t1.consulting.talentforce.tests.BaseTest;
import ru.t1.consulting.talentforce.utils.annotation.Ui;

import static ru.t1.consulting.talentforce.api.schema.rolesPermissions.CommonRolePermission.INSTALL;
import static ru.t1.consulting.talentforce.api.schema.rolesPermissions.CommonRolePermission.NOT;
import static ru.t1.consulting.talentforce.api.schema.rolesPermissions.GlobalRolePermissions.AVAILABLE;
import static ru.t1.consulting.talentforce.pages.BasePage.PageItems.USERS;
import static ru.t1.consulting.talentforce.steps.LoginSteps.openPage;

@Ui
@TmsLink("HRCRM-13765")
@Epic("Ролевая модель")
@Feature("Права для пользователей")
@DisplayName("Создание пользователя")
public class AccessToCreateUserTest extends BaseTest {
    private static UserModel admin;
    private static UserModel user;
    private static String roleId;

    @BeforeAll
    public static void setUp() {
        admin = userManager.createAdmin();
        roleId = userManager.createRole("User create");
        new Role(admin).editRole(roleId);
        user = userManager.createUser(roleId);
    }

    @AfterAll
    public static void cleanUp() {
        new Role(admin).deleteRole(roleId);
        userManager.deleteUser(user);
        userManager.deleteUser(admin);
    }

    @Test
    @AllureId("29100")
    @DisplayName("Создание пользователя доступно")
    public void allAccessCreate() {
        EditRoleRequestModel customRole = EditRoleRequestModel.builder()
                .record(roleId)
                .returnRecord(roleId)
                .userGlobalPermission(AVAILABLE.getValue())
                .userCreatePermission(INSTALL.getValue())
                .build();
        new Role(admin).editRole(roleId, customRole);
        openPage(user, HomePage.class)
                .openNavigationSidebar()
                .goToModule(UsersPage.class)
                .checkHeader()
                .checkClickableButton(UsersPage.UserListButton.USER_CREATE, true)
                .clickButton(UsersPage.UserListButton.USER_CREATE, UsersEditPage.class)
                .checkBreadCrumbs(USERS, "Пользователи", "Создание", "Основные настройки");
    }

    @Test
    @AllureId("29101")
    @DisplayName("Создание пользователя не доступно")
    public void noAccessCreate() {
        EditRoleRequestModel customRole = EditRoleRequestModel.builder()
                .record(roleId)
                .returnRecord(roleId)
                .userGlobalPermission(AVAILABLE.getValue())
                .userCreatePermission(NOT.getValue())
                .build();
        new Role(admin).editRole(roleId, customRole);
        openPage(user, HomePage.class)
                .openNavigationSidebar()
                .goToModule(UsersPage.class)
                .checkHeader()
                .checkVisibleButton(UsersPage.UserListButton.USER_CREATE, false);
        openPage(UsersEditPage.CreatingPage.class)
                .checkOldNoAccess();
    }
}
