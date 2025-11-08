package ru.t1.consulting.talentforce.tests.ui.coordinations.requests;

import com.codeborne.selenide.Selenide;
import io.qameta.allure.*;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.parallel.Isolated;
import ru.t1.consulting.talentforce.api.schema.coordination.request.VacancyRequestModel;
import ru.t1.consulting.talentforce.api.service.administration.coordination.Scenario;
import ru.t1.consulting.talentforce.api.service.coordination.CoordinationApiManager;
import ru.t1.consulting.talentforce.db.model.RequestModel;
import ru.t1.consulting.talentforce.db.model.UserModel;
import ru.t1.consulting.talentforce.pages.coordinations.CoordinationPlanViewPage;
import ru.t1.consulting.talentforce.pages.coordinations.RequestEditPage;
import ru.t1.consulting.talentforce.pages.coordinations.RequestViewPage;
import ru.t1.consulting.talentforce.pages.coordinations.RequestsListPage;
import ru.t1.consulting.talentforce.pages.elements.tabs.MainNavigationSidebar;
import ru.t1.consulting.talentforce.pages.elements.tabs.vacancy.DescriptionTab;
import ru.t1.consulting.talentforce.pages.elements.tabs.vacancy.VacancyTab;
import ru.t1.consulting.talentforce.pages.vacancies.VacancyEditPage;
import ru.t1.consulting.talentforce.testdata.SQL.SQL;
import ru.t1.consulting.talentforce.testdata.SQL.SQLCoordination;
import ru.t1.consulting.talentforce.testdata.entitiesManager.CoordinationScenarioManager;
import ru.t1.consulting.talentforce.testdata.entitiesManager.UserManager;
import ru.t1.consulting.talentforce.tests.BaseTest;
import ru.t1.consulting.talentforce.utils.annotation.Ui;

import static com.codeborne.selenide.Selenide.page;
import static io.qameta.allure.Allure.step;
import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static ru.t1.consulting.talentforce.pages.vacancies.VacancyEditPage.CheckBoxes.EXTERNAL_CUSTOMER;
import static ru.t1.consulting.talentforce.pages.vacancies.VacancyEditPage.VacancyFormField.*;
import static ru.t1.consulting.talentforce.steps.LoginSteps.openPage;
import static ru.t1.consulting.talentforce.testdata.entitiesManager.CoordinationScenarioManager.EntityType.REQUEST;
import static ru.t1.consulting.talentforce.utils.extentions.UiTestExtension.idRoleAutoRecruiter;

@Ui
@Isolated
@Owner("svfedorov")
@TmsLink("HRCRM-13791")
@Epic("Согласование 3.0")
@Feature("Согласование заявок")
@DisplayName("Создание\\редактирование заявки")
public class CreatingEditingRequestTest extends BaseTest {

    private static UserModel user;
    private static UserModel recruiter;
    private final String mainTemplate = sql.getNameIdMainTemplate().getName();
    private VacancyRequestModel vacancyRequest;

    @BeforeAll
    public static void createScenario() {
        user = userManager.createUser(idRoleAutoRecruiter);
        recruiter = userManager.createUser(idRoleAutoRecruiter);
        scenarioManager.inactiveMainCoordinationScenario(REQUEST);
        new Scenario(user).createScenarioOneStage("Автотестовый_Вакансия", REQUEST,
                "Автотестовый первый этап", CoordinationScenarioManager.Operator.AND, 1, recruiter.getId());
    }

    @AfterAll
    public static void deleteScenario() {
        userManager.deleteUser(user);
        userManager.deleteUser(recruiter);
        scenarioManager.activeMainCoordinationScenario(REQUEST);
    }

    @BeforeEach
    public void preparedTD() {
        vacancyRequest = new CoordinationApiManager().generateTDForRequest(user, recruiter);
    }

