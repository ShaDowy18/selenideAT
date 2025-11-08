package ru.t1.consulting.talentforce.tests.api;

import io.qameta.allure.AllureId;
import io.qameta.allure.Description;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import ru.t1.consulting.talentforce.api.auth.AccessToken;
import ru.t1.consulting.talentforce.api.schema.token.TokenResponseModel;
import ru.t1.consulting.talentforce.api.service.user.UserApiManager;
import ru.t1.consulting.talentforce.db.model.UserModel;
import ru.t1.consulting.talentforce.utils.annotation.Api;

import static org.assertj.core.api.Assertions.assertThat;
import static ru.t1.consulting.talentforce.TFProject.userManager;

@Api
@Epic("Авторизация")
@Feature("Авторизация в системе")
@DisplayName("Проверка авторизации")
public class AuthorizationApiTest {

    private static UserApiManager userApiManager;
    private static UserModel adminUser;
    private static UserModel invalidUser;

    @BeforeAll
    static void setUp() {
        userApiManager = new UserApiManager();
        adminUser = userManager.createAdmin();
        invalidUser = userManager.createUser();
    }

    @AfterAll
    static void tearDown() {
        userApiManager.deleteUser(adminUser, invalidUser.getId());
        userApiManager.deleteUser(adminUser, adminUser.getId());
    }

    @Test
    @AllureId("53625")
    @DisplayName("Успешная авторизация с корректными данными")
    @Description("Проверка получения токена авторизации для пользователя с валидными учетными данными")
    void successfulAuthorizationTest() {
        TokenResponseModel tokenResponse = new AccessToken().getToken(adminUser);

        // Проверка корректности ответа
        assertThat(tokenResponse).isNotNull();
        assertThat(tokenResponse.getAccessToken()).isNotEmpty();
        assertThat(tokenResponse.getRefreshToken()).isNotEmpty();
        assertThat(tokenResponse.getTokenType()).isNotEmpty();
        assertThat(tokenResponse.getExpiresIn()).isGreaterThan(0);
    }

    @Test
    @AllureId("53611")
    @DisplayName("Неудачная авторизация с некорректными данными")
    @Description("Проверка отказа в авторизации для пользователя с неверным паролем")
    void failedAuthorizationTest() {
        invalidUser.setPassword("wrong_password");

        assertThat(new AccessToken().getTokenError(invalidUser).jsonPath().getString("message"))
                .isEqualTo("The password is invalid: wrong_password");
    }
} 