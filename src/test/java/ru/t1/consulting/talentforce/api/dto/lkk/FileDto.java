package ru.t1.consulting.talentforce.api.dto.lkk;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

public class FileDto {

    @JsonProperty("answer_id")
    private List<String> answerId;

    @JsonProperty("id")
    private String id;

    @JsonProperty("answer_type")
    private String answerType;

    @JsonProperty("related_from_candidate_field")
    private String relatedFromCandidateField;
}
