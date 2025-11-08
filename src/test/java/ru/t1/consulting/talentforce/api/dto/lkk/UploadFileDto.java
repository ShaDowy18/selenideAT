package ru.t1.consulting.talentforce.api.dto.lkk;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class UploadFileDto {

    @JsonProperty("value")
    public List<ValuePage4Dto> value;
    @JsonProperty("answer_id")
    private List<String> answerId;
    @JsonProperty("id")
    private String id;
    @JsonProperty("answer_type")
    private String answerType;
    @JsonProperty("related_from_candidate_field")
    private String relatedFromCandidateField;
}
