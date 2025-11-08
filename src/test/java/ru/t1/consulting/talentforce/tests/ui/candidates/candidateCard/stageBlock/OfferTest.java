package ru.t1.consulting.talentforce.tests.ui.candidates.candidateCard.stageBlock;

import com.codeborne.pdftest.PDF;
import io.qameta.allure.*;
import org.junit.jupiter.api.*;
import ru.t1.consulting.talentforce.api.service.candidate.CandidateVacancyApi;
import ru.t1.consulting.talentforce.db.model.CandidateModel;
import ru.t1.consulting.talentforce.db.model.UserModel;
import ru.t1.consulting.talentforce.db.model.VacancyModel;
import ru.t1.consulting.talentforce.pages.administrationPanel.References.selectionStages.SelectionStageEditViewPage;
import ru.t1.consulting.talentforce.pages.candidates.CandidateViewPage;
import ru.t1.consulting.talentforce.pages.elements.modalwindows.candidates.OfferModalWindow;
import ru.t1.consulting.talentforce.pages.elements.modalwindows.candidates.OfferModalWindow.OfferFormField;
import ru.t1.consulting.talentforce.pages.elements.tabs.candidates.SelectionStageCandidateTab;
import ru.t1.consulting.talentforce.testdata.entitiesManager.CandidateManager.SelectionStage;
import ru.t1.consulting.talentforce.tests.BaseTest;
import ru.t1.consulting.talentforce.utils.MoscowDateAndTimeConverter;
import ru.t1.consulting.talentforce.utils.annotation.Priority;
import ru.t1.consulting.talentforce.utils.annotation.PriorityLevel;
import ru.t1.consulting.talentforce.utils.annotation.Ui;
import ru.t1.consulting.talentforce.utils.extentions.UiTestExtension;

import java.io.File;
import java.io.IOException;

import static com.codeborne.pdftest.PDF.containsText;
import static com.codeborne.selenide.Selenide.page;
import static org.hamcrest.MatcherAssert.assertThat;
import static ru.t1.consulting.talentforce.steps.LoginSteps.openPage;
import static ru.t1.consulting.talentforce.testdata.entitiesManager.CandidateManager.SelectionStage.OFFER;

@Ui
@Owner("atsurupa")
@TmsLink("HRCRM-4755")
@Priority(PriorityLevel.VERY_HIGH)
@Epic("Кандидаты")
@Feature("Карточка кандидата")
@DisplayName("Этапы подбора")
@Story("Оффер")
public class OfferTest extends BaseTest {

    private UserModel user;
    private CandidateModel candidate;
    private VacancyModel vacancy;
    private String date;
    private String project;
    private UserModel lineManager;
    private String workingHours;
    private String bonuses;
    private String trialPeriod;
    private String mainTasks;
    private String salary;

    @BeforeEach
    public void prepareTD() {
        user = userManager.createUser(UiTestExtension.idRoleAutoRecruiter);
        candidate = candidateManager.createCandidate();
        vacancy = vacancyManager.createVacancy();
        new CandidateVacancyApi(user).addCandidateToVacancy(candidate.getId(), vacancy.getId());
        date = MoscowDateAndTimeConverter.formatDDMMYYYY();
        project = sql.getSQLVacancies().getVacancyProject(vacancy.getId());
        lineManager = sql.getSQLUsers().getUserById(vacancy.getLine_manager_id());
        workingHours = "Гибкий график с продолжительностью 40 часов в неделю";
        bonuses = "Годовая премия";
        trialPeriod = "3 месяца";
        mainTasks = "Автотестить";
        salary = "60 000";
        sql.getSQLSelectionStage().changeStageAction(SelectionStage.OFFER, SelectionStageEditViewPage.Actions.OFFER);
    }

    @AfterEach
    public void cleanTD() {
        userManager.deleteUser(user);
        candidateManager.deleteCandidate(candidate);
        vacancyManager.deleteVacancy(vacancy);
    }

