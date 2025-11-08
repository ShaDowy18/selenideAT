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
public class Communication {

    @Description("Тип средства связи")
    @JsonProperty("value_type")
    private String valueType;

    @Description("Значение средства связи")
    @JsonProperty("value")
    private String value;

    @Description("Определяет порядок средств связи в карточке кандидата")
    @JsonProperty("sort")
    private String sort;

    @Description("ID средства связи")
    @JsonProperty("id")
    private String id;
}
