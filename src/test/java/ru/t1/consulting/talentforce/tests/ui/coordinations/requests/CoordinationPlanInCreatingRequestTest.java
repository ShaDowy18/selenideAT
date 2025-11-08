package ru.t1.consulting.talentforce.tests.ui.coordinations.requests;

import io.qameta.allure.*;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.parallel.Isolated;
import ru.t1.consulting.talentforce.api.schema.coordination.request.VacancyRequestModel;
import ru.t1.consulting.talentforce.api.service.administration.coordination.Scenario;
import ru.t1.consulting.talentforce.api.service.coordination.CoordinationApiManager;
import ru.t1.consulting.talentforce.db.model.UserModel;
import ru.t1.consulting.talentforce.pages.coordinations.CoordinationPlanEditPage;
import ru.t1.consulting.talentforce.pages.coordinations.CoordinationPlanViewPage;
import ru.t1.consulting.talentforce.pages.coordinations.RequestViewPage;
import ru.t1.consulting.talentforce.pages.coordinations.RequestsListPage;
import ru.t1.consulting.talentforce.pages.elements.Alert;
import ru.t1.consulting.talentforce.pages.elements.modalwindows.ModalWindow;
import ru.t1.consulting.talentforce.testdata.entitiesManager.CoordinationScenarioManager;
import ru.t1.consulting.talentforce.tests.BaseTest;
import ru.t1.consulting.talentforce.utils.annotation.Ui;

import static ru.t1.consulting.talentforce.pages.vacancies.VacancyEditPage.VacancyFormField.*;
import static ru.t1.consulting.talentforce.steps.LoginSteps.openPage;
import static ru.t1.consulting.talentforce.testdata.entitiesManager.CoordinationScenarioManager.EntityType.REQUEST;
import static ru.t1.consulting.talentforce.utils.extentions.UiTestExtension.idRoleAutoRecruiter;

@Ui
@Isolated
@Owner("svfedorov")
@TmsLink("HRCRM-13791")
@Epic("Согласование 3.0")
@Feature("Согласование заявок")
@DisplayName("План согласования")
public class CoordinationPlanInCreatingRequestTest extends BaseTest {

    private VacancyRequestModel vacancyRequest;
    private UserModel user;
    private UserModel recruiter;

    @BeforeEach
    public void preparedTD() {
        user = userManager.createUser(idRoleAutoRecruiter);
        recruiter = userManager.createUser(idRoleAutoRecruiter);
        scenarioManager.inactiveMainCoordinationScenario(CoordinationScenarioManager.EntityType.REQUEST);
        new Scenario(user).createScenarioTwoStage("Автотестовый_Вакансия", REQUEST,
                "Автотестовый первый этап", "Автотестовый второй этап",
                CoordinationScenarioManager.Operator.AND, 1,
                CoordinationScenarioManager.RelatedEntry.PROJECT_DIRECTOR, CoordinationScenarioManager.RelatedEntry.LINE_MANAGER);
//        scenarioManager.createScenarioWithTwoStages("Автотестовый", user.getId(), recruiter, 2, 4);
        vacancyRequest = new CoordinationApiManager().generateTDForRequest(user, recruiter);
    }

    @AfterEach
    public void deleteTD() {
        userManager.deleteUser(user);
        userManager.deleteUser(recruiter);
        scenarioManager.activeMainCoordinationScenario(CoordinationScenarioManager.EntityType.REQUEST);
    }

    @Test
    @AllureId("28976")
    @DisplayName("Кнопка Отменить")
    public void cancelCreationRequest() {
        openPage(user, RequestsListPage.class)
                .clickCreateButton()
                .fillField(TITLE, vacancyRequest.getNameId())
                .fillField(BUSINESS_UNIT, vacancyRequest.getBusinessUnitId())
                .fillField(CUSTOM_NAME, "Номер вакансии: " + sql.getSQLVacancies().getTotalVacancyCount() + 1)
                .fillField(DEPARTMENT, vacancyRequest.getDepartmentId())
                .fillField(PROJECT, vacancyRequest.getProject())
                .fillField(LOCATION, vacancyRequest.getLocation())
                .fillField(DEMANDS, vacancyRequest.getDemands())
                .fillField(REASON, vacancyRequest.getReasonForOpening())
                .clickFurther()
                .clickButton("Отменить", ModalWindow.class)
                .checkHeader("Отменить согласование заявки?")
                .checkText("При отмене заявки она будет удалена из системы")
                .checkButtonClickable("Назад", true)
                .checkButtonClickable("Сохранить как черновик", true)
                .checkButtonClickable("Подтвердить", true)
                .clickButton("Назад", CoordinationPlanViewPage.class)
                .checkCoordinationPlan()
                .clickButton("Отменить", ModalWindow.class)
                .clickButton("Подтвердить", RequestsListPage.class)
                .checkVisiblePage();
    }

    @Test
    @AllureId("28640")
    @DisplayName("Проверка появления скролла на странице просмотра\\редактирования плана")
    public void checkingPlanScroll() {
        scenarioManager.deleteScenario();
        scenarioManager.createScenarioSixStages("АТ", user.getId(), recruiter, 2, 4);
        openPage(user, RequestsListPage.class)
                .clickCreateButton()
                .fillField(TITLE, vacancyRequest.getNameId())
                .fillField(BUSINESS_UNIT, vacancyRequest.getBusinessUnitId())
                .fillField(CUSTOM_NAME, "Номер вакансии: " + sql.getSQLVacancies().getTotalVacancyCount() + 1)
                .fillField(DEPARTMENT, vacancyRequest.getDepartmentId())
                .fillField(PROJECT, vacancyRequest.getProject())
                .fillField(LOCATION, vacancyRequest.getLocation())
                .fillField(DEMANDS, vacancyRequest.getDemands())
                .fillField(REASON, vacancyRequest.getReasonForOpening())
                .clickFurther()
                .checkCountRequestStages(6)
                .checkScrolling()
                .clickButton("Редактировать план", CoordinationPlanEditPage.class)
                .checkScrolling()
                .checkButton("Добавить этап");
    }

