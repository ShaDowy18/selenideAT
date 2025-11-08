package ru.t1.consulting.talentforce.api.schema.user;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import jdk.jfr.Description;
import lombok.*;
import ru.t1.consulting.talentforce.utils.serializer.BooleanToIntegerSerializer;
import ru.t1.consulting.talentforce.utils.serializer.IntegerToBooleanDeserializer;

import java.util.ArrayList;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
public class UserAttributesReqModel {

    @NonNull
    @Description("User Name")
    @JsonProperty("user_name")
    private String userName;

    @NonNull
    @Description("Признак генерации пароля системой")
    @JsonProperty("system_generated_password")
    @JsonSerialize(using = BooleanToIntegerSerializer.class)
    private Boolean systemGeneratedPassword;

    @Description("Имя")
    @JsonProperty("first_name")
    private String firstName;

    @Description("Отчество")
    @JsonProperty("middle_name")
    private String middleName;

    @Description("Фамилия")
    @JsonProperty("last_name")
    private String lastName;

    @Description("Полное имя")
    @JsonProperty("full_name")
    private String fullName;

    @Description("Отображаемое имя")
    @JsonProperty("name")
    private String name;

    @NonNull
    @Description("Признак админа")
    @JsonProperty("is_admin")
    @JsonSerialize(using = BooleanToIntegerSerializer.class)
    private Boolean isAdmin;

    @Description("Внешняя аутентификация")
    @JsonProperty("external_auth_only")
    @JsonSerialize(using = BooleanToIntegerSerializer.class)
    private Boolean externalAuthOnly;

    @Description("Должность")
    @JsonProperty("title")
    private String title;

    @Description("Мобильный телефон")
    @JsonProperty("phone_mobile")
    private String phoneMobile;

    @Description("Рабочий телефон")
    @JsonProperty("phone_work")
    private String phoneWork;

    @NonNull
    @Description("Статус")
    @JsonProperty("status")
    private String status;

    @NonNull
    @Description("Email")
    @JsonProperty("email1")
    private String email1;

    @Description("Логин у входящих Email")
    @JsonProperty("inbound_email_email_user")
    private String inboundEmailEmailUser;

    @Description("Пароль у входящих Email")
    @JsonProperty("inbound_email_email_password")
    private String inboundEmailEmailPassword;

    @Description("Сервер входящей почты")
    @JsonProperty("inbound_email_server_url")
    private String inboundEmailServerUrl;

    @Description("SSL у входящих Email")
    @JsonProperty("inbound_email_ssl_enabled")
    private String inboundEmailSslEnabled;

    @Description("Порт у входящих Email")
    @JsonProperty("inbound_email_port")
    private String inboundEmailPort;

    @Description("Проверяемые папки (входящие)")
    @JsonProperty("inbound_email_mailbox")
    private ArrayList<String> inboundEmailMailbox;

    @Description("Проверяемые папки (исходящие)")
    @JsonProperty("inbound_email_mailbox_outbound")
    private ArrayList<String> inboundEmailMailboxOutbound;

    @Description("Признак Сохранять Отправленные")
    @JsonProperty("inbound_email_save_sent")
    @JsonSerialize(using = BooleanToIntegerSerializer.class)
    @JsonDeserialize(using = IntegerToBooleanDeserializer.class)
    private Boolean inboundEmailSaveSent;

    @Description("Учётная запись для исходящей почты")
    @JsonProperty("outbound_email_name")
    private String outboundEmailName;

    @Description("Почтовая служба")
    @JsonProperty("outbound_email_email_provider_chooser")
    private String outboundEmailEmailProviderChooser;

    @Description("Имя отправителя")
    @JsonProperty("outbound_email_smtp_from_name")
    private String outboundEmailSmtpFromName;

    @Description("Адрес отправителя")
    @JsonProperty("outbound_email_smtp_from_addr")
    private String outboundEmailSmtpFromAddr;

    @Description("SMTP-сервер")
    @JsonProperty("outbound_email_mail_smtpserver")
    private String outboundEmailMailSmtpserver;

    @Description("SMTP-порт")
    @JsonProperty("outbound_email_mail_smtpport")
    private String outboundEmailMailSmtpport;

    @Description("Использовать SMTP")
    @JsonProperty("outbound_email_mail_smtpauth_req")
    @JsonSerialize(using = BooleanToIntegerSerializer.class)
    @JsonDeserialize(using = IntegerToBooleanDeserializer.class)
    private Boolean outboundEmailMailSmtpauthReq;

    @Description("Включить SSL/TLS")
    @JsonProperty("outbound_email_mail_smtpssl")
    private Integer outboundEmailMailSmtpssl;

    @Description("SMTP пользователь")
    @JsonProperty("outbound_email_mail_smtpuser")
    private String outboundEmailMailSmtpuser;

    @Description("SMTP пароль")
    @JsonProperty("outbound_email_mail_smtppass")
    private String outboundEmailMailSmtppass;
}
