package ru.t1.consulting.talentforce.testdata.entitiesManager;

import io.qameta.allure.Step;
import lombok.Getter;
import lombok.SneakyThrows;
import org.apache.commons.codec.digest.DigestUtils;
import org.sql2o.Connection;
import ru.t1.consulting.talentforce.api.service.Login;
import ru.t1.consulting.talentforce.api.service.administration.Users;
import ru.t1.consulting.talentforce.api.service.user.UserAuthService;
import ru.t1.consulting.talentforce.config.TestConfig;
import ru.t1.consulting.talentforce.db.model.UserModel;
import ru.t1.consulting.talentforce.db.model.VacancyModel;
import ru.t1.consulting.talentforce.utils.DatabaseConnectionManager;

import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Base64;
import java.util.UUID;

import static com.sun.mail.util.ASCIIUtility.getBytes;
import static ru.t1.consulting.talentforce.utils.BooleanSmallintConverter.mapBooleanToSmallint;
import static ru.t1.consulting.talentforce.utils.extentions.UiTestExtension.idRoleAutoRecruiter;


public class UserManager extends DatabaseConnectionManager {

    public UserModel createUser(Roles role) {
        UserModel user = createUser();
        setupUser(user);
        return setRole(user, role);
    }

    @SneakyThrows
    public UserModel createUser(String idRole) {
        UserModel user = createUser();
        setupUser(user);
        return setRole(user, idRole);
    }

    private void setupUser(UserModel user) {
        new Login().authBack(user);
        new Users(user).saveTimeZone(user);
        new UserAuthService().clearCookie(user);
    }

    /**
     * Создание админа
     */
    public UserModel createAdmin() {
        UserModel user = createUser(idRoleAutoRecruiter);
        makeUserAnAdmin(user);
        return user;
    }


    @Step("Создание пользователя")
    public UserModel createUser() {
        String firstName = gtd.getRandomFirstNameEu();
        String lastName = gtd.getRandomLastNameEu();
        String idUser = gtd.generateRowId();

        UserModel userModel = UserModel.builder()
                .id(idUser)
                .user_name(firstName + lastName)
                .user_hash(DigestUtils.md5Hex("1"))
                .password("1")
                .system_generated_password(false)
                .pwd_last_changed(Timestamp.valueOf(LocalDateTime.now().minusHours(3)))
                .sugar_login(true)
                .first_name(firstName)
                .last_name(lastName)
                .is_admin(false)
                .external_auth_only(false)
                .receive_notifications(true)
                .date_entered(Timestamp.valueOf(LocalDateTime.now().minusHours(3)))
                .date_modified(Timestamp.valueOf(LocalDateTime.now().minusHours(3)))
                .modified_user_id("1")
                .created_by("1")
                .title(firstName + lastName)
                .phone_mobile(gtd.getPhoneTenNumber())
                .status("Active")
                .deleted(false)
                .portal_only(false)
                .show_on_employees(true)
                .is_group(false)
                .build();
        try (Connection connection = open()) {
            connection.createQuery("""
                            INSERT INTO users (id,user_name,user_hash,system_generated_password,pwd_last_changed,sugar_login,first_name,last_name,is_admin,external_auth_only,receive_notifications,
                            date_entered,date_modified,modified_user_id,created_by,title,phone_mobile,status,deleted,portal_only,show_on_employees,is_group)
                            values (:id,:user_name,:user_hash,:system_generated_password,:pwd_last_changed,:sugar_login,:first_name,:last_name,:is_admin,:external_auth_only,:receive_notifications,
                            :date_entered,:date_modified,:modified_user_id,:created_by,:title,:phone_mobile,:status,:deleted,:portal_only,:show_on_employees,:is_group)""")
                    .bind(userModel)
                    .executeUpdate();
            connection.commit();
        }
        setEmailAddress(userModel);
        System.out.println("ID/login сгенерированного пользователя: " + idUser + " / " + firstName + lastName);
        return userModel;
    }

