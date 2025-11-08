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
import static ru.t1.consulting.talentforce.pages.elements.modalwindows.FilterModalWindow.CandidateFiller.*;
import static ru.t1.consulting.talentforce.pages.elements.modalwindows.SortingModalWindow.SortField.DATE_CREATED;
import static ru.t1.consulting.talentforce.pages.elements.modalwindows.SortingModalWindow.SortType.DESCENDING;
import static ru.t1.consulting.talentforce.pages.elements.table.CandidateTable.CandidateTableColumns.FULL_NAME;
import static ru.t1.consulting.talentforce.steps.LoginSteps.openPage;

@Ui
@Priority(PriorityLevel.MEDIUM)
@Epic("Вакансии")
@Feature("Карточка вакансии")
@DisplayName("Вкладки")
@Story("Вкладка \"Кандидаты\" (фильтры)")
public class CandidatesTabFilterTest extends BaseTest {

    private UserModel admin;
    private UserModel user;
    private CandidateModel candidate1;
    private CandidateModel candidate2;
    private CandidateModel candidate3;
    private CandidateModel candidate4;
    private VacancyModel vacancy;

    private VacancyModel vacancy2;
    private CandidatesListTab candidatesListTab;
    private List<String> listCandidatesFilterOnVacancy;
    private List<String> listCandidatesFilterOnVacancy2;
    private List<String> listCandidatesDefault;
    private List<String> listCandidatesDefaultOnVacancy;

