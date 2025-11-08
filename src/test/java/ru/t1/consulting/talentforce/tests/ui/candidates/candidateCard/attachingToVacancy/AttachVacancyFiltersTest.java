package ru.t1.consulting.talentforce.tests.ui.candidates.candidateCard.attachingToVacancy;

import io.qameta.allure.*;
import org.junit.jupiter.api.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import ru.t1.consulting.talentforce.api.service.administration.Recovery;
import ru.t1.consulting.talentforce.db.model.CandidateModel;
import ru.t1.consulting.talentforce.db.model.UserModel;
import ru.t1.consulting.talentforce.db.model.VacancyModel;
import ru.t1.consulting.talentforce.pages.candidates.CandidateAttachmentPage;
import ru.t1.consulting.talentforce.pages.candidates.CandidateViewPage;
import ru.t1.consulting.talentforce.pages.elements.modalwindows.FilterModalWindow;
import ru.t1.consulting.talentforce.pages.elements.modalwindows.SortingModalWindow;
import ru.t1.consulting.talentforce.pages.elements.tabs.MainNavigationSidebar;
import ru.t1.consulting.talentforce.pages.vacancies.VacancyPage;
import ru.t1.consulting.talentforce.testdata.SQL.SQL;
import ru.t1.consulting.talentforce.tests.BaseTest;
import ru.t1.consulting.talentforce.utils.annotation.Priority;
import ru.t1.consulting.talentforce.utils.annotation.PriorityLevel;
import ru.t1.consulting.talentforce.utils.annotation.Ui;
import ru.t1.consulting.talentforce.utils.extentions.UiTestExtension;

import java.util.List;
import java.util.stream.Stream;

import static com.codeborne.selenide.Selenide.page;
import static io.qameta.allure.Allure.parameter;
import static org.junit.jupiter.api.Named.named;
import static org.junit.jupiter.params.provider.Arguments.arguments;
import static ru.t1.consulting.talentforce.pages.elements.modalwindows.FilterModalWindow.VacancyFiller.*;
import static ru.t1.consulting.talentforce.pages.elements.modalwindows.SortingModalWindow.SortType.DESCENDING;
import static ru.t1.consulting.talentforce.pages.elements.table.VacancyTable.VacancyTableColumns.TITLE;
import static ru.t1.consulting.talentforce.steps.LoginSteps.openPage;

@Ui
@Owner("slavrentev")
@TmsLink("HRCRM-4584")
@Priority(PriorityLevel.MEDIUM)
@Epic("Кандидаты")
@Feature("Карточка кандидата")
@DisplayName("Прикрепление к вакансии")
@Story("Фильтры")
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
public class AttachVacancyFiltersTest extends BaseTest {

    private UserModel admin;
    private UserModel user;
    private CandidateAttachmentPage attachmentPage;
    private VacancyModel vacancy;
    private CandidateModel candidate;
    private String recruiterName;
    private String vacancyBusinessUnit;
    private String project;
    private String vacancyCity;
    private String grade;
    private SQL.NameId addLocation;
    private List<String> listVacanciesByProjectAndBusinessUnit;
    private List<String> listVacanciesByLocation;
    private List<String> listVacanciesDefault;
    private List<String> listVacanciesAttachmentDefault;
    private List<String> listVacanciesByNameAndGrade;

    @BeforeAll
    @Step("Подготовка тестовых данных")
    void beforeAll() {
        vacancy = vacancyManager.createVacancy();
        candidate = candidateManager.createCandidate();
        UserModel recruiter = sql.getSQLVacancies().getRecruiterVacancy(vacancy.getId());
        recruiterName = recruiter.getLast_name() + " " + recruiter.getFirst_name();
        grade = sql.getSQLVacancies().getGradeVacancy(vacancy.getId());
        addLocation = sql.getRandomCities();

        vacancyBusinessUnit = sql.getSQLVacancies().getBusinessUnitVacancy(vacancy.getId());
        project = sql.getSQLVacancies().getVacancyProject(vacancy.getId());
        vacancyCity = sql.getCities(vacancy.getHrpac_cities_id_c());
        listVacanciesByProjectAndBusinessUnit = sql.getSQLVacancies()
                .getListOpenVacanciesByTwoFilter(PROJECT, vacancy.getProject_id_c(), BUSINESS_UNIT, vacancy.getHrpac_business_units_id_c());
        listVacanciesByLocation = sql.getSQLVacancies()
                .getListOpenVacanciesByLocation(vacancy.getHrpac_cities_id_c(), addLocation.getId());
        listVacanciesDefault = sql.getSQLVacancies()
                .getListVacanciesBySort(SortingModalWindow.SortField.DATE_CREATED, DESCENDING);
        listVacanciesAttachmentDefault = sql.getSQLVacancies()
                .getListVacanciesAttachmentBySort(SortingModalWindow.SortField.DATE_CREATED, DESCENDING);
        listVacanciesByNameAndGrade = sql.getSQLVacancies()
                .getListOpenVacanciesByTwoFilter(NAME, vacancy.getName(), GRADE, vacancy.getGrade());
    }

    @BeforeEach
    @Step("Подготовка тестовых данных")
    public void setUp() {
        admin = userManager.createAdmin();
        user = userManager.createUser(UiTestExtension.idRoleAutoRecruiter);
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
    }

    @AfterAll
    @Step("Удаление тестовых данных")
    public void afterAll() {
        candidateManager.deleteCandidate(candidate);
        vacancyManager.deleteVacancy(vacancy);
    }

