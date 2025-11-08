package ru.t1.consulting.talentforce.api.service.administration;

import io.qameta.allure.Step;
import io.restassured.RestAssured;
import io.restassured.http.Cookies;
import io.restassured.response.Response;
import ru.t1.consulting.talentforce.api.Service;
import ru.t1.consulting.talentforce.api.endpoint.Path;
import ru.t1.consulting.talentforce.api.service.user.UserAuthService;
import ru.t1.consulting.talentforce.db.model.UserModel;
import ru.t1.consulting.talentforce.testdata.SQL.SQL;

import static ru.t1.consulting.talentforce.utils.BooleanSmallintConverter.mapBooleanToSmallint;

public class Stages extends Path {

    private final Cookies cookies;

    public Stages(UserModel user) {
        super("/index.php");
        cookies = new UserAuthService().getAuthCookie(user);
    }

    @Step("Создание этапа подбора {name}")
    public void saveSelectionStage(String stageName, boolean required, SQL.RequiredPosition requiredPosition,
                                   SQL.ChecksTransferring checksTransferring, int sort, boolean massTransfer,
                                   boolean attachToVacancy, SQL.SelectionStageEvent event) {
        Response response = Service.reqBack(cookies, RestAssured.baseURI + PATH)
                .relaxedHTTPSValidation()
                .queryParam("stage_statuses_ids[]", "")
                .formParam("module", "HRPAC_SELECTION_STAGE")
                .formParam("record", "")
                .formParam("action", "Save")
                .formParam("name", stageName)
                .formParam("required_stage", required ? "required" : "not_required")
                .formParam("required_position", requiredPosition.getValue())
                .formParam("checks_transferring_to_a_stage", checksTransferring.getValue())
                .formParam("position_sort", sort)
                .formParam("available_for_mass_transfer", mapBooleanToSmallint(massTransfer))
                .formParam("allow_attach_to_vacancy", mapBooleanToSmallint(attachToVacancy))
                .formParam("show_send_questionnaire_popup", 0)
                .formParam("event_name", event.getValue())
                .formParam("selection_stage_actions[0][skip]", 1)
                .formParam("selection_stage_actions[0][actions]", "HRPAC_EVENT")
                .post(PATH);
        response.getStatusCode();
    }

    @Step("Создание этапа подбора {name}")
    public void deleteSelectionStage(String idStage) {
        Service.reqBack(cookies, RestAssured.baseURI + PATH)
                .relaxedHTTPSValidation()
                .queryParam("module", "HRPAC_SELECTION_STAGE")
                .formParam("record", idStage)
                .formParam("return_action", "ListView")
                .formParam("return_module", "HRPAC_SELECTION_STAGE")
                .formParam("return_id", "")
                .formParam("module_tab", "")
                .formParam("isDuplicate", false)
                .formParam("offset", "1")
                .formParam("action", "Delete")
                .formParam("sugar_body_only", "")
                .post(PATH);
    }
}
