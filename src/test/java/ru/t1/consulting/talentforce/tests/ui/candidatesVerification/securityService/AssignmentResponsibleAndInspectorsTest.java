package ru.t1.consulting.talentforce.tests.ui.candidatesVerification.securityService;


import io.qameta.allure.*;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import ru.t1.consulting.talentforce.api.service.candidate.CandidateVacancyApi;
import ru.t1.consulting.talentforce.db.model.CandidateModel;
import ru.t1.consulting.talentforce.db.model.UserModel;
import ru.t1.consulting.talentforce.db.model.VacancyModel;
import ru.t1.consulting.talentforce.pages.candidateQuestionnaire.CandidateQuestionnaireDetailViewPage;
import ru.t1.consulting.talentforce.pages.candidates.CandidateViewPage;
import ru.t1.consulting.talentforce.pages.elements.tabs.candidates.SelectionStageCandidateTab;
import ru.t1.consulting.talentforce.testdata.entitiesManager.UserManager;
import ru.t1.consulting.talentforce.tests.BaseTest;
import ru.t1.consulting.talentforce.utils.annotation.Priority;
import ru.t1.consulting.talentforce.utils.annotation.PriorityLevel;
import ru.t1.consulting.talentforce.utils.annotation.Ui;

import static io.qameta.allure.Allure.step;
import static ru.t1.consulting.talentforce.pages.candidateQuestionnaire.CandidateQuestionnaireDetailViewPage.BlockName.MAIN_INFORMATION;
import static ru.t1.consulting.talentforce.pages.candidatesVerification.BoardVerificationStagesPage.BoardsPages.SECURITY;
import static ru.t1.consulting.talentforce.steps.LoginSteps.openPage;
import static ru.t1.consulting.talentforce.testdata.entitiesManager.CandidateManager.SelectionStage.OFFER;
import static ru.t1.consulting.talentforce.testdata.entitiesManager.CandidateManager.SelectionStage.SECURITY_SERVICE;
import static ru.t1.consulting.talentforce.utils.extentions.UiTestExtension.idRoleAutoRecruiter;

@Ui
@Owner("slavrentev")
@TmsLink("HRCRM-4786")
@Priority(PriorityLevel.HIGH)
@Epic("Проверка кандидатов")
@Feature("Проверка СБ")
@DisplayName("Назначение проверяющего и ответственного")
public class AssignmentResponsibleAndInspectorsTest extends BaseTest {

    private UserModel user;
    private UserModel securityEmployee;
    private CandidateModel candidate;
    private VacancyModel vacancy;
    private String userEmail;
    private String idQuestionnaire;

    @BeforeEach
    @Step("Подготовка тестовых данных")
    void setUp() {
        step("Проверка процессов СБ", () -> workflowManager.activateWorkflow("Проверка СБ: Назначение ответственного HR"));
        securityEmployee = userManager.createUser(UserManager.Roles.SECURITY_EMPLOYEE);
        user = userManager.createUser(idRoleAutoRecruiter);
        candidate = candidateManager.createCandidate(user);
        vacancy = vacancyManager.createVacancy(user);
        new CandidateVacancyApi(user).addCandidateToVacancy(candidate.getId(), vacancy.getId());
        candidateManager.setStage(candidate, vacancy, OFFER);
        userEmail = sql.getSQLUsers().getUserEmail(user);

    }

    @AfterEach
    @Step("Удаление тестовых данных")
    public void cleanUp() {
        userManager.deleteUser(user);
        candidateManager.deleteCandidate(candidate);
        vacancyManager.deleteVacancy(vacancy);
        userManager.deleteUser(securityEmployee);
    }

    @Test
    @AllureId("325")
    @DisplayName("ТК1. Назначение ответственного HR")
    public void assignmentResponsibleHR() {
        openPage(user, CandidateViewPage.class, candidate.getId())
                .openSelectionStagesPanel()
                .openStagesOnVacancy(vacancy)
                .goToStage(SECURITY_SERVICE, SelectionStageCandidateTab.StageBlock.class)
                .checkCurrentStage(SECURITY_SERVICE);
        idQuestionnaire = sql.getIdCandidateQuestionnaire(candidate.getId(), SECURITY);
        openPage(CandidateQuestionnaireDetailViewPage.class, idQuestionnaire)
                .checkValueFieldQuestionnaire("Ответственный HR:", user.getLast_name() + " " + user.getFirst_name(), MAIN_INFORMATION)
                .checkEmailForResponsibleHR(userEmail);
    }

    @Test
    @AllureId("897")
    @DisplayName("ТК2. Назначение проверяющего")
    public void assignmentInspector() {
        step("Подготовка ТД: Перевод кандидата на этап \"Служба безопасности\"", () -> {
            candidateManager.setStage(candidate, vacancy, SECURITY_SERVICE);
            idQuestionnaire = sql.getIdCandidateQuestionnaire(candidate.getId(), SECURITY);
        });
        openPage(securityEmployee, CandidateQuestionnaireDetailViewPage.class, idQuestionnaire)
                .assignedToMe(false)
                .checkEmailForInspector("", "")
                .assignedToMe(true)
                .checkEmailForInspector(securityEmployee.getLast_name() + " " + securityEmployee.getFirst_name(), userEmail);
    }
}
