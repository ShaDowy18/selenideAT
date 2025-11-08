package ru.t1.consulting.talentforce.api.service.administration;

import com.fasterxml.jackson.databind.ObjectMapper;
import io.qameta.allure.Step;
import io.restassured.RestAssured;
import io.restassured.http.Cookies;
import io.restassured.response.Response;
import ru.t1.consulting.talentforce.api.Service;
import ru.t1.consulting.talentforce.api.endpoint.Path;
import ru.t1.consulting.talentforce.api.schema.role.request.DeleteRoleRequestModel;
import ru.t1.consulting.talentforce.api.schema.role.request.EditRoleRequestModel;
import ru.t1.consulting.talentforce.api.schema.role.request.SaveRoleRequestModel;
import ru.t1.consulting.talentforce.api.service.user.UserAuthService;
import ru.t1.consulting.talentforce.config.TestConfig;
import ru.t1.consulting.talentforce.db.model.UserModel;

import java.util.HashMap;
import java.util.Map;

import static ru.t1.consulting.talentforce.api.schema.rolesPermissions.AccessToStagesPermission.*;

/**
 * Класс для создания и редактирования роли
 */

public class Role extends Path {

    private final Cookies cookies;
    private final HashMap<String, String> queryParameters = new HashMap<>();

    public Role(UserModel user) {
        super("/index.php");
        cookies = new UserAuthService().getAuthCookie(user);
    }

    /**
     * Метод для создания пустой роли через RestAssured
     *
     * @param roleName название роли
     * @return id роли
     */
    public String saveRole(String roleName) {
        SaveRoleRequestModel model = SaveRoleRequestModel.builder()
                .name(roleName)
                .description("For autotests")
                .build();

        Map<String, String> formParams = new ObjectMapper().convertValue(model, Map.class);

        Response response = Service.reqBack(cookies, TestConfig.config.urlBack() + PATH)
                .relaxedHTTPSValidation()
                .formParams(formParams)
                .post(PATH);
        String str = response.getHeader("Location");
        return str.substring(str.indexOf("record=") + 7);
    }

    /**
     * Метод для удаления роли через RestAssured
     *
     * @param roleId id роли
     */
    public void deleteRole(String roleId) {
        DeleteRoleRequestModel model = DeleteRoleRequestModel.builder()
                .record(roleId)
                .returnRecord(roleId)
                .build();

        Map<String, String> formParams = new ObjectMapper().convertValue(model, Map.class);


        Response response = Service.reqBack(cookies, TestConfig.config.urlBack() + PATH)
                .relaxedHTTPSValidation()
                .formParams(formParams)
                .formParam("button", "Удалить")
                .post(PATH);
    }

    /**
     * Метод для навешивания роли дефолтных полномочий (как у рекрутера)
     *
     * @param roleId id роли
     */
    @Step("Установить права у роли по умолчанию")
    public void commonRole(String roleId) {
        setQueryParameters(roleId);

        EditRoleRequestModel recruiter = EditRoleRequestModel.builder()
                .record(roleId)
                .returnRecord(roleId)
                .build();
        Map<String, String> formParameters = new ObjectMapper().convertValue(recruiter, Map.class);


        Response response = Service.reqBack(cookies, RestAssured.baseURI + PATH)
                .relaxedHTTPSValidation()
                .queryParams(queryParameters)
                .formParams(formParameters)
                .formParam("custom_role[HRPAC_CANDIDATES][access_to_stages][]", CUSTOMER_RESUME.getIdStage())
                .formParam("custom_role[HRPAC_CANDIDATES][access_to_stages][]", SCHEDULED_INTERVIEW_INTERNAL_CUSTOMER.getIdStage())
                .formParam("custom_role[HRPAC_CANDIDATES][access_to_stages][]", RESUME_EXTERNAL_CUSTOMER.getIdStage())
                .formParam("custom_role[HRPAC_CANDIDATES][access_to_stages][]", TEST_TASK.getIdStage())
                .formParam("custom_role[HRPAC_CANDIDATES][access_to_stages][]", SECURITY_SERVICE.getIdStage())
                .formParam("custom_role[HRPAC_CANDIDATES][access_to_stages][]", ADDED.getIdStage())
                .formParam("custom_role[HRPAC_CANDIDATES][access_to_stages][]", QUESTIONNAIRE.getIdStage())
                .formParam("custom_role[HRPAC_CANDIDATES][access_to_stages][]", SCHEDULED_INTERVIEW_EXTERNAL_CUSTOMER.getIdStage())
                .formParam("custom_role[HRPAC_CANDIDATES][access_to_stages][]", REJECTION.getIdStage())
                .formParam("custom_role[HRPAC_CANDIDATES][access_to_stages][]", APPROVED.getIdStage())
                .formParam("custom_role[HRPAC_CANDIDATES][access_to_stages][]", EXIT_PREPARATION.getIdStage())
                .formParam("custom_role[HRPAC_CANDIDATES][access_to_stages][]", OFFER.getIdStage())
                .formParam("custom_role[HRPAC_CANDIDATES][access_to_stages][]", PHONE_INTERVIEW.getIdStage())
                .formParam("custom_role[HRPAC_CANDIDATES][access_to_stages][]", INTERVIEW_RECRUITER.getIdStage())

                .formParam("custom_role[HRPAC_COORDINATION][redirect][]", "HRPAC_OFFERS")
                .formParam("custom_role[HRPAC_COORDINATION][redirect][]", "HRPAC_COORDINATION_REQUESTS")
                .formParam("custom_role[HRPAC_COORDINATION][redirect_from][]", "HRPAC_OFFERS")
                .formParam("custom_role[HRPAC_COORDINATION][redirect_from][]", "HRPAC_COORDINATION_REQUESTS")
                .formParam("custom_role[HRPAC_COORDINATION][coordination_type][]", "HRPAC_OFFERS")
                .formParam("custom_role[HRPAC_COORDINATION][coordination_type][]", "HRPAC_COORDINATION_REQUESTS")
                .post(PATH);
        response.prettyPrint();
    }

