package ru.t1.consulting.talentforce.api.schema;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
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
@JsonIgnoreProperties(ignoreUnknown = true)
public class ErrorModel {

    @Description("Статус ответа")
    @JsonProperty("status")
    private String status;

    @Description("Заголовок ответа")
    @JsonProperty("title")
    private String title;

    @Description("Детальное сообщение")
    @JsonProperty("detail")
    private String detail;

    public ErrorModel(String unknownError) {

    }
}
