package ru.t1.consulting.talentforce.db.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.sql.Timestamp;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class CandidateResumeModel {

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
    private BigDecimal salary;
    private String last_work;
    private String last_post;
    private String experience;
    private String currency_id;
    private String resume_date_upd;
    private String resume_text;
    private String hrpac_sources_id;
    private String resume_url;
    private String specialty;
    private String recognition_resume_id;
    private String about_oneself;
    private String income_type;
    private String skills_ids_val;
    private String candidate_resume_text_id;
    private String skills_training;
    private String shedules;
    private String employment_types;
    private String driver_license_types;
    private String has_vehicle;
    private String resume_self_response;
}