    @Test
    @AllureId("840")
    @DisplayName("Создание заявки (1ый шаг) под ролью Нанимающий менеджер (Заказчик)")
    public void creatingRequestByCustomer() {
        userManager.setRole(user, UserManager.Roles.HIRING_MANAGER);
        openPage(user, RequestsListPage.class)
                .clickCreateButton()
                .checkFieldVisible(LEVEL_DIFF, false)
                .checkField(RECRUITER, "", true)
                .checkField(AUTHOR, user.getLast_name() + " " + user.getFirst_name(), false)
                .checkField(STAGE_TEMPLATE, mainTemplate, true);
        step("Заполнить обязательные поля", () ->
                page(RequestEditPage.class)
                        .fillField(TITLE, vacancyRequest.getNameId())
                        .fillField(REASON, vacancyRequest.getReasonForOpening())
                        .fillField(DEMANDS, vacancyRequest.getDemands())
                        .fillField(DIRECTOR, vacancyRequest.getProjectDirectorName())
                        .fillField(LINE_MANAGER, vacancyRequest.getLineManagerName())
        ).clickFurther();
        step("Проверить создание записи в таблице hrpac_coordination_requests", () -> {
            RequestModel request = sql.getSQLCoordination().getLastCoordinationRequest();
            assertThat(request.getName()).isEqualTo(vacancyRequest.getNameId());
            assertThat(request.getCreated_by()).isEqualTo(user.getId());
            assertThat(request.getStatus()).isEqualTo("not_confirmed");
        });
    }

    @Test
    @AllureId("28591")
    @DisplayName("Создание заявки (1-ый шаг)")
    public void creatingRequest1stStep() {
        openPage(user, RequestsListPage.class)
                .clickCreateButton()
                .checkBreadCrumbs("Создание")
                .checkButtonVisible()
                .checkFieldVisible(VacancyEditPage.VacancyFormField.TEMPLATE)
//                .checkALLFieldVisible()
                .checkField(LOCATION, "Москва", true)
                .checkField(AUTHOR, user.getLast_name() + " " + user.getFirst_name(), false)
                .checkField(STAGE_TEMPLATE, mainTemplate, true);
        step("Заполнить обязательные поля", () ->
                page(RequestEditPage.class)
                        .fillField(TITLE, vacancyRequest.getNameId())
                        .fillField(REASON, vacancyRequest.getReasonForOpening())
                        .fillField(DEMANDS, vacancyRequest.getDemands())
                        .fillField(DIRECTOR, vacancyRequest.getProjectDirectorName())
                        .fillField(RECRUITER, vacancyRequest.getRecruiterUserName())
                        .fillField(LINE_MANAGER, vacancyRequest.getLineManagerName())
        ).clickFurther();
        String requestID = sql.getSQLCoordination().getLastRequestByUser(user.getId());
        step("Проверка корректности создания записей в БД", () -> {
            assertEquals(sql.getSQLCoordination().getStatusCoordination(requestID), sql.getSQLCoordination().getStatusRequest(requestID));
            assertEquals(sql.getSQLCoordination().getNumberCoordination(requestID), sql.getSQLCoordination().getNumberRequest(requestID));
        });
        page(CoordinationPlanViewPage.class)
                .checkBreadCrumbs()
                .checkButtonVisible()
                .clickButton("Назад к редактированию", RequestEditPage.class);
        step("Проверить отображение значений ранее заполненных полей", () ->
                page(RequestEditPage.class)
                        .checkField(TITLE, vacancyRequest.getNameId(), true)
                        .checkField(REASON, vacancyRequest.getReasonForOpening(), true)
                        .checkField(DEMANDS, vacancyRequest.getDemands(), true)
                        .checkField(DIRECTOR, vacancyRequest.getProjectDirectorName(), true)
                        .checkField(RECRUITER, vacancyRequest.getRecruiterUserName(), true)
                        .checkField(LINE_MANAGER, vacancyRequest.getLineManagerName(), true)
        );
    }

