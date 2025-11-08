package ru.t1.consulting.talentforce.tests.ui.vacancies.vacancyCard.tabs;

import io.qameta.allure.*;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import ru.t1.consulting.talentforce.api.service.administration.Recovery;
import ru.t1.consulting.talentforce.db.model.CandidateModel;
import ru.t1.consulting.talentforce.db.model.UserModel;
import ru.t1.consulting.talentforce.db.model.VacancyModel;
import ru.t1.consulting.talentforce.pages.candidates.CandidatePage;
import ru.t1.consulting.talentforce.pages.elements.tabs.MainNavigationSidebar;
import ru.t1.consulting.talentforce.pages.elements.tabs.vacancy.CandidatesListTab;
import ru.t1.consulting.talentforce.pages.elements.tabs.vacancy.HistoryTab;
import ru.t1.consulting.talentforce.pages.elements.tabs.vacancy.ResponsesTab;
import ru.t1.consulting.talentforce.pages.vacancies.VacancyViewPage;
import ru.t1.consulting.talentforce.tests.BaseTest;
import ru.t1.consulting.talentforce.utils.annotation.Priority;
import ru.t1.consulting.talentforce.utils.annotation.PriorityLevel;
import ru.t1.consulting.talentforce.utils.annotation.Ui;
import ru.t1.consulting.talentforce.utils.extentions.UiTestExtension;

import java.util.List;

import static com.codeborne.selenide.Selenide.page;
import static io.qameta.allure.Allure.step;
import static ru.t1.consulting.talentforce.pages.elements.modalwindows.SortingModalWindow.SortField.DATE_CREATED;
import static ru.t1.consulting.talentforce.pages.elements.modalwindows.SortingModalWindow.SortType.ASCENDING;
import static ru.t1.consulting.talentforce.pages.elements.modalwindows.SortingModalWindow.SortType.DESCENDING;
import static ru.t1.consulting.talentforce.pages.elements.table.CandidateTable.CandidateTableColumns.FULL_NAME;
import static ru.t1.consulting.talentforce.steps.LoginSteps.openPage;

@Ui
@Priority(PriorityLevel.MEDIUM)
@Epic("Вакансии")
@Feature("Карточка вакансии")
@DisplayName("Вкладки")
@Story("Вкладка \"Кандидаты\" (сортировка)")
public class CandidatesTabSortingTest extends BaseTest {

    private UserModel admin;
    private UserModel user;
    private CandidateModel candidate1;
    private CandidateModel candidate2;
    private CandidateModel candidate3;
    private CandidateModel candidate4;
    private VacancyModel vacancy;
    private VacancyModel vacancy2;
    private CandidatesListTab candidatesListTab;
    private List<String> listCandidatesSortingOnVacancy;
    private List<String> listCandidatesSortingOnVacancyDefault;
    private List<String> listCandidatesSortingOnVacancy2;
    private List<String> listCandidatesDefault;


    @BeforeEach
    @Step("Подготовка тестовых данных")
    public void setUp() {
        admin = userManager.createAdmin();
        user = userManager.createUser(UiTestExtension.idRoleAutoRecruiter);
        vacancy = vacancyManager.createVacancy(user);
        vacancy2 = vacancyManager.createVacancy(user);
        candidate1 = candidateManager.createCandidate(user);
        candidate2 = candidateManager.createCandidate(user);
        candidate3 = candidateManager.createCandidate(user);
        candidate4 = candidateManager.createCandidate(user);
        sql.getSQLCandidates().setCandidateFIO(candidate3);
        candidateManager.addCandidateToVacancy(candidate1, vacancy, user);
        candidateManager.addCandidateToVacancy(candidate2, vacancy, user);
        candidateManager.addCandidateToVacancy(candidate4, vacancy, user);
        candidateManager.addCandidateToVacancy(candidate1, vacancy2, user);
        candidateManager.addCandidateToVacancy(candidate2, vacancy2, user);
        candidateManager.addCandidateToVacancy(candidate4, vacancy2, user);
        listCandidatesSortingOnVacancyDefault = sql.getSQLCandidates().getListCandidateBySortingOnVacancy(
                DATE_CREATED, DESCENDING, vacancy);
        listCandidatesSortingOnVacancy = sql.getSQLCandidates().getListCandidateBySortingOnVacancy(DATE_CREATED, ASCENDING, vacancy);
        listCandidatesSortingOnVacancy2 = sql.getSQLCandidates().getListCandidateBySortingOnVacancy(DATE_CREATED, DESCENDING, vacancy2);
        listCandidatesDefault = sql.getSQLCandidates().getListCandidateBySorting(DATE_CREATED, DESCENDING);
        new Recovery(admin).clearRedisCache();
        candidatesListTab = openPage(user, VacancyViewPage.class, vacancy.getId())
                .goToTab(CandidatesListTab.class);
    }

    @AfterEach
    @Step("Удаление тестовых данных")
    public void cleanUp() {
        userManager.deleteUser(admin);
        userManager.deleteUser(user);
        candidateManager.deleteCandidate(candidate1);
        candidateManager.deleteCandidate(candidate2);
        candidateManager.deleteCandidate(candidate3);
        candidateManager.deleteCandidate(candidate4);
        vacancyManager.deleteVacancy(vacancy);
        vacancyManager.deleteVacancy(vacancy2);
    }

