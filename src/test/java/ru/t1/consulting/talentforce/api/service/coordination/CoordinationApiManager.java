package ru.t1.consulting.talentforce.api.service.coordination;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import io.qameta.allure.Step;
import io.restassured.RestAssured;
import io.restassured.http.Cookies;
import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;
import org.assertj.core.api.Assertions;
import ru.t1.consulting.talentforce.api.Service;
import ru.t1.consulting.talentforce.api.endpoint.Path;
import ru.t1.consulting.talentforce.api.schema.coordination.offer.OfferModel;
import ru.t1.consulting.talentforce.api.schema.coordination.request.VacancyRequestModel;
import ru.t1.consulting.talentforce.api.service.user.UserAuthService;
import ru.t1.consulting.talentforce.config.TestConfig;
import ru.t1.consulting.talentforce.db.model.CandidateModel;
import ru.t1.consulting.talentforce.db.model.UserModel;
import ru.t1.consulting.talentforce.db.model.VacancyModel;
import ru.t1.consulting.talentforce.testdata.SQL.SQL;
import ru.t1.consulting.talentforce.testdata.faker.GeneratorTestData;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Map;

import static ru.t1.consulting.talentforce.TFProject.gtd;
import static ru.t1.consulting.talentforce.TFProject.sql;

public class CoordinationApiManager extends Path {

    private Cookies cookies;

    public CoordinationApiManager() {
        super();
    }

    public CoordinationApiManager(UserModel user) {
        super("/index.php");
        cookies = new UserAuthService().getAuthCookie(user);
    }


    public VacancyRequestModel generateTDForRequest(UserModel createdBy, UserModel lineManager) {
        int experience = new GeneratorTestData().getValueX();
        Integer salaryMin = gtd.getValue1XX();
        UserModel director = sql.getNameUserTest();
        UserModel projectDirector = sql.getNameUserTest();
        SQL.NameId vacancy = sql.getSQLVacancies().getRandomTitleVacancy();
        SQL.NameId businessUnit = sql.getRandomBusinessUnit();
        SQL.NameId department = sql.getSQLVacancies().getRandomDepartment();
        SQL.NameId project = sql.getSQLVacancies().getRandomProject();
        SQL.NameId reasonForOpening = sql.getSQLVacancies().getRandomReasonForOpening();
        SQL.NameId location = sql.getRandomCities();
        SQL.NameId currency = sql.getRandomCurrency();
        SQL.NameId levelDiff = sql.getRandomVacancyLevelDiff();
        SQL.NameId template = sql.getNameIdMainTemplate();

        return VacancyRequestModel.builder()
                .nameId(vacancy.getName())
                .hrpacVacancyNamesIdC(vacancy.getId())
                .businessUnitId(businessUnit.getName())
                .hrpacBusinessUnitsIdC(businessUnit.getId())
                .departmentId(department.getName())
                .hrpacDepartmentsIdC(department.getId())
                .project(project.getName())
                .projectIdC(project.getId())
                .reasonForOpening(reasonForOpening.getName())
                .reasonForOpeningId(reasonForOpening.getId())
                .location(location.getName())
                .hrpacCitiesIdC(location.getId())
                .officeJob("0")
                .remoteJob("0")
                .grade("intern")
                .salaryMin(String.valueOf(BigDecimal.valueOf(salaryMin)))
                .salaryMax(String.valueOf(BigDecimal.valueOf(salaryMin + 200)))
                .currencyId(currency.getId())
                .jobExperienceFrom(String.valueOf(experience))
                .jobExperienceTo(String.valueOf(experience + 1))
                .frequency("20 / каждый месяц")
                .bonuses("1")
                .demands("Отличный работник.")
                .description("Автотестовая вакансия. Все поля заполнены")
                .conditions("АТ условия")
                .directorName(director.getLast_name() + " " + director.getFirst_name())
                .userId1C(director.getId())
                .projectDirectorName(projectDirector.getLast_name() + " " + projectDirector.getFirst_name())
                .userIdC(projectDirector.getId())
                .recruiterUserName(lineManager.getLast_name() + " " + lineManager.getFirst_name())
                .assignedUserId(lineManager.getId())
                .lineManagerName(lineManager.getLast_name() + " " + lineManager.getFirst_name())
                .lineManagerId(lineManager.getId())
                .externalCustomer("0")
                .createdByName(createdBy.getLast_name() + " " + createdBy.getFirst_name())
                .createdBy(createdBy.getId())
                .difficultyLevelName(levelDiff.getName())
                .difficultyLevelId(levelDiff.getId())
                .stageTemplatesName(template.getName())
                .stageTemplatesId(template.getId())
                .build();
    }

