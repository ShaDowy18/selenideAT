package ru.t1.consulting.talentforce.tests.ui.vacancies.vacancyCard.additionalActions;

import io.qameta.allure.*;
import org.assertj.core.api.SoftAssertions;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import ru.t1.consulting.talentforce.db.model.UserModel;
import ru.t1.consulting.talentforce.db.model.VacancyModel;
import ru.t1.consulting.talentforce.pages.vacancies.VacancyPage;
import ru.t1.consulting.talentforce.pages.vacancies.VacancyTemplateEditViewPage;
import ru.t1.consulting.talentforce.pages.vacancies.VacancyViewPage;
import ru.t1.consulting.talentforce.tests.BaseTest;
import ru.t1.consulting.talentforce.utils.annotation.Priority;
import ru.t1.consulting.talentforce.utils.annotation.PriorityLevel;
import ru.t1.consulting.talentforce.utils.annotation.Ui;
import ru.t1.consulting.talentforce.utils.extentions.UiTestExtension;

import static com.codeborne.selenide.Selenide.page;
import static io.qameta.allure.Allure.step;
import static ru.t1.consulting.talentforce.pages.vacancies.VacancyEditPage.VacancyFormField.*;
import static ru.t1.consulting.talentforce.pages.vacancies.VacancyViewPage.AdditionalAction.SAVE_AS_TEMPLATE;
import static ru.t1.consulting.talentforce.steps.LoginSteps.openPage;
import static ru.t1.consulting.talentforce.testdata.entitiesManager.VacancyManager.VacancyStatus.OPEN;

@Ui
@TmsLink("HRCRM-1801")
@Priority(PriorityLevel.HIGH)
@Epic("Вакансии")
@Feature("Карточка вакансии")
@DisplayName("Дополнительные действия")
@Story("Сохранение вакансии как шаблона")
public class SaveAsTemplateTest extends BaseTest {

    private UserModel user;
    private VacancyModel vacancy;
    private String businessUnit;
    private String project;
    private String reason;
    private String department;
    private String location;
    private String skill;
    private String skillDiss;
    private UserModel direct;
    private String stageTemplate;
    private String templateName;

    @BeforeEach
    @Step("Подготовка тестовых данных")
    void setUp() {
        user = userManager.createUser(UiTestExtension.idRoleAutoRecruiter);
        vacancy = vacancyManager.createVacancy(user);
        businessUnit = sql.getSQLVacancies().getBusinessUnitById(vacancy.getHrpac_business_units_id_c());
        project = sql.getSQLVacancies().getProject(vacancy.getProject_id_c());
        department = sql.getSQLVacancies().getDepartmentById(vacancy.getHrpac_departments_id_c());
        location = sql.getCities(vacancy.getHrpac_cities_id_c());
        reason = sql.getSQLVacancies().getReasonForOpening(vacancy.getId());
        skill = sql.getSQLVacancies().getListKeySkillOnVacancy(vacancy.getId()).get(0);
        skillDiss = sql.getSQLVacancies().getListDesirableSkillOnVacancy(vacancy.getId()).get(0);
        direct = sql.getSQLVacancies().getVacancyBUDirector(vacancy.getId());
        stageTemplate = sql.getStageTemplateName(vacancy.getId());
        templateName = vacancy.getName() + "_" + vacancy.getHrpac_vacancy_user_name();
    }

    @AfterEach
    @Step("Удаление тестовых данных")
    public void cleanUp() {
        userManager.deleteUser(user);
        vacancyManager.deleteVacancy(vacancy);
        sql.deleteVacancyTemplate(templateName);
    }

