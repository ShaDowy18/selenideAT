package ru.t1.consulting.talentforce.api.service.administration.coordination;

import com.google.gson.GsonBuilder;
import io.qameta.allure.Step;
import io.restassured.RestAssured;
import io.restassured.http.Cookies;
import io.restassured.response.Response;
import ru.t1.consulting.talentforce.api.Service;
import ru.t1.consulting.talentforce.api.endpoint.Path;
import ru.t1.consulting.talentforce.api.schema.coordination.plan.HrpacCoordinationScenarioStage;
import ru.t1.consulting.talentforce.api.schema.coordination.plan.HrpacCoordinator;
import ru.t1.consulting.talentforce.api.schema.coordination.plan.ScenarioModel;
import ru.t1.consulting.talentforce.api.service.user.UserAuthService;
import ru.t1.consulting.talentforce.db.model.UserModel;
import ru.t1.consulting.talentforce.testdata.entitiesManager.CoordinationScenarioManager;

import java.util.List;

public class Scenario extends Path {


    private final Cookies cookies;

    public Scenario(UserModel user) {
        super("/index.php");
        cookies = new UserAuthService().getAuthCookie(user);
    }

    @Step("Создание сценария согласования на сотрудника {coordinatorId} (Тип: {type.description}, 1 этап, кол-во дней: {coordinationTerm})")
    public synchronized void createScenarioOneStage(String scenarioName, CoordinationScenarioManager.EntityType type,
                                                    String stageName, CoordinationScenarioManager.Operator operator,
                                                    Integer coordinationTerm, String coordinatorId) {
        ScenarioModel scenario = ScenarioModel.builder()
                .name(scenarioName)
                .entityType(type.getValue())
                .hrpacCoordinationScenarioStages(List.of(
                        addStage(stageName, 0, operator, coordinationTerm, coordinatorId)
                )).build();

        Response response = Service.reqProxy(cookies, RestAssured.baseURI + PATH)
                .relaxedHTTPSValidation()
                .queryParam("action", "saveCoordinationScenario")
                .formParam("module", "HRPAC_COORDINATION_SCENARIOS")
                .formParam("action", "saveCoordinationScenario")
                .formParam("to_pdf", "true")
                .formParam("hrpac_coordination_scenario", new GsonBuilder().create().toJson(scenario))
                .post(PATH);
        response.then().statusCode(200);
    }

    @Step("Создание сценария согласования на сотрудников {firstCoordinatorId}, {secondCoordinatorId} (Тип: {type.description}, 2 этап, кол-во дней: {coordinationTerm})")
    public synchronized void createScenarioTwoStage(String scenarioName, CoordinationScenarioManager.EntityType type,
                                                    String firstStageName, String secondStageName, CoordinationScenarioManager.Operator operator,
                                                    Integer coordinationTerm, String firstCoordinatorId, String secondCoordinatorId) {
        ScenarioModel scenario = ScenarioModel.builder()
                .name(scenarioName)
                .entityType(type.getValue())
                .hrpacCoordinationScenarioStages(List.of(
                        addStage(firstStageName, 0, operator, coordinationTerm, firstCoordinatorId),
                        addStage(secondStageName, 1, operator, coordinationTerm + 1, secondCoordinatorId)
                )).build();

        Response response = Service.reqProxy(cookies, RestAssured.baseURI + PATH)
                .relaxedHTTPSValidation()
                .queryParam("action", "saveCoordinationScenario")
                .formParam("module", "HRPAC_COORDINATION_SCENARIOS")
                .formParam("action", "saveCoordinationScenario")
                .formParam("to_pdf", "true")
                .formParam("hrpac_coordination_scenario", new GsonBuilder().create().toJson(scenario))
                .post(PATH);
        response.then().statusCode(200);
    }

    @Step("Создание сценария согласования на сотрудников {firstCoordinatorId}, {secondCoordinatorId} (Тип: {type.description}, 2 этапа, без срока)")
    public synchronized void createScenarioTwoStage(String scenarioName, CoordinationScenarioManager.EntityType type,
                                                    String firstStageName, String secondStageName, CoordinationScenarioManager.Operator operator,
                                                    String firstCoordinatorId, String secondCoordinatorId) {
        ScenarioModel scenario = ScenarioModel.builder()
                .name(scenarioName)
                .entityType(type.getValue())
                .hrpacCoordinationScenarioStages(List.of(
                        addStage(firstStageName, 0, operator, firstCoordinatorId),
                        addStage(secondStageName, 1, operator, secondCoordinatorId)
                )).build();

        Response response = Service.reqProxy(cookies, RestAssured.baseURI + PATH)
                .relaxedHTTPSValidation()
                .queryParam("action", "saveCoordinationScenario")
                .formParam("module", "HRPAC_COORDINATION_SCENARIOS")
                .formParam("action", "saveCoordinationScenario")
                .formParam("to_pdf", "true")
                .formParam("hrpac_coordination_scenario", new GsonBuilder().create().toJson(scenario))
                .post(PATH);
        response.then().statusCode(200);
    }

