package ru.t1.consulting.talentforce.tests.ui.vacancies.vacancyCard.createVacancy;

import io.qameta.allure.*;
import org.junit.jupiter.api.*;
import ru.t1.consulting.talentforce.db.model.UserModel;
import ru.t1.consulting.talentforce.db.model.VacancyModel;
import ru.t1.consulting.talentforce.pages.elements.tabs.vacancy.DescriptionTab;
import ru.t1.consulting.talentforce.pages.elements.tabs.vacancy.DescriptionTab.DescriptionFields;
import ru.t1.consulting.talentforce.pages.vacancies.VacancyEditPage;
import ru.t1.consulting.talentforce.pages.vacancies.VacancyPage;
import ru.t1.consulting.talentforce.tests.BaseTest;
import ru.t1.consulting.talentforce.utils.annotation.Assignee;
import ru.t1.consulting.talentforce.utils.annotation.Priority;
import ru.t1.consulting.talentforce.utils.annotation.PriorityLevel;
import ru.t1.consulting.talentforce.utils.annotation.Ui;
import ru.t1.consulting.talentforce.utils.extentions.UiTestExtension;

import static ru.t1.consulting.talentforce.pages.vacancies.VacancyEditPage.VacancyFormField.*;
import static ru.t1.consulting.talentforce.steps.LoginSteps.openPage;

@Ui
@Owner("atsurupa")
@Assignee("slavrentev")
@TmsLink("HRCRM-2224")
@Priority(PriorityLevel.HIGH)
@Epic("Вакансии")
@Feature("Карточка вакансии")
@DisplayName("Создание вакансии")
@Story("Создание вакансии по шаблону")
public class CreateVacancyByTemplateTest extends BaseTest {

    private UserModel user;
    private String templateName;
    private VacancyModel vacancyTemplate;
    private String businessUnit;
    private String project;
    private String department;
    private String location;

    @BeforeEach
    @Step("Подготовка тестовых данных")
    public void setUp() {
        user = userManager.createUser(UiTestExtension.idRoleAutoRecruiter);
        templateName = "Автотестовый шаблон" + gtd.getValue1X();
        vacancyTemplate = vacancyManager.createVacancyTemplate(templateName);
        businessUnit = sql.getSQLVacancies().getBusinessUnitById(vacancyTemplate.getHrpac_business_units_id_c());
//        project = sql.getSQLVacancies().getProject(vacancyTemplate.getProject_id_c());
        department = sql.getSQLVacancies().getDepartmentById(vacancyTemplate.getHrpac_departments_id_c());
        location = sql.getCities(vacancyTemplate.getHrpac_cities_id_c());
    }

    @AfterEach
    @Step("Удаление тестовых данных")
    public void cleanUp() {
        userManager.deleteUser(user);
        vacancyManager.deleteVacancyTemplate(templateName);
    }

    @Test
    @AllureId("640")
    @Tag("Smoke")
    @DisplayName("ТК. Создание вакансии по шаблону")
    public void createVacancyByTemplate() {
        openPage(user, VacancyPage.class)
                .clickButtonCreateVacancy()
                .choiceVacancyTemplate(templateName)
                .checkField(TITLE, vacancyTemplate.getName(), true)
                .checkField(BUSINESS_UNIT, businessUnit, true)
                .checkField(COUNT_START, "1", true)
                .checkField(CUSTOM_NAME, vacancyTemplate.getHrpac_vacancy_user_name(), true)
                .checkField(REASON, "Замена", true)
                .checkField(DIRECTION, "Авто тестирование", true)
                .checkField(LOCATION, location, true)
//                .checkFieldVisible(PROJECT, project, true)
                .setCheckbox(VacancyEditPage.CheckBoxes.OFFICE_JOB, true)
                .setCheckbox(VacancyEditPage.CheckBoxes.REMOTE_JOB, false)
                .checkField(GRADE, "Грейд 3", true)
                .checkField(EXPERIENCE_FROM, vacancyTemplate.getJob_experience_from(), true)
                .checkField(EXPERIENCE_TO, vacancyTemplate.getJob_experience_to(), true)
                .checkField(SALARY_MIN, "100 000", true)
                .checkField(SALARY_MAX, "200 000", true)
                .checkField(BONUS_VALUE, vacancyTemplate.getFrequency(), true)
                .checkField(DEMANDS, vacancyTemplate.getDemands(), true)
                .checkField(RESPONSIBILITIES, vacancyTemplate.getDescription(), true)
                .checkField(LEVEL_DIFF, "Базовая", true)
                .checkField(STAGE_TEMPLATE, "Основной шаблон", true)
                .clickSave()
//                .checkStatus(VacancyManager.VacancyStatus.OPEN, true)
                .goToTab(DescriptionTab.class)
                .checkValue(DescriptionFields.NAME, vacancyTemplate.getName())
                .checkValue(DescriptionFields.BUSINESS_UNIT, businessUnit)
                .checkValue(DescriptionFields.COUNT_POSITION, "1")
                .checkValue(DescriptionFields.CUSTOM_NAME, vacancyTemplate.getHrpac_vacancy_user_name())
                .checkValue(DescriptionFields.REASON_FOR_OPENING, "Замена")
                .checkValue(DescriptionFields.LOCATION, location)
//                .checkValue(DescriptionFields.PROJECT, project)
                .checkValue(DescriptionFields.ADDRESS, "Москва")
                .checkValue(DescriptionFields.GRADE, "Грейд 3")
                .checkValue(DescriptionFields.EXPERIENCE, "от 1 до 3 лет")
                .checkValue(DescriptionFields.SALARY, "От 100 000.00 До 200 000.00 ₽")
                .checkValue(DescriptionFields.BONUS_VALUE, vacancyTemplate.getFrequency())
                .checkValue(DescriptionFields.DEMANDS, vacancyTemplate.getDemands())
                .checkValue(DescriptionFields.RESPONSIBILITIES, vacancyTemplate.getDescription())
                .checkValue(DescriptionFields.DIFFICULTY_LEVEL, "Базовая"); //добавить проверку значения "по умолчанию" в админке (на разных стендах разные)
    }
}