    @Step("Создание заявки")
    public String createVacancyRequest(VacancyRequestModel vacancyRequest) {
        UserModel technicalExp = sql.getNameUserTest();
        UserModel managerAdd = sql.getNameUserTest();
        UserModel watcher = sql.getNameUserTest();
        UserModel recruiterAdd = sql.getNameUserTest();
        UserModel hrBp = sql.getNameUserTest();
        Gson gson = new Gson();
        String json = gson.toJson(vacancyRequest);
        RequestSpecification req = Service.reqProxy(cookies, RestAssured.baseURI)
                .header("Accept-Language", "ru-RU,ru;q=0.9,en-US;q=0.8,en;q=0.7")
                .header("Accept-Encoding", "gzip, deflate, br, zstd")
                .queryParam("stack_skills_ids[]", sql.getIdSkillsBySkillName("Автотестирование"))
                .queryParam("desirable_skills_ids[]", sql.getRandomSkill().getId())
                .queryParam("spectators_ids[]", watcher.getId())
                .queryParam("additional_assigned_ids[]", recruiterAdd.getId())
                .queryParam("technical_experts_ids[]", technicalExp.getId())
                .queryParam("additional_managers_ids[]", managerAdd.getId())
                .queryParam("hr_bp_ids[]", hrBp.getId())
                .formParam("action", "Save")
                .formParam("jsqon_return", "1")
                .formParams(gson.fromJson(json, new TypeToken<Map<String, Object>>() {
                }.getType()));
        Response response = req.log().all().post(PATH);
        response.then().statusCode(200);
        String coordinationId = response.jsonPath().get("coordination_id");
        Assertions.assertThat(coordinationId).isNotNull().as("Заявка не создалась с ошибкой" + response.jsonPath().get("error"));
        System.out.println("ID сгенерированного согласования заявки: " + coordinationId);
        return coordinationId;
    }

    @Step("Создание согласования заявки")
    public String createVacancyRequest(UserModel createdBy, UserModel lineManager) {
        VacancyRequestModel vacancyRequest = generateTDForRequest(createdBy, lineManager);
        return createVacancyRequest(vacancyRequest);
    }

    //----------------Работа с офферами--------------------

    @Step("Создание согласования оффера")
    public String createOfferCoordination(CandidateModel candidate, VacancyModel vacancy, String salary) {
        UserModel lineManager = sql.getSQLUsers().getUserById(vacancy.getLine_manager_id());
        OfferModel offer = OfferModel.builder()
                .candidateId(candidate.getId())
                .vacancyId(vacancy.getId())
                .needCoordination(1)
                .finalizeCoordination(0)
                .offerDate(LocalDate.now().format(DateTimeFormatter.ofPattern("dd.MM.yyyy")))
                .candidateLastName(candidate.getLast_name())
                .candidateFirstName(candidate.getFirst_name())
                .candidateMiddleName(candidate.getMiddle_name())
                .personalExpression(candidate.getGender().toLowerCase().substring(0, 1))
                .projectName(sql.getSQLVacancies().getVacancyProject(vacancy.getId()))
                .lineManagerName(lineManager.getLast_name() + " " + lineManager.getFirst_name())
                .lineManagerId(vacancy.getLine_manager_id())
                .location(vacancy.getOffice_adress())
                .vacancyNamesName(vacancy.getName())
                .salary(salary)
                .mainTasks(vacancy.getDescription())
                .projectId(vacancy.getProject_id_c())
                .vacancyNamesId(vacancy.getHrpac_vacancy_names_id_c())
                .action("Save")
                .build();

        Gson gson = new Gson();
        String json = gson.toJson(offer);
        Map<String, Object> additionalParams = gson.fromJson(json, new TypeToken<Map<String, Object>>() {
        }.getType());
        RequestSpecification req = Service.reqProxy(cookies, TestConfig.config.url() + "/candidates/" + candidate.getId())
                .formParams(additionalParams);

        Response response = req.post();
        response.then().statusCode(200);

        String coordinationId = response.jsonPath().get("coordination_id");
        System.out.println("ID сгенерированного согласования оффера: " + coordinationId);
        return coordinationId;
    }