    /**
     * Метод для навешивания полномочий для роли
     *
     * @param model  готовая моделька роли
     * @param roleId id роли
     */
    @Step("Настройка роли")
    public void editRole(String roleId, EditRoleRequestModel model) {
//        setQueryParameters(roleId);

        Map<String, String> formParameters = new ObjectMapper().convertValue(model, Map.class);
        Response response = Service.reqBack(cookies, RestAssured.baseURI + PATH)
                .formParams(formParameters)
                .log().all()
                .post(PATH);

        response.then().statusCode(200);
    }

    /**
     * Метод для навешивания полномочий для роли
     *
     * @param model готовая моделька роли
     */
    @Step("Настройка роли")
    public void editRole(EditRoleRequestModel model) {
//        setQueryParameters(roleId);

        Map<String, String> formParameters = new ObjectMapper().convertValue(model, Map.class);
        Response response = Service.reqBack(cookies, RestAssured.baseURI + PATH)
                .formParams(formParameters)
                .post(PATH);

        response.then().statusCode(200);
    }

    /**
     * Метод для навешивания роли полномочий (где есть дублирующиеся параметры)
     *
     * @param model  готовая моделька роли
     * @param roleId id роли
     */
    public void editRole(String roleId, EditRoleRequestModel model, String parameterName, String parameterValue) {
        setQueryParameters(roleId);
        queryParameters.put("record", roleId);

        Map<String, String> formParameters = new ObjectMapper().convertValue(model, Map.class);
        Service.reqBack(cookies, RestAssured.baseURI + PATH)
                .relaxedHTTPSValidation()
                .queryParams(queryParameters)
                .formParams(formParameters)
                .formParam(parameterName, parameterValue)
                .post(PATH);
    }

    /**
     * Установить для роли c ID {roleId} настройки по умолчанию для "Рекрутер"
     */
    public void editRole(String roleId) {
        EditRoleRequestModel recruiter = EditRoleRequestModel.builder()
                .record(roleId)
                .returnRecord(roleId)
                .build();
        editRole(roleId, recruiter);
    }

