package ru.t1.consulting.talentforce.api.schema.comments;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import jdk.jfr.Description;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class CommentAttributesReqModel {

    @Description("Содержимое комментария")
    @JsonProperty("text")
    private String text;

    @Description("Идентификатор автора комментария")
    @JsonProperty("parent_type")
    private String parentType;

    @Description("Идентификатор родительского комментария")
    @JsonProperty("parent_id")
    private String parentId;
}
