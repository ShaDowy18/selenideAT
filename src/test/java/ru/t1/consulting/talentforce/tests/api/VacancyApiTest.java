package ru.t1.consulting.talentforce.tests.api;

import io.qameta.allure.AllureId;
import io.qameta.allure.Description;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import org.assertj.core.api.SoftAssertions;
import org.junit.jupiter.api.*;
import ru.t1.consulting.talentforce.api.QueryParamsBuilder;
import ru.t1.consulting.talentforce.api.schema.data.DataItem;
import ru.t1.consulting.talentforce.api.schema.vacancy.VacancyAttributesReqModel;
import ru.t1.consulting.talentforce.api.schema.vacancy.VacancyAttributesRespModel;
import ru.t1.consulting.talentforce.api.service.vacancy.VacancyApiManager;
import ru.t1.consulting.talentforce.api.service.vacancy.VacancyRequestBuilder;
import ru.t1.consulting.talentforce.db.model.UserModel;
import ru.t1.consulting.talentforce.db.model.VacancyModel;
import ru.t1.consulting.talentforce.utils.annotation.Api;
import ru.t1.consulting.talentforce.utils.extentions.ApiException;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static ru.t1.consulting.talentforce.TFProject.*;

@Api
@Epic("Вакансии")
@Feature("Основные действия с вакансиями")
@DisplayName("API тесты для работы с вакансиями")
public class VacancyApiTest {

    private static VacancyApiManager vacancyApiManager;
    private static UserModel adminUser;
    private String vacancyId;
    private VacancyModel vacancy;

    @BeforeAll
    static void setUp() {
        vacancyApiManager = new VacancyApiManager();
        adminUser = userManager.createAdmin();
    }

    @BeforeEach
    void createModel() {
        vacancy = vacancyManager.createVacancyModel(sql.getUniqueNumber() + 1);
    }

    @AfterEach
    void tearDown() {
        if (vacancyId != null) {
            vacancyManager.deleteVacancy(vacancyId, false);
        }
    }

    @Test
    @AllureId("53618")
    @DisplayName("Создание новой вакансии")
    @Description("Проверка создания новой вакансии через API с базовыми параметрами")
    void createVacancyTest() {
        // Подготовка тестовых данных
        VacancyAttributesReqModel vacancyRequest = VacancyRequestBuilder.createDefaultVacancyRequest(vacancy);

        // Выполнение теста
        DataItem<VacancyAttributesRespModel> createdVacancy = vacancyApiManager.createVacancy(adminUser, vacancyRequest);
        vacancyId = createdVacancy.getId();
        VacancyModel dbVacancy = sql.getSQLVacancies().getVacancyByID(vacancyId);

        // Проверки API ответа
        assertThat(createdVacancy.getId()).as("").isNotNull();
        assertThat(dbVacancy.getId()).as("Проверка ID Вакансии").isEqualTo(createdVacancy.getId());
        assertThat(dbVacancy.getName()).as("Проверка наименования вакансии").isEqualTo(vacancyRequest.getHrpacVacancyUserName());
        assertThat(dbVacancy.getHrpac_vacancy_names_id_c()).as("Проверка ID наименования").isEqualTo(vacancyRequest.getHrpacVacancyNamesIdC());
        assertThat(dbVacancy.getDescription()).as("Проверка описания").isEqualTo(vacancyRequest.getDescription());
        assertThat(dbVacancy.getHrpac_vacancy_statuses_id_c()).as("Проверка статуса").isEqualTo(sql.getSQLVacancies().getIdStatusVacancy("Новая"));
        assertThat(dbVacancy.getCurrency_id()).as("Проверка валюты").isEqualTo(vacancyRequest.getCurrencyId().toString());
        assertThat(dbVacancy.getReason_for_opening_id()).as("").isEqualTo(vacancyRequest.getReasonForOpeningId());
        assertThat(dbVacancy.getHrpac_vacancy_difficulty_level_id()).as("Проверка уровня сложности").isEqualTo("3e98ebbb-2c22-6882-4bd8-5f180f5312e3");
        assertThat(dbVacancy.getOffice_adress()).as("Проверка города").isEqualTo(vacancyRequest.getOfficeAdress());
        assertThat(dbVacancy.getHrpac_cities_id_c()).as("Проверка ID города").isEqualTo(vacancyRequest.getHrpacCitiesIdC());
        assertThat(dbVacancy.getFrequency()).as("Проверка бонусов").isEqualTo(vacancyRequest.getFrequency());
        assertThat(dbVacancy.getDemands()).as("Проверка обязанностей").isEqualTo(vacancyRequest.getDemands());
        assertThat(dbVacancy.getDirection_section()).as("").isEqualTo(vacancyRequest.getDirectionSection());
    }

