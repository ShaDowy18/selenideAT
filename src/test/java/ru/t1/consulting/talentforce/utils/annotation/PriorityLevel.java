package ru.t1.consulting.talentforce.utils.annotation;

public enum PriorityLevel {
    VERY_HIGH("Очень высокий"),
    HIGH("Высокий"),
    MEDIUM("Средний"),
    LOW("Низкий");

    private final String value;

    PriorityLevel(String v) {
        this.value = v;
    }

    public String value() {
        return this.value;
    }

    public String toString() {
        return this.value();
    }
}