    @Test
    @AllureId("841")
    @DisplayName("Отмена создания заявки на 1ом шаге (Кнопка Закрыть)")
    public void cancelCreationRequest() {
        openPage(user, RequestsListPage.class)
                .clickCreateButton()
                .fillField(TITLE, vacancyRequest.getNameId())
                .fillField(BUSINESS_UNIT, vacancyRequest.getBusinessUnitId())
                .fillField(CUSTOM_NAME, "Номер вакансии: " + sql.getSQLVacancies().getTotalVacancyCount() + 1)
                .fillField(DEPARTMENT, vacancyRequest.getDepartmentId())
                .fillField(PROJECT, vacancyRequest.getProject())
                .fillField(LOCATION, vacancyRequest.getLocation())
                .fillField(DEMANDS, vacancyRequest.getDemands())
                .fillField(REASON, vacancyRequest.getReasonForOpening())
                .clickButton("Отменить");
        step("Отображается алерт. Нажать \"Отменить\" закрытие формы создания заявки", () ->
                Selenide.switchTo().alert().dismiss());
        step("Форма создания заявки не закрыта", () ->
                page(VacancyEditPage.class)
                        .checkField(TITLE, vacancyRequest.getNameId(), true))
                .clickButton("Отменить");
        step("Отображается алерт. Нажать \"Ок\"", () ->
                Selenide.switchTo().alert().accept());
        page(RequestsListPage.class)
                .checkVisiblePage();
        step("Проверить, в таблицах не появилась новая запись", () -> {
            assertEquals(0, sql.getSQLCoordination().getCountCoordination(SQLCoordination.CoordinationType.COORDINATION, true, user.getId()));
            assertEquals(0, sql.getSQLCoordination().getCountCoordination(SQLCoordination.CoordinationType.REQUEST, true, user.getId()));
        });
    }

    @Test
    @AllureId("842")
    @DisplayName("Создание заявки. Негативные проверки")
    public void creatingRequestNegativeChecks() {
        openPage(user, RequestsListPage.class)
                .clickCreateButton()
                .clickButton("Далее")
                .checkHighlightingRequiredFields()
                .checkHighlightingStartingNumberField("Далее")
                .checkNegativeDifferenceFields(SALARY_MIN, SALARY_MAX)
                .checkNegativeDifferenceFields(EXPERIENCE_FROM, EXPERIENCE_TO);
    }

    @Test
    @AllureId("843")
    @DisplayName("Восстановление заявки после потери сессии на 1ом шаге")
    public void restoringAfterLossOfSession() {
        int number = sql.getSQLVacancies().getTotalVacancyCount() + 1;
        openPage(user, RequestsListPage.class)
                .clickCreateButton()
                .fillField(TITLE, vacancyRequest.getNameId())
                .fillField(BUSINESS_UNIT, vacancyRequest.getBusinessUnitId())
                .fillField(CUSTOM_NAME, "Номер вакансии: " + number)
                .fillField(DEPARTMENT, vacancyRequest.getDepartmentId())
                .fillField(REASON, vacancyRequest.getReasonForOpening())
                .fillField(LOCATION, vacancyRequest.getLocation())
                .fillField(PROJECT, vacancyRequest.getProject())
                .fillField(GRADE, "Стажёр")
                .fillField(SALARY_MIN, String.valueOf(vacancyRequest.getSalaryMin()))
                .fillField(SALARY_MAX, String.valueOf(vacancyRequest.getSalaryMax()))
                .fillField(EXPERIENCE_FROM, vacancyRequest.getJobExperienceFrom())
                .fillField(EXPERIENCE_TO, vacancyRequest.getJobExperienceTo())
                .fillField(BONUS_VALUE, vacancyRequest.getFrequency())
                .fillField(DEMANDS, vacancyRequest.getDemands())
                .clickFurther();
        page(MainNavigationSidebar.class)
                .logOut();
        openPage(user, RequestsListPage.class)
                .clickCreateButton()
                .checkField(TITLE, vacancyRequest.getNameId())
                .checkField(BUSINESS_UNIT, vacancyRequest.getBusinessUnitId())
                .checkField(CUSTOM_NAME, "Номер вакансии: " + number)
                .checkField(DEPARTMENT, vacancyRequest.getDepartmentId())
                .checkField(REASON, vacancyRequest.getReasonForOpening())
                .checkField(LOCATION, vacancyRequest.getLocation())
                .checkField(PROJECT, vacancyRequest.getProject())
                .checkField(GRADE, "Стажёр")
                .checkField(SALARY_MIN, String.valueOf(vacancyRequest.getSalaryMin()))
                .checkField(SALARY_MAX, String.valueOf(vacancyRequest.getSalaryMax()))
                .checkField(EXPERIENCE_FROM, vacancyRequest.getJobExperienceFrom())
                .checkField(EXPERIENCE_TO, vacancyRequest.getJobExperienceTo())
                .checkField(BONUS_VALUE, vacancyRequest.getFrequency())
                .checkField(DEMANDS, vacancyRequest.getDemands())
                .checkField(STAGE_TEMPLATE, "Основной шаблон");
    }