    @Test
    @AllureId("53637")
    @DisplayName("Получение информации о вакансии")
    @Description("Проверка получения данных конкретной вакансии по ID")
    void getVacancyTest() {
        // Подготовка тестовых данных
        VacancyAttributesReqModel vacancyRequest = VacancyRequestBuilder.createDefaultVacancyRequest(vacancy);
        DataItem<VacancyAttributesRespModel> createdVacancy = vacancyApiManager.createVacancy(adminUser, vacancyRequest);
        vacancyId = createdVacancy.getId();

        // Выполнение теста
        DataItem<VacancyAttributesRespModel> retrievedVacancy = vacancyApiManager.getVacancy(adminUser, vacancyId);
        VacancyModel dbVacancy = sql.getSQLVacancies().getVacancyByID(vacancyId);


        SoftAssertions softAssertions = new SoftAssertions();
        // Проверки API ответа
        softAssertions.assertThat(retrievedVacancy.getId()).isNotNull();
        softAssertions.assertThat(retrievedVacancy.getAttributes().getName()).isEqualTo(vacancyRequest.getHrpacVacancyUserName());
        softAssertions.assertThat(retrievedVacancy.getAttributes().getAmount()).isEqualTo(vacancyRequest.getAmount());
        softAssertions.assertThat(retrievedVacancy.getAttributes().getReasonForOpening()).isEqualTo(vacancyRequest.getReasonForOpeningId());
        softAssertions.assertThat(retrievedVacancy.getAttributes().getOfficeAdress()).isEqualTo(vacancyRequest.getOfficeAdress());
        softAssertions.assertThat(retrievedVacancy.getAttributes().getFrequency()).isEqualTo(vacancyRequest.getFrequency());
        softAssertions.assertThat(retrievedVacancy.getAttributes().getDemands()).isEqualTo(vacancyRequest.getDemands());
        softAssertions.assertThat(retrievedVacancy.getAttributes().getDescription()).isEqualTo(vacancyRequest.getDescription());
        softAssertions.assertThat(retrievedVacancy.getAttributes().getVacansyUrl()).isEqualTo(vacancyRequest.getVacansyUrl());


        softAssertions.assertThat(retrievedVacancy.getId()).isEqualTo(dbVacancy.getId());
        softAssertions.assertThat(retrievedVacancy.getAttributes().getNameId()).isEqualTo(dbVacancy.getName());
        softAssertions.assertThat(retrievedVacancy.getAttributes().getAmount()).isEqualTo(dbVacancy.getAmount());
        softAssertions.assertThat(retrievedVacancy.getAttributes().getReasonForOpening()).isEqualTo(dbVacancy.getReason_for_opening_id());
        softAssertions.assertThat(retrievedVacancy.getAttributes().getOfficeAdress()).isEqualTo(dbVacancy.getOffice_adress());
        softAssertions.assertThat(retrievedVacancy.getAttributes().getFrequency()).isEqualTo(dbVacancy.getFrequency());
        softAssertions.assertThat(retrievedVacancy.getAttributes().getDemands()).isEqualTo(dbVacancy.getDemands());
        softAssertions.assertThat(retrievedVacancy.getAttributes().getDescription()).isEqualTo(dbVacancy.getDescription());
        softAssertions.assertThat(retrievedVacancy.getAttributes().getVacansyUrl()).isEqualTo(dbVacancy.getVacansy_url());
    }

    @Test
    @AllureId("53628")
    @DisplayName("Получение списка вакансий с фильтрацией")
    @Description("Проверка получения отфильтрованного списка вакансий")
    void getVacanciesListTest() {
        // Подготовка тестовых данных
        Map<String, Object> queryParams = new QueryParamsBuilder().addPageSize(4).addPageNumber(1).generateParams();

        // Выполнение теста
        Map<String, VacancyAttributesRespModel> vacancies = vacancyApiManager.getVacancies(adminUser, queryParams);

        // Проверки
        assertThat(vacancies).isNotEmpty();
        assertThat(vacancies.size()).isLessThanOrEqualTo(4);
    }

