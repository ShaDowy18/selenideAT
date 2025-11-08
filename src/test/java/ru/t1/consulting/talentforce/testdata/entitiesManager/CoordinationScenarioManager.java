package ru.t1.consulting.talentforce.testdata.entitiesManager;


import io.qameta.allure.Step;
import lombok.Getter;
import org.sql2o.Connection;
import ru.t1.consulting.talentforce.db.model.UserModel;
import ru.t1.consulting.talentforce.utils.DatabaseConnectionManager;

import java.sql.Timestamp;
import java.time.LocalDateTime;

import static ru.t1.consulting.talentforce.testdata.entitiesManager.CoordinationScenarioManager.RelatedEntry.*;
import static ru.t1.consulting.talentforce.utils.BooleanSmallintConverter.mapBooleanToSmallint;

/**
 * Класс для создания и управления сценариями согласования заявок на вакансию
 */
public class CoordinationScenarioManager extends DatabaseConnectionManager {


    public static CoordinationScenarioManager getInstance() {
        return CoordinationScenarioManager.Holder.HOLDER_INSTANCE;
    }

    /**
     * Создать основной сценарий согласования (1 этап без даты)
     */
    public void createScenario(String scenarioName, String userId, UserModel recruiter) {
        String scenarioId = createScenario(scenarioName, userId, true);
        String scenarioStageId = createScenarioStage("Автотестовый первый этап", userId, 0, scenarioId);
        addCoordinator(userId, CoordinationType.USER, recruiter.getId(), scenarioStageId);
    }

    /**
     * Создать основной сценарий согласования (1 этап с датой @param - term)
     */
    public void createScenario(String scenarioName, String userId, UserModel recruiter, int term) {
        String scenarioId = createScenario(scenarioName, userId, true);
        setTerm(scenarioId);
        String scenarioStageId = createScenarioStage("Автотестовый первый этап", userId, 0, Operator.AND, term, scenarioId);
        addCoordinator(userId, CoordinationType.USER, recruiter.getId(), scenarioStageId);
    }

    /**
     * Создать основной сценарий согласования (2 этап, с разными типами согласующих и сроком согласования)
     */
    public void createScenarioWithTwoStages(String scenarioName, String userId, UserModel recruiter, int term1, int term2) {
        String scenarioId = createScenario(scenarioName, userId, true);
        setTerm(scenarioId);
        String scenarioStageId = createScenarioStage("Автотестовый первый этап", userId, 0, Operator.AND, term1, scenarioId);
        addCoordinator(userId, CoordinationType.USER, recruiter.getId(), scenarioStageId);

        scenarioStageId = createScenarioStage("Автотестовый второй этап", userId, 1, Operator.OR, term2, scenarioId);
        addCoordinator(userId, PROJECT_DIRECTOR, scenarioStageId);
        addCoordinator(userId, LINE_MANAGER, scenarioStageId);
    }

