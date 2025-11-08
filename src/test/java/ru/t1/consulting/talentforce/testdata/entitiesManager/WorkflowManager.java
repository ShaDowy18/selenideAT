package ru.t1.consulting.talentforce.testdata.entitiesManager;

import com.fasterxml.jackson.databind.ObjectMapper;
import io.qameta.allure.Step;
import lombok.SneakyThrows;
import org.sql2o.Connection;
import ru.t1.consulting.talentforce.config.TestConfig;
import ru.t1.consulting.talentforce.utils.DatabaseConnectionManager;

import java.io.File;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.Base64;
import java.util.Locale;
import java.util.Map;

import static com.codeborne.pdftest.assertj.Assertions.assertThat;
import static com.sun.mail.util.ASCIIUtility.getBytes;
import static io.qameta.allure.Allure.addAttachment;
import static io.qameta.allure.Allure.step;
import static org.junit.jupiter.api.Assertions.fail;

/**
 * Класс менеджер для работы с процессами
 */
public class WorkflowManager extends DatabaseConnectionManager {


    /**
     * Создать процесс "Выход нового сотрудника БЮ (Редактирование заявки)" (отправка письма при редактировании заявки на этапе "Подготовка к выходу")
     */
    @Step("Создание процесса \"Выход нового сотрудника БЮ (Редактирование заявки)\"")
    public void createWorkFlowEditeExitOfNewEmployee(String nameWorkflow, String userId, String templateId, String businessUnitId) {
        Timestamp currentDate = Timestamp.valueOf(LocalDateTime.now().minusHours(3));
        String flowModule = "HRPAC_NEW_EPLOYEE_EXIT";
        String workflowId = gtd.generateRowId();
        System.out.println("ID сгенерированного процесса (Редактирование заявки): " + workflowId);
        String stageId = sql.getSQLSelectionStage().getStageIdByName("Принят");
        String action = "Отправка заявки на выход нового сотрудника по шаблону";
        String paramKode = "a:5:{s:16:\"individual_email\";s:1:\"0\";s:14:\"email_template\";s:36:\"" + templateId + "\";s:13:\"email_to_type\";a:1:{i:0;s:2:\"to\";}s:17:\"email_target_type\";a:1:{i:0;s:13:\"Email Address\";}s:5:\"email\";a:1:{i:0;s:22:\"talent.force@nota.tech\";}}";
        String param = Base64.getEncoder().encodeToString(getBytes(paramKode));
        try (Connection connection = beginTransaction()) {
            connection.createQuery("""
                            INSERT INTO aow_workflow (id, name, date_entered, date_modified, modified_user_id, created_by,
                            deleted, assigned_user_id, flow_module, flow_run_on, status, run_when, multiple_runs,
                            audit_workflow, async_runs, job_interval, priority, process_type)
                            values  (:id, :nameWorkflow, :date_entered, :date_modified, :userId, :userId,
                            0, :userId, :flowModule, 'Modified_Records', 'Active','On_Save', 1, 0,0,'*/1::*::*::*::*', '999', 'default')""")
                    .addParameter("id", workflowId)
                    .addParameter("nameWorkflow", nameWorkflow)
                    .addParameter("flowModule", flowModule)
                    .addParameter("date_entered", currentDate)
                    .addParameter("date_modified", currentDate)
                    .addParameter("userId", userId)
                    .executeUpdate();
            connection.createQuery("""
                            INSERT INTO aow_actions (id, name, date_entered, date_modified, modified_user_id, created_by,
                            deleted, aow_workflow_id, action_order, action, parameters)
                            values  (:id, :action, :date_entered, :date_modified, :userId, :userId,
                            0, :workflowId, 1, 'SendEmail', :param)""")
                    .addParameter("id", gtd.generateRowId())
                    .addParameter("action", action)
                    .addParameter("date_entered", currentDate)
                    .addParameter("date_modified", currentDate)
                    .addParameter("workflowId", workflowId)
                    .addParameter("userId", userId)
                    .addParameter("param", param)
                    .executeUpdate();
            connection.commit();
        }
        createCondition(currentDate, workflowId, userId, 1, "YToxOntpOjA7czoyMjoiSFJQQUNfTkVXX0VQTE9ZRUVfRVhJVCI7fQ==",
                "selection_stage_name", "Not_Equal_To", stageId);
        createCondition(currentDate, workflowId, userId, 2, "YToxOntpOjA7czoyMjoiSFJQQUNfTkVXX0VQTE9ZRUVfRVhJVCI7fQ==",
                "business_unit_id", "Equal_To", businessUnitId);
    }

