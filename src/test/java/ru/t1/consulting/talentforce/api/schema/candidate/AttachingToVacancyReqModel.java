package ru.t1.consulting.talentforce.api.schema.candidate;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotNull;
import jdk.jfr.Description;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

@Data
@SuperBuilder
@AllArgsConstructor
@NoArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class AttachingToVacancyReqModel {

    @NotNull
    @Description("Идентификатор кандидата")
    @JsonProperty("candidate_id")
    private String candidateId;

    @NotNull
    @Description("Идентификатор вакансии")
    @JsonProperty("vacancy_id")
    private String vacancyId;
}
