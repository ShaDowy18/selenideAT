package ru.t1.consulting.talentforce.testdata.SQL;

import io.qameta.allure.Step;
import lombok.Getter;
import org.sql2o.Connection;
import ru.t1.consulting.talentforce.db.model.CandidateModel;
import ru.t1.consulting.talentforce.db.model.VacancyModel;
import ru.t1.consulting.talentforce.pages.administrationPanel.References.StageTemplatesEditViewPage.SelectionStageTemplateColumn;
import ru.t1.consulting.talentforce.pages.administrationPanel.References.selectionStages.SelectionStageEditViewPage;
import ru.t1.consulting.talentforce.pages.elements.modalwindows.SettingUpStageModalWindow.ResponsibleUser;
import ru.t1.consulting.talentforce.testdata.entitiesManager.CandidateManager.SelectionStage;
import ru.t1.consulting.talentforce.utils.DatabaseConnectionManager;

import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.List;

import static ru.t1.consulting.talentforce.testdata.SQL.SQL.ChecksTransferring.CHECK_EMAIL;
import static ru.t1.consulting.talentforce.testdata.SQL.SQL.RequiredPosition.REQUIRED_BOTTOM;
import static ru.t1.consulting.talentforce.testdata.SQL.SQL.SelectionStageEvent.CANDIDATE_QUESTIONNAIRE_HR;
import static ru.t1.consulting.talentforce.testdata.entitiesManager.CandidateManager.SelectionStage.DOCUMENTS_COLLECTION;
import static ru.t1.consulting.talentforce.utils.BooleanSmallintConverter.mapBooleanToSmallint;

public class SQLSelectionStage extends DatabaseConnectionManager {

    /**
     * Получить "Id этапа" по названию: {stageName}
     */
    public String getStageIdByName(final String stageName) {
        try (Connection connection = open()) {
            return connection.createQuery("""
                            select
                                id
                            from
                                hrpac_selection_stage
                            where
                                deleted=0
                                and name LIKE :stageName
                                and position_sort = (
                                    select
                                        max(position_sort)
                                    from
                                        hrpac_selection_stage
                                    where
                                        deleted=0
                                        and name LIKE :stageName)""")
                    .addParameter("stageName", stageName)
                    .executeScalar(String.class);
        }
    }

    /**
     * Получить ID пользователя, который перевел кандидата на текущий этап: {stageName}
     */
    public String getUserTransferred(CandidateModel candidate, VacancyModel vacancy) {
        try (Connection connection = open()) {
            return connection.createQuery("""
                            SELECT user_transferred_id from hrpac_selection_stage_candidates_1
                            WHERE hrpac_vacancy_id =:vacancyId
                            and hrpac_candidates_id =:candidateID
                            and this_stage = 1;""")
                    .addParameter("vacancyId", vacancy.getId())
                    .addParameter("candidateID", candidate.getId())
                    .executeScalar(String.class);
        }
    }

    /**
     * Получить имена всех этапов подбора с deleted = 0
     */
    public List<String> getAllStageNames() {
        try (Connection connection = open()) {
            return connection.createQuery("""
                            SELECT name from hrpac_selection_stage
                            WHERE deleted =0;""")
                    .executeScalarList(String.class);
        }
    }

    /**
     * Добавить Проверки при переводе на этап для этапа
     */
    public void addCheckDuringTransfer(SelectionStage stage, ChecksDuringTransfer check) {
        try (Connection connection = beginTransaction()) {
            connection.createQuery("""
                            UPDATE hrpac_selection_stage
                            SET checks_transferring_to_a_stage = :check
                            WHERE name = :stage;
                            """)
                    .addParameter("check", check.checkRecord)
                    .addParameter("stage", stage.getName())
                    .executeUpdate();
            connection.commit();
        }
    }

    /**
     * Изменить действие при переводе на этап для этапа
     */
    public void changeStageAction(SelectionStage stage, SelectionStageEditViewPage.Actions action) {
        try (Connection connection = beginTransaction()) {
            connection.createQuery("UPDATE hrpac_selection_stage SET selection_stage_actions = :action WHERE name =:stage;")
                    .addParameter("action", action.getSqlAction())
                    .addParameter("stage", stage.getName())
                    .executeUpdate();
            connection.commit();
        }
    }

