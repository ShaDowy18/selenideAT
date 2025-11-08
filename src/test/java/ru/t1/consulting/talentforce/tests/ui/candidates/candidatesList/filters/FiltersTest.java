package ru.t1.consulting.talentforce.tests.ui.candidates.candidatesList.filters;

import io.qameta.allure.*;
import org.junit.jupiter.api.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import ru.t1.consulting.talentforce.api.service.administration.Recovery;
import ru.t1.consulting.talentforce.db.model.CandidateModel;
import ru.t1.consulting.talentforce.db.model.UserModel;
import ru.t1.consulting.talentforce.db.model.VacancyModel;
import ru.t1.consulting.talentforce.pages.candidates.CandidatePage;
import ru.t1.consulting.talentforce.pages.elements.modalwindows.FilterModalWindow;
import ru.t1.consulting.talentforce.tests.BaseTest;
import ru.t1.consulting.talentforce.utils.annotation.Priority;
import ru.t1.consulting.talentforce.utils.annotation.PriorityLevel;
import ru.t1.consulting.talentforce.utils.annotation.Ui;
import ru.t1.consulting.talentforce.utils.extentions.UiTestExtension;

import java.time.LocalDate;
import java.time.Period;
import java.time.ZoneId;
import java.util.List;
import java.util.stream.Stream;

import static io.qameta.allure.Allure.parameter;
import static io.qameta.allure.Allure.step;
import static ru.t1.consulting.talentforce.pages.elements.modalwindows.FilterModalWindow.CandidateFiller.*;
import static ru.t1.consulting.talentforce.pages.elements.table.CandidateTable.CandidateTableColumns.FULL_NAME;
import static ru.t1.consulting.talentforce.pages.elements.table.Table.TableAlert.CANDIDATE_FILTERS;
import static ru.t1.consulting.talentforce.steps.LoginSteps.openPage;
import static ru.t1.consulting.talentforce.testdata.entitiesManager.CandidateManager.MeansOfCommunication.PHONE_NUMBER;

@Ui
@TmsLink("HRCRM-1819")
@Owner("slavrentev")
@Priority(PriorityLevel.HIGH)
@Epic("Кандидаты")
@Feature("Список кандидатов")
@DisplayName("Фильтры")
@Story("Проверка полей")
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
public class FiltersTest extends BaseTest {

    private final List<String> fieldNames = List.of("Шаблон", "Полное имя", "Фамилия", "Имя", "Отчество",
            "Возраст, от", "Возраст, до", "Локация", "Дата создания с", "Дата создания по", "Добавил", "Теги", "Вакансия",
            "Источник резюме", "Средства связи", "Телефон", "Почта", "Желаемая должность", "Желаемая зарплата, от",
            "Желаемая зарплата, до", "Опыт работы, лет", "Последнее место работы", "Последняя должность", "Навыки",
            "Гражданство", "Пол");
    private UserModel admin;
    private List<String> listResultCandidates;
    private CandidateModel candidate;
    private VacancyModel vacancy;
    private List<String> skills;
    private List<String> tags;
    private List<String> listResumeSources;
    private List<String> listUsers;
    private List<String> listGlobalTags;
    private List<String> listCandidatesByAgeAndGender;
    private List<String> listCandidatesByVacancyField;
    private String stageName;
    private String phoneNumber;
    private String nationality;
    private long age;
    private String gender;
    private CandidatePage candidatePage;
    private UserModel user;