    @Step("Создание сценария согласования на связанную запись {coordinator.entryName} (Тип: {type.description}, 1 этап, кол-во дней: {coordinationTerm})")
    public synchronized void createScenarioOneStage(String scenarioName, CoordinationScenarioManager.EntityType type,
                                                    String stageName, CoordinationScenarioManager.Operator operator,
                                                    Integer coordinationTerm, CoordinationScenarioManager.RelatedEntry coordinator) {
        ScenarioModel scenario = ScenarioModel.builder()
                .name(scenarioName)
                .entityType(type.getValue())
                .hrpacCoordinationScenarioStages(List.of(
                        addStage(stageName, 0, operator, coordinationTerm, coordinator)
                )).build();

        Response response = Service.reqProxy(cookies, RestAssured.baseURI + PATH)
                .relaxedHTTPSValidation()
                .queryParam("action", "saveCoordinationScenario")
                .formParam("module", "HRPAC_COORDINATION_SCENARIOS")
                .formParam("action", "saveCoordinationScenario")
                .formParam("to_pdf", "true")
                .formParam("hrpac_coordination_scenario", new GsonBuilder().create().toJson(scenario))
                .post(PATH);
        response.then().statusCode(200);
    }

    @Step("Создание сценария согласования на связанные записи {firstCoordinator.entryName} и {secondCoordinator.entryName} " +
            "(Тип: {type.description}, 2 этапа, кол-во дней: {coordinationTerm})")
    public synchronized void createScenarioTwoStage(String scenarioName, CoordinationScenarioManager.EntityType type,
                                                    String firstStageName, String secondStageName, CoordinationScenarioManager.Operator operator,
                                                    Integer coordinationTerm, CoordinationScenarioManager.RelatedEntry firstCoordinator,
                                                    CoordinationScenarioManager.RelatedEntry secondCoordinator) {
        ScenarioModel scenario = ScenarioModel.builder()
                .name(scenarioName)
                .entityType(type.getValue())
                .hrpacCoordinationScenarioStages(List.of(
                        addStage(firstStageName, 0, operator, coordinationTerm, firstCoordinator),
                        addStage(secondStageName, 1, operator, coordinationTerm + 1, secondCoordinator)
                )).build();

        Response response = Service.reqProxy(cookies, RestAssured.baseURI + PATH)
                .relaxedHTTPSValidation()
                .queryParam("action", "saveCoordinationScenario")
                .formParam("module", "HRPAC_COORDINATION_SCENARIOS")
                .formParam("action", "saveCoordinationScenario")
                .formParam("to_pdf", "true")
                .formParam("hrpac_coordination_scenario", new GsonBuilder().create().toJson(scenario))
                .post(PATH);
        response.then().statusCode(200);
    }

    @Step("Удаление сценария")
    public synchronized void deleteScenario(String scenarioId) {
        Service.reqProxy(cookies, RestAssured.baseURI + PATH)
                .relaxedHTTPSValidation()
                .queryParam("module", "HRPAC_COORDINATION_SCENARIOS")
                .queryParam("action", "Delete")
                .queryParam("record", scenarioId)
                .queryParam("jsqon_return", 1)
                .queryParam("to_pdf", true)
                .get(PATH);
    }

    /**
     * @param stageName        - имя Этапа
     * @param executionOrder   - порядковый номер этапа в сценарии
     * @param operator         - оператор И/ИЛИ
     * @param coordinationTerm - условие этапа в днях
     * @param coordinator      - должность согласующего
     * @return - объект этапа
     */
    private HrpacCoordinationScenarioStage addStage(String stageName, Integer executionOrder, CoordinationScenarioManager.Operator operator,
                                                    Integer coordinationTerm, CoordinationScenarioManager.RelatedEntry coordinator) {
        return HrpacCoordinationScenarioStage.builder()
                .name(stageName)
                .operator(operator.getOperator())
                .executionOrder(executionOrder.toString())
                .coordinationTerm(coordinationTerm.toString())
                .hrpacCoordinators(
                        List.of(
                                HrpacCoordinator.builder()
                                        .coordinatorType("related")
                                        .coordinatorValue(coordinator.getEntryValue()).build()
                        )
                ).build();
    }

    /**
     * @param stageName        - имя Этапа
     * @param executionOrder   - порядковый номер этапа в сценарии
     * @param operator         - оператор И/ИЛИ
     * @param coordinationTerm - условие этапа в днях
     * @param coordinatorId    - id пользователя согласующего
     * @return - объект этапа
     */
    private HrpacCoordinationScenarioStage addStage(String stageName, Integer executionOrder, CoordinationScenarioManager.Operator operator,
                                                    Integer coordinationTerm, String coordinatorId) {
        return HrpacCoordinationScenarioStage.builder()
                .name(stageName)
                .executionOrder(executionOrder.toString())
                .operator(operator.getOperator())
                .coordinationTerm(coordinationTerm.toString())
                .hrpacCoordinators(
                        List.of(
                                HrpacCoordinator.builder()
                                        .coordinatorType("user")
                                        .coordinatorValue(coordinatorId).build()
                        )
                ).build();
    }

    /**
     * @param stageName        - имя Этапа
     * @param executionOrder   - порядковый номер этапа в сценарии
     * @param operator         - оператор И/ИЛИ
     * @param coordinatorId    - id пользователя согласующего
     * @return - объект этапа
     */
    private HrpacCoordinationScenarioStage addStage(String stageName, Integer executionOrder, CoordinationScenarioManager.Operator operator,
                                                    String coordinatorId) {
        return HrpacCoordinationScenarioStage.builder()
                .name(stageName)
                .executionOrder(executionOrder.toString())
                .operator(operator.getOperator())
                .hrpacCoordinators(
                        List.of(
                                HrpacCoordinator.builder()
                                        .coordinatorType("user")
                                        .coordinatorValue(coordinatorId).build()
                        )
                ).build();
    }
}
