package ru.t1.consulting.talentforce.tests.ui.roleModel.rightsForCoordination;

import io.qameta.allure.AllureId;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.TmsLink;
import org.junit.jupiter.api.*;
import ru.t1.consulting.talentforce.api.schema.coordination.request.VacancyRequestModel;
import ru.t1.consulting.talentforce.api.schema.role.request.EditRoleRequestModel;
import ru.t1.consulting.talentforce.api.schema.rolesPermissions.CommonRolePermission;
import ru.t1.consulting.talentforce.api.schema.rolesPermissions.GlobalRolePermissions;
import ru.t1.consulting.talentforce.api.service.administration.Recovery;
import ru.t1.consulting.talentforce.api.service.administration.Role;
import ru.t1.consulting.talentforce.api.service.administration.coordination.Scenario;
import ru.t1.consulting.talentforce.api.service.coordination.CoordinationApiManager;
import ru.t1.consulting.talentforce.db.model.UserModel;
import ru.t1.consulting.talentforce.pages.coordinations.CoordinationListPage;
import ru.t1.consulting.talentforce.pages.coordinations.CoordinationViewPage;
import ru.t1.consulting.talentforce.pages.coordinations.RequestEditPage;
import ru.t1.consulting.talentforce.pages.elements.Alert;
import ru.t1.consulting.talentforce.pages.elements.table.CoordinationTable;
import ru.t1.consulting.talentforce.testdata.entitiesManager.CoordinationScenarioManager;
import ru.t1.consulting.talentforce.tests.BaseTest;
import ru.t1.consulting.talentforce.utils.annotation.Ui;

import java.util.List;

import static com.codeborne.selenide.Selenide.page;
import static io.qameta.allure.Allure.step;
import static ru.t1.consulting.talentforce.pages.elements.table.Table.TableAlert.COORDINATION_NOT_ACCESS;
import static ru.t1.consulting.talentforce.steps.LoginSteps.openPage;
import static ru.t1.consulting.talentforce.testdata.entitiesManager.CoordinationScenarioManager.EntityType.REQUEST;

@Ui
@TmsLink("HRCRM-13765")
public class AccessToCoordinationTest extends BaseTest {

    private static UserModel admin;
    private static UserModel user;
    private static String roleId;
    private static VacancyRequestModel coordinatingVacancy;
    private static VacancyRequestModel authorVacancy;
    private static String coordinatingRequestID;
    private static String authorRequestID;

    @BeforeAll
    public static void createTD() {
        scenarioManager.inactiveMainCoordinationScenario(CoordinationScenarioManager.EntityType.REQUEST);
        admin = userManager.createAdmin();
        roleId = userManager.createRole("Access to coordination");
        new Role(admin).commonRole(roleId);
        user = userManager.createUser(roleId);

        new Scenario(user).createScenarioOneStage("Автотестовый", REQUEST,
                "Автотестовый первый этап", CoordinationScenarioManager.Operator.AND, 1, user.getId());
        coordinatingVacancy = new CoordinationApiManager().generateTDForRequest(admin, admin);
        coordinatingRequestID = new CoordinationApiManager(admin).createVacancyRequest(coordinatingVacancy);
        new CoordinationApiManager(admin).sendCoordination(coordinatingRequestID);

        authorVacancy = new CoordinationApiManager().generateTDForRequest(user, user);
        authorRequestID = new CoordinationApiManager(user).createVacancyRequest(authorVacancy);
        new CoordinationApiManager(user).sendCoordination(authorRequestID);
    }

    @AfterAll
    public static void deleteUser() {
        scenarioManager.activeMainCoordinationScenario(CoordinationScenarioManager.EntityType.REQUEST);
        new Role(admin).deleteRole(roleId);
        userManager.deleteUser(admin);
        userManager.deleteUser(user);
        vacancyRequestManager.deleteRequest(coordinatingRequestID);
    }

    @Ui
    @Nested
    @Epic("Ролевая модель")
    @Feature("Права для согласований")
    @DisplayName("Доступ к списку")
    class CoordinationListAccess {

