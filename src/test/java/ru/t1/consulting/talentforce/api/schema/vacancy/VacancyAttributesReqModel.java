package ru.t1.consulting.talentforce.api.schema.vacancy;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import jdk.jfr.Description;
import lombok.*;
import lombok.experimental.SuperBuilder;

import java.util.List;

@Data
@SuperBuilder
@AllArgsConstructor
@RequiredArgsConstructor
@NoArgsConstructor(force = true)
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
public class VacancyAttributesReqModel {

    @Description("ID Наименования вакансии")
    @JsonProperty("hrpac_vacancy_names_id_c")
    private String hrpacVacancyNamesIdC;

    @Description("Пользовательское наименование")
    @JsonProperty("hrpac_vacancy_user_name")
    private String hrpacVacancyUserName;

    @Description("Обязанности и задачи")
    @JsonProperty("description")
    private String description;

    @Description("ID рекрутера (\"1\" для Administrator Admin)")
    @JsonProperty("assigned_user_id")
    private String assignedUserId;

    @Description("ID Бизнес Юнит")
    @JsonProperty("hrpac_business_units_id_c")
    private String hrpacBusinessUnitsIdC;

    @Description("ID проекта")
    @JsonProperty("project_id_c")
    private String projectIdC;

    @Description("ID локации")
    @JsonProperty("hrpac_cities_id_c")
    private String hrpacCitiesIdC;

    @Description("Ссылка на шаблон этапа подбора")
    @JsonProperty("stage_templates_id")
    private String stageTemplatesId;

    @Description("ID нанимающего менеджера (Директора проекта/Руководителя проекта)")
    @JsonProperty("user_id_c")
    private String userIdC;

    @Description("ID модуля Пользователь линейного руководителя (Директор подразделения)")
    @JsonProperty("user_id1_c")
    private String userId1C;

    @Description("ID линейного руководителя")
    @JsonProperty("line_manager_id")
    private String lineManagerId;

    @Description("ID статуса вакансии")
    @JsonProperty("hrpac_vacancy_statuses_id_c")
    private String hrpacVacancyStatusesIdC;

    @Description("Оклад, от")
    @JsonProperty("salary_min")
    private String salaryMin;

    @Description("Оклад, до")
    @JsonProperty("salary_max")
    private String salaryMax;

    @Description("Валюта (выбор из списка)")
    @JsonProperty("currency_id")
    private Integer currencyId;

    @NonNull
    @Description("Стартовое число позиций")
    @JsonProperty("amount")
    private String amount;

    @Description("Наименование (выбор из модуля HRPAC_VACANCY_NAMES)")
    @JsonProperty("name_id")
    private String nameId;

    @Description("Грейд")
    @JsonProperty("grade")
    private String grade;

    @Description("ID Дополнительных менеджеров (будет массив)")
    @JsonProperty("additional_managers_ids")
    private List<String> additionalManagersIds;

    @Description("ID Дополнительных рекрутеров (будет массив)")
    @JsonProperty("additional_assigned_ids")
    private List<String> additionalAssignedIds;

    @Description("ID Наблюдателей (будет массив)")
    @JsonProperty("spectators_ids")
    private List<String> spectatorsIds;

    @Description("ID причины открытия вакансии")
    @JsonProperty("reason_for_opening_id")
    private String reasonForOpeningId;

    @Description("Ссылка на карьерную страницу")
    @JsonProperty("vacansy_url")
    private String vacansyUrl;

    @Description("ID ключевых навыков (будет массив")
    @JsonProperty("stack_skills_ids")
    private List<String> stackSkillsIds;

    @Description("ID желательных навыков (будет массив)")
    @JsonProperty("desirable_skills_ids")
    private List<String> desirableSkillsIds;

    @Description("ID Уровень сложности вакансии")
    @JsonProperty("hrpac_vacancy_difficulty_level_id")
    private String hrpacVacancyDifficultyLevelId;

    @Description("ID Шаблон вакансии")
    @JsonProperty("hrpac_vacancy_template_id")
    private String hrpacVacancyTemplateId;

    @Description("Работа в офисе (флаг)")
    @JsonProperty("office_job")
//    @JsonSerialize(using = BooleanToIntegerSerializer.class)
//    @JsonDeserialize(using = IntegerToBooleanDeserializer.class)
    private Integer officeJob;

    @Description("Адрес")
    @JsonProperty("office_adress")
    private String officeAdress;

    @Description("Удаленная работа (флаг)")
    @JsonProperty("remote_job")
    private Integer remoteJob;

    @Description("Публикация (флаг)")
    @JsonProperty("publication")
    private Integer publication;

    @Description("Опыт работы от")
    @JsonProperty("job_experience_from")
    private String jobExperienceFrom;

    @Description("Опыт работы до")
    @JsonProperty("job_experience_to")
    private String jobExperienceTo;

    @Description("Размер бонусов")
    @JsonProperty("frequency")
    private String frequency;

    @Description("Внешний заказчик (флаг)")
    @JsonProperty("external_customer")
    private Integer externalCustomer;

    @Description("Название компании / Имя заказчика")
    @JsonProperty("external_customer_contact")
    private String externalCustomerContact;

    @NonNull
    @Description("Должностные Требования")
    @JsonProperty("demands")
    private String demands;

    @Description("Технические эксперты (будет массив)")
    @JsonProperty("technical_experts_ids")
    private List<String> technicalExpertsIds;

    @Description("HR BP(будет массив)")
    @JsonProperty("hr_bp_ids")
    private List<String> hrBpIds;

    @Description("Сотрудник C&B (будет массив)")
    @JsonProperty("cb_employee_ids")
    private List<String> cbEmployeeIds;

    @Description("ID PDF шаблона")
    @JsonProperty("template_id")
    private String templateId;

    @Description("Направление/блок (выбор из выпадающего списка)")
    @JsonProperty("direction_section")
    private String directionSection;
}
