package ru.t1.consulting.talentforce.api.schema.candidate.response;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import jdk.jfr.Description;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class SelectionStageAttributesRespModel {
    @Description("Дата входа")
    @JsonProperty("date_entered")
    private String dateEntered;

    @Description("Дата изменения")
    @JsonProperty("date_modified")
    private String dateModified;

    @Description("ID пользователя, изменившего запись")
    @JsonProperty("modified_user_id")
    private String modifiedUserId;

    @Description("Имя пользователя, изменившего запись")
    @JsonProperty("modified_by_name")
    private String modifiedByName;

    @Description("Пользователь, создавший запись")
    @JsonProperty("created_by")
    private String createdBy;

    @Description("Признак удаления")
    @JsonProperty("deleted")
    private boolean deleted;

    @Description("Id этапа подбора")
    @JsonProperty("hrpac_selection_stage_id")
    private String hrpacSelectionStageId;

    @Description("Наименование этапа подбора")
    @JsonProperty("hrpac_selection_stage_name")
    private String hrpacSelectionStageName;

    @Description("Id кандидата")
    @JsonProperty("hrpac_candidates_id")
    private String hrpacCandidatesId;

    @Description("Имя кандидата")
    @JsonProperty("hrpac_candidates_name")
    private String hrpacCandidatesName;

    @Description("Id вакансии")
    @JsonProperty("hrpac_vacancy_id")
    private String hrpacVacancyId;

    @Description("Порядок сортировки")
    @JsonProperty("sort")
    private int sort;

    @Description("Признак прохождения стадии")
    @JsonProperty("Done")
    private boolean done;

    @Description("Признак нахождения на стадии")
    @JsonProperty("this_stage")
    private boolean thisStage;
}
