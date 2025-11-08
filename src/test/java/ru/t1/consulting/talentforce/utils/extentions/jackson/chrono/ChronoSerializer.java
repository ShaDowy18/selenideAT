package ru.t1.consulting.talentforce.utils.extentions.jackson.chrono;

import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.databind.JsonSerializer;
import com.fasterxml.jackson.databind.SerializerProvider;

import java.io.IOException;
import java.time.OffsetDateTime;
import java.time.format.DateTimeFormatter;

public class ChronoSerializer extends JsonSerializer<OffsetDateTime> {
    private final DateTimeFormatter formatter;

    public ChronoSerializer(DateTimeFormatter formatter) {
        this.formatter = formatter;
    }

    @Override
    public void serialize(OffsetDateTime value, JsonGenerator generator, SerializerProvider serializers) throws IOException {
        generator.writeString(formatter.format(value));
    }
}
