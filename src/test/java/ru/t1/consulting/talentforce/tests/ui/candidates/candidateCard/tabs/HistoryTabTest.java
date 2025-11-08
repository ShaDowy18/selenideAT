package ru.t1.consulting.talentforce.tests.ui.candidates.candidateCard.tabs;

import io.qameta.allure.*;
import org.junit.jupiter.api.*;
import ru.t1.consulting.talentforce.api.service.administration.Recovery;
import ru.t1.consulting.talentforce.api.service.candidate.CandidateVacancyApi;
import ru.t1.consulting.talentforce.db.model.CandidateModel;
import ru.t1.consulting.talentforce.db.model.UserModel;
import ru.t1.consulting.talentforce.db.model.VacancyModel;
import ru.t1.consulting.talentforce.pages.BasePage;
import ru.t1.consulting.talentforce.pages.candidates.CandidateViewPage;
import ru.t1.consulting.talentforce.pages.candidates.CandidateViewPage.Tabs;
import ru.t1.consulting.talentforce.pages.elements.tabs.candidates.SelectionStageCandidateTab;
import ru.t1.consulting.talentforce.tests.BaseTest;
import ru.t1.consulting.talentforce.utils.annotation.Priority;
import ru.t1.consulting.talentforce.utils.annotation.PriorityLevel;
import ru.t1.consulting.talentforce.utils.annotation.Ui;

import static com.codeborne.selenide.Selenide.page;
import static io.qameta.allure.Allure.step;
import static ru.t1.consulting.talentforce.steps.LoginSteps.openPage;
import static ru.t1.consulting.talentforce.testdata.entitiesManager.CandidateManager.SelectionStage.CUSTOMER_RESUME;
import static ru.t1.consulting.talentforce.utils.extentions.UiTestExtension.idRoleAutoRecruiter;

@Ui
@Owner("atsurupa")
@TmsLink("HRCRM-1670")
@Priority(PriorityLevel.MEDIUM)
@Epic("Кандидаты")
@Feature("Карточка кандидата")
@DisplayName("Вкладки")
@Story("Вкладка \"История\"")
public class HistoryTabTest extends BaseTest {

    private UserModel admin;
    private CandidateModel candidate;
    private UserModel user;
    private VacancyModel vacancy;
    private String dateLastHistoryRecord;

    @BeforeEach
    public void prepareTD() {
        admin = userManager.createAdmin();
        user = userManager.createUser(idRoleAutoRecruiter);
        candidate = candidateManager.createCandidate(user);
        vacancy = vacancyManager.createVacancy();
        new Recovery(admin).clearRedisCache();
    }

    @AfterEach
    public void clearTD() {
        userManager.deleteUser(user);
        candidateManager.deleteCandidate(candidate);
        vacancyManager.deleteVacancy(vacancy);
        userManager.deleteUser(admin);
    }

    @Test
    @AllureId("608")
    @Tag("Smoke")
    @DisplayName("ТК1. Запись о прикреплении кандидата к вакансии")
    public void recordOfAttachmentToVacancy() {
        step("Прикрепить кандидата к вакансии", () -> {
            openPage(user, CandidateViewPage.class, candidate.getId())
                    .clickOnButtonTakeOn()
                    .getVacancyTable()
                    .selectVacancy(vacancy)
                    .getCandidateAttachmentPage()
                    .clickAttachButton()
                    .checkCandidateFio(candidate);
            dateLastHistoryRecord = BasePage.convertDate(sql.getSQLCandidates().getDateLastHistoryRecordCandidate(candidate.getId()).substring(0, 10), "yyyy-MM-dd", "dd.MM.yyyy");
        });
        page(CandidateViewPage.class)
                .goToTab(Tabs.HISTORY)
                .getHistoryTab()
                .checkDateOFEditing(dateLastHistoryRecord)
                .checkRecordAttachingToVacancy(candidate, vacancy);
    }

    @Test
    @AllureId("25045")
    @Tag("Smoke")
    @DisplayName("ТК2. Запись о переводе кандидата на этап")
    public void recordOfTransferToStage() {
        step("Перевести кандидата на этап", () -> {
            new CandidateVacancyApi(user).addCandidateToVacancy(candidate.getId(), vacancy.getId());
            openPage(user, CandidateViewPage.class, candidate.getId())
                    .openSelectionStagesPanel()
                    .openStagesOnVacancy(vacancy)
                    .goToStage(CUSTOMER_RESUME, SelectionStageCandidateTab.StageBlock.class)
                    .checkCurrentStage(CUSTOMER_RESUME);
            page(SelectionStageCandidateTab.StageBlock.class)
                    .closeStageBlock();
            dateLastHistoryRecord = BasePage.convertDate(sql.getSQLCandidates().getDateLastHistoryRecordCandidate(candidate.getId()).substring(0, 10), "yyyy-MM-dd", "dd.MM.yyyy");
        });
        page(CandidateViewPage.class)
                .goToTab(Tabs.HISTORY)
                .getHistoryTab()
                .checkRecordTransferToStage(user, vacancy, CUSTOMER_RESUME.getName());
    }

    @Test
    @AllureId("25046")
    @DisplayName("ТК3. Запись об откреплении кандидата от вакансии")
    public void recordOfDetachmentFromVacancy() {
        step("Открепить кандидата от вакансии", () -> {
            new CandidateVacancyApi(user).addCandidateToVacancy(candidate.getId(), vacancy.getId());
            openPage(user, CandidateViewPage.class, candidate.getId())
                    .openSelectionStagesPanel()
                    .openStagesOnVacancy(vacancy)
                    .clickDetachFromVacancy(vacancy)
                    .clickButton("Ок");
            dateLastHistoryRecord = BasePage.convertDate(sql.getSQLCandidates().getDateLastHistoryRecordCandidate(candidate.getId()).substring(0, 10), "yyyy-MM-dd", "dd.MM.yyyy");
        });
        page(CandidateViewPage.class)
                .goToTab(Tabs.HISTORY)
                .getHistoryTab()
                .checkRecordDetachingCandidateFromVacancy(user, vacancy);

    }
}