    @Test
    @AllureId("28549")
    @DisplayName("Просмотр плана согласования при отсутствии согласующего")
    public void checkAbsenceCoordinator() {
        openPage(user, RequestsListPage.class)
                .clickCreateButton()
                .fillField(TITLE, vacancyRequest.getNameId())
                .fillField(BUSINESS_UNIT, vacancyRequest.getBusinessUnitId())
                .fillField(CUSTOM_NAME, "Номер вакансии: " + sql.getSQLVacancies().getTotalVacancyCount() + 1)
                .fillField(DEPARTMENT, vacancyRequest.getDepartmentId())
                .fillField(PROJECT, vacancyRequest.getProject())
                .fillField(LOCATION, vacancyRequest.getLocation())
                .fillField(DEMANDS, vacancyRequest.getDemands())
                .fillField(REASON, vacancyRequest.getReasonForOpening())
                .clickFurther()
                .getStage(0)
                .checkAbsenceOfCoordinator("Директор проекта/Руководитель проекта")
                .getPlan()
                .clickButton("Отправить на согласование", RequestViewPage.class);
        new Alert().checkVisible().checkAlert("Отсутствует выбранный пользователь в поле \"Согласующий\"", false);
    }

    @Test
    @AllureId("28999")
    @DisplayName("Добавление этапа после проверки на валидацию в поле \"Срок в раб. дн.\"")
    public void checkValidationTermField() {
        openPage(user, RequestsListPage.class)
                .clickCreateButton()
                .fillField(TITLE, vacancyRequest.getNameId())
                .fillField(BUSINESS_UNIT, vacancyRequest.getBusinessUnitId())
                .fillField(CUSTOM_NAME, "Номер вакансии: " + sql.getSQLVacancies().getTotalVacancyCount() + 1)
                .fillField(DEPARTMENT, vacancyRequest.getDepartmentId())
                .fillField(PROJECT, vacancyRequest.getProject())
                .fillField(LOCATION, vacancyRequest.getLocation())
                .fillField(DEMANDS, vacancyRequest.getDemands())
                .fillField(REASON, vacancyRequest.getReasonForOpening())
                .fillField(PROJECT_DIRECTOR, vacancyRequest.getProjectDirectorName())
                .fillField(LINE_MANAGER, vacancyRequest.getLineManagerName())
                .clickFurther()
                .clickButton("Редактировать план", CoordinationPlanEditPage.class)
                .switchDeadlineForStage(true)
                .getStage("Автотестовый второй этап")
                .clearField("Срок в раб. дн.")
                .getPlan()
                .clickButton("Сохранить", CoordinationPlanEditPage.class)
                .checkBreadCrumbs()
                .getStage("Автотестовый второй этап")
                .checkFieldValidation("Срок в раб. дн.")
                .getPlan()
                .clickButton("Добавить этап", CoordinationPlanEditPage.class)
                .getStage("Автотестовый второй этап")
                .checkFieldsVisible();
    }

    @Test
    @AllureId("28524")
    @DisplayName("Редактирование плана согласования")
    public void editingPlan() {
        openPage(user, RequestsListPage.class)
                .clickCreateButton()
                .fillField(TITLE, vacancyRequest.getNameId())
                .fillField(BUSINESS_UNIT, vacancyRequest.getBusinessUnitId())
                .fillField(CUSTOM_NAME, "Номер вакансии: " + sql.getSQLVacancies().getTotalVacancyCount() + 1)
                .fillField(DEPARTMENT, vacancyRequest.getDepartmentId())
                .fillField(PROJECT, vacancyRequest.getProject())
                .fillField(LOCATION, vacancyRequest.getLocation())
                .fillField(DEMANDS, vacancyRequest.getDemands())
                .fillField(REASON, vacancyRequest.getReasonForOpening())
                .fillField(PROJECT_DIRECTOR, vacancyRequest.getProjectDirectorName())
                .clickFurther()

                .getStage(1)
                .checkAbsenceOfCoordinator("Линейный руководитель")
                .getPlan()
                .clickButton("Редактировать план", CoordinationPlanEditPage.class)
                .checkBreadCrumbs()
                .switchDeadlineForStage(true)
                .clickButton("Сохранить", CoordinationPlanEditPage.class)
                .getStage("Автотестовый второй этап")
                .checkFieldValidation()
                .getCoordinator(1)
                .deleteCoordinator();
        CoordinationPlanEditPage.Stage secondStage = new CoordinationPlanEditPage.Stage("Автотестовый второй этап");
        CoordinationPlanEditPage.Stage firstStage = secondStage
                .getCoordinator(0, secondStage)
                .checkCoordinator("Директор проекта/Руководитель проекта")
                .getPlan()
                .getStage("Автотестовый второй этап")
                .deleteStage()
                .checkCountRequestStages(1)
                .switchDeadlineForStage(false)
                .getStage("Автотестовый первый этап");
        firstStage.checkTermAvailable(false)
                .addCoordinator()
                .getCoordinator(1, firstStage)
                .selectCoordinator(recruiter.getLast_name() + " " + recruiter.getFirst_name())
                .getPlan()
                .clickButton("Сохранить", CoordinationPlanViewPage.class)
                .checkCountRequestStages(1)
                .getStage(1)
                .checkCoordinator(vacancyRequest.projectDirectorName,
                        recruiter.getLast_name() + " " + recruiter.getFirst_name());
    }
}