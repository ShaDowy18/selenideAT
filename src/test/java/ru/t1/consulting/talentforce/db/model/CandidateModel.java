package ru.t1.consulting.talentforce.db.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.sql.Date;
import java.sql.Timestamp;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@JsonIgnoreProperties(ignoreUnknown = true)
public class CandidateModel {
    private String id;
    private String name;
    private Timestamp date_entered;
    private Timestamp date_modified;
    private String modified_user_id;
    private String created_by;
    private String description;
    private Boolean deleted;
    private String assigned_user_id;
    private String last_name;
    private String first_name;
    private String middle_name;
    private Date birth_date;
    private String age;
    private String gender;
    private String hrpac_cities_id_c;
    private String photo;
    private BigDecimal salary;
    private String currency_id;
    private String last_work;
    private String last_post;
    private String experience_from;
    private String experience;
    private Timestamp resume_date_upd;
    private String resume_text;
    private String hrpac_sources_id_c;
    private String resume_url;
    private Boolean self_response;
    private String specialty;
    private String talantix_id;
    private Integer candidates_number;
    private String hrpac_selection_stage_id_c;
    private Date year_of_birth;
    private Boolean telegram_checked;
    private String login;
    private String pass;
    private String recognition_resume_id;
    private Timestamp date_pass_entered;
    private String pd_status;
    private String vacancy_progress;
    private String communications;
    private String first_letter_of_ln;
    private String skills_training;
    private String about_oneself;
    private String nationality;
    private String ready_for_relocation;
    private String ready_for_business_trip;
    private String marital_status;
    private String has_children;
    private String has_permission_for_work_in_russia;
    private String city;
    private String income_type;
    private String candidate_resume_text_id;
    private String tags_ids_val;
    private String skills_ids_val;
    private String hrpac_candidates_resume_id;
    private String fill_resume_text;
    private String candidate_status;
    private String resume_self_response;
}