    /**
     * Создать основной сценарий согласования (6 этапов, с разными типами согласующих и сроком согласования)
     */
    public void createScenarioSixStages(String scenarioName, String userId, UserModel recruiter, int term1, int term2) {
        String scenarioId = createScenario(scenarioName, userId, true);
        setTerm(scenarioId);

        String scenarioStageId = createScenarioStage("Автотестовый первый этап", userId, 0, Operator.AND, term1, scenarioId);
        addCoordinator(userId, CoordinationType.USER, recruiter.getId(), scenarioStageId);

        scenarioStageId = createScenarioStage("Автотестовый второй этап", userId, 1, Operator.OR, term2, scenarioId);
        addCoordinator(userId, PROJECT_DIRECTOR, scenarioStageId);
        addCoordinator(userId, LINE_MANAGER, scenarioStageId);
        addCoordinator(userId, DIRECTOR_BU, scenarioStageId);
        addCoordinator(userId, ASSIGNED_USER, scenarioStageId);
        addCoordinator(userId, HR_BP, scenarioStageId);

        scenarioStageId = createScenarioStage("Автотестовый третий этап", userId, 1, Operator.OR, term2, scenarioId);
        addCoordinator(userId, PROJECT_DIRECTOR, scenarioStageId);
        addCoordinator(userId, LINE_MANAGER, scenarioStageId);
        addCoordinator(userId, DIRECTOR_BU, scenarioStageId);
        addCoordinator(userId, ASSIGNED_USER, scenarioStageId);
        addCoordinator(userId, HR_BP, scenarioStageId);

        scenarioStageId = createScenarioStage("Автотестовый четвертый этап", userId, 1, Operator.OR, term2, scenarioId);
        addCoordinator(userId, PROJECT_DIRECTOR, scenarioStageId);
        addCoordinator(userId, LINE_MANAGER, scenarioStageId);
        addCoordinator(userId, DIRECTOR_BU, scenarioStageId);
        addCoordinator(userId, ASSIGNED_USER, scenarioStageId);
        addCoordinator(userId, HR_BP, scenarioStageId);

        scenarioStageId = createScenarioStage("Автотестовый пятый этап", userId, 1, Operator.OR, term2, scenarioId);
        addCoordinator(userId, PROJECT_DIRECTOR, scenarioStageId);
        addCoordinator(userId, LINE_MANAGER, scenarioStageId);
        addCoordinator(userId, DIRECTOR_BU, scenarioStageId);
        addCoordinator(userId, ASSIGNED_USER, scenarioStageId);
        addCoordinator(userId, HR_BP, scenarioStageId);

        scenarioStageId = createScenarioStage("Автотестовый шестой этап", userId, 1, Operator.OR, term2, scenarioId);
        addCoordinator(userId, PROJECT_DIRECTOR, scenarioStageId);
        addCoordinator(userId, LINE_MANAGER, scenarioStageId);
        addCoordinator(userId, DIRECTOR_BU, scenarioStageId);
        addCoordinator(userId, ASSIGNED_USER, scenarioStageId);
        addCoordinator(userId, HR_BP, scenarioStageId);
    }

    /**
     * Создать основной сценарий согласования (2 этап, с разными типами согласующих и сроком согласования)
     */
    public void createScenarioWithTwoStages(String scenarioName, String userId, UserModel recruiter) {
        createScenarioWithTwoStages(scenarioName, userId, recruiter, 2, 4);
    }

    public void createScenarioWithTwoStages(String scenarioName, String userId) {
        UserModel recruiter = sql.getSQLUsers().getAdmin();
        createScenarioWithTwoStages(scenarioName, userId, recruiter, 2, 4);
    }

    /**
     * Создать этап с двумя согласующими - рекрутер и нанимающий менеджер
     */
    public void addStageWithTwoCoordinators(String stageName, String scenarioId, String userId, UserModel recruiter, int number, Operator operator) {
        String manager = sql.getSQLUsers().getAdmin().getId();
        String scenarioStageId = createScenarioStage(stageName, userId, number, operator, null, scenarioId);
        addCoordinator(userId, recruiter.getId(), scenarioStageId);
        addCoordinator(userId, manager, scenarioStageId);
    }

    /**
     * Создать этап с одним согласующим - рекрутер
     */
    public void addStageWithOneCoordinators(String stageName, String scenarioId, String userId, UserModel recruiter, int number, Operator operator) {
        String scenarioStageId = createScenarioStage(stageName, userId, number, operator, null, scenarioId);
        addCoordinator(userId, recruiter.getId(), scenarioStageId);
    }

    public void addStageWithOneCoordinators(String stageName, String scenarioId, String userId, int number, Operator operator) {
        String adminID = sql.getSQLUsers().getAdmin().getId();
        String scenarioStageId = createScenarioStage(stageName, userId, number, operator, null, scenarioId);
        addCoordinator(userId, adminID, scenarioStageId);
    }

    /**
     * Создать этапа сценария согласования
     */
    public String createScenarioStage(String scenarioStageName, String userId, int number, String scenarioId) {
        return createScenarioStage(scenarioStageName, userId, number, Operator.AND, null, scenarioId);
    }

    /**
     * Добавить согласующего в этап согласования - пользователя
     */
    public void addCoordinator(String userId, String coordinatorId, String scenarioStageId) {
        addCoordinator(userId, CoordinationType.USER, coordinatorId, scenarioStageId);
    }

