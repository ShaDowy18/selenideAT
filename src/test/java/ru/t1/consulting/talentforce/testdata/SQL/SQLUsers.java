package ru.t1.consulting.talentforce.testdata.SQL;

import io.qameta.allure.Step;
import org.sql2o.Connection;
import ru.t1.consulting.talentforce.db.model.UserModel;
import ru.t1.consulting.talentforce.pages.elements.modalwindows.FilterModalWindow;
import ru.t1.consulting.talentforce.pages.elements.modalwindows.SortingModalWindow;
import ru.t1.consulting.talentforce.utils.DatabaseConnectionManager;

import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public class SQLUsers extends DatabaseConnectionManager {


    /**
     * Получить модель админа (по умолчанию у админа id=1)
     */
    public UserModel getAdmin() {
        try (Connection connection = open()) {
            return connection.createQuery("SELECT * FROM users WHERE id='1' and deleted=0")
                    .executeAndFetch(UserModel.class).get(0);
        }
    }

    /**
     * Получить пользователя по ID: {userId}
     */
    public UserModel getUserById(final String idUSer) {
        try (Connection connection = open()) {
            return connection.createQuery("SELECT * FROM users WHERE id = :idUSer")
                    .addParameter("idUSer", idUSer)
                    .executeAndFetch(UserModel.class).get(0);
        }
    }

    public UserModel getUserByUserName(final String userName) {
        try (Connection connection = open()) {
            return connection.createQuery("SELECT * FROM users WHERE user_name = :userName")
                    .addParameter("userName", userName)
                    .executeAndFetch(UserModel.class).get(0);
        }
    }

    /**
     * Получить ID случайного активного пользователя
     */
    public String getRandomUser() {
        try (Connection connection = open()) {
            return connection.createQuery("SELECT id FROM users WHERE deleted=0 AND status='Active' AND user_name NOT IN('secretadmin') ORDER BY random() LIMIT 1;")
                    .executeScalarList(String.class).get(0);
        }
    }

    /**
     * Получить наименование роли по ее ID: {ID}
     */
    public String getRoleNameById(String idRole) {
        try {
            try (Connection connection = open()) {
                return connection.createQuery("SELECT name FROM acl_roles WHERE id=:idRole;")
                        .addParameter("idRole", idRole)
                        .executeScalarList(String.class).get(0);
            }
        } catch (NullPointerException | IndexOutOfBoundsException e) {
            return null;
        }
    }

    /**
     * Получить ID пользователя по имени учетной записи: {userName}
     */
    public String getIdUser(final String userName) {
        try (Connection connection = open()) {
            return connection.createQuery("SELECT id FROM users WHERE user_name = :userName")
                    .addParameter("userName", userName).executeScalarList(String.class).get(0);
        }
    }


    /**
     * Получить список пользователей по алфавиту
     */
    public List<String> getListUsers() {
        try (Connection connection = open()) {
            return connection.createQuery("""
                            SELECT * FROM users WHERE deleted=0 and user_name!='secretadmin' ORDER BY last_name ASC;""")
                    .executeAndFetch(UserModel.class)
                    .stream()
                    .map(elem -> elem.getLast_name() + " " + elem.getFirst_name())
                    .toList();
        }
    }

    /**
     * Получить список логинов пользователей с фильтром
     */
    public List<UserModel> getListUsersByFilter(FilterModalWindow.UserFilter field, String value) {
        try (Connection connection = open()) {
            value = "'%" + value + "%'";
            String sql = String.format("SELECT * FROM users u  WHERE CONCAT(%s) LIKE %s AND deleted=0 ORDER BY CONCAT(last_name,' ',first_name) LIMIT 25;", field.getDbName(), value);
            return connection.createQuery(sql)
                    .executeAndFetch(UserModel.class);
        }
    }

    /**
     * Получить список пользователей с сортировкой
     *
     * @param sortField - столбец по которому сортируется список
     * @param sortType  - тип сортировки (ASC - по возрастанию, DESC - по убыванию)
     */
    public List<UserModel> getListUsersBySorting(SortingModalWindow.SortField sortField, SortingModalWindow.SortType sortType) {
        try (Connection connection = open()) {
            String sql = String.format("SELECT * FROM users WHERE deleted = 0 AND user_name!='secretadmin' AND user_name!='etalonka' ORDER BY CONCAT(%s) %s LIMIT 25; ", sortField.getDbName(), sortType.getDbValue());
            return connection.createQuery(sql)
                    .executeAndFetch(UserModel.class);
        }
    }


    /**
     * Получить email пользователя
     */
    public String getUserEmail(UserModel user) {
        try (Connection connection = open()) {
            return connection.createQuery(""" 
                            SELECT ea.email_address FROM email_addresses ea
                            LEFT JOIN email_addr_bean_rel eabr ON eabr.email_address_id=ea.id
                            WHERE ea.deleted=0 AND eabr.deleted=0 AND eabr.bean_id=:bean_id;""")
                    .addParameter("bean_id", user.getId())
                    .executeScalar(String.class);
        }
    }

    @Step("Создать группу пользователей {groupName}")
    public String createUserGroup(String groupName) {
        String id = UUID.randomUUID().toString();
        try (Connection connection = beginTransaction()) {
            connection.createQuery("""
                            INSERT INTO securitygroups (id, name, date_entered, date_modified, modified_user_id,
                            created_by, deleted, assigned_user_id, noninheritable)
                            values (:id, :name, :date, :date, '1', '1', 0, '1', 0)""")
                    .addParameter("id", id)
                    .addParameter("date", Timestamp.valueOf(LocalDateTime.now().minusHours(3)))
                    .addParameter("name", groupName)
                    .executeUpdate();
            connection.commit();
        }
        return id;
    }

    @Step("Удалить группу пользователей {groupName}")
    public void deleteUserGroup(String groupName) {
        try (Connection connection = beginTransaction()) {
            connection.createQuery("update securitygroups set deleted=1 WHERE name =:groupName;")
                    .addParameter("groupName", groupName)
                    .executeUpdate();
            connection.commit();
        }
    }

    @Step("Удалить группу пользователей")
    public void deleteUserGroupById(String groupId) {
        try (Connection connection = beginTransaction()) {
            connection.createQuery("update securitygroups set deleted=1 WHERE id =:groupId;")
                    .addParameter("groupId", groupId)
                    .executeUpdate();
            connection.commit();
        }
    }

    /**
     * Установить окончание рабочего времени
     */
    public void setClosingHoursOfWork(String closingHours) {
        try (Connection connection = beginTransaction()) {
            connection.createQuery("UPDATE aobh_businesshours SET closing_hours=:closingHours")
                    .addParameter("closingHours", closingHours)
                    .executeUpdate();
            connection.commit();
        }
    }

    /**
     * Проверить, указана ли почта в профиле пользователя
     */
    public Boolean getEmailSet(UserModel user) {
        try {
            try (Connection connection = open()) {
                return !connection.createQuery("SELECT deleted FROM email_addr_bean_rel WHERE bean_id =:userId;")
                        .addParameter("userId", user.getId())
                        .executeScalar(Boolean.class);
            }
        } catch (NullPointerException e) {
            return false;
        }
    }

    /**
     * Получить ID роли пользователя по логину пользователя: {name}
     */
    public String getIDUserRoleByLoginUser(final String name) {
        try (Connection connection = open()) {
            return connection.createQuery("SELECT role_user_id FROM users WHERE user_name = :name;")
                    .addParameter("name", name)
                    .executeScalar(String.class);
        }
    }

    /**
     * Обновить создателя пользователя
     */
    public void setUserCreator(String userId, String creatorId) {
        try (Connection connection = open()) {
            connection.createQuery("update users set created_by=:creatorId where id =:userId;")
                    .addParameter("userId", userId)
                    .addParameter("creatorId", creatorId)
                    .executeUpdate();
            connection.commit();
        }
    }
}
