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
import ru.t1.consulting.talentforce.db.model.CoordinationModel;
import ru.t1.consulting.talentforce.db.model.UserModel;
import ru.t1.consulting.talentforce.db.model.VacancyModel;
import ru.t1.consulting.talentforce.pages.candidates.CandidateViewPage;
import ru.t1.consulting.talentforce.pages.coordinations.CoordinationViewPage;
import ru.t1.consulting.talentforce.pages.elements.modalwindows.OfferCoordinationPlanModalWindow;
import ru.t1.consulting.talentforce.pages.elements.modalwindows.candidates.OfferModalWindow;
import ru.t1.consulting.talentforce.pages.elements.tabs.candidates.SelectionStageCandidateTab;
import ru.t1.consulting.talentforce.testdata.entitiesManager.CoordinationScenarioManager;
import ru.t1.consulting.talentforce.tests.BaseTest;
import ru.t1.consulting.talentforce.utils.annotation.Ui;

import static com.codeborne.selenide.Selenide.*;
import static org.assertj.core.api.Assertions.assertThat;
import static ru.t1.consulting.talentforce.steps.LoginSteps.openPage;
import static ru.t1.consulting.talentforce.testdata.entitiesManager.CandidateManager.SelectionStage.OFFER;
import static ru.t1.consulting.talentforce.utils.extentions.UiTestExtension.idRoleAutoRecruiter;

@Ui
@Isolated
@TmsLink("HRCRM-17617")
@Epic("Согласование 3.0")
@Feature("Согласование офферов")
@DisplayName("Отправка оффера на согласование")
public class SendingOfferForApprovalTest extends BaseTest {

    private static UserModel user;
    private static UserModel recruiter;
    private CandidateModel candidate;
    private VacancyModel vacancy;
    private String salary;
    private String workingHours;

    @BeforeAll
    public static void createScenario() {
        scenarioManager.inactiveMainCoordinationScenario(CoordinationScenarioManager.EntityType.OFFER);
        user = userManager.createUser(idRoleAutoRecruiter);
        recruiter = userManager.createUser(idRoleAutoRecruiter);
        new Scenario(user).createScenarioOneStage("Автотестовый_Оффер",
                CoordinationScenarioManager.EntityType.OFFER, "Автотестовый первый этап",
                CoordinationScenarioManager.Operator.AND, 1, recruiter.getId());
    }

    @AfterAll
    public static void deleteScenario() {
        scenarioManager.activeMainCoordinationScenario(CoordinationScenarioManager.EntityType.OFFER);
        userManager.deleteUser(user);
        userManager.deleteUser(recruiter);
    }

    @BeforeEach
    public void prepareTD() {
        candidate = candidateManager.createCandidate(user);
        vacancy = vacancyManager.createVacancy(user);
        new CandidateVacancyApi(user).addCandidateToVacancy(candidate.getId(), vacancy.getId());
        salary = "60 000";
        workingHours = "Гибкий график с продолжительностью 40 часов в неделю";
    }

    @AfterEach
    public void deleteTD() {
        candidateManager.deleteCandidate(candidate);
        vacancyManager.deleteVacancy(vacancy);
    }

    @Test
    @AllureId("28786")
    @DisplayName("Отправка на согласование из попапа этапа Оффер")
    public void sendingCoordinationOfferFromPopup() {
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
        coordinationPlan.checkVisible(true);
        String offerId = sql.getSQLCandidates().getOfferId(candidate.getId());
        CoordinationModel coordinationOffer = sql.getSQLCoordination().getCoordinationByEntityId(offerId);
        assertThat(coordinationOffer.getStatus()).as("Статус согласования оффера").isEqualTo("not_confirmed");
        assertThat(coordinationOffer.getEntity_type()).as("Тип согласования оффера").isEqualTo("HRPAC_OFFERS");
        assertThat(coordinationOffer.getEntity_id()).as("id сущности оффера в согласованиях").isEqualTo(offerId);
        assertThat(sql.getSQLCoordination().isCoordinationPLanExist(coordinationOffer.getId())).as("План согласования").isEqualTo(true);

        coordinationPlan.clickButton("Отправить на согласование", CandidateViewPage.class);
        coordinationPlan.checkVisible(false);
        coordinationOffer = sql.getSQLCoordination().getCoordinationByEntityId(offerId);
        assertThat(coordinationOffer.getStatus()).as("Статус согласования оффера").isEqualTo("on_approval");
        page(SelectionStageCandidateTab.StageBlock.class)
                .checkCurrentStatus(OFFER, "На согласовании");
        openPage(CoordinationViewPage.class, coordinationOffer.getId())
                .checkStatusCoordination("На согласовании");
    }


