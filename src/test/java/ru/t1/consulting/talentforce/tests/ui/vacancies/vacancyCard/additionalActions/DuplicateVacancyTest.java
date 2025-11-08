package ru.t1.consulting.talentforce.tests.ui.vacancies.vacancyCard.additionalActions;

import io.qameta.allure.*;
import org.assertj.core.api.SoftAssertions;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import ru.t1.consulting.talentforce.db.model.UserModel;
import ru.t1.consulting.talentforce.db.model.VacancyModel;
import ru.t1.consulting.talentforce.pages.vacancies.VacancyEditPage;
import ru.t1.consulting.talentforce.pages.vacancies.VacancyViewPage;
import ru.t1.consulting.talentforce.testdata.SQL.SQLVacancies;
import ru.t1.consulting.talentforce.testdata.entitiesManager.VacancyManager;
import ru.t1.consulting.talentforce.tests.BaseTest;
import ru.t1.consulting.talentforce.utils.annotation.Assignee;
import ru.t1.consulting.talentforce.utils.annotation.Priority;
import ru.t1.consulting.talentforce.utils.annotation.PriorityLevel;
import ru.t1.consulting.talentforce.utils.annotation.Ui;
import ru.t1.consulting.talentforce.utils.extentions.UiTestExtension;

import static io.qameta.allure.Allure.step;
import static org.assertj.core.api.Assertions.assertThat;
import static ru.t1.consulting.talentforce.pages.vacancies.VacancyEditPage.VacancyFormField.*;
import static ru.t1.consulting.talentforce.steps.LoginSteps.openPage;

@Ui
@Owner("atsurupa")
@Assignee("slavrentev")
@TmsLink("HRCRM-1751")
@Priority(PriorityLevel.LOW)
@Epic("Вакансии")
@Feature("Карточка вакансии")
@DisplayName("Дополнительные действия")
@Story("Дублирование вакансии")
public class DuplicateVacancyTest extends BaseTest {

    private UserModel user;
    private VacancyModel vacancyOrigin;
    private UserModel buDirectorModel;
    private UserModel projectDirectorModel;
    private String stageTemplate;

    @BeforeEach
    @Step("Подготовка тестовых данных")
    public void setUp() {
        user = userManager.createUser(UiTestExtension.idRoleAutoRecruiter);
        vacancyOrigin = vacancyManager.createVacancy(VacancyManager.VacancyStatus.CANCELED, user);
        buDirectorModel = sql.getSQLVacancies().getVacancyBUDirector(vacancyOrigin.getId());
        projectDirectorModel = sql.getSQLVacancies().getVacancyProjectDirector(vacancyOrigin.getId());
        stageTemplate = sql.getStageTemplateName(vacancyOrigin.getId());
    }

    @AfterEach
    @Step("Удаление тестовых данных")
    public void cleanUp() {
        vacancyManager.deleteVacancy(vacancyOrigin);
        userManager.deleteUser(user);
    }