    @Test
    @AllureId("28569")
    @DisplayName("Очищение обязательных полей в карточке создания заявки")
    public void checkCleanCreationFields() {
        int number = sql.getSQLVacancies().getTotalVacancyCount() + 1;
        SQL.NameId skill = sql.getRandomSkill();
        SQL.NameId skill2 = sql.getRandomSkill();
        SQL.NameId skillDis = sql.getRandomSkill();
        SQL.NameId skillDis2 = sql.getRandomSkill();
        UserModel technicalExp = sql.getNameUserTest();
        UserModel managerAdd = sql.getNameUserTest();
        UserModel hrBp = sql.getNameUserTest();
        UserModel watcher = sql.getNameUserTest();
        UserModel recruiterAdd = sql.getNameUserTest();
        step("Подготовка ТД, заполнение полей заявки", () ->
                openPage(user, RequestsListPage.class)
                        .clickCreateButton()
                        .fillField(GRADE, "Стажёр")
                        .fillField(SKILL, skill.getName(), skill2.getName())
                        .fillField(SKILL_DIS, skillDis.getName(), skillDis2.getName())
                        .fillField(TECHNICAL_EXP, technicalExp.getLast_name() + " " + technicalExp.getFirst_name())
                        .fillField(MANAGER_ADD, managerAdd.getLast_name() + " " + managerAdd.getFirst_name())
                        .fillField(HR_BP, hrBp.getLast_name() + " " + hrBp.getFirst_name())
                        .fillField(WATCHERS, watcher.getLast_name() + " " + watcher.getFirst_name())
                        .fillField(RECRUITER_ADD, recruiterAdd.getLast_name() + " " + recruiterAdd.getFirst_name())
                        /* Заполнение блока "Основная информация" */
                        .fillField(TITLE, vacancyRequest.getNameId()).checkRequiredField(TITLE, true)
                        .fillField(BUSINESS_UNIT, vacancyRequest.getBusinessUnitId())
                        .fillField(CUSTOM_NAME, "Номер вакансии: " + number)
                        .fillField(DEPARTMENT, vacancyRequest.getDepartmentId())
                        .fillField(REASON, vacancyRequest.getReasonForOpening()).checkRequiredField(REASON, true)
                        .fillField(PROJECT, vacancyRequest.getProject())
                        .fillField(LOCATION, vacancyRequest.getLocation())
                        .setCheckboxWorkInOffice(true)
                        /* Заполнение блока "Опыт и оплата" */
                        .fillField(EXPERIENCE_FROM, vacancyRequest.getJobExperienceFrom())
                        .fillField(EXPERIENCE_TO, vacancyRequest.getJobExperienceTo())
                        .fillField(SALARY_MIN, String.valueOf(vacancyRequest.getSalaryMin()))
                        .fillField(SALARY_MAX, String.valueOf(vacancyRequest.getSalaryMax()))
                        .fillField(BONUS_VALUE, vacancyRequest.getFrequency())
                        /* Заполнение блока "Требования и Обязанности" */
                        .fillField(DEMANDS, vacancyRequest.getDemands())
                        .checkRequiredRequirementField(DEMANDS)
                        .fillField(RESPONSIBILITIES, vacancyRequest.getDescription())
                        /* Заполнение блока "Участники" */
                        .fillField(DIRECTOR, vacancyRequest.getDirectorName())
                        .fillField(PROJECT_DIRECTOR, vacancyRequest.getProjectDirectorName())
                        .fillField(LINE_MANAGER, vacancyRequest.getLineManagerName())
                        .fillField(RECRUITER, recruiter.getLast_name() + " " + recruiter.getFirst_name())
                        .setCheckbox(EXTERNAL_CUSTOMER, true)
                        /* Заполнение блока "Процесс подбора" */
                        .fillField(LEVEL_DIFF, vacancyRequest.getDifficultyLevelName())
                        .fillField(STAGE_TEMPLATE, "Основной шаблон")
                        .checkRequiredField(STAGE_TEMPLATE, true));
        page(RequestEditPage.class)
                .clickButton("Очистить заполненные поля");
        step("Проверить значения по умолчанию", () ->
                page(RequestEditPage.class)
                        .checkField(TITLE, "", true)
                        .checkField(BUSINESS_UNIT, "", true)
                        .checkField(CUSTOM_NAME, "", true)
                        .checkField(DEPARTMENT, "", true)
                        .checkField(REASON, "", true)
                        .checkField(PROJECT, "", true)
                        .checkField(LOCATION, "", true)
                        .setCheckboxWorkInOffice(true)
                        /* Проверить блок "Опыт и оплата" */
                        .checkField(VacancyEditPage.VacancyFormField.GRADE, "", true)
                        .checkField(EXPERIENCE_FROM, "", true)
                        .checkField(EXPERIENCE_TO, "", true)
                        .checkField(CURRENCY, "", true)
                        .checkField(BONUS_VALUE, "", true)
                        /* Проверить блок "Требования и Обязанности" */
                        .checkField(DEMANDS, "", true)
                        .checkField(RESPONSIBILITIES, "", true)
                        /* Проверить блок "Участники" */
                        .checkField(DIRECTOR, "", true)
                        .checkField(PROJECT_DIRECTOR, "", true)
                        .checkField(LINE_MANAGER, "", true)
                        .checkField(VacancyEditPage.VacancyFormField.TECHNICAL_EXP, "", true)
                        .checkField(VacancyEditPage.VacancyFormField.MANAGER_ADD, "", true)
                        .checkField(VacancyEditPage.VacancyFormField.HR_BP, "", true)
                        .checkField(AUTHOR, user.getLast_name() + " " + user.getFirst_name(), false)
                        .checkField(VacancyEditPage.VacancyFormField.WATCHERS, "", true)
                        .checkField(RECRUITER, recruiter.getLast_name() + " " + recruiter.getFirst_name(), true)
                        .checkField(VacancyEditPage.VacancyFormField.RECRUITER_ADD, "", true)
                        .setCheckbox(EXTERNAL_CUSTOMER, true)
                        .checkField(LEVEL_DIFF, vacancyRequest.getDifficultyLevelName(), true)
                        .checkField(STAGE_TEMPLATE, "Основной шаблон", true));
    }

