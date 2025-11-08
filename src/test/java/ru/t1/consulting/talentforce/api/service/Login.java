package ru.t1.consulting.talentforce.api.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import io.qameta.allure.Step;
import io.restassured.response.ExtractableResponse;
import io.restassured.response.Response;
import org.jetbrains.annotations.NotNull;
import ru.t1.consulting.talentforce.api.Service;
import ru.t1.consulting.talentforce.api.endpoint.Path;
import ru.t1.consulting.talentforce.api.schema.login.request.LoginRequestModel;
import ru.t1.consulting.talentforce.config.TestConfig;
import ru.t1.consulting.talentforce.db.model.UserModel;

import java.util.HashMap;

public class Login extends Path {
    public Login() {
        super("/login");
    }

    @Step("Авторизация пользователем {user.user_name}")
    public ExtractableResponse<Response> auth(@NotNull UserModel user) {

        return Service.reqLogin(TestConfig.config.url() + PATH)
                .baseUri(TestConfig.config.urlProxy())
                .formParam("module", "Users")
                .formParam("action", "Authenticate")
                .formParam("user_name", user.getUser_name())
                .formParam("username_password", user.getPassword())
                .formParam("force", "true")
                .formParam("code", "undefined")
                .post()
                .then()
                .log()
                .all()
                .statusCode(200)
                .extract();
    }

    @Step("Авторизация пользователем {user.user_name}")
    public ExtractableResponse<Response> authBack(@NotNull UserModel user) {
        return Service.reqLogin(TestConfig.config.url() + PATH)
                .baseUri(TestConfig.config.urlBack() + "/index.php")
                .formParam("module", "Users")
                .formParam("action", "Authenticate")
                .formParam("user_name", user.getUser_name())
                .formParam("username_password", user.getPassword())
                .formParam("force", "true")
                .formParam("code", "undefined")
                .post()
                .then()
                .extract();
    }

    @Step("login")
    public Response login(UserModel user) {
        LoginRequestModel body = LoginRequestModel.builder()
                .userName(user.getUser_name())
                .usernamePassword(user.getPassword())
                .build();

        @SuppressWarnings("unchecked")
        HashMap<String, ?> formParams = new ObjectMapper().convertValue(body, HashMap.class);

        Response response = Service.reqLogin(TestConfig.config.url() + PATH)
                .baseUri(TestConfig.config.urlProxy())
                .params(formParams)
                .log()
                .all()
                .post();

        response.then()
                .statusCode(200);

        return response;
    }
}
