package ru.t1.consulting.talentforce.api.schema.rolesPermissions;

import lombok.Getter;

import static ru.t1.consulting.talentforce.TFProject.sql;

@Getter
public enum AccessToStagesPermission {
    CUSTOMER_RESUME("Резюме у Заказчика"),
    SCHEDULED_INTERVIEW_INTERNAL_CUSTOMER("Интервью с внут. зак."),
    RESUME_EXTERNAL_CUSTOMER("Резюме у внешнего Заказчика"),
    TEST_TASK("Тестовое задание"),
    SECURITY_SERVICE("Служба безопасности"),
    ADDED("Добавлен"),
    QUESTIONNAIRE("Сбор документов (анкета)"),
    SCHEDULED_INTERVIEW_EXTERNAL_CUSTOMER("Интервью с внеш. зак."),
    REJECTION("Отказ"),
    APPROVED("Принят"),
    EXIT_PREPARATION("Подготовка к выходу"),
    OFFER("Оффер"),
    PHONE_INTERVIEW("Телефонное интервью"),
    INTERVIEW_RECRUITER("Интервью с рекрутером");
    //DOCUMENTS_COLLECTION("Сбор документов"),;

    private final String name;
    private final String idStage;

    AccessToStagesPermission(String nameStage) {
        this.name = nameStage;
        this.idStage = sql.getSQLSelectionStage().getStageIdByName(nameStage);
    }
}