    /**
     * Добавить согласующего в этап согласования - по связанной записи
     */
    public void addCoordinator(String userId, RelatedEntry relatedEntry, String scenarioStageId) {
        addCoordinator(userId, CoordinationType.RELATED, relatedEntry.entryValue, scenarioStageId);
    }

    /**
     * Создать сценарий согласования
     */
    @Step("Создание сценария согласования")
    public synchronized String createScenario(String scenarioName, String userIdOfCreator, boolean primary) {
        Timestamp currentDate = Timestamp.valueOf(LocalDateTime.now().minusHours(3));
        String scenarioId = gtd.generateRowId();
        try (Connection connection = beginTransaction()) {
            connection.createQuery("""
                            INSERT INTO hrpac_coordination_scenarios (id, name, date_entered, date_modified, modified_user_id,
                            created_by, deleted, entity_type, is_primary, show_coordination_term)
                            values (:id, :name, :date_entered, :date_modified, :userId, :userId,
                            0, 'HRPAC_COORDINATION_REQUESTS', :is_primary, 0)""")
                    .addParameter("id", scenarioId)
                    .addParameter("name", scenarioName)
                    .addParameter("date_entered", currentDate)
                    .addParameter("date_modified", currentDate)
                    .addParameter("userId", userIdOfCreator)
                    .addParameter("is_primary", mapBooleanToSmallint(primary))
                    .executeUpdate();
            connection.commit();
        }
        return scenarioId;
    }

    /**
     * Создать этапа сценария согласования
     */
    public String createScenarioStage(String scenarioStageName, String userId, int number, Operator operator, Integer term, String scenarioId) {
        String scenarioStageId = gtd.generateRowId();
        Timestamp currentDate = Timestamp.valueOf(LocalDateTime.now().minusHours(3));
        try (Connection connection = beginTransaction()) {
            connection.createQuery("""
                            INSERT INTO hrpac_coordination_scenario_stages (id, name, date_entered, date_modified, modified_user_id,
                            created_by, deleted, execution_order, operator, coordination_term,  hrpac_coordination_scenario_id)
                            values (:id, :name, :date_entered, :date_modified, :userId, :userId,
                            0, :execution_order, :operator, :coordination_term, :hrpac_coordination_scenario_id)""")
                    .addParameter("id", scenarioStageId)
                    .addParameter("name", scenarioStageName)
                    .addParameter("date_entered", currentDate)
                    .addParameter("date_modified", currentDate)
                    .addParameter("userId", userId)
                    .addParameter("execution_order", number)
                    .addParameter("operator", operator.operator)
                    .addParameter("coordination_term", term)
                    .addParameter("hrpac_coordination_scenario_id", scenarioId)
                    .executeUpdate();
            connection.commit();
        }
        return scenarioStageId;
    }

    /**
     * Добавить согласующего в этап согласования
     */
    public void addCoordinator(String userId, CoordinationType type, String coordinatorValue, String scenarioStageId) {
        Timestamp currentDate = Timestamp.valueOf(LocalDateTime.now().minusHours(3));
        try (Connection connection = beginTransaction()) {
            connection.createQuery("""
                            INSERT INTO hrpac_coordinators (id, name, date_entered, date_modified, modified_user_id,
                            created_by, deleted, assigned_user_id, coordinator_type, coordinator_value,
                            hrpac_coordination_scenario_stage_id)
                            values (:id, '', :date_entered, :date_modified, :userId, :userId,
                            0, '', :coordinator_type, :coordinator_value,
                            :hrpac_coordination_scenario_stage_id)""")
                    .addParameter("id", gtd.generateRowId())
                    .addParameter("date_entered", currentDate)
                    .addParameter("date_modified", currentDate)
                    .addParameter("userId", userId)
                    .addParameter("coordinator_type", type.coordinationType)
                    .addParameter("coordinator_value", coordinatorValue)
                    .addParameter("hrpac_coordination_scenario_stage_id", scenarioStageId)
                    .executeUpdate();
            connection.commit();
        }
    }

    /**
     * Деактивировать основной сценарий согласования
     */
    public void setTerm(String scenarioId) {
        try (Connection connection = open()) {
            connection.createQuery("""
                            UPDATE hrpac_coordination_scenarios SET show_terms = 1, show_coordination_term = 1
                             WHERE id=:id""")
                    .addParameter("id", scenarioId)
                    .executeUpdate();
            connection.commit();
        }
    }

