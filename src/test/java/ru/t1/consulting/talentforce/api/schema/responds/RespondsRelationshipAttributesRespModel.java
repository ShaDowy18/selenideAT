package ru.t1.consulting.talentforce.api.schema.responds;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import jdk.jfr.Description;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import ru.t1.consulting.talentforce.api.schema.candidate.response.CandidateAttributesRespModel;

import java.util.ArrayList;

@Data
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(callSuper = true)
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
public class RespondsRelationshipAttributesRespModel extends CandidateAttributesRespModel {

    @Description("Тип отклика")
    @JsonProperty("type")
    private String type;

    @Description("ID отклика")
    @JsonProperty("id")
    private String id;

    @Description("Средства связи кандитата")
    @JsonProperty("Links")
    private ArrayList<Links> links;
}
