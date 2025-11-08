package ru.t1.consulting.talentforce.api.schema.vacancy;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import ru.t1.consulting.talentforce.db.model.UserModel;

import java.math.BigDecimal;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class VacancyRequestModel {
    private Integer number;
    private String title;
    private String businessUnit;
    private String department;
    private String reason;
    private String project;
    private String grade;
    private String location;
    private String address;
    private String experienceFrom;
    private String experienceTo;
    private BigDecimal salaryMin;
    private BigDecimal salaryMax;
    private String currency;
    private String bonusValue;
    private String skill;
    private String skill2;
    private String skillDis;
    private String skillDis2;
    private String demands;
    private String responsibilities;
    private String conditions;
    private UserModel director;
    private UserModel projectDirector;
    private UserModel technicalExp;
    private UserModel managerAdd;
    private UserModel lineManager;
    private UserModel watcher;
    private UserModel recruiterAdd;
    private String directorName;
    private String projectDirectorName;
    private String technicalExpName;
    private String managerAddName;
    private String lineManagerName;
    private String watcherName;
    private String recruiterAddName;
    private String pdfTemplate;
    private String levelDiff;
    private String vacancyUrl;
}
