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
public class QuestionnaireModel {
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
    private String verification_stage;
    private String inspector_id;
    private String responsible_hr_id;
    private String vacancy_id;
    private String layout_form;
    private String ticket_type;
    private String structure_cache;
    private String save_request_cache;
    private String duplicate_links;
    private Timestamp date_modified_status;
    private String status_hr;
    private String black_list_links;
    private Date decision_date;
    private Boolean is_complete;
    private Integer timestamp_modified_status;
    private String type_items;
    private Boolean archive;
}