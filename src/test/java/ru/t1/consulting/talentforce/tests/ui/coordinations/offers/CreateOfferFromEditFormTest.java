package ru.t1.consulting.talentforce.tests.ui.coordinations.offers;

import com.codeborne.pdftest.PDF;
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
import ru.t1.consulting.talentforce.pages.elements.modalwindows.candidates.OfferModalWindow;
import ru.t1.consulting.talentforce.pages.elements.tabs.candidates.SelectionStageCandidateTab;
import ru.t1.consulting.talentforce.testdata.entitiesManager.CoordinationScenarioManager;
import ru.t1.consulting.talentforce.tests.BaseTest;
import ru.t1.consulting.talentforce.utils.annotation.Ui;

import java.io.File;
import java.io.IOException;
import java.time.LocalDate;

import static com.codeborne.pdftest.PDF.containsText;
import static com.codeborne.selenide.Selenide.page;
import static java.time.format.DateTimeFormatter.ofPattern;
import static org.hamcrest.MatcherAssert.assertThat;
import static ru.t1.consulting.talentforce.steps.LoginSteps.openPage;
import static ru.t1.consulting.talentforce.testdata.entitiesManager.CandidateManager.SelectionStage.OFFER;
import static ru.t1.consulting.talentforce.utils.extentions.UiTestExtension.idRoleAutoRecruiter;

