package ru.t1.consulting.talentforce.api.schema.token;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.*;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class CreateOAuthClientReqModel {

    @NonNull
    @Builder.Default
    @JsonProperty("action")
    private String action = "Save";

    @NonNull
    @JsonProperty("allowed_grant_type")
    private String allowedGrantType;

    @NonNull
    @Builder.Default
    @JsonProperty("isDuplicate")
    private Boolean isDuplicate = false;

    @NonNull
    @Builder.Default
    @JsonProperty("module")
    private String module = "OAuth2Clients";

    @NonNull
    @JsonProperty("name")
    private String name;

    @NonNull
    @JsonProperty("new_secret")
    private String newSecret;

    @NonNull
    @Builder.Default
    @JsonProperty("offset")
    private String offset = "1";

    @NonNull
    @Builder.Default
    @JsonProperty("relateTo")
    private String relateTo = "OAuth2Clients";
}