    @Test
    @AllureId("28570")
    @DisplayName("Очищение обязательных полей в карточке редактирования заявки")
    public void checkCleanEditingFields() {
        String requestID = new CoordinationApiManager(user).createVacancyRequest(vacancyRequest);
        new CoordinationApiManager(recruiter).toRevision(requestID);
        openPage(user, RequestViewPage.class, requestID)
                .clickButton("Редактировать", RequestEditPage.class)
                .clickButton("Очистить заполненные поля");
        step("Проверить, что удалены значения во всех полях, кроме:  Стартовое число позиций, Рекрутер, Автор, " +
                "Уровень сложности вакансии, Шаблоны этапов подбора", () ->
                page(RequestEditPage.class)
                        .checkField(TITLE, "")
                        .checkField(BUSINESS_UNIT, "")
                        .checkField(CUSTOM_NAME, "")
                        .checkField(DEPARTMENT, "")
                        .checkField(REASON, "")
                        .checkField(PROJECT, "")
                        .checkField(LOCATION, "")
                        /* Проверить блок "Опыт и оплата" */
                        .checkField(VacancyEditPage.VacancyFormField.GRADE, "")
                        .checkField(EXPERIENCE_FROM, "")
                        .checkField(EXPERIENCE_TO, "")
                        .checkField(CURRENCY, "")
                        .checkField(BONUS_VALUE, "")
                        /* Проверить блок "Требования и Обязанности" */
                        .checkField(DEMANDS, "")
                        .checkField(RESPONSIBILITIES, "")
                        /* Проверить блок "Участники" */
                        .checkField(DIRECTOR, "")
                        .checkField(PROJECT_DIRECTOR, "")
                        .checkField(LINE_MANAGER, "")
                        .checkField(VacancyEditPage.VacancyFormField.TECHNICAL_EXP, "")
                        .checkField(VacancyEditPage.VacancyFormField.MANAGER_ADD, "")
                        .checkField(VacancyEditPage.VacancyFormField.HR_BP, "")
                        .checkField(AUTHOR, user.getLast_name() + " " + user.getFirst_name(), false)
                        .checkField(VacancyEditPage.VacancyFormField.WATCHERS, "")
                        .checkField(RECRUITER, recruiter.getLast_name() + " " + recruiter.getFirst_name())
                        .checkField(VacancyEditPage.VacancyFormField.RECRUITER_ADD, "")
                        .checkField(LEVEL_DIFF, vacancyRequest.getDifficultyLevelName())
                        .checkField(STAGE_TEMPLATE, "Основной шаблон"));
    }

