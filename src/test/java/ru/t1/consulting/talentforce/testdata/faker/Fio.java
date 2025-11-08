package ru.t1.consulting.talentforce.testdata.faker;

import lombok.NonNull;
import org.jetbrains.annotations.Contract;

public record Fio(String lastName, String firstName, String middleName) {

    @Contract(pure = true)
    public @NonNull String getFullName() {
        return lastName + " " + firstName + " " + middleName;
    }
}
