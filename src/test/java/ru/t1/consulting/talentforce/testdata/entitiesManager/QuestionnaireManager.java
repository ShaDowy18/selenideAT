package ru.t1.consulting.talentforce.testdata.entitiesManager;

import io.qameta.allure.Step;
import lombok.Getter;
import org.sql2o.Connection;
import ru.t1.consulting.talentforce.db.model.QuestionnaireModel;
import ru.t1.consulting.talentforce.db.model.UserModel;
import ru.t1.consulting.talentforce.utils.DatabaseConnectionManager;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import static ru.t1.consulting.talentforce.pages.candidatesVerification.BoardVerificationStagesPage.BoardsPages.HR;
import static ru.t1.consulting.talentforce.pages.candidatesVerification.BoardVerificationStagesPage.BoardsPages.SECURITY;
import static ru.t1.consulting.talentforce.testdata.entitiesManager.QuestionnaireManager.VerificationStage.FILLING_IN;

/**
 * Класс для работы с анкетами кандидата
 */
public class QuestionnaireManager extends DatabaseConnectionManager {
    /**
     * Создание модели анкеты
     */
    public QuestionnaireModel createQuestionnaireModel() {
        return QuestionnaireModel.builder()
                .date_entered(Timestamp.valueOf(LocalDateTime.now().minusHours(3).withNano(0)))
                .date_modified(Timestamp.valueOf(LocalDateTime.now().minusHours(3).withNano(0)))
                .deleted(false)
                .layout_form("main_job")
                .ticket_type("type_1")
                .date_modified_status(Timestamp.valueOf(LocalDateTime.now().minusHours(3).withNano(0)))
                .timestamp_modified_status((int) (Timestamp.valueOf(LocalDateTime.now()).getTime() / 1000))
                .is_complete(false)
                .archive(false)
                .build();
    }

    /**
     * Создание анкеты СБ
     */
    public QuestionnaireModel createNewQuestionnaireSecurityService(String userId, String candidateId, String vacancyId) {
        String idQuestionnaire = gtd.generateRowId();
        QuestionnaireModel questionnaire = createQuestionnaireModel();
        questionnaire.setName("Анкета СБ");
        questionnaire.setId(idQuestionnaire);
        questionnaire.setModified_user_id(userId);
        questionnaire.setCreated_by(userId);
        questionnaire.setAssigned_user_id(userId);
        questionnaire.setCandidate_id(candidateId);
        questionnaire.setVerification_stage(FILLING_IN.getKey());
        questionnaire.setVacancy_id(vacancyId);
        questionnaire.setType_items("lkk_candidate_questionnaire");
        try (Connection connection = beginTransaction()) {
            connection.createQuery("""
                            INSERT INTO lkk_candidate_questionnaire (id, name, date_entered, date_modified, modified_user_id,
                            created_by, deleted, assigned_user_id, candidate_id,
                            verification_stage, vacancy_id, layout_form, ticket_type, date_modified_status, is_complete, 
                            timestamp_modified_status, type_items, archive) 
                            VALUES (:id, :name, :date_entered, :date_modified, :modified_user_id,
                            :created_by, :deleted, :assigned_user_id, :candidate_id,
                            :verification_stage, :vacancy_id, :layout_form, :ticket_type, :date_modified_status, :is_complete, 
                            :timestamp_modified_status, :type_items, :archive)""")
                    .bind(questionnaire)
                    .executeUpdate();
            connection.commit();
        }
        System.out.println("ID сгенерированной анкеты: " + questionnaire.getId());
        return sql.getCandidateQuestionnaire(questionnaire.getId(), SECURITY);
    }

