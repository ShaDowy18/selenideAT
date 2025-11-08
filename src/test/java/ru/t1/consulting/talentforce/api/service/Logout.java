package ru.t1.consulting.talentforce.api.service;

import io.qameta.allure.Step;
import io.restassured.RestAssured;
import io.restassured.http.Cookies;
import ru.t1.consulting.talentforce.TFProject;
import ru.t1.consulting.talentforce.api.Service;
import ru.t1.consulting.talentforce.api.endpoint.Path;
import ru.t1.consulting.talentforce.api.service.user.UserAuthService;
import ru.t1.consulting.talentforce.config.TestConfig;
import ru.t1.consulting.talentforce.db.model.UserModel;

public class Logout extends Path implements TFProject {
    private final Cookies cookies;
    private final UserModel user;

    public Logout(UserModel user) {
        super("/index.php");
        this.user = user;
        this.cookies = new UserAuthService().getAuthCookie(user);
    }

    @Step("Logout")
    public void logout() {
        Service.reqLogin(RestAssured.baseURI + PATH)
                .baseUri(TestConfig.config.urlProxy())
                .queryParam("module", "Users")
                .queryParam("action", "Logout")
                .cookies(cookies)
                .post(PATH);
        new UserAuthService().clearCookie(user);
    }
}
