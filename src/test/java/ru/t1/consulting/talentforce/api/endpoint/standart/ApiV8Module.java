package ru.t1.consulting.talentforce.api.endpoint.standart;

import io.restassured.response.Response;
import ru.t1.consulting.talentforce.api.endpoint.Path;
import ru.t1.consulting.talentforce.api.endpoint.URI;
import ru.t1.consulting.talentforce.api.schema.ErrorModel;
import ru.t1.consulting.talentforce.api.schema.data.CreateRequest;
import ru.t1.consulting.talentforce.api.schema.data.DataItem;
import ru.t1.consulting.talentforce.api.service.user.UserAuthService;
import ru.t1.consulting.talentforce.db.model.UserModel;
import ru.t1.consulting.talentforce.utils.extentions.ApiException;

import static io.restassured.RestAssured.given;

@URI("/Api/V8/module")
public class ApiV8Module extends Path {

    public ApiV8Module() {
        super("/Api/V8/module");
    }

    public <T> DataItem<T> createItem(UserModel user, Class<T> moduleType, @SuppressWarnings("rawtypes") CreateRequest createRequest) {
        Response response = given()
                .header(new UserAuthService().getApiSessionCookie(user))
                .body(createRequest)
                .log().all()
                .post(PATH)
                .prettyPeek();

        int statusCode = response.getStatusCode();
        if (statusCode == 201) {
            return DataItem.<T>builder()
                    .type(createRequest.getData().getType())
                    .attributes(response.jsonPath().getObject("data.attributes", moduleType))
                    .id(response.jsonPath().getObject("data.id", String.class))
                    .build();
        } else {
            ErrorModel error = null;
            try {
                error = response.jsonPath().getObject("errors", ErrorModel.class);
            } catch (Exception ignored) {
            }
            if (error == null) {
                error = new ErrorModel("Unknown error");
            }
            throw new ApiException(statusCode, error);
        }
    }


    public <T> DataItem<T> updateItem(UserModel user, Class<T> moduleType, @SuppressWarnings("rawtypes") CreateRequest createRequest) {
        Response response = given()
                .header(new UserAuthService().getApiSessionCookie(user))
                .body(createRequest)
                .log().all()
                .patch(PATH)
                .prettyPeek();

        int statusCode = response.getStatusCode();
        if (statusCode == 201) {
            return DataItem.<T>builder()
                    .type(createRequest.getData().getType())
                    .attributes(response.jsonPath().getObject("data.attributes", moduleType))
                    .build();
        } else {
            ErrorModel error = null;
            try {
                error = response.jsonPath().getObject("errors", ErrorModel.class);
            } catch (Exception ignored) {
            }
            if (error == null) {
                error = new ErrorModel("Unknown error");
            }
            throw new ApiException(statusCode, error);
        }
    }

}
