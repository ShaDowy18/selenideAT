package ru.t1.consulting.talentforce.tests.ui.vacancies.vacancyCard.attachCandidates;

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
import ru.t1.consulting.talentforce.pages.elements.modalwindows.FilterModalWindow;
import ru.t1.consulting.talentforce.pages.elements.table.CandidateTable;
import ru.t1.consulting.talentforce.pages.elements.tabs.MainNavigationSidebar;
import ru.t1.consulting.talentforce.pages.vacancies.VacancyAttachmentPage;
import ru.t1.consulting.talentforce.pages.vacancies.VacancyViewPage;
import ru.t1.consulting.talentforce.tests.BaseTest;
import ru.t1.consulting.talentforce.utils.annotation.Priority;
import ru.t1.consulting.talentforce.utils.annotation.PriorityLevel;
import ru.t1.consulting.talentforce.utils.annotation.Ui;
import ru.t1.consulting.talentforce.utils.extentions.UiTestExtension;

import java.util.List;

import static com.codeborne.selenide.Selenide.page;
import static com.codeborne.selenide.Selenide.refresh;
import static io.qameta.allure.Allure.step;
import static ru.t1.consulting.talentforce.pages.elements.modalwindows.FilterModalWindow.CandidateFiller.FULL_NAME;
import static ru.t1.consulting.talentforce.pages.elements.modalwindows.FilterModalWindow.CandidateFiller.GENDER;
import static ru.t1.consulting.talentforce.pages.elements.modalwindows.SortingModalWindow.SortField.DATE_CREATED;
import static ru.t1.consulting.talentforce.pages.elements.modalwindows.SortingModalWindow.SortType.DESCENDING;
import static ru.t1.consulting.talentforce.pages.vacancies.VacancyViewPage.VacancyButton.ATTACH_CANDIDATE_BUTTON;
import static ru.t1.consulting.talentforce.steps.LoginSteps.openPage;

@Ui
@Owner("slavrentev")
@TmsLink("HRCRM-1821")
@Priority(PriorityLevel.HIGH)
@Epic("Вакансии")
@Feature("Карточка вакансии")
@DisplayName("Прикрепление кандидатов")
@Story("Фильтры")
public class AttachCandidateFilterTest extends BaseTest {

    private UserModel admin;
    private UserModel user;
    private VacancyModel vacancy;
    private CandidateModel candidate;
    private String gender;
    private VacancyAttachmentPage vacancyAttachmentPage;
    private List<String> listCandidatesDefault;
    private List<String> listCandidatesResultTwoFilters;
    private List<String> listCandidatesResultOneFilter;


    @BeforeEach
    @Step("Подготовка тестовых данных")
    public void setUp() {
        admin = userManager.createAdmin();
        user = userManager.createUser(UiTestExtension.idRoleAutoRecruiter);
        vacancy = vacancyManager.createVacancy();
        candidate = candidateManager.createCandidate();
        gender = candidate.getGender().equals("MALE") ? "Мужской" : "Женский";
        listCandidatesDefault = sql.getSQLCandidates().getListCandidateBySorting(DATE_CREATED, DESCENDING);
        listCandidatesResultOneFilter = sql.getSQLCandidates().getListCandidatesByFilter(FULL_NAME, candidate.getName(), false);
        listCandidatesResultTwoFilters = sql.getSQLCandidates().getListCandidatesByTwoFilter(FULL_NAME, candidate.getName(), GENDER, candidate.getGender());
        new Recovery(admin).clearRedisCache();
        vacancyAttachmentPage = openPage(user, VacancyViewPage.class, vacancy.getId())
                .clickButton(ATTACH_CANDIDATE_BUTTON, VacancyAttachmentPage.class)
                .checkBreadCrumbs("Вакансии", vacancy.getName(), "Прикрепление кандидатов");
    }

