package ru.t1.consulting.talentforce.api.schema.user;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import jdk.jfr.Description;
import lombok.Data;
import lombok.EqualsAndHashCode;
import ru.t1.consulting.talentforce.utils.extentions.jackson.JsonOffsetDateTime;
import ru.t1.consulting.talentforce.utils.serializer.IntegerToBooleanDeserializer;

import java.time.OffsetDateTime;

@Data
@EqualsAndHashCode(callSuper = true)
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
public class UserAttributesRespModel extends UserAttributesReqModel {

    @Description("Хэш пользователя")
    @JsonProperty("user_hash")
    private String userHash;

    @Description("Признак генерации пароля системой")
    @JsonProperty("system_generated_password")
    @JsonDeserialize(using = IntegerToBooleanDeserializer.class)
    private Boolean systemGeneratedPassword;

    @Description("Признак админа")
    @JsonProperty("is_admin")
    @JsonDeserialize(using = IntegerToBooleanDeserializer.class)
    private Boolean isAdmin;

    @Description("Признак sugar login")
    @JsonProperty("sugar_login")
    @JsonDeserialize(using = IntegerToBooleanDeserializer.class)
    private Boolean sugarLogin;

    @Description("Дата изменения пароля")
    @JsonProperty("pwd_last_changed")
    @JsonSerialize(using = JsonOffsetDateTime.IsoDateTimeZoneS.class)
    @JsonDeserialize(using = JsonOffsetDateTime.IsoDateTimeZoneD.class)
    private OffsetDateTime pwdLastChanged;

    @Description("Признак получения нотификаций")
    @JsonProperty("receive_notifications")
    @JsonDeserialize(using = IntegerToBooleanDeserializer.class)
    private Boolean receiveNotifications;

    @Description("Дата входа")
    @JsonProperty("date_entered")
    @JsonSerialize(using = JsonOffsetDateTime.IsoDateTimeZoneS.class)
    @JsonDeserialize(using = JsonOffsetDateTime.IsoDateTimeZoneD.class)
    private OffsetDateTime dateEntered;

    @Description("Дата изменения")
    @JsonProperty("date_modified")
    @JsonSerialize(using = JsonOffsetDateTime.IsoDateTimeZoneS.class)
    @JsonDeserialize(using = JsonOffsetDateTime.IsoDateTimeZoneD.class)
    private OffsetDateTime dateModified;

    @Description("ID Пользователя, изменившего запись")
    @JsonProperty("modified_user_id")
    private String modifiedUserId;

    @Description("Имя Пользователя, изменившего запись")
    @JsonProperty("modified_by_name")
    private String modifiedByName;

    @Description("Имя Пользователя, создавшего запись")
    @JsonProperty("created_by")
    private String createdBy;

    @Description("Фото")
    @JsonProperty("photo")
    private String photo;

    @Description("Вопрос")
    @JsonProperty("UserType")
    private String userType;

    @Description("Признак удаления записи")
    @JsonProperty("deleted")
    @JsonDeserialize(using = IntegerToBooleanDeserializer.class)
    private Boolean deleted;

    @Description("Групповой пользователь")
    @JsonProperty("is_group")
    @JsonDeserialize(using = IntegerToBooleanDeserializer.class)
    private Boolean isGroup;

    @Description("Внешняя аутентификация")
    @JsonProperty("factor_auth")
    private String factorAuth;

    @Description("вопрос")
    @JsonProperty("factor_auth_interface")
    private String factorAuthInterface;

    @Description("Телеграмм")
    @JsonProperty("telegram")
    private String telegram;

    @Description("Код приложения Rabota ru")
    @JsonProperty("rabota_ru_application_id")
    private String rabotaRuApplicationId;

    @Description("Секрет приложения Rabota ru")
    @JsonProperty("rabota_ru_application_secret")
    private String rabotaRuApplicationSecret;

    @Description("Логин для Zarplata ru")
    @JsonProperty("zarplata_ru_log")
    private String zarplataRuLog;

    @Description("Пароль для Zarplata ru")
    @JsonProperty("zarplata_ru_pass")
    private String zarplataRuPass;

    @Description("")
    @JsonProperty("outlook_server")
    private String outlookServer;

    @Description("")
    @JsonProperty("outlook_login")
    private String outlookLogin;

    @Description("")
    @JsonProperty("outlook_password")
    private String outlookPassword;

    @Description("Код приложения Avito")
    @JsonProperty("avito_application_id")
    private String avitoApplicationId;

    @Description("Секрет приложения Avito")
    @JsonProperty("avito_application_secret")
    private String avitoApplicationSecret;

    @Description("ID приложения vk.com")
    @JsonProperty("vk_api_application_id")
    private String vkApiApplicationId;

    @Description("Защищённый ключ vk.com")
    @JsonProperty("vk_api_application_secret")
    private String vkApiApplicationSecret;

    @Description("Id роли пользователя")
    @JsonProperty("role_user_id")
    private String roleUserId;

    @Description("Наименование роли пользователя")
    @JsonProperty("role_user_name")
    private String roleUserName;

    @Description("Внешняя аутентификация")
    @JsonProperty("external_auth_only")
    @JsonDeserialize(using = IntegerToBooleanDeserializer.class)
    private Boolean externalAuthOnly;
}