    /**
     * Создать процесс "Выход нового сотрудника БЮ (Создание заявки)" (отправка письма при переводе кандидата  на этап "Подготовка к выходу")
     */
    @Step("Создание процесса \"Выход нового сотрудника БЮ (Создание заявки)\"")
    public void createWorkFlowExitOfNewEmployee(String nameWorkflow, String userId, String templateId, String businessUnitId) {
        Timestamp currentDate = Timestamp.valueOf(LocalDateTime.now().minusHours(3));
        String stageId = sql.getSQLSelectionStage().getStageIdByName("Подготовка к выходу");
        String flowModule = "HRPAC_DATA_COLLECTION_MODULE";
        String workflowId = gtd.generateRowId();
        System.out.println("ID сгенерированного процесса (Создание заявки): " + workflowId);
        String action = "Отправка заявки на выход нового сотрудника по шаблону";
        String paramKode = "a:5:{s:16:\"individual_email\";s:1:\"0\";s:14:\"email_template\";s:36:\"" + templateId + "\";s:13:\"email_to_type\";a:1:{i:0;s:2:\"to\";}s:17:\"email_target_type\";a:1:{i:0;s:13:\"Email Address\";}s:5:\"email\";a:1:{i:0;s:22:\"talent.force@nota.tech\";}}";
        String param = Base64.getEncoder().encodeToString(getBytes(paramKode));
        try (Connection connection = beginTransaction()) {
            connection.createQuery("""
                            INSERT INTO aow_workflow (id, name, date_entered, date_modified, modified_user_id, created_by,
                            deleted, assigned_user_id, flow_module, flow_run_on, status, run_when, multiple_runs,
                            audit_workflow, async_runs, job_interval, priority, process_type)
                            values (:id, :nameWorkflow, :date_entered, :date_modified, :userId, :userId,
                            0, :userId, :flowModule, 'New_Records', 'Active','On_Save', 0, 0,0,'*/1::*::*::*::*', '999', 'default')""")
                    .addParameter("id", workflowId)
                    .addParameter("nameWorkflow", nameWorkflow)
                    .addParameter("flowModule", flowModule)
                    .addParameter("date_entered", currentDate)
                    .addParameter("date_modified", currentDate)
                    .addParameter("userId", userId)
                    .executeUpdate();
            connection.createQuery("""
                            INSERT INTO aow_actions (id, name, date_entered, date_modified, modified_user_id, created_by,
                            deleted, aow_workflow_id, action_order, action, parameters)
                            values  (:id, :action, :date_entered, :date_modified, :userId, :userId,
                            0, :workflowId, 1, 'SendEmail', :param)""")
                    .addParameter("id", gtd.generateRowId())
                    .addParameter("action", action)
                    .addParameter("date_entered", currentDate)
                    .addParameter("date_modified", currentDate)
                    .addParameter("workflowId", workflowId)
                    .addParameter("userId", userId)
                    .addParameter("param", param)
                    .executeUpdate();
            connection.commit();
        }
        createCondition(currentDate, workflowId, userId, 1, "YToxOntpOjA7czoyODoiSFJQQUNfREFUQV9DT0xMRUNUSU9OX01PRFVMRSI7fQ==",
                "name", "Equal_To", "Create hrpac_new_employee_exit");
        createCondition(currentDate, workflowId, userId, 2, "YToxOntpOjA7czoyODoiSFJQQUNfREFUQV9DT0xMRUNUSU9OX01PRFVMRSI7fQ==",
                "hrpac_selection_stage_name", "Equal_To", stageId);
        createCondition(currentDate, workflowId, userId, 3, "YToxOntpOjA7czoyODoiSFJQQUNfREFUQV9DT0xMRUNUSU9OX01PRFVMRSI7fQ==",
                "hrpac_business_units_name", "Equal_To", businessUnitId);
    }

    /**
     * Создать процесс "Отправка письма заказчику" (при переводе на этап "Резюме у заказчика")
     */
    @Step("Создание процесс \"Отправка письма заказчику\"")
    public void createWorkFlowCustomerResume(String nameWorkflow, String userId, String templateId) {
        Timestamp currentDate = Timestamp.valueOf(LocalDateTime.now().minusHours(3));
        String flowModule = "HRPAC_SELECTION_STAGE_CANDIDATES_1";
        String workflowId = gtd.generateRowId();
        String action = "Отправить письмо заказчику";
        String paramKode = "a:5:{s:16:\"individual_email\";s:1:\"0\";s:14:\"email_template\";s:36:\"" + templateId + "\";s:13:\"email_to_type\";a:1:{i:0;s:2:\"to\";}s:17:\"email_target_type\";a:1:{i:0;s:13:\"Email Address\";}s:5:\"email\";a:1:{i:0;s:22:\"talent.force@nota.tech\";}}";
        String param = Base64.getEncoder().encodeToString(getBytes(paramKode));
        try (Connection connection = beginTransaction()) {
            connection.createQuery("""
                            INSERT INTO aow_workflow (id, name, date_entered, date_modified, modified_user_id, created_by,
                            deleted, assigned_user_id, flow_module, flow_run_on, status, run_when, multiple_runs,
                            audit_workflow, async_runs, job_interval, priority, process_type)
                            values (:id, :nameWorkflow, :date_entered, :date_modified, :userId, :userId,
                            0, :userId, :flowModule, 'Modified_Records', 'Active','On_Save', 1, 0,0,'*/1::*::*::*::*', '999', 'default')""")
                    .addParameter("id", workflowId)
                    .addParameter("nameWorkflow", nameWorkflow)
                    .addParameter("flowModule", flowModule)
                    .addParameter("date_entered", currentDate)
                    .addParameter("date_modified", currentDate)
                    .addParameter("userId", userId)
                    .executeUpdate();
            connection.createQuery("""
                            INSERT INTO aow_actions (id, name, date_entered, date_modified, modified_user_id, created_by,
                            deleted, aow_workflow_id, action_order, action, parameters)
                            values  (:id, :action, :date_entered, :date_modified, :userId, :userId,
                            0, :workflowId, 1, 'SendEmail', :param)""")
                    .addParameter("id", gtd.generateRowId())
                    .addParameter("action", action)
                    .addParameter("date_entered", currentDate)
                    .addParameter("date_modified", currentDate)
                    .addParameter("workflowId", workflowId)
                    .addParameter("userId", userId)
                    .addParameter("param", param)
                    .executeUpdate();
            connection.commit();
        }
        createCondition(currentDate, workflowId, userId, 1, "YToxOntpOjA7czozNDoiSFJQQUNfU0VMRUNUSU9OX1NUQUdFX0NBTkRJREFURVNfMSI7fQ==",
                "hrpac_selection_stage_name", "Equal_To", "1deb66a5-b755-38eb-c46d-5dca5504e40a");
        createCondition(currentDate, workflowId, userId, 2, "YToxOntpOjA7czozNDoiSFJQQUNfU0VMRUNUSU9OX1NUQUdFX0NBTkRJREFURVNfMSI7fQ==",
                "this_stage", "Equal_To", "1");
        System.out.println("ID сгенерированного процесса (Отправка письма заказчику): " + workflowId);
    }

