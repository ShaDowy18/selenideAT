package ru.t1.consulting.talentforce.api.schema.token;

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
public class TokenRequestModel {

    @NonNull
    @JsonProperty("client_id")
    @Description("Идентификатор клиента в модуле OAuth2Clients TalentForce")
    private String clientId;

    @NonNull
    @JsonProperty("client_secret")
    @Description("Секретный ключ клиента в модуле OAuth2Clients TalentForce. Является сгенерированным значением SHA256.")
    private String clientSecret;

    @NonNull
    @JsonProperty("grant_type")
    @Description("Тип предоставляемого доступа.")
    private String grantType;

    @JsonProperty("username")
    @Description("Имя пользователя. Соответствует имени клиента OAuth2Clients TalentForce.")
    private String username;

    @JsonProperty("password")
    @Description("Пароль пользователя")
    private String password;
}