    @Step("Создание пользователя")
    public UserModel createUser(UserModel createdBy) {
        String firstName = gtd.getRandomFirstNameEu();
        String lastName = gtd.getRandomLastNameEu();
        String idUser = gtd.generateRowId();

        UserModel userModel = UserModel.builder()
                .id(idUser)
                .user_name(firstName + lastName)
                .user_hash(DigestUtils.md5Hex("1"))
                .password("1")
                .system_generated_password(false)
                .pwd_last_changed(Timestamp.valueOf(LocalDateTime.now().minusHours(3)))
                .sugar_login(true)
                .first_name(firstName)
                .last_name(lastName)
                .is_admin(false)
                .external_auth_only(false)
                .receive_notifications(true)
                .date_entered(Timestamp.valueOf(LocalDateTime.now().minusHours(3)))
                .date_modified(Timestamp.valueOf(LocalDateTime.now().minusHours(3)))
                .modified_user_id(createdBy.getId())
                .created_by(createdBy.getId())
                .title(firstName + lastName)
                .phone_mobile(gtd.getPhoneTenNumber())
                .status("Active")
                .deleted(false)
                .portal_only(false)
                .show_on_employees(true)
                .is_group(false)
                .build();
        try (Connection connection = open()) {
            connection.createQuery("""
                            INSERT INTO users (id,user_name,user_hash,system_generated_password,pwd_last_changed,sugar_login,first_name,last_name,is_admin,external_auth_only,receive_notifications,
                            date_entered,date_modified,modified_user_id,created_by,title,phone_mobile,status,deleted,portal_only,show_on_employees,is_group)
                            values (:id,:user_name,:user_hash,:system_generated_password,:pwd_last_changed,:sugar_login,:first_name,:last_name,:is_admin,:external_auth_only,:receive_notifications,
                            :date_entered,:date_modified,:modified_user_id,:created_by,:title,:phone_mobile,:status,:deleted,:portal_only,:show_on_employees,:is_group)""")
                    .bind(userModel)
                    .executeUpdate();
            connection.commit();
        }
        setEmailAddress(userModel);
        new Login().login(userModel);
        System.out.println("ID/login сгенерированного пользователя: " + idUser + " / " + firstName + lastName);
        return userModel;
    }

    /**
     * Создать роль {name}
     */
    public String createRole(String name) {
        String idRole = UUID.randomUUID().toString();
        try (Connection connection = open()) {
            connection.createQuery("""
                            INSERT INTO acl_roles (id,date_entered,date_modified,modified_user_id,created_by,name,deleted)
                            values (:id,:date_entered,:date_modified,'1','1',:name,'0')""")
                    .addParameter("id", idRole)
                    .addParameter("date_entered", Timestamp.valueOf(LocalDateTime.now().minusHours(3)))
                    .addParameter("date_modified", Timestamp.valueOf(LocalDateTime.now().minusHours(3)))
                    .addParameter("name", name)
                    .executeUpdate();
            connection.commit();
        }
        System.out.println("ID сгенерированной роли: " + idRole);
        return idRole;
    }

    /**
     * Удалить значение поля в таблице "users"
     */
    public void deleteValue(UserModel user, String columnName) {
        try (Connection connection = open()) {
            connection.createQuery("UPDATE users SET " + columnName + " = null WHERE id=:userId")
                    .addParameter("userId", user.getId())
                    .executeUpdate();
            connection.commit();
        }
    }

    public UserModel setRole(UserModel user, Roles role) {
        String idRole = sql.getIDUserRole(role.getName());
        setRole(user, idRole);
        user.setRole_user_id(idRole);
        return user;
    }

    public UserModel setRole(UserModel user, String idRole) {
        setRole(user.getId(), idRole);
        user.setRole_user_id(idRole);
        return user;
    }

    @Step("Установить роль пользователя")
    public void setRole(final String idUser, String idRole) {
        try (Connection connection = open()) {
            connection.createQuery("UPDATE users SET role_user_id=:idRole WHERE id=:idUser;")
                    .addParameter("idRole", idRole)
                    .addParameter("idUser", idUser)
                    .executeUpdate();
            connection.createQuery("UPDATE acl_roles_users set deleted=1 WHERE user_id =:idUser;")
                    .addParameter("idUser", idUser)
                    .executeUpdate();
            connection.createQuery("""
                            INSERT INTO acl_roles_users (id,role_id,user_id,date_modified,deleted)
                            values (:id,:role_id,:user_id,:date_modified,:deleted);""")
                    .addParameter("id", UUID.randomUUID().toString())
                    .addParameter("role_id", idRole)
                    .addParameter("user_id", idUser)
                    .addParameter("date_modified", Timestamp.valueOf(LocalDateTime.now().minusHours(3)))
                    .addParameter("deleted", (short) 0)
                    .executeUpdate();
            connection.commit();
        }
    }

