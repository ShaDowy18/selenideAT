package ru.t1.consulting.talentforce.tests.ui.coordinations.offers;

import com.codeborne.pdftest.PDF;
import io.qameta.allure.*;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.parallel.Isolated;
import ru.t1.consulting.talentforce.api.service.administration.coordination.Scenario;
import ru.t1.consulting.talentforce.api.service.candidate.CandidateVacancyApi;
import ru.t1.consulting.talentforce.api.service.coordination.CoordinationApiManager;
import ru.t1.consulting.talentforce.db.model.CandidateModel;
import ru.t1.consulting.talentforce.db.model.UserModel;
import ru.t1.consulting.talentforce.db.model.VacancyModel;
import ru.t1.consulting.talentforce.pages.coordinations.CoordinationViewPage;
import ru.t1.consulting.talentforce.pages.elements.tabs.CommentTab;
import ru.t1.consulting.talentforce.pages.elements.tabs.DocumentTab;
import ru.t1.consulting.talentforce.pages.elements.tabs.OfferTab;
import ru.t1.consulting.talentforce.pages.elements.tabs.vacancy.HistoryTab;
import ru.t1.consulting.talentforce.testdata.entitiesManager.CoordinationScenarioManager;
import ru.t1.consulting.talentforce.tests.BaseTest;
import ru.t1.consulting.talentforce.utils.MoscowDateAndTimeConverter;
import ru.t1.consulting.talentforce.utils.annotation.Ui;

import java.io.File;
import java.io.IOException;
import java.time.LocalDateTime;
import java.util.List;

import static com.codeborne.pdftest.PDF.containsText;
import static com.codeborne.selenide.Selenide.page;
import static org.hamcrest.MatcherAssert.assertThat;
import static ru.t1.consulting.talentforce.pages.elements.tabs.CoordinationPlanTab.Stage.Coordinator.Icons.WAITING_FOR_APPROVAL;
import static ru.t1.consulting.talentforce.steps.LoginSteps.openPage;
import static ru.t1.consulting.talentforce.utils.extentions.UiTestExtension.idRoleAutoRecruiter;

@Ui
@Isolated
@TmsLink("HRCRM-17617")
@Epic("Согласование 3.0")
@Feature("Согласование офферов")
@DisplayName("Форма просмотра оффера (в модуле Согласование)")
public class OfferViewFormTest extends BaseTest {

