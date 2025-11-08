package ru.t1.consulting.talentforce.api.schema.candidate;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import jakarta.validation.constraints.NotNull;
import jdk.jfr.Description;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import ru.t1.consulting.talentforce.utils.extentions.jackson.JsonOffsetDateTime;

import java.time.OffsetDateTime;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class DocumentsModel {

    @NotNull
    @Description("Идентификатор файла")
    @JsonProperty("id")
    private String id;

    @Description("Дата создания записи")
    @JsonProperty("date_entered")
    @JsonSerialize(using = JsonOffsetDateTime.IsoDateTimeS.class)
    @JsonDeserialize(using = JsonOffsetDateTime.IsoDateTimeD.class)
    private OffsetDateTime dateEntered;

    @NotNull
    @Description("Наименование файла")
    @JsonProperty("filename")
    private String filename;

    @NotNull
    @Description("Расширение файла")
    @JsonProperty("file_ext")
    private String fileExt;

    @NotNull
    @Description("Тип файла")
    @JsonProperty("file_mime_type")
    private String fileMimeType;
}
