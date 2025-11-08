package ru.t1.consulting.talentforce.api.service.applications;

import io.qameta.allure.Step;
import io.restassured.RestAssured;
import io.restassured.http.Cookies;
import ru.t1.consulting.talentforce.api.Service;
import ru.t1.consulting.talentforce.api.endpoint.Path;
import ru.t1.consulting.talentforce.api.endpoint.standart.ApiV8ModuleModuleName;
import ru.t1.consulting.talentforce.api.endpoint.standart.ApiV8ModuleNameId;
import ru.t1.consulting.talentforce.api.schema.application.ApplicationEmpExitAttributesRespModel;
import ru.t1.consulting.talentforce.api.schema.data.DataItem;
import ru.t1.consulting.talentforce.api.service.user.UserAuthService;
import ru.t1.consulting.talentforce.db.model.CandidateModel;
import ru.t1.consulting.talentforce.db.model.UserModel;
import ru.t1.consulting.talentforce.db.model.VacancyModel;
import ru.t1.consulting.talentforce.testdata.entitiesManager.CandidateManager;

import java.time.format.DateTimeFormatter;
import java.util.Map;

import static java.time.LocalDate.now;
import static ru.t1.consulting.talentforce.TFProject.sql;
import static ru.t1.consulting.talentforce.api.endpoint.Path.Modules.HRPAC_NEW_EPLOYEE_EXIT;

public class ApplicationApiManager extends Path {
    private final Cookies cookies;
    private final Modules module = HRPAC_NEW_EPLOYEE_EXIT;

    public ApplicationApiManager() {
        super("/index.php");
        cookies = null;
    }

    public ApplicationApiManager(UserModel user) {
        super("/index.php");
        cookies = new UserAuthService().getAuthCookie(user);
    }

    @Step("Получение заявки на выход")
    public DataItem<ApplicationEmpExitAttributesRespModel> getExitApplication(UserModel user, String employeeRequestId) {
        return new ApiV8ModuleNameId(module).getItem(user, ApplicationEmpExitAttributesRespModel.class, employeeRequestId);
    }

    @Step("Получение заявок на выход")
    public Map<String, ApplicationEmpExitAttributesRespModel> getExitApplications(UserModel user, Map<String, Object> queryParams) {
        return new ApiV8ModuleModuleName(module).getItems(user, ApplicationEmpExitAttributesRespModel.class, queryParams);
    }


    @Step("Создание заявки на выход кандидата")
    public void createRequestExitPreparation(CandidateModel candidate, VacancyModel vacancy) {
        Service.reqProxy(cookies, RestAssured.baseURI + PATH)
                .relaxedHTTPSValidation()
                .formParam("record", "")
                .formParam("selection_stage_id", sql.getSQLSelectionStage().getStageIdByName("Подготовка к выходу"))
                .formParam("candidate_id", candidate.getId())
                .formParam("vacancy_id", vacancy.getId())
                .formParam("last_name", candidate.getLast_name())
                .formParam("first_name", candidate.getFirst_name())
                .formParam("middle_name", candidate.getMiddle_name())
                .formParam("birth_date", candidate.getBirth_date())
                .formParam("phone_number", sql.getSQLCandidates().getValueCommunication(candidate.getId(), CandidateManager.MeansOfCommunication.PHONE_NUMBER))
                .formParam("date_exit", now().format(DateTimeFormatter.ofPattern("dd.MM.yyyy")))
                .formParam("date_end_contract", "")
                .formParam("layout_form", "main_job")
                .formParam("business_unit_id", sql.getSQLVacancies().getBusinessUnitVacancy(vacancy.getId()))
                .formParam("department_name", sql.getSQLVacancies().getDepartment(vacancy.getId()))
                .formParam("group_of_projects", "internal_project")
                .formParam("vacancy_names_name", vacancy.getName())
                .formParam("manager_id", "Administrator Admin")
                .formParam("place_number", "")
                .formParam("grade", vacancy.getGrade())
                .formParam("hrpac_cities_name", vacancy.getOffice_adress())
                .formParam("description", "Заявка на выход сгенерирована автотестом")
                .formParam("hrpac_business_units_id_c", vacancy.getHrpac_business_units_id_c())
                .formParam("department_id", vacancy.getHrpac_departments_id_c())
                .formParam("vacancy_names_id", vacancy.getHrpac_vacancy_names_id_c())
                .formParam("user_id_c", vacancy.getLine_manager_id())
                .formParam("hrpac_cities_id", vacancy.getHrpac_cities_id_c())
                .formParam("module", "HRPAC_NEW_EPLOYEE_EXIT")
                .formParam("action", "Save")
                .formParam("jsqon_return", 1)
                .formParam("to_pdf", true)
                .post(PATH)
                .then()
                .log()
                .ifValidationFails()
                .statusCode(200);
    }
}