    /**
     * Установить для роли c ID {roleId} настройки по умолчанию для "Заказчик"
     */
    public void customerRole(String roleId) {
        setQueryParameters(roleId);
//todo rework later
        Response response = Service.reqBack(cookies, RestAssured.baseURI + PATH)
                .multiPart("record", roleId)
                .multiPart("module", "ACLRoles")
                .multiPart("action", "Save")
                .multiPart("return_record", roleId)
                .multiPart("return_action", "DetailView")
                .multiPart("return_module", "ACLRoles")
                .multiPart("custom_role[employer]", 1)
                .multiPart("custom_role[HRPAC_CANDIDATES][permission][]", 89)
                .multiPart("custom_role[HRPAC_CANDIDATES][delete][]", -99)
                .multiPart("custom_role[HRPAC_CANDIDATES][edit][]", -99)
                .multiPart("custom_role[HRPAC_CANDIDATES][list][]", "created_by_name")
                .multiPart("custom_role[HRPAC_CANDIDATES][list][]", "manager_id")
                .multiPart("custom_role[HRPAC_CANDIDATES][list][]", "supervisor_id")
                .multiPart("custom_role[HRPAC_CANDIDATES][list][]", "line_manager_name")
                .multiPart("custom_role[HRPAC_CANDIDATES][list][]", "additional_managers_ids")
                .multiPart("custom_role[HRPAC_CANDIDATES][detail][]", "created_by_name")
                .multiPart("custom_role[HRPAC_CANDIDATES][detail][]", "manager_id")
                .multiPart("custom_role[HRPAC_CANDIDATES][detail][]", "supervisor_id")
                .multiPart("custom_role[HRPAC_CANDIDATES][detail][]", "line_manager_name")
                .multiPart("custom_role[HRPAC_CANDIDATES][detail][]", "spectators_ids")
                .multiPart("custom_role[HRPAC_CANDIDATES][sla][]", 75)
                .multiPart("custom_role[HRPAC_CANDIDATES][apply_for][]", -99)
                .multiPart("custom_role[HRPAC_CANDIDATES][self_response][]", -99)
                .multiPart("custom_role[HRPAC_CANDIDATES][save_resume]", 1)
                .multiPart("custom_role[HRPAC_CANDIDATES][export_resume]", 1)
                .multiPart("custom_role[HRPAC_CANDIDATES][access_to_stages][]", "1deb66a5-b755-38eb-c46d-5dca5504e40a")
                .multiPart("custom_role[HRPAC_CANDIDATES][access_to_stages][]", "c0520b32-f7ea-858b-4ca6-5dca56388157")
                .multiPart("custom_role[HRPAC_CANDIDATES][access_to_stages][]", "d9d3cffc-8ec0-9ba4-74a9-5dca56460314")
                .multiPart("custom_role[HRPAC_VACANCY][permission][]", 89)
                .multiPart("custom_role[HRPAC_VACANCY][delete][]", "created_by_name")
                .multiPart("custom_role[HRPAC_VACANCY][edit][]", "created_by_name")
                .multiPart("custom_role[HRPAC_VACANCY][edit][]", "manager_id")
                .multiPart("custom_role[HRPAC_VACANCY][edit][]", "supervisor_id")
                .multiPart("custom_role[HRPAC_VACANCY][edit][]", "line_manager_name")
                .multiPart("custom_role[HRPAC_VACANCY][edit][]", "additional_managers_ids")
                .multiPart("custom_role[HRPAC_VACANCY][edit][]", "spectators_ids")
                .multiPart("custom_role[HRPAC_VACANCY][edit][]", "technical_experts_ids")
                .multiPart("custom_role[HRPAC_VACANCY][edit_coordination][]", "created_by_name")
                .multiPart("custom_role[HRPAC_VACANCY][edit_coordination][]", "manager_id")
                .multiPart("custom_role[HRPAC_VACANCY][edit_coordination][]", "supervisor_id")
                .multiPart("custom_role[HRPAC_VACANCY][edit_coordination][]", "line_manager_name")
                .multiPart("custom_role[HRPAC_VACANCY][edit_coordination][]", "spectators_ids")
                .multiPart("custom_role[HRPAC_VACANCY][list][]", "created_by_name")
                .multiPart("custom_role[HRPAC_VACANCY][list][]", "manager_id")
                .multiPart("custom_role[HRPAC_VACANCY][list][]", "supervisor_id")
                .multiPart("custom_role[HRPAC_VACANCY][list][]", "line_manager_name")
                .multiPart("custom_role[HRPAC_VACANCY][list][]", "additional_managers_ids")
                .multiPart("custom_role[HRPAC_VACANCY][list][]", "spectators_ids")
                .multiPart("custom_role[HRPAC_VACANCY][list][]", "technical_experts_ids")
                .multiPart("custom_role[HRPAC_VACANCY][detail][]", "created_by_name")
                .multiPart("custom_role[HRPAC_VACANCY][detail][]", "manager_id")
                .multiPart("custom_role[HRPAC_VACANCY][detail][]", "supervisor_id")
                .multiPart("custom_role[HRPAC_VACANCY][detail][]", "line_manager_name")
                .multiPart("custom_role[HRPAC_VACANCY][detail][]", "additional_managers_ids")
                .multiPart("custom_role[HRPAC_VACANCY][detail][]", "spectators_ids")
                .multiPart("custom_role[HRPAC_VACANCY][detail][]", "technical_experts_ids")
                .multiPart("custom_role[HRPAC_VACANCY][create]", 1)
                .multiPart("custom_role[HRPAC_VACANCY][open_positions][]", "created_by_name")
                .multiPart("custom_role[HRPAC_VACANCY][open_positions][]", "manager_id")
                .multiPart("custom_role[HRPAC_VACANCY][open_positions][]", "supervisor_id")
                .multiPart("custom_role[HRPAC_VACANCY][open_positions][]", "line_manager_name")
                .multiPart("custom_role[HRPAC_VACANCY][open_positions][]", "additional_managers_ids")
                .multiPart("custom_role[HRPAC_VACANCY][open_positions][]", "spectators_ids")
                .multiPart("custom_role[HRPAC_VACANCY][open_positions][]", "technical_experts_ids")
                .multiPart("custom_role[HRPAC_VACANCY][cancel_positions][]", "created_by_name")
                .multiPart("custom_role[HRPAC_VACANCY][cancel_positions][]", "manager_id")
                .multiPart("custom_role[HRPAC_VACANCY][cancel_positions][]", "supervisor_id")
                .multiPart("custom_role[HRPAC_VACANCY][cancel_positions][]", "line_manager_name")
                .multiPart("custom_role[HRPAC_VACANCY][cancel_positions][]", "additional_managers_ids")
                .multiPart("custom_role[HRPAC_VACANCY][cancel_positions][]", "spectators_ids")
                .multiPart("custom_role[HRPAC_VACANCY][cancel_positions][]", "technical_experts_ids")
                .multiPart("custom_role[HRPAC_VACANCY][status_id][]", -99)
                .multiPart("custom_role[HRPAC_VACANCY][change_selection_stage][]", "created_by_name")
                .multiPart("custom_role[HRPAC_VACANCY][change_selection_stage][]", "manager_id")
                .multiPart("custom_role[HRPAC_VACANCY][change_selection_stage][]", "supervisor_id")
                .multiPart("custom_role[HRPAC_VACANCY][change_selection_stage][]", "line_manager_name")
                .multiPart("custom_role[HRPAC_VACANCY][change_selection_stage][]", "additional_managers_ids")
                .multiPart("custom_role[HRPAC_VACANCY][change_selection_stage][]", "spectators_ids")
                .multiPart("custom_role[HRPAC_VACANCY][change_selection_stage][]", "technical_experts_ids")
                .multiPart("custom_role[HRPAC_VACANCY][change_selection_stage_status][]", "created_by_name")
                .multiPart("custom_role[HRPAC_VACANCY][change_selection_stage_status][]", "manager_id")
                .multiPart("custom_role[HRPAC_VACANCY][change_selection_stage_status][]", "supervisor_id")
                .multiPart("custom_role[HRPAC_VACANCY][change_selection_stage_status][]", "line_manager_name")
                .multiPart("custom_role[HRPAC_VACANCY][change_selection_stage_status][]", "additional_managers_ids")
                .multiPart("custom_role[HRPAC_VACANCY][save_as_template]", 1)
                .multiPart("custom_role[HRPAC_CALENDAR][permission][]", 89)
                .multiPart("custom_role[LKK_CANDIDATE_QUESTIONNAIRE][permission][]", -98)
                .multiPart("custom_role[HRPAC_COORDINATION_REQUESTS][permission][]", 89)
                .multiPart("custom_role[HRPAC_COORDINATION_REQUESTS][create]", 1)
                .multiPart("custom_role[HRPAC_COORDINATION_REQUESTS][save_as_template]", 1)
                .multiPart("custom_role[HRPAC_OFFERS][permission][]", 89)
                .multiPart("custom_role[HRPAC_OFFERS][list][]", 90)
                .multiPart("custom_role[HRPAC_OFFERS][detail][]", 90)
                .multiPart("custom_role[HRPAC_COORDINATION][permission][]", 89)
                .multiPart("custom_role[HRPAC_COORDINATION][list][]", 90)
                .multiPart("custom_role[HRPAC_COORDINATION][detail][]", 90)
                .multiPart("custom_role[HRPAC_COORDINATION][edit][]", 89)
                .multiPart("custom_role[HRPAC_COORDINATION][redirect][]", "HRPAC_OFFERS")
                .multiPart("custom_role[HRPAC_COORDINATION][redirect][]", "HRPAC_CANDIDATES_RESUME")
                .multiPart("custom_role[HRPAC_COORDINATION][redirect][]", "HRPAC_COORDINATION_REQUESTS")
                .multiPart("custom_role[HRPAC_COORDINATION][redirect_from][]", "HRPAC_OFFERS")
                .multiPart("custom_role[HRPAC_COORDINATION][redirect_from][]", "HRPAC_CANDIDATES_RESUME")
                .multiPart("custom_role[HRPAC_COORDINATION][redirect_from][]", "HRPAC_COORDINATION_REQUESTS")
                .multiPart("custom_role[HRPAC_CANDIDATES_DUPLICATES][permission][]", -98)
                .multiPart("custom_role[Users][permission][]", -98)
                .multiPart("custom_role[Users][delete][]", -99)
                .multiPart("custom_role[Users][edit][]", -99)
                .post(PATH);

        response.then().statusCode(200);
    }

    private void setQueryParameters(String roleId) {
        queryParameters.put("record", roleId);
        queryParameters.put("module", "ACLRoles");
        queryParameters.put("return_module", "ACLRoles");
        queryParameters.put("action", "DetailView");
    }
}