    @BeforeAll
    @Step("Подготовка тестовых данных")
    void globalSetUp() {
        admin = userManager.createAdmin();
        vacancy = vacancyManager.createVacancy();
        candidate = candidateManager.createCandidate();
        stageName = candidateManager.addCandidateToVacancy(candidate, vacancy).getName();
        phoneNumber = sql.getSQLCandidates().getValueCommunication(candidate.getId(), PHONE_NUMBER);
        skills = sql.getSQLCandidates().getCandidateSkills(candidate.getId());
        tags = sql.getSQLCandidates().getCandidateTags(candidate.getId());
        listGlobalTags = sql.getListCommonTagsAlphabetically();
        listResumeSources = sql.getListResumeSourcesAlphabetically();
        listUsers = sql.getSQLUsers().getListUsers();
        gender = candidate.getGender().equals("MALE") ? "Мужской" : "Женский";
        nationality = sql.getSQLCandidates().getCandidateNationality(candidate.getId(), true);
        age = Period.between(candidate.getBirth_date().toLocalDate(), LocalDate.now(ZoneId.of("Europe/Moscow")))
                .getYears();
        listCandidatesByAgeAndGender = sql.getSQLCandidates()
                .getListCandidatesByAgeAndGender(age - 10, age + 10, candidate.getGender());
        listCandidatesByVacancyField = sql.getSQLCandidates().getListCandidatesOnVacancyAtStage(vacancy.getId(), stageName);
    }

    @AfterAll
    @Step("Удаление тестовых данных")
    void globalCleanUp() {
        userManager.deleteUser(admin);
        candidateManager.deleteCandidate(candidate);
        vacancyManager.deleteVacancy(vacancy);
    }

    @BeforeEach
    @Step("Подготовка тестовых данных")
    void setUp() {
        user = userManager.createUser(UiTestExtension.idRoleAutoRecruiter);
        candidatePage = openPage(user, CandidatePage.class)
                .checkHeader();
    }

    @AfterEach
    @Step("Удаление тестовых данных")
    public void cleanUp() {
        userManager.deleteUser(user);

    }

    Stream<Arguments> filterArguments() {
        return Stream.of(
                Arguments.of(FIRST_NAME.getName(),
                        FIRST_NAME,
                        List.of(candidate.getFirst_name()),
                        sql.getSQLCandidates().getListCandidatesByFilter(FIRST_NAME, candidate.getFirst_name(), false)),
                Arguments.of(LOCATION_CANDIDATE.getName(),
                        LOCATION_CANDIDATE,
                        List.of(candidate.getCity()),
                        sql.getSQLCandidates().getListCandidatesByFilter(LOCATION_CANDIDATE, candidate.getCity(), false)),
                Arguments.of(TAGS.getName(),
                        TAGS,
                        tags,
                        sql.getSQLCandidates().getCandidatesWithTags(tags)),
                Arguments.of(PHONE.getName(),
                        PHONE,
                        List.of(phoneNumber),
                        sql.getSQLCandidates().getListCandidateByFilterCommunication(PHONE_NUMBER, phoneNumber)),
                Arguments.of(SKILLS.getName(),
                        SKILLS,
                        skills,
                        sql.getSQLCandidates().getCandidatesWithSkills(skills)),
                Arguments.of(NATIONALITY.getName(),
                        NATIONALITY,
                        List.of(nationality),
                        sql.getSQLCandidates().getListCandidatesByFilter(NATIONALITY, candidate.getNationality(), false)),
                Arguments.of(GENDER.getName(),
                        GENDER,
                        List.of(gender),
                        sql.getSQLCandidates().getListCandidatesByFilter(GENDER, candidate.getGender(), false))
        );
    }

    @Test
    @AllureId("1400")
    @Tag("Smoke")
    @DisplayName("ТК1. Проверка отображения полей")
    public void checkInformationVisible() {
        new Recovery(admin).clearRedisCache();
        candidatePage
                .checkActiveFilterIcon(false)
                .clickButtonFilter()
                .checkFieldsClickable(fieldNames, true)
                .checkFieldsClickable(List.of("Этап подбора по выбранной вакансии"), false)
                .checkListDropDownValues(GENDER, List.of("Мужской", "Женский"))
                .checkListDropDownValues(TAGS, listGlobalTags)
                .checkListDropDownValues(SOURCE_RESUME, listResumeSources)
                .clickButton("Сбросить")
                .checkButtonClickable("Сохранить как шаблон", false)
                .checkButtonClickable("Сбросить", false)
                .checkButtonClickable("Применить", true);
    }