    private static UserModel user;
    private static UserModel recruiter;
    private static UserModel anotherUser;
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
    }

    @AfterAll
    public static void deleteScenario() {
        scenarioManager.activeMainCoordinationScenario(CoordinationScenarioManager.EntityType.OFFER);
        userManager.deleteUser(user);
        userManager.deleteUser(recruiter);
        anotherUser = userManager.createUser(idRoleAutoRecruiter);
    }

    @BeforeEach
    public void prepareTD() {
        candidate = candidateManager.createCandidate();
        vacancy = vacancyManager.createVacancy();
        new CandidateVacancyApi(user).addCandidateToVacancy(candidate.getId(), vacancy.getId());
        coordinationId = new CoordinationApiManager(user).createOfferCoordination(candidate, vacancy, "60 000");
        new CoordinationApiManager(user).sendCoordination(coordinationId);
    }

    @AfterEach
    public void deleteTD() {
        candidateManager.deleteCandidate(candidate);
        vacancyManager.deleteVacancy(vacancy);
    }

    @Test
    @AllureId("28713")
    @Story("Вкладка Оффер")
    @DisplayName("Форма просмотра оффера")
    public void viewOfferForm() {
        OfferTab tab = openPage(recruiter, CoordinationViewPage.class, coordinationId)
                .goToTab(CoordinationViewPage.Tabs.OFFER)
                .getOfferTab();
        tab.checkPageFields();
        page(CoordinationViewPage.class)
                .checkTab(CoordinationViewPage.Tabs.HISTORY)
                .checkTab(CoordinationViewPage.Tabs.DOCUMENTS)
                .checkTab(CoordinationViewPage.Tabs.COMMENTS);
        tab.checkValue(OfferTab.OfferFields.MAIN_TASKS, vacancy.getDescription());
    }

    @Test
    @AllureId("28714")
    @Story("Вкладка История")
    @DisplayName("Вкладка История")
    public void historyTab() {
        new CoordinationApiManager(recruiter).redirect(coordinationId, user);
        new CoordinationApiManager(anotherUser).toRevision(coordinationId);
        LocalDateTime redirectTime = MoscowDateAndTimeConverter.getCurrentMoscowTime().toLocalDateTime();
        LocalDateTime changeTime =  MoscowDateAndTimeConverter.getCurrentMoscowTime().toLocalDateTime();
        openPage(user, CoordinationViewPage.class, coordinationId)
                .goToTab(HistoryTab.class)
                .checkRecord(HistoryTab.RecordType.REDIRECTED, redirectTime, recruiter, user.getLast_name() + " " + user.getFirst_name())
                .checkRecord(HistoryTab.RecordType.SENT_FOR_REVISION, changeTime, anotherUser, "АТ На доработку")
                .checkRecord(HistoryTab.RecordType.CHANGE_VALUE_RECORD, changeTime, anotherUser, "Статус согласования", "На согласовании", "На доработке");
    }

    @Test
    @AllureId("28715")
    @Story("Вкладка Комментарии")
    @DisplayName("Вкладка Комментарии")
    public void commentTab() {
        CommentTab tab = openPage(recruiter, CoordinationViewPage.class, coordinationId)
                .goToTab(CoordinationViewPage.Tabs.COMMENTS)
                .getCommentTab();
        String date = MoscowDateAndTimeConverter.formatDDMMYYYY_HHMM();
        tab.addComment("Recruiter comment", true)
                .checkLastComment(recruiter, true, "Recruiter comment", date)
                .editLastComment("New recruiter comment", false)
                .checkLastComment(recruiter, false, "New recruiter comment", date)
                .deleteLastComment()
                .checkExistComments(false);
    }

    @Test
    @AllureId("28716")
    @Story("Вкладка Документы")
    @DisplayName("Вкладка документы")
    public void documentsTab() {
        DocumentTab tab = openPage(recruiter, CoordinationViewPage.class, coordinationId)
                .goToTab(CoordinationViewPage.Tabs.DOCUMENTS)
                .getDocumentTab()
                .checkPresenceDocuments(false);

        int countDoc = tab.getCountDocuments();
        String date = MoscowDateAndTimeConverter.formatDDMMYYYY();

        tab.uploadDocument("src/test/resources/file/29mb-file.docx")
                .checkErrorMessage()
                .uploadDocument("src/test/resources/file/test_document.docx")
                .checkCountDocuments(1)
                .checkDocument("test_document.docx", recruiter, date);
        File doc = tab.downloadVacancyDocument();
        checkDownloadWordDocument(doc, "Тест");
        tab.deleteDocument().checkCountDocuments(countDoc);
    }

    @Test
    @AllureId("28827")
    @Story("Вкладка Оффер")
    @DisplayName("Кнопка \"Просмотреть оффер\"")
    public void viewOfferButton() throws IOException {
        OfferTab tab = openPage(recruiter, CoordinationViewPage.class, coordinationId)
                .goToTab(CoordinationViewPage.Tabs.OFFER)
                .getOfferTab();
        File offer = tab.clickButton();
        PDF offerPdf = new PDF(offer);
        assertThat(offerPdf, containsText(candidate.getFirst_name() + " " + candidate.getMiddle_name()));
        assertThat(offerPdf, containsText("Мы рады предложить вам работу в нашей компании на следующих условиях"));
        assertThat(offerPdf, containsText("Должность:"));
        assertThat(offerPdf, containsText(vacancy.getName()));
        assertThat(offerPdf, containsText(vacancy.getDescription()));
        assertThat(offerPdf, containsText("Режим работы:"));
        assertThat(offerPdf, containsText("Гибкий график с продолжительностью 40 часов в неделю"));
        assertThat(offerPdf, containsText("Должностной оклад:"));
        assertThat(offerPdf, containsText("60 000.00"));
        assertThat(offerPdf, containsText("Тип договора:"));
        assertThat(offerPdf, containsText("Проект:"));
        assertThat(offerPdf, containsText("Руководитель:"));
    }

    @Test
    @AllureId("28719")
    @Story("Вкладка План")
    @DisplayName("Вкладка план")
    public void planTab() {
        openPage(user, CoordinationViewPage.class, coordinationId)
                .openPlanPanel()
                .checkPanelVisible(true)
                .checkStages(List.of("Автотестовый первый этап", "Автотестовый второй этап"))
                .getStage("Автотестовый первый этап")
                .checkCoordinators(recruiter.getLast_name() + " " + recruiter.getFirst_name())
                .checkTerm(MoscowDateAndTimeConverter.formatDDMMYYYY())
                .getCoordinator(recruiter)
                .checkTooltipMessage(WAITING_FOR_APPROVAL);
    }
}