    @Test
    @AllureId("618")
    @DisplayName("ТК. Сохранение вакансии как шаблона")
    public void saveVacancyAsTemplate() {
        openPage(user, VacancyViewPage.class, vacancy.getId())
                .checkStatus(OPEN, true)
                .actionVacancy(SAVE_AS_TEMPLATE)
                .checkBreadCrumbs("Шаблоны Вакансий", "Создание");
        VacancyTemplateEditViewPage vacancyTemplate = page(VacancyTemplateEditViewPage.class);
        step("Проверить корректного заполнения полей шаблона вакансии", () -> {
            SoftAssertions softAssertions = new SoftAssertions();
            softAssertions.assertThat(vacancyTemplate.getValue(TITLE)).as("Сравнение поля \"Наименование вакансии\"").isEqualTo(vacancy.getName());
            softAssertions.assertThat(vacancyTemplate.getValue(BUSINESS_UNIT)).as("Сравнение поля \"Бизнес Юнит\"").isEqualTo(businessUnit);
            softAssertions.assertThat(vacancyTemplate.getValue(PROJECT)).as("Сравнение поля \"Проект\"").isEqualTo(project);
            softAssertions.assertThat(vacancyTemplate.getValue(REASON)).as("Сравнение поля \"Причина открытия вакансии\"").isEqualTo(reason);
            softAssertions.assertThat(vacancyTemplate.getValue(DEPARTMENT)).as("Сравнение поля \"Отдел\"").isEqualTo(department);
            softAssertions.assertThat(vacancyTemplate.getValue(LOCATION)).as("Сравнение поля \"Локация\"").isEqualTo(location);
            softAssertions.assertThat(vacancyTemplate.getValue(GRADE)).as("Сравнение поля Грэйд").isEqualTo("Грейд 2");
            softAssertions.assertThat(vacancyTemplate.getValue(EXPERIENCE_FROM)).as("Сравнение поля \"Опыт работы От\"").isEqualTo(vacancy.getJob_experience_from());
            softAssertions.assertThat(vacancyTemplate.getValue(EXPERIENCE_TO)).as("Сравнение поля \"Опыт работы До\"").isEqualTo(vacancy.getJob_experience_to());
            softAssertions.assertThat(vacancyTemplate.getValue(SALARY_MIN).replace(" ", "")).as("Сравнение поля \"Оклад От\"").isEqualTo(vacancy.getSalary_min().toString());
            softAssertions.assertThat(vacancyTemplate.getValue(SALARY_MAX).replace(" ", "")).as("Сравнение поля \"Оклад До\"").isEqualTo(vacancy.getSalary_max().toString());
            softAssertions.assertThat(vacancyTemplate.getValue(SKILL)).as("Сравнение поля \"Ключевые навыки\"").isEqualTo(skill);
            softAssertions.assertThat(vacancyTemplate.getValue(SKILL_DIS)).as("Сравнение поля \"Желательные навыки\"").isEqualTo(skillDiss);
            softAssertions.assertThat(vacancyTemplate.getValue(DEMANDS)).as("Сравнение поля \"Должностные Требования\"").isEqualTo(vacancy.getDemands());
            softAssertions.assertThat(vacancyTemplate.getValue(RESPONSIBILITIES)).as("Сравнение поля \"Обязанности и задачи\"").isEqualTo(vacancy.getDescription());
            softAssertions.assertThat(vacancyTemplate.getValue(DIRECTOR)).as("Сравнение поля \"Директор БЮ/Зам.директора БЮ\"").contains(direct.getLast_name());
//            softAssertions.assertThat(vacancyTemplate.getValue(RECRUITER_NAME)).as("Рекрутер").isNotEmpty();
            softAssertions.assertThat(vacancyTemplate.getValue(TECHNICAL_EXP)).as("Технические эксперты").isNotEmpty();
            softAssertions.assertThat(vacancyTemplate.getValue(MANAGER_ADD)).as("Дополнительные менеджеры").isNotEmpty();
            softAssertions.assertThat(vacancyTemplate.getValue(RECRUITER_ADD)).as("Дополнительные рекрутеры").isNotEmpty();
            softAssertions.assertThat(vacancyTemplate.getValue(WATCHERS)).as("Наблюдатели").isNotEmpty();
            softAssertions.assertThat(vacancyTemplate.getValue(AUTHOR)).as("Автор").contains(user.getLast_name());
//            softAssertions.assertThat(vacancyTemplate.getValueField(VacancyField.JOB_DIFFICULTY_LEVEL)).as("Сравнение поля \"Уровень сложности вакансии\"").isEqualTo(sql.getSQLVacancies().getDifficultyLevel(vacancy.getId()));
//            softAssertions.assertThat(vacancyTemplate.getValueField(VacancyField.SELECTION_STAGE_TEMPLATE)).as("Сравнение поля \"Шаблоны этапов подбора\"").isEqualTo(stageTemplate);
//            softAssertions.assertThat(vacancyTemplate.getValue(PDF_TEMPLATE)).as("Сравнение поля \"PDF шаблон\"").isEqualTo(sql.getPdfTemplateNameById(vacancy.getTemplate_id()));
            softAssertions.assertAll();
        });
        vacancyTemplate.fillField(STAGE_TEMPLATE, stageTemplate)
                .clickButton("Сохранить");
        page(VacancyTemplateEditViewPage.class)
                .checkValidationOfTemplateNameField()
                .inputNameTemplate(templateName)
                .clickButton("Сохранить");
        step("Проверить созданный шаблон", () ->
                openPage(VacancyPage.class)
                        .clickButtonCreateVacancy()
                        .fillField(TEMPLATE, templateName)
                        .checkField(TITLE, vacancy.getName(), true));
        //todo не открывается страница просмотра шаблона вакансии
//        String name = page(VacancyTemplateEditViewPage.class)
//                .getValueField(VacancyField.TEMPLATE);
//        assertThat(name).as("Проверка успешного создания шаблона").isEqualTo(vacancy.getName());
    }
}