    /**
     * Создать процесс "Отправка письма с оффером" (при переводе на этап "Оффер")
     */
    @Step("Создание процесс \"Отправка письма заказчику\"")
    public void createWorkFlowSendingOffer(String nameWorkflow, String userId, String templateId) {
        Timestamp currentDate = Timestamp.valueOf(LocalDateTime.now().minusHours(3));
        String flowModule = "HRPAC_OFFERS";
        String workflowId = gtd.generateRowId();
        String action = "Отправить письмо c оффером";
        String paramKode = "a:5:{s:16:\"individual_email\";s:1:\"0\";s:14:\"email_template\";s:36:\"" + templateId + "\";s:13:\"email_to_type\";a:1:{i:0;s:2:\"to\";}s:17:\"email_target_type\";a:1:{i:0;s:13:\"Email Address\";}s:5:\"email\";a:1:{i:0;s:22:\"talent.force@nota.tech\";}}";
        String param = Base64.getEncoder().encodeToString(getBytes(paramKode));
        try (Connection connection = beginTransaction()) {
            connection.createQuery("""
                            INSERT INTO aow_workflow (id, name, date_entered, date_modified, modified_user_id, created_by,
                            deleted, assigned_user_id, flow_module, flow_run_on, status, run_when, multiple_runs,
                            audit_workflow, async_runs, job_interval, priority, process_type)
                            values (:id, :nameWorkflow, :date_entered, :date_modified, :userId, :userId,
                            0, :userId, :flowModule, 'All_Records', 'Active','On_Save', 1, 0,0,'*/1::*::*::*::*', '999', 'default')""")
                    .addParameter("id", workflowId)
                    .addParameter("nameWorkflow", nameWorkflow)
                    .addParameter("flowModule", flowModule)
                    .addParameter("date_entered", currentDate)
                    .addParameter("date_modified", currentDate)
                    .addParameter("userId", userId)
                    .executeUpdate();
            connection.createQuery("""
                            INSERT INTO aow_actions (id, name, date_entered, date_modified, modified_user_id, created_by,
                            deleted, aow_workflow_id, action_order, action, parameters)
                            values  (:id, :action, :date_entered, :date_modified, :userId, :userId,
                            0, :workflowId, 1, 'SendEmail', :param)""")
                    .addParameter("id", gtd.generateRowId())
                    .addParameter("action", action)
                    .addParameter("date_entered", currentDate)
                    .addParameter("date_modified", currentDate)
                    .addParameter("workflowId", workflowId)
                    .addParameter("userId", userId)
                    .addParameter("param", param)
                    .executeUpdate();
            connection.commit();
        }
        createCondition(currentDate, workflowId, userId, 1, "YToxOntpOjA7czoxMjoiSFJQQUNfT0ZGRVJTIjt9",
                "id", "Not_Equal_To", "");
        System.out.println("ID сгенерированного процесса (Отправка оффера): " + workflowId);
    }

