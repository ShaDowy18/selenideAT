package ru.t1.consulting.talentforce.api.schema.candidate.response;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import jdk.jfr.Description;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class CandidatesJob {

    @Description("Название компании")
    @JsonProperty("company_name")
    public String companyName;

    @Description("Название должности")
    @JsonProperty("post")
    public String post;

    @Description("Описание рабочих обязанностей")
    @JsonProperty("post_desc")
    public String postDesc;

    @Description("Период (длительность)")
    @JsonProperty("period_length")
    public String periodLength;

    @Description("Дата начала работы")
    @JsonProperty("period_begin")
    public String periodBegin;

    @Description("Дата окончания работы")
    @JsonProperty("period_end")
    public String periodEnd;
}
