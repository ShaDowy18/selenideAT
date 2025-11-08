package ru.t1.consulting.talentforce.api.service.administration;

import io.qameta.allure.Step;
import io.restassured.RestAssured;
import io.restassured.http.Cookies;
import io.restassured.response.Response;
import ru.t1.consulting.talentforce.api.Service;
import ru.t1.consulting.talentforce.api.endpoint.Path;
import ru.t1.consulting.talentforce.api.service.user.UserAuthService;
import ru.t1.consulting.talentforce.config.TestConfig;
import ru.t1.consulting.talentforce.db.model.UserModel;

public class Users extends Path {

    private final Cookies cookies;

    public Users(UserModel user) {
        super("index.php");
        cookies = new UserAuthService().getAuthCookie(user);
    }

    @Step("SaveTimezone")
    public void saveTimeZone() {
        Service.reqBack(cookies, RestAssured.baseURI + PATH)
                .relaxedHTTPSValidation()
                .queryParam("module", "Users")
                .queryParam("action", "SaveTimezone")
                .queryParam("SaveTimezone", "True")
                .formParam("record", "")
                .formParam("module", "Users")
                .formParam("action", "SaveTimezone")
                .formParam("SaveTimezone", "True")
                .formParam("timezone", "Europe/Moscow")
                .formParam("button", "Сохранить")
                .log()
                .all()
                .post(PATH);
//        new Logout(cookie).logout();
    }

    @Step("SaveTimezone")
    public void saveTimeZone(UserModel user) {
        Response response = Service.reqProxy(cookies)
                .baseUri(TestConfig.config.urlProxy())
                .relaxedHTTPSValidation()
                .formParam("module", "Users")
                .formParam("action", "Save")
                .formParam("record", user.getId())
                .formParam("jsqon_return", "1")
                .formParam("export_delimiter", ",")
                .formParam("default_export_charset", "UTF-8")
                .formParam("dateformat", "d.m.Y")
                .formParam("timeformat", "H:i")
                .formParam("timezone", "Europe/Moscow")
                .formParam("use_real_names", "1")
                .log()
                .all()
                .post(PATH);
//        new Logout(cookie).logout();
    }
}