    @Test
    @AllureId("355")
    @Tag("Smoke")
    @DisplayName("ТК1. Переход на этап \"Оффер\" (кнопка Сохранить)")
    public void transferToOfferStage() {
        openPage(user, CandidateViewPage.class, candidate.getId())
                .openSelectionStagesPanel()
                .openStagesOnVacancy(vacancy)
                .goToStage(OFFER, OfferModalWindow.class)
                .checkValueOfField("Дата оффера", date)
                .checkValueOfField("Имя", candidate.getFirst_name())
                .checkValueOfField("Фамилия", candidate.getLast_name())
                .checkValueOfField("Отчество", candidate.getMiddle_name())
                .checkValueOfField("Проект", project)
                .checkValueOfField("Линейный руководитель", lineManager.getLast_name())
                .checkValueOfField("Должность кандидата", vacancy.getName())
                .checkValueOfField("Способ оформления", "Штат (основное место работы)")
                .fillField(OfferFormField.SALARY, salary)
                .fillField(OfferFormField.SALARY_FOR_TRIAL_PERIOD, "50 000")
                .fillField(OfferFormField.BONUSES, bonuses)
                .fillField(OfferFormField.TRIAL_PERIOD, trialPeriod)
                .fillField(OfferFormField.WORKING_HOURS, workingHours)
                .fillField(OfferFormField.BUSINESS_TRIPS, "На данной позиции предусмотрены командировки, согласно производственной необходимости.") //варианты списка настраиваются в студии
                .fillField(OfferFormField.MAIN_TASKS, mainTasks)
                .clickSave();
        page(SelectionStageCandidateTab.StageBlock.class)
                .checkCurrentStage(SelectionStage.OFFER);
    }

    @Test
    @AllureId("894")
    @DisplayName("ТК2. Предпросмотр оффера")
    public void previewPfOffer() {
        openPage(user, CandidateViewPage.class, candidate.getId())
                .openSelectionStagesPanel()
                .openStagesOnVacancy(vacancy)
                .goToStage(OFFER, OfferModalWindow.class)
                .fillField(OfferFormField.SALARY, salary)
                .fillField(OfferFormField.BONUSES, bonuses)
                .fillField(OfferFormField.TRIAL_PERIOD, trialPeriod)
                .fillField(OfferFormField.WORKING_HOURS, workingHours)
                .fillField(OfferFormField.MAIN_TASKS, mainTasks)
                .checkButton("Предпросмотр", true)
                .clickPreview();
    }

    @Test
    @AllureId("895")
    @Tag("Smoke")
    @DisplayName("ТК3. Кнопка \"Сохранить и скачать\"")
    public void downloadOfferTest() throws IOException {
        openPage(user, CandidateViewPage.class, candidate.getId())
                .openSelectionStagesPanel()
                .openStagesOnVacancy(vacancy)
                .goToStage(OFFER, OfferModalWindow.class)
                .fillField(OfferFormField.SALARY, salary)
                .fillField(OfferFormField.BONUSES, bonuses)
                .fillField(OfferFormField.TRIAL_PERIOD, trialPeriod)
                .fillField(OfferFormField.MAIN_TASKS, mainTasks)
                .fillField(OfferFormField.WORKING_HOURS, workingHours)
                .checkButton("Сохранить и скачать", true);
        File offer = new OfferModalWindow(OFFER.getModalWindow())
                .downloadOffer();
        PDF offerPdf = new PDF(offer);
        assertThat(offerPdf, containsText("JOB OFFER"));
        assertThat(offerPdf, containsText("Мы рады предложить вам работу в нашей компании"));
        assertThat(offerPdf, containsText(vacancy.getName()));
        assertThat(offerPdf, containsText(salary));
        assertThat(offerPdf, containsText(trialPeriod));
        assertThat(offerPdf, containsText("Основные задачи: " + mainTasks));
        assertThat(offerPdf, containsText(workingHours));
    }
}