    @Step("Добавить еще одну роль пользователю")
    public void addAnotherRole(UserModel user, String idRole) {
        try (Connection connection = open()) {
            connection.createQuery("""
                            INSERT INTO acl_roles_users (id,role_id,user_id,date_modified,deleted)
                            values (:id,:role_id,:user_id,:date_modified,:deleted);""")
                    .addParameter("id", UUID.randomUUID().toString())
                    .addParameter("role_id", idRole)
                    .addParameter("user_id", user.getId())
                    .addParameter("date_modified", Timestamp.valueOf(LocalDateTime.now().minusHours(3)))
                    .addParameter("deleted", (short) 0)
                    .executeUpdate();
            connection.commit();
        }
    }

    /**
     * Включить/выключить исходящую почту для пользователя {userName}
     */
    public void enableOutboundEmail(final String userName, boolean enabled) {
        String idUser = sql.getSQLUsers().getIdUser(userName);
        String email = enabled ? "talent.force@yandex.ru" : "";
        String pass = Base64.getEncoder().encodeToString(getBytes("ncegbfywlsoysfhp"));

        try (Connection connection = open()) {
            connection.createQuery("""
                            UPDATE outbound_email SET smtp_from_name=:email,
                                                smtp_from_addr=:email,
                                                name=:email,
                                                mail_sendtype='SMTP',
                                                mail_smtptype='other',
                                                mail_smtpserver='smtp.yandex.ru',
                                                mail_smtpport='465',
                                                mail_smtpuser=:email,
                                                mail_smtpauth_req=1,
                                                mail_smtpssl=1,
                                                mail_smtppass =:pass
                                                WHERE user_id=:idUser""")
                    .addParameter("email", email)
                    .addParameter("pass", pass)
                    .addParameter("idUser", idUser)
                    .executeUpdate();
            connection.commit();
        }
    }

    /**
     * Настроить исходящую почту для пользователя {userName}
     */
    public void configureOutboundEmail(UserModel user) {
        String pass = Base64.getEncoder().encodeToString(getBytes("ncegbfywlsoysfhp"));
        try (Connection connection = open()) {
            connection.createQuery("""
                            INSERT INTO outbound_email (id, name, type, user_id, smtp_from_name, smtp_from_addr,
                            mail_sendtype, mail_smtptype, mail_smtpserver, mail_smtpport, mail_smtpuser,
                            mail_smtppass, mail_smtpauth_req, mail_smtpssl, deleted, mail_provider_chooser)
                            values (:id, :email, 'user', :userId, :email, :email, 'SMTP',
                            'other', 'smtp.yandex.ru', '465', :email, :pass, 1,1, 0, 'Yandex')""")
                    .addParameter("id", UUID.randomUUID().toString())
                    .addParameter("email", "talent.force@yandex.ru")
                    .addParameter("pass", pass)
                    .addParameter("userId", user.getId())
                    .executeUpdate();
            connection.commit();
        }
    }

    /**
     * Установить email пользователю
     */
    public void setEmailAddress(UserModel user) {
        try (Connection connection = open()) {
            String emailId = addEmailAddress("talent.force@yandex.ru");
            connection.createQuery("""
                            INSERT INTO email_addr_bean_rel
                            (id, email_address_id, bean_id, bean_module, primary_address, reply_to_address, date_created, date_modified, deleted)
                            VALUES
                            (:id, :email_address_id, :bean_id, 'Users', 0, 0, :date_created, :date_modified, 0);""")
                    .addParameter("id", gtd.generateRowId())
                    .addParameter("email_address_id", emailId)
                    .addParameter("bean_id", user.getId())
                    .addParameter("date_created", Timestamp.valueOf(LocalDateTime.now().minusHours(3)))
                    .addParameter("date_modified", Timestamp.valueOf(LocalDateTime.now().minusHours(3)))
                    .executeUpdate();
            connection.createQuery("UPDATE email_addr_bean_rel SET deleted=1 WHERE bean_id=:bean_id;")
                    .addParameter("bean_id", user.getId());
            connection.commit();
        }
    }

