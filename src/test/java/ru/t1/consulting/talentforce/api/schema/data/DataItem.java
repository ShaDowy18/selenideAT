package ru.t1.consulting.talentforce.api.schema.data;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import jdk.jfr.Description;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import ru.t1.consulting.talentforce.api.endpoint.Path;
import ru.t1.consulting.talentforce.api.schema.ErrorModel;

import java.util.LinkedHashMap;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
@JsonInclude(JsonInclude.Include.NON_NULL)
public class DataItem<T> {

    @Description("Модуль запроса")
    @JsonProperty("type")
    private Path.Modules type;

    @Description("ID записи")
    @JsonProperty("id")
    private String id;

    @Description("Аттрибуты запроса/ответа")
    @JsonProperty("attributes")
    private T attributes;

    @JsonProperty("data")
    private T data;

    @Description("Описание ошибки")
    @JsonProperty("errors")
    private ErrorModel errors;

    @Description("Message ответа")
    @JsonProperty("message")
    private String message;

    @Description("Мапа для разных ответов")
    private LinkedHashMap<String,String> mapInData;
}