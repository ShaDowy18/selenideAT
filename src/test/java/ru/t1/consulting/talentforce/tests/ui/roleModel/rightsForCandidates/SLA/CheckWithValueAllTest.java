package ru.t1.consulting.talentforce.tests.ui.roleModel.rightsForCandidates.SLA;

import io.qameta.allure.*;
import org.junit.jupiter.api.*;
import ru.t1.consulting.talentforce.api.service.candidate.CandidateVacancyApi;
import ru.t1.consulting.talentforce.db.model.CandidateModel;
import ru.t1.consulting.talentforce.db.model.UserModel;
import ru.t1.consulting.talentforce.db.model.VacancyModel;
import ru.t1.consulting.talentforce.pages.HomePage;
import ru.t1.consulting.talentforce.pages.candidates.CandidateViewPage;
import ru.t1.consulting.talentforce.tests.BaseTest;
import ru.t1.consulting.talentforce.utils.annotation.Priority;
import ru.t1.consulting.talentforce.utils.annotation.PriorityLevel;
import ru.t1.consulting.talentforce.utils.annotation.Ui;
import ru.t1.consulting.talentforce.utils.extentions.UiTestExtension;

import java.sql.Timestamp;
import java.time.LocalDateTime;

import static io.qameta.allure.Allure.step;
import static ru.t1.consulting.talentforce.pages.dashboard.SlaWidget.SlaTableColumns.*;
import static ru.t1.consulting.talentforce.pages.elements.modalwindows.SettingUpStageModalWindow.ResponsibleUser.AUTHOR;
import static ru.t1.consulting.talentforce.pages.elements.tabs.candidates.SelectionStageCandidateTab.StageBlock.StageSLAStatus.LAST_DAY;
import static ru.t1.consulting.talentforce.steps.LoginSteps.openPage;
import static ru.t1.consulting.talentforce.testdata.entitiesManager.CandidateManager.SelectionStage.ADDED;

@Ui
@Tag("SLA")
@TmsLink("HRCRM-13583")
@Priority(PriorityLevel.HIGH)
@Epic("Ролевая модель")
@Feature("Права для кандидатов")
@DisplayName("SLA на этапе подбора")
@Story("Значение \"Все\"")
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
public class CheckWithValueAllTest extends BaseTest {

    private final int daysOnStage = 3;
    private final int secondsOnStage = daysOnStage * 24 * 60 * 60;
    private UserModel user;
    private CandidateModel candidate;
    private VacancyModel vacancy;
    private String expirationDate;
    private String stageTemplateId;

    @BeforeEach
    public void setUp() {
        user = userManager.createUser(UiTestExtension.idRoleAutoRecruiter);
        candidate = candidateManager.createCandidate(user);
        vacancy = vacancyManager.createVacancy(user);
        new CandidateVacancyApi(user).addCandidateToVacancy(candidate.getId(), vacancy.getId());
        step("Настройка SLA", () -> {
            String emailTemplateId = sql.getEmailTemplateIdForSla();
            stageTemplateId = sql.getSQLVacancies().getStageTemplateIdOnVacancy(vacancy.getId());
            String slaResponsibleEmailTemplateId = sql.getSQLSelectionStage().setSLATimeOnStage(stageTemplateId, ADDED, AUTHOR, emailTemplateId, 1);
            expirationDate = Timestamp.valueOf(LocalDateTime.now().plusSeconds(86400 - 1)).toString().substring(0, 19);
            String selectionStageCandidateId = candidateManager.setSLATime(candidate, vacancy, ADDED, 86400, 1, 0);
            candidateManager.addSlaResponsible(user, selectionStageCandidateId, slaResponsibleEmailTemplateId);
        });
    }

    @AfterEach
    public void cleanUp() {
        candidateManager.deleteCandidate(candidate);
        vacancyManager.deleteVacancy(vacancy);
        userManager.deleteUser(user);
    }

    @Test
    @AllureId("27841")
    @DisplayName("ТК1. Проверка в виджете \"Время на этапах\"")
    public void checkWidgetValueAll() {
        openPage(user, HomePage.class)
                .getSlaWidget(true)
                .checkValue(FULL_NAME, candidate.getName(), candidate.getName())
                .checkValue(STATUS, candidate.getName(), LAST_DAY.getText())
                .checkValue(EXPIRATION_DATE, candidate.getName(), expirationDate)
                .checkValue(VACANCY, candidate.getName(), vacancy.getName())
                .checkValue(SELECTION_STAGE, candidate.getName(), ADDED.getName())
                .checkValue(RESPONSIBLE, candidate.getName(), user.getLast_name() + " " + user.getFirst_name());
    }

    @Test
    @AllureId("27842")
    @DisplayName("ТК2. Проверка в воронке подбора")
    public void checkSelectionStageValueAll() {
        openPage(user, CandidateViewPage.class, candidate.getId())
                .openSelectionStagesPanel()
                .openStagesOnVacancy(vacancy)
                .checkTimeOnStage(ADDED, secondsOnStage, secondsOnStage - 1, true);
    }
}
