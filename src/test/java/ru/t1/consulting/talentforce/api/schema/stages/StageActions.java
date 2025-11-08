package ru.t1.consulting.talentforce.api.schema.stages;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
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
@JsonIgnoreProperties(ignoreUnknown = true)
public class StageActions {

    @Description("Можно ли пропустить этап")
    @JsonProperty("skip")
    private String skip;

    @Description("Действие при переводе на этап")
    @JsonProperty("action")
    private String action;
}
