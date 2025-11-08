package ru.t1.consulting.talentforce.tests.ui.coordinations.offers;

import io.qameta.allure.AllureId;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.TmsLink;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.parallel.Isolated;
import ru.t1.consulting.talentforce.api.service.administration.coordination.Scenario;
import ru.t1.consulting.talentforce.api.service.candidate.CandidateVacancyApi;
import ru.t1.consulting.talentforce.api.service.coordination.CoordinationApiManager;
import ru.t1.consulting.talentforce.db.model.CandidateModel;
import ru.t1.consulting.talentforce.db.model.UserModel;
import ru.t1.consulting.talentforce.db.model.VacancyModel;
import ru.t1.consulting.talentforce.pages.candidates.CandidateViewPage;
import ru.t1.consulting.talentforce.pages.elements.modalwindows.OfferCoordinationPlanModalWindow;
import ru.t1.consulting.talentforce.pages.elements.modalwindows.candidates.OfferModalWindow;
import ru.t1.consulting.talentforce.pages.elements.tabs.candidates.SelectionStageCandidateTab;
import ru.t1.consulting.talentforce.testdata.entitiesManager.CandidateManager;
import ru.t1.consulting.talentforce.testdata.entitiesManager.CoordinationScenarioManager;
import ru.t1.consulting.talentforce.tests.BaseTest;
import ru.t1.consulting.talentforce.utils.annotation.Ui;

import static com.codeborne.selenide.Selenide.page;
import static ru.t1.consulting.talentforce.steps.LoginSteps.openPage;
import static ru.t1.consulting.talentforce.testdata.entitiesManager.CandidateManager.SelectionStage.OFFER;
import static ru.t1.consulting.talentforce.utils.extentions.UiTestExtension.idRoleAutoRecruiter;

@Ui
@Isolated
@TmsLink("HRCRM-17617")
@Epic("Согласование 3.0")
@Feature("Согласование офферов")
@DisplayName("Форма редактирования оффера в зависимости от статуса")
public class OfferEditFormTest extends BaseTest {

    private static UserModel user;
    private static UserModel recruiter;
    private static UserModel anotherUser;
    private static String salary;
    private static String workingHours;
    private CandidateModel candidate;
    private VacancyModel vacancy;
    private String coordinationId;

    @BeforeAll
    public static void createScenario() {
        scenarioManager.inactiveMainCoordinationScenario(CoordinationScenarioManager.EntityType.OFFER);
        user = userManager.createUser(idRoleAutoRecruiter);
        recruiter = userManager.createUser(idRoleAutoRecruiter);
        anotherUser = userManager.createUser(idRoleAutoRecruiter);
        new Scenario(user).createScenarioTwoStage("Автотестовый_Оффер",
                CoordinationScenarioManager.EntityType.OFFER, "Автотестовый первый этап",
                "Автотестовый второй этап", CoordinationScenarioManager.Operator.AND,
                recruiter.getId(), anotherUser.getId());
        salary = "700 000";
        workingHours = "Гибкий график с продолжительностью 40 часов в неделю";
    }

    @AfterAll
    public static void deleteScenario() {
        scenarioManager.activeMainCoordinationScenario(CoordinationScenarioManager.EntityType.OFFER);
        userManager.deleteUser(user);
        userManager.deleteUser(recruiter);
        userManager.deleteUser(anotherUser);
    }

    @BeforeEach
    public void prepareTD() {
        candidate = candidateManager.createCandidate();
        vacancy = vacancyManager.createVacancy();
        new CandidateVacancyApi(user).addCandidateToVacancy(candidate.getId(), vacancy.getId());
        coordinationId = new CoordinationApiManager(user).createOfferCoordination(candidate, vacancy, "60 000");
    }

    @AfterEach
    public void deleteTD() {
        candidateManager.deleteCandidate(candidate);
        vacancyManager.deleteVacancy(vacancy);
    }

