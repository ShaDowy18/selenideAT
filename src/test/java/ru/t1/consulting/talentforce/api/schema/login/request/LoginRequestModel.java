package ru.t1.consulting.talentforce.api.schema.login.request;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NonNull;

@Data
@Builder
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class LoginRequestModel {

    @NonNull
    @Builder.Default
    @JsonProperty("module")
    private String module = "Users";

    @NonNull
    @Builder.Default
    @JsonProperty("action")
    private String action = "Authenticate";

    @NonNull
    @JsonProperty("user_name")
    private String userName;

    @NonNull
    @JsonProperty("username_password")
    private String usernamePassword;

    @NonNull
    @Builder.Default
    @JsonProperty("force")
    private String force = "true";

    @NonNull
    @Builder.Default
    @JsonProperty("code")
    private String code = "undefined";
}
