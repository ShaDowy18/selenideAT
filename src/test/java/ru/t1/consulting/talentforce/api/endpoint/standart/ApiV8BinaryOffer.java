package ru.t1.consulting.talentforce.api.endpoint.standart;

import io.restassured.response.ExtractableResponse;
import io.restassured.response.Response;
import ru.t1.consulting.talentforce.api.endpoint.Path;
import ru.t1.consulting.talentforce.api.endpoint.URI;
import ru.t1.consulting.talentforce.api.service.user.UserAuthService;
import ru.t1.consulting.talentforce.db.model.UserModel;

import static io.restassured.RestAssured.given;

@URI("/Api/V8/binary_offer/{vacancyId}/{candidateId}")
public class ApiV8BinaryOffer extends Path {

    public ApiV8BinaryOffer() {
        super("/Api/V8/binary_offer/{vacancyId}/{candidateId}");
    }

    public String getItem(UserModel user, String vacancyId, String candidateId) {
        ExtractableResponse<Response> extract = given()
                .header(new UserAuthService().getApiSessionCookie(user))
                .log()
                .all()
                .get(PATH, vacancyId, candidateId)
                .prettyPeek()
                .then()
                .statusCode(200)
                .extract();
        return extract.asPrettyString();
    }
}
