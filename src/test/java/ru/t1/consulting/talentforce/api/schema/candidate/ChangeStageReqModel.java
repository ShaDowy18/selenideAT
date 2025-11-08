package ru.t1.consulting.talentforce.api.schema.candidate;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotNull;
import jdk.jfr.Description;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

@EqualsAndHashCode(callSuper = true)
@Data
@SuperBuilder
@AllArgsConstructor
@NoArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ChangeStageReqModel extends AttachingToVacancyReqModel {

    @NotNull
    @Description("Идентификатор кандидата")
    @JsonProperty("candidate_id")
    private String candidateId;

    @NotNull
    @Description("Идентификатор вакансии")
    @JsonProperty("vacancy_id")
    private String vacancyId;

    @NotNull
    @Description("Идентификатор этапа подбора")
    @JsonProperty("hrpac_selection_stage_id")
    private String hrpacSelectionStageId;

    @Description("Причина отказа")
    @JsonProperty("rejection_reasons")
    private String rejectionReasons;

    @Description("Причина возврата из \"отказ\"")
    @JsonProperty("reason_for_return")
    private String reason_for_return;
}
