package ru.t1.consulting.talentforce.tests.ui.candidates.candidateCard.stageBlock;

import com.codeborne.pdftest.PDF;
import com.codeborne.selenide.Selenide;
import io.qameta.allure.*;
import org.junit.jupiter.api.*;
import ru.t1.consulting.talentforce.api.service.administration.Recovery;
import ru.t1.consulting.talentforce.api.service.candidate.CandidateVacancyApi;
import ru.t1.consulting.talentforce.db.model.CandidateModel;
import ru.t1.consulting.talentforce.db.model.UserModel;
import ru.t1.consulting.talentforce.db.model.VacancyModel;
import ru.t1.consulting.talentforce.pages.administrationPanel.Administration.OffersAdmininstrationPage;
import ru.t1.consulting.talentforce.pages.administrationPanel.References.selectionStages.SelectionStageEditViewPage;
import ru.t1.consulting.talentforce.pages.candidates.CandidateViewPage;
import ru.t1.consulting.talentforce.pages.elements.modalwindows.candidates.OfferModalWindow;
import ru.t1.consulting.talentforce.testdata.entitiesManager.CandidateManager;
import ru.t1.consulting.talentforce.tests.BaseTest;
import ru.t1.consulting.talentforce.utils.annotation.Priority;
import ru.t1.consulting.talentforce.utils.annotation.PriorityLevel;
import ru.t1.consulting.talentforce.utils.annotation.Ui;
import ru.t1.consulting.talentforce.utils.extentions.UiTestExtension;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;

import static com.codeborne.pdftest.PDF.containsText;
import static com.codeborne.pdftest.PDF.doesNotContainText;
import static io.qameta.allure.Allure.step;
import static org.hamcrest.MatcherAssert.assertThat;
import static ru.t1.consulting.talentforce.steps.LoginSteps.openPage;
import static ru.t1.consulting.talentforce.testdata.entitiesManager.CandidateManager.SelectionStage.OFFER;

@Ui
@Owner("atsurupa")
@TmsLink("HRCRM-4755")
@Priority(PriorityLevel.MEDIUM)
@Epic("Кандидаты")
@Feature("Карточка кандидата")
@DisplayName("Этапы подбора")
@Story("Оффер")
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
public class HidingTextInOfferFileTest extends BaseTest {

    private final String templateName = "Автотестовый шаблон оффера";
    private UserModel user;
    private UserModel admin;
    private CandidateModel candidate;
    private VacancyModel vacancy;
    private String workingHours;
    private String bonuses;
    private String project;
    private UserModel lineManager;
    private String trialPeriod;
    private String mainTasks;
    private String salary;

    @BeforeAll
    public void createTemplate() throws IOException {
        admin = userManager.createAdmin();
        sql.deletePdfTemplate(templateName);
        String body = Files.readString(Paths.get("src/test/resources/file/Offer_template.txt"));
        sql.createOfferPdfTemplate(templateName, body);
        new Recovery(admin).clearRedisCache();
        openPage(admin, OffersAdmininstrationPage.class)
                .setDefaultTemplate(templateName);
        Selenide.closeWebDriver();
        sql.getSQLSelectionStage().changeStageAction(CandidateManager.SelectionStage.OFFER, SelectionStageEditViewPage.Actions.OFFER);
    }

    @BeforeEach
    public void prepareTD() {
        user = userManager.createUser(UiTestExtension.idRoleAutoRecruiter);
        candidate = candidateManager.createCandidate();
        vacancy = vacancyManager.createVacancy();
        new CandidateVacancyApi(user).addCandidateToVacancy(candidate.getId(), vacancy.getId());
        project = sql.getSQLVacancies().getVacancyProject(vacancy.getId());
        lineManager = sql.getSQLUsers().getUserById(vacancy.getLine_manager_id());
        workingHours = "Гибкий график с продолжительностью 40 часов в неделю";
        bonuses = "Годовая премия";
        trialPeriod = "3 месяца";
        mainTasks = "Автотестить";
        salary = "100 000";
    }

    @AfterEach
    public void cleanTD() {
        userManager.deleteUser(user);
        candidateManager.deleteCandidate(candidate);
        vacancyManager.deleteVacancy(vacancy);
    }

    @AfterAll
    public void deleteTemplate() {
        openPage(admin, OffersAdmininstrationPage.class)
                .setDefaultTemplate("Основной оффер");
        userManager.deleteUser(admin);
        sql.deletePdfTemplate(templateName);
    }