    /**
     * Создание анкеты кадров
     */
    public QuestionnaireModel createNewQuestionnaireHR(String userId, String candidateId, String vacancyId) {
        String idQuestionnaire = gtd.generateRowId();
        QuestionnaireModel questionnaire = createQuestionnaireModel();
        questionnaire.setName("Анкета Кадры");
        questionnaire.setId(idQuestionnaire);
        questionnaire.setModified_user_id(userId);
        questionnaire.setCreated_by(userId);
        questionnaire.setAssigned_user_id(userId);
        questionnaire.setCandidate_id(candidateId);
        questionnaire.setStatus_hr(FILLING_IN.getKey());
        questionnaire.setVacancy_id(vacancyId);
        questionnaire.setType_items("lkk_candidate_questionnaire_hr");
        try (Connection connection = beginTransaction()) {
            connection.createQuery("""
                            INSERT INTO lkk_candidate_questionnaire (id, name, date_entered, date_modified, modified_user_id,
                            created_by, deleted, assigned_user_id, candidate_id,
                            status_hr, vacancy_id, layout_form, ticket_type, date_modified_status, is_complete, 
                            timestamp_modified_status, type_items, archive) 
                            VALUES (:id, :name, :date_entered, :date_modified, :modified_user_id,
                            :created_by, :deleted, :assigned_user_id, :candidate_id,
                            :status_hr, :vacancy_id, :layout_form, :ticket_type, :date_modified_status, :is_complete, 
                            :timestamp_modified_status, :type_items, :archive)""")
                    .bind(questionnaire)
                    .executeUpdate();
            connection.commit();
        }
        System.out.println("ID сгенерированной анкеты: " + questionnaire.getId());
        return sql.getCandidateQuestionnaire(questionnaire.getId(), HR);
    }

    /**
     * Удаление анкеты
     */
    public void deleteCandidateQuestionnaire(QuestionnaireModel questionnaire) {
        deleteCandidateQuestionnaire(questionnaire.getId());
    }

    @Step("Удаление анкеты")
    public void deleteCandidateQuestionnaire(String questionnaireId) {
        try (Connection connection = open()) {
            connection.createQuery("UPDATE lkk_candidate_questionnaire SET deleted=1 WHERE id=:questionnaireId;")
                    .addParameter("questionnaireId", questionnaireId)
                    .executeUpdate();
            connection.commit();
        }
    }

    /**
     * Поменять статус анкеты СБ кандидата
     */
    public void setStatusCandidateQuestionnaireSecurityService(QuestionnaireModel questionnaire, VerificationStage verificationStage) {
        setStatusCandidateQuestionnaireSecurityService(questionnaire.getId(), verificationStage.getKey());
    }

    @Step("Смена статуса анкеты СБ")
    public void setStatusCandidateQuestionnaireSecurityService(String questionnaireId, String nameStage) {
        Timestamp date_modified = Timestamp.valueOf(LocalDateTime.now().minusHours(3).withNano(0));
        int timestamp_modified_status =  (int) (Timestamp.valueOf(LocalDateTime.now()).getTime() / 1000);
        try (Connection connection = open()) {
            connection.createQuery("UPDATE lkk_candidate_questionnaire SET verification_stage=:nameStage," +
                            " date_modified=:date_modified,timestamp_modified_status=:timestamp_modified_status WHERE id=:questionnaireId;")
                    .addParameter("nameStage", nameStage)
                    .addParameter("questionnaireId", questionnaireId)
                    .addParameter("date_modified", date_modified)
                    .addParameter("timestamp_modified_status", timestamp_modified_status)
                    .executeUpdate();
            connection.commit();
        }
    }

    /**
     * Назначить проверяющего на анкету
     */
    public void setInspectorForCandidateQuestionnaire(QuestionnaireModel questionnaire, UserModel user) {
        setInspectorForCandidateQuestionnaire(questionnaire.getId(), user.getId());
    }

    @Step("Назначение проверяющего по анкете")
    public void setInspectorForCandidateQuestionnaire(String questionnaireId, String userId) {
        try (Connection connection = open()) {
            connection.createQuery("UPDATE lkk_candidate_questionnaire SET inspector_id=:userId WHERE id=:questionnaireId;")
                    .addParameter("userId", userId)
                    .addParameter("questionnaireId", questionnaireId)
                    .executeUpdate();
            connection.commit();
        }
    }

    @Getter
    public enum VerificationStage {
        FILLING_IN("filling_in", "Ожидаем заполнения анкеты"),
        PENDING_VERIFICATION("pending_verification", "Ожидает проверки"),
        ON_CLARIFYING("on_clarifying", "На уточнении"),
        AGREED("agreed", "Согласовано"),
        PRE_APPROVED("pre_approved", "Предварительно согласован"),
        FINAL_INSPECTION("final_inspection", "На финальной проверке"),
        ON_VERIFYING("on_verifying", "На проверке"),
        CANCELLED("cancelled", "Отменено"),
        POLYGRAPH("polygraph", "Полиграф"),
        REJECTION("rejection", "Отказ"),
        FILLING_OUT("filling_out", "Анкета отправлена"),
        QUESTIONNAIRE_VERIFIED("checket_out", "Анкета проверена");

        final String key;
        final String value;

        VerificationStage(String key, String value) {
            this.key = key;
            this.value = value;

        }
    }
}