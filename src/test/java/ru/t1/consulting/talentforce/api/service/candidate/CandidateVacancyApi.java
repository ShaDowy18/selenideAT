package ru.t1.consulting.talentforce.api.service.candidate;

import io.qameta.allure.Step;
import io.restassured.http.Cookies;
import io.restassured.response.Response;
import lombok.NoArgsConstructor;
import org.apache.poi.ss.formula.functions.T;
import org.hamcrest.Matchers;
import ru.t1.consulting.talentforce.api.Service;
import ru.t1.consulting.talentforce.api.schema.candidate.AttachingToVacancyReqModel;
import ru.t1.consulting.talentforce.api.schema.candidate.ChangeStageReqModel;
import ru.t1.consulting.talentforce.api.schema.candidate.ChangeStatusReqModel;
import ru.t1.consulting.talentforce.api.schema.data.DataItem;
import ru.t1.consulting.talentforce.api.service.user.UserAuthService;
import ru.t1.consulting.talentforce.config.TestConfig;
import ru.t1.consulting.talentforce.db.model.UserModel;

@NoArgsConstructor(force = true)
public class CandidateVacancyApi {
    private final Cookies cookies;

    public CandidateVacancyApi(UserModel user) {
        cookies = new UserAuthService().getAuthCookie(user);
    }

    @Step("Прикрепление кандидата к вакансии")
    public void addCandidateToVacancy(String idCandidate, String idVacancy) {
        Response response = Service.reqProxy(cookies, TestConfig.config.url() + "/candidates/AttachmentPage/" + idCandidate)
//        Response response = Service.reqProxy(cookie)
                .relaxedHTTPSValidation()
                .formParam("module", "HRPAC_CANDIDATES")
                .formParam("action", "addToVacancy")
                .formParam("record", idCandidate)
                .formParam("to_pdf", true)
                .formParam("vacancy_ids[]", idVacancy)
                .log()
                .all()
                .post();
        response
                .then()
                .statusCode(200).assertThat()
                .body(Matchers.containsString("\"result\":true"));
    }

    @Step("Прикрепление кандидата к вакансии")
    public DataItem<T> addCandidateToVacancy(UserModel user, String candidateId, String vacancyId) {
        return new Service().sendApiRequest(
                user,
                "/Api/V8/addCandidateToVacancy",
                "POST",
                AttachingToVacancyReqModel.builder()
                        .candidateId(candidateId)
                        .vacancyId(vacancyId)
                        .build(),
                200
        );
    }

    @Step("Открепление кандидата от вакансии")
    public DataItem<T> detachFromVacancy(UserModel user, String candidateId, String vacancyId) {
        return new Service().sendApiRequest(
                user,
                "/Api/V8/detachCandidateFromVacancy",
                "POST",
                AttachingToVacancyReqModel.builder()
                        .candidateId(candidateId)
                        .vacancyId(vacancyId)
                        .build(),
                200
        );
    }

    @Step("Смена этапа у кандидата {candidateId} на вакансии {vacancyId}")
    public DataItem<T> changeStage(UserModel user, String candidateId, String vacancyId, String stageId) {
        return new Service().sendApiRequest(
                user,
                "/Api/V8/changeSelectionStage",
                "PATCH",
                DataItem.builder().data(
                        ChangeStageReqModel.builder()
                                .candidateId(candidateId)
                                .vacancyId(vacancyId)
                                .hrpacSelectionStageId(stageId)
                                .build()
                ).build(),
                200
        );
    }

    @Step("Смена статуса этапа у кандидата {candidateId} на вакансии {vacancyId}")
    public DataItem<T> changeStatus(UserModel user, String candidateId, String vacancyId,
                                    String stageId, String statusId) {
        return new Service().sendApiRequest(
                user,
                "/Api/V8/changeStageStatus",
                "PATCH",
                DataItem.builder().data(
                        ChangeStatusReqModel.builder()
                                .candidateId(candidateId)
                                .vacancyId(vacancyId)
                                .hrpacSelectionStageId(stageId)
                                .statusId(statusId)
                                .build()
                ).build(),
                200
        );
    }
}
