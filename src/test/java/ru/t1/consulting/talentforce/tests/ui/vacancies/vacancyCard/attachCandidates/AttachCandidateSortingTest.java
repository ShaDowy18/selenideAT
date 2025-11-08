package ru.t1.consulting.talentforce.tests.ui.vacancies.vacancyCard.attachCandidates;

import io.qameta.allure.*;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import ru.t1.consulting.talentforce.api.service.administration.Recovery;
import ru.t1.consulting.talentforce.db.model.UserModel;
import ru.t1.consulting.talentforce.db.model.VacancyModel;
import ru.t1.consulting.talentforce.pages.candidates.CandidatePage;
import ru.t1.consulting.talentforce.pages.elements.modalwindows.SortingModalWindow;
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
import static ru.t1.consulting.talentforce.pages.elements.modalwindows.SortingModalWindow.SortField.DATE_CREATED;
import static ru.t1.consulting.talentforce.pages.elements.modalwindows.SortingModalWindow.SortField.LAST_NAME;
import static ru.t1.consulting.talentforce.pages.elements.modalwindows.SortingModalWindow.SortType.ASCENDING;
import static ru.t1.consulting.talentforce.pages.elements.modalwindows.SortingModalWindow.SortType.DESCENDING;
import static ru.t1.consulting.talentforce.pages.elements.table.CandidateTable.CandidateTableColumns.FULL_NAME;
import static ru.t1.consulting.talentforce.pages.vacancies.VacancyViewPage.VacancyButton.ATTACH_CANDIDATE_BUTTON;
import static ru.t1.consulting.talentforce.steps.LoginSteps.openPage;

@Ui
@Owner("slavrentev")
@Priority(PriorityLevel.HIGH)
@Epic("Вакансии")
@Feature("Карточка вакансии")
@DisplayName("Прикрепление кандидатов")
@Story("Сортировка")
public class AttachCandidateSortingTest extends BaseTest {

    private final SortingModalWindow.SortField sortField = LAST_NAME;
    private final SortingModalWindow.SortType sortType = ASCENDING;
    private UserModel admin;
    private UserModel user;
    private VacancyAttachmentPage vacancyAttachmentPage;
    private VacancyModel vacancy;
    private List<String> listCandidatesResult;
    private List<String> listCandidatesDefault;

    @BeforeEach
    @Step("Подготовка тестовых данных")
    public void setUp() {
        admin = userManager.createAdmin();
        user = userManager.createUser(UiTestExtension.idRoleAutoRecruiter);
        vacancy = vacancyManager.createVacancy(user);
        listCandidatesResult = sql.getSQLCandidates().getListCandidateBySorting(sortField, sortType);
        listCandidatesDefault = sql.getSQLCandidates().getListCandidateBySorting(DATE_CREATED, DESCENDING);
        new Recovery(admin).clearRedisCache();
        vacancyAttachmentPage = openPage(user, VacancyViewPage.class, vacancy.getId())
                .clickButton(ATTACH_CANDIDATE_BUTTON, VacancyAttachmentPage.class)
                .checkBreadCrumbs("Вакансии", vacancy.getName(), "Прикрепление кандидатов");
    }

    @AfterEach
    @Step("Удаление тестовых данных")
    public void cleanUp() {
        userManager.deleteUser(admin);
        userManager.deleteUser(user);
        vacancyManager.deleteVacancy(vacancy);
    }


    @Test
    @AllureId("25156")
    @DisplayName("ТК1. Проверка обособленности сортировки от списка кандидатов")
    public void checkIsolationSortingFromCandidateList() {
        vacancyAttachmentPage
                .checkActiveSortingIcon(false)
                .clickButtonSorting()
                .checkCurrentValues(DATE_CREATED, DESCENDING)
                .setSorting(sortField, sortType)
                .checkButtonClickable("Сбросить", true)
                .clickButton("Применить");
        vacancyAttachmentPage
                .checkActiveSortingIcon(true)
                .getCandidateTable()
                .checkListValues(FULL_NAME, listCandidatesResult);
        page(MainNavigationSidebar.class)
                .goToModule(CandidatePage.class)
                .getCandidateTable()
                .checkListValues(FULL_NAME, listCandidatesDefault);
        page(CandidatePage.class)
                .checkActiveSortingIcon(false)
                .clickButtonSorting()
                .checkCurrentValues(DATE_CREATED, DESCENDING)
                .checkButtonClickable("Сбросить", false);
    }

    @Test
    @AllureId("25157")
    @DisplayName("ТК2. Проверка отсутствия сохранения параметров сортировки")
    public void checkSortingValuesNotSaved() {
        vacancyAttachmentPage.checkActiveSortingIcon(false)
                .clickButtonSorting()
                .checkCurrentValues(DATE_CREATED, DESCENDING)
                .setSorting(sortField, sortType)
                .checkButtonClickable("Сбросить", true)
                .clickButton("Применить");
        vacancyAttachmentPage.checkActiveSortingIcon(true)
                .getCandidateTable()
                .checkListValues(FULL_NAME, listCandidatesResult);
        refresh();
        page(VacancyAttachmentPage.class)
                .getCandidateTable()
                .checkListValues(FULL_NAME, listCandidatesDefault);
        vacancyAttachmentPage.checkActiveSortingIcon(false)
                .clickButtonSorting()
                .checkCurrentValues(DATE_CREATED, DESCENDING)
                .checkButtonClickable("Сбросить", false);
    }
}
