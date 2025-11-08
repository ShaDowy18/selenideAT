package ru.t1.consulting.talentforce.api.schema.coordination.offer;

import com.google.gson.annotations.SerializedName;
import lombok.Builder;
import lombok.Data;
import lombok.Getter;
import lombok.Setter;
import org.jetbrains.annotations.NotNull;

import static ru.t1.consulting.talentforce.testdata.entitiesManager.CoordinationScenarioManager.EntityType.OFFER;

@Data
@Getter
@Setter
@Builder
public class OfferModel {

    @Builder.Default
    @SerializedName("module")
    public String module = OFFER.getValue();

    @Builder.Default
    @SerializedName("jsqon_return")
    public int jsonReturn = 1;

    @Builder.Default
    @SerializedName("to_pdf")
    public boolean toPdf = true;

    @Builder.Default
    @SerializedName("record")
    public String record = "";

    @NotNull
    @SerializedName("action")
    public String action;

    @NotNull
    @SerializedName("candidate_id")
    public String candidateId;

    @NotNull
    @SerializedName("vacancy_id")
    public String vacancyId;

    @Builder.Default
    @SerializedName("need_coordination")
    public int needCoordination = 1;

    @Builder.Default
    @SerializedName("finalize_coordination")
    public int finalizeCoordination = 0;

    @Builder.Default
    @SerializedName("template_name")
    public String templateName = "Основной оффер";

    @NotNull
    @SerializedName("offer_date")
    public String offerDate;

    @NotNull
    @SerializedName("candidate_last_name")
    public String candidateLastName;

    @NotNull
    @SerializedName("candidate_first_name")
    public String candidateFirstName;

    @NotNull
    @SerializedName("candidate_middle_name")
    public String candidateMiddleName;

    @NotNull
    @SerializedName("personal_expression")
    public String personalExpression;

    @NotNull
    @SerializedName("project_name")
    public String projectName;

    @NotNull
    @SerializedName("line_manager_name")
    public String lineManagerName;

    @NotNull
    @SerializedName("line_manager_id")
    public String lineManagerId;

    @NotNull
    @SerializedName("location")
    public String location;

    @NotNull
    @SerializedName("vacancy_names_name")
    public String vacancyNamesName;

    @NotNull
    @SerializedName("salary")
    public String salary;

    @Builder.Default
    @SerializedName("salary_during_probation")
    public String salaryDuringProbation = "";

    @Builder.Default
    @SerializedName("bonuses")
    public String bonuses = "";

    @Builder.Default
    @SerializedName("probation")
    public String probation = "";

    @Builder.Default
    @SerializedName("job_mode")
    public String job_mode = "flexible_40";

    @Builder.Default
    @SerializedName("duration")
    public String duration = "";

    @Builder.Default
    @SerializedName("layout_form")
    public String layoutForm = "main_job";

    @Builder.Default
    @SerializedName("business_trip")
    public String business_trip = "";

    @SerializedName("main_tasks")
    public String mainTasks;

    @Builder.Default
    @SerializedName("template_id")
    public String templateId = "c0379176-5023-ed9c-5339-616ea24684da";

    @SerializedName("project_id")
    public String projectId;

    @SerializedName("vacancy_names_id")
    public String vacancyNamesId;
}
