package ru.t1.consulting.talentforce.api.endpoint.standart;

import io.restassured.response.ExtractableResponse;
import io.restassured.response.Response;
import org.jetbrains.annotations.NotNull;
import ru.t1.consulting.talentforce.api.endpoint.Path;
import ru.t1.consulting.talentforce.api.endpoint.URI;
import ru.t1.consulting.talentforce.api.schema.ErrorModel;
import ru.t1.consulting.talentforce.api.schema.data.DataItem;
import ru.t1.consulting.talentforce.api.service.user.UserAuthService;
import ru.t1.consulting.talentforce.db.model.UserModel;
import ru.t1.consulting.talentforce.utils.extentions.ApiException;

import java.util.List;
import java.util.Map;

import static io.restassured.RestAssured.given;

@SuppressWarnings("unchecked")
@URI("/Api/V8/module/{moduleName}/{id}")
public class ApiV8ModuleNameId extends Path {

    public ApiV8ModuleNameId(Path.Modules moduleName) {
        super("/Api/V8/module/" + moduleName + "/{id}");
    }

    public ApiV8ModuleNameId(String endpoint) {
        super(endpoint + "/{id}");
    }

    public <T> DataItem<T> getItem(@NotNull UserModel user, Class<T> moduleType, String id) {
        Response response = given()
                .header(new UserAuthService().getApiSessionCookie(user))
                .log().all()
                .get(PATH, id)
                .prettyPeek();

        int statusCode = response.getStatusCode();
        if (statusCode == 200) {
            return DataItem.<T>builder()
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
                throw new ApiException(statusCode, new ErrorModel("Unknown error"));
            }
            throw new ApiException(statusCode, error);
        }
    }

    public Response getRawItem(@NotNull UserModel user, String id) {
        Response response = given()
                .header(new UserAuthService().getApiSessionCookie(user))
                .log().all()
                .get(PATH, id)
                .prettyPeek();

        int statusCode = response.getStatusCode();
        if (statusCode == 200) {
            return response;
        } else {
            ErrorModel error = null;
            try {
                error = response.jsonPath().getObject("errors", ErrorModel.class);
            } catch (Exception ignored) {
            }
            if (error == null) {
                throw new ApiException(statusCode, new ErrorModel("Unknown error"));
            }
            throw new ApiException(statusCode, error);
        }
    }


    @SuppressWarnings("unchecked")
    public <T> DataItem<T> getItem(@NotNull UserModel user, Class<T> moduleType, String id, Map<String, Object> queryParams) {
        Response response = given()
                .header(new UserAuthService().getApiSessionCookie(user))
                .queryParams(queryParams)
                .log().all()
                .get(PATH, id)
                .prettyPeek();

        int statusCode = response.getStatusCode();
        if (statusCode == 200) {
            return (DataItem<T>) DataItem.builder()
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
                throw new ApiException(statusCode, new ErrorModel("Unknown error"));
            }
            throw new ApiException(statusCode, error);
        }
    }

    /**
     * Получение списка элементов.
     * При ошибке выбрасывает ApiException с деталями.
     */
    public <T> List<T> getItems(UserModel user, String id, Class<T> responseType) {
        Response response = given()
                .header(new UserAuthService().getApiSessionCookie(user))
                .log().all()
                .get(PATH, id)
                .prettyPeek();

        int statusCode = response.getStatusCode();
        if (statusCode == 200) {
            ExtractableResponse<Response> extract = response.then().extract();
            return extract.jsonPath().getList("data", responseType);
        } else {
            ErrorModel error = null;
            try {
                error = response.jsonPath().getObject("errors", ErrorModel.class);
            } catch (Exception ignored) {
            }
            if (error == null) {
                throw new ApiException(statusCode, new ErrorModel("Unknown error"));
            }
            throw new ApiException(statusCode, error);
        }
    }


    public void deleteItem(@NotNull UserModel user, String id) {
        Response response = given()
                .header(new UserAuthService().getApiSessionCookie(user))
                .log().all()
                .delete(PATH, id)
                .prettyPeek();

        int statusCode = response.getStatusCode();
        if (!(statusCode == 200 || statusCode == 204)) {
            ErrorModel error = null;
            try {
                error = response.jsonPath().getObject("errors", ErrorModel.class);
            } catch (Exception ignored) {
            }
            if (error == null) {
                throw new ApiException(statusCode, new ErrorModel("Unknown error"));
            }
            throw new ApiException(statusCode, error);
        }
    }

}
