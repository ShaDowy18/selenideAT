package ru.t1.consulting.talentforce.tests.api;

import io.qameta.allure.AllureId;
import io.qameta.allure.Description;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import ru.t1.consulting.talentforce.api.schema.coordination.request.VacancyRequestModel;
import ru.t1.consulting.talentforce.api.schema.coordinationReq.CoordinationAttributesReqModel;
import ru.t1.consulting.talentforce.api.schema.coordinationReq.CoordinationAttributesRespModel;
import ru.t1.consulting.talentforce.api.schema.data.DataItem;
import ru.t1.consulting.talentforce.api.service.coordination.CoordinationApiManager;
import ru.t1.consulting.talentforce.api.service.requests.RequestsApiManager;
import ru.t1.consulting.talentforce.api.service.requests.RequestsRequestBuilder;
import ru.t1.consulting.talentforce.db.model.UserModel;
import ru.t1.consulting.talentforce.utils.annotation.Api;
import ru.t1.consulting.talentforce.utils.extentions.ApiException;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static ru.t1.consulting.talentforce.TFProject.scenarioManager;
import static ru.t1.consulting.talentforce.TFProject.userManager;
import static ru.t1.consulting.talentforce.testdata.entitiesManager.CoordinationScenarioManager.EntityType.REQUEST;

@Api
@Epic("Согласование")
@Feature("Согласование заявок")
@DisplayName("Действия с заявкой")
public class RequestsApiTest {

    private static RequestsApiManager requestsApiManager;
    private static UserModel adminUser;
    private static String scenarioId;
    private String requestId;

    @BeforeAll
    static void setUp() {
        requestsApiManager = new RequestsApiManager();
        adminUser = userManager.createAdmin();
        scenarioManager.inactiveMainCoordinationScenario(REQUEST);
        scenarioId = scenarioManager.createScenario("Автотестовый", adminUser.getId(), true);
    }

    @AfterEach
    void tearDown() {
        scenarioManager.activeMainCoordinationScenario(REQUEST);
        if (requestId != null) {
            requestsApiManager.deleteRequest(adminUser, requestId);
        }
    }

    @Test
    @AllureId("53620")
    @DisplayName("Создание новой заявки")
    @Description("Проверка создания новой заявки через API с базовыми параметрами")
    void createRequest() {
        VacancyRequestModel vacancyRequest = new CoordinationApiManager()
                .generateTDForRequest(adminUser, adminUser);
        vacancyRequest.setAmount("1");
        CoordinationAttributesReqModel request = RequestsRequestBuilder.createDefaultRequest(scenarioId, vacancyRequest);

        // Выполнение теста
        DataItem<CoordinationAttributesRespModel> createdRequest = requestsApiManager.createRequest(adminUser, request);
        requestId = createdRequest.getId();

        // Проверки API ответа
        assertThat(createdRequest.getId()).isNotNull();
        assertThat(createdRequest.getAttributes().getPublication()).isEqualTo(1);
    }

    @Test
    @AllureId("53633")
    @DisplayName("Получение заявки")
    @Description("Проверка получения заявки по ID")
    void getRequest() {
        CoordinationAttributesReqModel request = new CoordinationAttributesReqModel();
        request.setPublication(1);
        request.setHrpacCoordinationScenariosId(scenarioId);
        DataItem<CoordinationAttributesRespModel> createdRequest = requestsApiManager.createRequest(adminUser, request);
        requestId = createdRequest.getId();

        // Выполнение теста
        DataItem<CoordinationAttributesRespModel> retrievedRequest = requestsApiManager.getRequest(adminUser, requestId);

        // Проверки API ответа
        assertThat(retrievedRequest.getId()).isEqualTo(requestId);
        assertThat(retrievedRequest.getAttributes().getPublication()).isEqualTo(1);
    }

    @Test
    @AllureId("53626")
    @DisplayName("Удаление заявки")
    @Description("Проверка удаления заявки через API")
    void deleteRequest() {
        CoordinationAttributesReqModel request = new CoordinationAttributesReqModel();
        request.setPublication(1);
        request.setHrpacCoordinationScenariosId(scenarioId);
        DataItem<CoordinationAttributesRespModel> createdRequest = requestsApiManager.createRequest(adminUser, request);
        String deleteRequestId = createdRequest.getId();

        // Выполнение теста
        requestsApiManager.deleteRequest(adminUser, deleteRequestId);

        ApiException ex = assertThrows(ApiException.class, () ->
                requestsApiManager.getRequest(adminUser, deleteRequestId)
        );

        assertThat(ex.getStatusCode()).isEqualTo(400);
        assertThat(ex.getErrorModel().getDetail()).contains("not found");
    }

    @Test
    @AllureId("53610")
    @DisplayName("Создание заявки с ошибкой")
    @Description("Проверка валидации при создании заявки с некорректными данными")
    void createRequestWithError() {
        CoordinationAttributesReqModel request = new CoordinationAttributesReqModel();
        request.setPublication(null); // некорректное значение

        ApiException ex = assertThrows(ApiException.class, () ->
                requestsApiManager.createRequest(adminUser, request)
        );
        assertThat(ex.getStatusCode()).isEqualTo(400);
        assertThat(ex.getErrorModel().getDetail()).isEqualTo("The option \"data\" with value array is invalid.");
    }
} 