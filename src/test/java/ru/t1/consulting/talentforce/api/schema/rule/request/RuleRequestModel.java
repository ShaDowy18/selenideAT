package ru.t1.consulting.talentforce.api.schema.rule.request;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.*;

@Data
@Builder
@AllArgsConstructor
@RequiredArgsConstructor
@NoArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class RuleRequestModel {

    @NonNull
    @Builder.Default
    @JsonProperty("module")
    private String module = "HRPAC_FIELD_RULES";

    @JsonProperty("record")
    private String record;

    @NonNull
    @Builder.Default
    @JsonProperty("isDuplicate")
    private Boolean isDuplicate = false;

    @NonNull
    @JsonProperty("action")
    private String action;

    @NonNull
    @Builder.Default
    @JsonProperty("return_module")
    private String returnModule = "";

    @NonNull
    @Builder.Default
    @JsonProperty("return_action")
    private String returnAction = "";

    @NonNull
    @JsonProperty("offset")
    @Builder.Default
    private Integer offset = 1;

    @JsonProperty("assigned_user_id")
    private String assignedUserId;

    @JsonProperty("name")
    private String name;

    @Builder.Default
    @JsonProperty("activity")
    private String activity = "on";

    @Builder.Default
    @JsonProperty("conditions[0][id]")
    private String conditionId = "";

    @Builder.Default
    @JsonProperty("conditions[0][rule_id]")
    private String conditionRuleId = "";

    @JsonProperty("conditions[0][parent_module]")
    private String conditionParentModule;

    @JsonProperty("conditions[0][view_name]")
    private String conditionViewName;

    @JsonProperty("conditions[0][condition_type]")
    private String conditionConditionType;

    @JsonProperty("conditions[0][name]")
    private String conditionName;

    @Builder.Default
    @JsonProperty("actions[0][id]")
    private String actionId = "";

    @Builder.Default
    @JsonProperty("actions[0][rule_id]")
    private String actionRuleId = "";

    @JsonProperty("actions[0][action_type]")
    private String actionActionType;

    @JsonProperty("actions[0][operator_type]")
    private String actionOperatorType;

    @JsonProperty("actions[0][name]")
    private String actionName;
}
