package ru.t1.consulting.talentforce.testdata.entitiesManager;

import com.codeborne.selenide.Selenide;
import io.qameta.allure.Step;
import org.sql2o.Connection;
import ru.t1.consulting.talentforce.api.schema.vacancy.VacancyRequestModel;
import ru.t1.consulting.talentforce.db.model.UserModel;
import ru.t1.consulting.talentforce.pages.coordinations.RequestViewPage;
import ru.t1.consulting.talentforce.pages.coordinations.RequestsListPage;
import ru.t1.consulting.talentforce.pages.elements.tabs.MainNavigationSidebar;
import ru.t1.consulting.talentforce.testdata.faker.GeneratorTestData;
import ru.t1.consulting.talentforce.utils.DatabaseConnectionManager;

import java.math.BigDecimal;
import java.sql.Timestamp;
import java.time.LocalDateTime;

import static com.codeborne.selenide.Selenide.page;
import static ru.t1.consulting.talentforce.pages.vacancies.VacancyEditPage.VacancyFormField.*;
import static ru.t1.consulting.talentforce.steps.LoginSteps.openPage;

public class CoordinationRequestManager extends DatabaseConnectionManager {


    public VacancyRequestModel generateTDForRequest() {
        UserModel lineManager = sql.getNameUserTest();
        return generateTDForRequest(lineManager);
    }

    public VacancyRequestModel generateTDForRequest(UserModel lineManager) {
        int experience = new GeneratorTestData().getValueX();
        Integer salaryMin = gtd.getValue1XX();
        UserModel director = sql.getNameUserTest();
        UserModel projectDirector = sql.getNameUserTest();
        UserModel technicalExp = sql.getNameUserTest();
        UserModel managerAdd = sql.getNameUserTest();
        UserModel watcher = sql.getNameUserTest();
        UserModel recruiterAdd = sql.getNameUserTest();

        return VacancyRequestModel.builder()
                .number(sql.getSQLVacancies().getTotalVacancyCount() + 1)
                .title(sql.getSQLVacancies().getRandomTitleVacancy().getName())
                .businessUnit(sql.getRandomBusinessUnit().getName())
                .department(sql.getSQLVacancies().getRandomDepartment().getName())
                .reason("Замена")
                .project(sql.getRandomProject().getName())
                .grade("Стажёр")
                .location(sql.getRandomCities().getName())
                .address("улица " + new GeneratorTestData().getValue1X() + "-го Мая")
                .experienceFrom(String.valueOf(experience))
                .experienceTo(String.valueOf(experience + 1))
                .salaryMin(BigDecimal.valueOf(salaryMin))
                .salaryMax(BigDecimal.valueOf(salaryMin + 200))
                .currency("$")
                .bonusValue("20 / каждый месяц")
                .demands("Отличный работник.")
                .responsibilities("Автотестовая вакансия. Все поля заполнены")
                .conditions("АТ условия")
                .skill("Автотестирование")
                .skill2(sql.getRandomSkill().getName())
                .skillDis(sql.getRandomSkill().getName())
                .skillDis2(sql.getRandomSkill().getName())
                .director(director)
                .projectDirector(projectDirector)
                .technicalExp(technicalExp)
                .managerAdd(managerAdd)
                .lineManager(lineManager)
                .watcher(watcher)
                .recruiterAdd(recruiterAdd)
                .directorName(director.getLast_name() + " " + director.getFirst_name())
                .projectDirectorName(projectDirector.getLast_name() + " " + projectDirector.getFirst_name())
                .technicalExpName(technicalExp.getLast_name() + " " + technicalExp.getFirst_name())
                .managerAddName(managerAdd.getLast_name() + " " + managerAdd.getFirst_name())
                .lineManagerName(lineManager.getLast_name() + " " + lineManager.getFirst_name())
                .watcherName(watcher.getLast_name() + " " + watcher.getFirst_name())
                .recruiterAddName(recruiterAdd.getLast_name() + " " + recruiterAdd.getFirst_name())
                .levelDiff(sql.getRandomVacancyLevelDiff().getName())
                .build();
    }

