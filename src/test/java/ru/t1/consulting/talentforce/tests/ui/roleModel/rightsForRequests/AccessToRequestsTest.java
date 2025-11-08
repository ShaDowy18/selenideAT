package ru.t1.consulting.talentforce.tests.ui.roleModel.rightsForRequests;

import io.qameta.allure.AllureId;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.TmsLink;
import org.junit.jupiter.api.*;
import ru.t1.consulting.talentforce.api.schema.role.request.EditRoleRequestModel;
import ru.t1.consulting.talentforce.api.schema.rolesPermissions.CommonRolePermission;
import ru.t1.consulting.talentforce.api.schema.rolesPermissions.GlobalRolePermissions;
import ru.t1.consulting.talentforce.api.service.administration.Role;
import ru.t1.consulting.talentforce.api.service.coordination.CoordinationApiManager;
import ru.t1.consulting.talentforce.db.model.UserModel;
import ru.t1.consulting.talentforce.pages.coordinations.RequestViewPage;
import ru.t1.consulting.talentforce.pages.coordinations.RequestsListPage;
import ru.t1.consulting.talentforce.tests.BaseTest;
import ru.t1.consulting.talentforce.utils.annotation.Ui;

import static io.qameta.allure.Allure.step;
import static ru.t1.consulting.talentforce.pages.vacancies.VacancyViewPage.AdditionalAction.SAVE_AS_TEMPLATE;
import static ru.t1.consulting.talentforce.steps.LoginSteps.openPage;

@Ui
@TmsLink("HRCRM-13765")
public class AccessToRequestsTest extends BaseTest {

    private static UserModel admin;
    private static UserModel user;
    private static String roleId;

    @BeforeAll
    public static void createTD() {
        admin = userManager.createAdmin();
        roleId = userManager.createRole("Access to request");
        user = userManager.createUser(roleId);
    }

    @AfterAll
    public static void deleteUser() {
        new Role(admin).deleteRole(roleId);
        userManager.deleteUser(admin);
        userManager.deleteUser(user);
    }

    @Ui
    @Nested
    @Epic("Ролевая модель")
    @Feature("Права для заявки")
    @DisplayName("Права для заявки. Создание")
    class CreatingRequest {

        @Test
        @AllureId("1099")
        @DisplayName("ТК. Доступ к созданию заявок")
        public void accessToCreating() {
            step("Настройка роли", () -> {
                EditRoleRequestModel recruiter = EditRoleRequestModel.builder()
                        .record(roleId)
                        .returnRecord(roleId)
                        .hrpacCoordinationRequestsCreate(CommonRolePermission.NOT_INSTALLED.getValue())
                        .build();
                new Role(admin).editRole(recruiter);
            });
            openPage(user, RequestsListPage.class)
                    .checkCreatingButtonVisible(false);
            step("Настройка роли", () -> {
                EditRoleRequestModel recruiter = EditRoleRequestModel.builder()
                        .record(roleId)
                        .returnRecord(roleId)
                        .hrpacCoordinationRequestsCreate(CommonRolePermission.INSTALL.getValue())
                        .build();
                new Role(admin).editRole(recruiter);
            });
            openPage(RequestsListPage.class)
                    .checkCreatingButtonVisible(true)
                    .clickCreateButton()
                    .checkBreadCrumbs("Создание");
        }
    }

    @Ui
    @Nested
    @Epic("Ролевая модель")
    @Feature("Права для заявки")
    @DisplayName("Права для заявки. Сохранить как шаблон")
    class SaveRequestAsTemplate {
        private String requestId;

        @BeforeEach
        public void createTD() {
            requestId = new CoordinationApiManager(admin).createVacancyRequest(user, user);
            new CoordinationApiManager(user).sendCoordination(requestId);
        }

        @Test
        @AllureId("1102")
        @DisplayName("ТК. Доступ к сохранению заявки как шаблона")
        public void accessToSaving() {
            step("Настройка роли", () -> {
                EditRoleRequestModel recruiter = EditRoleRequestModel.builder()
                        .record(roleId)
                        .returnRecord(roleId)
                        .hrpacCoordinationRequestsPermission(GlobalRolePermissions.AVAILABLE.getValue())
                        .hrpacCoordinationRequestsCreate(CommonRolePermission.INSTALL.getValue())
                        .hrpacCoordinationRequestsSaveAsTemplate(CommonRolePermission.INSTALL.getValue())
                        .hrpacCoordinationCoordinationType("HRPAC_COORDINATION_REQUESTS")
                        .build();
                new Role(admin).editRole(recruiter);
            });
            openPage(user, RequestViewPage.class, requestId)
                    .clickButtonAction()
                    .checkActionVisible(SAVE_AS_TEMPLATE, true);
        }
    }
}