    /**
     * Создать процесс "Отправка письма" (по планировщику по имени кандидата)
     */
    @Step("Создание процесс \"Отправка письма заказчику\"")
    public void createWorkFlowSendingEmailByCandidateName(String nameWorkflow, String userId, String templateId, String candidateName) {
        Timestamp currentDate = Timestamp.valueOf(LocalDateTime.now().minusHours(3));
        String flowModule = "HRPAC_CANDIDATES";
        String workflowId = gtd.generateRowId();
        String action = "Отправить письма по планировщику";
        String paramKode = "a:5:{s:16:\"individual_email\";s:1:\"0\";s:14:\"email_template\";s:36:\"" + templateId + "\";s:13:\"email_to_type\";a:1:{i:0;s:2:\"to\";}s:17:\"email_target_type\";a:1:{i:0;s:13:\"Email Address\";}s:5:\"email\";a:1:{i:0;s:22:\"talent.force@nota.tech\";}}";
        String param = Base64.getEncoder().encodeToString(getBytes(paramKode));
        try (Connection connection = beginTransaction()) {
            connection.createQuery("""
                            INSERT INTO aow_workflow (id, name, date_entered, date_modified, modified_user_id, created_by,
                            deleted, assigned_user_id, flow_module, flow_run_on, status, run_when, multiple_runs,
                            audit_workflow, async_runs, job_interval, priority, process_type)
                            values (:id, :nameWorkflow, :date_entered, :date_modified, :userId, :userId,
                            0, :userId, :flowModule, 'All_Records', 'Active','In_Scheduler', 1, 0,0,'*/1::*::*::*::*', '999', 'default')""")
                    .addParameter("id", workflowId)
                    .addParameter("nameWorkflow", nameWorkflow)
                    .addParameter("flowModule", flowModule)
                    .addParameter("date_entered", currentDate)
                    .addParameter("date_modified", currentDate)
                    .addParameter("userId", userId)
                    .executeUpdate();
            connection.createQuery("""
                            INSERT INTO aow_actions (id, name, date_entered, date_modified, modified_user_id, created_by,
                            deleted, aow_workflow_id, action_order, action, parameters)
                            values  (:id, :action, :date_entered, :date_modified, :userId, :userId,
                            0, :workflowId, 1, 'SendEmail', :param)""")
                    .addParameter("id", gtd.generateRowId())
                    .addParameter("action", action)
                    .addParameter("date_entered", currentDate)
                    .addParameter("date_modified", currentDate)
                    .addParameter("workflowId", workflowId)
                    .addParameter("userId", userId)
                    .addParameter("param", param)
                    .executeUpdate();
            connection.commit();
        }
        createCondition(currentDate, workflowId, userId, 1, "YToxOntpOjA7czoxNjoiSFJQQUNfQ0FORElEQVRFUyI7fQ==",
                "name", "Equal_To", candidateName);
        System.out.println("ID сгенерированного процесса (Отправка письма заказчику): " + workflowId);
    }

    /**
     * Создать процесс "Создание анкеты службы безопасности
     */
    @SneakyThrows
    public String createCreateQuestionnaireSecurity() {
        Timestamp currentDate = Timestamp.valueOf(LocalDateTime.now().minusHours(3));
        String flowModule = "HRPAC_DATA_COLLECTION_MODULE";
        String nameWorkflow = String.format("АТ_%s: Создание анкеты СБ", LocalTime.now().format(DateTimeFormatter.ofPattern("m_ss")));
        String workflowId = gtd.generateRowId();
        try (Connection connection = beginTransaction()) {
            connection.createQuery("""
                            INSERT INTO aow_workflow (id, name, date_entered, date_modified, modified_user_id, created_by,
                            deleted, assigned_user_id, flow_module, flow_run_on, status, run_when, multiple_runs,
                            audit_workflow, async_runs, job_interval, priority, process_type)
                            values (:id, :nameWorkflow, :date_entered, :date_modified, :userId, :userId,
                            0, :userId, :flowModule, 'All_Records', 'Active','On_Save', 0, 0,0,'*/1::*::*::*::*', '999', 'default')""")
                    .addParameter("id", workflowId)
                    .addParameter("nameWorkflow", nameWorkflow)
                    .addParameter("flowModule", flowModule)
                    .addParameter("date_entered", currentDate)
                    .addParameter("date_modified", currentDate)
                    .addParameter("userId", "1")
                    .executeUpdate();
            connection.commit();
        }
        ObjectMapper mapper = new ObjectMapper();
        Map<String, Map<String, String>> file = mapper.readValue(new File("src/test/resources/testdata/Workflow.json"), Map.class);
        Map<String, String> workflow = file.get("createQuestionnaireSecurity");
        for (int i = 1; i < 4; i++) {
            String field, value;
            switch (i) {
                case 1: {
                    field = "hrpac_selection_stage_name";
                    value = "6e7877bf-3d21-0cf0-58d4-5f05dccb736d";
                    break;
                }
                case 2: {
                    field = "name";
                    value = "Candidates stage save";
                    break;
                }
                case 3: {
                    field = "lkk_candidate_questionnaire_id";
                    value = null;
                    break;
                }
                default:
                    throw new IllegalStateException("Unexpected value: " + i);
            }
            createCondition(currentDate, workflowId, "1", i, workflow.get("modulePath"),
                    field, "Equal_To", value);
        }
        for (int i = 1; i < 3; i++) {
            String actionName, params;
            switch (i) {
                case 1: {
                    actionName = "CreateRecord";
                    params = workflow.get("createRecord");
                    break;
                }
                case 2: {
                    actionName = "ModifyRecord";
                    params = workflow.get("modifyRecord");
                    break;
                }
                default:
                    throw new IllegalStateException("Unexpected value: " + i);
            }
            createAction(currentDate, workflowId, "1", i, actionName, params);
        }
        System.out.println("ID сгенерированного процесса (Создание анкеты СБ): " + workflowId);
        return workflowId;
    }