    /**
     * Добавить email (если такого не существует)
     */
    public String addEmailAddress(String email) {
        String emailId;
        try (Connection connection = open()) {
            emailId = connection.createQuery("""
                            SELECT id FROM email_addresses WHERE email_address=:email;""")
                    .addParameter("email", email)
                    .executeScalar(String.class);
            if (emailId == null || emailId.isEmpty()) {
                emailId = gtd.generateRowId();
                connection.createQuery("""
                                INSERT INTO email_addresses
                                (id,email_address,email_address_caps,invalid_email,opt_out,confirm_opt_in,date_created,date_modified,deleted)
                                VALUES
                                (:id, :email_address, :email_address_caps, 0, 0, 'confirmed-opt-in',:date, :date, 0);""")
                        .addParameter("id", emailId)
                        .addParameter("email_address", email)
                        .addParameter("email_address_caps", email.toUpperCase())
                        .addParameter("date", Timestamp.valueOf(LocalDateTime.now().minusHours(3)))
                        .executeUpdate();
                connection.commit();
            }
        }
        return emailId;
    }

    /**
     * Добавить пользователя в группу "Рекрутеры
     */
    public void addUserToUserGroup(String idUser) {
        if (!sql.getListOfGroupMembers("Рекрутеры").contains(idUser))
            try (Connection connection = open()) {
                connection.createQuery("""
                                INSERT INTO securitygroups_users (id,date_modified,deleted,securitygroup_id,user_id,noninheritable)
                                VALUES (gen_random_uuid(),CURRENT_TIMESTAMP,0,'d677db7a-d221-06ad-54fe-5ef08ee9f701',:idUser,0);""")
                        .addParameter("idUser", idUser)
                        .executeUpdate();
                connection.commit();
            }
    }

    @Step("Сделать пользователя админом")
    public void makeUserAnAdmin(UserModel user) {
        try (Connection connection = open()) {
            connection.createQuery("UPDATE users SET is_admin=1 WHERE id=:idUser")
                    .addParameter("idUser", user.getId())
                    .executeUpdate();
            connection.commit();
        }
    }

