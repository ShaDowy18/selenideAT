package ru.t1.consulting.talentforce.api.schema.candidate;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import jdk.jfr.Description;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import ru.t1.consulting.talentforce.api.schema.candidate.response.Communication;
import ru.t1.consulting.talentforce.utils.extentions.jackson.JsonOffsetDateTime;

import java.time.OffsetDateTime;
import java.util.List;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class CandidateAttributesReqModel {

    @Description("Фамилия кандидата")
    @JsonProperty("last_name")
    @Size(max = 100)
    private String lastName;

    @NotNull
    @Description("Имя кандидата")
    @JsonProperty("first_name")
    @Size(max = 100)
    private String firstName;

    @Description("Отчество кандидата")
    @JsonProperty("middle_name")
    @Size(max = 100)
    private String middleName;

    @Description("Дата рождения кандидата")
    @JsonProperty("birth_date")
    @JsonSerialize(using = JsonOffsetDateTime.IsoDateS.class)
    @JsonDeserialize(using = JsonOffsetDateTime.IsoDateD.class)
    private OffsetDateTime birthDate;

    @Description("Пол кандидата")
    @JsonProperty("gender")
    private String gender;

    @Description("Идентификатор локации из справочника Локации")
    //можно получить запросом GET {{baseUrl}/Api/V8/module/HRPAC_CITIES
    @JsonProperty("hrpac_cities_id_c")
    private String hrpacCitiesIdC;

    @Description("Ожидаемый оклад")
    @JsonProperty("salary")
    private String salary;

    @Description("Идентификатор валюты ожидаемого оклада")
    @JsonProperty("currency_id")
    private String currencyId;

    @Description("Тип ожидаемого дохода")
    @JsonProperty("income_type")
    private String incomeType;

    @Description("Опыт работы (лет)")
    @JsonProperty("experience")
    private String experience;

    @NotNull
    @Description("Идентификатор источника резюме кандидата")
    //можно получить запросом GET {{baseUrl}/Api/V8/module/HRPAC_SOURCES
    @JsonProperty("hrpac_sources_id_c")
    private String hrpacSourcesIdC;

    @Description("Ссылка на резюме")
    @JsonProperty("resume_url")
    private String resumeUrl;

    @Description("1 – откликнулся сам на вакансию/ 0 – нашел рекрутер")
    //(карточка кандидата была создана из карточки отклика, но лучше уточнить)
    @JsonProperty("self_response")
    private String selfResponse;

    @Description("Желаемая должность")
    @JsonProperty("specialty")
    @Size(max = 200)
    private String specialty;

    @Description("")
    @JsonProperty("recognition_resume_id")
    private String recognitionResumeId;

    @Description("Гражданство кандидата, мультивыбор")
    //example: ^AFGHANISTAN^,^ALBANIA^ ============ Возможный дефект, т.к. принимает только строку
    @JsonProperty("nationality")
    private String nationality;

    @Description("Поле \"О себе\"")
    @JsonProperty("about_oneself")
    private String aboutOneself;

    @Description("Дата обновления резюме")
    @JsonProperty("resume_date_upd")
    @JsonSerialize(using = JsonOffsetDateTime.IsoDateTimeZoneS.class)
    @JsonDeserialize(using = JsonOffsetDateTime.IsoDateTimeZoneD.class)
    private OffsetDateTime resumeDateUpd;

    @Description("Средства связи кандидата")
    @JsonProperty("communications")
    private List<Communication> communications;
}
