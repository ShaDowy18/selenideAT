package ru.t1.consulting.talentforce.utils.extentions.jackson.chrono;

import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.JsonDeserializer;
import ru.t1.consulting.talentforce.utils.extentions.jackson.OffsetDateTimes;

import java.io.IOException;
import java.time.OffsetDateTime;
import java.time.format.DateTimeFormatter;
import java.util.function.BiFunction;

public class ChronoDeserializer extends JsonDeserializer<OffsetDateTime> {
    private final DateTimeFormatter formatter;
    private final BiFunction<String, DateTimeFormatter, OffsetDateTime> formatFunction;

    public ChronoDeserializer(DateTimeFormatter formatter, BiFunction<String, DateTimeFormatter, OffsetDateTime> formatFunction) {
        this.formatter = formatter;
        this.formatFunction = formatFunction;
    }

    @Override
    public OffsetDateTime deserialize(JsonParser parser, DeserializationContext context) {
        try {
            String from = parser.getText();
            if (from == null || from.equals("null") || from.isEmpty()) return null;
            return formatFunction.apply(from, formatter);
        } catch (IOException e) {
            return null;
        }
    }

    /**
     * String -> OffsetDateTime
     * для форматов, в которых записана информация о дне и времени и зоне
     */
    public static class FromDateTimeAndZone extends ChronoDeserializer {
        public FromDateTimeAndZone(DateTimeFormatter formatter) {
            super(formatter, OffsetDateTimes::fromDateTimeAndZone);
        }
    }

    /**
     * String -> OffsetDateTime
     * для форматов, в которых записана информация о дне и времени
     */
    public static class FromDateTime extends ChronoDeserializer {
        public FromDateTime(DateTimeFormatter formatter) {
            super(formatter, OffsetDateTimes::fromDateTime);
        }
    }

    /**
     * String -> OffsetDateTime
     * для форматов, в которых записана только информация о дне
     */
    public static class FromDate extends ChronoDeserializer {
        public FromDate(DateTimeFormatter formatter) {
            super(formatter, OffsetDateTimes::fromDate);
        }
    }

}