        @Test
        @AllureId("28427")
        @DisplayName("Доступ к списку = Все")
        public void allAccess() {
            step("Настройка роли", () -> {
                EditRoleRequestModel customRole = EditRoleRequestModel.builder()
                        .record(roleId)
                        .returnRecord(roleId)
                        .hrpacCoordinationPermission(GlobalRolePermissions.AVAILABLE.getValue())
                        .hrpacCoordinationListPermission(CommonRolePermission.ALL.getValue())
                        .hrpacCoordinationCoordinationType("HRPAC_COORDINATION_REQUESTS")
                        .build();
                new Role(admin).editRole(customRole);
            });
            openPage(user, CoordinationListPage.class)
                    .getCoordinationTable()
                    .checkTableVisible(true);
        }

        @Test
        @AllureId("28428")
        @DisplayName("Доступ к списку = Создатель")
        public void creatorAccess() {
            step("Настройка роли", () -> {
                EditRoleRequestModel customRole = EditRoleRequestModel.builder()
                        .record(roleId)
                        .returnRecord(roleId)
                        .hrpacCoordinationPermission(GlobalRolePermissions.AVAILABLE.getValue())
                        .hrpacCoordinationListPermission(CommonRolePermission.CREATOR.getValue())
                        .hrpacCoordinationCoordinationType("HRPAC_COORDINATION_REQUESTS")
                        .build();
                new Role(admin).editRole(customRole);
            });
            openPage(user, CoordinationListPage.class)
                    .getCoordinationTable()
                    .checkListValues(CoordinationTable.CoordinationTableColumns.NAME, List.of(authorVacancy.getNameId()))
                    .checkTableVisible(true);
        }

        @Test
        @AllureId("28429")
        @DisplayName("Доступ к списку = Нет")
        public void noAccess() {
            step("Настройка роли", () -> {
                EditRoleRequestModel customRole = EditRoleRequestModel.builder()
                        .record(roleId)
                        .returnRecord(roleId)
                        .hrpacCoordinationPermission(GlobalRolePermissions.AVAILABLE.getValue())
                        .hrpacCoordinationListPermission(CommonRolePermission.NOT.getValue())
                        .build();
                new Role(admin).editRole(customRole);
            });
            openPage(user, CoordinationListPage.class)
                    .getCoordinationTable()
                    .checkTableAlert(COORDINATION_NOT_ACCESS);
        }
    }

    @Ui
    @Nested
    @Epic("Ролевая модель")
    @Feature("Права для согласований")
    @DisplayName("Доступ к Просмотру")
    class CoordinationViewAccess {

        @Test
        @AllureId("28466")
        @DisplayName("Доступ к Просмотру Все")
        public void allAccess() {
            step("Настройка роли", () -> {
                EditRoleRequestModel customRole = EditRoleRequestModel.builder()
                        .record(roleId)
                        .returnRecord(roleId)
                        .hrpacCoordinationPermission(GlobalRolePermissions.AVAILABLE.getValue())
                        .hrpacCoordinationListPermission(CommonRolePermission.ALL.getValue())
                        .hrpacCoordinationDetailPermission(CommonRolePermission.ALL.getValue())
                        .hrpacCoordinationCoordinationType("HRPAC_COORDINATION_REQUESTS")
                        .build();
                new Role(admin).editRole(customRole);
            });
            openPage(user, CoordinationListPage.class)
                    .getCoordinationTable()
                    .checkTableVisible(true);
            openPage(CoordinationViewPage.class, authorRequestID)
                    .checkCoordinationName(authorVacancy.getNameId());
        }

        @Test
        @AllureId("28467")
        @DisplayName("Доступ к просмотру Нет")
        public void noAccess() {
            step("Настройка роли", () -> {
                EditRoleRequestModel customRole = EditRoleRequestModel.builder()
                        .record(roleId)
                        .returnRecord(roleId)
                        .hrpacCoordinationPermission(GlobalRolePermissions.AVAILABLE.getValue())
                        .hrpacCoordinationListPermission(CommonRolePermission.ALL.getValue())
                        .hrpacCoordinationDetailPermission(CommonRolePermission.NOT.getValue())
                        .hrpacCoordinationCoordinationType("HRPAC_COORDINATION_REQUESTS")
                        .build();
                new Role(admin).editRole(customRole);
            });
            openPage(user, CoordinationListPage.class)
                    .getCoordinationTable()
                    .checkTableVisible(true);
            openPage(CoordinationViewPage.class, authorRequestID);
            new Alert().checkText("У Вас нет доступа к данной странице. Свяжитесь с вашим системным администратором для получения соответствующих прав.");
            page(CoordinationListPage.class)
                    .getCoordinationTable()
                    .checkTableVisible(true);
        }

