package ru.t1.consulting.talentforce.api.schema.coordination.plan;

import com.google.gson.annotations.SerializedName;
import lombok.*;

@Data
@Getter
@Setter
@Builder
public class HrpacCoordinator {

    @SerializedName("id")
    private String id;

    @Builder.Default
    @SerializedName("coordinator_type")
    private String coordinatorType = "user";

    @NonNull
    @SerializedName("coordinator_value")
    private String coordinatorValue;
}
