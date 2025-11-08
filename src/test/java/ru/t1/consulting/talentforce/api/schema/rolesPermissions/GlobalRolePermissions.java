package ru.t1.consulting.talentforce.api.schema.rolesPermissions;

import lombok.Getter;

@Getter
public enum GlobalRolePermissions {

    NOT_INSTALLED("0", "Не установлено"),
    AVAILABLE("89", "Доступен"),
    BLOCKED("-98", "Заблокирован");

    private final String value;

    GlobalRolePermissions(String value, String ignoredDescription) {
        this.value = value;
    }
}