    @ParameterizedTest(name = "\"{0}\"")
    @MethodSource("namedArguments")
    @DisplayName("ТК1. Фильтрация по полю ")
    @AllureId("754")
    public void fieldFiltering(FilterModalWindow.VacancyFiller field, List<String> values, List<String> result) {
        parameter("Поле", field.getName());
        attachmentPage.checkActiveFilterIcon(false)
                .clickButtonFilter()
                .setValue(field, values)
                .checkCurrentFieldValue(field, values)
                .checkButtonClickable("Сбросить", true)
                .clickButton("Применить");
        attachmentPage
                .checkActiveFilterIcon(true)
                .getVacancyTable()
                .checkListValues(TITLE, result);
    }

    @Test
    @AllureId("758")
    @DisplayName("ТК2. Проверка поиска по двум фильтрам \"Проект\" и \"Бизнес юнит\"")
    public void attachingToVacancyCheckTwoFilter() {
        attachmentPage
                .checkActiveFilterIcon(false)
                .clickButtonFilter()
                .setValue(PROJECT, project)
                .setValue(BUSINESS_UNIT, vacancyBusinessUnit)
                .checkButtonClickable("Сбросить", true)
                .clickButton("Применить");
        attachmentPage
                .checkActiveFilterIcon(true)
                .getVacancyTable()
                .checkListValues(TITLE, listVacanciesByProjectAndBusinessUnit);
    }

    @Test
    @AllureId("756")
    @DisplayName("ТК3. Проверка поиска по двум значениям одного фильтра")
    public void attachingToVacancyCheckTwValueOneFilter() {
        attachmentPage
                .checkActiveFilterIcon(false)
                .clickButtonFilter()
                .setValue(LOCATION, vacancyCity, addLocation.getName())
                .checkButtonClickable("Сбросить", true)
                .clickButton("Применить");
        attachmentPage
                .checkActiveFilterIcon(true)
                .getVacancyTable()
                .checkListValues(TITLE, listVacanciesByLocation);
    }

    @Test
    @AllureId("25182")
    @DisplayName("ТК4. Проверка отсутствия сохранения фильтра при переходе в модуль вакансий")
    public void checkFilterValuesNotSavedWhenSwitchToVacancyModule() {
        attachmentPage.checkActiveFilterIcon(false)
                .clickButtonFilter()
                .setValue(NAME, vacancy.getName())
                .setValue(GRADE, grade)
                .checkButtonClickable("Сбросить", true)
                .clickButton("Применить");
        attachmentPage.checkActiveFilterIcon(true);
        page(MainNavigationSidebar.class).goToModule(VacancyPage.class)
                .checkHeader();
        openPage(CandidateAttachmentPage.class, vacancy.getId());
        attachmentPage.checkActiveFilterIcon(false)
                .clickButtonFilter()
                .checkCurrentFieldValue(NAME, "")
                .checkCurrentFieldValue(GRADE, "")
                .checkButtonClickable("Сбросить", false);
    }

    @Test
    @AllureId("25142")
    @DisplayName("ТК5. Проверка обособленности фильтра от списка вакансий")
    public void checkIsolationFilterFromVacancyList() {
        attachmentPage.checkActiveFilterIcon(false)
                .clickButtonFilter()
                .setValue(NAME, vacancy.getName())
                .setValue(GRADE, grade)
                .checkButtonClickable("Сбросить", true)
                .clickButton("Применить");
        attachmentPage.checkActiveFilterIcon(true);
        page(MainNavigationSidebar.class)
                .goToModule(VacancyPage.class)
                .checkActiveFilterIcon(false);
        page(VacancyPage.class)
                .checkActiveFilterIcon(false)
                .clickButtonFilter()
                .checkCurrentFieldValue(NAME, "")
                .checkCurrentFieldValue(GRADE, "")
                .checkButtonClickable("Сбросить", false);
    }

    Stream<Arguments> namedArguments() {
        return Stream.of(
                arguments(Named.of(NAME.getName(),
                                NAME),
                        List.of(vacancy.getName()),
                        sql.getSQLVacancies().getListVacanciesByFilterInOpenStatus(NAME, vacancy.getName())),
                arguments(named(CUSTOM_NAME.getName(),
                                CUSTOM_NAME),
                        List.of(vacancy.getHrpac_vacancy_user_name()),
                        sql.getSQLVacancies().getListVacanciesByFilterInOpenStatus(FilterModalWindow.VacancyFiller.CUSTOM_NAME, vacancy.getHrpac_vacancy_user_name())),
                arguments(named(LOCATION.getName(),
                                LOCATION),
                        List.of(vacancyCity),
                        sql.getSQLVacancies().getListVacanciesByFilterInOpenStatus(LOCATION, vacancy.getHrpac_cities_id_c())),
                arguments(named(BUSINESS_UNIT.getName(),
                                BUSINESS_UNIT),
                        List.of(vacancyBusinessUnit),
                        sql.getSQLVacancies().getListVacanciesByFilterInOpenStatus(BUSINESS_UNIT, vacancy.getHrpac_business_units_id_c())),
                arguments(named(PROJECT.getName(),
                                PROJECT),
                        List.of(project),
                        sql.getSQLVacancies().getListVacanciesByFilterInOpenStatus(PROJECT, vacancy.getProject_id_c())),
                arguments(named(RECRUITER.getName(),
                                RECRUITER),
                        List.of(recruiterName),
                        sql.getSQLVacancies().getListVacanciesByFilterInOpenStatus(FilterModalWindow.VacancyFiller.RECRUITER, vacancy.getAssigned_user_id())),
                arguments(named(GRADE.getName(),
                                GRADE),
                        List.of(grade),
                        sql.getSQLVacancies().getListVacanciesByFilterInOpenStatus(GRADE, vacancy.getGrade(), true))
        );
    }
}
