package ru.t1.consulting.talentforce.tests.api;

import io.qameta.allure.AllureId;
import io.qameta.allure.Description;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import org.junit.jupiter.api.*;
import ru.t1.consulting.talentforce.api.QueryParamsBuilder;
import ru.t1.consulting.talentforce.api.schema.data.DataItem;
import ru.t1.consulting.talentforce.api.schema.user.UserAttributesReqModel;
import ru.t1.consulting.talentforce.api.schema.user.UserAttributesRespModel;
import ru.t1.consulting.talentforce.api.service.user.UserApiManager;
import ru.t1.consulting.talentforce.api.service.user.UserRequestBuilder;
import ru.t1.consulting.talentforce.db.model.UserModel;
import ru.t1.consulting.talentforce.utils.annotation.Api;
import ru.t1.consulting.talentforce.utils.extentions.ApiException;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static ru.t1.consulting.talentforce.TFProject.*;

@Api
@Epic("Пользователи")
@Feature("Основные действия с пользователями")
@DisplayName("API тесты для работы с пользователями")
public class UserApiTest {

    private static UserApiManager userApiManager;
    private static UserModel adminUser;
    private static String testUserName;
    private String userId;

    @BeforeAll
    static void setUp() {
        userApiManager = new UserApiManager();
        adminUser = userManager.createAdmin();
        testUserName = "autotest_" + gtd.getValue1XX();
    }

    @AfterAll
    static void clearAdmin() {
        userApiManager.deleteUser(adminUser, adminUser.getId());
    }

    @AfterEach
    void tearDown() {
        if (userId != null) {
            userApiManager.deleteUser(adminUser, userId);
        }
    }

    @Test
    @AllureId("53635")
    @DisplayName("Создание нового пользователя")
    @Description("Проверка создания нового пользователя через API с базовыми параметрами")
    void createUserTest() {
        // Подготовка тестовых данных
        UserAttributesReqModel userRequest = UserRequestBuilder.createDefaultUserRequest(testUserName);

        // Выполнение теста
        DataItem<UserAttributesRespModel> user = userApiManager.createUser(adminUser, userRequest);
        userId = user.getId();
        UserModel userModel = sql.getSQLUsers().getUserById(userId);

        // Проверки API ответа
        assertThat(user.getId()).isNotNull();
        assertThat(user.getAttributes().getUserName()).isEqualTo(testUserName);
        assertThat(user.getAttributes().getStatus()).isEqualTo("Active");
        assertThat(user.getAttributes().getIsAdmin()).isFalse();
        assertThat(user.getAttributes().getSystemGeneratedPassword()).isTrue();
        assertThat(user.getAttributes().getFirstName()).isEqualTo(userRequest.getFirstName());
        assertThat(user.getAttributes().getLastName()).isEqualTo(userRequest.getLastName());
        assertThat(user.getAttributes().getEmail1()).isEqualTo(userRequest.getEmail1());

        // Проверки данных в базе данных
        assertThat(userModel).isNotNull();
        assertThat(userModel.getUser_name()).isEqualTo(testUserName);
        assertThat(userModel.getStatus()).isEqualTo("Active");
        assertThat(userModel.getIs_admin()).isEqualTo(false);
        assertThat(userModel.getFirst_name()).isEqualTo(userRequest.getFirstName());
        assertThat(userModel.getLast_name()).isEqualTo(userRequest.getLastName());
    }

    @Test
    @AllureId("53616")
    @DisplayName("Получение информации о пользователе")
    @Description("Проверка получения данных конкретного пользователя по ID")
    void getUserTest() {
        // Подготовка тестовых данных
        UserAttributesReqModel userRequest = UserRequestBuilder.createDefaultUserRequest(testUserName);
        DataItem<UserAttributesRespModel> createdUser = userApiManager.createUser(adminUser, userRequest);
        userId = createdUser.getId();

        // Выполнение теста
        DataItem<UserAttributesRespModel> retrievedUser = userApiManager.getUser(adminUser, createdUser.getId());
        UserModel userModel = sql.getSQLUsers().getUserById(userId);

        // Проверки API ответа
        assertThat(retrievedUser.getId()).isEqualTo(createdUser.getId());
        assertThat(retrievedUser.getAttributes().getUserName())
                .isEqualTo(createdUser.getAttributes().getUserName());
        assertThat(retrievedUser.getAttributes().getStatus()).isEqualTo("Active");
        assertThat(retrievedUser.getAttributes().getIsAdmin()).isFalse();

        // Проверки данных в БД
        assertThat(userModel).isNotNull();
        assertThat(userModel.getUser_name()).isEqualTo(testUserName);
        assertThat(userModel.getStatus()).isEqualTo("Active");
        assertThat(userModel.getIs_admin()).isEqualTo(false);
        assertThat(userModel.getFirst_name()).isEqualTo(userRequest.getFirstName());
        assertThat(userModel.getLast_name()).isEqualTo(userRequest.getLastName());
    }

