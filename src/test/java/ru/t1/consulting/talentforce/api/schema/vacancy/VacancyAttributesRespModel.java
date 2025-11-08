package ru.t1.consulting.talentforce.api.schema.vacancy;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import jdk.jfr.Description;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import ru.t1.consulting.talentforce.utils.extentions.jackson.JsonOffsetDateTime;

import java.time.OffsetDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true)
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
public class VacancyAttributesRespModel extends VacancyAttributesReqModel {

    @Description("Наименование")
    @JsonProperty("name")
    private String name;

    @Description("Дата создания")
    @JsonProperty("date_entered")
    @JsonSerialize(using = JsonOffsetDateTime.IsoDateTimeZoneS.class)
    @JsonDeserialize(using = JsonOffsetDateTime.IsoDateTimeZoneD.class)
    private OffsetDateTime dateEntered;

    @Description("Дата изменения")
    @JsonProperty("date_modified")
    @JsonSerialize(using = JsonOffsetDateTime.IsoDateTimeZoneS.class)
    @JsonDeserialize(using = JsonOffsetDateTime.IsoDateTimeZoneD.class)
    private OffsetDateTime dateModified;

    @Description("ID создателя")
    @JsonProperty("created_by")
    private String createdBy;

    @Description("Имя создателя")
    @JsonProperty("created_by_name")
    private String createdByName;

    @Description("ID пользователя, внесшего изменения (\"1\" для Administrator Admin)")
    @JsonProperty("modified_user_id")
    private String modifiedUserId;

    @Description("Пользователь, внесший изменения")
    @JsonProperty("modified_by_name")
    private String modifiedByName;

    @Description("Флаг удаления записи. \"0\" если запись не была удалена, \"1\" если запись удалили")
    @JsonProperty("deleted")
    private Integer deleted;

    @Description("Подразделение (выбор из модуля HRPAC_BUSINESS_UNITS)")
    @JsonProperty("business_unit_id")
    private String businessUnitId;

    @Description("Прогресс бар")
    @JsonProperty("progresbar")
    private Integer progresbar;

    @Description("Общее количество позиций (отображается в форме списка), = total_amount")
    @JsonProperty("amount_final")
    private Integer amountFinal;

    @Description("Общее количество позиций")
    @JsonProperty("total_amount")
    private Integer totalAmount;

    @Description("Количество вакансий, опубликованных на работных сайтах")
    @JsonProperty("published_vacancies")
    private String publishedVacancies;

    @Description("Дата и время изменения (смены) статуса вакансии в формате ГГГГ-ММ-ДДТЧЧ:СС:ММ+03:00")
    @JsonProperty("date_status_modified")
    @JsonSerialize(using = JsonOffsetDateTime.IsoDateTimeZoneS.class)
    @JsonDeserialize(using = JsonOffsetDateTime.IsoDateTimeZoneD.class)
    private OffsetDateTime dateStatusModified;

    @Description("Проект (выбор из модуля Project)")
    @JsonProperty("project_link_id")
    private String projectLinkId;

    @Description("Рекрутер (выбор из группы пользователей Рекрутер)")
    @JsonProperty("assigned_user_name")
    private String assignedUserName;

    @Description("Локация (выбор из модуля HRPAC_CITIES)")
    @JsonProperty("location_id")
    private String locationId;

    @Description("Линейный руководитель")
    @JsonProperty("line_manager_name")
    private String lineManagerName;

    @Description("Шаблон вакансии (выбор из модуля HRPAC_VACANCY_TEMPLATE)")
    @JsonProperty("hrpac_vacancy_template_name")
    private String hrpacVacancyTemplateName;

    @Description("Уровень сложности вакансии (выбор из модуля HRPAC_VACANCY_DIFFICULTY_LEVEL)")
    @JsonProperty("hrpac_vacancy_difficulty_level_name")
    private String hrpacVacancyDifficultyLevelName;

    @Description("PDF шаблон (Выбор из модуля AOS_PDF_Templates)")
    @JsonProperty("template_name")
    private String templateName;

    @Description("Описание проекта")
    @JsonProperty("project_description_id")
    private String projectDescriptionId;

    @Description("Штатная единица (выбор из модуля HRPAC_MANNING_TABLE)")
    @JsonProperty("manning_table_name")
    private String manningTableName;

    @Description("ID Штатной единицы")
    @JsonProperty("manning_table_id")
    private String manningTableId;

    @Description("Подразделение (выбор из модуля HRPAC_SUBDIVISION)")
    @JsonProperty("hrpac_subdivision_name")
    private String hrpacSubdivisionName;

    @Description("ID Подразделение")
    @JsonProperty("hrpac_subdivision_id")
    private String hrpacSubdivisionId;

    @Description("Шаблон этапа подбора (выбор из справочника Шаблон этапов подбора)")
    @JsonProperty("stage_templates_name")
    private String stageTemplatesName;

    @Description("Причины открытия вакансии (выбор из модуля HRPAC_Reason_for_Opening)")
    @JsonProperty("reason_for_opening")
    private String reasonForOpening;

    @Description("Директор проекта/Руководитель проекта (выбор из модуля Users)")
    @JsonProperty("manager_id")
    private String managerId;

    @Description("Директор подразделения (выбор из модуля Users)")
    @JsonProperty("supervisor_id")
    private String supervisorId;
}
