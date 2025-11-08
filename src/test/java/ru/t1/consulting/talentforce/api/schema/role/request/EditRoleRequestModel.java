package ru.t1.consulting.talentforce.api.schema.role.request;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.*;
import ru.t1.consulting.talentforce.api.schema.rolesPermissions.*;

import java.util.List;

import static ru.t1.consulting.talentforce.api.schema.rolesPermissions.LKKEditAccessPermission.LKK_CANDIDATE_QUESTIONNAIRE;
import static ru.t1.consulting.talentforce.api.schema.rolesPermissions.LKKEditAccessPermission.LKK_CANDIDATE_QUESTIONNAIRE_HR;

/**
 * Дефолтные значения устанавливаются под роль "Рекрутер"
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor(force = true)
@JsonInclude(JsonInclude.Include.NON_NULL)
public class EditRoleRequestModel {

    /**
     * {@link GlobalRolePermissions}
     * {@link CommonRolePermission}
     */
    @NonNull
    @Builder.Default
    @JsonProperty("action")
    private String action = "Save";

    @NonNull
    @Builder.Default
    @JsonProperty("return_action")
    private String returnAction = "DetailView";

    @NonNull
    @Builder.Default
    @JsonProperty("module")
    private String module = "ACLRoles";

    @NonNull
    @Builder.Default
    @JsonProperty("return_module")
    private String returnModule = "ACLRoles";

    @NonNull
    @JsonProperty("record")
    private String record;

    @NonNull
    @JsonProperty("return_record")
    private String returnRecord;

    @NonNull
    @Builder.Default
    @JsonProperty("custom_role[AccessToAdminPanel]")
    private String accessToAdministration = CommonRolePermission.INSTALL.getValue();

    // ====================HRPAC_CANDIDATES======================
    @NonNull
    @Builder.Default
    @JsonProperty("custom_role[HRPAC_CANDIDATES][permission][]")
    private String hrpacCandidatesPermission = GlobalRolePermissions.AVAILABLE.getValue();

    @NonNull
    @Builder.Default
    @JsonProperty("custom_role[HRPAC_CANDIDATES][delete][]")
    private String hrpacCandidatesDelete = CommonRolePermission.ALL.getValue();

    @NonNull
    @Builder.Default
    @JsonProperty("custom_role[HRPAC_CANDIDATES][edit][]")
    private String hrpacCandidatesEdit = CommonRolePermission.ALL.getValue();

    @NonNull
    @Builder.Default
    @JsonProperty("custom_role[HRPAC_CANDIDATES][list][]")
    private String hrpacCandidatesList = CommonRolePermission.ALL.getValue();

    @NonNull
    @Builder.Default
    @JsonProperty("custom_role[HRPAC_CANDIDATES][detail][]")
    private String hrpacCandidatesDetail = CommonRolePermission.ALL.getValue();

    @NonNull
    @Builder.Default
    @JsonProperty("custom_role[HRPAC_CANDIDATES][create]")
    private String hrpacCandidatesCreate = CommonRolePermission.INSTALL.getValue();

    @NonNull
    @Builder.Default
    @JsonProperty("custom_role[HRPAC_CANDIDATES][import_candidates]")
    private String hrpacCandidatesImportCandidates = CommonRolePermission.INSTALL.getValue();

    @NonNull
    @Builder.Default
    @JsonProperty("custom_role[HRPAC_CANDIDATES][sla][]")
    private String hrpacCandidatesSlaOnStage = CommonRolePermission.ALL.getValue();

    /**
     * {@link ApplyForCandidatePermissions}
     */
    @NonNull
    @Builder.Default
    @JsonProperty("custom_role[HRPAC_CANDIDATES][apply_for][]")
    private String hrpacCandidatesApplyFor = ApplyForCandidatePermissions.ALL.getValue();

    @NonNull
    @Builder.Default
    @JsonProperty("custom_role[HRPAC_CANDIDATES][share_candidate_in_telegram]")
    private String hrpacCandidatesShareCandidateInTelegram = CommonRolePermission.INSTALL.getValue();

    @NonNull
    @Builder.Default
    @JsonProperty("custom_role[HRPAC_CANDIDATES][generate_link]")
    private String hrpacCandidatesGenerateLink = CommonRolePermission.INSTALL.getValue();

    @NonNull
    @Builder.Default
    @JsonProperty("custom_role[HRPAC_CANDIDATES][send_mail]")
    private String hrpacCandidatesSendMail = CommonRolePermission.INSTALL.getValue();

    @NonNull
    @Builder.Default
    @JsonProperty("custom_role[HRPAC_CANDIDATES][form_offer]")
    private String hrpacCandidatesFormOffer = CommonRolePermission.INSTALL.getValue();

    @NonNull
    @Builder.Default
    @JsonProperty("custom_role[HRPAC_CANDIDATES][send_pd]")
    private String hrpacCandidatesSendPd = CommonRolePermission.INSTALL.getValue();

    @NonNull
    @Builder.Default
    @JsonProperty("custom_role[HRPAC_CANDIDATES][create_event]")
    private String hrpacCandidatesCreateEvent = CommonRolePermission.INSTALL.getValue();

    @Builder.Default
    @JsonProperty("custom_role[HRPAC_CANDIDATES][save_resume]")
    private String hrpacCandidatesSaveResume = CommonRolePermission.INSTALL.getValue();

    @Builder.Default
    @JsonProperty("custom_role[HRPAC_CANDIDATES][export_resume]")
    private String hrpacCandidatesExportResume = CommonRolePermission.INSTALL.getValue();

    /**
     * {@link AccessToStagesPermission}
     */
    @JsonProperty("custom_role[HRPAC_CANDIDATES][access_to_stages][]")
    private String hrpacCandidatesAccessToStages;


    // ====================HRPAC_VACANCY======================
    @NonNull
    @Builder.Default
    @JsonProperty("custom_role[HRPAC_VACANCY][permission][]")
    private String hrpacVacancyPermission = GlobalRolePermissions.AVAILABLE.getValue();

    @NonNull
    @Builder.Default
    @JsonProperty("custom_role[HRPAC_VACANCY][delete][]")
    private String hrpacVacancyDelete = CommonRolePermission.ALL.getValue();

    @NonNull
    @Builder.Default
    @JsonProperty("custom_role[HRPAC_VACANCY][edit][]")
    private String hrpacVacancyEdit = CommonRolePermission.ALL.getValue();

    @NonNull
    @Builder.Default
    @JsonProperty("custom_role[HRPAC_VACANCY][edit_coordination][]")
    private String hrpacVacancyEditCoordination = CommonRolePermission.ALL.getValue();

    @NonNull
    @Builder.Default
    @JsonProperty("custom_role[HRPAC_VACANCY][list][]")
    private String hrpacVacancyList = CommonRolePermission.ALL.getValue();

    @NonNull
    @Builder.Default
    @JsonProperty("custom_role[HRPAC_VACANCY][detail][]")
    private String hrpacVacancyDetail = CommonRolePermission.ALL.getValue();

    @NonNull
    @Builder.Default
    @JsonProperty("custom_role[HRPAC_VACANCY][create]")
    private String hrpacVacancyCreate = CommonRolePermission.INSTALL.getValue();

    @NonNull
    @Builder.Default
    @JsonProperty("custom_role[HRPAC_VACANCY][publish]")
    private String hrpacVacancyPublish = CommonRolePermission.INSTALL.getValue();

    @NonNull
    @Builder.Default
    @JsonProperty("custom_role[HRPAC_VACANCY][massupdate]")
    private String hrpacVacancyMassUpdate = CommonRolePermission.INSTALL.getValue();

    @NonNull
    @Builder.Default
    @JsonProperty("custom_role[HRPAC_VACANCY][open_positions][]")
    private String hrpacVacancyOpenPositions = CommonRolePermission.ALL.getValue();

    @NonNull
    @Builder.Default
    @JsonProperty("custom_role[HRPAC_VACANCY][cancel_positions][]")
    private String hrpacVacancyCancelPositions = CommonRolePermission.ALL.getValue();

    @NonNull
    @Builder.Default
    @JsonProperty("custom_role[HRPAC_VACANCY][status_id][]")
    private String hrpacVacancyStatusId = CommonRolePermission.ALL.getValue();

    @NonNull
    @Builder.Default
    @JsonProperty("custom_role[HRPAC_VACANCY][change_selection_stage][]")
    private String hrpacVacancyChangeSelectionStage = CommonRolePermission.ALL.getValue();

    @NonNull
    @Builder.Default
    @JsonProperty("custom_role[HRPAC_VACANCY][pick_candidate]")
    private String hrpacVacancyPickCandidate = CommonRolePermission.INSTALL.getValue();

    /**
     * @Deprecated use {@link EditRoleRequestModel#hrpacVacancyCreate}
     */
    @NonNull
    @Builder.Default
    @Deprecated
    @JsonProperty("custom_role[HRPAC_VACANCY][duplicate]")
    private String hrpacVacancyDuplicate = CommonRolePermission.INSTALL.getValue();

    @NonNull
    @Builder.Default
    @JsonProperty("custom_role[HRPAC_VACANCY][save_as_template]")
    private String hrpacVacancySaveAsTemplate = CommonRolePermission.INSTALL.getValue();

    @NonNull
    @Builder.Default
    @JsonProperty("custom_role[HRPAC_VACANCY][change_selection_stage_status][]")
    private String hrpacVacancyChangeSelectionStageStatus = CommonRolePermission.ALL.getValue();


    // ====================panel_Selection======================
    //07.02 ведется разговор об удалении (с редизайном уйдёт)
    @NonNull
    @Builder.Default
    @JsonProperty("custom_role[panel_Selection][permission_for_panel_Selection][]")
    private String panelSelectionPermissionForPanelSelection = GlobalRolePermissions.AVAILABLE.getValue();

    /**
     * {@link ParticipantVacancyPermission}
     */
    @NonNull
    @Builder.Default
    @JsonProperty("custom_role[HRPAC_VACANCY][access_to_panel_selection][]")
    private String hrpacVacancyAccessToPanelSelection = GlobalRolePermissions.AVAILABLE.getValue();


    // ====================HRPAC_CALENDAR======================
    @NonNull
    @Builder.Default
    @JsonProperty("custom_role[HRPAC_CALENDAR][permission][]")
    private String hrpacCalendarPermission = GlobalRolePermissions.AVAILABLE.getValue();

    @NonNull
    @Builder.Default
    @JsonProperty("custom_role[HRPAC_CALENDAR][createEvents]")
    private String hrpacCalendarCreateEvents = CommonRolePermission.INSTALL.getValue();


    // ====================LKK_CANDIDATE_QUESTIONNAIRE======================
    @NonNull
    @Builder.Default
    @JsonProperty("custom_role[LKK_CANDIDATE_QUESTIONNAIRE][permission][]")
    private String lkkCandidateQuestionnairePermission = GlobalRolePermissions.AVAILABLE.getValue();

    /**
     * {@link LKKEditAccessPermission}
     */
    @NonNull
    @Builder.Default
    @JsonProperty("custom_role[LKK_CANDIDATE_QUESTIONNAIRE][AccessToEditCandidateQuestionnaire][]")
    private String lkkCandidateQuestionnaireAccessEdit = LKK_CANDIDATE_QUESTIONNAIRE_HR.getValue();

    @NonNull
    @Builder.Default
    @JsonProperty("custom_role[LKK_CANDIDATE_QUESTIONNAIRE][detail][]")
    private List<String> lkkCandidateQuestionnaireDetail = List.of(LKK_CANDIDATE_QUESTIONNAIRE_HR.getValue(), LKK_CANDIDATE_QUESTIONNAIRE.getValue());

    @NonNull
    @Builder.Default
    @JsonProperty("custom_role[LKK_CANDIDATE_QUESTIONNAIRE][edit][]")
    private String lkkCandidateQuestionnaireEdit = LKK_CANDIDATE_QUESTIONNAIRE_HR.getValue();


    // ====================HRPAC_COORDINATION_REQUESTS======================
    @NonNull
    @Builder.Default
    @JsonProperty("custom_role[HRPAC_COORDINATION_REQUESTS][permission][]")
    private String hrpacCoordinationRequestsPermission = GlobalRolePermissions.AVAILABLE.getValue();

    @NonNull
    @Builder.Default
    @JsonProperty("custom_role[HRPAC_COORDINATION_REQUESTS][create]")
    private String hrpacCoordinationRequestsCreate = CommonRolePermission.INSTALL.getValue();

    @NonNull
    @Builder.Default
    @JsonProperty("custom_role[HRPAC_COORDINATION_REQUESTS][save_as_template]")
    private String hrpacCoordinationRequestsSaveAsTemplate = CommonRolePermission.INSTALL.getValue();

    @NonNull
    @Deprecated
    @Builder.Default
    @JsonProperty("custom_role[HRPAC_COORDINATION_REQUESTS][list][]")
    private String hrpacCoordinationRequestsList = CommonRolePermission.ALL.getValue();

    @NonNull
    @Deprecated
    @Builder.Default
    @JsonProperty("custom_role[HRPAC_COORDINATION_REQUESTS][detail][]")
    private String hrpacCoordinationRequestsDetail = CommonRolePermission.ALL.getValue();

    @NonNull
    @Deprecated
    @Builder.Default
    @JsonProperty("custom_role[HRPAC_COORDINATION_REQUESTS][redirect]")
    private String hrpacCoordinationRequestsRedirect = CommonRolePermission.INSTALL.getValue();

    @NonNull
    @Deprecated
    @Builder.Default
    @JsonProperty("custom_role[HRPAC_COORDINATION_REQUESTS][duplicate]")
    private String hrpacCoordinationRequestsDuplicate = CommonRolePermission.INSTALL.getValue();


    // ====================HRPAC_OFFERS======================
    @NonNull
    @Builder.Default
    @JsonProperty("custom_role[HRPAC_OFFERS][permission][]")
    private String hrpacOffersPermission = GlobalRolePermissions.AVAILABLE.getValue();

    @NonNull
    @Builder.Default
    @JsonProperty("custom_role[HRPAC_OFFERS][list][]")
    private String hrpacOffersListPermission = CommonRolePermission.ALL.getValue();

    @NonNull
    @Builder.Default
    @JsonProperty("custom_role[HRPAC_OFFERS][detail][]")
    private String hrpacOffersDetailPermission = CommonRolePermission.ALL.getValue();

    @NonNull
    @Builder.Default
    @JsonProperty("custom_role[HRPAC_OFFERS][edit][]")
    private String hrpacOffersEditPermission = CommonRolePermission.ALL.getValue();

    @NonNull
    @Builder.Default
    @JsonProperty("custom_role[HRPAC_OFFERS][create]")
    private String hrpacOffersCreatePermission = CommonRolePermission.INSTALL.getValue();

    @NonNull
    @Builder.Default
    @JsonProperty("custom_role[HRPAC_OFFERS][need_coordination]")
    private String hrpacOffersNeedCoordinationPermission = CommonRolePermission.INSTALL.getValue();


    // ====================HRPAC_COORDINATION======================
    @NonNull
    @Builder.Default
    @JsonProperty("custom_role[HRPAC_COORDINATION][permission][]")
    private String hrpacCoordinationPermission = GlobalRolePermissions.AVAILABLE.getValue();

    @NonNull
    @Builder.Default
    @JsonProperty("custom_role[HRPAC_COORDINATION][list][]")
    private String hrpacCoordinationListPermission = CommonRolePermission.ALL.getValue();

    @NonNull
    @Builder.Default
    @JsonProperty("custom_role[HRPAC_COORDINATION][detail][]")
    private String hrpacCoordinationDetailPermission = CommonRolePermission.ALL.getValue();

    @NonNull
    @Builder.Default
    @JsonProperty("custom_role[HRPAC_COORDINATION][edit][]")
    private String hrpacCoordinationEditPermission = GlobalRolePermissions.AVAILABLE.getValue();

    @Builder.Default
    @JsonProperty("custom_role[HRPAC_COORDINATION][redirect][]")
    private String hrpacCoordinationRedirectPermission = "HRPAC_OFFERS, HRPAC_COORDINATION_REQUESTS";

    @Builder.Default
    @JsonProperty("custom_role[HRPAC_COORDINATION][redirect_from][]")
    private String hrpacCoordinationRedirectFromPermission = "HRPAC_OFFERS, HRPAC_COORDINATION_REQUESTS";

    @Builder.Default
    @JsonProperty("custom_role[HRPAC_COORDINATION][coordination_type][]")
    private String hrpacCoordinationCoordinationType = "HRPAC_OFFERS, HRPAC_COORDINATION_REQUESTS";



    // ====================HRPAC_CANDIDATES_DUPLICATES======================
    @NonNull
    @Builder.Default
    @JsonProperty("custom_role[HRPAC_CANDIDATES_DUPLICATES][permission][]")
    private String hrpacCandidatesDuplicatesPermission = GlobalRolePermissions.AVAILABLE.getValue();

    // ====================AccessToComments======================
    @NonNull
    @Builder.Default
    @JsonProperty("custom_role[AccessToComments]")
    private String accessToComments = CommonRolePermission.INSTALL.getValue();

    @NonNull
    @Builder.Default
    @JsonProperty("custom_role[AccessToSecurityServiceComments]")
    private String accessToSecurityServiceComments = CommonRolePermission.NOT_INSTALLED.getValue();


    // ====================Users======================
    @NonNull
    @Builder.Default
    @JsonProperty("custom_role[Users][permission][]")
    private String userGlobalPermission = GlobalRolePermissions.AVAILABLE.getValue();

    @NonNull
    @Builder.Default
    @JsonProperty("custom_role[Users][delete][]")
    private String userDeletePermission = CommonRolePermission.ALL.getValue();

    @NonNull
    @Builder.Default
    @JsonProperty("custom_role[Users][edit][]")
    private String userEditPermission = CommonRolePermission.ALL.getValue();

    @NonNull
    @Builder.Default
    @JsonProperty("custom_role[Users][create]")
    private String userCreatePermission = CommonRolePermission.INSTALL.getValue();
}
