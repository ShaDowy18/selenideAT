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
import ru.t1.consulting.talentforce.pages.users.UsersViewPage;
import ru.t1.consulting.talentforce.tests.BaseTest;
import ru.t1.consulting.talentforce.utils.annotation.Ui;

import static ru.t1.consulting.talentforce.api.schema.rolesPermissions.CommonRolePermission.*;
import static ru.t1.consulting.talentforce.api.schema.rolesPermissions.GlobalRolePermissions.AVAILABLE;
import static ru.t1.consulting.talentforce.pages.BasePage.PageItems.USERS;
import static ru.t1.consulting.talentforce.pages.users.UsersEditPage.Sections.GENERAL;
import static ru.t1.consulting.talentforce.steps.LoginSteps.openPage;

@Ui
@TmsLink("HRCRM-13765")
@Epic("Ролевая модель")
@Feature("Права для пользователей")
@DisplayName("Правка пользователей")
public class AccessToUserEditingTest extends BaseTest {
    private static UserModel admin;
    private static UserModel user;
    private static UserModel testUser;
    private static UserModel createdUser;
    private static String roleId;

    @BeforeAll
    public static void setUp() {
        admin = userManager.createAdmin();
        testUser = userManager.createUser();
        roleId = userManager.createRole("User edit");
        new Role(admin).editRole(roleId);
        user = userManager.createUser(roleId);
        createdUser = userManager.createUser(user);
    }

    @AfterAll
    public static void cleanUp() {
        new Role(admin).deleteRole(roleId);
        userManager.deleteUser(testUser);
        userManager.deleteUser(createdUser);
        userManager.deleteUser(user);
        userManager.deleteUser(admin);
    }

    @Test
    @AllureId("29096")
    @DisplayName("Правка Все")
    public void allAccessEdit() {
        EditRoleRequestModel customRole = EditRoleRequestModel.builder()
                .record(roleId)
                .returnRecord(roleId)
                .userGlobalPermission(AVAILABLE.getValue())
                .userEditPermission(ALL.getValue())
                .build();
        new Role(admin).editRole(roleId, customRole);
        openPage(user, HomePage.class)
                .openNavigationSidebar()
                .goToModule(UsersPage.class)
                .checkHeader()
                .getUserTable().checkButtonColumnsSettings();
        openPage(UsersViewPage.class, testUser.getId())
                .checkButtonVisible("Редактировать", true)
                .clickButton("Редактировать", UsersEditPage.class)
                .checkBreadCrumbs(UsersEditPage.class,
                        testUser.getLast_name() + " " + testUser.getFirst_name(), "Редактирование")
                .goToSection(GENERAL, UsersEditPage.GeneralSettings.class)
                .inputText("Отчество", "Измененный", UsersEditPage.GeneralSettings.class)
                .clickButton("Сохранить", UsersEditPage.class)
                .backToProfile()
                .checkBreadCrumbs(USERS, testUser.getLast_name() + " " + testUser.getFirst_name() + " Измененный");
    }

    @Test
    @AllureId("29099")
    @DisplayName("Правка нет / Не установлено")
    public void noAccessEdit() {
        EditRoleRequestModel customRole = EditRoleRequestModel.builder()
                .record(roleId)
                .returnRecord(roleId)
                .userGlobalPermission(AVAILABLE.getValue())
                .userEditPermission(NOT_INSTALLED.getValue())
                .build();
        new Role(admin).editRole(roleId, customRole);
        openPage(user, HomePage.class)
                .openNavigationSidebar()
                .goToModule(UsersPage.class)
                .checkHeader()
                .getUserTable().checkButtonColumnsSettings();
        openPage(UsersViewPage.class, testUser.getId())
                .checkButtonVisible("Редактировать", false);
        openPage(UsersEditPage.class, testUser.getId())
                .checkOldNoAccess();
    }

    @Test
    @AllureId("29098")
    @DisplayName("Правка Создатель")
    public void createdAccessEdit() {
        EditRoleRequestModel customRole = EditRoleRequestModel.builder()
                .record(roleId)
                .returnRecord(roleId)
                .userGlobalPermission(AVAILABLE.getValue())
                .userEditPermission(CREATOR.getValue())
                .build();
        new Role(admin).editRole(roleId, customRole);
        openPage(user, HomePage.class)
                .openNavigationSidebar()
                .goToModule(UsersPage.class)
                .checkHeader()
                .getUserTable().checkButtonColumnsSettings();
        openPage(UsersViewPage.class, createdUser.getId())
                .checkButtonVisible("Редактировать", true)
                .clickButton("Редактировать", UsersEditPage.class)
                .checkSections();
        openPage(UsersViewPage.class, testUser.getId())
                .checkButtonVisible("Редактировать", false);
        openPage(UsersEditPage.class, testUser.getId())
                .checkOldNoAccess();
    }
}