    @Test
    @AllureId("53634")
    @DisplayName("Удаление вакансии")
    @Description("Проверка удаления вакансии через API")
    void deleteVacancyTest() {
        // Подготовка тестовых данных
        VacancyAttributesReqModel vacancyRequest = VacancyRequestBuilder.createDefaultVacancyRequest(vacancy);
        DataItem<VacancyAttributesRespModel> createdVacancy = vacancyApiManager.createVacancy(adminUser, vacancyRequest);
        String deleteVacancyId = createdVacancy.getId();

        // Выполнение теста
        vacancyApiManager.deleteVacancy(adminUser, deleteVacancyId);

        assertThat(sql.getSQLVacancies().getVacancyByID(deleteVacancyId).isDeleted()).isEqualTo(true);
    }

    @Test
    @AllureId("53629")
    @DisplayName("Создание вакансии с недостающими обязательными полями")
    @Description("Проверка, что API возвращает ошибку при попытке создания вакансии без обязательных полей")
    void createVacancyWithMissingFieldsTest() {
        // Подготовка тестовых данных с недостающими полями
        VacancyAttributesReqModel vacancyRequest = new VacancyAttributesReqModel();
        // Не устанавливаем обязательные поля

        // Выполнение теста
        // Выполнение теста
        ApiException ex = assertThrows(ApiException.class, () ->
                vacancyApiManager.createVacancy(adminUser, vacancyRequest)
        );

        // Проверка, что возвращается ожидаемое сообщение об ошибке
        assertThat(ex.getMessage()).contains("The option \"data\" with value array is invalid.");
    }

    @Test
    @AllureId("53612")
    @DisplayName("Обновление вакансии")
    @Description("Проверка обновления существующей вакансии")
    void updateVacancyTest() {
        // Подготовка тестовых данных
        VacancyAttributesReqModel vacancyRequest = VacancyRequestBuilder.createDefaultVacancyRequest(vacancy);
        DataItem<VacancyAttributesRespModel> createdVacancy = vacancyApiManager.createVacancy(adminUser, vacancyRequest);
        String vacancyId = createdVacancy.getId();

        // Обновление вакансии
        vacancyRequest.setDescription("Новое описание");
        vacancyApiManager.updateVacancy(adminUser, vacancyRequest, vacancyId);

        // Получение обновленной вакансии
        DataItem<VacancyAttributesRespModel> updatedVacancy = vacancyApiManager.getVacancy(adminUser, vacancyId);

        // Проверка, что обновленные данные корректны
        assertThat(updatedVacancy.getAttributes().getDescription()).isEqualTo("Новое описание");
    }

    @Test
    @AllureId("53632")
    @DisplayName("Получение несуществующей вакансии")
    @Description("Проверка, что API возвращает ошибку при запросе несуществующей вакансии")
    void getNonExistentVacancyTest() {
        String nonExistentVacancyId = gtd.generateRowId();

        // Выполнение теста
        Exception exception = assertThrows(Exception.class, () -> vacancyApiManager.getVacancy(adminUser, nonExistentVacancyId));

        // Проверка, что возвращается ожидаемое сообщение об ошибке
        assertThat(exception.getMessage()).contains("HRPAC_VACANCY module with id " + nonExistentVacancyId + " is not found");
    }

    @Test
    @AllureId("53613")
    @DisplayName("Удаление несуществующей вакансии")
    @Description("Проверка, что API возвращает ошибку при попытке удалить несуществующую вакансию")
    void deleteNonExistentVacancyTest() {
        String nonExistentVacancyId = gtd.generateRowId();

        // Выполнение теста
        ApiException ex = assertThrows(ApiException.class, () ->
                vacancyApiManager.deleteVacancy(adminUser, nonExistentVacancyId)
        );

        // Проверка, что возвращается ожидаемое сообщение об ошибке
        assertThat(ex.getMessage()).contains("not found");
    }