    @Test
    @AllureId("616")
    @DisplayName("ТК. Создание дубля вакансии")
    public void editVacancyAndCreateDuplicate() {
        SQLVacancies sqlVacancies = sql.getSQLVacancies();
        VacancyEditPage vacancyDouble = openPage(user, VacancyViewPage.class, vacancyOrigin.getId())
                .checkStatus(VacancyManager.VacancyStatus.CANCELED, false)
                .actionVacancy(VacancyViewPage.AdditionalAction.DUPLICATE)
                .checkBreadCrumbs("Вакансии", vacancyOrigin.getName(), "Создание");
        step("Проверить корректное предзаполнение полей дублированной вакансии", () -> {
            SoftAssertions softAssertions = new SoftAssertions();
            //Блок "Основная информация"
            softAssertions.assertThat(vacancyDouble.getValue(TITLE)).as("Сравнение поля \"Наименование вакансии\"").isEqualTo(vacancyOrigin.getName());
            softAssertions.assertThat(vacancyDouble.getValue(BUSINESS_UNIT)).as("Сравнение поля \"Бизнес Юнит\"").isEqualTo(sql.getSQLVacancies().getBusinessUnitVacancy(vacancyOrigin.getId()));
            softAssertions.assertThat(vacancyDouble.getValue(CUSTOM_NAME)).as("Сравнение поля \"Пользовательское наименование\"").isEqualTo(vacancyOrigin.getHrpac_vacancy_user_name()); // Возможно не должно дублироваться, появилось после реализации дублей
            softAssertions.assertThat(vacancyDouble.getValue(REASON)).as("Сравнение поля \"Причина открытия вакансии\"").isEqualTo(sql.getSQLVacancies().getReasonForOpening(vacancyOrigin.getId()));
            softAssertions.assertThat(vacancyDouble.getValue(PROJECT)).as("Сравнение поля \"Проект\"").isEqualTo(sql.getSQLVacancies().getVacancyProject(vacancyOrigin.getId()));
            softAssertions.assertThat(vacancyDouble.getValue(DEPARTMENT)).as("Сравнение поля \"Отдел\"").isEqualTo(sql.getSQLVacancies().getDepartment(vacancyOrigin.getId()));
            softAssertions.assertThat(vacancyDouble.getValue(LOCATION)).as("Сравнение поля \"Локация\"").isEqualTo(sql.getSQLVacancies().getLocationVacancy(vacancyOrigin.getId()));
            softAssertions.assertThat(vacancyDouble.getCheckbox(VacancyEditPage.CheckBoxes.OFFICE_JOB)).as("Чек-бокс \"Работа в офисе\"").isEqualTo(vacancyOrigin.isOffice_job());
            softAssertions.assertThat(vacancyDouble.getCheckbox(VacancyEditPage.CheckBoxes.REMOTE_JOB)).as("Чек-бокс \"Удаленная работа\"").isEqualTo(vacancyOrigin.isRemote_job());
            //Блок "Опыт и оплата"
            softAssertions.assertThat(vacancyDouble.getValue(GRADE)).as("Сравнение поля Грейд").isEqualTo(sql.getSQLVacancies().getGradeVacancy(vacancyOrigin.getId()));
            softAssertions.assertThat(vacancyDouble.getValue(EXPERIENCE_FROM)).as("Сравнение поля \"Опыт работы От\"").isEqualTo(vacancyOrigin.getJob_experience_from());
            softAssertions.assertThat(vacancyDouble.getValue(EXPERIENCE_TO)).as("Сравнение поля \"Опыт работы До\"").isEqualTo(vacancyOrigin.getJob_experience_to());

            softAssertions.assertThat(vacancyDouble.getValue(SALARY_MIN).replace(" ", "")).as("Сравнение поля \"Оклад От\"").isEqualTo(vacancyOrigin.getSalary_min().toString());
            softAssertions.assertThat(vacancyDouble.getValue(SALARY_MAX).replace(" ", "")).as("Сравнение поля \"Оклад До\"").isEqualTo(vacancyOrigin.getSalary_max().toString());

            softAssertions.assertThat(vacancyDouble.getValue(SKILL)).as("Сравнение поля \"Ключевые навыки\"").contains(sql.getSQLVacancies().getListKeySkillOnVacancy(vacancyOrigin.getId()).get(0));
            softAssertions.assertThat(vacancyDouble.getValue(SKILL_DIS)).as("Сравнение поля \"Желательные навыки\"").isEqualTo(sqlVacancies.getListDesirableSkillOnVacancy(vacancyOrigin.getId()).get(0));
            // Блок "Должностные требования"
            softAssertions.assertThat(vacancyDouble.getValue(DEMANDS)).as("Сравнение поля \"Должностные Требования\"").isEqualTo(vacancyOrigin.getDemands());
            softAssertions.assertThat(vacancyDouble.getValue(RESPONSIBILITIES)).as("Сравнение поля \"Обязанности и задачи\"").isEqualTo(vacancyOrigin.getDescription());
            // Блок "Участники"
            softAssertions.assertThat(vacancyDouble.getValue(DIRECTOR)).as("Сравнение поля \"Директор БЮ/Зам.директора БЮ\"").contains(buDirectorModel.getLast_name());
            softAssertions.assertThat(vacancyDouble.getValue(PROJECT_DIRECTOR)).as("Сравнение поля \"Директор проекта\"").contains(projectDirectorModel.getLast_name());
            // Блок "Процесс подбора"
            softAssertions.assertThat(vacancyDouble.getValue(LEVEL_DIFF)).as("Сравнение поля \"Уровень сложности вакансии\"").isEqualTo(sqlVacancies.getDifficultyLevel(vacancyOrigin.getId()));
            softAssertions.assertAll();
            vacancyDouble.fillField(STAGE_TEMPLATE, stageTemplate);
        });
        String doubleIdVacancy = vacancyDouble
                .clickSave()
                .checkStatus(VacancyManager.VacancyStatus.NEW, true)
                .checkNameVacancy(vacancyOrigin.getName())
                .getIdFromUrl();
        assertThat(doubleIdVacancy).as("Сравнение ID исходной вакансии и ID дубля вакансии").isNotEqualTo(vacancyOrigin.getId());
    }
}