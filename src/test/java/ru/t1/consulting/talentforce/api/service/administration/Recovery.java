package ru.t1.consulting.talentforce.api.service.administration;

import io.restassured.RestAssured;
import io.restassured.http.Cookies;
import io.restassured.response.Response;
import ru.t1.consulting.talentforce.api.Service;
import ru.t1.consulting.talentforce.api.endpoint.Path;
import ru.t1.consulting.talentforce.api.service.user.UserAuthService;
import ru.t1.consulting.talentforce.db.model.UserModel;

public class Recovery extends Path {

    private final Cookies cookies;

    public Recovery(UserModel user) {
        super("/index.php");
        cookies = new UserAuthService().getAuthCookie(user);
    }

    public void clearRedisCache() {
        Response response = Service.reqBack(cookies, RestAssured.baseURI + PATH)
                .relaxedHTTPSValidation()
                .queryParams("module", "Administration", "action", "reset_redis_cache")
                .get(PATH);
        response.then().statusCode(200);
    }

    public void quickRecovery() {
        Response response = Service.reqBack(cookies, RestAssured.baseURI + PATH)
                .relaxedHTTPSValidation()
                .queryParams("module", "Administration", "action", "repair")
                .get(PATH);
        response.then().statusCode(200);
    }
}