    /**
     * Добавить этап hrpac_selection_stage_id в шаблон stage_templates_id в конец списка
     *
     * @param stagesTemplateId - id шаблона этапов подбора
     * @param nameStage        - название этапа для добавления в шаблон
     */
    public void addStageToStagesTemplate(final String stagesTemplateId, final String nameStage) {
        String idStage = getStageIdByName(nameStage);
        try (Connection connection = beginTransaction()) {
            //общее кол-во минус кол-во обязательных этапов
            int index = connection.createQuery("SELECT count(*) FROM stage_templates_hrpac_selection_stage_1 WHERE stage_templates_id = :stagesTemplateId AND deleted=0")
                    .addParameter("stagesTemplateId", stagesTemplateId)
                    .executeScalar(Integer.class) - connection.createQuery("SELECT count(*) FROM hrpac_selection_stage WHERE deleted=0 and required_stage='required' and required_position='required_bottom'")
                    .executeScalar(Integer.class) + 1;
            //апдейт всех значений после индекса
            connection.createQuery("UPDATE stage_templates_hrpac_selection_stage_1 SET sort = sort + 1 WHERE deleted=0 and stage_templates_id = :stagesTemplateId AND sort>=:index")
                    .addParameter("stagesTemplateId", stagesTemplateId)
                    .addParameter("index", index)
                    .executeUpdate();
            //добавление нужного этапа в шаблон (добавление этапа в конец списка)
            connection.createQuery("""
                            INSERT INTO stage_templates_hrpac_selection_stage_1
                            (id, date_modified, deleted, stage_templates_id, hrpac_selection_stage_id, sort)
                            values (gen_random_uuid(), CURRENT_TIMESTAMP, 0, :stagesTemplateId, :idStagesTemplate, :index);""")
                    .addParameter("stagesTemplateId", stagesTemplateId)
                    .addParameter("idStagesTemplate", idStage)
                    .addParameter("index", index)
                    .executeUpdate();
            connection.commit();
        }
    }

    /**
     * Удаление этапа подбора в шаблоне
     */
    public void deleteStageInTemplate(final String stagesTemplateId, final String nameStage) {
        try (Connection connection = beginTransaction()) {
            connection.createQuery("""
                            UPDATE stage_templates_hrpac_selection_stage_1 SET deleted=1
                            WHERE deleted=0 and stage_templates_id = :stagesTemplateId
                            and hrpac_selection_stage_id in (SELECT id FROM hrpac_selection_stage WHERE name = :nameStage);""")
                    .addParameter("stagesTemplateId", stagesTemplateId)
                    .addParameter("nameStage", nameStage)
                    .executeUpdate();
            connection.commit();
        }
    }

    /**
     * Перемещение этапа подбора в конец списка используемых этапов в шаблоне
     */
    public void moveDownStagePositionInTemplate(final String stagesTemplateId, final String nameStage) {
        String idStage = getStageIdByName(nameStage);
        try (Connection connection = beginTransaction()) {
            int currentPos = sql.getNumberPositionStage(stagesTemplateId, nameStage);
            int targetPos = connection.createQuery(""" 
                            SELECT sort FROM stage_templates_hrpac_selection_stage_1
                            WHERE stage_templates_id=:idTemplate and deleted=0
                            and hrpac_selection_stage_id in (select id FROM hrpac_selection_stage hss
                            WHERE required_stage ='not_required') order by sort DESC;""")
                    .addParameter("idTemplate", stagesTemplateId)
                    .executeScalarList(Integer.class).get(0);
            connection.createQuery("UPDATE stage_templates_hrpac_selection_stage_1 set sort=sort-1 " +
                            "WHERE stage_templates_id=:idTemplate and deleted=0 and sort>:currentPos and sort<=:targetPos")
                    .addParameter("currentPos", currentPos)
                    .addParameter("targetPos", targetPos)
                    .addParameter("idTemplate", stagesTemplateId)
                    .executeUpdate();
            connection.createQuery("UPDATE stage_templates_hrpac_selection_stage_1 set sort=:targetPos " +
                            "WHERE stage_templates_id=:idTemplate and deleted=0 and hrpac_selection_stage_id=:idStage")
                    .addParameter("idStage", idStage)
                    .addParameter("targetPos", targetPos)
                    .addParameter("idTemplate", stagesTemplateId)
                    .executeUpdate();
            connection.commit();
        }
    }

