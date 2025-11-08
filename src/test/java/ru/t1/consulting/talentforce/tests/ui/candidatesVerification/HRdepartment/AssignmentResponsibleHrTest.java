package ru.t1.consulting.talentforce.tests.ui.candidatesVerification.HRdepartment;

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
import ru.t1.consulting.talentforce.pages.candidatesVerification.BoardVerificationStagesPage;
import ru.t1.consulting.talentforce.pages.elements.tabs.candidates.SelectionStageCandidateTab;
import ru.t1.consulting.talentforce.tests.BaseTest;
import ru.t1.consulting.talentforce.utils.annotation.Priority;
import ru.t1.consulting.talentforce.utils.annotation.PriorityLevel;
import ru.t1.consulting.talentforce.utils.annotation.Ui;

import static io.qameta.allure.Allure.step;
import static ru.t1.consulting.talentforce.pages.candidateQuestionnaire.CandidateQuestionnaireDetailViewPage.BlockName.MAIN_INFORMATION;
import static ru.t1.consulting.talentforce.steps.LoginSteps.openPage;
import static ru.t1.consulting.talentforce.testdata.entitiesManager.CandidateManager.SelectionStage.DOCUMENTS_COLLECTION;
import static ru.t1.consulting.talentforce.testdata.entitiesManager.CandidateManager.SelectionStage.SECURITY_SERVICE;
import static ru.t1.consulting.talentforce.utils.extentions.UiTestExtension.idRoleAutoRecruiter;

@Ui
@Owner("slavrentev")
@TmsLink("HRCRM-9658")
@Priority(PriorityLevel.HIGH)
@Epic("Проверка кандидатов")
@Feature("Проверка HR")
@DisplayName("Назначение ответственного HR в анкете кадров")
public class AssignmentResponsibleHrTest extends BaseTest {

    private UserModel user;
    private CandidateModel candidate;
    private VacancyModel vacancy;

    @BeforeEach
    @Step("Подготовка тестовых данных")
    void setUp() {
        step("Проверка процессов HR", () -> workflowManager.activateWorkflow("Проверка HR: Назначение ответственного HR"));
        user = userManager.createUser(idRoleAutoRecruiter);
        candidate = candidateManager.createCandidate();
        vacancy = vacancyManager.createVacancy();
        new CandidateVacancyApi(user).addCandidateToVacancy(candidate.getId(), vacancy.getId());
        candidateManager.setStage(candidate, vacancy, SECURITY_SERVICE);
    }

    @AfterEach
    @Step("Удаление тестовых данных")
    public void cleanUp() {
        userManager.deleteUser(user);
        candidateManager.deleteCandidate(candidate);
        vacancyManager.deleteVacancy(vacancy);
    }

    @Test
    @AllureId("965")
    @DisplayName("ТК. Назначение ответственного HR")
    public void assignmentResponsibleHr() {
        openPage(user, CandidateViewPage.class, candidate.getId())
                .openSelectionStagesPanel()
                .openStagesOnVacancy(vacancy)
                .goToStage(DOCUMENTS_COLLECTION, SelectionStageCandidateTab.StageBlock.class);
        String idQuestionnaire = sql.getIdCandidateQuestionnaire(candidate.getId(), BoardVerificationStagesPage.BoardsPages.HR);
        openPage(CandidateQuestionnaireDetailViewPage.class, idQuestionnaire)
                .checkValueFieldQuestionnaire("Ответственный HR:", user.getLast_name() + " " + user.getFirst_name(), MAIN_INFORMATION)
                .checkEmailForResponsibleHR(sql.getSQLUsers().getUserEmail(user));
    }
}
