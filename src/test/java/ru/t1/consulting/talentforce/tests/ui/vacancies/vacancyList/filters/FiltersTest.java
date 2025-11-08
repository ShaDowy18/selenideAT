package ru.t1.consulting.talentforce.tests.ui.vacancies.vacancyList.filters;

import io.qameta.allure.*;
import org.junit.jupiter.api.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import ru.t1.consulting.talentforce.api.service.administration.Recovery;
import ru.t1.consulting.talentforce.db.model.UserModel;
import ru.t1.consulting.talentforce.db.model.VacancyModel;
import ru.t1.consulting.talentforce.pages.elements.modalwindows.FilterModalWindow;
import ru.t1.consulting.talentforce.pages.vacancies.VacancyPage;
import ru.t1.consulting.talentforce.tests.BaseTest;
import ru.t1.consulting.talentforce.utils.annotation.Priority;
import ru.t1.consulting.talentforce.utils.annotation.PriorityLevel;
import ru.t1.consulting.talentforce.utils.annotation.Ui;
import ru.t1.consulting.talentforce.utils.extentions.UiTestExtension;

import java.util.List;
import java.util.stream.Stream;

import static io.qameta.allure.Allure.parameter;
import static io.qameta.allure.Allure.step;
import static ru.t1.consulting.talentforce.pages.elements.modalwindows.FilterModalWindow.Switcher.ARCHIVE;
import static ru.t1.consulting.talentforce.pages.elements.modalwindows.FilterModalWindow.Switcher.MY_VACANCY;
import static ru.t1.consulting.talentforce.pages.elements.modalwindows.FilterModalWindow.VacancyFiller.*;
import static ru.t1.consulting.talentforce.pages.elements.table.Table.TableAlert.VACANCY_FILTERS;
import static ru.t1.consulting.talentforce.pages.elements.table.VacancyTable.VacancyTableColumns.TITLE;
import static ru.t1.consulting.talentforce.steps.LoginSteps.openPage;
import static ru.t1.consulting.talentforce.testdata.entitiesManager.VacancyManager.VacancyStatus.OPEN;


@Ui
@TmsLink("HRCRM-2257")
@Owner("slavrentev")
@Priority(PriorityLevel.HIGH)
@Epic("Вакансии")
@Feature("Список вакансий")
@DisplayName("Фильтры")
@Story("Проверка фильтрации")
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
public class FiltersTest extends BaseTest {

    private final List<String> listVacancyGrades = List.of("Стажёр", "Грейд 1", "Грейд 2", "Грейд 3", "Грейд 4", "Грейд 5", "Грейд 6");
    private final List<String> fieldNames = List.of("Шаблон", "Наименование", "Статус", "Пользовательское наименование",
            "Грейд", "Рекрутер", "Дополнительные рекрутеры", "Бизнес Юнит", "Отдел", "Проект", "Локация", "Оклад, от", "Оклад, до",
            "Директор БЮ/Зам. директора БЮ", "Директор проекта/Руководитель проекта");
    private UserModel admin;
    private VacancyModel vacancy;
    private UserModel user;
    private VacancyPage vacancyPage;
    private List<String> listResultVacancies;
    private List<String> listVacanciesDefault;
    private List<String> listVacancyNames;
    private List<String> listVacancyStatuses;
    private List<String> listVacancyUsers;
    private List<String> listVacancyBusinessUnits;
    private List<String> listVacancyDepartments;
    private List<String> listVacancyProjects;
    private List<String> listVacancyLocations;
    private List<String> listResultVacanciesByFewFilters;

    @BeforeAll
    @Step("Подготовка тестовых данных: тест-сьют")
    void testSuiteSetUp() {
        vacancy = vacancyManager.createVacancy();
        listVacanciesDefault = sql.getSQLVacancies().getListVacanciesDefaultSorting();
        listVacancyNames = sql.getSQLVacancies().getListVacancyNames();
        listVacancyStatuses = sql.getSQLVacancies().getListVacancyStatuses();
        listVacancyUsers = sql.getSQLUsers().getListUsers().subList(0, 24);
        listVacancyBusinessUnits = sql.getSQLVacancies().getListVacancyBusinessUnits();
        listVacancyDepartments = sql.getSQLVacancies().getListVacancyDepartments();
        listVacancyProjects = sql.getSQLVacancies().getListVacancyProjects();
        listVacancyLocations = sql.getSQLVacancies().getListVacancyLocations();
    }

    @BeforeEach
    @Step("Подготовка тестовых данных: тест-кейс")
    public void testCaseSetUp() {
        admin = userManager.createAdmin();
        user = userManager.createUser(UiTestExtension.idRoleAutoRecruiter);
        listResultVacanciesByFewFilters = sql.getSQLVacancies()
                .getListVacanciesByTwoFilter(NAME, vacancy.getName(), false, CUSTOM_NAME, vacancy.getHrpac_vacancy_user_name(), false, false);
        new Recovery(admin).clearRedisCache();
        vacancyPage = openPage(user, VacancyPage.class)
                .checkHeader();
    }

