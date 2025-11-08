package ru.t1.consulting.talentforce.tests.ui.coordinationRequestForVacancy.creatingRequestCard;

import com.codeborne.selenide.Selenide;
import io.qameta.allure.AllureId;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.TmsLink;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.parallel.Isolated;
import ru.t1.consulting.talentforce.db.model.RequestModel;
import ru.t1.consulting.talentforce.db.model.UserModel;
import ru.t1.consulting.talentforce.pages.requestModule.CoordinationPlanDetailViewPage;
import ru.t1.consulting.talentforce.pages.requestModule.CoordinationPlanEditViewPage;
import ru.t1.consulting.talentforce.pages.requestModule.CoordinationPlanEditViewPage.Stage;
import ru.t1.consulting.talentforce.pages.requestModule.CoordinationRequestModulePage;
import ru.t1.consulting.talentforce.testdata.entitiesManager.CoordinationScenarioManager;
import ru.t1.consulting.talentforce.tests.BaseTest;
import ru.t1.consulting.talentforce.utils.annotation.Priority;
import ru.t1.consulting.talentforce.utils.annotation.PriorityLevel;
import ru.t1.consulting.talentforce.utils.annotation.Ui;
import ru.t1.consulting.talentforce.utils.extentions.UiTestExtension;

import static com.codeborne.selenide.Selenide.page;
import static io.qameta.allure.Allure.step;
import static org.assertj.core.api.Assertions.assertThat;
import static ru.t1.consulting.talentforce.pages.vacancies.VacancyEditPage.VacancyFormField.*;
import static ru.t1.consulting.talentforce.steps.LoginSteps.openPage;

@Ui
@Isolated
//@ResourceLock("requestPlan")
@TmsLink("HRCRM-7638")
@Priority(PriorityLevel.VERY_HIGH)
@Epic("Согласование заявки на вакансию")
@Feature("Создание заявки на вакансию")
@DisplayName("Создание плана согласования")
public class CreatingCoordinationPlanTest extends BaseTest {

    private final String requirement = "Отличный работник.";
    private UserModel user;
    private UserModel recruiter;
    private String title;
    private String projectDirectorName;
    private String lineManagerName;

    @BeforeEach
    public void prepareTD() {
        scenarioManager.inactiveMainCoordinationScenario(CoordinationScenarioManager.EntityType.REQUEST);
        sql.getSQLCoordination().deleteNotConfirmedRequest();
        user = userManager.createUser(UiTestExtension.idRoleAutoRecruiter);
        recruiter = userManager.createUser(UiTestExtension.idRoleAutoRecruiter);
        title = sql.getSQLVacancies().getRandomTitleVacancy().getName();
        UserModel projectDirector = sql.getNameUserTest();
        projectDirectorName = projectDirector.getFirst_name() + " " + projectDirector.getLast_name();
        UserModel lineManager = sql.getNameUserTest();
        lineManagerName = lineManager.getFirst_name() + " " + lineManager.getLast_name();
    }

    @AfterEach
    public void afterEach() {
        userManager.deleteUser(user);
        userManager.deleteUser(recruiter);
        scenarioManager.activeMainCoordinationScenario(CoordinationScenarioManager.EntityType.REQUEST);
    }

    @Test
    @AllureId("849")
    @DisplayName("ТК1. Создание плана согласования")
    public void creatingCoordinationPlan() {
        step("Подготовка ТД", () -> {
            openPage(user, CoordinationRequestModulePage.class)
                    .clickCreateButton()
                    .fillField(TITLE, title).checkRequiredField(TITLE, true)
                    .fillField(REASON, "Замена")
                    .fillField(DEMANDS, requirement)
                    .fillField(PROJECT_DIRECTOR, projectDirectorName)
                    .fillField(LINE_MANAGER, lineManagerName)
                    .clickFurther();
        });
        new CoordinationPlanDetailViewPage()
                .clickCreateCoordinationPlan().getStage(0)
                .checkAgreementOrder("Каждый из этапа").getPlan()
                .checkDeadlineForStage(false)
                .switchDeadlineForStage(true)
                .checkDeadlineForStage(true)
                .getStage(0)
                .fillField("Срок в раб. дн.", "3")
                .fillField("Название", "Автотестовый план")
                .getCoordinator(0)
                .checkTypeOfCoordinator("Сотрудник")
                .selectCoordinator("Admin Administrator").getStage(0)
                .addCoordinator()
                .checkCoordinatorsCount(2).getCoordinator(1)
                .checkCoordinatorDeleteButton(true)
                .selectTypeOfCoordinator("Связанная запись")
                .selectCoordinator(LINE_MANAGER.getName()).getPlan()
                .clickSave()
                .checkCoordinationPlan();
    }

