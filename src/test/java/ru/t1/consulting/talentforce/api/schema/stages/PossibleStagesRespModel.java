package ru.t1.consulting.talentforce.api.schema.stages;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import jdk.jfr.Description;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import ru.t1.consulting.talentforce.testdata.SQL.SQL;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
public class PossibleStagesRespModel {


    @Description("Идентификатор этапа подбора")
    @JsonProperty("hrpac_selection_stage_id")
    private String hrpacSelectionStageId;

    @Description("Наименование этапа подбора")
    @JsonProperty("hrpac_selection_stage_name")
    private String hrpacSelectionStageName;

    @Description("Признак того, что кандидат находится на данном этапе подбора по вакансии")
    @JsonProperty("this_stage")
    private String thisStage;

    @Description("Признак того, что можно перевести кандидата на этот этап через запрос")
    @JsonProperty("allow_change")
    private String allowChange;

    @Description("Массив с перечнем статусов этапа")
    @JsonProperty("hrpac_selection_stage_statuses")
    private List<SQL.NameId> hrpacSelectionStageStatuses;
}