    @Test
    @AllureId("28590")
    @DisplayName("Редактирования заявки в статусе \"На доработке\"")
    public void checkEditing() {
        String requestID = new CoordinationApiManager(user).createVacancyRequest(vacancyRequest);
        new CoordinationApiManager(user).sendCoordination(requestID);
        new CoordinationApiManager(recruiter).toRevision(requestID);
        openPage(user, RequestViewPage.class, requestID)
                .clickButton("Редактировать", RequestEditPage.class)
                .checkField(TITLE, vacancyRequest.getNameId())
                .checkField(BUSINESS_UNIT, vacancyRequest.getBusinessUnitId())
                .checkField(DEPARTMENT, vacancyRequest.getDepartmentId())
                .checkField(REASON, vacancyRequest.getReasonForOpening())
                .checkField(LOCATION, vacancyRequest.getLocation())
                .checkField(PROJECT, vacancyRequest.getProject())
                .checkField(GRADE, "Стажёр")
                .checkField(SALARY_MIN, String.valueOf(vacancyRequest.getSalaryMin()))
                .checkField(SALARY_MAX, String.valueOf(vacancyRequest.getSalaryMax()))
//                .checkField(CURRENCY, sql.getCurrencyName(vacancyRequest.getCurrencyId()))
                .checkField(EXPERIENCE_FROM, vacancyRequest.getJobExperienceFrom())
                .checkField(EXPERIENCE_TO, vacancyRequest.getJobExperienceTo())
                .checkField(BONUS_VALUE, vacancyRequest.getFrequency())
                .checkField(DEMANDS, vacancyRequest.getDemands())
                .checkField(RESPONSIBILITIES, vacancyRequest.getDescription())
                .checkField(DIRECTOR, vacancyRequest.getDirectorName())
                .checkField(PROJECT_DIRECTOR, vacancyRequest.getProjectDirectorName())
                .checkField(RECRUITER, vacancyRequest.getRecruiterUserName())
                .checkField(LINE_MANAGER, vacancyRequest.getLineManagerName())
                .checkField(STAGE_TEMPLATE, "Основной шаблон")
                .checkField(AUTHOR, user.getLast_name() + " " + user.getFirst_name(), false);
        page(RequestEditPage.class)
                .fillField(DEMANDS, "Новые требования")
                .clickFurther()
                .checkCoordinationPlan()
                .clickButton("Отправить на согласование", RequestViewPage.class);
        step("Проверить сохранение изменений", () ->
                page(RequestViewPage.class)
                        .goToTab(VacancyTab.class)
                        .checkValue(DescriptionTab.DescriptionFields.DEMANDS, "Новые требования"));
    }

