package ru.t1.consulting.talentforce.api.dto.lkk;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ValueFileDto {

    @JsonProperty("id")
    public String id;

    @JsonProperty("size")
    public int size;

    @JsonProperty("name")
    public String name;

    @JsonProperty("get")
    public String get;
}