    /**
     * Создать процесс "Перевод кандидата на этап Резюме у Заказчика" (отправка системного уведомления)
     */
    @Step("Создание процесс \"Перевод кандидата на этап Резюме у Заказчика\"")
    public void createWorkFlowTransferToSsStage(String nameWorkflow, String category, String userId, String templateId) {
        Timestamp currentDate = Timestamp.valueOf(LocalDateTime.now().minusHours(3));
        String flowModule = "HRPAC_SELECTION_STAGE_CANDIDATES_1";
        String workflowId = gtd.generateRowId();
        String stageId = sql.getSQLSelectionStage().getStageIdByName("Резюме у Заказчика");
        String action = "Уведомлнение о переходе кандидата на этап Резюме у Заказчика";
        String paramKode = "a:6:{s:16:\"individual_email\";s:1:\"0\";s:22:\"notifications_template\";s:36:\"" + templateId +
                "\";s:13:\"email_to_type\";a:1:{i:0;s:2:\"to\";}s:17:\"email_target_type\";a:1:{i:0;s:14:\"Related Module\";}" +
                "s:5:\"email\";a:1:{i:0;s:7:\"vacancy\";}s:9:\"email_mod\";a:1:{i:0;s:18:\"assigned_user_name\";}}";
        String param = Base64.getEncoder().encodeToString(getBytes(paramKode));
        try (Connection connection = beginTransaction()) {
            connection.createQuery("""
                            INSERT INTO aow_workflow (id, name, date_entered, date_modified, modified_user_id, created_by,
                            description, deleted, assigned_user_id, flow_module, flow_run_on, status, run_when, multiple_runs,
                            audit_workflow, async_runs, job_interval, priority, process_type)
                            values (:id, :nameWorkflow, :date_entered, :date_modified, :userId, :userId, :description,
                            0, :userId, :flowModule, 'Modified_Records', 'Active','On_Save', 1, 0,0,'*/1::*::*::*::*',
                            '999', 'default')""")
                    .addParameter("id", workflowId)
                    .addParameter("nameWorkflow", nameWorkflow)
                    .addParameter("flowModule", flowModule)
                    .addParameter("date_entered", currentDate)
                    .addParameter("date_modified", currentDate)
                    .addParameter("userId", userId)
                    .addParameter("description", "Описание процесса " + nameWorkflow)
                    .executeUpdate();
            connection.createQuery("""
                            INSERT INTO aow_actions (id, name, date_entered, date_modified, modified_user_id, created_by,
                            deleted, aow_workflow_id, action_order, action, parameters, notifications_categories_id)
                            values  (:id, :action, :date_entered, :date_modified, :userId, :userId,
                            0, :workflowId, 1, 'SendNotification', :param, :category)""")
                    .addParameter("id", gtd.generateRowId())
                    .addParameter("action", action)
                    .addParameter("date_entered", currentDate)
                    .addParameter("date_modified", currentDate)
                    .addParameter("workflowId", workflowId)
                    .addParameter("userId", userId)
                    .addParameter("param", param)
                    .addParameter("category", category)
                    .executeUpdate();
            connection.commit();
        }
        createCondition(currentDate, workflowId, userId, 1, "YToxOntpOjA7czozNDoiSFJQQUNfU0VMRUNUSU9OX1NUQUdFX0NBTkRJREFURVNfMSI7fQ==",
                "hrpac_selection_stage_name", "Equal_To", stageId);
        createCondition(currentDate, workflowId, userId, 1, "YToxOntpOjA7czozNDoiSFJQQUNfU0VMRUNUSU9OX1NUQUdFX0NBTkRJREFURVNfMSI7fQ==",
                "this_stage", "Equal_To", "1");
        System.out.println("ID сгенерированного процесса (Перевод кандидата на этап Резюме у Заказчика): " + workflowId);
    }