    @AfterEach
    @Step("Удаление тестовых данных")
    void cleanUp() {
        userManager.deleteUser(admin);
        userManager.deleteUser(user);
        candidateManager.deleteCandidate(candidate);
        vacancyManager.deleteVacancy(vacancy);
    }

    @Test
    @AllureId("625")
    @DisplayName("ТК1. Проверка фильтрации")
    public void candidateRecruitmentAndWorkingWithFilters() {
        step("Фильтрация по одному полю", () -> {
            vacancyAttachmentPage.checkActiveFilterIcon(false)
                    .clickButtonFilter()
                    .setValue(FULL_NAME, candidate.getName())
                    .checkButtonClickable("Сбросить", true)
                    .clickButton("Применить");
            vacancyAttachmentPage.checkActiveFilterIcon(true)
                    .getCandidateTable()
                    .checkListValues(CandidateTable.CandidateTableColumns.FULL_NAME, listCandidatesResultOneFilter);
        });
        step("Фильтрация по нескольким полям", () -> {
            vacancyAttachmentPage.clickButtonFilter()
                    .checkCurrentFieldValue(FULL_NAME, candidate.getName())
                    .clickButton("Сбросить");
            page(FilterModalWindow.class)
                    .setValue(FULL_NAME, candidate.getName())
                    .setValue(GENDER, gender)
                    .clickButton("Применить");
            vacancyAttachmentPage.checkActiveFilterIcon(true)
                    .getCandidateTable()
                    .checkListValues(CandidateTable.CandidateTableColumns.FULL_NAME, listCandidatesResultTwoFilters);
        });
    }

    @Test
    @AllureId("25154")
    @DisplayName("ТК2. Проверка обособленности фильтра от списка кандидатов")
    public void checkIsolationFilterFromCandidateList() {
        vacancyAttachmentPage.checkActiveFilterIcon(false)
                .clickButtonFilter()
                .setValue(FULL_NAME, candidate.getName())
                .setValue(GENDER, gender)
                .checkButtonClickable("Сбросить", true)
                .clickButton("Применить");
        vacancyAttachmentPage.checkActiveFilterIcon(true)
                .getCandidateTable()
                .checkListValues(CandidateTable.CandidateTableColumns.FULL_NAME, listCandidatesResultTwoFilters);
        page(MainNavigationSidebar.class)
                .goToModule(CandidatePage.class)
                .checkActiveFilterIcon(false)
                .getCandidateTable()
                .checkListValues(CandidateTable.CandidateTableColumns.FULL_NAME, listCandidatesDefault);
        page(CandidatePage.class)
                .clickButtonFilter()
                .checkCurrentFieldValue(FULL_NAME, "")
                .checkCurrentFieldValue(GENDER, "")
                .checkButtonClickable("Сбросить", false);
    }

    @Test
    @AllureId("25155")
    @DisplayName("ТК3. Проверка отсутствия сохранения параметров фильтра")
    public void checkFilterValuesNotSaved() {
        vacancyAttachmentPage.checkActiveFilterIcon(false)
                .clickButtonFilter()
                .setValue(FULL_NAME, candidate.getName())
                .setValue(GENDER, gender)
                .checkButtonClickable("Сбросить", true)
                .clickButton("Применить");
        vacancyAttachmentPage.checkActiveFilterIcon(true)
                .getCandidateTable()
                .checkListValues(CandidateTable.CandidateTableColumns.FULL_NAME, listCandidatesResultTwoFilters);
        refresh();
        page(VacancyAttachmentPage.class)
                .getCandidateTable()
                .checkListValues(CandidateTable.CandidateTableColumns.FULL_NAME, listCandidatesDefault);
        vacancyAttachmentPage.checkActiveFilterIcon(false)
                .clickButtonFilter()
                .checkCurrentFieldValue(FULL_NAME, "")
                .checkCurrentFieldValue(GENDER, "")
                .checkButtonClickable("Сбросить", false);
    }

}