    @Step("Добавить уведомление по вакансии")
    public String addNotification(String idUser, VacancyModel vacancy, boolean isRead) {
        LocalDateTime date = LocalDateTime.now();
        String textNotification = "Вакансия [" + vacancy.getName() + "](" + TestConfig.config.url() + "/vacancies/" +
                vacancy.getId() + ") отменена";
        String textNotificationHtml = "<h2 style=\"font-family:Arial, Helvetica, sans-serif;font-size:18px;line-height:28.8px;" +
                "color:#444444;padding:0px;margin:0px;text-align:left;\"><span style=\"font-size:16px;font-family:Arial, " +
                "Helvetica, sans-serif;line-height:25.6px;color:rgb(68,68,68);padding:0px;margin:0px auto;\">" +
                "<span style=\"font-family:Arial, Helvetica, sans-serif;line-height:21.3333px;color:rgb(68,68,68);" +
                "padding:0px;margin:0px auto;font-size:14px;\">Вакансия</span> <span style=\"color:rgb(0,0,255);" +
                "font-family:Arial, Helvetica, sans-serif;line-height:22.4px;padding:0px;margin:0px auto;font-size:14px;\">" +
                "<a href=\"" + TestConfig.config.url() + "/vacancies/" + vacancy.getId() + "\" " +
                "style=\"font-family:Arial, Helvetica, sans-serif;line-height:22.4px;color:rgb(0,0,255);padding:0px;" +
                "margin:0px auto;font-size:14px;\">" + vacancy.getName() + "</a></span> <span style=\"font-family:Arial, Helvetica, sans-serif;" +
                "line-height:21.3333px;color:rgb(68,68,68);padding:0px;margin:0px auto;font-size:14px;\">отменена</span></span></h2>";
        try (Connection connection = open()) {
            connection.createQuery("""
                            INSERT INTO hrpac_notifications (id, name, date_entered, date_modified, modified_user_id,
                            created_by, description, deleted, assigned_user_id, is_read, sent_to_front,
                            description_html, user_id, template_id, aow_actions_id)
                            VALUES  (gen_random_uuid(),'',:date,:date,:idUser,:idUser,:textNotification,0,'',:isRead,0,
                            :textNotificationHtml,:idUser,'','')""")
                    .addParameter("idUser", idUser)
                    .addParameter("date", Timestamp.valueOf(date.minusHours(3)))
                    .addParameter("textNotification", textNotification)
                    .addParameter("isRead", mapBooleanToSmallint(isRead))
                    .addParameter("textNotificationHtml", textNotificationHtml)
                    .executeUpdate();
            connection.commit();
        }
        return date.format(DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm"));
    }

    public void deleteUser(UserModel user) {
        deleteUser(user.getId());
    }

    @Step("Удаление пользователя")
    public void deleteUser(String idUser) {
        try (Connection connection = beginTransaction()) {
            connection.createQuery("UPDATE users SET deleted=1 WHERE id=:idUser")
                    .addParameter("idUser", idUser)
                    .executeUpdate();
            connection.createQuery("UPDATE email_addr_bean_rel SET deleted=1 WHERE bean_id=:bean_id;")
                    .addParameter("bean_id", idUser)
                    .executeUpdate();
            connection.createQuery("UPDATE users_sessions SET active=0 WHERE user_id=:idUser;")
                    .addParameter("idUser", idUser)
                    .executeUpdate();
            connection.commit();
        }
    }

    @Step("Удаление роли")
    public void deleteRole(String idRole) {
        try (Connection connection = open()) {
            connection.createQuery("UPDATE acl_roles SET deleted=1 WHERE id=:idRole")
                    .addParameter("idRole", idRole)
                    .executeUpdate();
            connection.commit();
        }
    }

    public void deleteRoleByName(String roleName) {
        try (Connection connection = open()) {
            connection.createQuery("update acl_roles set deleted=1 WHERE name =:roleName")
                    .addParameter("roleName", roleName)
                    .executeUpdate();
            connection.commit();
        }
    }

    @Step("Создание пользователя")
    public void createOAuthClient(UserModel clientOwner) {
        String clientId = gtd.generateRowId();
        clientOwner.setClientId(clientId);
        clientOwner.setSecret("1");
        try (Connection connection = open()) {
            connection.createQuery("""
                            INSERT INTO oauth2clients (id,name,date_entered,date_modified,modified_user_id,created_by,description,deleted,secret,
                            is_confidential,allowed_grant_type,duration_value,duration_amount,duration_unit,assigned_user_id)
                            values (:id,:name,:date_entered,:date_modified,:modified_user_id,:created_by,:description,:deleted,:secret,
                            :is_confidential,:allowed_grant_type,:duration_value,:duration_amount,:duration_unit,:assigned_user_id)""")
                    .addParameter("id", clientOwner.getClientId())
                    .addParameter("name", "Token_" + clientOwner.getUser_name())
                    .addParameter("date_entered", Timestamp.valueOf(LocalDateTime.now().minusHours(3)))
                    .addParameter("date_modified", Timestamp.valueOf(LocalDateTime.now().minusHours(3)))
                    .addParameter("modified_user_id", clientOwner.getId())
                    .addParameter("created_by", clientOwner.getId())
                    .addParameter("description", "AT OAuth Token")
                    .addParameter("deleted", 0)
                    .addParameter("secret", DigestUtils.sha256Hex("1"))
                    .addParameter("is_confidential", 0)
                    .addParameter("allowed_grant_type", "password")
                    .addParameter("duration_value", 60)
                    .addParameter("duration_amount", 1)
                    .addParameter("duration_unit", "minute")
                    .addParameter("assigned_user_id", clientOwner.getId())
                    .executeUpdate();
            connection.commit();
        }
    }

    public void deleteOAuthClients() {
        try (Connection connection = open()) {
            connection.createQuery("update oauth2clients set deleted=1 WHERE description ='AT OAuth Token'")
                    .executeUpdate();
            connection.commit();
        }
    }


    @Getter
    public enum Roles {
        HIRING_MANAGER("Заказчик"),
        PROJECT_MANAGER("Менеджер проектов"),
        NEW_USER("Новый пользователь"),
        ADMINISTRATOR("Администратор"),
        RESOURCE_MANAGER("Ресурсный менеджер"),
        SPECTATOR("Наблюдатель"),
        SECURITY_EMPLOYEE("Сотрудник СБ"),
        RECRUITER_MANAGER("Руководитель рекрутера"),
        RECRUITER("Рекрутер"),
        AT_RECRUITER("AT_Recruiter"),
        LIST_CREATOR("Список_Создатель");

        private final String name;

        Roles(String name) {
            this.name = name;
        }
    }

}
