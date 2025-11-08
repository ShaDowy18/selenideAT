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
@Builder
@AllArgsConstructor
@NoArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class VacancyModel {
    private String id;
    private String name;
    private Timestamp date_entered;
    private Timestamp date_modified;
    private String modified_user_id;
    private String created_by;
    private String description;
    private boolean deleted;
    private String assigned_user_id;
    private String hrpac_business_units_id_c;
    private String hrpac_departments_id_c;
    private String project_id_c;
    private String hrpac_cities_id_c;
    private String user_id_c;
    private String user_id1_c;
    private String user_id2_c;
    private String hrpac_vacancy_statuses_id_c;
    private BigDecimal salary_min;
    private BigDecimal salary_max;
    private String salary_val;
    private String currency_id;
    private Integer amount;
    private String stack;
    private Date date_accept;
    private Date date_going;
    private String hrpac_vacancy_names_id_c;
    private String other_name;
    private String grade;
    private String reason_for_opening_id;
    private String vacansy_url;
    private String test_url;
    private String hrpac_vacancy_difficulty_level_id;
    private String hrpac_vacancy_template_id;
    private boolean office_job;
    private String office_adress;
    private boolean remote_job;
    private String job_experience_from;
    private String job_experience_to;
    private boolean bonuses;
    private String frequency;
    private boolean external_customer;
    private String demands;
    private String external_customer_contact;
    private Timestamp date_status_modified;
    private String direction_section;
    private String line_manager_id;
    private String hrpac_vacancy_user_name;
    private Integer total_amount;
    private boolean publication;
    private String template_id;
    private String manning_table_id;
    private String hrpac_subdivision_id;
    private String head_pm_id;
    private String head_rd_id;
    private String additional_managers_ids_val;
    private String additional_assigned_ids_val;
    private String spectators_ids_val;
    private String stack_skills_ids_val;
    private String desirable_skills_ids_val;
    private String conditions;
    private String technical_experts_ids_val;
    private String hr_bp_ids_val;
    private String cb_employee_ids_val;
    private String hrpac_coordination_request_id;
    private Integer vacancy_number;
    private String vacancy_type;
    private String parent_id;
    private boolean isconfidential;
    private String confidential_view_ids_val;
    private String confidential_edit_ids_val;
    private String publications;
    private Integer high_level_threshhold;
    private Integer medium_level_threshhold;
}
