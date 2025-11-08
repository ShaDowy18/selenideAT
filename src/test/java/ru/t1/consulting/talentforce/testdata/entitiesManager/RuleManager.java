package ru.t1.consulting.talentforce.testdata.entitiesManager;

import io.qameta.allure.Step;
import org.sql2o.Connection;
import ru.t1.consulting.talentforce.utils.DatabaseConnectionManager;

import java.sql.Timestamp;
import java.time.LocalDateTime;

/**
 * Класс менеджер для работы с правилами
 */
public class RuleManager extends DatabaseConnectionManager {


    /**
     * Создать правило
     */
    @Step("Создание правила по скрытию полей для роли")
    public String createRule(String ruleName, String userIdOfCreator, String restrictRoleId) {
        Timestamp currentDate = Timestamp.valueOf(LocalDateTime.now().minusHours(3));
        String ruleId = createRule(ruleName, userIdOfCreator);
        addFieldActions(ruleId, userIdOfCreator, "role", restrictRoleId);
        addRuleCondition("main_email", userIdOfCreator, currentDate, ruleId);
        addRuleCondition("main_phone", userIdOfCreator, currentDate, ruleId);
        addRuleCondition("last_name", userIdOfCreator, currentDate, ruleId);
        addRuleCondition("first_name", userIdOfCreator, currentDate, ruleId);
        addRuleCondition("middle_name", userIdOfCreator, currentDate, ruleId);
        addRuleCondition("salary", userIdOfCreator, "HRPAC_CANDIDATES_RESUME", "detail", ruleId);
        addRuleCondition("communications", userIdOfCreator, currentDate, ruleId);
        addRuleCondition("means_of_communication_link", userIdOfCreator, currentDate, ruleId);
        addRuleCondition("communications_serch", userIdOfCreator, currentDate, ruleId);
        return ruleId;
    }

    @Step("Создание правила по скрытию")
    public String createRule(String ruleName, String userIdOfCreator) {
        Timestamp currentDate = Timestamp.valueOf(LocalDateTime.now().minusHours(3));
        String ruleId = gtd.generateRowId();
        try (Connection connection = open()) {
            connection.createQuery("""
                            INSERT INTO hrpac_field_rules (id, name, date_entered, date_modified, modified_user_id, created_by,
                            deleted, assigned_user_id, activity)
                            values (:id, :ruleName, :date_entered, :date_modified, :userId, :userId,
                            0, :userId, 'on')""")
                    .addParameter("id", ruleId)
                    .addParameter("ruleName", ruleName)
                    .addParameter("date_entered", currentDate)
                    .addParameter("date_modified", currentDate)
                    .addParameter("userId", userIdOfCreator)
                    .executeUpdate();
            connection.commit();
        }
        return ruleId;
    }

    @Step("Добавить условие скрытия")
    public void addFieldActions(String ruleId, String userIdOfCreator, String actionType, String value) {
        Timestamp currentDate = Timestamp.valueOf(LocalDateTime.now().minusHours(3));
        try (Connection connection = open()) {
            connection.createQuery("""
                            INSERT INTO hrpac_field_actions (id, name, date_entered, date_modified, modified_user_id, created_by,
                            deleted, assigned_user_id, action_type, operator_type, rule_id)
                            values (:id, :name, :date_entered, :date_modified, :userId, :userId,
                            0, :userId, :action_type, '=', :ruleId)""")
                    .addParameter("id", gtd.generateRowId())
                    .addParameter("name", value)
                    .addParameter("date_entered", currentDate)
                    .addParameter("date_modified", currentDate)
                    .addParameter("ruleId", ruleId)
                    .addParameter("userId", userIdOfCreator)
                    .addParameter("action_type", actionType)
                    .executeUpdate();
            connection.commit();
        }
    }

    /**
     * Создать условие правила
     */
    public void addRuleCondition(String conditionName, String userId, Timestamp currentDate, String module, String type,
                                 String conditionType, String ruleId) {
        try (Connection connection = open()) {
            connection.createQuery("""
                            INSERT INTO hrpac_field_conditions (id, name, date_entered, date_modified, modified_user_id, created_by,
                            deleted, assigned_user_id, parent_module, view_name, condition_type, rule_id)
                            values (:id, :name, :date_entered,:date_modified,:userId,:userId,
                            '0', :userId, :module, :type, :conditionType, :ruleId)""")
                    .addParameter("id", gtd.generateRowId())
                    .addParameter("name", conditionName)
                    .addParameter("date_entered", currentDate)
                    .addParameter("date_modified", currentDate)
                    .addParameter("ruleId", ruleId)
                    .addParameter("userId", userId)
                    .addParameter("module", module)
                    .addParameter("type", type)
                    .addParameter("conditionType", conditionType)
                    .executeUpdate();
            connection.commit();
        }
    }

    public void addRuleCondition(String conditionName, String userId, Timestamp currentDate, String ruleId) {
        addRuleCondition(conditionName, userId, currentDate, "HRPAC_CANDIDATES", "detail", "field", ruleId);
    }

    public void addRuleCondition(String conditionName, String userId, String module, String type, String ruleId) {
        addRuleCondition(conditionName, userId, module, type, "field", ruleId);
    }

    public void addRuleCondition(String conditionName, String userId, String module, String type, String conditionType, String ruleId) {
        Timestamp currentDate = Timestamp.valueOf(LocalDateTime.now().minusHours(3));
        addRuleCondition(conditionName, userId, currentDate, module, type, conditionType, ruleId);
    }

    @Step("Деактивировать правило")
    public void deactivateRule(String ruleId) {
        try (Connection connection = open()) {
            connection.createQuery("UPDATE hrpac_field_rules SET activity='off' WHERE id=:ruleId")
                    .addParameter("ruleId", ruleId)
                    .executeUpdate();
            connection.commit();
        }
    }

    /**
     * Удалить правило
     */
    public void deleteRule(String ruleName) {
        try (Connection connection = open()) {
            connection.createQuery("update hrpac_field_rules set deleted = 1 WHERE name =:ruleName;")
                    .addParameter("ruleName", ruleName)
                    .executeUpdate();
            connection.createQuery("update hrpac_field_actions set deleted = 1 WHERE rule_id =(SELECT id FROM hrpac_field_rules WHERE name =:ruleName);")
                    .addParameter("ruleName", ruleName)
                    .executeUpdate();
            connection.createQuery("update hrpac_field_conditions set deleted = 1 WHERE rule_id =(SELECT id FROM hrpac_field_rules WHERE name =:ruleName);")
                    .addParameter("ruleName", ruleName)
                    .executeUpdate();
            connection.commit();

        }
    }

    public void deleteRuleCondition(String ruleId, String conditionName) {
        try (Connection connection = open()) {
            connection.createQuery("update hrpac_field_conditions set deleted = 1 WHERE rule_id =:ruleId and name =:conditionName;")
                    .addParameter("ruleId", ruleId)
                    .addParameter("conditionName", conditionName)
                    .executeUpdate();
            connection.commit();
        }
    }
}
