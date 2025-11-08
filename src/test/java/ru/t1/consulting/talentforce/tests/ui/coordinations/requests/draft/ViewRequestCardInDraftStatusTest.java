package ru.t1.consulting.talentforce.tests.ui.coordinations.requests.draft;

import io.qameta.allure.AllureId;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.TmsLink;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.parallel.Isolated;
import ru.t1.consulting.talentforce.api.schema.vacancy.VacancyRequestModel;
import ru.t1.consulting.talentforce.api.service.coordination.CoordinationApiManager;
import ru.t1.consulting.talentforce.db.model.UserModel;
import ru.t1.consulting.talentforce.pages.coordinations.CoordinationPlanViewPage;
import ru.t1.consulting.talentforce.pages.coordinations.RequestEditPage;
import ru.t1.consulting.talentforce.pages.coordinations.RequestViewPage;
import ru.t1.consulting.talentforce.pages.coordinations.RequestsListPage;
import ru.t1.consulting.talentforce.pages.elements.tabs.CoordinationPlanTab;
import ru.t1.consulting.talentforce.pages.elements.tabs.MainNavigationSidebar;
import ru.t1.consulting.talentforce.pages.vacancies.VacancyEditPage;
import ru.t1.consulting.talentforce.testdata.entitiesManager.CoordinationScenarioManager;
import ru.t1.consulting.talentforce.tests.BaseTest;
import ru.t1.consulting.talentforce.utils.annotation.Ui;

import static com.codeborne.selenide.Selenide.page;
import static com.codeborne.selenide.Selenide.sleep;
import static io.qameta.allure.Allure.step;
import static ru.t1.consulting.talentforce.pages.vacancies.VacancyEditPage.VacancyFormField.*;
import static ru.t1.consulting.talentforce.steps.LoginSteps.openPage;
import static ru.t1.consulting.talentforce.utils.extentions.UiTestExtension.idRoleAutoRecruiter;

@Ui
@Isolated
@TmsLink("HRCRM-9776")
@TmsLink("HRCRM-13791")
@Epic("Согласование 3.0")
@Feature("Согласование заявок")
@DisplayName("Заявка в статусе Черновик")
public class ViewRequestCardInDraftStatusTest extends BaseTest {

    private final String requirement = "Отличный работник.";
    private UserModel user;
    private UserModel recruiter;
    private UserModel projectDirector;
    private UserModel lineManager;
    private String title;
    private String projectDirectorName;
    private String lineManagerName;
    private String requestId;

    @BeforeEach
    public void prepareTD() {
        scenarioManager.inactiveMainCoordinationScenario(CoordinationScenarioManager.EntityType.REQUEST);
        sql.getSQLCoordination().deleteNotConfirmedRequest();

        user = userManager.createUser(idRoleAutoRecruiter);
        recruiter = userManager.createUser(idRoleAutoRecruiter);
        scenarioManager.createScenarioWithTwoStages("Автотестовый сценарий", user.getId(), recruiter);
        requestId = new CoordinationApiManager(user).createVacancyRequest(user, recruiter);
        new CoordinationApiManager(user).saveDraft(requestId);

        title = sql.getSQLVacancies().getRandomTitleVacancy().getName();
        projectDirector = sql.getNameUserTest();
        projectDirectorName = projectDirector.getLast_name() + " " + projectDirector.getFirst_name();
        lineManager = sql.getNameUserTest();
        lineManagerName = lineManager.getLast_name() + " " + lineManager.getFirst_name();
    }

