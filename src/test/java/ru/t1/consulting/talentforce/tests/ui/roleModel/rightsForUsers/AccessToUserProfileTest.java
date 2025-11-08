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
import ru.t1.consulting.talentforce.pages.users.UsersViewPage;
import ru.t1.consulting.talentforce.tests.BaseTest;
import ru.t1.consulting.talentforce.utils.annotation.Ui;

import static com.codeborne.selenide.Selenide.page;
import static ru.t1.consulting.talentforce.api.schema.rolesPermissions.CommonRolePermission.ALL;
import static ru.t1.consulting.talentforce.api.schema.rolesPermissions.CommonRolePermission.NOT;
import static ru.t1.consulting.talentforce.api.schema.rolesPermissions.GlobalRolePermissions.AVAILABLE;
import static ru.t1.consulting.talentforce.api.schema.rolesPermissions.GlobalRolePermissions.NOT_INSTALLED;
import static ru.t1.consulting.talentforce.pages.BasePage.PageItems.USERS;
import static ru.t1.consulting.talentforce.pages.elements.tabs.MainNavigationSidebar.UserMenu.PROFILE;
import static ru.t1.consulting.talentforce.pages.users.UsersEditPage.Sections.GENERAL;
import static ru.t1.consulting.talentforce.steps.LoginSteps.openPage;

@Ui
@TmsLink("HRCRM-13765")
@Epic("Ролевая модель")
@Feature("Права для пользователей")
@DisplayName("Доступ к профилю пользователя")
public class AccessToUserProfileTest extends BaseTest {
    private static UserModel admin;
    private static UserModel user;
    private static String roleId;

    @BeforeAll
    public static void setUp() {
        admin = userManager.createAdmin();
        roleId = userManager.createRole("User profile editing");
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
    @AllureId("29103")
    @DisplayName("Редактирование профиля, если в роли правка = все")
    public void allAccessEditProfile() {
        EditRoleRequestModel customRole = EditRoleRequestModel.builder()
                .record(roleId)
                .returnRecord(roleId)
                .userGlobalPermission(AVAILABLE.getValue())
                .userEditPermission(ALL.getValue())
                .build();
        new Role(admin).editRole(roleId, customRole);
        openPage(user, HomePage.class)
                .openNavigationSidebar()
                .openProfileMenu()
                .clickUserMenuOption(PROFILE);
        page(UsersViewPage.class)
                .checkButtonVisible("Редактировать", true)
                .clickButton("Редактировать", UsersEditPage.class)
                .checkBreadCrumbs(UsersEditPage.class,
                        user.getLast_name() + " " + user.getFirst_name(), "Редактирование")
                .goToSection(GENERAL, UsersEditPage.GeneralSettings.class)
                .inputText("Отчество", "Измененный", UsersEditPage.GeneralSettings.class)
                .clickButton("Сохранить", UsersEditPage.class)
                .backToProfile()
                .checkBreadCrumbs(USERS, user.getLast_name() + " " + user.getFirst_name() + " Измененный");
    }

    @Test
    @AllureId("29102")
    @DisplayName("Редактирование профиля, если в роли правка - нет")
    public void noAccessEditProfile() {
        EditRoleRequestModel customRole = EditRoleRequestModel.builder()
                .record(roleId)
                .returnRecord(roleId)
                .userGlobalPermission(NOT_INSTALLED.getValue())
                .userEditPermission(NOT.getValue())
                .build();
        new Role(admin).editRole(roleId, customRole);
        openPage(user, HomePage.class)
                .openNavigationSidebar()
                .openProfileMenu()
                .clickUserMenuOption(PROFILE);
        page(UsersViewPage.class)
                .checkButtonVisible("Редактировать", true)
                .clickButton("Редактировать", UsersEditPage.class)
                .checkBreadCrumbs(UsersEditPage.class,
                        user.getLast_name() + " " + user.getFirst_name(), "Редактирование")
                .goToSection(GENERAL, UsersEditPage.GeneralSettings.class)
                .inputText("Отчество", "Измененный", UsersEditPage.GeneralSettings.class)
                .clickButton("Сохранить", UsersEditPage.class)
                .backToProfile()
                .checkBreadCrumbs(USERS, user.getLast_name() + " " + user.getFirst_name() + " Измененный");
    }
}
