package ru.t1.consulting.talentforce.utils.extentions.jackson;

import java.time.*;
import java.time.format.DateTimeFormatter;

public class OffsetDateTimes {

    public static OffsetDateTime fromDateTimeAndZone(String source, DateTimeFormatter formatter) {
        return OffsetDateTime.parse(source, formatter);
    }

    public static OffsetDateTime fromDateTime(String source, DateTimeFormatter formatter) {
        return OffsetDateTime.of(LocalDateTime.parse(source, formatter), ZoneOffset.ofHours(3));
    }

    public static OffsetDateTime fromDate(String source, DateTimeFormatter formatter) {
        return OffsetDateTime.of(LocalDate.parse(source, formatter), LocalTime.MIDNIGHT, ZoneOffset.UTC);
    }
}
