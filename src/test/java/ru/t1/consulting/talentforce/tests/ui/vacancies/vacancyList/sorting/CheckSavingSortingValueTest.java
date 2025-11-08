package ru.t1.consulting.talentforce.tests.ui.vacancies.vacancyList.sorting;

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
import static io.qameta.allure.Allure.step;
import static ru.t1.consulting.talentforce.pages.elements.modalwindows.SortingModalWindow.SortField.TITLE;
import static ru.t1.consulting.talentforce.pages.elements.modalwindows.SortingModalWindow.SortType.DESCENDING;
import static ru.t1.consulting.talentforce.steps.LoginSteps.openPage;

@Ui
@Owner("slavrentev")
@Priority(PriorityLevel.HIGH)
@Epic("Вакансии")
@Feature("Список вакансий")
@DisplayName("Сортировка")
@Story("Проверка сохранения значений")
public class CheckSavingSortingValueTest extends BaseTest {

    private final SortingModalWindow.SortField sortField = TITLE;
    private final SortingModalWindow.SortType sortType = DESCENDING;
    private UserModel admin;
    private VacancyModel vacancy;
    private VacancyPage vacancyPage;
    private UserModel user;
    private List<String> listVacanciesSorting;

    @BeforeEach
    @Step("Подготовка тестовых данных")
    void setUp() {
        admin = userManager.createAdmin();
        user = userManager.createUser(UiTestExtension.idRoleAutoRecruiter);
        vacancy = vacancyManager.createVacancy(user);
        new Recovery(admin).clearRedisCache();
        vacancyPage = openPage(user, VacancyPage.class)
                .checkHeader();
    }

    @AfterEach
    @Step("Удаление тестовых данных")
    void cleanUp() {
        userManager.deleteUser(admin);
        userManager.deleteUser(user);
        vacancyManager.deleteVacancy(vacancy);
    }

    @Test
    @AllureId("25132")
    @DisplayName("ТК1. Сохранение сортировки вакансий после обновлении страницы")
    public void checkSavingSortingAfterUpdate() {
        step("Ввести значения сортировки", () -> {
            vacancyPage.checkActiveSortingIcon(false)
                    .clickButtonSorting()
                    .setSorting(sortField, sortType)
                    .checkButtonClickable("Сбросить", true)
                    .clickButton("Применить");
            listVacanciesSorting = sql.getSQLVacancies().getListVacanciesBySort(sortField, sortType);
            vacancyPage.getVacancyTable()
                    .checkListValues(VacancyTable.VacancyTableColumns.TITLE, listVacanciesSorting);
        });
        listVacanciesSorting = sql.getSQLVacancies().getListVacanciesBySort(sortField, sortType);
        refreshPage();
        step("Проверить установленные значения", () -> {
            vacancyPage.getVacancyTable()
                    .checkListValues(VacancyTable.VacancyTableColumns.TITLE, listVacanciesSorting);
            vacancyPage.checkActiveSortingIcon(true)
                    .clickButtonSorting()
                    .checkCurrentValues(sortField, sortType)
                    .checkButtonClickable("Сбросить", true);
        });
    }

    @Test
    @AllureId("25133")
    @DisplayName("ТК2. Сохранение сортировки вакансий после перехода между модулями")
    public void checkSavingSortingAfterGoingModule() {
        step("Ввести значения сортировки", () -> {
            vacancyPage.checkActiveSortingIcon(false)
                    .clickButtonSorting()
                    .setSorting(sortField, sortType)
                    .checkButtonClickable("Сбросить", true)
                    .clickButton("Применить");
            listVacanciesSorting = sql.getSQLVacancies().getListVacanciesBySort(sortField, sortType);
            vacancyPage.getVacancyTable()
                    .checkListValues(VacancyTable.VacancyTableColumns.TITLE, listVacanciesSorting);
        });
        page(MainNavigationSidebar.class)
                .goToModule(CandidatePage.class)
                .checkHeader();
        step("Проверить установленные значения", () -> {
            listVacanciesSorting = sql.getSQLVacancies().getListVacanciesBySort(sortField, sortType);
            openPage(VacancyPage.class)
                    .checkHeader()
                    .getVacancyTable()
                    .checkListValues(VacancyTable.VacancyTableColumns.TITLE, listVacanciesSorting);
            vacancyPage.checkActiveSortingIcon(true)
                    .clickButtonSorting()
                    .checkCurrentValues(sortField, sortType)
                    .checkButtonClickable("Сбросить", true);
        });
    }

    @Test
    @AllureId("25134")
    @DisplayName("ТК3. Сохранение сортировки вакансий после перелогина")
    public void checkSavingSortingAfterRelogin() {
        step("Ввести значения сортировки", () -> {
            vacancyPage.checkActiveSortingIcon(false)
                    .clickButtonSorting()
                    .setSorting(sortField, sortType)
                    .checkButtonClickable("Сбросить", true)
                    .clickButton("Применить");
            listVacanciesSorting = sql.getSQLVacancies().getListVacanciesBySort(sortField, sortType);
            vacancyPage.getVacancyTable()
                    .checkListValues(VacancyTable.VacancyTableColumns.TITLE, listVacanciesSorting);
        });
        logOut();
        step("Проверить установленные значения", () -> {
            listVacanciesSorting = sql.getSQLVacancies().getListVacanciesBySort(sortField, sortType);
            openPage(user, VacancyPage.class)
                    .getVacancyTable()
                    .checkListValues(VacancyTable.VacancyTableColumns.TITLE, listVacanciesSorting);
            vacancyPage.checkActiveSortingIcon(true)
                    .clickButtonSorting()
                    .checkCurrentValues(sortField, sortType)
                    .checkButtonClickable("Сбросить", true);
        });
    }
}