    @Test
    @AllureId("28859")
    @DisplayName("Статус Согласовано")
    public void approveStatus() {
        OfferModalWindow offerModalWindow = openPage(user, CandidateViewPage.class, candidate.getId())
                .openSelectionStagesPanel()
                .openStagesOnVacancy(vacancy)
                .goToStage(OFFER, OfferModalWindow.class);
        offerModalWindow.checkHeader("Перевод на этап оффер");
        offerModalWindow.checkLeftBlockText("Оффер: вывод формы");
        offerModalWindow
                .fillField(OfferModalWindow.OfferFormField.SALARY, salary)
                .fillField(OfferModalWindow.OfferFormField.WORKING_HOURS, workingHours)
                .setSwitcher("Необходимо согласование", true)
                .setSwitcher("Перевод на следующий этап после согласования", true)
                .checkButton("Далее к согласованию", true)
                .clickButton("Далее к согласованию");
        new OfferCoordinationPlanModalWindow()
                .clickButton("Отправить на согласование");
        page(SelectionStageCandidateTab.StageBlock.class)
                .checkCurrentStatus(OFFER, "На согласовании");
        new CoordinationApiManager(recruiter).approve(coordinationId);
        new CoordinationApiManager(anotherUser).approve(coordinationId);

        openPage(CandidateViewPage.class, candidate.getId())
                .openSelectionStagesPanel()
                .openStagesOnVacancy(vacancy)
                .clickLinkAtStage(CandidateManager.SelectionStage.OFFER);
        new OfferModalWindow("Оффер: вывод формы")
                .checkAlertMessage("Согласование оффера в статусе Согласовано, редактирование оффера недоступно, перейти ксогласованию")
                .checkEditableField(OfferModalWindow.OfferFormField.OFFER_TEMPLATE, false)
                .checkEditableField(OfferModalWindow.OfferFormField.SALARY, false)
                .checkEditableField(OfferModalWindow.OfferFormField.SALARY_FOR_TRIAL_PERIOD, false)
                .checkEditableField(OfferModalWindow.OfferFormField.TRIAL_PERIOD, false)
                .checkEditableField(OfferModalWindow.OfferFormField.WORKING_HOURS, false)
                .checkEditableField(OfferModalWindow.OfferFormField.BUSINESS_TRIPS, false)
                .checkButton("Отмена", true);
    }

    @Test
    @AllureId("28860")
    @DisplayName("Статус Отменено")
    public void cancelStatus() {
        OfferModalWindow offerModalWindow = openPage(user, CandidateViewPage.class, candidate.getId())
                .openSelectionStagesPanel()
                .openStagesOnVacancy(vacancy)
                .goToStage(OFFER, OfferModalWindow.class);
        offerModalWindow.checkHeader("Перевод на этап оффер");
        offerModalWindow.checkLeftBlockText("Оффер: вывод формы");
        offerModalWindow
                .fillField(OfferModalWindow.OfferFormField.SALARY, salary)
                .fillField(OfferModalWindow.OfferFormField.WORKING_HOURS, workingHours)
                .setSwitcher("Необходимо согласование", true)
                .setSwitcher("Перевод на следующий этап после согласования", true)
                .checkButton("Далее к согласованию", true)
                .clickButton("Далее к согласованию");
        new OfferCoordinationPlanModalWindow()
                .clickButton("Отправить на согласование");
        page(SelectionStageCandidateTab.StageBlock.class)
                .checkCurrentStatus(OFFER, "На согласовании");

        new CoordinationApiManager(user).cancel(coordinationId);

        openPage(user, CandidateViewPage.class, candidate.getId())
                .openSelectionStagesPanel()
                .openStagesOnVacancy(vacancy)
                .clickLinkAtStage(CandidateManager.SelectionStage.OFFER);
        new OfferModalWindow("Оффер: вывод формы")
                .checkAlertMessage("Согласование оффера в статусе Отменено, редактирование оффера недоступно, перейти ксогласованию")
                .checkEditableField(OfferModalWindow.OfferFormField.OFFER_TEMPLATE, false)
                .checkEditableField(OfferModalWindow.OfferFormField.SALARY, false)
                .checkEditableField(OfferModalWindow.OfferFormField.SALARY_FOR_TRIAL_PERIOD, false)
                .checkEditableField(OfferModalWindow.OfferFormField.TRIAL_PERIOD, false)
                .checkEditableField(OfferModalWindow.OfferFormField.WORKING_HOURS, false)
                .checkEditableField(OfferModalWindow.OfferFormField.BUSINESS_TRIPS, false)
                .checkButton("Отмена", true);
    }

