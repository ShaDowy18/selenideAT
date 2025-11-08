package ru.t1.consulting.talentforce.api.schema.coordination.plan;

import com.google.gson.annotations.SerializedName;
import lombok.*;
import ru.t1.consulting.talentforce.testdata.entitiesManager.CoordinationScenarioManager;

import java.util.List;

@Data
@Getter
@Setter
@Builder
public class ScenarioModel {

    @SerializedName("id")
    private String id;

    @NonNull
    @SerializedName("name")
    private String name;

    @Builder.Default
    @SerializedName("entity_type")
    private String entityType = CoordinationScenarioManager.EntityType.REQUEST.getValue();

    @Builder.Default
    @SerializedName("show_terms")
    private Integer showTerms = 0;

    @Builder.Default
    @SerializedName("is_primary")
    private Integer isPrimary = 1;

    @Builder.Default
    @SerializedName("show_coordination_term")
    private Integer showCoordinationTerm = 1;

    @SerializedName("hrpac_coordination_scenario_stages")
    private List<HrpacCoordinationScenarioStage> hrpacCoordinationScenarioStages;
}