    @Test
    @AllureId("1268")
    @DisplayName("ТК2. Негативные проверки при создании плана согласования")
    public void creatingCoordinationPlanNegativeChecks() {
        step("Подготовка ТД", () -> {
            openPage(user, CoordinationRequestModulePage.class)
                    .clickCreateButton()
                    .fillField(TITLE, title).checkRequiredField(TITLE, true)
                    .fillField(REASON, "Замена")
                    .fillField(DEMANDS, requirement)
                    .fillField(PROJECT_DIRECTOR, projectDirectorName)
                    .fillField(LINE_MANAGER, lineManagerName)
                    .clickFurther();
        });
        new CoordinationPlanDetailViewPage()
                .clickCreateCoordinationPlan()
                .checkDeadlineForStage(false)
                .switchDeadlineForStage(true)
                .checkDeadlineForStage(true)
                .clickButton("Сохранить")
                .checkHighlightingRequiredFields()
                .clickCancel()
                .checkModuleTitle();
    }

    @Test
    @AllureId("1295")
    @DisplayName("ТК3. Восстановление заявки после потери сессии на 2ом шаге")
    public void restoringAfterLossOfSession() {
        step("Подготовка ТД", () -> {
            scenarioManager.createScenario("Автотестовый первый этап", user.getId(), recruiter);
            openPage(user, CoordinationRequestModulePage.class)
                    .clickCreateButton()
                    .fillField(TITLE, title).checkRequiredField(TITLE, true)
                    .fillField(REASON, "Замена")
                    .fillField(DEMANDS, requirement)
                    .fillField(PROJECT_DIRECTOR, projectDirectorName)
                    .fillField(LINE_MANAGER, lineManagerName)
                    .clickFurther();
        });
        new CoordinationPlanDetailViewPage()
                .checkCoordinationPlan();
        Selenide.closeWindow();
        Selenide.switchTo().window(0);
        openPage(CoordinationRequestModulePage.class)
                .clickCreateButton()
                .checkField(TITLE, title, true)
                .checkField(REASON, "Замена", true)
                .checkField(DEMANDS, requirement, true)
                .checkField(PROJECT_DIRECTOR, projectDirectorName, true)
                .checkField(LINE_MANAGER, lineManagerName, true)
                .clickFurther()
                .checkCoordinationPlan();
    }

    @Test
    @AllureId("845")
    @DisplayName("ТК4. Кнопка Отменить на 2ом шаге")
    public void cancelCreationRequest() {
        step("Подготовка ТД", () -> {
            scenarioManager.createScenario("Автотестовый первый этап", user.getId(), recruiter);
            openPage(user, CoordinationRequestModulePage.class)
                    .clickCreateButton()
                    .fillField(TITLE, title).checkRequiredField(TITLE, true)
                    .fillField(REASON, "Замена")
                    .fillField(DEMANDS, requirement)
                    .fillField(PROJECT_DIRECTOR, projectDirectorName)
                    .fillField(LINE_MANAGER, lineManagerName)
                    .clickFurther();
        });
        RequestModel request = sql.getSQLCoordination().getLastCoordinationRequest();
        assertThat(request.getDeleted()).isEqualTo(false);
        new CoordinationPlanDetailViewPage()
                .clickButton("Отменить");
        page(CoordinationRequestModulePage.class)
                .checkSwitchRequireAction();
        request = sql.getSQLCoordination().getCoordinationRequest(request.getId());
        assertThat(request.getDeleted()).isEqualTo(true);
    }

    @Test
    @AllureId("1261")
    @DisplayName("ТК5. Просмотр плана согласования при его отсутствии")
    public void viewCoordinationPlanInItsAbsence() {
        step("Подготовка ТД", () -> {
            openPage(user, CoordinationRequestModulePage.class)
                    .clickCreateButton()
                    .fillField(TITLE, title).checkRequiredField(TITLE, true)
                    .fillField(REASON, "Замена")
                    .fillField(DEMANDS, requirement)
                    .clickFurther();
        });
        new CoordinationPlanDetailViewPage()
                .checkAbsenceOfPlan();
    }

