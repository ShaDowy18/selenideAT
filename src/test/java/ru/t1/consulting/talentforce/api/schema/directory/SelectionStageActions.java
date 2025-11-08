package ru.t1.consulting.talentforce.api.schema.directory;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import jdk.jfr.Description;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true)
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
public class SelectionStageActions extends DirectoryAttributesReqModel {

    @Description("Можно ли пропустить этап")
    @JsonProperty("skip")
    private Integer skip;

    @Description("Действие при переводе на этап")
    @JsonProperty("action")
    private String action;


}