    @Test
    @AllureId("53627")
    @DisplayName("Получение списка пользователей с фильтрацией")
    @Description("Проверка получения отфильтрованного списка пользователей")
    void getUsersListTest() {
        // Подготовка тестовых данных
        Map<String, Object> queryParams = new QueryParamsBuilder()
                .addPageSize(4)
                .addPageNumber(1)
                .addFilter("status", QueryParamsBuilder.FilterConditionOperator.EQUALS, "Active")
                .generateParams();

        // Выполнение теста
        Map<String, UserAttributesRespModel> users = userApiManager.getUsers(adminUser, queryParams);

        // Проверки
        assertThat(users).isNotEmpty();
        assertThat(users.size()).isLessThanOrEqualTo(4);
    }

    @Test
    @AllureId("53621")
    @DisplayName("Удаление пользователя")
    @Description("Проверка удаления пользователя через API")
    void deleteUserTest() {
        // Подготовка тестовых данных
        UserAttributesReqModel userRequest = UserRequestBuilder.createDefaultUserRequest(testUserName);
        DataItem<UserAttributesRespModel> user = userApiManager.createUser(adminUser, userRequest);
        String deleteUserId = user.getId();

        // Выполнение теста
        userApiManager.deleteUser(adminUser, deleteUserId);
        UserModel userModel = sql.getSQLUsers().getUserById(deleteUserId);

        // Проверки
        assertThat(userModel.getDeleted()).isEqualTo(true);
    }

    @Test
    @AllureId("53640")
    @DisplayName("Создание администратора")
    @Description("Проверка создания пользователя с правами администратора")
    void createAdminUserTest() {
        // Подготовка тестовых данных
        UserAttributesReqModel adminRequest = UserRequestBuilder.createAdminUserRequest(testUserName);

        // Выполнение теста
        DataItem<UserAttributesRespModel> user = userApiManager.createUser(adminUser, adminRequest);
        userId = user.getId();
        UserModel userModel = sql.getSQLUsers().getUserById(userId);

        // Проверки API ответа
        assertThat(user.getAttributes().getIsAdmin()).isTrue();
        assertThat(user.getAttributes().getStatus()).isEqualTo("Active");
        assertThat(user.getAttributes().getFirstName()).isEqualTo(adminRequest.getFirstName());
        assertThat(user.getAttributes().getLastName()).isEqualTo(adminRequest.getLastName());
        assertThat(user.getAttributes().getEmail1()).isEqualTo(adminRequest.getEmail1());

        // Проверки данных в БД
        assertThat(userModel).isNotNull();
        assertThat(userModel.getUser_name()).isEqualTo(testUserName);
        assertThat(userModel.getStatus()).isEqualTo("Active");
        assertThat(userModel.getIs_admin()).isEqualTo(true);
        assertThat(userModel.getFirst_name()).isEqualTo(adminRequest.getFirstName());
        assertThat(userModel.getLast_name()).isEqualTo(adminRequest.getLastName());
    }

    @Test
    @AllureId("53622")
    @DisplayName("Создание пользователя с невалидным именем")
    @Description("Проверка валидации при создании пользователя с некорректным именем")
    void createUserWithInvalidNameTest() {
        UserAttributesReqModel userRequest = UserRequestBuilder.createDefaultUserRequest("");

        ApiException ex = assertThrows(ApiException.class, () ->
                userApiManager.createUser(adminUser, userRequest)
        );

        assertThat(ex.getStatusCode()).isEqualTo(400);
    }

    @Test
    @AllureId("53614")
    @DisplayName("Получение несуществующего пользователя")
    @Description("Проверка получения пользователя по несуществующему ID")
    void getNonExistentUserTest() {
        String id = gtd.generateRowId();
        ApiException ex = assertThrows(ApiException.class, () ->
                userApiManager.getUserError(adminUser, id)
        );
        assertThat(ex.getStatusCode()).isEqualTo(400);
        assertThat(ex.getErrorModel().getDetail()).isEqualTo("Users module with id " + id + " is not found");
    }

    @Test
    @AllureId("53615")
    @DisplayName("Получение пользователя по невалидному id")
    @Description("Проверка получения пользователя по несуществующему ID")
    void getInvalidUserTest() {
        ApiException ex = assertThrows(ApiException.class, () ->
                userApiManager.getUserError(adminUser, "non_existent_id")
        );
        assertThat(ex.getStatusCode()).isEqualTo(400);
        assertThat(ex.getErrorModel().getDetail()).isEqualTo("The option \"id\" with value \"non_existent_id\" is invalid.");
    }
} 