    @Test
    @AllureId("854")
    @DisplayName("ТК6. Просмотр плана согласования")
    public void viewCoordinationPlan() {
        step("Подготовка ТД", () -> {
            scenarioManager.createScenarioWithTwoStages("Автотестовый", user.getId(), recruiter);
            openPage(user, CoordinationRequestModulePage.class)
                    .clickCreateButton()
                    .fillField(TITLE, title).checkRequiredField(TITLE, true)
                    .fillField(REASON, "Замена")
                    .fillField(DEMANDS, requirement)
                    .fillField(PROJECT_DIRECTOR, projectDirectorName)
                    .fillField(LINE_MANAGER, lineManagerName)
                    .clickFurther();
        });
        page(CoordinationPlanDetailViewPage.class)
                .checkCoordinationPlan()
                .checkCountRequestStages(2)
                .getRequestStage(0)
                .checkStageName("Автотестовый первый этап")
                .checkCoordinator(recruiter.getFirst_name() + " " + recruiter.getLast_name())
                .checkTerm("2")
                .checkOperator("Каждый из этапа").getPlan()
                .getRequestStage(1)
                .checkStageName("Автотестовый второй этап")
                .checkCoordinator(lineManagerName, projectDirectorName)
                .checkTerm("4")
                .checkOperator("Любой из этапа").getPlan()
                .checkButton("Отменить")
                .checkButton("Назад к редактированию")
                .checkButton("Сохранить как черновик")
                .checkButton("Отправить на согласование");
    }

    @Test
    @AllureId("1264")
    @DisplayName("ТК7. Просмотр плана согласования при отсутствии согласующего")
    public void viewCoordinationPlanInAbsenceOfCoordinator() {
        step("Подготовка ТД", () -> {
            scenarioManager.createScenarioWithTwoStages("Автотестовый", user.getId(), recruiter);
            openPage(user, CoordinationRequestModulePage.class)
                    .clickCreateButton()
                    .fillField(TITLE, title).checkRequiredField(TITLE, true)
                    .fillField(REASON, "Замена")
                    .fillField(DEMANDS, requirement)
                    .fillField(PROJECT_DIRECTOR, projectDirectorName)
                    .clickFurther();
        });
        new CoordinationPlanDetailViewPage()
                .checkCoordinationPlan()
                .getRequestStage(1)
                .checkAbsenceOfCoordinator(LINE_MANAGER.getName());
    }

    @Test
    @AllureId("1265")
    @DisplayName("ТК8. Редактирование плана согласования")
    public void editCoordinationPlan() {
        step("Подготовка ТД", () -> {
            scenarioManager.createScenarioWithTwoStages("Автотестовый", user.getId(), recruiter);
            openPage(user, CoordinationRequestModulePage.class)
                    .clickCreateButton()
                    .checkRequestFormName("Создание заявки")
                    .fillField(TITLE, title).checkRequiredField(TITLE, true)
                    .fillField(REASON, "Замена")
                    .fillField(DEMANDS, requirement)
                    .fillField(PROJECT_DIRECTOR, projectDirectorName)
                    .clickFurther();
        });
        Stage secondStage = new Stage(1);
        int numberAbsenceOfCoordinator = page(CoordinationPlanDetailViewPage.class)
                .checkCoordinationPlan().getRequestStage(1)
                .getNumber("Линейный руководитель");
        page(CoordinationPlanDetailViewPage.class)
                .clickEditCoordinationPlan()
                .checkCountRequestStages(2)
                .getStage(1)
                .checkCountCoordinators(2)
                .getCoordinator(numberAbsenceOfCoordinator, secondStage)
                .checkCoordinator("")
                .deleteCoordinator();
        page(CoordinationPlanEditViewPage.class)
                .getStage(1)
                .checkCountCoordinators(1)
                .getCoordinator(0, secondStage)
                .checkCoordinator(PROJECT_DIRECTOR.getName())
                .getStage(1)
                .deleteStage()
                .checkCountRequestStages(1)
                .switchDeadlineForStage(true)
                .getStage(0)
                .checkTerm("")
                .addCoordinator()
                .getCoordinator(1)
                .selectCoordinator(projectDirectorName).getPlan()
                .switchDeadlineForStage(false)
                .clickSave()
                .checkCountRequestStages(1)
                .getRequestStage(0)
                .checkStageName("Автотестовый первый этап")
                .checkCoordinator(recruiter.getFirst_name() + " " + recruiter.getLast_name(), projectDirectorName)
                .checkTerm("")
                .checkOperator("Каждый из этапа");
    }
}
