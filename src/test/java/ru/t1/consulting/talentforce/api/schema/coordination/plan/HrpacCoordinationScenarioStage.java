package ru.t1.consulting.talentforce.api.schema.coordination.plan;

import com.google.gson.annotations.SerializedName;
import lombok.*;

import java.util.List;

@Data
@Getter
@Setter
@Builder
public class HrpacCoordinationScenarioStage {

    @SerializedName("id")
    private String id;

    @NonNull
    @SerializedName("name")
    private String name;

    @SerializedName("execution_order")
    private String executionOrder;

    @SerializedName("operator")
    private String operator;

    @SerializedName("coordination_term")
    private String coordinationTerm;

    @SerializedName("hrpac_coordinators")
    private List<HrpacCoordinator> hrpacCoordinators;

}
