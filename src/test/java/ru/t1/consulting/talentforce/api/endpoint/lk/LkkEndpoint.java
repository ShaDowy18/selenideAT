package ru.t1.consulting.talentforce.api.endpoint.lk;


import com.fasterxml.jackson.databind.ObjectMapper;
import io.restassured.RestAssured;
import io.restassured.response.ExtractableResponse;
import io.restassured.response.Response;
import lombok.SneakyThrows;
import ru.t1.consulting.talentforce.TFProject;
import ru.t1.consulting.talentforce.api.Service;
import ru.t1.consulting.talentforce.api.dto.lkk.AnswerDto;
import ru.t1.consulting.talentforce.api.dto.lkk.UploadFileDto;
import ru.t1.consulting.talentforce.api.endpoint.Path;
import ru.t1.consulting.talentforce.api.endpoint.URI;
import ru.t1.consulting.talentforce.api.service.user.UserAuthService;
import ru.t1.consulting.talentforce.config.TestConfig;
import ru.t1.consulting.talentforce.db.model.UserModel;

import java.io.File;
import java.util.List;
import java.util.UUID;

import static io.restassured.RestAssured.given;
import static io.restassured.config.DecoderConfig.decoderConfig;
import static io.restassured.config.EncoderConfig.encoderConfig;


@URI("/proxy.php")
public class LkkEndpoint extends Path implements TFProject {

    public LkkEndpoint() {
        super("/proxy.php");
    }

    public ExtractableResponse<Response> auth(UserModel user) {
        return Service.reqLogin(TestConfig.config.urlLkk())
                .baseUri(TestConfig.config.urlLkk())
                .formParam("className", "login")
                .formParam("login", user.getUser_name())
                .formParam("pass", user.getPassword())
                .formParam("checkbox", 1)
                .log()
                .all()
                .post(PATH)
                .then()
                .extract();
    }

    @SneakyThrows
    public void inputQuestionnairePages(int pageNum, UUID pageId, UserModel user, List<AnswerDto> answerDto) {
        RestAssured.config = RestAssured.config()
                .encoderConfig(encoderConfig().defaultContentCharset("UTF-8"))
                .decoderConfig(decoderConfig().defaultContentCharset("UTF-8"));
        given().config(RestAssured.config)
                .baseUri(TestConfig.config.urlLkk())
                .formParam("className", "questionnaire")
                .formParam("action", "save")
                .formParam("page_num", pageNum)
                .formParam("page_id", pageId)
                .formParam("session_id", new UserAuthService().getLkkSessionId(user))
                .formParam("questions", new ObjectMapper().writeValueAsString(answerDto))
                .contentType("application/x-www-form-urlencoded")
                .cookies(new UserAuthService().getLkkCookie(user))
                .log()
                .all()
                .post(PATH)
                .prettyPeek()
                .then()
                .statusCode(200);
    }

    @SneakyThrows
    public void inputQuestionnaireLastPage(int pageNum, UUID pageId, UserModel user, List<UploadFileDto> answerDto) {
        RestAssured.config = RestAssured.config()
                .encoderConfig(encoderConfig().defaultContentCharset("UTF-8"))
                .decoderConfig(decoderConfig().defaultContentCharset("UTF-8"));
        given().config(RestAssured.config)
                .baseUri(TestConfig.config.urlLkk())
                .formParam("className", "questionnaire")
                .formParam("action", "save")
                .formParam("page_num", pageNum)
                .formParam("page_id", pageId)
                .formParam("session_id", new UserAuthService().getLkkSessionId(user))
                .formParam("questions", new ObjectMapper().writeValueAsString(answerDto))
                .formParam("final_page", "true")
                .contentType("application/x-www-form-urlencoded")
                .cookies(new UserAuthService().getLkkCookie(user))
                .log()
                .all()
                .post(PATH)
                //  .prettyPeek()
                .then()
                .statusCode(200);
    }

    public List<String> saveFiles(UserModel user, List<String> filePath) {
        return given().config(RestAssured.config)
                .baseUri(TestConfig.config.urlLkk())
                .formParam("className", "questionnaire")
                .formParam("action", "save_files")
                .formParam("page_id", "adcb2e12-4a02-47ff-23c7-60f93263984e")
                .formParam("session_id", new UserAuthService().getLkkSessionId(user))
                .formParam("question_id", "3c156877-c8ea-0ec6-65ee-60f933946efa")
                .multiPart("questionnaire_files[]", new File(filePath.get(0)), "text/html")
                .multiPart("questionnaire_files[]", new File(filePath.get(1)), "text/html")
                .contentType("multipart/form-data")
                .cookies(new UserAuthService().getLkkCookie(user))
                .log()
                .all()
                .post(PATH)
                .prettyPeek()
                .then()
                .statusCode(200)
                .extract()
                .body()
                .jsonPath()
                .getList("data.doc_id");
    }
}