    @ParameterizedTest(name = " \"{0}\"")
    @MethodSource("filterArguments")
    @DisplayName("ТК2. Фильтрация по полю")
    @AllureId("623")
    public void fieldFiltering(String fieldName, FilterModalWindow.CandidateFiller field, List<String> values, List<String> result) {
        parameter("Поле ", fieldName);
        new Recovery(admin).clearRedisCache();
        candidatePage.checkActiveFilterIcon(false)
                .clickButtonFilter()
                .setValue(field, values)
                .checkCurrentFieldValue(field, values)
                .checkButtonClickable("Сбросить", true)
                .clickButton("Применить");
        candidatePage
                .checkActiveFilterIcon(true)
                .getCandidateTable()
                .checkListValues(FULL_NAME, result);
    }

    @Test
    @AllureId("760")
    @DisplayName("ТК3. Фильтрация по нескольким полям")
    public void workingWithSomeFilters() {
        new Recovery(admin).clearRedisCache();
        candidatePage.checkActiveFilterIcon(false)
                .clickButtonFilter()
                .setValue(AGE_FROM, String.valueOf(age - 10))
                .setValue(AGE_TO, String.valueOf(age + 10))
                .setValue(GENDER, gender)
                .checkButtonClickable("Сбросить", true)
                .clickButton("Применить");
        candidatePage.checkActiveFilterIcon(true)
                .getCandidateTable()
                .checkListValues(FULL_NAME, listCandidatesByAgeAndGender);
    }

    @Test
    @AllureId("1435")
    @Flaky
    @Disabled("Одинаковые наименования вакансий в списке")
    @DisplayName("ТК4. Проверка фильтрации по полям \"Вакансия\" и \"Этап подбора\"")
    public void checkFilteringByVacancyField() {
        new Recovery(admin).clearRedisCache();
        candidatePage.checkActiveFilterIcon(false)
                .clickButtonFilter()
                .setValue(VACANCY, vacancy.getName() + ", " +
                        sql.getSQLVacancies().getBusinessUnitVacancy(vacancy.getId()) + ", " +
                        vacancy.getOffice_adress())
                .setValue(SELECTION_STAGE, stageName)
                .clickButton("Применить");
        candidatePage.checkActiveFilterIcon(true)
                .getCandidateTable()
                .checkListValues(FULL_NAME, listCandidatesByVacancyField);
    }

    @Test
    @AllureId("1482")
    @DisplayName("ТК5. Проверка работы поля \"Поиск\"")
    public void checkFieldSearch() {
        new Recovery(admin).clearRedisCache();
//        step("Поиска по первой букве", () -> {
//            listResultCandidates = sql.getSQLCandidates().getListCandidatesByFilter(FilterModalWindow.CandidateFiller.FULL_NAME, candidate.getName().substring(0, 1), true);
//            candidatePage
//                    .searchCandidateByFio(candidate.getName().substring(0, 1))
//                    .getCandidateTable()
//                    .checkListValues(FULL_NAME, listResultCandidates);
//        });
        step("Поиск с верхним регистром", () -> {
            listResultCandidates = sql.getSQLCandidates().getListCandidatesByFilter(FilterModalWindow.CandidateFiller.FULL_NAME, candidate.getName().toUpperCase(), false);
            candidatePage.searchCandidateByFio(candidate.getName().toUpperCase())
                    .getCandidateTable()
                    .checkListValues(FULL_NAME, listResultCandidates);
        });
        step("Поиск по несуществующему ФИО", () -> {
            candidatePage.searchCandidateByFio("Несуществующе фио")
                    .getCandidateTable()
                    .checkTableAlert(CANDIDATE_FILTERS);
        });
        step("Поиск с фильтром по гендеру", () -> {
            listResultCandidates = sql.getSQLCandidates().getListCandidatesByTwoFilter(FilterModalWindow.CandidateFiller.FULL_NAME, candidate.getName(), GENDER, candidate.getGender());
            candidatePage.clickButtonFilter()
                    .setValue(FilterModalWindow.CandidateFiller.FULL_NAME, candidate.getName())
                    .setValue(GENDER, gender)
                    .clickButton("Применить");
            candidatePage.searchCandidateByFio(candidate.getName())
                    .getCandidateTable()
                    .checkListValues(FULL_NAME, listResultCandidates);
        });
    }
}