    /**
     * Создать процесс "Уведомление при смене статуса вакансии на {status} (отправка системного уведомления)
     */
    @Step("Создание процесс \"Уведомление при смене статуса вакансии на \"{status}\"")
    public String createWorkFlowChangeVacancyStatus(String nameWorkflow, String status, String category, String userId, String templateId) {
        Timestamp currentDate = Timestamp.valueOf(LocalDateTime.now().minusHours(3));
        String flowModule = "HRPAC_VACANCY";
        String workflowId = gtd.generateRowId();
        String statusID = sql.getSQLVacancies().getIdStatusVacancy(status);
        String paramKode = "a:5:{s:16:\"individual_email\";s:1:\"0\";s:22:\"notifications_template\";s:36:\"" +
                templateId + "\";s:13:\"email_to_type\";a:1:{i:0;s:2:\"to\";}s:17:\"email_target_type\";" +
                "a:1:{i:0;s:13:\"Related Field\";}s:5:\"email\";a:1:{i:0;s:18:\"assigned_user_name\";}}";
        String param = Base64.getEncoder().encodeToString(getBytes(paramKode));
        try (Connection connection = beginTransaction()) {
            connection.createQuery("""
                            INSERT INTO aow_workflow (id, name, date_entered, date_modified, modified_user_id, created_by,
                            description, deleted, assigned_user_id, flow_module, flow_run_on, status, run_when, multiple_runs,
                            audit_workflow, async_runs, job_interval, priority, process_type)
                            values (:id, :nameWorkflow, :date_entered, :date_modified, :userId, :userId, :description,
                            0, :userId, :flowModule, 'Modified_Records', 'Active','On_Save', 1, 0,0,'*/1::*::*::*::*',
                            '999', 'default')""")
                    .addParameter("id", workflowId)
                    .addParameter("nameWorkflow", nameWorkflow)
                    .addParameter("flowModule", flowModule)
                    .addParameter("date_entered", currentDate)
                    .addParameter("date_modified", currentDate)
                    .addParameter("userId", userId)
                    .addParameter("description", "Описание процесса " + nameWorkflow)
                    .executeUpdate();
            connection.createQuery("""
                            INSERT INTO aow_actions (id, name, date_entered, date_modified, modified_user_id, created_by,
                            deleted, aow_workflow_id, action_order, action, parameters, notifications_categories_id)
                            values  (:id, :action, :date_entered, :date_modified, :userId, :userId,
                            0, :workflowId, 1, 'SendNotification', :param, :category)""")
                    .addParameter("id", gtd.generateRowId())
                    .addParameter("action", nameWorkflow)
                    .addParameter("date_entered", currentDate)
                    .addParameter("date_modified", currentDate)
                    .addParameter("workflowId", workflowId)
                    .addParameter("userId", userId)
                    .addParameter("param", param)
                    .addParameter("category", category)
                    .executeUpdate();
            connection.commit();
        }
        createCondition(currentDate, workflowId, userId, 1, "YToxOntpOjA7czoxMzoiSFJQQUNfVkFDQU5DWSI7fQ==",
                "status_id", "Equal_To", statusID);
        System.out.println("ID сгенерированного процесса (Уведомление при смене статуса вакансии на " + status + "): " + workflowId);
        return workflowId;
    }


    /**
     * Создать условие процесса
     */
    public void createCondition(Timestamp currentDate, String workflowId, String userId, int condition_order,
                                String module_path, String field, String operator, String value) {
        try (Connection connection = beginTransaction()) {
            connection.createQuery("""
                            INSERT INTO aow_conditions (id, date_entered, date_modified, modified_user_id, created_by,
                            deleted, aow_workflow_id, condition_order, module_path, field, operator, value_type, value)
                            values (:id, :date_entered,:date_modified,:userId,:userId,0,:workflowId,:condition_order, :module_path,
                            :field,:operator,'Value',:value)""")
                    .addParameter("id", gtd.generateRowId())
                    .addParameter("date_entered", currentDate)
                    .addParameter("date_modified", currentDate)
                    .addParameter("workflowId", workflowId)
                    .addParameter("userId", userId)
                    .addParameter("condition_order", condition_order)
                    .addParameter("module_path", module_path)
                    .addParameter("field", field)
                    .addParameter("operator", operator)
                    .addParameter("value", value)
                    .executeUpdate();
            connection.commit();
        }
    }

    /**
     * Создать действие процесса
     */
    public void createAction(Timestamp currentDate, String workflowId, String userId, int actionOrder, String action, String parameters) {
        try (Connection connection = beginTransaction()) {
            connection.createQuery("""
                            INSERT INTO aow_actions (id, name, date_entered, date_modified, modified_user_id, created_by,
                            deleted, aow_workflow_id, action_order, action, parameters)
                            values (:id, '', :date_entered, :date_modified, :userId, :userId,
                            0, :workflowId, :actionOrder, :action, :parameters)""")
                    .addParameter("id", gtd.generateRowId())
                    .addParameter("actionName", "")
                    .addParameter("date_entered", currentDate)
                    .addParameter("date_modified", currentDate)
                    .addParameter("workflowId", workflowId)
                    .addParameter("userId", userId)
                    .addParameter("actionOrder", actionOrder)
                    .addParameter("actionName", action)
                    .addParameter("parameters", parameters)
                    .executeUpdate();
            connection.commit();
        }
    }


    /**
     * Удалить процесс
     */
    public void deleteWorkFlow(String workflowName) {
        try (Connection connection = beginTransaction()) {
            connection.createQuery("update aow_workflow set deleted=1 WHERE deleted = 0 and name =:workflowName;")
                    .addParameter("workflowName", workflowName)
                    .executeUpdate();
            connection.createQuery("update aow_actions set deleted=1 WHERE deleted = 0 and aow_workflow_id in (SELECT id FROM aow_workflow aw WHERE name =:workflowName);")
                    .addParameter("workflowName", workflowName)
                    .executeUpdate();
            connection.createQuery("update aow_conditions set deleted=1 WHERE deleted = 0 and aow_workflow_id in (SELECT id FROM aow_workflow aw WHERE name =:workflowName);")
                    .addParameter("workflowName", workflowName)
                    .executeUpdate();
            connection.commit();
        }
    }

