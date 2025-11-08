package ru.t1.consulting.talentforce.api.endpoint.standart;

import io.restassured.response.ExtractableResponse;
import io.restassured.response.Response;
import ru.t1.consulting.talentforce.api.endpoint.Path;
import ru.t1.consulting.talentforce.api.endpoint.URI;
import ru.t1.consulting.talentforce.api.schema.data.DataItem;
import ru.t1.consulting.talentforce.api.service.user.UserAuthService;
import ru.t1.consulting.talentforce.db.model.UserModel;

import static io.restassured.RestAssured.given;

@URI("/Api/V8/module/{moduleName}/{id}/relationships/{relationship}")
public class ApiV8ModuleNameIdRelationshipsName extends Path {
    public ApiV8ModuleNameIdRelationshipsName(Modules moduleName) {
        super("/Api/V8/module/" + moduleName + "/{id}/relationships/{relationship}");
    }

    @SuppressWarnings("unchecked")
    public <T> DataItem<T> getItem(UserModel user, Class<T> moduleType, String id, String relationship) {
        ExtractableResponse<Response> extract = given()
                .header(new UserAuthService().getApiSessionCookie(user))
                .log()
                .all()
                .get(PATH, id, relationship)
                .prettyPeek()
                .then()
                .statusCode(200)
                .extract();
        return (DataItem<T>) DataItem.builder()
                .attributes(extract.jsonPath().getObject("data.attributes", moduleType))
                .id(extract.jsonPath().getObject("data.id", String.class))
                .build();
    }
}
