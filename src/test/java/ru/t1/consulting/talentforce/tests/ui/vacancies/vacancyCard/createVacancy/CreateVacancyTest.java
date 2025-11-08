package ru.t1.consulting.talentforce.tests.ui.vacancies.vacancyCard.createVacancy;

import io.qameta.allure.*;
import org.junit.jupiter.api.*;
import ru.t1.consulting.talentforce.db.model.UserModel;
import ru.t1.consulting.talentforce.db.model.VacancyModel;
import ru.t1.consulting.talentforce.pages.administrationPanel.Administration.VacancySettingsPage;
import ru.t1.consulting.talentforce.pages.vacancies.VacancyEditPage;
import ru.t1.consulting.talentforce.pages.vacancies.VacancyEditPage.VacancyFormField;
import ru.t1.consulting.talentforce.pages.vacancies.VacancyPage;
import ru.t1.consulting.talentforce.testdata.entitiesManager.UserManager;
import ru.t1.consulting.talentforce.tests.BaseTest;
import ru.t1.consulting.talentforce.utils.annotation.Assignee;
import ru.t1.consulting.talentforce.utils.annotation.Priority;
import ru.t1.consulting.talentforce.utils.annotation.PriorityLevel;
import ru.t1.consulting.talentforce.utils.annotation.Ui;
import ru.t1.consulting.talentforce.utils.extentions.UiTestExtension;

import static com.codeborne.selenide.Selenide.closeWindow;
import static com.codeborne.selenide.Selenide.page;
import static io.qameta.allure.Allure.step;
import static ru.t1.consulting.talentforce.pages.vacancies.VacancyEditPage.CheckBoxes.*;
import static ru.t1.consulting.talentforce.pages.vacancies.VacancyEditPage.VacancyFormField.*;
import static ru.t1.consulting.talentforce.steps.LoginSteps.openPage;

@Ui
@Owner("atsurupa")
@Assignee("slavrentev")
@TmsLink("HRCRM-1236")
@Priority(PriorityLevel.VERY_HIGH)
@Epic("Вакансии")
@Feature("Карточка вакансии")
@DisplayName("Создание вакансии")
@Story("Создание вакансии")
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
public class CreateVacancyTest extends BaseTest {

    private final int number = sql.getSQLVacancies().getTotalVacancyCount() + 1;
    private UserModel user;
    private VacancyModel vacancyModel;
    private String mainTemplate;
    private String businessUnit;
    private String department;
    private String project;
    private String direction;
    private String location;
    private String skill;
    private String skill2;
    private String skillDis;
    private String skillDis2;
    private String directorName;
    private String projectDirectorName;
    private String technicalExpName;
    private String managerAddName;
    private String lineManagerName;
    private String watcherName;
    private String recruiterAddName;
    private String PDFTemplate;
    private String defaultLocation;
    private String defaultDifficultLevel;
    private String defaultStatus;

    @BeforeAll
    public void beforeAll() {
        UserModel admin = userManager.createAdmin();
        defaultLocation = openPage(admin, VacancySettingsPage.class).getDefaultLocation();
        defaultDifficultLevel = page(VacancySettingsPage.class).getDefaultDifficultLevel();
        defaultStatus = page(VacancySettingsPage.class).getDefaultStatus();
        userManager.deleteUser(admin);
        closeWindow();
    }

    @BeforeEach
    public void setUp() {
        user = userManager.createUser();
        vacancyModel = vacancyManager.createVacancyModel(sql.getUniqueNumber() + 1);
        mainTemplate = sql.getNameIdMainTemplate().getName();
        businessUnit = sql.getRandomBusinessUnit().getName();
        project = sql.getRandomProject().getName();
        location = sql.getRandomCities().getName();
        department = sql.getSQLVacancies().getRandomDepartment().getName();
        direction = sql.getSQLVacancies().getRandomDirection();
        skill = "Автотестирование";
        skill2 = sql.getRandomSkill().getName();
        skillDis = sql.getRandomSkill().getName();
        skillDis2 = sql.getRandomSkill().getName();
        UserModel director = sql.getNameUserTest();
        directorName = director.getLast_name() + " " + director.getFirst_name();
        UserModel projectDirector = sql.getNameUserTest();
        projectDirectorName = projectDirector.getLast_name() + " " + projectDirector.getFirst_name();
        UserModel technicalExp = sql.getNameUserTest();
        technicalExpName = technicalExp.getLast_name() + " " + technicalExp.getFirst_name();
        UserModel managerAdd = sql.getNameUserTest();
        managerAddName = managerAdd.getLast_name() + " " + managerAdd.getFirst_name();
        UserModel lineManager = sql.getNameUserTest();
        lineManagerName = lineManager.getLast_name() + " " + lineManager.getFirst_name();
        UserModel watcher = sql.getNameUserTest();
        watcherName = watcher.getLast_name() + " " + watcher.getFirst_name();
        UserModel recruterAdd = sql.getNameUserTest();
        recruiterAddName = recruterAdd.getLast_name() + " " + recruterAdd.getFirst_name();
        PDFTemplate = "Карьерная страница. Универсальная";
    }

    @AfterEach
    public void cleanUp() {
        userManager.deleteUser(user);
    }

    @Test
    @AllureId("1419")
    @DisplayName("ТК1. Проверка предзаполнения полей под ролью \"Рекрутер\"")
    public void checkingPreFillingFieldsByRecruiter() {
        userManager.setRole(user, UiTestExtension.idRoleAutoRecruiter);
        openPage(user, VacancyPage.class)
                .clickButtonCreateVacancy()
                .checkField(COUNT_START, "1", true)
                .checkField(LOCATION, defaultLocation, true)
                .checkField(CURRENCY, "", true)
                .checkField(AUTHOR, user.getFirst_name(), false)
                .checkField(LEVEL_DIFF, defaultDifficultLevel, true)
                .checkField(STAGE_TEMPLATE, mainTemplate, true);
    }