    public void deleteWorkFlowById(String workflowId) {
        try (Connection connection = beginTransaction()) {
            connection.createQuery("update aow_workflow set deleted=1 WHERE id =:workflowId;")
                    .addParameter("workflowId", workflowId)
                    .executeUpdate();
            connection.createQuery("update aow_actions set deleted=1 WHERE aow_workflow_id=:workflowId;")
                    .addParameter("workflowId", workflowId)
                    .executeUpdate();
            connection.createQuery("update aow_conditions set deleted=1 WHERE aow_workflow_id =:workflowId;")
                    .addParameter("workflowId", workflowId)
                    .executeUpdate();
            connection.commit();
        }
    }

    /**
     * Активировать процесс
     */
    public void activateWorkflow(String workflowName) {
        if (getStatusWorkflow(workflowName) == null) {
            fail("Процесс \"" + workflowName + "\"  удален или не существует");
        }
        try (Connection connection = beginTransaction()) {
            connection.createQuery("UPDATE aow_workflow SET status='Active' WHERE name=:workflowName;")
                    .addParameter("workflowName", workflowName)
                    .executeUpdate();
            connection.commit();
        }
    }

    /**
     * Получить ID процесса по наименованию: {workflowName}
     */
    public String getIDWorkflowByName(final String workflowName) {
        try (Connection connection = open()) {
            return connection.createQuery("SELECT id FROM aow_workflow WHERE name=:workflowName AND deleted=0")
                    .addParameter("workflowName", workflowName)
                    .executeScalarList(String.class).get(0);
        }
    }

    /**
     * Получить наименование процесса по ID
     */
    public String getNameWorkflowById(final String workflowId) {
        try (Connection connection = open()) {
            return connection.createQuery("SELECT name FROM aow_workflow WHERE id=:id AND deleted=0")
                    .addParameter("id", workflowId)
                    .executeScalarList(String.class).get(0);
        }
    }

    /**
     * Получить статус процесса по Name: {idWorkflow}
     */
    public String getStatusWorkflow(final String nameWorkflow) {
        try (Connection connection = open()) {
            return connection.createQuery("SELECT status FROM aow_workflow WHERE name=:nameWorkflow")
                    .addParameter("nameWorkflow", nameWorkflow)
                    .executeScalar(String.class);
        }
    }

    /**
     * Проверить последний вызов процесса
     */
    public void checkLastProcessCall(String workflowId, LocalDateTime startTime) {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss.S", Locale.getDefault());
        LocalDateTime finalStartTime = LocalDateTime.parse(startTime.format(formatter), formatter);
        String workflowName = getNameWorkflowById(workflowId);
        step("Проверить вызов процесса \"" + workflowName + "\"", () -> {
            addAttachment("Ссылка на процесс: ", "text/uri-list", TestConfig.config.urlBack() + "/index.php?module=AOW_WorkFlow&action=DetailView&record=" + workflowId);
            try (Connection connection = open()) {
                String processTime = connection.createQuery("""
                                SELECT date_entered FROM aow_processed
                                WHERE aow_workflow_id=:workflowId
                                AND status='Complete' ORDER BY date_entered DESC LIMIT 1;""")
                        .addParameter("workflowId", workflowId)
                        .executeScalar(String.class);
                if (processTime == null) fail("Отсутствуют вызовы процесса \"" + workflowName + "\"");
                assertThat(LocalDateTime.parse(processTime, formatter).plusHours(3))
                        .withFailMessage("Отсутствуют вызовы процесса \"" + workflowName + "\" после " + finalStartTime)
                        .isAfter(finalStartTime);
            }
        });
    }