    /**
     * Деактивировать основной сценарий согласования
     */
    public void inactiveMainCoordinationScenario(EntityType type) {
        try (Connection connection = open()) {
            connection.createQuery("""
                            UPDATE hrpac_coordination_scenarios SET is_primary = 0 WHERE
                             entity_type=:type
                             AND name LIKE 'Основной%';""")
                    .addParameter("type", type.getValue())
                    .executeUpdate();
            connection.commit();
        }
    }

    /**
     * Активировать основной сценарий согласования
     */
    public void activeMainCoordinationScenario(EntityType type) {
        scenarioManager.deleteScenario();
        scenarioManager.deleteStages();
        try (Connection connection = open()) {
            connection.createQuery("""
                            UPDATE hrpac_coordination_scenarios SET is_primary = 1 WHERE
                             entity_type=:type
                             AND name LIKE 'Основной%';""")
                    .addParameter("type", type.getValue())
                    .executeUpdate();
            connection.commit();
        }
    }

    /**
     * Удалить автотестовый сценарий согласования
     */
    public synchronized void deleteScenario() {
        try (Connection connection = open()) {
            connection.createQuery("UPDATE hrpac_coordination_scenarios SET deleted = 1  WHERE name LIKE 'Автотестовый%' OR name LIKE 'AT_%';")
                    .executeUpdate();
            connection.commit();
        }
    }

    /**
     * Удалить этапы согласования АТ
     */
    public synchronized void deleteStages() {
        try (Connection connection = open()) {
            connection.createQuery("""
                            update
                            	hrpac_coordination_scenario_stages
                            set
                            	deleted = 1
                            where
                            	name like 'Автотестовый%'
                            	or name like 'AT%';""")
                    .executeUpdate();
            connection.createQuery("""
                            update
                            	hrpac_coordination_stages
                            set
                            	deleted = 1
                            where
                            	name like 'Автотестовый%'
                            	or name like 'AT%';""")
                    .executeUpdate();
            connection.commit();

        }
    }

    public enum CoordinationType {
        USER("user"),
        RELATED("related");

        final String coordinationType;

        CoordinationType(String coordinationType) {
            this.coordinationType = coordinationType;
        }
    }

    @Getter
    public enum RelatedEntry {
        LINE_MANAGER("Линейный руководитель", "line_manager_id"),
        HR_BP("HR BP", "hr_bp_ids"),
        CB_EMPLOYEE("Сотрудник C&B", "cb_employee_ids"),
        SPECTATORS("Наблюдатели", "spectators_ids"),
        ASSIGNED_USER("Рекрутер", "assigned_user_id"),
        TECHNICAL_EXPERTS("Технические эксперты", "technical_experts_ids"),
        DIRECTOR_BU("Директор БЮ/Зам. директора БЮ", "user_id1_c"),
        PROJECT_DIRECTOR("Директор проекта/Руководитель проекта", "user_id_c"),
        ADDITIONAL_ASSIGNED("Дополнительные рекрутеры", "additional_assigned_ids"),
        ADDITIONAL_MANAGERS("Дополнительные менеджеры", "additional_managers_ids");

        final String entryName;
        final String entryValue;

        RelatedEntry(String entryName, String entryValue) {
            this.entryName = entryName;
            this.entryValue = entryValue;
        }

    }

    @Getter
    public enum Operator {
        OR("Любой из этапа", "OR"),
        AND("Каждый из этапа", "AND");

        private final String operator;
        private final String operatorName;

        Operator(String operatorName, String operator) {
            this.operatorName = operatorName;
            this.operator = operator;
        }
    }

    @Getter
    public enum EntityType {
        REQUEST("HRPAC_COORDINATION_REQUESTS", "Сценарий согласования заявки на вакансию"),
        OFFER("HRPAC_OFFERS", "Сценарий согласования оффера");

        private final String value;
        private final String description;

        EntityType(String value, String description) {
            this.value = value;
            this.description = description;
        }
    }

    private static class Holder {
        private static final CoordinationScenarioManager HOLDER_INSTANCE = new CoordinationScenarioManager();
    }
}
