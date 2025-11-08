package ru.t1.consulting.talentforce.tests.ui.roleModel.rightsForLkk;

import io.qameta.allure.*;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import ru.t1.consulting.talentforce.api.schema.role.request.EditRoleRequestModel;
import ru.t1.consulting.talentforce.api.service.administration.Role;
import ru.t1.consulting.talentforce.api.service.candidate.CandidateVacancyApi;
import ru.t1.consulting.talentforce.api.testdata.CandidateQuestionnaireApiManager;
import ru.t1.consulting.talentforce.db.model.CandidateModel;
import ru.t1.consulting.talentforce.db.model.UserModel;
import ru.t1.consulting.talentforce.db.model.VacancyModel;
import ru.t1.consulting.talentforce.pages.candidateQuestionnaire.CandidateQuestionnaireDetailViewPage;
import ru.t1.consulting.talentforce.pages.lkk.LKKQuestionnairePage;
import ru.t1.consulting.talentforce.tests.BaseTest;
import ru.t1.consulting.talentforce.utils.annotation.Priority;
import ru.t1.consulting.talentforce.utils.annotation.PriorityLevel;
import ru.t1.consulting.talentforce.utils.annotation.Ui;

import java.util.List;

import static com.codeborne.selenide.Selenide.page;
import static ru.t1.consulting.talentforce.api.schema.rolesPermissions.LKKEditAccessPermission.LKK_CANDIDATE_QUESTIONNAIRE;
import static ru.t1.consulting.talentforce.api.schema.rolesPermissions.LKKEditAccessPermission.LKK_CANDIDATE_QUESTIONNAIRE_HR;
import static ru.t1.consulting.talentforce.pages.candidatesVerification.BoardVerificationStagesPage.BoardsPages.SECURITY;
import static ru.t1.consulting.talentforce.steps.LoginSteps.openPage;
import static ru.t1.consulting.talentforce.testdata.entitiesManager.CandidateManager.SelectionStage.SECURITY_SERVICE;
import static ru.t1.consulting.talentforce.testdata.entitiesManager.CandidateManager.VerificationStage.FILLING_IN;

@Ui
@Owner("slavrentev")
@Priority(PriorityLevel.HIGH)
@Epic("Ролевая модель")
@Feature("Права для ЛКК")
@DisplayName("Доступ к редактированию ответов в анкете кандидата")
public class AccessToEditAnswerInCandidateQuestionnaireTest extends BaseTest {

    private UserModel admin;
    private UserModel user;
    private String roleId;
    private CandidateModel candidate;
    private VacancyModel vacancy;
    private String idQuestionnaireSecurity;
    private String idQuestionnaireHr;
    private EditRoleRequestModel securityAccess;
    private EditRoleRequestModel hrAccess;

    @BeforeEach
    @Step("Подготовка тестовых данных")
    void setUp() {
        admin = userManager.createAdmin();
        roleId = userManager.createRole("лкк_редактирование_ответов");
        user = userManager.createUser(roleId);
        userManager.makeUserAnAdmin(user);
        candidate = candidateManager.createCandidate();
        vacancy = vacancyManager.createVacancy();
        new CandidateVacancyApi(user).addCandidateToVacancy(candidate.getId(), vacancy.getId());
        candidateManager.setStage(candidate, vacancy, SECURITY_SERVICE);
        idQuestionnaireSecurity = sql.getIdCandidateQuestionnaire(candidate.getId(), SECURITY);
        idQuestionnaireHr = candidateManager.createHRQuestionnaire(candidate.getId(), vacancy.getId(), FILLING_IN, user.getId());
        securityAccess = EditRoleRequestModel.builder()
                .record(roleId)
                .returnRecord(roleId)
                .lkkCandidateQuestionnaireDetail(List.of(LKK_CANDIDATE_QUESTIONNAIRE.getValue()))
                .lkkCandidateQuestionnaireAccessEdit(LKK_CANDIDATE_QUESTIONNAIRE.getValue())
                .build();
        hrAccess = EditRoleRequestModel.builder()
                .record(roleId)
                .returnRecord(roleId)
                .lkkCandidateQuestionnaireDetail(List.of(LKK_CANDIDATE_QUESTIONNAIRE_HR.getValue()))
                .lkkCandidateQuestionnaireAccessEdit(LKK_CANDIDATE_QUESTIONNAIRE_HR.getValue())
                .build();
    }

    @AfterEach
    @Step("Удаление тестовых данных")
    void cleanUp() {
        userManager.deleteRole(roleId);
        userManager.deleteUser(admin);
        userManager.deleteUser(user);
        candidateManager.deleteCandidate(candidate);
        vacancyManager.deleteVacancy(vacancy);
    }

    @Test
    @AllureId("1106")
    @DisplayName("ТК1. Доступ к редактированию ответов \"Анкета СБ\"")
    public void accessToEditAnswerQuestionnaireSecurityService() {
        new CandidateQuestionnaireApiManager().fillingSecurityQuestionnaire(candidate);
        new Role(admin).editRole(roleId, securityAccess);
        openPage(user, CandidateQuestionnaireDetailViewPage.class, idQuestionnaireSecurity)
                .checkEditableQuestionnaireAnswers(true);
        openPage(CandidateQuestionnaireDetailViewPage.class, idQuestionnaireHr)
                .checkEditableQuestionnaireAnswers(false);
    }

    @Test
    @AllureId("1110")
    @DisplayName("ТК2. Доступ к редактированию ответов \"Анкета HR\"")
    public void accessToEditAnswerQuestionnaireHR() {
        page(LKKQuestionnairePage.class).fillingQuestionnaireHR(candidate);
        new Role(admin).editRole(roleId, hrAccess);
        openPage(user, CandidateQuestionnaireDetailViewPage.class, idQuestionnaireHr)
                .checkEditableQuestionnaireAnswers(true);
        openPage(CandidateQuestionnaireDetailViewPage.class, idQuestionnaireSecurity)
                .checkEditableQuestionnaireAnswers(false);
    }
}