    @Test
    @AllureId("28589")
    @Disabled("Дубль 28567")
    @DisplayName("Редактирования заявки в статусе \"Черновик\"")
    public void checkDraftEditing() {
        String requestID = new CoordinationApiManager(user).createVacancyRequest(vacancyRequest);
        step("Перейти к редактированию заявки и проверить, что поля заполнены значениями, введенными ранее", () ->
                openPage(RequestViewPage.class, requestID)
                        .clickButton("Редактировать", RequestEditPage.class)
                        .checkField(TITLE, vacancyRequest.getNameId())
                        .checkField(BUSINESS_UNIT, vacancyRequest.getBusinessUnitId())
                        .checkField(DEPARTMENT, vacancyRequest.getDepartmentId())
                        .checkField(REASON, vacancyRequest.getReasonForOpening())
                        .checkField(LOCATION, vacancyRequest.getLocation())
                        .checkField(PROJECT, vacancyRequest.getProject())
                        .checkField(GRADE, "Стажёр")
                        .checkField(SALARY_MIN, String.valueOf(vacancyRequest.getSalaryMin()))
                        .checkField(SALARY_MAX, String.valueOf(vacancyRequest.getSalaryMax()))
                        .checkField(CURRENCY, sql.getCurrencyName(vacancyRequest.getCurrencyId()))
                        .checkField(EXPERIENCE_FROM, vacancyRequest.getJobExperienceFrom())
                        .checkField(EXPERIENCE_TO, vacancyRequest.getJobExperienceTo())
                        .checkField(BONUS_VALUE, vacancyRequest.getFrequency())
                        .checkField(DEMANDS, vacancyRequest.getDemands())
                        .checkField(RESPONSIBILITIES, vacancyRequest.getDescription())
                        .checkField(DIRECTOR, vacancyRequest.getDirectorName())
                        .checkField(PROJECT_DIRECTOR, vacancyRequest.getProjectDirectorName())
                        .checkField(RECRUITER, user.getLast_name() + " " + user.getFirst_name())
                        .checkField(LINE_MANAGER, vacancyRequest.getLineManagerName())
                        .checkField(STAGE_TEMPLATE, "Основной шаблон")
                        .checkField(AUTHOR, user.getLast_name() + " " + user.getFirst_name(), false));
        page(RequestEditPage.class)
                .fillField(DEMANDS, "Новые требования")
                .clickFurther()
                .checkCoordinationPlan()
                .clickButton("Отправить на согласование", RequestViewPage.class);
        step("Проверить сохранение изменений", () ->
                page(RequestViewPage.class)
                        .goToTab(VacancyTab.class)
                        .checkValue(DescriptionTab.DescriptionFields.DEMANDS, "Новые требования"));
    }
}