    @Test
    @AllureId("595")
    @Tag("Smoke")
    @DisplayName("ТК2. Создание вакансии под ролью \"Рекрутер\"")
    public void creatingVacancyByRecruiter() {
        userManager.setRole(user, UiTestExtension.idRoleAutoRecruiter);
        VacancyEditPage createPage = openPage(user, VacancyPage.class)
                .clickButtonCreateVacancy()
                .checkBreadCrumbs("Вакансии", "Создание");
        step("Заполнить блок \"Основная информация\"", () ->
                createPage
                        .fillField(TITLE, vacancyModel.getName())
                        .fillField(BUSINESS_UNIT, businessUnit)
                        .fillField(CUSTOM_NAME, "Номер вакансии: " + number)
                        .fillField(DEPARTMENT, department)
                        .fillField(COUNT_START, "2")
                        .fillField(DIRECTION, direction)
                        .fillField(REASON, "Замена")
                        .fillField(PROJECT, project)
                        .fillField(LOCATION, location)
                        .setCheckbox(OFFICE_JOB, true)
                        .setCheckbox(REMOTE_JOB, true));
        step("Заполнить блок \"Опыт и оплата\"", () ->
                createPage
                        .fillField(GRADE, "Стажёр")
                        .fillField(CURRENCY, "$")
                        .fillField(SALARY_MIN, String.valueOf(vacancyModel.getSalary_min()))
                        .fillField(SALARY_MAX, String.valueOf(vacancyModel.getSalary_max()))
                        .fillField(EXPERIENCE_FROM, vacancyModel.getJob_experience_from())
                        .fillField(EXPERIENCE_TO, vacancyModel.getJob_experience_to())
                        .fillField(BONUS_VALUE, "20 / каждый месяц")
                        .fillField(SKILL, skill)
                        .fillField(SKILL_DIS, skillDis));
        step("Заполнить блок \"Требования и Обязанности\"", () ->
                createPage
                        .fillField(VacancyFormField.DEMANDS, vacancyModel.getDemands())
                        .fillField(VacancyFormField.RESPONSIBILITIES, vacancyModel.getDescription()));
        step("Заполнить блок \"Участники\"", () ->
                createPage
                        .fillField(VacancyFormField.DIRECTOR, directorName)
                        .fillField(VacancyFormField.WATCHERS, watcherName)
                        .fillField(VacancyFormField.PROJECT_DIRECTOR, projectDirectorName)
                        .fillField(VacancyFormField.RECRUITER_ADD, recruiterAddName)
                        .fillField(VacancyFormField.LINE_MANAGER, lineManagerName)
                        .fillField(VacancyFormField.TECHNICAL_EXP, technicalExpName)
                        .setCheckbox(EXTERNAL_CUSTOMER, true)
                        .fillField(VacancyFormField.MANAGER_ADD, managerAddName)
        );
        createPage
                .fillField(STAGE_TEMPLATE, "Основной шаблон")
                .clickSave()
                .checkBreadCrumbs("Вакансии", vacancyModel.getName())
                .checkStatus(defaultStatus, true);
    }

    @Test
    @AllureId("1430")
    @DisplayName("ТК3. Проверка предзаполнения полей под ролью \"Заказчик\"")
    public void checkingPreFillingFieldsByManager() {
        userManager.setRole(user, UserManager.Roles.HIRING_MANAGER);
        openPage(user, VacancyPage.class)
                .clickButtonCreateVacancy()
                .checkField(COUNT_START, "1", true)
                .checkField(LOCATION, defaultLocation, true)
                .checkField(CURRENCY, "", true)
                .checkField(AUTHOR, user.getFirst_name(), false)
                .checkField(RECRUITER, "", false)
                .checkField(PROJECT_DIRECTOR, user.getFirst_name(), true)
                .checkFieldVisible(LEVEL_DIFF, false)
                .checkField(STAGE_TEMPLATE, mainTemplate, false);
    }

    @Test
    @AllureId("739")
    @DisplayName("ТК4. Создание вакансии под ролью \"Заказчик\"")
    public void creatingVacancyByManager() {
        userManager.setRole(user, UserManager.Roles.HIRING_MANAGER);
        VacancyEditPage createPage = openPage(user, VacancyPage.class)
                .clickButtonCreateVacancy();
        step("Заполнить блок \"Основная информация\"", () ->
                createPage
                        .fillField(VacancyFormField.TITLE, vacancyModel.getName())
                        .fillField(VacancyFormField.BUSINESS_UNIT, businessUnit)
                        .fillField(VacancyFormField.DEPARTMENT, department)
                        .fillField(VacancyFormField.GRADE, "Грейд 1")
                        .fillField(VacancyFormField.REASON, "Замена")
                        .fillField(VacancyFormField.SKILL, skill, skill2));
        step("Заполнить блок \"Требования и Обязанности\"", () ->
                createPage
                        .fillField(VacancyFormField.DEMANDS, vacancyModel.getDemands())
                        .fillField(VacancyFormField.RESPONSIBILITIES, vacancyModel.getDescription()));
        step("Заполнить блок \"Участники\"", () ->
                createPage
                        .fillField(VacancyFormField.DIRECTOR, directorName)
                        .fillField(VacancyFormField.LINE_MANAGER, lineManagerName));
        createPage
                .clickSave()
                .checkBreadCrumbs("Вакансии", vacancyModel.getName())
                .checkStatus(defaultStatus, false);
    }
}

