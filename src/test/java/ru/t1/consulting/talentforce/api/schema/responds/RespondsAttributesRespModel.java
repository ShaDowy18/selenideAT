package ru.t1.consulting.talentforce.api.schema.responds;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import jdk.jfr.Description;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import ru.t1.consulting.talentforce.api.schema.candidate.response.CandidateAttributesRespModel;
import ru.t1.consulting.talentforce.api.schema.candidate.response.Communication;

import java.util.ArrayList;

@Data
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(callSuper = true)
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
public class RespondsAttributesRespModel extends CandidateAttributesRespModel {

    @Description("Название отклика")
    @JsonProperty("name")
    private String name;

    @Description("Статус отклика")
    @JsonProperty("check_status")
    private String checkStatus;

    @Description("ID вакансии")
    @JsonProperty("vacancy_id")
    private String vacancyId;

    @Description("Наименование вакансии")
    @JsonProperty("vacancy_name")
    private String vacancyName;

    @Description("Тип вакансии")
    @JsonProperty("vacancy_job_type")
    private String vacancyJobType;

    @Description("Фамилия")
    @JsonProperty("last_name")
    private String lastName;

    @Description("Имя")
    @JsonProperty("first_name")
    private String firstName;

    @Description("Отчество")
    @JsonProperty("middle_name")
    private String middleName;

    @Description("Электронная почта")
    @JsonProperty("email")
    private String email;

    @Description("Номер телефона")
    @JsonProperty("phone")
    private String phone;

    @Description("Средства связи кандитата")
    @JsonProperty("communications")
    private ArrayList<Communication> communications;

    @Description("")
    @JsonProperty("hrpac_sources_id_c")
    private String hrpacSourcesIdC;

    @Description("")
    @JsonProperty("resume_source_id")
    private String resumeSourceId;
}
