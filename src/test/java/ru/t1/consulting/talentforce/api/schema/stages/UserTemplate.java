package ru.t1.consulting.talentforce.api.schema.stages;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.*;
import lombok.experimental.SuperBuilder;


@Data
@SuperBuilder
@AllArgsConstructor
@NoArgsConstructor(force = true)
@EqualsAndHashCode(callSuper = true)
@JsonInclude(JsonInclude.Include.NON_NULL)
public class UserTemplate extends UserField {

    @NonNull
    @JsonProperty("template_id")
    private String templateId;

    @NonNull
    @JsonProperty("template_name")
    private String templateName;

    @JsonProperty("id")
    private Integer id;
}
