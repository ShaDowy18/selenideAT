package ru.t1.consulting.talentforce.db.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.sql.Timestamp;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class UserModel {
    private String id;
    private String user_name;
    private String user_hash;
    private Boolean system_generated_password;
    private Timestamp pwd_last_changed;
    private String authenticate_id;
    private Boolean sugar_login;
    private String first_name;
    private String last_name;
    private Boolean is_admin;
    private Boolean external_auth_only;
    private Boolean receive_notifications;
    private String description;
    private Timestamp date_entered;
    private Timestamp date_modified;
    private String modified_user_id;
    private String created_by;
    private String title;
    private String photo;
    private String department;
    private String phone_home;
    private String phone_mobile;
    private String phone_work;
    private String phone_other;
    private String phone_fax;
    private String status;
    private String address_street;
    private String address_city;
    private String address_state;
    private String address_country;
    private String address_postalcode;
    private Boolean deleted;
    private Boolean portal_only;
    private Boolean show_on_employees;
    private String employee_status;
    private String messenger_id;
    private String messenger_type;
    private String reports_to_id;
    private Boolean is_group;
    private Boolean factor_auth;
    private String factor_auth_interface;
    private String telegram;
    private String rabota_ru_application_id;
    private String rabota_ru_application_secret;
    private String zarplata_ru_log;
    private String zarplata_ru_pass;
    private String avito_application_id;
    private String avito_application_secret;
    private String outlook_login;
    private String outlook_password;
    private String vk_api_application_id;
    private String vk_api_application_secret;
    private String role_user_id;
    private String middle_name;
    private String response_invite_text;
    private String response_refuse_text;
    private String outlook_server;
    private String signature;
    private Boolean first_login;
    private String phone;
    private String role_ids_val;
    private Boolean show_my_telegram_conversations;
    private String portal_user_id;
    private String mango_id;
    private String bi_user_id;

    private String password;
    private String key;
    private String clientId;
    private String secret;
}