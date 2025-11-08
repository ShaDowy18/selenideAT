package ru.t1.consulting.talentforce.tests.ui.roleModel.rightsForLkk;

import io.qameta.allure.*;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import ru.t1.consulting.talentforce.api.schema.role.request.EditRoleRequestModel;
import ru.t1.consulting.talentforce.api.service.administration.Role;
import ru.t1.consulting.talentforce.db.model.CandidateModel;
import ru.t1.consulting.talentforce.db.model.UserModel;
import ru.t1.consulting.talentforce.db.model.VacancyModel;
import ru.t1.consulting.talentforce.pages.candidateQuestionnaire.CandidateQuestionnaireEditViewPage;
import ru.t1.consulting.talentforce.tests.BaseTest;
import ru.t1.consulting.talentforce.utils.annotation.Priority;
import ru.t1.consulting.talentforce.utils.annotation.PriorityLevel;
import ru.t1.consulting.talentforce.utils.annotation.Ui;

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
@DisplayName("Доступ к редактированию анкеты кандидата")
public class AccessToEditCandidateQuestionnaireTest extends BaseTest {

    private static UserModel admin;
    private static UserModel user;
    private static String roleId;
    private static CandidateModel candidate;
    private static VacancyModel vacancy;
    private static String idQuestionnaireSecurity;
    private static String idQuestionnaireHr;
    private static EditRoleRequestModel securityAccess;
    private static EditRoleRequestModel hrAccess;

    @BeforeAll
    @Step("Подготовка тестовых данных")
    static void setUp() {
        admin = userManager.createAdmin();
        roleId = userManager.createRole("лкк_редактирование");
        user = userManager.createUser(roleId);
        candidate = candidateManager.createCandidate();
        vacancy = vacancyManager.createVacancy();
        candidateManager.addCandidateToVacancyOnStage(candidate, vacancy, SECURITY_SERVICE);
        idQuestionnaireSecurity = sql.getIdCandidateQuestionnaire(candidate.getId(), SECURITY);
        idQuestionnaireHr = candidateManager.createHRQuestionnaire(candidate.getId(), vacancy.getId(), FILLING_IN, user.getId());
        securityAccess = EditRoleRequestModel.builder()
                .record(roleId)
                .returnRecord(roleId)
                .lkkCandidateQuestionnaireEdit(LKK_CANDIDATE_QUESTIONNAIRE.getValue())
                .build();
        hrAccess = EditRoleRequestModel.builder()
                .record(roleId)
                .returnRecord(roleId)
                .lkkCandidateQuestionnaireEdit(LKK_CANDIDATE_QUESTIONNAIRE_HR.getValue())
                .build();
    }

    @AfterAll
    @Step("Удаление тестовых данных")
    static void cleanUp() {
        userManager.deleteRole(roleId);
        userManager.deleteUser(admin);
        userManager.deleteUser(user);
        candidateManager.deleteCandidate(candidate);
        vacancyManager.deleteVacancy(vacancy);
    }

    @Test
    @AllureId("1105")
    @DisplayName("ТК1. Доступ к редактированию \"Анкета СБ\"")
    public void editQuestionnaireSecurityService() {
        new Role(admin).editRole(roleId, securityAccess);
        openPage(user, CandidateQuestionnaireEditViewPage.class, idQuestionnaireSecurity)
                .checkFormVisible(true);
    }

    @Test
    @AllureId("1109")
    @DisplayName("ТК2. Доступ к редактированию \"Анкета HR\"")
    public void editQuestionnaireHR() {
        new Role(admin).editRole(roleId, hrAccess);
        openPage(user, CandidateQuestionnaireEditViewPage.class, idQuestionnaireHr)
                .checkFormVisible(true);
    }
}
