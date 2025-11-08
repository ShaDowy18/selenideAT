package ru.t1.consulting.talentforce.tests.ui.candidates.candidateCard.tabs;

import io.qameta.allure.*;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import ru.t1.consulting.talentforce.db.model.CandidateModel;
import ru.t1.consulting.talentforce.db.model.UserModel;
import ru.t1.consulting.talentforce.pages.candidates.CandidatePage;
import ru.t1.consulting.talentforce.pages.candidates.CandidateViewPage;
import ru.t1.consulting.talentforce.pages.candidates.duplication.ComparingDuplicatesPage;
import ru.t1.consulting.talentforce.tests.BaseTest;
import ru.t1.consulting.talentforce.utils.annotation.Ui;

import static com.codeborne.selenide.Selenide.page;
import static ru.t1.consulting.talentforce.pages.candidates.CandidateViewPage.Tabs.DUPLICATES;
import static ru.t1.consulting.talentforce.steps.LoginSteps.openPage;
import static ru.t1.consulting.talentforce.testdata.entitiesManager.CandidateManager.MeansOfCommunication.EMAIL;
import static ru.t1.consulting.talentforce.utils.extentions.UiTestExtension.idRoleAutoRecruiter;

@Ui
@Owner("svfedorov")
@TmsLink("HRCRM-13788")
@Epic("Кандидаты")
@Feature("Карточка кандидата")
@DisplayName("Вкладки")
@Story("Вкладка \"Дубли\"")
public class DuplicatesTabTest extends BaseTest {

    private static UserModel user;
    private static CandidateModel candidate;
    private static CandidateModel duplicate;
    private static CandidateModel uniqueCandidate;

    @BeforeAll
    public static void prepareTD() {
        user = userManager.createUser(idRoleAutoRecruiter);
//        duplicateCandidateA = candidateManager.createCandidateForDeduplication(user);
//        duplicateCandidateB = candidateManager.createDuplicateForCandidate(user, duplicateCandidateA);
//        uniqueCandidate = candidateManager.createCandidateWithRequiredFields(user);
        candidate = candidateManager.createCandidateModel();
        String email = gtd.generateRealEmail(String.valueOf(candidate.getCandidates_number()));
        candidateManager.addMeanOfCommunication(candidate, EMAIL, email);
        String candidateId = openPage(user, CandidatePage.class)
                .addCandidateManual()
                .fillInputField("Фамилия", candidate.getLast_name())
                .fillInputField("Имя", candidate.getFirst_name())
                .fillInputField("Отчество", candidate.getMiddle_name())
                .addCommunication("Почта", email)
                .clickSave(true)
                .getIdFromUrl();
        candidate.setId(candidateId);
        duplicate = candidateManager.createCandidateModel();
        openPage(CandidatePage.class)
                .addCandidateManual()
                .fillInputField("Фамилия", duplicate.getLast_name())
                .fillInputField("Имя", duplicate.getFirst_name())
                .fillInputField("Отчество", duplicate.getMiddle_name())
                .addCommunication("Почта", email)
                .clickSave(false);
        String duplicateId = page(ComparingDuplicatesPage.class)
                .checkHeader("Кандидаты", duplicate.getName(), "Сравнить дубли")
                .clickSave()
                .getIdCandidateFromUrl();
        page(CandidateViewPage.class).openNavigationSidebar().logOut();
        duplicate.setId(duplicateId);
        uniqueCandidate = candidateManager.createCandidate(user);
    }

    @AfterAll
    public static void clearTD() {
        userManager.deleteUser(user);
        candidateManager.deleteCandidate(candidate);
        candidateManager.deleteCandidate(duplicate);
        candidateManager.deleteCandidate(uniqueCandidate);
    }

    @Test
    @AllureId("27780")
    @DisplayName("Отображение вкладки Дубли в карточке кандидата с дублями")
    public void checkTabWithDuplicates() {
        openPage(CandidateViewPage.class, candidate.getId())
                .checkSubPanelTabs("Дубли", true)
                .checkDuplicateCountDisplayed(true, 1)
                .goToTab(DUPLICATES)
                .getDuplicatesTab()
                .getDuplicateTable()
                .checkHeadings()
                .clickLinkRow("Действие", duplicate.getLast_name());
        page(ComparingDuplicatesPage.class)
                .checkHeader("Кандидаты", duplicate.getName(), "Сравнить дубли")
                .checkButtons();
    }

    @Test
    @AllureId("28142")
    @DisplayName("Отображение вкладки Дубли в карточке уникального кандидата")
    public void checkTabUniqueCandidate() {
        openPage(user, CandidateViewPage.class, uniqueCandidate.getId())
                .checkSubPanelTabs("Дубли", true)
                .checkDuplicateCountDisplayed(false, null)
                .goToTab(DUPLICATES)
                .getDuplicatesTab()
                .checkAlertDuplicates();
    }
}
