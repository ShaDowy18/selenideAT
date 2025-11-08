package ru.t1.consulting.talentforce.tests.ui.LKK.questionnaireSecurity;


import io.qameta.allure.*;
import org.junit.jupiter.api.*;
import ru.t1.consulting.talentforce.api.service.candidate.CandidateVacancyApi;
import ru.t1.consulting.talentforce.db.model.CandidateModel;
import ru.t1.consulting.talentforce.db.model.UserModel;
import ru.t1.consulting.talentforce.db.model.VacancyModel;
import ru.t1.consulting.talentforce.pages.candidateQuestionnaire.CandidateQuestionnaireDetailViewPage;
import ru.t1.consulting.talentforce.pages.candidates.CandidateViewPage;
import ru.t1.consulting.talentforce.pages.elements.tabs.candidates.SelectionStageCandidateTab;
import ru.t1.consulting.talentforce.tests.BaseTest;
import ru.t1.consulting.talentforce.utils.annotation.Priority;
import ru.t1.consulting.talentforce.utils.annotation.PriorityLevel;
import ru.t1.consulting.talentforce.utils.annotation.Ui;

import java.time.LocalDateTime;

import static io.qameta.allure.Allure.step;
import static org.assertj.core.api.Assertions.assertThat;
import static ru.t1.consulting.talentforce.pages.candidatesVerification.BoardVerificationStagesPage.BoardsPages.SECURITY;
import static ru.t1.consulting.talentforce.steps.LoginSteps.openPage;
import static ru.t1.consulting.talentforce.testdata.entitiesManager.CandidateManager.SelectionStage.OFFER;
import static ru.t1.consulting.talentforce.testdata.entitiesManager.CandidateManager.SelectionStage.SECURITY_SERVICE;

@Ui
@Owner("slavrentev")
@TmsLink("HRCRM-5162")
@Priority(PriorityLevel.VERY_HIGH)
@Epic("ЛКК")
@Feature("Анкета СБ")
@DisplayName("Генерация")
public class GenerationQuestionnaireSecurityTest extends BaseTest {

    private UserModel user;
    private CandidateModel candidate;
    private VacancyModel vacancy;
    private String createQuestionnaireProcessId;

    @BeforeEach
    @Step("Подготовка тестовых данных")
    void setUp() {
        step("Проверка активности процессов", () -> {
            String createQuestionnaireProcess = "Анкета СБ: Создание анкеты службы безопасности";
            createQuestionnaireProcessId = workflowManager.getIDWorkflowByName(createQuestionnaireProcess);
            workflowManager.activateWorkflow(createQuestionnaireProcess);
        });
        user = userManager.createAdmin();
        candidate = candidateManager.createCandidate(user);
        vacancy = vacancyManager.createVacancy(user);

        new CandidateVacancyApi(user).addCandidateToVacancy(candidate.getId(), vacancy.getId());
        candidateManager.setStage(candidate, vacancy, OFFER);
    }

    @AfterEach
    @Step("Удаление тестовых данных")
    void cleanUp() {
        userManager.deleteUser(user);
        candidateManager.deleteCandidate(candidate);
        vacancyManager.deleteVacancy(vacancy);
    }

    @Test
    @AllureId("665")
    @Tag("Smoke")
    @DisplayName("ТК1. Генерация анкеты")
    public void questionnaireGeneration() {
        openPage(user, CandidateViewPage.class, candidate.getId())
                .openSelectionStagesPanel()
                .openStagesOnVacancy(vacancy)
                .goToStage(SECURITY_SERVICE, SelectionStageCandidateTab.StageBlock.class)
                .checkCurrentStage(SECURITY_SERVICE);
        String questionnaireId = sql.getIdCandidateQuestionnaire(candidate.getId(), SECURITY);
        assertThat(questionnaireId).isNotEmpty().as("Проверить создание записи в БД");
        openPage(CandidateQuestionnaireDetailViewPage.class, questionnaireId)
                .checkQuestionnaireVisible();
        step("Проверка вызова процесса", () -> {
            LocalDateTime dateGoToStage = candidateManager.getDateTransitionOnStage(candidate.getId(), vacancy.getId(), SECURITY_SERVICE);
            workflowManager.checkLastProcessCall(createQuestionnaireProcessId, dateGoToStage);
        });
    }
}