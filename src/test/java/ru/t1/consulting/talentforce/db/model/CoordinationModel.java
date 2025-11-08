package ru.t1.consulting.talentforce.db.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.sql.Date;
import java.sql.Timestamp;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class CoordinationModel {
    private String id;
    private String name;
    private Timestamp date_entered;
    private Timestamp date_modified;
    private String modified_user_id;
    private String created_by;
    private String description;
    private Boolean deleted;
    private String assigned_user_id;
    private String status;
    private Date coordination_term;
    private Boolean finalize;
    private String entity_type;
    private String entity_id;
    private String hrpac_coordination_plan_id;
    private String hrpac_coordination_scenarios_id;
    private String hrpac_vacancy_id;
    private Integer coordination_requests_number;
}
