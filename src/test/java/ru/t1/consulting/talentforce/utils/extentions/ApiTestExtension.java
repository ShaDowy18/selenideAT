package ru.t1.consulting.talentforce.utils.extentions;

import io.qameta.allure.restassured.AllureRestAssured;
import io.restassured.RestAssured;
import io.restassured.builder.RequestSpecBuilder;
import io.restassured.config.EncoderConfig;
import io.restassured.config.ObjectMapperConfig;
import io.restassured.http.ContentType;
import io.restassured.mapper.ObjectMapperType;
import io.restassured.response.Response;
import org.junit.jupiter.api.extension.AfterAllCallback;
import org.junit.jupiter.api.extension.BeforeAllCallback;
import org.junit.jupiter.api.extension.ExtensionContext;
import ru.t1.consulting.talentforce.TFProject;
import ru.t1.consulting.talentforce.config.TestConfig;

import java.nio.charset.StandardCharsets;
import java.util.logging.Level;
import java.util.logging.Logger;

import static org.junit.jupiter.api.extension.ExtensionContext.Namespace.GLOBAL;

public class ApiTestExtension implements BeforeAllCallback, AfterAllCallback, TFProject {

    public static String nameRoleAutoRecruiter = "AT_Recruiter";
    public static String idRoleAutoRecruiter;
//    public static UserModel adminAT;
    private static boolean started = false;
    Logger logger = Logger.getLogger("Errors logger");

    @Override
    public void beforeAll(ExtensionContext extensionContext) {
        synchronized (ApiTestExtension.class) {
            if (!started) {
                started = true;
                RestAssured.baseURI = TestConfig.config.apiBaseUri();
                RestAssured.enableLoggingOfRequestAndResponseIfValidationFails();
                RestAssured.useRelaxedHTTPSValidation();
                if (TestConfig.config.selenoidUrl() != null) {
                    RestAssured.filters(new AllureRestAssured());
                } else {
                    RestAssured.filters((request, response, ctx) -> {
                        Response resp = ctx.next(request, response);
                        if (resp.statusCode() >= 400) {
                            logger.log(Level.INFO, request.getMethod() + " " + request.getURI() + " => "
                                    + response.getStatusCode() + " " + response.getStatusLine());
                        }
                        return resp;
                    });
                }
                RestAssured.config = RestAssured.config()
                        .objectMapperConfig(new ObjectMapperConfig(ObjectMapperType.JACKSON_2))
                        .encoderConfig(
                                EncoderConfig.encoderConfig().encodeContentTypeAs("multipart/form-data", ContentType.MULTIPART)
                                        .and()
                                        .defaultContentCharset(StandardCharsets.UTF_8));
                RestAssured.requestSpecification = new RequestSpecBuilder()
                        .setBaseUri(RestAssured.baseURI)
                        .setContentType(ContentType.JSON)
                        .build();
                extensionContext.getRoot().getStore(GLOBAL).put("beforehookApi", this);

//                String roleId = sql.getIDUserRole(nameRoleAutoRecruiter);
//                idRoleAutoRecruiter = roleId == null ? userManager.createRole(nameRoleAutoRecruiter) : roleId;
//                adminAT = userManager.createAdmin();
//                new Role(adminAT).commonRole(idRoleAutoRecruiter);
//                new Recovery(adminAT).clearRedisCache();
            }
        }
    }

    @Override
    public void afterAll(ExtensionContext extensionContext) {
//        userManager.deleteUser(adminAT);
        userManager.deleteOAuthClients();
    }
}