    @Step("Создание заявки в статусе \"На согласовании\" со всеми заполненными полями")
    public String createRequestWithAllField(VacancyRequestModel vacancyRequestModel, UserModel user) {
        openPage(user, RequestsListPage.class)
                .clickCreateButton()
                .fillField(TITLE, vacancyRequestModel.getTitle())
                .fillField(BUSINESS_UNIT, vacancyRequestModel.getBusinessUnit())
                .fillField(DEPARTMENT, vacancyRequestModel.getDepartment())
                .fillField(REASON, vacancyRequestModel.getReason())
                .fillField(LOCATION, vacancyRequestModel.getLocation())
                .fillField(PROJECT, vacancyRequestModel.getProject())
                .fillField(GRADE, vacancyRequestModel.getGrade())
                .fillField(SALARY_MIN, String.valueOf(vacancyRequestModel.getSalaryMin()))
                .fillField(SALARY_MAX, String.valueOf(vacancyRequestModel.getSalaryMax()))
                .fillField(CURRENCY, vacancyRequestModel.getCurrency())
                .fillField(EXPERIENCE_FROM, vacancyRequestModel.getExperienceFrom())
                .fillField(EXPERIENCE_TO, vacancyRequestModel.getExperienceTo())
                .fillField(BONUS_VALUE, vacancyRequestModel.getBonusValue())
                .fillField(SKILL, vacancyRequestModel.getSkill(), vacancyRequestModel.getSkill2())
                .fillField(SKILL_DIS, vacancyRequestModel.getSkillDis(), vacancyRequestModel.getSkillDis2())
                .fillField(DEMANDS, vacancyRequestModel.getDemands())
                .fillField(RESPONSIBILITIES, vacancyRequestModel.getResponsibilities())
                .fillField(CONDITIONS, vacancyRequestModel.getConditions())
                .fillField(DIRECTOR, vacancyRequestModel.getDirectorName())
                .fillField(WATCHERS, vacancyRequestModel.getWatcherName())
                .fillField(PROJECT_DIRECTOR, vacancyRequestModel.getProjectDirectorName())
                .fillField(RECRUITER, user.getLast_name() + " " + user.getFirst_name())
                .fillField(LINE_MANAGER, vacancyRequestModel.getLineManagerName())
                .fillField(RECRUITER_ADD, vacancyRequestModel.getRecruiterAddName())
                .fillField(TECHNICAL_EXP, vacancyRequestModel.getTechnicalExpName())
                .fillField(MANAGER_ADD, vacancyRequestModel.getManagerAddName())
                .fillField(HR_BP, vacancyRequestModel.getManagerAddName())
                .fillField(LEVEL_DIFF, vacancyRequestModel.getLevelDiff())
                .fillField(STAGE_TEMPLATE, "Основной шаблон")
                .clickFurther()
                .clickButton("Отправить на согласование", RequestViewPage.class)
                .checkCoordinationName(vacancyRequestModel.getTitle());
        Selenide.sleep(100);
        String requestId = sql.getSQLCoordination().getLastCoordinationIDByUser(user.getId());
        System.out.println("ID сгенерированной заявки: " + requestId);
        //todo заменить на генерацию через api
        return requestId;
    }