    @Test
    @AllureId("53467")
    @DisplayName("Создание вакансии с минимально допустимыми значениями")
    @Description("Проверка создания вакансии с минимально допустимыми значениями для полей")
    void createVacancyWithMinValuesTest() {
        // Подготовка тестовых данных
        VacancyAttributesReqModel vacancyRequest = VacancyRequestBuilder.createDefaultVacancyRequest(vacancy);

        // Выполнение теста
        DataItem<VacancyAttributesRespModel> createdVacancy = vacancyApiManager.createVacancy(adminUser, vacancyRequest);
        vacancyId = createdVacancy.getId();
        VacancyModel dbVacancy = sql.getSQLVacancies().getVacancyByID(vacancyId);

        SoftAssertions softAssertions = new SoftAssertions();
        // Проверки API ответа
        softAssertions.assertThat(createdVacancy.getId()).isNotNull();
        softAssertions.assertThat(createdVacancy.getAttributes().getName()).isEqualTo(vacancyRequest.getHrpacVacancyUserName());
        softAssertions.assertThat(createdVacancy.getAttributes().getAmount()).isEqualTo(vacancyRequest.getAmount());
        softAssertions.assertThat(createdVacancy.getAttributes().getReasonForOpening()).isEqualTo(vacancyRequest.getReasonForOpeningId());
        softAssertions.assertThat(createdVacancy.getAttributes().getOfficeAdress()).isEqualTo(vacancyRequest.getOfficeAdress());
        softAssertions.assertThat(createdVacancy.getAttributes().getFrequency()).isEqualTo(vacancyRequest.getFrequency());
        softAssertions.assertThat(createdVacancy.getAttributes().getDemands()).isEqualTo(vacancyRequest.getDemands());
        softAssertions.assertThat(createdVacancy.getAttributes().getDescription()).isEqualTo(vacancyRequest.getDescription());
        softAssertions.assertThat(createdVacancy.getAttributes().getVacansyUrl()).isEqualTo(vacancyRequest.getVacansyUrl());


        softAssertions.assertThat(createdVacancy.getId()).isEqualTo(dbVacancy.getId());
        softAssertions.assertThat(createdVacancy.getAttributes().getNameId()).isEqualTo(dbVacancy.getName());
        softAssertions.assertThat(createdVacancy.getAttributes().getAmount()).isEqualTo(dbVacancy.getAmount());
        softAssertions.assertThat(createdVacancy.getAttributes().getReasonForOpening()).isEqualTo(dbVacancy.getReason_for_opening_id());
        softAssertions.assertThat(createdVacancy.getAttributes().getOfficeAdress()).isEqualTo(dbVacancy.getOffice_adress());
        softAssertions.assertThat(createdVacancy.getAttributes().getFrequency()).isEqualTo(dbVacancy.getFrequency());
        softAssertions.assertThat(createdVacancy.getAttributes().getDemands()).isEqualTo(dbVacancy.getDemands());
        softAssertions.assertThat(createdVacancy.getAttributes().getDescription()).isEqualTo(dbVacancy.getDescription());
        softAssertions.assertThat(createdVacancy.getAttributes().getVacansyUrl()).isEqualTo(dbVacancy.getVacansy_url());

    }

    @Test
    @AllureId("53488")
    @DisplayName("Создание нескольких вакансий одновременно")
    @Description("Проверка создания нескольких вакансий одновременно")
    void createMultipleVacanciesTest() {
        // Подготовка тестовых данных
        VacancyAttributesReqModel vacancyRequest1 = VacancyRequestBuilder.createDefaultVacancyRequest(vacancy);
        VacancyAttributesReqModel vacancyRequest2 = VacancyRequestBuilder.createDefaultVacancyRequest(vacancy);

        // Выполнение теста
        DataItem<VacancyAttributesRespModel> createdVacancy1 = vacancyApiManager.createVacancy(adminUser, vacancyRequest1);
        DataItem<VacancyAttributesRespModel> createdVacancy2 = vacancyApiManager.createVacancy(adminUser, vacancyRequest2);
        String vacancyId1 = createdVacancy1.getId();
        String vacancyId2 = createdVacancy2.getId();

        // Проверки API ответа
        assertThat(vacancyId1).isNotNull();
        assertThat(vacancyId2).isNotNull();
    }
} 