        @Test
        @AllureId("28468")
        @DisplayName("Доступ к Просмотру Создатель")
        public void creatorAccess() {
            step("Настройка роли", () -> {
                EditRoleRequestModel customRole = EditRoleRequestModel.builder()
                        .record(roleId)
                        .returnRecord(roleId)
                        .hrpacCoordinationPermission(GlobalRolePermissions.AVAILABLE.getValue())
                        .hrpacCoordinationListPermission(CommonRolePermission.ALL.getValue())
                        .hrpacCoordinationDetailPermission(CommonRolePermission.CREATOR.getValue())
                        .hrpacCoordinationCoordinationType("HRPAC_COORDINATION_REQUESTS")
                        .build();
                new Role(admin).editRole(customRole);
            });
            openPage(user, CoordinationListPage.class)
                    .getCoordinationTable()
                    .checkTableVisible(true);
            openPage(CoordinationViewPage.class, authorRequestID)
                    .checkCoordinationName(authorVacancy.getNameId());
            openPage(CoordinationViewPage.class, coordinatingRequestID);
            new Alert().checkText("У Вас нет доступа к данной странице. Свяжитесь с вашим системным администратором для получения соответствующих прав.");
            page(CoordinationListPage.class)
                    .getCoordinationTable()
                    .checkTableVisible(true);
        }
    }

    @Ui
    @Nested
    @Epic("Ролевая модель")
    @Feature("Права для согласований")
    @DisplayName("Доступ к Правка")
    class CoordinationEditAccess {
        @BeforeAll
        public static void createTD() {
            new CoordinationApiManager(user).toRevision(authorRequestID);
        }

        @Test
        @AllureId("28470")
        @DisplayName("Доступ к Правке = Доступен")
        public void allAccess() {
            step("Настройка роли", () -> {
                EditRoleRequestModel customRole = EditRoleRequestModel.builder()
                        .record(roleId)
                        .returnRecord(roleId)
                        .hrpacCoordinationPermission(GlobalRolePermissions.AVAILABLE.getValue())
                        .hrpacCoordinationListPermission(CommonRolePermission.ALL.getValue())
                        .hrpacCoordinationDetailPermission(CommonRolePermission.ALL.getValue())
                        .hrpacCoordinationEditPermission(GlobalRolePermissions.AVAILABLE.getValue())
                        .hrpacCoordinationCoordinationType("HRPAC_COORDINATION_REQUESTS")
                        .build();
                new Role(admin).editRole(customRole);
            });
            openPage(user, CoordinationViewPage.class, authorRequestID)
                    .checkCoordinationName(authorVacancy.getNameId())
                    .checkButtonVisible("Редактировать", true)
                    .checkButtonVisible("Отменить", true)
                    .clickButton("Редактировать");
            page(RequestEditPage.class)
                    .checkButtonVisible()
                    .checkBreadCrumbs("Редактирование");
        }

        @Test
        @AllureId("28471")
        @DisplayName("Доступ к Правке = Заблокирован")
        public void noAccess() {
            step("Настройка роли", () -> {
                EditRoleRequestModel customRole = EditRoleRequestModel.builder()
                        .record(roleId)
                        .returnRecord(roleId)
                        .hrpacCoordinationPermission(GlobalRolePermissions.AVAILABLE.getValue())
                        .hrpacCoordinationListPermission(CommonRolePermission.ALL.getValue())
                        .hrpacCoordinationDetailPermission(CommonRolePermission.ALL.getValue())
                        .hrpacCoordinationEditPermission(GlobalRolePermissions.BLOCKED.getValue())
                        .hrpacCoordinationCoordinationType("HRPAC_COORDINATION_REQUESTS")
                        .build();
                new Role(admin).editRole(customRole);
            });
            openPage(user, CoordinationViewPage.class, authorRequestID)
                    .checkCoordinationName(authorVacancy.getNameId())
                    .checkButtonVisible("Редактировать", false)
                    .checkButtonVisible("Отменить", true);
            openPage(RequestEditPage.class, authorRequestID)
                    .checkOldNoAccess();
        }
    }

    @Ui
    @Nested
    @Epic("Ролевая модель")
    @Feature("Права для согласований")
    @DisplayName("Доступ к Перенаправить")
    class CoordinationRedirectAccess {