    @Step("Создание заявки в статусе \"Черновик\" со всеми заполненными полями")
    public String createDraftRequestWithAllField(VacancyRequestModel vacancyRequestModel, UserModel user) {
        openPage(user, RequestsListPage.class)
                .clickCreateButton()
                .fillField(TITLE, vacancyRequestModel.getTitle())
                .fillField(BUSINESS_UNIT, vacancyRequestModel.getBusinessUnit())
                .fillField(DEPARTMENT, vacancyRequestModel.getDepartment())
                .fillField(REASON, vacancyRequestModel.getReason())
                .fillField(LOCATION, vacancyRequestModel.getLocation())
                .fillField(PROJECT, vacancyRequestModel.getProject())
                .fillField(GRADE, vacancyRequestModel.getGrade())
                .fillField(SALARY_MIN, String.valueOf(vacancyRequestModel.getSalaryMin()))
                .fillField(SALARY_MAX, String.valueOf(vacancyRequestModel.getSalaryMax()))
                .fillField(CURRENCY, vacancyRequestModel.getCurrency())
                .fillField(EXPERIENCE_FROM, vacancyRequestModel.getExperienceFrom())
                .fillField(EXPERIENCE_TO, vacancyRequestModel.getExperienceTo())
                .fillField(BONUS_VALUE, vacancyRequestModel.getBonusValue())
                .fillField(SKILL, vacancyRequestModel.getSkill(), vacancyRequestModel.getSkill2())
                .fillField(SKILL_DIS, vacancyRequestModel.getSkillDis(), vacancyRequestModel.getSkillDis2())
                .fillField(DEMANDS, vacancyRequestModel.getDemands())
                .fillField(RESPONSIBILITIES, vacancyRequestModel.getResponsibilities())
                .fillField(CONDITIONS, vacancyRequestModel.getConditions())
                .fillField(DIRECTOR, vacancyRequestModel.getDirectorName())
                .fillField(WATCHERS, vacancyRequestModel.getWatcherName())
                .fillField(PROJECT_DIRECTOR, vacancyRequestModel.getProjectDirectorName())
                .fillField(RECRUITER, user.getLast_name() + " " + user.getFirst_name())
                .fillField(LINE_MANAGER, vacancyRequestModel.getLineManagerName())
                .fillField(RECRUITER_ADD, vacancyRequestModel.getRecruiterAddName())
                .fillField(TECHNICAL_EXP, vacancyRequestModel.getTechnicalExpName())
                .fillField(MANAGER_ADD, vacancyRequestModel.getManagerAddName())
                .fillField(HR_BP, vacancyRequestModel.getManagerAddName())
                .fillField(LEVEL_DIFF, vacancyRequestModel.getLevelDiff())
                .fillField(STAGE_TEMPLATE, "Основной шаблон")
                .clickFurther()
                .clickButton("Сохранить как черновик", RequestViewPage.class);
        Selenide.sleep(100);
        String requestId = sql.getSQLCoordination().getLastCoordinationIDByUser(user.getId());
        System.out.println("ID сгенерированной заявки: " + requestId);
        //todo заменить на генерацию через api
        return requestId;
    }

    @Step("Создание заявки в статусе \"На согласовании\" только с обязательными полями")
    public String createRequestWithRequiredField(VacancyRequestModel vacancyRequestModel, UserModel user) {
        openPage(user, RequestsListPage.class)
                .clickCreateButton()
                .fillField(TITLE, vacancyRequestModel.getTitle())
                .fillField(REASON, vacancyRequestModel.getReason())
                .fillField(DEMANDS, vacancyRequestModel.getDemands())
                .fillField(STAGE_TEMPLATE, "Основной шаблон")
                .clickFurther()
                .clickButton("Отправить на согласование", RequestViewPage.class);
        Selenide.sleep(100);
        String requestId = sql.getSQLCoordination().getLastCoordinationIDByUser(user.getId());
        System.out.println("ID сгенерированной заявки: " + requestId);
        //todo заменить на генерацию через api
        return requestId;
    }

    @Step("Создание заявки в статусе \"На согласовании\" только с обязательными полями")
    public String createRequestAndRelatedUsers(VacancyRequestModel vacancyRequestModel, UserModel user) {
        openPage(user, RequestsListPage.class)
                .clickCreateButton()
                .fillField(TITLE, vacancyRequestModel.getTitle())
                .fillField(REASON, vacancyRequestModel.getReason())
                .fillField(BUSINESS_UNIT, vacancyRequestModel.getBusinessUnit())
                .fillField(DEMANDS, vacancyRequestModel.getDemands())
                .fillField(PROJECT_DIRECTOR, vacancyRequestModel.getProjectDirectorName())
                .fillField(LINE_MANAGER, vacancyRequestModel.getLineManagerName())
                .fillField(STAGE_TEMPLATE, "Основной шаблон")
                .clickFurther()
                .clickButton("Отправить на согласование", RequestViewPage.class)
                .checkCoordinationName(vacancyRequestModel.getTitle());
        Selenide.sleep(100);
        String requestId = sql.getSQLCoordination().getLastCoordinationIDByUser(user.getId());
        System.out.println("ID сгенерированной заявки: " + requestId);
        page(MainNavigationSidebar.class).logOut();
        return requestId;
    }