    @Test
    @AllureId("28861")
    @DisplayName("Статус На согласовании")
    public void onApproveStatus() {
        OfferModalWindow offerModalWindow = openPage(user, CandidateViewPage.class, candidate.getId())
                .openSelectionStagesPanel()
                .openStagesOnVacancy(vacancy)
                .goToStage(OFFER, OfferModalWindow.class);
        offerModalWindow.checkHeader("Перевод на этап оффер");
        offerModalWindow.checkLeftBlockText("Оффер: вывод формы");
        offerModalWindow
                .fillField(OfferModalWindow.OfferFormField.SALARY, salary)
                .fillField(OfferModalWindow.OfferFormField.WORKING_HOURS, workingHours)
                .setSwitcher("Необходимо согласование", true)
                .setSwitcher("Перевод на следующий этап после согласования", true)
                .checkButton("Далее к согласованию", true)
                .clickButton("Далее к согласованию");
        new OfferCoordinationPlanModalWindow()
                .clickButton("Отправить на согласование");
        page(SelectionStageCandidateTab.StageBlock.class)
                .checkCurrentStatus(OFFER, "На согласовании");

        openPage(CandidateViewPage.class, candidate.getId())
                .openSelectionStagesPanel()
                .openStagesOnVacancy(vacancy)
                .clickLinkAtStage(CandidateManager.SelectionStage.OFFER);
        new OfferModalWindow("Оффер: вывод формы")
                .checkAlertMessage("Согласование оффера в статусе На согласовании, редактирование оффера недоступно, перейти ксогласованию")
                .checkEditableField(OfferModalWindow.OfferFormField.OFFER_TEMPLATE, false)
                .checkEditableField(OfferModalWindow.OfferFormField.SALARY, false)
                .checkEditableField(OfferModalWindow.OfferFormField.SALARY_FOR_TRIAL_PERIOD, false)
                .checkEditableField(OfferModalWindow.OfferFormField.TRIAL_PERIOD, false)
                .checkEditableField(OfferModalWindow.OfferFormField.WORKING_HOURS, false)
                .checkEditableField(OfferModalWindow.OfferFormField.BUSINESS_TRIPS, false)
                .checkButton("Отмена", true);
    }

    @Test
    @AllureId("28862")
    @DisplayName("Статус Черновик")
    public void draftStatus() {
        OfferModalWindow offerModalWindow = openPage(user, CandidateViewPage.class, candidate.getId())
                .openSelectionStagesPanel()
                .openStagesOnVacancy(vacancy)
                .goToStage(OFFER, OfferModalWindow.class);
        offerModalWindow.checkHeader("Перевод на этап оффер");
        offerModalWindow.checkLeftBlockText("Оффер: вывод формы");
        offerModalWindow
                .fillField(OfferModalWindow.OfferFormField.SALARY, salary)
                .fillField(OfferModalWindow.OfferFormField.WORKING_HOURS, workingHours)
                .setSwitcher("Необходимо согласование", true)
                .setSwitcher("Перевод на следующий этап после согласования", true)
                .checkButton("Далее к согласованию", true)
                .clickButton("Далее к согласованию");
        new OfferCoordinationPlanModalWindow()
                .clickButton("Сохранить как черновик")
                .checkVisible(false);

        openPage(CandidateViewPage.class, candidate.getId())
                .openSelectionStagesPanel()
                .openStagesOnVacancy(vacancy)
                .clickLinkAtStage(CandidateManager.SelectionStage.OFFER);
        new OfferModalWindow("Оффер: вывод формы")
                .checkAlertMessage("Согласование оффера в статусе Черновик, перейти ксогласованию")
                .checkEditableField(OfferModalWindow.OfferFormField.OFFER_TEMPLATE, true)
                .checkEditableField(OfferModalWindow.OfferFormField.SALARY, true)
                .checkEditableField(OfferModalWindow.OfferFormField.SALARY_FOR_TRIAL_PERIOD, true)
                .checkEditableField(OfferModalWindow.OfferFormField.TRIAL_PERIOD, true)
                .checkEditableField(OfferModalWindow.OfferFormField.WORKING_HOURS, true)
                .checkEditableField(OfferModalWindow.OfferFormField.BUSINESS_TRIPS, true)
                .checkButton("Далее к согласованию", true)
                .checkButton("Отмена", true);
    }

    @Test
    @AllureId("28863")
    @DisplayName("Статус На доработке")
    public void onRevisionStatus() {
        OfferModalWindow offerModalWindow = openPage(user, CandidateViewPage.class, candidate.getId())
                .openSelectionStagesPanel()
                .openStagesOnVacancy(vacancy)
                .goToStage(OFFER, OfferModalWindow.class);
        offerModalWindow.checkHeader("Перевод на этап оффер");
        offerModalWindow.checkLeftBlockText("Оффер: вывод формы");
        offerModalWindow
                .fillField(OfferModalWindow.OfferFormField.SALARY, salary)
                .fillField(OfferModalWindow.OfferFormField.WORKING_HOURS, workingHours)
                .setSwitcher("Необходимо согласование", true)
                .setSwitcher("Перевод на следующий этап после согласования", true)
                .checkButton("Далее к согласованию", true)
                .clickButton("Далее к согласованию");
        new OfferCoordinationPlanModalWindow()
                .clickButton("Отправить на согласование");
        page(SelectionStageCandidateTab.StageBlock.class)
                .checkCurrentStatus(OFFER, "На согласовании");

        new CoordinationApiManager(recruiter).toRevision(coordinationId);

        openPage(CandidateViewPage.class, candidate.getId())
                .openSelectionStagesPanel()
                .openStagesOnVacancy(vacancy)
                .clickLinkAtStage(CandidateManager.SelectionStage.OFFER);
        new OfferModalWindow("Оффер: вывод формы")
                .checkAlertMessage("Согласование оффера в статусе На доработке, перейти ксогласованию")
                .checkEditableField(OfferModalWindow.OfferFormField.OFFER_TEMPLATE, true)
                .checkEditableField(OfferModalWindow.OfferFormField.SALARY, true)
                .checkEditableField(OfferModalWindow.OfferFormField.SALARY_FOR_TRIAL_PERIOD, true)
                .checkEditableField(OfferModalWindow.OfferFormField.TRIAL_PERIOD, true)
                .checkEditableField(OfferModalWindow.OfferFormField.WORKING_HOURS, true)
                .checkEditableField(OfferModalWindow.OfferFormField.BUSINESS_TRIPS, true)
                .checkButton("Далее к согласованию", true)
                .checkButton("Отмена", true);
    }

