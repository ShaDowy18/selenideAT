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
public class ValuePage4Dto {

    @JsonProperty("value")
    public List<ValueFileDto> value;
    @JsonProperty("id")
    private String id;
    @JsonProperty("sub_group_num")
    private String subGroupNum;
}
