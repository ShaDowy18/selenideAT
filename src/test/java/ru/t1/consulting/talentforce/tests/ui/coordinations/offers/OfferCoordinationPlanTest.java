package ru.t1.consulting.talentforce.tests.ui.coordinations.offers;

import io.qameta.allure.AllureId;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.TmsLink;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.parallel.Isolated;
import ru.t1.consulting.talentforce.api.service.administration.coordination.Scenario;
import ru.t1.consulting.talentforce.api.service.candidate.CandidateVacancyApi;
import ru.t1.consulting.talentforce.db.model.CandidateModel;
import ru.t1.consulting.talentforce.db.model.UserModel;
import ru.t1.consulting.talentforce.db.model.VacancyModel;
import ru.t1.consulting.talentforce.pages.candidates.CandidateViewPage;
import ru.t1.consulting.talentforce.pages.coordinations.CoordinationListPage;
import ru.t1.consulting.talentforce.pages.elements.Alert;
import ru.t1.consulting.talentforce.pages.elements.modalwindows.ModalWindow;
import ru.t1.consulting.talentforce.pages.elements.modalwindows.OfferCoordinationPlanModalWindow;
import ru.t1.consulting.talentforce.pages.elements.modalwindows.candidates.OfferModalWindow;
import ru.t1.consulting.talentforce.pages.elements.table.CoordinationTable;
import ru.t1.consulting.talentforce.pages.elements.tabs.candidates.SelectionStageCandidateTab;
import ru.t1.consulting.talentforce.testdata.entitiesManager.CoordinationScenarioManager;
import ru.t1.consulting.talentforce.tests.BaseTest;
import ru.t1.consulting.talentforce.utils.annotation.Ui;

import java.util.List;

import static com.codeborne.selenide.Selenide.page;
import static ru.t1.consulting.talentforce.steps.LoginSteps.openPage;
import static ru.t1.consulting.talentforce.testdata.entitiesManager.CandidateManager.SelectionStage.OFFER;
import static ru.t1.consulting.talentforce.utils.extentions.UiTestExtension.idRoleAutoRecruiter;

@Ui
@Isolated
@TmsLink("HRCRM-17617")
@Epic("Согласование 3.0")
@Feature("Согласование офферов")
@DisplayName("План согласования")
public class OfferCoordinationPlanTest extends BaseTest {

    private static UserModel user;
    private UserModel recruiter;
    private UserModel projectDirector;
    private UserModel bUDirector;
    private CandidateModel candidate;
    private VacancyModel vacancy;
    private String salary;
    private String workingHours;

    @BeforeAll
    public static void createScenario() {
        scenarioManager.inactiveMainCoordinationScenario(CoordinationScenarioManager.EntityType.OFFER);
        user = userManager.createUser(idRoleAutoRecruiter);
        new Scenario(user).createScenarioOneStage("Автотестовый_Оффер",
                CoordinationScenarioManager.EntityType.OFFER, "Автотестовый первый этап",
                CoordinationScenarioManager.Operator.AND, 1,
                CoordinationScenarioManager.RelatedEntry.ASSIGNED_USER);
    }

    @AfterAll
    public static void deleteScenario() {
        scenarioManager.activeMainCoordinationScenario(CoordinationScenarioManager.EntityType.OFFER);
        userManager.deleteUser(user);
    }

    @BeforeEach
    public void prepareTD() {
        recruiter = userManager.createUser(idRoleAutoRecruiter);
        projectDirector = userManager.createUser(idRoleAutoRecruiter);
        bUDirector = userManager.createUser(idRoleAutoRecruiter);
        candidate = candidateManager.createCandidate();
        vacancy = vacancyManager.createVacancy();
        vacancyManager.setAssignedUser(vacancy.getId(), recruiter.getId());
        new CandidateVacancyApi(user).addCandidateToVacancy(candidate.getId(), vacancy.getId());
        salary = "60 000";
        workingHours = "Гибкий график с продолжительностью 40 часов в неделю";
    }

    @AfterEach
    public void deleteTD() {
        userManager.deleteUser(recruiter);
        userManager.deleteUser(projectDirector);
        userManager.deleteUser(bUDirector);
        candidateManager.deleteCandidate(candidate);
        vacancyManager.deleteVacancy(vacancy);
    }

