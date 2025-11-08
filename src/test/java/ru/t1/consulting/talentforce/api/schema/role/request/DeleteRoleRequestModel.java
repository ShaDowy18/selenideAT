package ru.t1.consulting.talentforce.api.schema.role.request;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.*;

@Data
@Builder
@AllArgsConstructor
@RequiredArgsConstructor
@NoArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class DeleteRoleRequestModel {

    @NonNull
    @Builder.Default
    @JsonProperty("action")
    private String action = "Delete";

    @NonNull
    @Builder.Default
    @JsonProperty("button")
    private String button = "Удалить ";

    @NonNull
    @Builder.Default
    @JsonProperty("module")
    private String module = "ACLRoles";

    @NonNull
    @JsonProperty("record")
    private String record;

    @NonNull
    @Builder.Default
    @JsonProperty("return_action")
    private String returnAction = "index";

    @NonNull
    @Builder.Default
    @JsonProperty("return_module")
    private String returnModule = "ACLRoles";

    @JsonProperty("return_record")
    private String returnRecord;
}