    @BeforeEach
    @Step("Подготовка тестовых данных")
    public void setUp() {
        step("Создание пользователей", () -> {
            admin = userManager.createAdmin();
            user = userManager.createUser(UiTestExtension.idRoleAutoRecruiter);
        });
        step("Создание вакансий", () -> {
            vacancy = vacancyManager.createVacancy(user);
            vacancy2 = vacancyManager.createVacancy(user);
        });
        step("Создание кандидатов", () -> {
            candidate1 = candidateManager.createCandidate(user);
            candidate2 = candidateManager.createCandidate(user);
            candidate3 = candidateManager.createCandidate(user);
            candidate4 = candidateManager.createCandidate(user);
            sql.getSQLCandidates().setCandidateFIO(candidate3);
        });
        step("Прикрепление кандидатов к вакансиям", () -> {
            candidateManager.addCandidateToVacancy(candidate1, vacancy, user);
            candidateManager.addCandidateToVacancy(candidate2, vacancy, user);
            candidateManager.addCandidateToVacancy(candidate4, vacancy, user);
            candidateManager.addCandidateToVacancy(candidate1, vacancy2, user);
            candidateManager.addCandidateToVacancy(candidate2, vacancy2, user);
            candidateManager.addCandidateToVacancy(candidate4, vacancy2, user);
        });
        listCandidatesDefaultOnVacancy = sql.getSQLCandidates().getListCandidateBySortingOnVacancy(DATE_CREATED, DESCENDING, vacancy);
        listCandidatesFilterOnVacancy = sql.getSQLCandidates()
                .getListCandidatesByTwoFilterOnVacancy(FIRST_NAME, candidate1.getFirst_name(), ADDED, user.getId(), vacancy);
        listCandidatesFilterOnVacancy2 = sql.getSQLCandidates()
                .getListCandidateBySortingOnVacancy(DATE_CREATED, DESCENDING, vacancy2);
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
    @AllureId("25151")
    @DisplayName("ТК1. Проверка сохранения фильтра при переключении вкладок")
    public void checkFiltersSavedWhenSwitchingTab() {
        step("Установить новые значения фильтра", () -> {
            candidatesListTab.checkActiveFilterIcon(true)
                    .clickButtonFilter()
                    .setValue(FIRST_NAME, candidate1.getFirst_name())
                    .setValue(ADDED, user.getLast_name() + " " + user.getFirst_name())
                    .checkButtonClickable("Сбросить", true)
                    .clickButton("Применить");
            candidatesListTab.checkActiveFilterIcon(true)
                    .getCandidateTable()
                    .checkListValues(FULL_NAME, listCandidatesFilterOnVacancy);
        });
        page(VacancyViewPage.class).goToTab(HistoryTab.class);
        step("Проверить сохранение установленных значений", () -> {
            page(VacancyViewPage.class).goToTab(CandidatesListTab.class)
                    .getCandidateTable()
                    .checkListValues(FULL_NAME, listCandidatesFilterOnVacancy);
            candidatesListTab.checkActiveFilterIcon(true)
                    .clickButtonFilter()
                    .checkCurrentFieldValue(FIRST_NAME, candidate1.getFirst_name())
                    .checkCurrentFieldValue(ADDED, user.getLast_name() + " " + user.getFirst_name())
                    .checkButtonClickable("Сбросить", true);
        });
    }

    @Test
    @AllureId("25152")
    @DisplayName("ТК2. Проверка обособленности фильтра от вкладки \"Отклики\"")
    public void checkIsolationFiltersFromResponsesTab() {
        step("Установить новые значения фильтра", () -> {
            candidatesListTab.checkActiveFilterIcon(true)
                    .clickButtonFilter()
                    .setValue(FIRST_NAME, candidate1.getFirst_name())
                    .setValue(ADDED, user.getLast_name() + " " + user.getFirst_name())
                    .checkButtonClickable("Сбросить", true)
                    .clickButton("Применить");
            candidatesListTab.checkActiveFilterIcon(true)
                    .getCandidateTable()
                    .checkListValues(FULL_NAME, listCandidatesFilterOnVacancy);
        });
        step("Проверить отсутствие установленных значений на вкладке \"Отклики\"", () -> {
            page(VacancyViewPage.class).goToTab(ResponsesTab.class)
                    .checkActiveFilterIcon(false)
                    .clickButtonFilter()
                    .checkCurrentFieldValue(FIRST_NAME, "")
                    .checkButtonClickable("Сбросить", false);
        });
    }

    @Test
    @AllureId("25144")
    @DisplayName("ТК3. Проверка обособленности фильтра от другой вакансии")
    public void checkIsolationFiltersFromOtherVacancy() {
        step("Установить новые значения фильтра", () -> {
            candidatesListTab.checkActiveFilterIcon(true)
                    .clickButtonFilter()
                    .setValue(FIRST_NAME, candidate1.getFirst_name())
                    .setValue(ADDED, user.getLast_name() + " " + user.getFirst_name())
                    .checkButtonClickable("Сбросить", true)
                    .clickButton("Применить");
            candidatesListTab.getCandidateTable()
                    .checkListValues(FULL_NAME, listCandidatesFilterOnVacancy);
        });
        step("Проверить отсутствие установленных значений на другой вакансии", () -> {
            openPage(VacancyViewPage.class, vacancy2.getId())
                    .goToTab(CandidatesListTab.class)
                    .getCandidateTable()
                    .checkListValues(FULL_NAME, listCandidatesFilterOnVacancy2);
            candidatesListTab.checkActiveFilterIcon(true)
                    .clickButtonFilter()
                    .checkCurrentFieldValue(FIRST_NAME, "")
                    .checkCurrentFieldValue(ADDED, "")
                    .checkButtonClickable("Сбросить", false);
        });
    }

    @Test
    @AllureId("25145")
    @DisplayName("ТК4. Проверка обособленности фильтра от списка кандидатов")
    public void checkIsolationFiltersFromCandidateList() {
        step("Установить новые значение фильтра", () -> {
            candidatesListTab
                    .clickButtonFilter()
                    .setValue(FIRST_NAME, candidate1.getFirst_name())
                    .setValue(ADDED, user.getLast_name() + " " + user.getFirst_name())
                    .checkButtonClickable("Сбросить", true)
                    .clickButton("Применить");
            candidatesListTab.checkActiveFilterIcon(true)
                    .getCandidateTable()
                    .checkListValues(FULL_NAME, listCandidatesFilterOnVacancy);
        });
        step("Проверить отсутствие установленных значений в модуле кандидатов", () -> {
            openPage(CandidatePage.class)
                    .getCandidateTable()
                    .checkListValues(FULL_NAME, listCandidatesDefault);
            page(CandidatePage.class)
                    .checkActiveFilterIcon(false)
                    .clickButtonFilter()
                    .checkCurrentFieldValue(FIRST_NAME, "")
                    .checkCurrentFieldValue(ADDED, "")
                    .checkButtonClickable("Сбросить", false);
        });
    }

    @Test
    @AllureId("25146")
    @DisplayName("ТК5. Проверка отсутствия сохранения фильтрации")
    public void checkFiltersValuesNotSaved() {
        step("Установить новые значения фильтра", () -> {
            candidatesListTab.checkActiveFilterIcon(true)
                    .clickButtonFilter()
                    .setValue(FIRST_NAME, candidate1.getFirst_name())
                    .setValue(ADDED, user.getLast_name() + " " + user.getFirst_name())
                    .checkButtonClickable("Сбросить", true)
                    .clickButton("Применить");
            candidatesListTab.checkActiveFilterIcon(true)
                    .getCandidateTable()
                    .checkListValues(FULL_NAME, listCandidatesFilterOnVacancy);
        });
        page(MainNavigationSidebar.class).goToModule(CandidatePage.class)
                .checkHeader();
        step("Проверить отсутствие установленных значений", () -> {
            openPage(VacancyViewPage.class, vacancy.getId())
                    .goToTab(CandidatesListTab.class)
                    .getCandidateTable()
                    .checkListValues(FULL_NAME, listCandidatesDefaultOnVacancy);
            candidatesListTab.checkActiveFilterIcon(true)
                    .clickButtonFilter()
                    .checkCurrentFieldValue(FIRST_NAME, "")
                    .checkCurrentFieldValue(ADDED, "")
                    .checkButtonClickable("Сбросить", false);
        });
    }

    @Test
    @AllureId("28469")
    @DisplayName("ТК6. Проверка сохранения и отображения шаблона в фильтре")
    public void checkSavedAndDisplayedTemplateInFilter() {
        step("Проверить сохранение шаблона фильтра", () -> {
            candidatesListTab.checkActiveFilterIcon(true)
                    .clickButtonFilter()
                    .setValue(LAST_NAME, candidate1.getLast_name())
                    .saveTemplate(candidate1.getLast_name(), true)
                    .clickButton("Применить");
            candidatesListTab.checkActiveFilterIcon(true)
                    .getCandidateTable()
                    .checkListValues(FULL_NAME, listCandidatesFilterOnVacancy);
        });
        step("Проверить сброс фильтра", () -> {
            candidatesListTab.checkActiveFilterIcon(true)
                    .clickButtonFilter()
                    .clickButton("Сбросить")
                    .clickButton("Применить");
            candidatesListTab.getCandidateTable()
                    .checkListValues(FULL_NAME, listCandidatesDefaultOnVacancy);
        });
        step("Проверить фильтрацию по шаблону", () -> {
            candidatesListTab.checkActiveFilterIcon(false)
                    .clickButtonFilter()
                    .selectListDropDownValues(TEMPLATE, candidate1.getLast_name())
                    .clickButton("Применить");
            candidatesListTab.checkActiveFilterIcon(true)
                    .getCandidateTable()
                    .checkListValues(FULL_NAME, listCandidatesFilterOnVacancy);
        });
    }
}
