package ru.t1.consulting.talentforce.tests.ui.vacancies.vacancyList.sorting;

import io.qameta.allure.*;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import ru.t1.consulting.talentforce.api.service.administration.Recovery;
import ru.t1.consulting.talentforce.db.model.UserModel;
import ru.t1.consulting.talentforce.db.model.VacancyModel;
import ru.t1.consulting.talentforce.pages.vacancies.VacancyPage;
import ru.t1.consulting.talentforce.tests.BaseTest;
import ru.t1.consulting.talentforce.utils.annotation.Priority;
import ru.t1.consulting.talentforce.utils.annotation.PriorityLevel;
import ru.t1.consulting.talentforce.utils.annotation.Ui;
import ru.t1.consulting.talentforce.utils.extentions.UiTestExtension;

import java.util.List;

import static io.qameta.allure.Allure.step;
import static ru.t1.consulting.talentforce.pages.elements.modalwindows.SortingModalWindow.FieldSortName.SORTING;
import static ru.t1.consulting.talentforce.pages.elements.modalwindows.SortingModalWindow.FieldSortName.VALUE;
import static ru.t1.consulting.talentforce.pages.elements.modalwindows.SortingModalWindow.SortField.DATE_CHANGE_VACANCY_STATUS;
import static ru.t1.consulting.talentforce.pages.elements.modalwindows.SortingModalWindow.SortField.DATE_CREATED;
import static ru.t1.consulting.talentforce.pages.elements.modalwindows.SortingModalWindow.SortType.ASCENDING;
import static ru.t1.consulting.talentforce.pages.elements.modalwindows.SortingModalWindow.SortType.DESCENDING;
import static ru.t1.consulting.talentforce.pages.elements.table.VacancyTable.VacancyTableColumns;
import static ru.t1.consulting.talentforce.steps.LoginSteps.openPage;

@Ui
@TmsLink("HRCRM-2257")
@Owner("slavrentev")
@Priority(PriorityLevel.HIGH)
@Epic("Вакансии")
@Feature("Список вакансий")
@DisplayName("Сортировка")
@Story("Проверка сортировки")
public class SortingTest extends BaseTest {

    private final List<String> listFieldsSorting = List.of("Дата создания", "Наименование", "Дата смены статуса вакансии", "Номер вакансии");
    private final List<String> listTypesSorting = List.of("По возрастанию", "По убыванию");
    private UserModel admin;
    private VacancyModel vacancy;
    private UserModel user;
    private VacancyPage page;
    private List<String> sortingByDateCreatedAsc;
    private List<String> sortingByDateStatusModified;


    @BeforeEach
    @Step("Подготовка тестовых данных")
    void setUp() {
        admin = userManager.createAdmin();
        user = userManager.createUser(UiTestExtension.idRoleAutoRecruiter);
        vacancy = vacancyManager.createVacancy();
        page = openPage(user, VacancyPage.class);
        page.getVacancyTable()
                .clickSettingColumnsButton()
                .setColumnVisible("Дата смены статуса вакансии", true)
                .clickButton("Применить");
        new Recovery(admin).clearRedisCache();
    }

    @AfterEach
    @Step("Удаление тестовых данных")
    void cleanUp() {
        userManager.deleteUser(admin);
        userManager.deleteUser(user);
        vacancyManager.deleteVacancy(vacancy);
    }

    @Test
    @AllureId("1355")
    @DisplayName("ТК1. Проверка отображения информации")
    public void checkPopupInformation() {
        page.checkHeader()
                .checkActiveSortingIcon(false)
                .clickButtonSorting()
                .checkListValues(SORTING, listFieldsSorting)
                .checkListValues(VALUE, listTypesSorting)
                .checkCurrentValues(DATE_CREATED, DESCENDING)
                .checkButtonClickable("Сбросить", false)
                .checkButtonClickable("Применить", true);
    }

    @Test
    @AllureId("506")
    @DisplayName("ТК2. Проверка сортировки")
    public void checkVacanciesSorting() {
        step("Сортировка \"По возрастанию\" по полю \"Дата создания\"", () -> {
            page.checkHeader()
                    .checkActiveSortingIcon(false)
                    .clickButtonSorting()
                    .setSorting(DATE_CREATED, ASCENDING)
                    .checkButtonClickable("Сбросить", true)
                    .clickButton("Применить");
            sortingByDateCreatedAsc = sql.getSQLVacancies().getListVacanciesBySort(DATE_CREATED, ASCENDING);
            page.checkActiveSortingIcon(true)
                    .getVacancyTable()
                    .checkListValues(VacancyTableColumns.TITLE, sortingByDateCreatedAsc);
        });
        step("Сортировка \"По убыванию\" по полю \"Дате смены статуса вакансии\"", () -> {
            page.clickButtonSorting()
                    .checkCurrentValues(DATE_CREATED, ASCENDING)
                    .clickButton("Сбросить")
                    .clickButton("Применить");
            page.checkActiveSortingIcon(false)
                    .clickButtonSorting()
                    .setSorting(DATE_CHANGE_VACANCY_STATUS, DESCENDING)
                    .clickButton("Применить");
            sortingByDateStatusModified = sql.getSQLVacancies().getListVacanciesBySort(DATE_CHANGE_VACANCY_STATUS, DESCENDING);
            page.checkActiveSortingIcon(true)
                    .getVacancyTable()
                    .checkListValues(VacancyTableColumns.TITLE, sortingByDateStatusModified);
        });
    }
}
