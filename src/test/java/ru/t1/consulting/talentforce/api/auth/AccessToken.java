package ru.t1.consulting.talentforce.api.auth;

import io.qameta.allure.Step;
import io.restassured.response.Response;
import ru.t1.consulting.talentforce.api.schema.token.TokenRequestModel;
import ru.t1.consulting.talentforce.api.schema.token.TokenResponseModel;
import ru.t1.consulting.talentforce.config.TestConfig;
import ru.t1.consulting.talentforce.db.model.UserModel;

import static io.restassured.RestAssured.given;
import static ru.t1.consulting.talentforce.TFProject.userManager;

public class AccessToken {
    public static final String PATH = "/Api/access_token";

    public AccessToken() {
    }

    @Step("Получить токен авторизации")
    public TokenResponseModel getToken(UserModel user) {
        if (user.getClientId() == null)
            userManager.createOAuthClient(user);
        TokenRequestModel body = TokenRequestModel.builder()
                .clientId(user.getClientId())
                .clientSecret(user.getSecret())
                .grantType(TestConfig.config.apiGrantType())
                .username(user.getUser_name())
                .password(user.getPassword())
                .build();
        Response response = given()
                .body(body)
                .post(PATH);
        return response.then()
                .log()
                .ifValidationFails()
                .statusCode(200)
                .extract()
                .as(TokenResponseModel.class);
    }

    @Step("Получить некорректный токен авторизации")
    public Response getTokenError(UserModel user) {
        TokenRequestModel body = TokenRequestModel.builder()
                .clientId(TestConfig.config.apiClientId())
                .clientSecret(TestConfig.config.apiClientSecret())
                .grantType(TestConfig.config.apiGrantType())
                .username(user.getUser_name())
                .password(user.getPassword())
                .build();
        Response response = given()
                .body(body)
                .post(PATH);
        return response.then()
                .log()
                .all()
                .statusCode(500)
                .extract().response();
    }
}