@Ui
@Isolated
@TmsLink("HRCRM-17617")
@Epic("Согласование 3.0")
@Feature("Согласование офферов")
@DisplayName("Создание оффера из формы редактирования оффера")
public class CreateOfferFromEditFormTest extends BaseTest {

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
        candidate = candidateManager.createCandidate();
        vacancy = vacancyManager.createVacancy();
        new CandidateVacancyApi(user).addCandidateToVacancy(candidate.getId(), vacancy.getId());
        salary = "700 000";
        workingHours = "Гибкий график с продолжительностью 40 часов в неделю";
    }

    @AfterEach
    public void deleteTD() {
        candidateManager.deleteCandidate(candidate);
        vacancyManager.deleteVacancy(vacancy);
    }

    @Test
    @AllureId("28712")
    @DisplayName("Форма редактирования оффера")
    public void editOfferForm() {
        OfferModalWindow offerModalWindow = openPage(user, CandidateViewPage.class, candidate.getId())
                .openSelectionStagesPanel()
                .openStagesOnVacancy(vacancy)
                .goToStage(OFFER, OfferModalWindow.class);
        offerModalWindow.checkHeader("Перевод на этап оффер");
        offerModalWindow.checkLeftBlockText("Оффер: вывод формы");
        offerModalWindow
                .fillField(OfferModalWindow.OfferFormField.SALARY, salary)
                .fillField(OfferModalWindow.OfferFormField.WORKING_HOURS, workingHours)
                .clickSave();
        page(SelectionStageCandidateTab.StageBlock.class)
                .checkCurrentStatus(OFFER, "Не выбран")
                .checkLinkAtStage(OFFER, true)
                .clickLinkAtStage(OFFER);
        String project = sql.getSQLVacancies().getVacancyProject(vacancy.getId());
        String lineManager = sql.getSQLUsers().getUserById(vacancy.getLine_manager_id()).getLast_name();
        new OfferModalWindow("Оффер: вывод формы")
                .checkValueOfField(OfferModalWindow.OfferFormField.OFFER_TEMPLATE, "Основной оффер")
                .checkValueOfField("Дата оффера", LocalDate.now().format(ofPattern("dd.MM.yyyy")))
                .checkValueOfField("Имя", candidate.getFirst_name())
                .checkValueOfField("Фамилия", candidate.getLast_name())
                .checkValueOfField("Отчество", candidate.getMiddle_name())
                .checkValueOfField("Обращение", (candidate.getGender().equals("MALE") ? "Уважаемый" : "Уважаемая"))
                .checkValueOfField("Проект", project)
                .checkValueOfField("Линейный руководитель", lineManager)
                .checkValueOfField("Должность кандидата", vacancy.getName())
                .checkValueOfField("Заработная плата (Gross)", salary)
                .checkValueOfField("Режим работы", workingHours)
                .checkValueOfField("Способ оформления", "Штат (основное место работы)")
                .checkButton("Предпросмотр", true)
                .checkButton("Сохранить и скачать", true)
                .checkButton("Сохранить", true)
                .checkButton("Отмена", true)
                .checkSwitcher("Необходимо согласование", false);
    }

    @Test
    @AllureId("28790")
    @DisplayName("Свитчер \"Необходимо согласование\"")
    public void switcherApprovalRequired() {
        OfferModalWindow offerModalWindow = openPage(user, CandidateViewPage.class, candidate.getId())
                .openSelectionStagesPanel()
                .openStagesOnVacancy(vacancy)
                .goToStage(OFFER, OfferModalWindow.class);
        offerModalWindow.checkHeader("Перевод на этап оффер");
        offerModalWindow.checkLeftBlockText("Оффер: вывод формы");
        offerModalWindow
                .fillField(OfferModalWindow.OfferFormField.SALARY, salary)
                .fillField(OfferModalWindow.OfferFormField.WORKING_HOURS, workingHours)
                .clickSave();
        page(SelectionStageCandidateTab.StageBlock.class)
                .checkCurrentStatus(OFFER, "Не выбран")
                .checkLinkAtStage(OFFER, true)
                .clickLinkAtStage(OFFER);
        new OfferModalWindow("Оффер: вывод формы")
                .setSwitcher("Необходимо согласование", true)
                .checkButton("Далее к согласованию", true)
                .clickButton("Отмена");
    }

    @Test
    @AllureId("28955")
    @DisplayName("Кнопка \"Предпросмотр\"")
    public void previewButton() {
        OfferModalWindow offerModalWindow = openPage(user, CandidateViewPage.class, candidate.getId())
                .openSelectionStagesPanel()
                .openStagesOnVacancy(vacancy)
                .goToStage(OFFER, OfferModalWindow.class);
        offerModalWindow.checkHeader("Перевод на этап оффер");
        offerModalWindow.checkLeftBlockText("Оффер: вывод формы");
        offerModalWindow
                .fillField(OfferModalWindow.OfferFormField.SALARY, salary)
                .fillField(OfferModalWindow.OfferFormField.WORKING_HOURS, workingHours)
                .checkButton("Предпросмотр", true)
                .checkButton("Сохранить и скачать", true)
                .clickButton("Предпросмотр");
    }

    @Test
    @AllureId("28956")
    @DisplayName("Кнопка \"Сохранить и скачать\"")
    public void downloadOfferButton() throws IOException {
        OfferModalWindow offerModalWindow = openPage(user, CandidateViewPage.class, candidate.getId())
                .openSelectionStagesPanel()
                .openStagesOnVacancy(vacancy)
                .goToStage(OFFER, OfferModalWindow.class);
        offerModalWindow.checkHeader("Перевод на этап оффер");
        offerModalWindow.checkLeftBlockText("Оффер: вывод формы");
        offerModalWindow
                .fillField(OfferModalWindow.OfferFormField.SALARY, salary)
                .fillField(OfferModalWindow.OfferFormField.WORKING_HOURS, workingHours)
                .checkButton("Предпросмотр", true)
                .checkButton("Сохранить и скачать", true);
        File offer = new OfferModalWindow(OFFER.getModalWindow())
                .downloadOffer();
        PDF offerPdf = new PDF(offer);
        assertThat(offerPdf, containsText(salary));
        assertThat(offerPdf, containsText(workingHours));
        assertThat(offerPdf, containsText(vacancy.getName()));
        offerModalWindow.clearTemplateField()
                .checkButton("Сохранить и скачать", false);
    }
}
