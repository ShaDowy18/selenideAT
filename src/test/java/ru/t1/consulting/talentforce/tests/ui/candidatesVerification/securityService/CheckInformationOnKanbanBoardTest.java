package ru.t1.consulting.talentforce.tests.ui.candidatesVerification.securityService;


import io.qameta.allure.*;
import org.junit.jupiter.api.*;
import ru.t1.consulting.talentforce.api.service.candidate.CandidateVacancyApi;
import ru.t1.consulting.talentforce.db.model.CandidateModel;
import ru.t1.consulting.talentforce.db.model.UserModel;
import ru.t1.consulting.talentforce.db.model.VacancyModel;
import ru.t1.consulting.talentforce.pages.candidatesVerification.BoardVerificationStagesSettingsPage;
import ru.t1.consulting.talentforce.testdata.entitiesManager.CandidateManager;
import ru.t1.consulting.talentforce.testdata.entitiesManager.UserManager;
import ru.t1.consulting.talentforce.tests.BaseTest;
import ru.t1.consulting.talentforce.utils.annotation.Priority;
import ru.t1.consulting.talentforce.utils.annotation.PriorityLevel;
import ru.t1.consulting.talentforce.utils.annotation.Ui;

import java.util.List;

import static ru.t1.consulting.talentforce.pages.candidatesVerification.BoardVerificationStagesPage.BoardsPages.SECURITY;
import static ru.t1.consulting.talentforce.steps.LoginSteps.openPage;
import static ru.t1.consulting.talentforce.testdata.entitiesManager.CandidateManager.VerificationStage.FILLING_IN;

@Ui
@Owner("slavrentev")
@TmsLink("HRCRM-4779")
@Priority(PriorityLevel.HIGH)
@Epic("Проверка кандидатов")
@Feature("Проверка СБ")
@DisplayName("Проверка информации на канбан-доске")
public class CheckInformationOnKanbanBoardTest extends BaseTest {

    private UserModel user;
    private CandidateModel candidate;
    private VacancyModel vacancy;
    private String idQuestionnaire;
    private List<String> listQuestionnaires;

    @BeforeEach
    @Step("Подготовка тестовых данных")
    public void setUp() {
        user = userManager.createUser(UserManager.Roles.SECURITY_EMPLOYEE);
        candidate = candidateManager.createCandidate(user);
        vacancy = vacancyManager.createVacancy(user);
        new CandidateVacancyApi(user).addCandidateToVacancy(candidate.getId(), vacancy.getId());
        candidateManager.setStage(candidate, vacancy, CandidateManager.SelectionStage.SECURITY_SERVICE);
        idQuestionnaire = sql.getIdCandidateQuestionnaire(candidate.getId(), SECURITY);
        listQuestionnaires = sql.getListIdQuestionnaire(FILLING_IN, SECURITY);
    }

    @AfterEach
    @Step("Удаление тестовых данных")
    public void cleanUp() {
        userManager.deleteUser(user);
        vacancyManager.deleteVacancy(vacancy);
        candidateManager.deleteCandidate(candidate);
    }

    @Test
    @AllureId("332")
    @Tag("Smoke")
    @DisplayName("ТК. Проверка информации на канбан-доске")
    public void checkInformationOnSBKanbanBoard() {
        openPage(user, BoardVerificationStagesSettingsPage.class, SECURITY.getValue())
                .settingUpSecurity()
                .checkBoardVisible()
                .checkQuestionnaireCard(idQuestionnaire, candidate.getName(), FILLING_IN, false)
                .checkSortingOnStage(FILLING_IN, listQuestionnaires);
    }
}
