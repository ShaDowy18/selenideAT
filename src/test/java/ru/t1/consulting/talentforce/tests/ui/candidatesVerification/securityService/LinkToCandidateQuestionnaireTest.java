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
import ru.t1.consulting.talentforce.pages.administrationPanel.References.selectionStages.SelectionStageEditViewPage;
import ru.t1.consulting.talentforce.pages.candidates.CandidateViewPage;
import ru.t1.consulting.talentforce.pages.elements.tabs.candidates.SelectionStageCandidateTab;
import ru.t1.consulting.talentforce.testdata.entitiesManager.CandidateManager;
import ru.t1.consulting.talentforce.tests.BaseTest;
import ru.t1.consulting.talentforce.utils.annotation.Priority;
import ru.t1.consulting.talentforce.utils.annotation.PriorityLevel;
import ru.t1.consulting.talentforce.utils.annotation.Ui;

import static ru.t1.consulting.talentforce.pages.administrationPanel.References.selectionStages.SelectionStageEditViewPage.Actions.SECURITY_QUESTIONS;
import static ru.t1.consulting.talentforce.steps.LoginSteps.openPage;
import static ru.t1.consulting.talentforce.testdata.entitiesManager.CandidateManager.SelectionStage.SECURITY_SERVICE;

@Ui
@Owner("slavrentev")
@TmsLink("HRCRM-3308")
@Priority(PriorityLevel.MEDIUM)
@Epic("Проверка кандидатов")
@Feature("Проверка СБ")
@DisplayName("Проверка создания анкеты")
public class LinkToCandidateQuestionnaireTest extends BaseTest {

    private UserModel user;
    private CandidateModel candidate;
    private VacancyModel vacancy;

    @BeforeEach
    @Step("Подготовка тестовых данных")
    public void setUp() {
        user = userManager.createAdmin();
        candidate = candidateManager.createCandidate(user);
        vacancy = vacancyManager.createVacancy(user);
        new CandidateVacancyApi(user).addCandidateToVacancy(candidate.getId(), vacancy.getId());
        candidateManager.setStage(candidate, vacancy, CandidateManager.SelectionStage.SECURITY_SERVICE);
        openPage(user, SelectionStageEditViewPage.class, sql.getSQLSelectionStage().getStageIdByName("Служба безопасности"))
                .clickAddAction()
                .fillAction(1, SECURITY_QUESTIONS, false)
                .clickSave();
    }

    @AfterEach
    @Step("Удаление тестовых данных")
    void cleanUp() {
        userManager.deleteUser(user);
        candidateManager.deleteCandidate(candidate);
        vacancyManager.deleteVacancy(vacancy);
    }

    @Test
    @AllureId("398")
    @DisplayName("ТК. Ссылка на анкету в карточке кандидата")
    public void checkLinkToQuestionnaireFromCandidateCard() {
        openPage(CandidateViewPage.class, candidate.getId())
                .openSelectionStagesPanel()
                .openStagesOnVacancy(vacancy)
                .checkLinkAtStage(SECURITY_SERVICE, false)
                .goToStage(SECURITY_SERVICE, SelectionStageCandidateTab.StageBlock.class)
                .checkLinkAtStage(SECURITY_SERVICE, true)
                .goToSecurityQuestionnaire()
                .openSubPanel("Основная информация")
                .openSubPanel("Анкета кандидата")
                .checkQuestionnaireVisible();
    }
}
