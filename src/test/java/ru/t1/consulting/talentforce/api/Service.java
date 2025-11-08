package ru.t1.consulting.talentforce.api;

import io.restassured.http.ContentType;
import io.restassured.http.Cookies;
import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;
import lombok.SneakyThrows;
import ru.t1.consulting.talentforce.api.schema.ErrorModel;
import ru.t1.consulting.talentforce.api.schema.data.DataItem;
import ru.t1.consulting.talentforce.api.service.user.UserAuthService;
import ru.t1.consulting.talentforce.config.TestConfig;
import ru.t1.consulting.talentforce.db.model.UserModel;
import ru.t1.consulting.talentforce.utils.extentions.ApiException;

import java.io.File;
import java.util.Map;

import static io.restassured.RestAssured.given;

public class Service {

    /**
     * Создание заголовков для работы с ролями
     *
     * @param refer URL исходной страницы, с которой был осуществлён переход на текущую страницу
     */
    @SneakyThrows
    public static RequestSpecification reqLogin(String refer) {
        return given()
                .contentType(ContentType.URLENC)
                .header("Referer", refer)
                .relaxedHTTPSValidation();
    }

    /**
     * Создание заголовков для работы с сервисом, с помощью куки
     *
     * @param refer URL исходной страницы, с которой был осуществлён переход на текущую страницу
     */
    public static RequestSpecification reqBack(Cookies cookies, String refer) {
        return given()
                .baseUri(TestConfig.config.urlBack() + "/index.php")
                .cookies(cookies)
                .contentType(ContentType.URLENC)
                .header("Referer", refer);
    }

    /**
     * Создание заголовков для работы с сервисом, с помощью куки
     *
     * @param refer URL исходной страницы, с которой был осуществлён переход на текущую страницу
     */
    public static RequestSpecification reqProxy(Cookies cookies, String refer) {
        return given()
                .baseUri(TestConfig.config.urlProxy())
                .cookies(cookies)
                .contentType(ContentType.URLENC)
                .header("Referer", refer);
    }


    /**
     * Создание заголовков для работы с сервисом, с помощью куки
     *
     */
    public static RequestSpecification reqProxy(Cookies cookies) {
        return given()
                .cookies(cookies)
                .contentType(ContentType.URLENC);
    }

    /**
     * Универсальный метод отправки HTTP-запроса с обработкой ответа и ошибок.
     *
     * @param user           пользователь для авторизации
     * @param path           эндпоинт
     * @param httpMethod     HTTP-метод: GET, POST, PATCH, PUT, DELETE
     * @param body           тело запроса (может быть null для GET/DELETE)
     * @param expectedStatus ожидаемый HTTP статус успешного ответа
     * @param <T>            тип возвращаемого объекта
     * @param <R>            тип тела запроса
     * @return десериализованный объект ответа
     * @throws ApiException при ошибочном статусе ответа
     */
    public <T, R> DataItem<T> sendApiRequest(
            UserModel user,
            String path,
            String httpMethod,
            R body,
            int expectedStatus
    ) {
        RequestSpecification req = given()
                .header(new UserAuthService().getApiSessionCookie(user))
                .log().all();

        if (body != null) {
            req.body(body);
        }

        Response response = switch (httpMethod.toUpperCase()) {
            case "POST" -> req.post(path);
            case "PATCH" -> req.patch(path);
            case "PUT" -> req.put(path);
            case "DELETE" -> req.delete(path);
            case "GET" -> req.get(path);
            default -> throw new IllegalArgumentException("Unknown HTTP method: " + httpMethod);
        };

        response.prettyPeek();

        int statusCode = response.getStatusCode();
        if (statusCode == expectedStatus) {
            return DataItem.<T>builder()
                    .message(response.jsonPath().getString("meta.message"))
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

    public <T> DataItem<T> sendApiRequest(
            UserModel user,
            String path,
            String httpMethod,
            Object body,                       // тело запроса или null
            Map<String, String> formParams,   // form параметры для multipart или null
            String fileParameterName, File file,                        // файл для отправки или null
            int expectedStatus
    ) {
        RequestSpecification req = given()
                .header(new UserAuthService().getApiSessionCookie(user))
                .log().all()
                .contentType(ContentType.MULTIPART);

        if (formParams != null && !formParams.isEmpty()) {
            // Добавляем form параметры как multipart
            for (Map.Entry<String, String> entry : formParams.entrySet()) {
                req = req.formParam(entry.getKey(), entry.getValue());
            }
        }

        if (file != null) {
            req = req.multiPart(fileParameterName, file);
        }

        if (body != null && (formParams == null || formParams.isEmpty())) {
            // Если нет formParams, отправляем тело как JSON
            req = req.body(body);
        }

        Response response = switch (httpMethod.toUpperCase()) {
            case "POST" -> req.post(path);
            case "PATCH" -> req.patch(path);
            case "PUT" -> req.put(path);
            case "DELETE" -> req.delete(path);
            case "GET" -> req.get(path);
            default -> throw new IllegalArgumentException("Unknown HTTP method: " + httpMethod);
        };

        response.prettyPeek();

        int statusCode = response.getStatusCode();
        if (statusCode == expectedStatus) {
            return DataItem.<T>builder()
                    .message(response.jsonPath().getString("meta.message"))
                    .mapInData(response.jsonPath().get("data"))
                    .build();
        } else {
            ErrorModel error = null;
            try {
                error = response.jsonPath().getObject("errors", ErrorModel.class);
            } catch (Exception ignored) {
            }
            if (error == null) error = new ErrorModel("Unknown error");
            throw new ApiException(statusCode, error);
        }
    }


}
