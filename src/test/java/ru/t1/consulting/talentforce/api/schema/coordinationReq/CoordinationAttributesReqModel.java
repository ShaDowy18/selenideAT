package ru.t1.consulting.talentforce.api.schema.coordinationReq;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import jdk.jfr.Description;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;
import ru.t1.consulting.talentforce.api.schema.vacancy.VacancyAttributesReqModel;

@Data
@SuperBuilder
@AllArgsConstructor
@NoArgsConstructor(force = true)
@EqualsAndHashCode(callSuper = true)
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
public class CoordinationAttributesReqModel extends VacancyAttributesReqModel {

    @Description("Публикация (флаг)")
    @JsonProperty("publication")
    private Integer publication;

    @Description("ID Сценария согласования")
    @JsonProperty("hrpac_coordination_scenarios_id")
    private String hrpacCoordinationScenariosId;
}
