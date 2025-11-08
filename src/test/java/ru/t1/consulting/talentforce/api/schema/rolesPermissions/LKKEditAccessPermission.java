package ru.t1.consulting.talentforce.api.schema.rolesPermissions;

import lombok.Getter;

@Getter
public enum LKKEditAccessPermission {
    NOT_SELECTED("", "Ничего не выбрано"),
    LKK_CANDIDATE_QUESTIONNAIRE("lkk_candidate_questionnaire", "Анкета СБ"),
    LKK_CANDIDATE_QUESTIONNAIRE_HR("lkk_candidate_questionnaire_hr", "Анкета Кадры");

    private final String value;

    LKKEditAccessPermission(String value, String description) {
        this.value = value;
    }
}
