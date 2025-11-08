package ru.t1.consulting.talentforce.api.service.candidate;

import io.qameta.allure.Step;
import io.restassured.RestAssured;
import io.restassured.http.Cookies;
import io.restassured.response.Response;
import ru.t1.consulting.talentforce.api.Service;
import ru.t1.consulting.talentforce.api.endpoint.Path;
import ru.t1.consulting.talentforce.api.endpoint.standart.ApiV8Module;
import ru.t1.consulting.talentforce.api.endpoint.standart.ApiV8ModuleNameId;
import ru.t1.consulting.talentforce.api.schema.candidate.CandidateAttributesReqModel;
import ru.t1.consulting.talentforce.api.schema.candidate.DuplicatesModel;
import ru.t1.consulting.talentforce.api.schema.candidate.response.CandidateAttributesRespModel;
import ru.t1.consulting.talentforce.api.schema.data.CreateRequest;
import ru.t1.consulting.talentforce.api.schema.data.DataItem;
import ru.t1.consulting.talentforce.db.model.CandidateModel;
import ru.t1.consulting.talentforce.db.model.UserModel;

import java.util.List;

import static ru.t1.consulting.talentforce.api.endpoint.Path.Modules.HRPAC_CANDIDATES;


public class CandidateApiManager extends Path {
    private final Cookies cookies;
    private final Modules module = HRPAC_CANDIDATES;

    public CandidateApiManager() {
        super("/index.php");
        cookies = null;
    }

    @Step("Создание кандидата")
    public DataItem<CandidateAttributesRespModel> createCandidate(UserModel user, CandidateModel candidate) {
        return new ApiV8Module().createItem(user, CandidateAttributesRespModel.class,
                CreateRequest.builder()
                        .data(DataItem.builder()
                                .type(module)
                                .attributes(CandidateRequestBuilder.createFullCandidateRequest(candidate)).build())
                        .build());

    }

    @Step("Обновление полей кандидата {candidateId}")
    public DataItem<CandidateAttributesRespModel> updateCandidate(UserModel user, CandidateAttributesReqModel request, String candidateId) {
        return new ApiV8Module().updateItem(user, CandidateAttributesRespModel.class,
                CreateRequest.builder()
                        .data(DataItem.builder()
                                .type(module)
                                .id(candidateId)
                                .attributes(request).build())
                        .build());
    }

    @Step("Получение кандидата с ID = {candidateId}")
    public DataItem<CandidateAttributesRespModel> getCandidate(UserModel user, String candidateId) {
        return new ApiV8ModuleNameId(module).getItem(user, CandidateAttributesRespModel.class, candidateId);
    }

    @Step("Удаление кандидата с ID = {candidateId}")
    public void deleteCandidate(UserModel user, String candidateId) {
        new ApiV8ModuleNameId(module).deleteItem(user, candidateId);
    }

    @Step("Удалить кандидата {candidate.id}")
    public void deleteCandidate(CandidateModel candidate) {
        Response response = Service.reqProxy(cookies, RestAssured.baseURI + PATH)
                .relaxedHTTPSValidation()
                .queryParam("module", "HRPAC_CANDIDATES")
                .queryParam("action", "delete_json")
                .queryParam("record", candidate.getId())
                .queryParam("to_pdf", "true")
                .queryParam("jsqon_return", 1)
                .get(PATH);
        response.then().statusCode(200);
    }

    /**
     * @param user        - пользователь для авторизации
     * @param id          - ID кандидата/отклика
     * @param isCandidate - флаг - поиск идет по кандидатам или по откликам
     * @return - список ID дублей кандидата
     */
    @Step("Поиск дублей у кандидата {id}")
    public List<DuplicatesModel> getDuplicates(UserModel user, String id, Boolean isCandidate) {
        PATH = isCandidate ? "/Api/V8/getCandidateDuplicates" : "/Api/V8/getRespondDuplicates";
        return new ApiV8ModuleNameId(PATH).getItems(user, id, DuplicatesModel.class);
    }
}
