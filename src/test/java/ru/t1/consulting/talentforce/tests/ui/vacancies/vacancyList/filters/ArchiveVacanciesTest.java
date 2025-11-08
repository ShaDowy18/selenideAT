package ru.t1.consulting.talentforce.tests.ui.vacancies.vacancyList.filters;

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

import static ru.t1.consulting.talentforce.pages.elements.modalwindows.FilterModalWindow.Switcher.ARCHIVE;
import static ru.t1.consulting.talentforce.pages.elements.modalwindows.FilterModalWindow.VacancyFiller.CUSTOM_NAME;
import static ru.t1.consulting.talentforce.pages.elements.modalwindows.FilterModalWindow.VacancyFiller.NAME;
import static ru.t1.consulting.talentforce.pages.elements.table.VacancyTable.VacancyTableColumns.TITLE;
import static ru.t1.consulting.talentforce.steps.LoginSteps.openPage;
import static ru.t1.consulting.talentforce.testdata.entitiesManager.VacancyManager.VacancyStatus.CLOSED;

@Ui
@Owner("slavrentev")
@TmsLink("HRCRM-2261")
@Priority(PriorityLevel.MEDIUM)
@Epic("Вакансии")
@Feature("Список вакансий")
@DisplayName("Фильтры")
@Story("Архивные вакансии")
public class ArchiveVacanciesTest extends BaseTest {

    private UserModel admin;
    private VacancyModel vacancy;
    private UserModel user;
    private VacancyPage vacancyPage;
    private int countArchiveVacancies;
    private List<String> listArchiveVacancies;
    private List<String> listArchiveVacanciesWithName;
    private List<String> listArchiveVacanciesWithNameAndCustomName;

    @BeforeEach
    @Step("Подготовка тестовых данных")
    public void setUp() {
        admin = userManager.createAdmin();
        user = userManager.createUser(UiTestExtension.idRoleAutoRecruiter);
        vacancy = vacancyManager.createVacancy(CLOSED, user);
        countArchiveVacancies = sql.getSQLVacancies().getCountArchiveVacancies();
        listArchiveVacancies = sql.getSQLVacancies().getListVacanciesByFilter(false, true);
        listArchiveVacanciesWithName = sql.getSQLVacancies().getListVacanciesByFilter(NAME, vacancy.getName(), true);
        listArchiveVacanciesWithNameAndCustomName = sql.getSQLVacancies().
                getListVacanciesByTwoFilter(NAME, vacancy.getName(), false, CUSTOM_NAME, vacancy.getHrpac_vacancy_user_name(), false, true);
        new Recovery(admin).clearRedisCache();
        vacancyPage = openPage(user, VacancyPage.class)
                .checkHeader();
    }

    @AfterEach
    @Step("Удаление тестовых данных")
    public void cleanUp() {
        vacancyManager.deleteVacancy(vacancy);
        userManager.deleteUser(user);
        userManager.deleteUser(admin);
    }

    @Test
    @AllureId("427")
    @DisplayName("ТК1. Проверка отображения архивных вакансий")
    public void archiveVacancy() {
        vacancyPage.checkActiveFilterIcon(false)
                .clickButtonFilter()
                .setSwitch(ARCHIVE, true)
                .clickButton("Применить");
        vacancyPage.checkActiveFilterIcon(true)
                .checkRecordCountVacancies(countArchiveVacancies)
                .getVacancyTable()
                .checkListValues(TITLE, listArchiveVacancies);
    }

    @Test
    @AllureId("737")
    @DisplayName("ТК2. Проверка фильтрации по одному полю")
    public void archiveVacancyWorkingWithFilterAndSort() {
        vacancyPage.checkActiveFilterIcon(false)
                .clickButtonFilter()
                .setSwitch(ARCHIVE, true)
                .setValue(NAME, vacancy.getName())
                .clickButton("Применить");
        vacancyPage.checkActiveFilterIcon(true)
                .checkRecordCountVacancies(listArchiveVacanciesWithName.size())
                .getVacancyTable()
                .checkListValues(TITLE, listArchiveVacanciesWithName);
    }

    @Test
    @AllureId("736")
    @DisplayName("ТК3. Проверка фильтрации по двум полям")
    public void archiveVacancyWorkingWithSomeFilters() {
        vacancyPage.checkActiveFilterIcon(false)
                .clickButtonFilter()
                .setSwitch(ARCHIVE, true)
                .setValue(NAME, vacancy.getName())
                .setValue(CUSTOM_NAME, vacancy.getHrpac_vacancy_user_name())
                .clickButton("Применить");
        vacancyPage.checkActiveFilterIcon(true)
                .checkRecordCountVacancies(listArchiveVacanciesWithNameAndCustomName.size())
                .getVacancyTable()
                .checkListValues(TITLE, listArchiveVacanciesWithNameAndCustomName);

    }
}