    @Test
    @AllureId("28864")
    @DisplayName("Статус Отклонено")
    public void rejectStatus() {
        OfferModalWindow offerModalWindow = openPage(user, CandidateViewPage.class, candidate.getId())
                .openSelectionStagesPanel()
                .openStagesOnVacancy(vacancy)
                .goToStage(OFFER, OfferModalWindow.class);
        offerModalWindow.checkHeader("Перевод на этап оффер");
        offerModalWindow.checkLeftBlockText("Оффер: вывод формы");
        offerModalWindow
                .fillField(OfferModalWindow.OfferFormField.SALARY, salary)
                .fillField(OfferModalWindow.OfferFormField.WORKING_HOURS, workingHours)
                .setSwitcher("Необходимо согласование", true)
                .setSwitcher("Перевод на следующий этап после согласования", true)
                .checkButton("Далее к согласованию", true)
                .clickButton("Далее к согласованию");
        new OfferCoordinationPlanModalWindow()
                .clickButton("Отправить на согласование");
        page(SelectionStageCandidateTab.StageBlock.class)
                .checkCurrentStatus(OFFER, "На согласовании");

        new CoordinationApiManager(recruiter).reject(coordinationId);

        openPage(CandidateViewPage.class, candidate.getId())
                .openSelectionStagesPanel()
                .openStagesOnVacancy(vacancy)
                .clickLinkAtStage(CandidateManager.SelectionStage.OFFER);
        new OfferModalWindow("Оффер: вывод формы")
                .checkAlertMessage("Согласование оффера в статусе Отклонено, редактирование оффера недоступно, перейти ксогласованию")
                .checkEditableField(OfferModalWindow.OfferFormField.OFFER_TEMPLATE, false)
                .checkEditableField(OfferModalWindow.OfferFormField.SALARY, false)
                .checkEditableField(OfferModalWindow.OfferFormField.SALARY_FOR_TRIAL_PERIOD, false)
                .checkEditableField(OfferModalWindow.OfferFormField.TRIAL_PERIOD, false)
                .checkEditableField(OfferModalWindow.OfferFormField.WORKING_HOURS, false)
                .checkEditableField(OfferModalWindow.OfferFormField.BUSINESS_TRIPS, false)
                .checkButton("Отмена", true);
    }

    @Test
    @AllureId("28865")
    @DisplayName("Статус Не подтверждено")
    public void noConfirmedStatus() {
        OfferModalWindow offerModalWindow = openPage(user, CandidateViewPage.class, candidate.getId())
                .openSelectionStagesPanel()
                .openStagesOnVacancy(vacancy)
                .goToStage(OFFER, OfferModalWindow.class);
        offerModalWindow.checkHeader("Перевод на этап оффер");
        offerModalWindow.checkLeftBlockText("Оффер: вывод формы");
        offerModalWindow
                .fillField(OfferModalWindow.OfferFormField.SALARY, salary)
                .fillField(OfferModalWindow.OfferFormField.WORKING_HOURS, workingHours)
                .setSwitcher("Необходимо согласование", true)
                .setSwitcher("Перевод на следующий этап после согласования", true)
                .checkButton("Далее к согласованию", true)
                .clickButton("Далее к согласованию");
        new OfferCoordinationPlanModalWindow()
                .closeWindow();

        openPage(CandidateViewPage.class, candidate.getId())
                .openSelectionStagesPanel()
                .openStagesOnVacancy(vacancy)
                .goToStage(CandidateManager.SelectionStage.OFFER, OfferModalWindow.class);
        new OfferModalWindow("Перевод на этап оффер")
                .setSwitcher("Необходимо согласование", true)
                .fillField(OfferModalWindow.OfferFormField.OFFER_TEMPLATE, "Основной оффер")
                .fillField(OfferModalWindow.OfferFormField.SALARY, "60 000")
                .fillField(OfferModalWindow.OfferFormField.WORKING_HOURS, "Гибкий график с продолжительностью 40 часов в неделю")
                .clickButton("Далее к согласованию");
    }
}