    @Test
    @AllureId("28705")
    @DisplayName("Форма просмотра плана при отсутствии согласующих")
    public void viewCoordinationPlanFormAbsenceApprovers() {
        vacancyManager.deleteAssignedUser(vacancy.getId());
        openPage(user, CandidateViewPage.class, candidate.getId())
                .openSelectionStagesPanel()
                .openStagesOnVacancy(vacancy)
                .goToStage(OFFER, OfferModalWindow.class)
                .setSwitcher("Необходимо согласование", true)
                .fillField(OfferModalWindow.OfferFormField.SALARY, salary)
                .fillField(OfferModalWindow.OfferFormField.WORKING_HOURS, workingHours)
                .clickButton("Далее к согласованию");
        OfferCoordinationPlanModalWindow coordinationPlan = new OfferCoordinationPlanModalWindow();
        coordinationPlan.getStage("Автотестовый первый этап")
                .checkAbsenceOfCoordinator("Рекрутер")
                .getPlan()
                .clickButton("Отправить на согласование", OfferCoordinationPlanModalWindow.class)
                .checkVisible(true);
        new Alert().checkVisible().checkAlert("Отсутствует выбранный пользователь в поле \"Согласующий\"",
                false);

    }

    @Test
    @AllureId("28707")
    @DisplayName("Кнопка отправить на согласование")
    public void sendApprovalButton() {
        openPage(user, CandidateViewPage.class, candidate.getId())
                .openSelectionStagesPanel()
                .openStagesOnVacancy(vacancy)
                .goToStage(OFFER, OfferModalWindow.class)
                .setSwitcher("Необходимо согласование", true)
                .fillField(OfferModalWindow.OfferFormField.SALARY, salary)
                .fillField(OfferModalWindow.OfferFormField.WORKING_HOURS, workingHours)
                .clickButton("Далее к согласованию");
        OfferCoordinationPlanModalWindow coordinationPlan = new OfferCoordinationPlanModalWindow();
        coordinationPlan.clickButton("Отправить на согласование", CandidateViewPage.class);
        coordinationPlan.checkVisible(false);

        page(SelectionStageCandidateTab.StageBlock.class)
                .checkCurrentStatus(OFFER, "На согласовании");
        openPage(CoordinationListPage.class)
                .searchCoordination(candidate.getName())
                .getCoordinationTable()
                .checkListValues(CoordinationTable.CoordinationTableColumns.TYPE, List.of("Офферы"));
    }

    @Test
    @AllureId("28708")
    @DisplayName("Кнопка сохранить как черновик")
    public void saveAsDraftButton() {
        openPage(user, CandidateViewPage.class, candidate.getId())
                .openSelectionStagesPanel()
                .openStagesOnVacancy(vacancy)
                .goToStage(OFFER, OfferModalWindow.class)
                .setSwitcher("Необходимо согласование", true)
                .fillField(OfferModalWindow.OfferFormField.SALARY, salary)
                .fillField(OfferModalWindow.OfferFormField.WORKING_HOURS, workingHours)
                .clickButton("Далее к согласованию");
        OfferCoordinationPlanModalWindow coordinationPlan = new OfferCoordinationPlanModalWindow();
        coordinationPlan.clickButton("Сохранить как черновик", CandidateViewPage.class);
        coordinationPlan.checkVisible(false);

        page(SelectionStageCandidateTab.StageBlock.class)
                .checkCurrentStage(OFFER);
        openPage(CoordinationListPage.class)
                .searchCoordination(candidate.getName())
                .getCoordinationTable()
                .checkListValues(CoordinationTable.CoordinationTableColumns.TYPE, List.of("Офферы"))
                .checkListValues(CoordinationTable.CoordinationTableColumns.STATUS,
                        List.of("Черновик"));

    }

    @Test
    @AllureId("28709")
    @DisplayName("Кнопка Назад к редактированию")
    public void backToEditButton() {
        openPage(user, CandidateViewPage.class, candidate.getId())
                .openSelectionStagesPanel()
                .openStagesOnVacancy(vacancy)
                .goToStage(OFFER, OfferModalWindow.class)
                .setSwitcher("Необходимо согласование", true)
                .checkButton("Далее к согласованию", true)
                .fillField(OfferModalWindow.OfferFormField.SALARY, salary)
                .fillField(OfferModalWindow.OfferFormField.WORKING_HOURS, workingHours)
                .clickButton("Далее к согласованию");
        new OfferCoordinationPlanModalWindow().clickButton("Назад к редактированию", ModalWindow.class);

        new OfferModalWindow("Оффер: вывод формы")
                .checkAlertMessage("Согласование оффера в статусе Черновик, перейти ксогласованию")
                .checkAlertLink()
                .fillField(OfferModalWindow.OfferFormField.SALARY, "100 000")
                .clickButton("Далее к согласованию");
        OfferCoordinationPlanModalWindow coordinationPlan = new OfferCoordinationPlanModalWindow();
        coordinationPlan.checkVisible(true);
        coordinationPlan.clickButton("Отправить на согласование", CandidateViewPage.class);
        coordinationPlan.checkVisible(false);

        page(SelectionStageCandidateTab.StageBlock.class)
                .checkCurrentStage(OFFER)
                .checkLinkAtStage(OFFER, true)
                .clickLinkAtStage(OFFER);
        new OfferModalWindow("Оффер: вывод формы")
                .checkValueOfField(OfferModalWindow.OfferFormField.SALARY, "100 000");
    }

