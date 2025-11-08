package ru.t1.consulting.talentforce.api.schema.rolesPermissions;

import lombok.Getter;

public enum ApplyForCandidatePermissions {

    ALL("90", "Все"),
    NOT_INSTALLED("0", "Не установлено"),
    NOT("-99", "Нет доступа");

    @Getter
    private final String value;

    ApplyForCandidatePermissions(String value, String description) {
        this.value = value;
    }
}
