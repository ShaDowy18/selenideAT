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
import ru.t1.consulting.talentforce.pages.elements.tabs.MainNavigationSidebar;
import ru.t1.consulting.talentforce.pages.users.UsersPage;
import ru.t1.consulting.talentforce.pages.users.UsersViewPage;
import ru.t1.consulting.talentforce.tests.BaseTest;
import ru.t1.consulting.talentforce.utils.annotation.Ui;

import static ru.t1.consulting.talentforce.api.schema.rolesPermissions.CommonRolePermission.NOT;
import static ru.t1.consulting.talentforce.api.schema.rolesPermissions.GlobalRolePermissions.AVAILABLE;
import static ru.t1.consulting.talentforce.api.schema.rolesPermissions.GlobalRolePermissions.BLOCKED;
import static ru.t1.consulting.talentforce.steps.LoginSteps.openPage;

@Ui
@TmsLink("HRCRM-13765")
@Epic("Ролевая модель")
@Feature("Права для пользователей")
@DisplayName("Просмотр карточки другого пользователя")
public class AccessToViewAnotherUserTest extends BaseTest {
    private static UserModel admin;
    private static UserModel user;
    private static UserModel testUser;
    private static String roleId;

    @BeforeAll
    public static void setUp() {
        admin = userManager.createAdmin();
        testUser = userManager.createUser();
        roleId = userManager.createRole("User view");
        new Role(admin).editRole(roleId);
        user = userManager.createUser(roleId);
    }

    @AfterAll
    public static void cleanUp() {
        new Role(admin).deleteRole(roleId);
        userManager.deleteUser(testUser);
        userManager.deleteUser(user);
        userManager.deleteUser(admin);
    }

    @Test
    @AllureId("29106")
    @DisplayName("Просмотр карточки доступ есть")
    public void allAccessView() {
        EditRoleRequestModel customRole = EditRoleRequestModel.builder()
                .record(roleId)
                .returnRecord(roleId)
                .userGlobalPermission(AVAILABLE.getValue())
                .build();
        new Role(admin).editRole(roleId, customRole);
        openPage(user, HomePage.class)
                .openNavigationSidebar()
                .goToModule(UsersPage.class)
                .checkHeader()
                .getUserTable().checkButtonColumnsSettings();
        openPage(UsersViewPage.class, testUser.getId())
                .checkFIO(testUser);
    }

    @Test
    @AllureId("29107")
    @DisplayName("Просмотр карточки доступа нет")
    public void noAccessView() {
        EditRoleRequestModel customRole = EditRoleRequestModel.builder()
                .record(roleId)
                .returnRecord(roleId)
                .userGlobalPermission(BLOCKED.getValue())
                .userEditPermission(NOT.getValue())
                .build();
        new Role(admin).editRole(roleId, customRole);
        openPage(user, HomePage.class)
                .openNavigationSidebar()
                .checkModuleVisible(MainNavigationSidebar.MainModule.USERS, false);
        openPage(UsersViewPage.class, testUser.getId())
                .checkOldNoAccess();
    }
}
