package ru.t1.consulting.talentforce.api.schema.candidate;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotNull;
import jdk.jfr.Description;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class DuplicatesModel {

    @NotNull
    @Description("Идентификатор записи")
    @JsonProperty("id")
    private String id;

    @NotNull
    @Description("Модуль поиска дублей")
    @JsonProperty("type")
    private String type;
}
