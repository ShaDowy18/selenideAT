package ru.t1.consulting.talentforce.api.schema.role.request;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import jdk.jfr.Description;
import lombok.*;

@Data
@Builder
@AllArgsConstructor
@RequiredArgsConstructor
@NoArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class SaveRoleRequestModel {

    @NonNull
    @JsonProperty("action")
    @Builder.Default
    private String action = "Save";

    @NonNull
    @JsonProperty("module")
    @Builder.Default
    private String module = "ACLRoles";

    @NonNull
    @JsonProperty("relate_to")
    @Builder.Default
    private String relateTo = "ACLRoles";

    @NonNull
    @JsonProperty("return_module")
    @Builder.Default
    private String returnModule = "ACLRoles";

    @NonNull
    @JsonProperty("name")
    @Description("")
    private String name;

    @JsonProperty("description")
    private String description;

    @NonNull
    @JsonProperty("offset")
    @Builder.Default
    private Integer offset = 1;

    @NonNull
    @JsonProperty("isDuplicate")
    @Builder.Default
    private Boolean isDuplicate = false;

}