    @Test
    @AllureId("1251")
    @DisplayName("ТК4. Скрытие текста в файле оффера (все поля заполнены)")
    public void allFieldsFilledTest() throws IOException {
        openPage(user, CandidateViewPage.class, candidate.getId())
                .openSelectionStagesPanel()
                .openStagesOnVacancy(vacancy)
                .goToStage(OFFER, OfferModalWindow.class)
                .checkValueOfField("Проект", project)
                .checkValueOfField("Линейный руководитель", lineManager.getLast_name())
                .fillField(OfferModalWindow.OfferFormField.SALARY, salary)
                .fillField(OfferModalWindow.OfferFormField.SALARY_FOR_TRIAL_PERIOD, salary)
                .fillField(OfferModalWindow.OfferFormField.BONUSES, bonuses)
                .fillField(OfferModalWindow.OfferFormField.TRIAL_PERIOD, trialPeriod)
                .fillField(OfferModalWindow.OfferFormField.MAIN_TASKS, mainTasks)
                .fillField(OfferModalWindow.OfferFormField.WORKING_HOURS, workingHours)
                .checkButton("Сохранить и скачать", true);

        File offer = new OfferModalWindow(OFFER.getModalWindow())
                .downloadOffer();
        PDF offerPdf = new PDF(offer);
        step("Проверить содержание файла Оффера", () -> {
            assertThat(offerPdf, containsText("Мы будем рады видеть вас в нашей компании и готовы сделать вам предложение о работе."));
            assertThat(offerPdf, containsText("Вы будете работать в должности " + vacancy.getName() + " на следующих условиях:"));
            assertThat(offerPdf, containsText("Линейный руководитель - " + lineManager.getLast_name()));
            assertThat(offerPdf, containsText("Ваша заработная плата составит " + salary + ".00 рублей в месяц до вычета налогов."));
            assertThat(offerPdf, containsText("В компании установлен испытательный срок продолжительностью " + trialPeriod
                    + " Ваша заработная плата во время испытательного срока составит " + salary + ".00 рублей в месяц до вычета налогов. "));
            assertThat(offerPdf, containsText("Бонусы - " + bonuses));
            assertThat(offerPdf, containsText(mainTasks));
            assertThat(offerPdf, containsText("Режим работы на данной позиции: " + workingHours));
        });

    }

    @Test
    @AllureId("25184")
    @DisplayName("ТК5. Скрытие текста в файле оффера (необязательные поля пустые)")
    public void unnecessaryFieldsEmptyTest() throws IOException {
        vacancyManager.deleteLineManager(vacancy);
        openPage(user, CandidateViewPage.class, candidate.getId())
                .openSelectionStagesPanel()
                .openStagesOnVacancy(vacancy)
                .goToStage(OFFER, OfferModalWindow.class)
                .checkValueOfField("Проект", project)
                .checkEmptyField("Линейный руководитель")
                .fillField(OfferModalWindow.OfferFormField.SALARY, salary)
                .fillField(OfferModalWindow.OfferFormField.WORKING_HOURS, workingHours)
                .checkButton("Сохранить и скачать", true);

        File offer = new OfferModalWindow(OFFER.getModalWindow())
                .downloadOffer();
        PDF offerPdf = new PDF(offer);
        assertThat(offerPdf, containsText("Мы будем рады видеть вас в нашей компании и готовы сделать вам предложение о работе."));
        assertThat(offerPdf, containsText("Вы будете работать в должности " + vacancy.getName() + " на следующих условиях:"));
        assertThat(offerPdf, doesNotContainText("Линейный руководитель - " + lineManager.getLast_name()));
        assertThat(offerPdf, containsText("Ваша заработная плата составит " + salary + ".00 рублей в месяц до вычета налогов."));
        assertThat(offerPdf, doesNotContainText("В компании установлен испытательный срок продолжительностью " + trialPeriod
                + " Ваша заработная плата во время испытательного срока составит " + salary + ".00 рублей в месяц до вычета налогов. "));
        assertThat(offerPdf, doesNotContainText("Бонусы - " + bonuses));
        assertThat(offerPdf, containsText("Основные задачи:"));
        assertThat(offerPdf, doesNotContainText(mainTasks));
        assertThat(offerPdf, containsText("Режим работы на данной позиции: " + workingHours));
    }
}
