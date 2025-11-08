package ru.t1.consulting.talentforce.api.dto.lkk;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigInteger;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class AnswerDto {

    @JsonProperty("related_from_candidate_field")
    private String relatedFromCandidateField;

    @JsonProperty("answer_type")
    private String answerType;

    @JsonProperty("id")
    private String id;

    @JsonProperty("answer_id")
    private String answerId;

    @JsonProperty("value")
    private String value;

    @JsonProperty("sub_group_num")
    private BigInteger subGroupNum;

    @JsonProperty("additional")
    private boolean additional;

}