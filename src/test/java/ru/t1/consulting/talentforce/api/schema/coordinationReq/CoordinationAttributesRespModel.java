package ru.t1.consulting.talentforce.api.schema.coordinationReq;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import jdk.jfr.Description;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import ru.t1.consulting.talentforce.api.schema.vacancy.VacancyAttributesRespModel;

@Data
@AllArgsConstructor
@NoArgsConstructor(force = true)
@EqualsAndHashCode(callSuper = true)
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
public class CoordinationAttributesRespModel extends VacancyAttributesRespModel {

    @Description("")
    @JsonProperty("status")
    public String status;

    @Description("Текущий этап согласования")
    @JsonProperty("active_coordination_stage_name")
    public String activeCoordinationStageName;

    @Description("Дата перехода на текущий план согласования")
    @JsonProperty("active_coordination_stage_term_date")
    public String activeCoordinationStageTermDate;

    @Description("Публикация (флаг)")
    @JsonProperty("publication")
    private Integer publication;

    @Description("ID Сценария согласования")
    @JsonProperty("hrpac_coordination_scenarios_id")
    private String hrpacCoordinationScenariosId;

    @Description("Статус заявки")
    @JsonProperty("cached_vars")
    private CoordinationAttributesReqModel cachedVars;
}
