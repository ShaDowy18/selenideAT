package ru.t1.consulting.talentforce.utils;

import java.sql.Timestamp;
import java.time.*;
import java.time.format.DateTimeFormatter;

public class MoscowDateAndTimeConverter {
    private static final ZoneId MOSCOW_ZONE = ZoneId.of("Europe/Moscow");

    public static ZonedDateTime getCurrentMoscowTime() {
        return ZonedDateTime.now(MOSCOW_ZONE);
    }

    public static String now() {
        return getCurrentMoscowTime().format(DateTimeFormatter.ofPattern("HH:mm"));
    }

    public static String formatDDMMYYYY() {
        return getCurrentMoscowTime().format(DateTimeFormatter.ofPattern("dd.MM.yyyy"));
    }

    public static String formatDDMMYYYY_HH() {
        return getCurrentMoscowTime().format(DateTimeFormatter.ofPattern("dd.MM.yyyy HH"));
    }

    public static String formatDDMMYYYY_HHMM() {
        return getCurrentMoscowTime().format(DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm"));
    }

    public static String formatDDMMYYYY_HHMM(Timestamp timestamp) {
        LocalDateTime baseTime = timestamp.toLocalDateTime();
        LocalDateTime moscowTime = baseTime.plusHours(3);
        return moscowTime.format(DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm"));
    }

    public static String formatDDMMYYYY_HHMMSS() {
        return getCurrentMoscowTime().format(DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm:ss"));
    }
}