    /**
     * Получить номер нужного этапа в карточке Кандидата для выбранной вакансии
     */
    public int getSortStageNumber(final String idCandidate, final String idVacancy, final String idStage) {
        try (Connection connection = open()) {
            return connection.createQuery("""
                            SELECT sort FROM hrpac_selection_stage_candidates_1
                            WHERE hrpac_candidates_id=:idCandidate
                            AND hrpac_vacancy_id=:idVacancy
                            AND hrpac_selection_stage_id=:idStage
                            AND deleted=0;""")
                    .addParameter("idCandidate", idCandidate)
                    .addParameter("idVacancy", idVacancy)
                    .addParameter("idStage", idStage)
                    .executeScalar(Integer.class);
        }
    }

    /**
     * Получить список этапов подбора для вакансии по ID: {idVacancy}
     */
    public List<SQL.NameId> getListSelectionStages(final String idVacancy) {
        try (Connection connection = open()) {
            return connection.createQuery("""
                            SELECT hss.id,hss.name FROM hrpac_selection_stage hss
                            LEFT JOIN stage_templates_hrpac_selection_stage_1 sthss ON (hss.id = sthss.hrpac_selection_stage_id)
                            LEFT JOIN stage_templates_hrpac_vacancy sthv ON (sthss.stage_templates_id = sthv.stage_templates_id)
                            WHERE sthv.hrpac_vacancy_id = :idVacancy and sthv.deleted=0 and sthss.deleted=0 ORDER BY sort ASC""")
                    .addParameter("idVacancy", idVacancy)
                    .executeAndFetch(SQL.NameId.class);
        }
    }

    /**
     * Установить необходимый этап hrpac_selection_stage_id в активное состояние this_stage в таблице hrpac_selection_stage_candidates_1
     *
     * @param idVacancy   - кандидат у которого меняем этап подбора
     * @param idCandidate - вакансия у которой меняем этап подбора
     * @param idStage     - этап подбора, который необходимо установить
     */
    public void setActiveStage(final String idCandidate, final String idVacancy, final String idStage) {
        Integer sortNumber = getSortStageNumber(idCandidate, idVacancy, idStage);
        try (Connection connection = beginTransaction()) {
            connection.createQuery("UPDATE hrpac_selection_stage_candidates_1 SET this_stage=1,date_start_stage=CURRENT_TIMESTAMP,done=0" +
                            " WHERE hrpac_candidates_id=:idCandidate and hrpac_vacancy_id=:idVacancy and deleted=0 and sort=:sortNumber")
                    .addParameter("idCandidate", idCandidate)
                    .addParameter("idVacancy", idVacancy)
                    .addParameter("sortNumber", sortNumber)
                    .executeUpdate();
            connection.commit();
        }
    }

    /**
     * Создание этапа подбора
     */
    public String createSelectionStage(String name, boolean required, SQL.RequiredPosition requiredPosition, int sort,
                                       boolean massTransfer, boolean attachToVacancy, SQL.ChecksTransferring checksTransferring,
                                       String action, SQL.SelectionStageEvent event) {
        String stageID = gtd.generateRowId();
        Timestamp date = Timestamp.valueOf(LocalDateTime.now().minusHours(3));
        try (Connection connection = beginTransaction()) {
            connection.createQuery("""
                            INSERT INTO hrpac_selection_stage (id, name, date_entered, date_modified, modified_user_id,
                            created_by, deleted, activity, color, required_stage, required_position,
                            position_sort, show_window_for_data, show_window_for_offer, required_candidate_email,
                            show_custom_popup, show_corporate_email_popup, available_for_mass_transfer,
                            allow_attach_to_vacancy, checks_transferring_to_a_stage, selection_stage_actions, event_name)
                            values (:id, :name, :date, :date, '1', '1', '0', '0', '#F6F8F9', :required, :required_position,
                            :sort, '0', '0', '0', '0', '0',:massTransfer, :attachToVacancy, :checksTransferring, :action, :event)""")
                    .addParameter("id", stageID)
                    .addParameter("name", name)
                    .addParameter("date", date)
                    .addParameter("required", required ? "required" : "not_required")
                    .addParameter("required_position", requiredPosition.getValue())
                    .addParameter("sort", sort)
                    .addParameter("massTransfer", mapBooleanToSmallint(massTransfer))
                    .addParameter("attachToVacancy", mapBooleanToSmallint(attachToVacancy))
                    .addParameter("checksTransferring", checksTransferring.getValue())
                    .addParameter("action", action)
                    .addParameter("event", event.getValue())
                    .executeUpdate();
            connection.commit();
        }
        System.out.println("Создан этап подбора с id: " + stageID);
        return stageID;
    }

