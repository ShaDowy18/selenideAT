package ru.t1.consulting.talentforce.tests.ui.candidates.candidateCard.attachingToVacancy;

import io.qameta.allure.*;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import ru.t1.consulting.talentforce.api.service.administration.Recovery;
import ru.t1.consulting.talentforce.db.model.CandidateModel;
import ru.t1.consulting.talentforce.db.model.UserModel;
import ru.t1.consulting.talentforce.db.model.VacancyModel;
import ru.t1.consulting.talentforce.pages.candidates.CandidateAttachmentPage;
import ru.t1.consulting.talentforce.pages.candidates.CandidateViewPage;
import ru.t1.consulting.talentforce.pages.elements.table.VacancyTable;
import ru.t1.consulting.talentforce.pages.elements.tabs.MainNavigationSidebar;
import ru.t1.consulting.talentforce.pages.vacancies.VacancyPage;
import ru.t1.consulting.talentforce.tests.BaseTest;
import ru.t1.consulting.talentforce.utils.annotation.Priority;
import ru.t1.consulting.talentforce.utils.annotation.PriorityLevel;
import ru.t1.consulting.talentforce.utils.annotation.Ui;
import ru.t1.consulting.talentforce.utils.extentions.UiTestExtension;

import java.util.List;

import static com.codeborne.selenide.Selenide.page;
import static com.codeborne.selenide.Selenide.refresh;
import static ru.t1.consulting.talentforce.pages.elements.modalwindows.SortingModalWindow.SortField.DATE_CREATED;
import static ru.t1.consulting.talentforce.pages.elements.modalwindows.SortingModalWindow.SortField.TITLE;
import static ru.t1.consulting.talentforce.pages.elements.modalwindows.SortingModalWindow.SortType.ASCENDING;
import static ru.t1.consulting.talentforce.pages.elements.modalwindows.SortingModalWindow.SortType.DESCENDING;
import static ru.t1.consulting.talentforce.steps.LoginSteps.openPage;

@Ui
@Owner("slavrentev")
@TmsLink("HRCRM-4584")
@Priority(PriorityLevel.MEDIUM)
@Epic("Кандидаты")
@Feature("Карточка кандидата")
@DisplayName("Прикрепление к вакансии")
@Story("Сортировка")
public class AttachVacancySortingTest extends BaseTest {

    private UserModel admin;
    private UserModel user;
    private CandidateAttachmentPage attachmentPage;
    private VacancyModel vacancy;
    private CandidateModel candidate;
    private List<String> listSortByDateCreatedAsc;

    private List<String> listSortByTitleDesc;
    private List<String> listSortDefault;
    private List<String> listVacanciesAttachmentSortDefault;
    private List<String> listSortByTitleAsc;

    @BeforeEach
    @Step("Подготовка тестовых данных")
    public void setUp() {
        admin = userManager.createAdmin();
        user = userManager.createUser(UiTestExtension.idRoleAutoRecruiter);
        candidate = candidateManager.createCandidate();
        vacancy = vacancyManager.createVacancy();
        listSortDefault = sql.getSQLVacancies().getListVacanciesBySort(DATE_CREATED, DESCENDING);
        listVacanciesAttachmentSortDefault = sql.getSQLVacancies().getListVacanciesAttachmentBySort(DATE_CREATED, DESCENDING);
        listSortByTitleAsc = sql.getSQLVacancies().getListVacanciesAttachmentBySort(TITLE, ASCENDING);
        listSortByDateCreatedAsc = sql.getSQLVacancies().getListVacanciesAttachmentBySort(DATE_CREATED, ASCENDING);
        listSortByTitleDesc = sql.getSQLVacancies().getListVacanciesAttachmentBySort(TITLE, DESCENDING);
        new Recovery(admin).clearRedisCache();
        attachmentPage = openPage(user, CandidateViewPage.class, candidate.getId())
                .clickOnButtonTakeOn()
                .checkBreadCrumbs("Кандидаты", candidate.getName(), "Прикрепление к вакансии");
    }

    @AfterEach
    @Step("Удаление тестовых данных")
    public void cleanUp() {
        userManager.deleteUser(admin);
        userManager.deleteUser(user);
        candidateManager.deleteCandidate(candidate);
        vacancyManager.deleteVacancy(vacancy);
    }

    @Test
    @AllureId("393")
    @DisplayName("ТК1. Сортировка \"По возрастанию\" по полю \"Дата создания\"")
    public void sortingByCreatedDate() {
        attachmentPage
                .checkActiveSortingIcon(false)
                .clickButtonSorting()
                .setSorting(DATE_CREATED, ASCENDING)
                .checkButtonClickable("Сбросить", true)
                .clickButton("Применить");
        attachmentPage
                .checkActiveSortingIcon(true)
                .getVacancyTable()
                .checkListValues(VacancyTable.VacancyTableColumns.TITLE, listSortByDateCreatedAsc);
    }

    @Test
    @AllureId("25007")
    @DisplayName("ТК2. Сортировка \"По убыванию\" по полю \"Наименование\"")
    public void sortingByChangeStatusDate() {
        attachmentPage
                .checkActiveSortingIcon(false)
                .clickButtonSorting()
                .setSorting(TITLE, DESCENDING)
                .checkButtonClickable("Сбросить", true)
                .clickButton("Применить");
        attachmentPage
                .checkActiveSortingIcon(true)
                .getVacancyTable()
                .checkListValues(VacancyTable.VacancyTableColumns.TITLE, listSortByTitleDesc);
    }

    @Test
    @AllureId("25143")
    @DisplayName("ТК3. Проверка обособленности сортировки от списка вакансий")
    public void checkIsolationSortingFromVacancyList() {
        attachmentPage.checkActiveSortingIcon(false)
                .clickButtonSorting()
                .checkCurrentValues(DATE_CREATED, DESCENDING)
                .setSorting(TITLE, ASCENDING)
                .checkButtonClickable("Сбросить", true)
                .clickButton("Применить");
        attachmentPage.checkActiveSortingIcon(true);
        page(MainNavigationSidebar.class)
                .goToModule(VacancyPage.class)
                .getVacancyTable()
                .checkListValues(VacancyTable.VacancyTableColumns.TITLE, listSortDefault);
        page(VacancyPage.class)
                .checkActiveSortingIcon(false)
                .clickButtonSorting()
                .checkCurrentValues(DATE_CREATED, DESCENDING)
                .checkButtonClickable("Сбросить", false);
    }

    @Test
    @AllureId("25181")
    @DisplayName("ТК4. Проверка отсутствия сохранения сортировки при обновлении страницы")
    public void checkSortingValuesNotSavedWhenSwitchToVacancyModule() {
        attachmentPage.checkActiveSortingIcon(false)
                .clickButtonSorting()
                .checkCurrentValues(DATE_CREATED, DESCENDING)
                .setSorting(TITLE, ASCENDING)
                .checkButtonClickable("Сбросить", true)
                .clickButton("Применить");
        attachmentPage.checkActiveSortingIcon(true);
        refresh();
        attachmentPage.checkActiveSortingIcon(false)
                .clickButtonSorting()
                .checkCurrentValues(DATE_CREATED, DESCENDING)
                .checkButtonClickable("Сбросить", false);
    }
}