        @Test
        @AllureId("28472")
        @DisplayName("Доступ к Перенаправить есть")
        public void allAccess() {
            step("Настройка роли", () -> {
                EditRoleRequestModel customRole = EditRoleRequestModel.builder()
                        .record(roleId)
                        .returnRecord(roleId)
                        .hrpacCoordinationPermission(GlobalRolePermissions.AVAILABLE.getValue())
                        .hrpacCoordinationListPermission(CommonRolePermission.ALL.getValue())
                        .hrpacCoordinationDetailPermission(CommonRolePermission.ALL.getValue())
                        .hrpacCoordinationRedirectPermission("HRPAC_COORDINATION_REQUESTS")
                        .hrpacCoordinationCoordinationType("HRPAC_COORDINATION_REQUESTS")
                        .build();
                new Role(admin).editRole(customRole);
                new Recovery(admin).quickRecovery();
                new Recovery(admin).clearRedisCache();
            });
            openPage(user, CoordinationViewPage.class, authorRequestID)
                    .checkCoordinationName(authorVacancy.getNameId())
                    .checkButtonVisible("Перенаправить", true)
                    .clickRedirect()
                    .checkVisible(true);
        }

        @Test
        @AllureId("28473")
        @DisplayName("Доступ к Перенаправить нет")
        public void noAccess() {
            step("Настройка роли", () -> {
                EditRoleRequestModel customRole = EditRoleRequestModel.builder()
                        .record(roleId)
                        .returnRecord(roleId)
                        .hrpacCoordinationPermission(GlobalRolePermissions.AVAILABLE.getValue())
                        .hrpacCoordinationListPermission(CommonRolePermission.ALL.getValue())
                        .hrpacCoordinationDetailPermission(CommonRolePermission.ALL.getValue())
                        .hrpacCoordinationRedirectPermission("")
                        .hrpacCoordinationCoordinationType("HRPAC_COORDINATION_REQUESTS")
                        .build();
                new Role(admin).editRole(customRole);
            });
            openPage(user, CoordinationViewPage.class, authorRequestID)
                    .checkCoordinationName(authorVacancy.getNameId())
                    .checkButtonVisible("Перенаправить", false);
        }
    }

    @Ui
    @Nested
    @Epic("Ролевая модель")
    @Feature("Права для согласований")
    @DisplayName("Доступ к Перенаправить от другого лица")
    class CoordinationRedirectFromAccess {

        @Test
        @AllureId("28478")
        @DisplayName("Доступ к Перенаправить от другого лица есть")
        public void allAccess() {
            step("Настройка роли", () -> {
                EditRoleRequestModel customRole = EditRoleRequestModel.builder()
                        .record(roleId)
                        .returnRecord(roleId)
                        .hrpacCoordinationPermission(GlobalRolePermissions.AVAILABLE.getValue())
                        .hrpacCoordinationListPermission(CommonRolePermission.ALL.getValue())
                        .hrpacCoordinationDetailPermission(CommonRolePermission.ALL.getValue())
                        .hrpacCoordinationRedirectFromPermission("HRPAC_COORDINATION_REQUESTS")
                        .hrpacCoordinationCoordinationType("HRPAC_COORDINATION_REQUESTS")
                        .build();
                new Role(admin).editRole(customRole);
            });
            openPage(user, CoordinationViewPage.class, authorRequestID)
                    .checkCoordinationName(authorVacancy.getNameId())
                    .checkButtonVisible("Перенаправить от другого лица", true)
                    .clickRedirectFromAnotherUser()
                    .checkVisible(true);
        }

        @Test
        @AllureId("28479")
        @DisplayName("Доступа к Перенаправить от другого лица нет")
        public void noAccess() {
            step("Настройка роли", () -> {
                EditRoleRequestModel customRole = EditRoleRequestModel.builder()
                        .record(roleId)
                        .returnRecord(roleId)
                        .hrpacCoordinationPermission(GlobalRolePermissions.AVAILABLE.getValue())
                        .hrpacCoordinationListPermission(CommonRolePermission.ALL.getValue())
                        .hrpacCoordinationDetailPermission(CommonRolePermission.ALL.getValue())
                        .hrpacCoordinationRedirectFromPermission("")
                        .hrpacCoordinationCoordinationType("HRPAC_COORDINATION_REQUESTS")
                        .build();
                new Role(admin).editRole(customRole);
            });
            openPage(user, CoordinationViewPage.class, authorRequestID)
                    .checkCoordinationName(authorVacancy.getNameId())
                    .checkButtonVisible("Перенаправить", false);
        }
    }
}