    /**
     * Получить готовый (или создать новый) id этапа "Сбор документов"
     */
    public String getStageDocumentsCollectionId() {
        try (Connection connection = open()) {
            //получить этап из процесса
            String idDocumentsCollection = connection.createQuery("""
                            SELECT value FROM aow_conditions ac WHERE aow_workflow_id='c69ebf1c-6aa4-dc1d-07a3-62c57cf43e31'
                            AND field='hrpac_selection_stage_name';""")
                    .executeScalar(String.class);
            if (idDocumentsCollection == null) {
                //если нет этапа, то получить наиболее подходящий этап из справочника
                idDocumentsCollection = connection.createQuery("""
                                SELECT id FROM hrpac_selection_stage WHERE deleted=0 AND name LIKE :stageName
                                AND event_name='lkk_candidate_questionnaire_hr'
                                AND checks_transferring_to_a_stage IS NOT NULL
                                AND selection_stage_actions IS NOT NULL;""")
                        .addParameter("stageName", "%" + DOCUMENTS_COLLECTION.getName() + "%")
                        .executeScalar(String.class);
            }
            return idDocumentsCollection == null || idDocumentsCollection.isEmpty() ?
                    //если нет подходящих этапов, то создать новый
                    sql.getSQLSelectionStage()
                            .createSelectionStage(DOCUMENTS_COLLECTION.getName(),
                                    false, REQUIRED_BOTTOM,
                                    96,
                                    false,
                                    false,
                                    CHECK_EMAIL,
                                    "[{\"skip\":\"0\",\"actions\":\"HRPAC_CUSTOM_POPUP\"},{\"skip\":\"1\",\"actions\":\"CORPORATE_EMAIL\"},{\"skip\":\"1\",\"actions\":\"HRPAC_EVENT\"}]",
                                    CANDIDATE_QUESTIONNAIRE_HR)
                    : idDocumentsCollection;
        }
    }

    /**
     * Установить время, выделяемое на этап
     *
     * @param idTemplate - id шаблона в котором будет находиться этап
     * @param stage      - этап для которого нужна настройка времени прохождения
     * @param user       - пользователь (из вакансии), ответственный за этап
     * @param days       - время (в днях), которое устанавливается на этапе
     * @return - возвращает ID записи таблицы sla_responsible_email_template (связь ответственного и шаблона письма)
     */
    @Step("Установить время прохождения на этапе")
    public String setSLATimeOnStage(final String idTemplate, SelectionStage stage, ResponsibleUser user, String emailTemplateId,
                                    final int days) {
        String rowId = gtd.generateRowId();
        String stageId = sql.getSQLSelectionStage().getStageIdByName(stage.getName());
        try (Connection connection = beginTransaction()) {
            final String linkStageTemplateToSelectionStageId =
                    connection.createQuery("""
                                    SELECT id FROM stage_templates_hrpac_selection_stage_1 WHERE stage_templates_id=:idTemplate
                                    AND hrpac_selection_stage_id=:idStage;""")
                            .addParameter("idTemplate", idTemplate)
                            .addParameter("idStage", stageId)
                            .executeScalar(String.class);
            connection.createQuery("""
                            UPDATE stage_templates_hrpac_selection_stage_1 SET sla_time=:slaTime
                            WHERE id=:linkStageTemplateToSelectionStageId;""")
                    .addParameter("slaTime", days * 24 * 60 * 60)
                    .addParameter("linkStageTemplateToSelectionStageId", linkStageTemplateToSelectionStageId)
                    .executeUpdate();
            connection.createQuery("""
                            INSERT INTO sla_responsible_email_template (id, name, date_entered, date_modified,
                            modified_user_id,created_by,deleted,sla_responsible_user,email_template_id,st_temp_sel_stage_id)
                            VALUES (:id, '', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, '1', '1',0,:user,
                            :email_template_id, :linkStageTemplateToSelectionStageId);""")
                    .addParameter("email_template_id", emailTemplateId)
                    .addParameter("id", rowId)
                    .addParameter("user", user.getDbValue())
                    .addParameter("linkStageTemplateToSelectionStageId", linkStageTemplateToSelectionStageId)
                    .executeUpdate();
            connection.commit();

        }
        return rowId;
    }

