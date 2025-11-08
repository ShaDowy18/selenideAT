package ru.t1.consulting.talentforce.api.schema.stages;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.*;

import java.util.List;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor(force = true)
@JsonInclude(JsonInclude.Include.NON_NULL)
public class SLAData {

    @NonNull
    @JsonProperty("stage_template_id")
    private String stageTemplateId;

    @NonNull
    @JsonProperty("stage_id")
    private String stageId;

    @NonNull
    @JsonProperty("enable_sla")
    private Boolean enableSla;

    @NonNull
    @JsonProperty("sla_time")
    private Integer slaTime;

    @NonNull
    @JsonProperty("user_templates")
    private List<UserTemplate> userTemplates;

    @NonNull
    @JsonProperty("user_fields")
    private List<UserField> userFields;
}