    @Test
    @AllureId("28710")
    @DisplayName("Кнопка Редактировать план")
    public void editPlanButton() {
        openPage(user, CandidateViewPage.class, candidate.getId())
                .openSelectionStagesPanel()
                .openStagesOnVacancy(vacancy)
                .goToStage(OFFER, OfferModalWindow.class)
                .setSwitcher("Необходимо согласование", true)
                .checkButton("Далее к согласованию", true)
                .fillField(OfferModalWindow.OfferFormField.SALARY, salary)
                .fillField(OfferModalWindow.OfferFormField.WORKING_HOURS, workingHours)
                .clickButton("Далее к согласованию");
        new OfferCoordinationPlanModalWindow().clickButton("Редактировать план", ModalWindow.class)
                .checkHeader("План согласования")
                .checkVisible(true);
    }

    // todo добавить проверку на наличие согласующих
    @AllureId("28872")
    @DisplayName("Форма просмотра плана при наличии согласующих")
    public void viewCoordinationPlanFormWithApprovers() {
        vacancyManager.setProjectDirector(vacancy.getId(), projectDirector.getId());
        vacancyManager.setVacancyBUDirector(vacancy.getId(), bUDirector.getId());
        openPage(user, CandidateViewPage.class, candidate.getId())
                .openSelectionStagesPanel()
                .openStagesOnVacancy(vacancy)
                .goToStage(OFFER, OfferModalWindow.class)
                .setSwitcher("Необходимо согласование", true)
                .checkButton("Далее к согласованию", true)
                .fillField(OfferModalWindow.OfferFormField.SALARY, salary)
                .fillField(OfferModalWindow.OfferFormField.WORKING_HOURS, workingHours)
                .clickButton("Далее к согласованию");
        new OfferCoordinationPlanModalWindow().clickButton("Редактировать план", ModalWindow.class)
                .checkHeader("План согласования")
                .checkVisible(true);
    }

    @Test
    @AllureId("28706")
    @DisplayName("Форма редактирования плана")
    public void editCoordinationPlanForm() {
        openPage(user, CandidateViewPage.class, candidate.getId())
                .openSelectionStagesPanel()
                .openStagesOnVacancy(vacancy)
                .goToStage(OFFER, OfferModalWindow.class)
                .setSwitcher("Необходимо согласование", true)
                .checkButton("Далее к согласованию", true)
                .fillField(OfferModalWindow.OfferFormField.SALARY, salary)
                .fillField(OfferModalWindow.OfferFormField.WORKING_HOURS, workingHours)
                .clickButton("Далее к согласованию");

        OfferCoordinationPlanModalWindow coordinationPlan = new OfferCoordinationPlanModalWindow();
        coordinationPlan.clickButton("Редактировать план", ModalWindow.class)
                .checkHeader("План согласования")
                .checkVisible(true);
        coordinationPlan.checkHeader("Редактирование плана согласования")
                .checkSwitcher("Указание срока у этапов")
                .checkButton("Добавить этап")
                .checkButton("Отменить")
                .checkButton("Сохранить")
                .switchDeadlineForStage(false)
                .switchDeadlineForStage(true)
                .getStage(0)
                .checkStageName("Автотестовый первый этап")
                .checkFieldsVisible();
        coordinationPlan.clickButton("Сохранить")
                .checkHeader("Редактирование плана согласования");
        coordinationPlan.inputText("Срок в раб. дн.", "5")
                .clickButton("Сохранить")
                .clickButton("Редактировать план", ModalWindow.class);
        coordinationPlan.switchDeadlineForStage(false)
                .getStage(0)
                .checkTermField("")
                .getPlan()
                .clickButton("Сохранить");
    }
}