    public String getRandomRejectionCategory() {
        try (Connection connection = open()) {
            return connection.createQuery("SELECT name FROM hrpac_rejection_categories WHERE deleted=0 ORDER BY random() LIMIT 1;")
                    .executeScalar(String.class);
        }
    }

    public String getRandomRejectionReasons(String category) {
        try (Connection connection = open()) {
            return connection.createQuery("""
                            SELECT name FROM hrpac_rejection_reasons hrr WHERE deleted =0
                            AND hrpac_rejection_categories_id_c
                            IN (SELECT id FROM hrpac_rejection_categories WHERE name = :category)
                            ORDER BY random() LIMIT 1;""")
                    .addParameter("category", category)
                    .executeScalar(String.class);
        }
    }

    /**
     * Переместить этап {stage} в колонку {column} в шаблоне {stageTemplateId}
     *
     * @param stage           - перемещаемый этап
     * @param stageTemplateId - id шаблона этапов подбора
     * @param column          - колонка в которую перемещается этап
     */
    public void moveStageToColumnInStageTemplate(String stageTemplateId, SelectionStage stage, SelectionStageTemplateColumn column) {
        switch (column) {
            case UNUSED_STAGES -> deleteStageInTemplate(stageTemplateId, stage.getName());
            case USED_STAGES -> {
                if (checkLinkStageWithStagesTemplate(stageTemplateId, stage))
                    returnStageToUsedColumnInStagesTemplate(stageTemplateId, stage);
                else
                    addStageToStagesTemplate(stageTemplateId, stage.getName());
            }
        }
    }

    public boolean checkLinkStageWithStagesTemplate(String stageTemplateId, SelectionStage stage) {
        String stageId = getStageIdByName(stage.getName());
        try (Connection connection = open()) {
            return connection.createQuery("""
                            SELECT id IS NOT NULL FROM stage_templates_hrpac_selection_stage_1 sthss
                            WHERE stage_templates_id = :stageTemplateId
                            AND hrpac_selection_stage_id = :stageId;""")
                    .addParameter("stageTemplateId", stageTemplateId)
                    .addParameter("stageId", stageId)
                    .executeScalar(Boolean.class);
        }
    }

    /**
     * Возвращение этапа в колонку "Используемые этап"
     */
    public void returnStageToUsedColumnInStagesTemplate(String stagesTemplateId, SelectionStage stage) {
        try (Connection connection = beginTransaction()) {
            connection.createQuery("""
                            UPDATE stage_templates_hrpac_selection_stage_1 SET deleted=0
                            WHERE deleted=1 and stage_templates_id = :stagesTemplateId
                            and hrpac_selection_stage_id in (SELECT id FROM hrpac_selection_stage WHERE name = :nameStage);""")
                    .addParameter("stagesTemplateId", stagesTemplateId)
                    .addParameter("nameStage", stage.getName())
                    .executeUpdate();
            connection.commit();
        }
    }

    public List<String> getStatusIdsByStageId(String stageId) {
        try (Connection connection = open()) {
            return connection.createQuery("""
                    SELECT id FROM hrpac_selection_stage_status
                    WHERE deleted=0 and id in
                    (select status_id from hrpac_selection_stage_hrpac_selection_stage_statuses where stage_id = :stageId)
                    """)
                    .addParameter("stageId", stageId)
                    .executeScalarList(String.class);
        }
    }



    public enum ChecksDuringTransfer {
        CANDIDATE_EMAIL("Наличие почты у кандидата", "^check_presence_of_candidate_email^"),
        USER_OUTBOUND_EMAIL("Наличие настроенной исходящей почты пользователя", "^check_presence_of_user_outbound_email^");

        @Getter
        private final String checkName;
        private final String checkRecord;

        ChecksDuringTransfer(String checkName, String checkRecord) {
            this.checkName = checkName;
            this.checkRecord = checkRecord;
        }
    }
}
