package ru.t1.consulting.talentforce.api.schema.rolesPermissions;

import lombok.Getter;

public enum ParticipantVacancyPermission {
    CREATED_BY_NAME("created_by_name", "Создано"),
    ASSIGNED_USER_NAME("assigned_user_name", "Рекрутер"),
    MANAGER_ID("manager_id", "Директор проекта/Руководитель проекта"),
    SUPERVISOR_ID("supervisor_id", "Директор БЮ/Зам. директора БЮ"),
    LINE_MANAGER_NAME("line_manager_name", "Линейный руководитель"),
    ADDITIONAL_MANAGERS_IDS("additional_managers_ids", "Дополнительные менеджеры"),
    ADDITIONAL_ASSIGNED_IDS("additional_assigned_ids", "Дополнительные рекрутеры"),
    SPECTATORS_IDS("spectators_ids", "Наблюдатели"),
    TECHNICAL_EXPERTS_IDS("technical_experts_ids", "Технические эксперты"),
    HR_BP_IDS("hr_bp_ids", "HR BP"),
    CB_EMPLOYEE_IDS("cb_employee_ids", "Сотрудник C&B");

    @Getter
    private final String value;

    ParticipantVacancyPermission(String value, String description) {
        this.value = value;
    }
}
