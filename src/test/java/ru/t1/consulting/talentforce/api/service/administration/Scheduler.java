package ru.t1.consulting.talentforce.api.service.administration;

import io.qameta.allure.Step;
import io.restassured.RestAssured;
import io.restassured.http.Cookies;
import ru.t1.consulting.talentforce.api.Service;
import ru.t1.consulting.talentforce.api.endpoint.Path;
import ru.t1.consulting.talentforce.api.service.user.UserAuthService;
import ru.t1.consulting.talentforce.db.model.UserModel;

import java.util.HashMap;
import java.util.Map;

import static ru.t1.consulting.talentforce.TFProject.sql;

public class Scheduler extends Path {


    private final Cookies cookies;

    public Scheduler(UserModel user) {
        super("/index.php");
        cookies = new UserAuthService().getAuthCookie(user);
    }

    @Step("Однократный запуск задания для планировщика с id = {0}")
    public void oneTimeStartup(String recordId) {
        Map<String, String> formParams = new HashMap<>();
        formParams.put("module", "Schedulers");
        formParams.put("record", recordId);
        formParams.put("isDuplicate", "false");
        formParams.put("offset", "5");
        formParams.put("action", "Run");
        formParams.put("return_action", "");
        formParams.put("return_module", "");
        formParams.put("return_id", "");
        formParams.put("module_tab", "");
        formParams.put("sugar_body_only", "");

        Service.reqBack(cookies, RestAssured.baseURI + PATH)
                .relaxedHTTPSValidation()
                .formParams(formParams)
                .log()
                .all()
                .post(PATH).prettyPeek();
    }

    @Step("Запуск поиска дублей")
    public void searchDuplicates() {
        oneTimeStartup(sql.getSchedulerId("Разбор таблицы event_queue"));
        oneTimeStartup(sql.getSchedulerId("Заполнение таблицы hrpac_candidates_queue"));
        oneTimeStartup(sql.getSchedulerId("Автоматический поиск дублей кандидатов (новый)"));
    }
}
