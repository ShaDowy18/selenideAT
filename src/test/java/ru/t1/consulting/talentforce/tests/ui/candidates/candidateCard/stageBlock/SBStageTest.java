package ru.t1.consulting.talentforce.tests.ui.candidates.candidateCard.stageBlock;

import io.qameta.allure.*;
import org.junit.jupiter.api.*;
import ru.t1.consulting.talentforce.db.model.CandidateModel;
import ru.t1.consulting.talentforce.db.model.UserModel;
import ru.t1.consulting.talentforce.db.model.VacancyModel;
import ru.t1.consulting.talentforce.pages.administrationPanel.References.selectionStages.SelectionStageEditViewPage;
import ru.t1.consulting.talentforce.pages.candidates.CandidateViewPage;
import ru.t1.consulting.talentforce.pages.elements.Alert;
import ru.t1.consulting.talentforce.pages.elements.tabs.candidates.SelectionStageCandidateTab;
import ru.t1.consulting.talentforce.tests.BaseTest;
import ru.t1.consulting.talentforce.utils.annotation.Priority;
import ru.t1.consulting.talentforce.utils.annotation.PriorityLevel;
import ru.t1.consulting.talentforce.utils.annotation.Ui;
import ru.t1.consulting.talentforce.utils.extentions.UiTestExtension;

import static io.qameta.allure.Allure.step;
import static ru.t1.consulting.talentforce.steps.LoginSteps.openPage;
import static ru.t1.consulting.talentforce.testdata.SQL.SQLSelectionStage.ChecksDuringTransfer.CANDIDATE_EMAIL;
import static ru.t1.consulting.talentforce.testdata.entitiesManager.CandidateManager.MeansOfCommunication.EMAIL;
import static ru.t1.consulting.talentforce.testdata.entitiesManager.CandidateManager.SelectionStage.OFFER;
import static ru.t1.consulting.talentforce.testdata.entitiesManager.CandidateManager.SelectionStage.SECURITY_SERVICE;

@Ui
@Owner("atsurupa")
@TmsLink("HRCRM-4530")
@Priority(PriorityLevel.MEDIUM)
@Epic("Кандидаты")
@Feature("Карточка кандидата")
@DisplayName("Этапы подбора")
@Story("Служба безопасностиа")
public class SBStageTest extends BaseTest {

    private UserModel user;
    private CandidateModel candidate;
    private VacancyModel vacancy;
    private String email;

    @BeforeAll
    public static void beforeAll() {
        sql.getSQLSelectionStage().addCheckDuringTransfer(SECURITY_SERVICE, CANDIDATE_EMAIL);
        sql.getSQLSelectionStage().changeStageAction(SECURITY_SERVICE, SelectionStageEditViewPage.Actions.SECURITY_QUESTIONS);
    }

    @BeforeEach
    void setUp() {
        step("Подготовка тестовых данных", () -> {
            user = userManager.createUser(UiTestExtension.idRoleAutoRecruiter);
            candidate = candidateManager.createCandidate();
            vacancy = vacancyManager.createVacancy();
            candidateManager.addCandidateToVacancyOnStage(candidate, vacancy, OFFER);
            email = sql.getSQLCandidates().getValueCommunication(candidate.getId(), EMAIL);
        });
    }

    @AfterEach
    public void deleteWorkflow() {
        vacancyManager.deleteVacancy(vacancy);
        candidateManager.deleteCandidate(candidate);
        userManager.deleteUser(user);
    }

    @Test
    @AllureId("660")
    @DisplayName("ТК1. У кандидата указан Email")
    public void candidateWithEmail() {
        openPage(user, CandidateViewPage.class, candidate.getId())
                .openSelectionStagesPanel()
                .openStagesOnVacancy(vacancy)
                .goToStage(SECURITY_SERVICE, SelectionStageCandidateTab.StageBlock.class)
                .checkCurrentStage(SECURITY_SERVICE);
    }

    @Test
    @AllureId("558")
    @DisplayName("ТК2. У кандидата НЕ указан Email")
    public void candidateWithoutEmail() {
        step("Подготовка ТД", () -> sql.getSQLCandidates().deleteMeansOfCommunication(email, candidate.getId()));
        openPage(user, CandidateViewPage.class, candidate.getId())
                .openSelectionStagesPanel()
                .openStagesOnVacancy(vacancy)
                .clickOnStage(SECURITY_SERVICE)
                .checkCurrentStage(OFFER);
        new Alert().checkStatus(false).checkText("Нельзя перевести на этап.  Отсутствует почта у кандидата");
    }
}