    @Test
    @AllureId("25148")
    @DisplayName("ТК1. Проверка обособленности сортировки от списка кандидатов")
    public void checkIsolationSortingFromCandidateList() {
        step("Установить новые значение сортировки", () -> {
            candidatesListTab.checkActiveSortingIcon(false)
                    .clickButtonSorting()
                    .checkCurrentValues(DATE_CREATED, DESCENDING)
                    .setSorting(DATE_CREATED, ASCENDING)
                    .checkButtonClickable("Сбросить", true)
                    .clickButton("Применить");
            candidatesListTab.checkActiveSortingIcon(true)
                    .getCandidateTable()
                    .checkListValues(FULL_NAME, listCandidatesSortingOnVacancy);
        });
        step("Проверить отсутствие установленных значений в модуле кандидатов", () -> {
            page(MainNavigationSidebar.class).goToModule(CandidatePage.class)
                    .getCandidateTable()
                    .checkListValues(FULL_NAME, listCandidatesDefault);
            page(CandidatePage.class)
                    .checkActiveSortingIcon(false)
                    .clickButtonSorting()
                    .checkCurrentValues(DATE_CREATED, DESCENDING)
                    .checkButtonClickable("Сбросить", false);
        });
    }

    @Test
    @AllureId("25149")
    @DisplayName("ТК2. Проверка отсутствия сохранения сортировки")
    public void checkSortingValuesNotSaved() {
        step("Установить новые значения сортировки", () -> {
            candidatesListTab.checkActiveSortingIcon(false)
                    .clickButtonSorting()
                    .checkCurrentValues(DATE_CREATED, DESCENDING)
                    .setSorting(DATE_CREATED, ASCENDING)
                    .checkButtonClickable("Сбросить", true)
                    .clickButton("Применить");
            candidatesListTab.checkActiveSortingIcon(true)
                    .getCandidateTable()
                    .checkListValues(FULL_NAME, listCandidatesSortingOnVacancy);
        });
        refreshPage();
        step("Проверить отсутствие установленных значений", () -> {
            page(VacancyViewPage.class)
                    .goToTab(CandidatesListTab.class)
                    .getCandidateTable()
                    .checkListValues(FULL_NAME, listCandidatesSortingOnVacancyDefault);
            candidatesListTab.checkActiveSortingIcon(false)
                    .clickButtonSorting()
                    .checkCurrentValues(DATE_CREATED, DESCENDING)
                    .checkButtonClickable("Сбросить", false);
        });
    }

    @Test
    @AllureId("25150")
    @DisplayName("ТК3. Проверка сохранения сортировки при переключении вкладок")
    public void checkSortingSavedWhenSwitchingTab() {
        step("Установить новые значения сортировки", () -> {
            candidatesListTab.checkActiveSortingIcon(false)
                    .clickButtonSorting()
                    .setSorting(DATE_CREATED, ASCENDING)
                    .checkButtonClickable("Сбросить", true)
                    .clickButton("Применить");
            candidatesListTab.checkActiveSortingIcon(true)
                    .getCandidateTable()
                    .checkListValues(FULL_NAME, listCandidatesSortingOnVacancy);
        });
        page(VacancyViewPage.class).goToTab(HistoryTab.class);
        step("Проверить сохранение установленных значений", () -> {
            page(VacancyViewPage.class).goToTab(CandidatesListTab.class)
                    .getCandidateTable()
                    .checkListValues(FULL_NAME, listCandidatesSortingOnVacancy);
            candidatesListTab.checkActiveSortingIcon(true)
                    .clickButtonSorting()
                    .checkCurrentValues(DATE_CREATED, ASCENDING)
                    .checkButtonClickable("Сбросить", true);
        });
    }

    @Test
    @AllureId("25153")
    @DisplayName("ТК4. Проверка обособленности сортировки от вкладки \"Отклики\"")
    public void checkIsolationSortingFromResponsesTab() {
        step("Установить новые значения сортировки", () -> {
            candidatesListTab.checkActiveSortingIcon(false)
                    .clickButtonSorting()
                    .setSorting(DATE_CREATED, ASCENDING)
                    .checkButtonClickable("Сбросить", true)
                    .clickButton("Применить");
            candidatesListTab.checkActiveSortingIcon(true)
                    .getCandidateTable()
                    .checkListValues(FULL_NAME, listCandidatesSortingOnVacancy);
        });
        step("Проверить отсутствие установленных значений на вкладке \"Отклики\"", () -> {
            page(VacancyViewPage.class).goToTab(ResponsesTab.class)
                    .checkActiveSortingIcon(false)
                    .clickButtonSorting()
                    .checkCurrentValues(DATE_CREATED, DESCENDING)
                    .checkButtonClickable("Сбросить", false);
        });
    }

    @Test
    @AllureId("25147")
    @DisplayName("ТК5. Проверка обособленности сортировки от другой вакансии")
    public void checkIsolationSortingFromOtherVacancy() {
        step("Установить новые значения сортировки", () -> {
            candidatesListTab.checkActiveSortingIcon(false)
                    .clickButtonSorting()
                    .setSorting(DATE_CREATED, ASCENDING)
                    .checkButtonClickable("Сбросить", true)
                    .clickButton("Применить");
            candidatesListTab.checkActiveSortingIcon(true)
                    .getCandidateTable()
                    .checkListValues(FULL_NAME, listCandidatesSortingOnVacancy);
        });
        step("Проверить отсутствие установленных значений на другой вакансии", () -> {
            openPage(VacancyViewPage.class, vacancy2.getId())
                    .goToTab(CandidatesListTab.class)
                    .getCandidateTable()
                    .checkListValues(FULL_NAME, listCandidatesSortingOnVacancy2);
            candidatesListTab.checkActiveSortingIcon(false)
                    .clickButtonSorting()
                    .checkCurrentValues(DATE_CREATED, DESCENDING)
                    .checkButtonClickable("Сбросить", false);
        });
    }
}