    @Step("Перенаправить согласование заявки на другого пользователя")
    public void redirectRequest(UserModel activeCoordinator, UserModel redirectUser, String requestId) {
        Timestamp currentDate = Timestamp.valueOf(LocalDateTime.now().minusHours(3));
        String stageId;
        try (Connection connection = beginTransaction()) {
            stageId = connection.createQuery("""
                            SELECT hrpac_coordination_stage_id FROM hrpac_coordination_stage_results
                            WHERE user_id =:activeCoordinatorId and status ='pending_approvement'
                            and hrpac_coordination_request_id =:requestId;""")
                    .addParameter("activeCoordinatorId", activeCoordinator.getId())
                    .addParameter("requestId", requestId)
                    .executeScalar(String.class);
            connection.createQuery("""
                            UPDATE hrpac_coordination_stage_results
                            SET date_modified=:currentDate, modified_user_id=:activeCoordinatorId, description='<p>Для теста</p>', status='redirected',
                            redirect_to=:redirectUserId
                            WHERE user_id =:activeCoordinatorId
                            and status ='pending_approvement'
                            and hrpac_coordination_request_id =:requestId;""")
                    .addParameter("activeCoordinatorId", activeCoordinator.getId())
                    .addParameter("redirectUserId", redirectUser.getId())
                    .addParameter("requestId", requestId)
                    .addParameter("currentDate", currentDate)
                    .executeUpdate();
            connection.createQuery("""
                            INSERT INTO hrpac_coordination_stage_results (id, name, date_entered, date_modified, modified_user_id,
                            created_by, deleted, status, hrpac_coordination_stage_id, user_id, redirect_from, coordinator_type,
                            hrpac_coordination_request_id)
                            values (:id, '', :currentDate, :currentDate, :activeCoordinatorId, :activeCoordinatorId,
                            0, 'pending_approvement', :stageId, :redirectUserId, :activeCoordinatorId, 'user', :requestId)""")
                    .addParameter("id", gtd.generateRowId())
                    .addParameter("currentDate", currentDate)
                    .addParameter("activeCoordinatorId", activeCoordinator.getId())
                    .addParameter("redirectUserId", redirectUser.getId())
                    .addParameter("stageId", stageId)
                    .addParameter("requestId", requestId)
                    .executeUpdate();
            connection.commit();
        }
    }

    @Step("Удалить заявку")
    public void deleteRequest(String requestId) {
        try (Connection connection = beginTransaction()) {
            connection.createQuery("UPDATE hrpac_coordination_requests SET deleted=1 WHERE id=:requestId")
                    .addParameter("requestId", requestId)
                    .executeUpdate();
            connection.createQuery("UPDATE hrpac_coordination SET deleted=1 WHERE entity_id=:requestId OR id=:requestId")
                    .addParameter("requestId", requestId)
                    .executeUpdate();
            connection.createQuery("UPDATE hrpac_coordination_stage_results SET deleted=1 WHERE hrpac_coordination_request_id=:requestId")
                    .addParameter("requestId", requestId)
                    .executeUpdate();
            connection.createQuery("UPDATE hrpac_coordination_plans SET deleted=1 WHERE hrpac_coordination_request_id=:requestId")
                    .addParameter("requestId", requestId)
                    .executeUpdate();
            connection.createQuery("UPDATE hrpac_coordination_stages SET deleted=1 WHERE hrpac_coordination_request_id=:requestId")
                    .addParameter("requestId", requestId)
                    .executeUpdate();
            connection.commit();
        }
    }
}
