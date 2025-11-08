package ru.t1.consulting.talentforce.tests.ui.roleModel;

import io.qameta.allure.*;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import ru.t1.consulting.talentforce.api.schema.role.request.EditRoleRequestModel;
import ru.t1.consulting.talentforce.api.schema.rolesPermissions.GlobalRolePermissions;
import ru.t1.consulting.talentforce.api.service.administration.Role;
import ru.t1.consulting.talentforce.db.model.UserModel;
import ru.t1.consulting.talentforce.pages.HomePage;
import ru.t1.consulting.talentforce.pages.coordinations.CoordinationListPage;
import ru.t1.consulting.talentforce.tests.BaseTest;
import ru.t1.consulting.talentforce.utils.annotation.Ui;

import static io.qameta.allure.Allure.step;
import static ru.t1.consulting.talentforce.steps.LoginSteps.openPage;

@Ui
@TmsLink("HRCRM-13765")
@Epic("Ролевая модель")
@Feature("Доступы к модулю")
@DisplayName("Доступ к модулю Согласования")
@Story("Доступ к модулю")
public class AccessToCoordinationModuleTest extends BaseTest {

    private static UserModel admin;
    private static UserModel user;
    private static String roleId;

    @BeforeAll
    public static void createTD() {
        admin = userManager.createAdmin();
        roleId = userManager.createRole("Access to coordinations");
        user = userManager.createUser(roleId);
    }

    @AfterAll
    public static void deleteUser() {
        new Role(admin).deleteRole(roleId);
        userManager.deleteUser(admin);
        userManager.deleteUser(user);
    }

    @Test
    @AllureId("28422")
    @DisplayName("Доступ к модулю есть")
    public void accessToRequestsModule() {
        step("Подготовка роли", () -> {
            EditRoleRequestModel recruiter = EditRoleRequestModel.builder()
                    .record(roleId)
                    .returnRecord(roleId)
                    .hrpacCoordinationPermission(GlobalRolePermissions.AVAILABLE.getValue())
                    .build();
            new Role(admin).editRole(roleId, recruiter);
        });
        openPage(user, HomePage.class)
                .checkModule("Согласования", true);
        openPage(CoordinationListPage.class)
                .checkVisiblePage();
    }

    @Test
    @AllureId("28423")
    @DisplayName("Доступ к модулю Заблокирован")
    public void noAccessToRequestsModule() {
        step("Подготовка роли", () -> {
            EditRoleRequestModel recruiter = EditRoleRequestModel.builder()
                    .record(roleId)
                    .returnRecord(roleId)
                    .hrpacCoordinationPermission(GlobalRolePermissions.BLOCKED.getValue())
                    .build();
            new Role(admin).editRole(roleId, recruiter);
        });
        openPage(user, HomePage.class)
                .checkModule("Согласования", false);
        openPage(CoordinationListPage.class)
                .checkOldNoAccess();
    }
}
