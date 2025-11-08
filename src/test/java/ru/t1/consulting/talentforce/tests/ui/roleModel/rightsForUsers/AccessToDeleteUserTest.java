package ru.t1.consulting.talentforce.tests.ui.roleModel.rightsForUsers;

import io.qameta.allure.AllureId;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.TmsLink;
import org.junit.jupiter.api.*;
import ru.t1.consulting.talentforce.api.schema.role.request.EditRoleRequestModel;
import ru.t1.consulting.talentforce.api.service.administration.Role;
import ru.t1.consulting.talentforce.db.model.UserModel;
import ru.t1.consulting.talentforce.pages.elements.modalwindows.ModalWindow;
import ru.t1.consulting.talentforce.pages.users.UsersViewPage;
import ru.t1.consulting.talentforce.tests.BaseTest;
import ru.t1.consulting.talentforce.utils.annotation.Ui;

import static com.codeborne.selenide.Selenide.sleep;
import static ru.t1.consulting.talentforce.api.schema.rolesPermissions.CommonRolePermission.*;
import static ru.t1.consulting.talentforce.api.schema.rolesPermissions.GlobalRolePermissions.AVAILABLE;
import static ru.t1.consulting.talentforce.steps.LoginSteps.openPage;

@Ui
@TmsLink("HRCRM-13765")
@Epic("Ролевая модель")
@Feature("Права для пользователей")
@DisplayName("Удаление пользователей")
public class AccessToDeleteUserTest extends BaseTest {
    private static UserModel admin;
    private static UserModel user;
    private static UserModel testUser;
    private static UserModel createdUser;
    private static String roleId;

    @BeforeAll
    public static void setUp() {
        admin = userManager.createAdmin();
        testUser = userManager.createUser();
        roleId = userManager.createRole("User delete");
        new Role(admin).editRole(roleId);
        user = userManager.createUser(roleId);
        createdUser = userManager.createUser(user);
    }

    @AfterAll
    public static void cleanUp() {
        new Role(admin).deleteRole(roleId);
        userManager.deleteUser(user);
        userManager.deleteUser(createdUser);
        userManager.deleteUser(testUser);
        userManager.deleteUser(admin);
    }

    @Test
    @AllureId("29092")
    @DisplayName("Удаление Все")
    public void allAccessDelete() {
        EditRoleRequestModel customRole = EditRoleRequestModel.builder()
                .record(roleId)
                .returnRecord(roleId)
                .userGlobalPermission(AVAILABLE.getValue())
                .userDeletePermission(ALL.getValue())
                .build();
        new Role(admin).editRole(customRole);
        openPage(user, UsersViewPage.class, testUser.getId())
                .checkButtonVisible("Удалить", true)
                .clickButton("Удалить");
        new ModalWindow("Удалить пользователя")
                .clickButton("Ок");
        sleep(5000);
        testUser = sql.getSQLUsers().getUserById(testUser.getId());
        Assertions.assertEquals(true, testUser.getDeleted());
    }

    @Test
    @AllureId("29095")
    @DisplayName("Удаление Нет/Не установлено")
    public void noAccessDelete() {
        EditRoleRequestModel customRole = EditRoleRequestModel.builder()
                .record(roleId)
                .returnRecord(roleId)
                .userGlobalPermission(AVAILABLE.getValue())
                .userDeletePermission(NOT.getValue())
                .build();
        new Role(admin).editRole(customRole);
        openPage(user, UsersViewPage.class, testUser.getId())
                .checkButtonVisible("Удалить", false);
        openPage(UsersViewPage.class, createdUser.getId())
                .checkButtonVisible("Удалить", false);

        customRole = EditRoleRequestModel.builder()
                .record(roleId)
                .returnRecord(roleId)
                .userGlobalPermission(AVAILABLE.getValue())
                .userDeletePermission(NOT_INSTALLED.getValue())
                .build();
        new Role(admin).editRole(customRole);
        openPage(UsersViewPage.class, testUser.getId())
                .checkButtonVisible("Удалить", false);
        openPage(UsersViewPage.class, createdUser.getId())
                .checkButtonVisible("Удалить", false);
    }

    @Test
    @AllureId("29094")
    @DisplayName("Удаление Создатель")
    public void createdAccessDelete() {
        EditRoleRequestModel customRole = EditRoleRequestModel.builder()
                .record(roleId)
                .returnRecord(roleId)
                .userGlobalPermission(AVAILABLE.getValue())
                .userDeletePermission(CREATOR.getValue())
                .build();
        new Role(admin).editRole(customRole);
        openPage(user, UsersViewPage.class, testUser.getId())
                .checkButtonVisible("Удалить", false);
        openPage(UsersViewPage.class, createdUser.getId())
                .checkButtonVisible("Удалить", true)
                .clickButton("Удалить");
        new ModalWindow("Удалить пользователя")
                .clickButton("Ок");
        sleep(5000);
        createdUser = sql.getSQLUsers().getUserById(createdUser.getId());
        Assertions.assertEquals(true, createdUser.getDeleted());
    }
}