    @AfterEach
    public void afterEach() {
        scenarioManager.activeMainCoordinationScenario(CoordinationScenarioManager.EntityType.REQUEST);
        sql.getSQLCoordination().deleteRequest(requestId);
        userManager.deleteUser(user);
        userManager.deleteUser(recruiter);
    }

//    @Test
    @AllureId("871")
    @Disabled("Требуется актуализация")
    @DisplayName("ТК1. Просмотр заявки в статусе \"Черновик\" без плана")
    public void viewDraftRequestWithoutPlan() {
        VacancyRequestModel vacancyRequestModel = vacancyRequestManager.generateTDForRequest();
        openPage(user, RequestsListPage.class)
                .clickCreateButton()
                .checkBreadCrumbs("Создание")
                .checkButtonVisible()
                .checkFieldVisible(VacancyEditPage.VacancyFormField.TEMPLATE);
        step("Заполнить обязательные поля", () ->
                page(RequestEditPage.class)
                        .fillField(TITLE, vacancyRequestModel.getTitle())
                        .fillField(REASON, vacancyRequestModel.getReason())
                        .fillField(DEMANDS, vacancyRequestModel.getDemands())
                        .fillField(DIRECTOR, vacancyRequestModel.getProjectDirectorName())
                        .fillField(RECRUITER, recruiter.getLast_name() + " " + recruiter.getFirst_name())
                        .fillField(LINE_MANAGER, vacancyRequestModel.getLineManagerName())
        )
                .clickFurther()
                .clickButton("Сохранить как черновик", RequestViewPage.class);
        sleep(1000);
        String reqId = page(RequestViewPage.class).getIdFromUrl();
        scenarioManager.deleteScenario();
        page(MainNavigationSidebar.class)
                .logOut();
        openPage(recruiter, RequestViewPage.class, reqId)
                .openPlanPanel();
        refreshPage();

    }

    @Test
    @AllureId("873")
    @DisplayName("ТК2. Просмотр заявки в статусе \"Черновик\" без согласующих")
    public void savingRequestAsDraftWithoutCoordinators() {
        step("Подготовка ТД", () -> {
            openPage(user, RequestsListPage.class)
                    .clickCreateButton()
                    .fillField(TITLE, title)
                    .fillField(REASON, "Замена")
                    .fillField(DEMANDS, requirement)
                    .fillField(PROJECT_DIRECTOR, projectDirectorName)
                    .clickFurther();
        });
        page(CoordinationPlanViewPage.class)
                .clickButton("Сохранить как черновик", RequestViewPage.class);
        CoordinationPlanTab planPanel = page(RequestViewPage.class)
                .checkStatusCoordination("Черновик")
                .openPlanPanel();
        step("Проверить первый этап", () -> {
            planPanel
                    .checkStageActivity("Автотестовый первый этап", false)
                    .getStage(0)
                    .checkCoordinators(recruiter.getLast_name())
                    .getCoordinator(0)
                    .checkCoordinatorsActivity(false);
        });
        step("Проверить второй этап", () -> {
            planPanel
                    .checkStageActivity("Автотестовый второй этап", false)
                    .getStage(1)
                    .checkCoordinators(projectDirector.getLast_name(), "")
                    .getCoordinator(0)
                    .checkCoordinatorsActivity(false);
        });
    }

    @Test
    @AllureId("874")
    @DisplayName("ТК3. Просмотр заявки в статусе Черновик с планом и согласующими")
    public void savingRequestAsDraftWithPlan() {
        step("Подготовка ТД", () -> {
            openPage(user, RequestsListPage.class)
                    .clickCreateButton()
                    .getFrame(VacancyEditPage.class)
                    .fillField(TITLE, title)
                    .fillField(REASON, "Замена")
                    .fillField(DEMANDS, requirement)
                    .fillField(PROJECT_DIRECTOR, projectDirectorName)
                    .fillField(LINE_MANAGER, lineManagerName)
                    .clickFurther();
        });
        page(CoordinationPlanViewPage.class)
                .clickButton("Сохранить как черновик", RequestViewPage.class);
        CoordinationPlanTab planPanel = page(RequestViewPage.class)
                .checkStatusCoordination("Черновик")
                .openPlanPanel();
        step("Проверить первый этап", () -> {
            planPanel
                    .checkStageActivity("Автотестовый первый этап", false)
                    .getStage(0)
                    .checkTerm("2 раб. дн.")
                    .checkCoordinators(recruiter.getLast_name())
                    .getCoordinator(0)
                    .checkCoordinatorsActivity(false);
        });
        step("Проверить второй этап", () -> {
            CoordinationPlanTab.Stage secondStage = planPanel
                    .checkStageActivity("Автотестовый второй этап", false)
                    .getStage("Автотестовый второй этап");
            secondStage.checkTerm("4 раб. дн.")
                    .checkCoordinators(projectDirector.getLast_name(),
                            lineManager.getLast_name())
                    .getCoordinator(projectDirector)
                    .checkCoordinatorsActivity(false);
            secondStage.getCoordinator(lineManager)
                    .checkCoordinatorsActivity(false);
        });
    }
}