    /**
     * Создать процесс добавления комментария кандидату
     */
    public String createProcessAddedCommentForCandidate(String processName, String candidateId, String vacancyId) {
        String processId = gtd.generateRowId();
        try (Connection connection = beginTransaction()) {
            connection.createQuery("""
                            INSERT INTO "aow_workflow" ("id", "name", "date_entered", "date_modified", "modified_user_id", "created_by", "description", 
                            "deleted", "assigned_user_id", "flow_module", "flow_run_on", "status", "run_when", "multiple_runs", "audit_workflow", "async_runs", 
                            "job_interval", "scheduler_last_run", "priority", "process_type") 
                            VALUES (:id,:processName,:date,:date,'1','1','Процесс для проверки ТК 29195 ТК9. Создания комментария через Процессы',
                            0,'1','HRPAC_SELECTION_STAGE_CANDIDATES_1','Modified_Records',
                            'Active','On_Save',0,0,0,'*/1::*::*::*::*',NULL,999,'default');""")
                    .addParameter("id", processId)
                    .addParameter("processName", processName)
                    .addParameter("date", Timestamp.valueOf(LocalDateTime.now().minusHours(3)))
                    .executeUpdate();
            connection.commit();
        }
        String[] conditionIds = {
                gtd.generateRowId(),
                gtd.generateRowId(),
                gtd.generateRowId(),
                gtd.generateRowId(),
                gtd.generateRowId()
        };
        try (Connection connection = beginTransaction()) {
            connection.createQuery("""
                            INSERT INTO "aow_conditions" ("id","name","date_entered","date_modified","modified_user_id","created_by","description","deleted","aow_workflow_id","condition_order","module_path","field","operator","value_type","value")VALUES 
                            (:id1,'',:date,:date,'1','1',NULL,0,:processId,1,'YToxOntpOjA7czozNDoiSFJQQUNfU0VMRUNUSU9OX1NUQUdFX0NBTkRJREFURVNfMSI7fQ==','hrpac_candidates_id','Equal_To','Value',:candidateId),
                            (:id2,'',:date,:date,'1','1',NULL,0,:processId,2,'YToxOntpOjA7czozNDoiSFJQQUNfU0VMRUNUSU9OX1NUQUdFX0NBTkRJREFURVNfMSI7fQ==','hrpac_vacancy_id','Equal_To','Value',:vacancyId),
                            (:id3,'',:date,:date,'1','1',NULL,0,:processId,3,'YToxOntpOjA7czozNDoiSFJQQUNfU0VMRUNUSU9OX1NUQUdFX0NBTkRJREFURVNfMSI7fQ==','hrpac_selection_stage_name','Equal_To','Value','e30b0c3e-b194-4f73-7437-5dca5585cf98'),
                            (:id4,'',:date,:date,'1','1',NULL,0,:processId,4,'YToxOntpOjA7czozNDoiSFJQQUNfU0VMRUNUSU9OX1NUQUdFX0NBTkRJREFURVNfMSI7fQ==','done','Equal_To','Value',''),
                            (:id5,'',:date,:date,'1','1',NULL,0,:processId,5,'YToxOntpOjA7czozNDoiSFJQQUNfU0VMRUNUSU9OX1NUQUdFX0NBTkRJREFURVNfMSI7fQ==','this_stage','Equal_To','Value','1');""")
                    .addParameter("id1", conditionIds[0])
                    .addParameter("id2", conditionIds[1])
                    .addParameter("id3", conditionIds[2])
                    .addParameter("id4", conditionIds[3])
                    .addParameter("id5", conditionIds[4])
                    .addParameter("date", Timestamp.valueOf(LocalDateTime.now().minusHours(3)))
                    .addParameter("processId", processId)
                    .addParameter("candidateId", candidateId)
                    .addParameter("vacancyId", vacancyId)
                    .executeUpdate();
            connection.commit();
        }
        String actionsId = gtd.generateRowId();
        try (Connection connection = beginTransaction()) {
            connection.createQuery("""
                            INSERT INTO "aow_actions" ("id","name","date_entered","date_modified","modified_user_id","created_by","description","deleted","aow_workflow_id","action_order","action","parameters","template_id","template_type","notifications_categories_id")VALUES
                            (:id,'',:date,:date,'1','1',NULL,0,:processId,1,'CreateRecord',
                            'YTo2OntzOjExOiJyZWNvcmRfdHlwZSI7czoxNDoiSFJQQUNfQ09NTUVOVFMiO3M6MTg6InJlbGF0ZV90b193b3JrZmxvdyI7czoxOiIwIjtzOjIwOiJjb3B5X2VtYWlsX2FkZHJlc3NlcyI7czoxOiIwIjtzOjU6ImZpZWxkIjthOjY6e2k6MDtzOjk6InBhcmVudF9pZCI7aToxO3M6MTE6InBhcmVudF90eXBlIjtpOjI7czoxMjoiZGF0ZV9lbnRlcmVkIjtpOjM7czoxMzoiZGF0ZV9tb2RpZmllZCI7aTo0O3M6NDoidGV4dCI7aTo1O3M6MTU6ImNyZWF0ZWRfYnlfbmFtZSI7fXM6MTA6InZhbHVlX3R5cGUiO2E6Njp7aTowO3M6NToiRmllbGQiO2k6MTtzOjU6IlZhbHVlIjtpOjI7czo0OiJEYXRlIjtpOjM7czo0OiJEYXRlIjtpOjQ7czo1OiJWYWx1ZSI7aTo1O3M6NToiVmFsdWUiO31zOjU6InZhbHVlIjthOjY6e2k6MDtzOjE5OiJocnBhY19jYW5kaWRhdGVzX2lkIjtpOjE7czoxNjoiSFJQQUNfQ0FORElEQVRFUyI7aToyO2E6NDp7aTowO3M6Mzoibm93IjtpOjE7czozOiJub3ciO2k6MjtzOjA6IiI7aTozO3M6MDoiIjt9aTozO2E6NDp7aTowO3M6Mzoibm93IjtpOjE7czozOiJub3ciO2k6MjtzOjA6IiI7aTozO3M6MDoiIjt9aTo0O3M6MTQ3OiLQotC10YHRgtC+0LLRi9C5INC60L7QvNC80LXQvdGC0LDRgNC40Lkg0LTQu9GPINC/0YDQvtCy0LXRgNC60Lgg0KLQmiAyOTE5NSDQotCaOS4g0KHQvtC30LTQsNC90LjRjyDQutC+0LzQvNC10L3RgtCw0YDQuNGPINGH0LXRgNC10Lcg0L/RgNC+0YbQtdGB0YEiO2k6NTtzOjE6IjEiO319'
                            ,NULL,NULL,NULL);""")
                    .addParameter("id", actionsId)
                    .addParameter("date", Timestamp.valueOf(LocalDateTime.now().minusHours(3)))
                    .addParameter("processId", processId)
                    .executeUpdate();
            connection.commit();
        }

        System.out.println("ID сгенерированного процесса: " + processId);
        return processId;
    }
}