    @AfterEach
    @Step("Удаление тестовых данных: тест-кейс")
    void testCaseCleanUp() {
        userManager.deleteUser(admin);
        userManager.deleteUser(user);
    }

    @AfterAll
    @Step("Удаление тестовых данных")
    void afterAll() {
        vacancyManager.deleteVacancy(vacancy);
    }


    Stream<Arguments> filterArguments() {
        return Stream.of(
                Arguments.of(NAME.getName(),
                        NAME,
                        List.of(vacancy.getName()),
                        sql.getSQLVacancies().getListVacanciesByFilter(NAME, vacancy.getName())));
    }

    @Test
    @AllureId("1353")
    @Tag("Smoke")
    @DisplayName("ТК1. Проверка отображения информации фильтра")
    public void checkInformationVisible() {
        vacancyPage.checkActiveFilterIcon(false)
                .clickButtonFilter()
                .checkFieldsClickable(fieldNames, true)
                .checkListDropDownValues(NAME, listVacancyNames)
                .checkListDropDownValues(STATUS, listVacancyStatuses)
                .checkListDropDownValues(GRADE, listVacancyGrades)
                .checkListDropDownValues(RECRUITER, listVacancyUsers)
                .checkListDropDownValues(ADDITIONAL_RECRUITERS, listVacancyUsers)
                .checkListDropDownValues(BUSINESS_UNIT, listVacancyBusinessUnits)
                .checkListDropDownValues(DEPARTMENT, listVacancyDepartments)
                .checkListDropDownValues(PROJECT, listVacancyProjects)
                .checkListDropDownValues(LOCATION, listVacancyLocations)
                .checkListDropDownValues(DIRECTOR_BU, listVacancyUsers)
                .checkListDropDownValues(PROJECT_MANAGER, listVacancyUsers)
                .checkSwitch(MY_VACANCY, false)
                .checkSwitch(ARCHIVE, false)
                .checkButtonClickable("Сохранить как шаблон", false)
                .checkButtonClickable("Сбросить", false)
                .checkButtonClickable("Применить", true);
    }

    @ParameterizedTest(name = "\"{0}\"")
    @MethodSource("filterArguments")
    @DisplayName("ТК2. Фильтрация по полю ")
    @AllureId("643")
    public void fieldFiltering(String fieldName, FilterModalWindow.VacancyFiller field, List<String> values, List<String> result) {
        parameter("Поле", fieldName);
        vacancyPage.checkActiveFilterIcon(false)
                .clickButtonFilter()
                .setValue(field, values)
                .checkButtonClickable("Сбросить", true)
                .clickButton("Применить");
        vacancyPage
                .checkActiveFilterIcon(true)
                .getVacancyTable()
                .checkListValues(TITLE, result);
    }

    @Test
    @AllureId("505")
    @DisplayName("TK3. Фильтрация вакансий по нескольким полям")
    public void searchByTwoFilters() {
        vacancyPage.checkActiveFilterIcon(false)
                .clickButtonFilter()
                .setValue(NAME, vacancy.getName())
                .setValue(CUSTOM_NAME, vacancy.getHrpac_vacancy_user_name())
                .checkButtonClickable("Сбросить", true)
                .clickButton("Применить");
        vacancyPage
                .checkActiveFilterIcon(true)
                .getVacancyTable()
                .checkListValues(TITLE, listResultVacanciesByFewFilters);
    }

    @Test
    @AllureId("1352")
    @DisplayName("ТК4. Проверка работы поля \"Поиск\"")
    public void checkFieldSearch() {
//        step("Поиска по первой букве", () -> {
//            listResultVacancies = sql.getSQLVacancies().getListVacanciesByName(vacancy.getName().substring(0, 1));
//            vacancyPage
//                    .searchVacancyByName(vacancy.getName().substring(0, 1))
//                    .getVacancyTable()
//                    .checkListValues(TITLE, listResultVacancies);
//        });
        step("Поиск с верхним регистром", () -> {
            listResultVacancies = sql.getSQLVacancies().getListVacanciesByName(vacancy.getName());
            vacancyPage.searchVacancyByName(vacancy.getName().toUpperCase())
                    .getVacancyTable()
                    .checkListValues(TITLE, listResultVacancies);
        });
        step("Поиск по несуществующему наименованию", () -> {
            vacancyPage.searchVacancyByName("Несуществующе название")
                    .getVacancyTable()
                    .checkTableAlert(VACANCY_FILTERS);
        });
        step("Поиск с фильтром по статусу", () -> {
            listResultVacancies = sql.getSQLVacancies().getListVacanciesWithStatusAndCustomName(vacancy.getHrpac_vacancy_user_name(), List.of(OPEN.getName()));
            vacancyPage.clickButtonFilter()
                    .setValue(STATUS, OPEN.getName())
                    .clickButton("Применить");
            vacancyPage.searchVacancyByName(vacancy.getHrpac_vacancy_user_name())
                    .getVacancyTable()
                    .checkListValues(TITLE, listResultVacancies);
        });
    }

}
