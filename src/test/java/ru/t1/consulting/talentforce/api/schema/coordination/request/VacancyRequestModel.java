package ru.t1.consulting.talentforce.api.schema.coordination.request;

import com.google.gson.annotations.SerializedName;
import jdk.jfr.Description;
import lombok.Builder;
import lombok.Data;
import lombok.Getter;
import lombok.Setter;

import static ru.t1.consulting.talentforce.testdata.entitiesManager.CoordinationScenarioManager.EntityType.REQUEST;

@Data
@Getter
@Setter
@Builder
public class VacancyRequestModel {

    @Builder.Default
    @SerializedName("module")
    public String module = REQUEST.getValue();

    @SerializedName("record")
    public String record;

    @SerializedName("action")
    public String action;

    @SerializedName("jsqon_return")
    public String jsonReturn;

    @SerializedName("hrpac_vacancy_template_name")
    public String hrpacVacancyTemplateName;

    @SerializedName("hrpac_vacancy_template_id")
    public String hrpacVacancyTemplateId;

    @SerializedName("name_id")
    public String nameId;

    @SerializedName("hrpac_vacancy_names_id_c")
    public String hrpacVacancyNamesIdC;

    @SerializedName("business_unit_id")
    public String businessUnitId;

    @SerializedName("hrpac_business_units_id_c")
    public String hrpacBusinessUnitsIdC;

    @SerializedName("hrpac_vacancy_user_name")
    public String hrpacVacancyUserName;

    @SerializedName("department_id")
    public String departmentId;

    @SerializedName("hrpac_departments_id_c")
    public String hrpacDepartmentsIdC;

    @SerializedName("amount")
    public String amount;

    @SerializedName("reason_for_opening")
    public String reasonForOpening;

    @SerializedName("reason_for_opening_id")
    public String reasonForOpeningId;

    @SerializedName("direction_section")
    public String directionSection;

    @SerializedName("location_id")
    public String location;

    @SerializedName("hrpac_cities_id_c")
    public String hrpacCitiesIdC;

    @SerializedName("project_link_id")
    public String project;

    @SerializedName("project_id_c")
    public String projectIdC;

    @SerializedName("office_job")
    public String officeJob;

    @SerializedName("office_adress")
    public String officeAdress;

    @SerializedName("remote_job")
    public String remoteJob;

    @SerializedName("grade")
    public String grade;

    @SerializedName("salary_min")
    public String salaryMin;

    @SerializedName("salary_max")
    public String salaryMax;

    @SerializedName("currency_id")
    public String currencyId;

    @SerializedName("job_experience_from")
    public String jobExperienceFrom;

    @SerializedName("job_experience_to")
    public String jobExperienceTo;

    @SerializedName("frequency")
    public String frequency;

    @SerializedName("bonuses")
    public String bonuses;

    @Description("Должностные Требования")
    @SerializedName("demands")
    public String demands;

    @Description("Обязанности и задачи")
    @SerializedName("description")
    public String description;

    @Description("Условия")
    @SerializedName("conditions")
    public String conditions;

    @Description("Директор БЮ/Зам. директора БЮ")
    @SerializedName("supervisor_id")
    public String directorName;

    @SerializedName("user_id1_c")
    public String userId1C;

    @Description("Директор проекта/Руководитель проекта")
    @SerializedName("manager_id")
    public String projectDirectorName;

    @SerializedName("user_id_c")
    public String userIdC;

    @Description("Рекрутер")
    @SerializedName("assigned_user_name")
    public String recruiterUserName;

    @SerializedName("assigned_user_id")
    public String assignedUserId;

    @Description("Линейный руководитель")
    @SerializedName("line_manager_name")
    public String lineManagerName;

    @SerializedName("line_manager_id")
    public String lineManagerId;

    @SerializedName("external_customer")
    public String externalCustomer;

    @SerializedName("external_customer_contact")
    public String externalCustomerContact;

    @Description("Автор")
    @SerializedName("created_by_name")
    public String createdByName;

    @SerializedName("created_by")
    public String createdBy;

    @SerializedName("hrpac_vacancy_difficulty_level_name")
    public String difficultyLevelName;

    @SerializedName("hrpac_vacancy_difficulty_level_id")
    public String difficultyLevelId;

    @SerializedName("stage_templates_name")
    public String stageTemplatesName;

    @SerializedName("stage_templates_id")
    public String stageTemplatesId;

    @SerializedName("manning_table_name")
    public String manningTableName;
}