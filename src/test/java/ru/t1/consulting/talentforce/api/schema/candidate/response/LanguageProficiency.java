package ru.t1.consulting.talentforce.api.schema.candidate.response;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import jdk.jfr.Description;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class LanguageProficiency {

    @Description("")
    @JsonProperty("")
    public String id;

    @Description("")
    @JsonProperty("")
    public String sort;

    @Description("")
    @JsonProperty("")
    public ArrayList<Field> fields;
}
