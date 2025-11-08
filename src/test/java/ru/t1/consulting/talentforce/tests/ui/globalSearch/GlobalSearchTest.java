package ru.t1.consulting.talentforce.tests.ui.globalSearch;

import com.codeborne.selenide.Selenide;
import io.qameta.allure.*;
import org.junit.jupiter.api.*;
import ru.t1.consulting.talentforce.api.service.candidate.CandidateApiManager;
import ru.t1.consulting.talentforce.db.model.CandidateModel;
import ru.t1.consulting.talentforce.db.model.UserModel;
import ru.t1.consulting.talentforce.pages.BasePage;
import ru.t1.consulting.talentforce.pages.GlobalSearchPage;
import ru.t1.consulting.talentforce.pages.candidates.CandidatePage;
import ru.t1.consulting.talentforce.pages.candidates.CandidateViewPage;
import ru.t1.consulting.talentforce.pages.elements.modalwindows.FilterModalWindow;
import ru.t1.consulting.talentforce.tests.BaseTest;
import ru.t1.consulting.talentforce.utils.annotation.Ui;

import static io.qameta.allure.Allure.step;
import static ru.t1.consulting.talentforce.pages.elements.table.GlobalSearchTable.SearchTableColumns.FULL_NAME;
import static ru.t1.consulting.talentforce.pages.elements.table.GlobalSearchTable.SearchTableColumns.LAST_WORK;
import static ru.t1.consulting.talentforce.steps.LoginSteps.openPage;
import static ru.t1.consulting.talentforce.utils.extentions.UiTestExtension.idRoleAutoRecruiter;

@Ui
@Owner("svfedorov")
@Epic("Глобальный поиск")
@Feature("Поиск")
@DisplayName("Работа поиска")
public class GlobalSearchTest extends BaseTest {

    private static final String documentName = "Petrova.doc";
    private static UserModel user;
    private static CandidateModel candidate;
    private GlobalSearchPage searchPage;

    @BeforeAll
    public static void setUp() {
        user = userManager.createUser(idRoleAutoRecruiter);
        openPage(user, CandidatePage.class)
                .addCandidateImport()
                .clickImportType("Групповой импорт резюме")
                .uploadValidDocument("src/test/resources/file/resumes/" + documentName)
                .checkButtonActivity("Завершить", true)
                .clickComplete();
        candidate = sql.getSQLCandidates().getLastCandidate(user.getId());
        Selenide.closeWebDriver();
    }

    @AfterAll
    public static void cleanUp() {
        new CandidateApiManager().deleteCandidate(user, candidate.getId());
        userManager.deleteUser(user);
    }

    @BeforeEach
    @Step("Предусловия теста")
    public void openSearchPage() {
        searchPage = openPage(user, GlobalSearchPage.class);
    }

    @Test
    @AllureId("26603")
    @DisplayName("Глобальный поиск при установке области поиска \"Все резюме\"")
    public void checkSearchResume() {
        int candidateCountBySpecialty = sql.getSQLCandidates().getListCandidatesResumeByPhrase(candidate.getLast_post()).size();
        int candidateCountByLastWork = sql.getSQLCandidates().getCountCandidatesByFilter(FilterModalWindow.CandidateFiller.LAST_WORK,
                candidate.getLast_work(), true);
        searchPage
                .setSearchParameter("Область поиска", "Все резюме")
                .search(candidate.getLast_post())
                .checkResultCount(candidateCountBySpecialty);
        new GlobalSearchPage()
                .search(candidate.getLast_work())
                .checkResultCount(candidateCountByLastWork)
                .getResultTable()
                .checkColumnValue(LAST_WORK, candidate.getLast_work());
    }

    @Test
    @AllureId("26607")
    @Issue("HRCRM-16637")
    @DisplayName("Глобальный поиск при установке области поиска \"Вложенные файлы\"")
    public void checkSearchFiles() {
        searchPage
                .setSearchParameter("Область поиска", "Вложенные файлы")
                .search("ЛИНУС")
                .getResultTable()
                .checkColumnValue(FULL_NAME, "Петрова Елена");
        searchPage
                .search("Диплом с отличием. Присвоена квалификация: «Бухгалтер»")
                .getResultTable()
                .checkColumnValue(FULL_NAME, "Петрова Елена");
    }

    @Test
    @AllureId("26608")
    @Issue("HRCRM-16638")
    @DisplayName("Глобальный поиск при установке области поиска \"Комментарии\"")
    public void checkSearchComments() {
        String comment = BasePage.getTimeNow();
        step("Подготовка ТД", () -> {
            openPage(CandidateViewPage.class, candidate.getId())
                    .goToTab(CandidateViewPage.Tabs.COMMENTS)
                    .getCommentTab()
                    .addComment(comment, false);
            searchPage = openPage(GlobalSearchPage.class);
        });
        searchPage
                .setSearchParameter("Область поиска", "Комментарии")
                .search(comment)
                .getResultTable()
                .checkColumnValue(FULL_NAME, candidate.getName());
    }


    @Test
    @AllureId("26610")
    @DisplayName("Глобальный поиск при установке типа поиска \"Все слова\"")
    public void checkSearchWithAllWords() {
        int candidateCountByName = sql.getSQLCandidates().getCountCandidatesAllWords(FilterModalWindow.CandidateFiller.FULL_NAME,
                candidate.getLast_name() + " " + candidate.getMiddle_name());
        searchPage
                .setSearchParameter("Тип поиска", "Все слова")
                .search(candidate.getLast_name() + " " + candidate.getMiddle_name())
                .checkResultCount(candidateCountByName)
                .getResultTable()
                .checkColumnValue(FULL_NAME, candidate.getName());
    }

    @Test
    @AllureId("26611")
    @DisplayName("Глобальный поиск при установке типа поиска \"Любое из слов\"")
    public void checkSearchWithAnyWord() {
        int candidateCount = sql.getSQLCandidates().getCountCandidatesByTwoFilter(
                FilterModalWindow.CandidateFiller.FIRST_NAME, candidate.getFirst_name(),
                FilterModalWindow.CandidateFiller.MIDDLE_NAME, candidate.getMiddle_name());
        searchPage
                .setSearchParameter("Тип поиска", "Любое из слов")
                .search(candidate.getFirst_name() + " " + candidate.getMiddle_name())
                .checkResultCount(candidateCount)
                .getResultTable()
                .checkColumnValue(FULL_NAME, candidate.getFirst_name(), candidate.getMiddle_name());
    }

    @Test
    @AllureId("26612")
    @DisplayName("Глобальный поиск при установке типа поиска \"Точная фраза\"")
    public void checkSearchWithExactPhrase() {
        int candidateCountByName = sql.getSQLCandidates().getCountCandidatesByFilter(FilterModalWindow.CandidateFiller.FULL_NAME,
                candidate.getName(), false);
        searchPage
                .setSearchParameter("Тип поиска", "Точная фраза")
                .search(candidate.getName())
                .checkResultCount(candidateCountByName)
                .getResultTable()
                .checkColumnValue(FULL_NAME, candidate.getName());
    }
}
