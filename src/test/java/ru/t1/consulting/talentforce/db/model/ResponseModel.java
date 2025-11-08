package ru.t1.consulting.talentforce.db.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.sql.Date;
import java.sql.Timestamp;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ResponseModel {
    private String id;
    private String name;
    private Timestamp date_entered;
    private Timestamp date_modified;
    private String modified_user_id;
    private String created_by;
    private String description;
    private Boolean deleted;
    private String assigned_user_id;
    private String candidate_id;
    private Boolean checked;
    private String check_status;
    private String vacancy_id;
    private String vacancy_job_type;
    private String last_name;
    private String first_name;
    private String middle_name;
    private Date birth_date;
    private String email;
    private String phone;
    private String candidate_data_field;
    private String possible_respond_duplicates;
    private String respond_duplicates;
    private String possible_candidate_duplicates;
    private String candidate_tags;
    private String published_vacancy_id;
    private String external_id;
    private String messages;
    private String currency_id;
    private String work_site;
    private String city;
    private String owner_user_id;
    private String link_resume;
    private String recommender_name;
    private String recommender_email;
    private String hrpac_sources_id;
    private Integer match_score;
    private String ai_description;
    private String ai_scored;
    private String match_level;
    private String recognition_status;
}