    @Test
    @AllureId("28953")
    @DisplayName("Отправка на согласование из статуса На доработке")
    public void sendingCoordinationOfferFromRevisionStatus() {
        openPage(user, CandidateViewPage.class, candidate.getId())
                .openSelectionStagesPanel()
                .openStagesOnVacancy(vacancy)
                .goToStage(OFFER, OfferModalWindow.class)
                .setSwitcher("Необходимо согласование", true)
                .checkButton("Далее к согласованию", true)
                .fillField(OfferModalWindow.OfferFormField.SALARY, salary)
                .fillField(OfferModalWindow.OfferFormField.WORKING_HOURS, workingHours)
                .clickButton("Далее к согласованию");
        new OfferCoordinationPlanModalWindow().clickButton("Отправить на согласование", CandidateViewPage.class);
        String offerId = sql.getSQLCandidates().getOfferId(candidate.getId());
        CoordinationModel coordinationOffer = sql.getSQLCoordination().getCoordinationByEntityId(offerId);
        new CoordinationApiManager(recruiter).toRevision(coordinationOffer.getId());
        openPage(CoordinationViewPage.class, coordinationOffer.getId())
                .clickButton("Редактировать");
        new OfferModalWindow("Оффер: вывод формы")
                .fillField(OfferModalWindow.OfferFormField.OFFER_TEMPLATE, "Основной оффер")
                .clickButton("Далее к согласованию");
        new OfferCoordinationPlanModalWindow().clickButton("Отправить на согласование", CoordinationViewPage.class);
        sleep(2000);
        refresh();
        page(CoordinationViewPage.class)
                .checkButtonVisible("Редактировать", false)
                .checkStatusCoordination("На согласовании");
    }

    @Test
    @AllureId("28787")
    @DisplayName("Отправка на согласование из формы оффера")
    public void sendingCoordinationOfferFromOfferForm() {
        openPage(user, CandidateViewPage.class, candidate.getId())
                .openSelectionStagesPanel()
                .openStagesOnVacancy(vacancy)
                .goToStage(OFFER, OfferModalWindow.class)
                .fillField(OfferModalWindow.OfferFormField.SALARY, salary)
                .fillField(OfferModalWindow.OfferFormField.WORKING_HOURS, workingHours)
                .clickSave();
        page(SelectionStageCandidateTab.StageBlock.class).clickLinkAtStage(OFFER);
        new OfferModalWindow("Оффер: вывод формы")
                .setSwitcher("Необходимо согласование", true)
                .fillField(OfferModalWindow.OfferFormField.OFFER_TEMPLATE, "Основной оффер")
                .clickButton("Далее к согласованию");
        String offerId = sql.getSQLCandidates().getOfferId(candidate.getId());
        OfferCoordinationPlanModalWindow coordinationPlan = new OfferCoordinationPlanModalWindow();
        coordinationPlan.checkVisible(true);
        CoordinationModel coordinationOffer = sql.getSQLCoordination().getCoordinationByEntityId(offerId);
        assertThat(coordinationOffer.getStatus()).as("Статус согласования оффера").isEqualTo("not_confirmed");
        assertThat(coordinationOffer.getEntity_type()).as("Тип согласования оффера").isEqualTo("HRPAC_OFFERS");
        assertThat(coordinationOffer.getEntity_id()).as("id сущности оффера в согласованиях").isEqualTo(offerId);
        assertThat(sql.getSQLCoordination().isCoordinationPLanExist(coordinationOffer.getId())).as("План согласования").isEqualTo(true);

        coordinationPlan.clickButton("Отправить на согласование", CandidateViewPage.class);
        coordinationPlan.checkVisible(false);
        coordinationOffer = sql.getSQLCoordination().getCoordinationByEntityId(offerId);
        assertThat(coordinationOffer.getStatus()).as("Статус согласования оффера").isEqualTo("on_approval");
        page(SelectionStageCandidateTab.StageBlock.class)
                .checkCurrentStatus(OFFER, "На согласовании");
        openPage(CoordinationViewPage.class, coordinationOffer.getId())
                .checkStatusCoordination("На согласовании");
    }
}
