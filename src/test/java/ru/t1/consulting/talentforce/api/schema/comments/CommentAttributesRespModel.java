package ru.t1.consulting.talentforce.api.schema.comments;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import jdk.jfr.Description;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import ru.t1.consulting.talentforce.utils.extentions.jackson.JsonOffsetDateTime;

import java.time.OffsetDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true)
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
public class CommentAttributesRespModel extends CommentAttributesReqModel {

    @Description("Наименование")
    @JsonProperty("name")
    private String name;

    @Description("Дата создания")
    @JsonProperty("date_entered")
    @JsonSerialize(using = JsonOffsetDateTime.IsoDateTimeZoneS.class)
    @JsonDeserialize(using = JsonOffsetDateTime.IsoDateTimeZoneD.class)
    private OffsetDateTime dateEntered;

    @Description("Дата изменения")
    @JsonProperty("date_modified")
    @JsonSerialize(using = JsonOffsetDateTime.IsoDateTimeZoneS.class)
    @JsonDeserialize(using = JsonOffsetDateTime.IsoDateTimeZoneD.class)
    private OffsetDateTime dateModified;

    @Description("ID создателя")
    @JsonProperty("created_by")
    private String createdBy;

    @Description("Имя создателя")
    @JsonProperty("created_by_name")
    private String createdByName;

    @Description("ID изменившего")
    @JsonProperty("modified_user_id")
    private String modifiedUserId;

    @Description("Имя изменившего")
    @JsonProperty("modified_by_name")
    private String modifiedByName;

    @Description("Флаг удаления записи. \"0\" если запись не была удалена, \"1\" если запись удалили")
    @JsonProperty("deleted")
    private Integer deleted;

    @Description("Флаг рекрутерам")
    @JsonProperty("to_recruits")
    private Integer toRecruits;

    @Description("Флаг СБ")
    @JsonProperty("to_security_service")
    private Integer toSecurityService;

    @Description("Количество вакансий, опубликованных на работных сайтах")
    @JsonProperty("parent_name")
    private String parentName;
}
