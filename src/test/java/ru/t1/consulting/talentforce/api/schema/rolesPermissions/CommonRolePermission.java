package ru.t1.consulting.talentforce.api.schema.rolesPermissions;

import lombok.Getter;

@Getter
public enum CommonRolePermission {
    ALL("90", "Все"),
    GROUP("80", "Групповая"),
    NOT_INSTALLED("0", "Не установлено"),
    NOT("-99", "Нет"),
    CREATOR("75", "Создатель"), // Использовать только для модуля Кандидат
    RESPONSIBLE("75", "Ответственный"), // Использовать только для SLA
    INSTALL("1", "Флаг установлен");

    private final String value;

    CommonRolePermission(String value, String description) {
        this.value = value;
    }
}
