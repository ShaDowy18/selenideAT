package ru.t1.consulting.talentforce.api.endpoint.standart;

import io.restassured.response.ExtractableResponse;
import io.restassured.response.Response;
import ru.t1.consulting.talentforce.api.endpoint.Path;
import ru.t1.consulting.talentforce.api.endpoint.URI;
import ru.t1.consulting.talentforce.api.schema.ErrorModel;
import ru.t1.consulting.talentforce.api.service.user.UserAuthService;
import ru.t1.consulting.talentforce.db.model.UserModel;
import ru.t1.consulting.talentforce.utils.extentions.ApiException;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static io.restassured.RestAssured.given;

@URI("/Api/V8/module/{moduleName}")
public class ApiV8ModuleModuleName extends Path {

    public ApiV8ModuleModuleName(Modules module) {
        super("/Api/V8/module/" + module);
    }

    /**
     * Получение списка элементов с параметрами запроса.
     * При ошибке выбрасывает ApiException с деталями.
     */
    public <T> Map<String, T> getItems(UserModel user, Class<T> moduleType, Map<String, Object> queryParams) {
        Response response = given()
                .header(new UserAuthService().getApiSessionCookie(user))
                .queryParams(queryParams)
                .log().all()
                .get(PATH)
                .prettyPeek();

        int statusCode = response.getStatusCode();
        if (statusCode == 200) {
            ExtractableResponse<Response> extract = response.then().extract();
            List<Object> dataList = extract.jsonPath().getList("data");
            Map<String, T> idToAttributesMap = new HashMap<>();

            for (int i = 0; i < dataList.size(); i++) {
                String id = extract.jsonPath().getString("data[" + i + "].id");
                T attributes = extract.jsonPath().getObject("data[" + i + "].attributes", moduleType);
                idToAttributesMap.put(id, attributes);
            }
            return idToAttributesMap;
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
}
