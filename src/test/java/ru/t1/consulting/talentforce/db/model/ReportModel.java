package ru.t1.consulting.talentforce.db.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.sql.Timestamp;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class ReportModel {
    private String id;
    private String name;
    private Timestamp date_entered;
    private Timestamp date_modified;
    private String modified_user_id;
    private String created_by;
    private String description;
    private Boolean deleted;
    private String assigned_user_id;
    private String report_module;
    private Integer graphs_per_row;
    private String action_cstm;
    private String link_report;
    private Boolean updatable;
    private String updatable_structure;
    private Boolean sorting_by_selected_fields;
    private String show_when;
}