    //----------------Взаимодействие с согласованиями--------------------

    @Step("Отправить заявку {0} на согласование ")
    public void sendCoordination(String coordinationId) {
        Response response = Service.reqProxy(cookies, RestAssured.baseURI + PATH)
                .relaxedHTTPSValidation()
                .formParam("module", "HRPAC_COORDINATION_PLANS")
                .formParam("action", "save_on_approval")
                .formParam("hrpac_coordination_id", coordinationId)
                .formParam("coordination_plan", "")
                .post();
        response.then()
                .statusCode(200);
    }

    @Step("Отправить заявку {0} на доработку")
    public void toRevision(String coordinationId) {
        Response response = Service.reqProxy(cookies, RestAssured.baseURI + PATH)
                .relaxedHTTPSValidation()
                .formParam("module", "HRPAC_COORDINATION")
                .formParam("action", "save_popup")
                .formParam("popup_type", "revision")
                .formParam("record", coordinationId)
                .formParam("comment", "АТ На доработку")
                .post();
        response.then()
                .statusCode(200);
    }

    @Step("Отклонить заявку {0}")
    public void reject(String coordinationId) {
        Response response = Service.reqProxy(cookies, RestAssured.baseURI + PATH)
                .relaxedHTTPSValidation()
                .formParam("module", "HRPAC_COORDINATION")
                .formParam("action", "save_popup")
                .formParam("popup_type", "reject")
                .formParam("record", coordinationId)
                .formParam("comment", "АТ Отклонено")
                .post();
        response.then()
                .statusCode(200);
    }

    @Step("Отменить заявку {0}")
    public void cancel(String coordinationId) {
        Response response = Service.reqProxy(cookies, RestAssured.baseURI + PATH)
                .relaxedHTTPSValidation()
                .formParam("module", "HRPAC_COORDINATION")
                .formParam("action", "save_popup")
                .formParam("popup_type", "cancel")
                .formParam("record", coordinationId)
                .formParam("LBL_TODO", "Процесс согласования заявки будет прекращен")
                .post();
        response.then()
                .statusCode(200);
    }

    @Step("Перенаправить согласование {0} на {user.user_name}")
    public void redirect(String coordinationId, UserModel user) {
        Response response = Service.reqProxy(cookies, RestAssured.baseURI + PATH)
                .relaxedHTTPSValidation()
                .formParam("module", "HRPAC_COORDINATION")
                .formParam("action", "save_popup")
                .formParam("popup_type", "redirect")
                .formParam("record", coordinationId)
                .formParam("coordinator_name", user.getLast_name() + " " + user.getFirst_name())
                .formParam("redirect_to", user.getId())
                .formParam("comment", "АТ Перенаправлено на " + user.getUser_name())
                .post();
        response.then()
                .statusCode(200);
    }

    @Step("Сохранить заявку {0} как черновик")
    public void saveDraft(String coordinationId) {
        Response response = Service.reqProxy(cookies, RestAssured.baseURI + PATH)
                .relaxedHTTPSValidation()
                .formParam("module", "HRPAC_COORDINATION_PLANS")
                .formParam("action", "save_like_draft")
                .formParam("hrpac_coordination_id", coordinationId)
                .log().all()
                .post();
        response.then()
                .statusCode(200);
    }


    @Step("Согласовать заявку {0}")
    public void approve(String coordinationId) {
        Response response = Service.reqProxy(cookies, RestAssured.baseURI + PATH)
                .relaxedHTTPSValidation()
                .formParam("module", "HRPAC_COORDINATION")
                .formParam("action", "save_popup")
                .formParam("popup_type", "approve")
                .formParam("record", coordinationId)
                .formParam("comment", "АТ Согласовано")
                .post();
        response.then()
                .statusCode(200);
    }
}
