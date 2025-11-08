package ru.t1.consulting.talentforce.api.schema.application;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import jdk.jfr.Description;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import ru.t1.consulting.talentforce.utils.extentions.jackson.JsonOffsetDateTime;

import java.time.OffsetDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
public class ApplicationEmpExitAttributesRespModel {

    @Description("Наименование заявки")
    @JsonProperty("name")
    private String name;

    @Description("Дополнительная информация")
    @JsonProperty("description")
    private String description;

    @Description("Дата выхода")
    @JsonProperty("date_exit")
    private String dateExit;

    @Description("Способ оформления")
    @JsonProperty("layout_form")
    private String layoutForm;

    @Description("Грейд")
    @JsonProperty("grade")
    private String grade;

    @Description("Id вакансии")
    @JsonProperty("vacancy_id")
    private String vacancyId;

    @Description("Id кандидата")
    @JsonProperty("candidate_id")
    private String candidateId;

    @Description("Фамилия")
    @JsonProperty("last_name")
    private String lastName;

    @Description("Имя")
    @JsonProperty("first_name")
    private String firstName;

    @Description("Отчество")
    @JsonProperty("middle_name")
    private String middleName;

    @Description("Дата рождения")
    @JsonProperty("birth_date")
    private String birthDate;

    @Description("Телефон")
    @JsonProperty("phone")
    private String phone;

    @Description("Проект")
    @JsonProperty("group_of_projects")
    private String groupOfProjects;

    @Description("Id стадии")
    @JsonProperty("selection_stage_id")
    private String selectionStageId;

    @Description("ID Линейного реководителя")
    @JsonProperty("user_id_c")
    private String userIdC;

    @Description("Id бизнес юнит")
    @JsonProperty("hrpac_business_units_id_c")
    private String hrpacBusinessUnitsIdC;

    @Description("Id города")
    @JsonProperty("hrpac_cities_id")
    private String hrpacCitiesId;

    @Description("Триггер")
    @JsonProperty("save_trigger")
    private String saveTrigger;

    @Description("Триггер")
    @JsonProperty("event_trigger")
    private String eventTrigger;

    @Description("Триггер")
    @JsonProperty("event_trigger_id_one")
    private String eventTriggerIdOne;

    @Description("Триггер")
    @JsonProperty("event_trigger_id_two")
    private String eventTriggerIdTwo;

    @Description("Триггер")
    @JsonProperty("text_trigger")
    private String textTrigger;

    @Description("Триггер")
    @JsonProperty("datetime_trigger")
    private String datetimeTrigger;

    @Description("Триггер")
    @JsonProperty("date_trigger")
    private String dateTrigger;

    @Description("Id подразделения")
    @JsonProperty("department_id")
    private String departmentId;

    @Description("Дата создания записи")
    @JsonProperty("date_entered")
    @JsonSerialize(using = JsonOffsetDateTime.IsoDateTimeZoneS.class)
    @JsonDeserialize(using = JsonOffsetDateTime.IsoDateTimeZoneD.class)
    private OffsetDateTime dateEntered;

    @Description("Дата изменения записи")
    @JsonProperty("date_modified")
    @JsonSerialize(using = JsonOffsetDateTime.IsoDateTimeZoneS.class)
    @JsonDeserialize(using = JsonOffsetDateTime.IsoDateTimeZoneD.class)
    private OffsetDateTime dateModified;

    @Description("ID пользователя, изменившего запись")
    @JsonProperty("modified_user_id")
    private String modifiedUserId;

    @Description("Имя пользователя, изменившего запись")
    @JsonProperty("modified_by_name")
    private String modifiedByName;

    @Description("Id пользователя, создавшего запись")
    @JsonProperty("created_by")
    private String createdBy;

    @Description("Имя пользователя, создавшего запись")
    @JsonProperty("created_by_name")
    private String createdByName;

    @Description("Признак активности записи")
    @JsonProperty("deleted")
    private Integer deleted;

    @Description("Наименование вакансии")
    @JsonProperty("vacancy_name")
    private String vacancyName;

    @Description("Имя кандидата")
    @JsonProperty("candidate_name")
    private String candidateName;

    @Description("Наименование стадии")
    @JsonProperty("selection_stage_name")
    private String selectionStageName;

    @Description("Имя Линейного реководителя")
    @JsonProperty("manager_id")
    private String managerId;

    @Description("Наименование бизнес юнита")
    @JsonProperty("business_unit_id")
    private String businessUnitId;

    @Description("Наименование города")
    @JsonProperty("hrpac_cities_name")
    private String hrpacCitiesName;

    @Description("Дата окончания контракта")
    @JsonProperty("date_end_contract")
    private String dateEndContract;

    @Description("Вопрос")
    @JsonProperty("place_number")
    private String placeNumber;

    @Description("Наименование подразделения")
    @JsonProperty("department_name")
    private String departmentName;
}
