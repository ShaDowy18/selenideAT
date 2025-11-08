package ru.t1.consulting.talentforce.tests.ui.candidates.candidateCard.stageBlock;

import io.qameta.allure.*;
import org.junit.jupiter.api.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import ru.t1.consulting.talentforce.api.service.candidate.CandidateVacancyApi;
import ru.t1.consulting.talentforce.db.model.CandidateModel;
import ru.t1.consulting.talentforce.db.model.UserModel;
import ru.t1.consulting.talentforce.db.model.VacancyModel;
import ru.t1.consulting.talentforce.pages.candidates.CandidateViewPage;
import ru.t1.consulting.talentforce.pages.elements.tabs.candidates.SelectionStageCandidateTab;
import ru.t1.consulting.talentforce.pages.elements.tabs.candidates.SelectionStageCandidateTab.StageBlock;
import ru.t1.consulting.talentforce.tests.BaseTest;
import ru.t1.consulting.talentforce.utils.annotation.Priority;
import ru.t1.consulting.talentforce.utils.annotation.PriorityLevel;
import ru.t1.consulting.talentforce.utils.annotation.Ui;
import ru.t1.consulting.talentforce.utils.extentions.UiTestExtension;

import static com.codeborne.selenide.Selenide.page;
import static io.qameta.allure.Allure.parameter;
import static ru.t1.consulting.talentforce.pages.elements.modalwindows.SettingUpStageModalWindow.ResponsibleUser.AUTHOR;
import static ru.t1.consulting.talentforce.pages.elements.modalwindows.SettingUpStageModalWindow.ResponsibleUser.PROJECT_DIRECTOR;
import static ru.t1.consulting.talentforce.steps.LoginSteps.openPage;
import static ru.t1.consulting.talentforce.testdata.entitiesManager.CandidateManager.SelectionStage.*;

@Ui
@Tag("SLA")
@Owner("slavrentev")
@TmsLink("HRCRM-13341")
@Priority(PriorityLevel.HIGH)
@Epic("Кандидаты")
@Feature("Карточка кандидата")
@DisplayName("Этапы подбора")
@Story("Время прохождения этапов (SLA)")
public class TimeOnStageTest extends BaseTest {

    private final int daysOnStage = 2;
    private final int secondsOnStage = daysOnStage * 24 * 60 * 60;
    private UserModel user;
    private CandidateModel candidate;
    private VacancyModel vacancy;
    private String stageTemplateId;

    @BeforeEach
    public void setUp() {
        user = userManager.createUser(UiTestExtension.idRoleAutoRecruiter);
        candidate = candidateManager.createCandidate(user);
        vacancy = vacancyManager.createVacancy(user);
        new CandidateVacancyApi(user).addCandidateToVacancy(candidate.getId(), vacancy.getId());
        stageTemplateId = sql.getSQLVacancies().getStageTemplateIdOnVacancy(vacancy.getId());
        String emailTemplateId = sql.getEmailTemplateIdForSla();
        sql.getSQLSelectionStage().setSLATimeOnStage(stageTemplateId, ADDED, AUTHOR, emailTemplateId, daysOnStage);
        sql.getSQLSelectionStage().setSLATimeOnStage(stageTemplateId, PHONE_INTERVIEW, PROJECT_DIRECTOR, emailTemplateId, daysOnStage);
        candidateManager.setSLATime(candidate, vacancy, ADDED, secondsOnStage, 0, 0);
        openPage(user, CandidateViewPage.class, candidate.getId());
    }

    @AfterEach
    public void cleanUp() {
        candidateManager.deleteCandidate(candidate);
        vacancyManager.deleteVacancy(vacancy);
        userManager.deleteUser(user);
    }

    @Test
    @AllureId("27746")
    @DisplayName("ТК1. Проверка отображения времени")
    public void checkTimeDisplaying() {
        page(CandidateViewPage.class)
                .openSelectionStagesPanel()
                .checkTimeOnStage(vacancy, daysOnStage);
        page(SelectionStageCandidateTab.class)
                .openStagesOnVacancy(vacancy)
                .checkTimeOnStage(ADDED, daysOnStage, true);
    }

    @ParameterizedTest(name = " кандидат находится на этапе {0} сек.")
    @AllureId("26519")
    @ValueSource(ints = {0, 86399, 86400, 172799, 172800, 259199, 259201, 345601})
    @DisplayName("ТК2. Проверка вычисления времени:")
    public void checkCalculatingTimeOnStage(int timeSpent) {
        candidateManager.setSLATime(candidate, vacancy, ADDED, secondsOnStage, timeSpent, timeSpent < secondsOnStage ? 10 : 0);
        parameter("Время на этапе (с)", timeSpent);
        page(CandidateViewPage.class)
                .openSelectionStagesPanel()
                .openStagesOnVacancy(vacancy)
                .checkTimeOnStage(ADDED, secondsOnStage, timeSpent, true);
    }

    @Test
    @AllureId("26533")
    @DisplayName("ТК3. Перевод кандидата по этапам")
    public void checkTimeWhenTransferToStage() {
                page(CandidateViewPage.class)
                        .openSelectionStagesPanel()
                        .openStagesOnVacancy(vacancy)
                        .checkTimeOnStage(ADDED, daysOnStage, true);
                page(StageBlock.class)
                        .goToStage(PHONE_INTERVIEW, SelectionStageCandidateTab.StageBlock.class)
                        .checkTimeOnStage(ADDED, daysOnStage, false)
                        .checkTimeOnStage(PHONE_INTERVIEW, daysOnStage, true);
    }

    @Test
    @AllureId("27747")
    @DisplayName("ТК4. Проверка ошибки при отсутствии участника на вакансии")
    public void checkErrorWhenAbsenceResponsible() {
        vacancyManager.setProjectDirector(vacancy.getId(), "");
        page(CandidateViewPage.class)
                .openSelectionStagesPanel()
                .openStagesOnVacancy(vacancy)
                .goToStage(PHONE_INTERVIEW, SelectionStageCandidateTab.StageBlock.class)
                .checkAttentionOfAbsenceResponsible(PHONE_INTERVIEW, PROJECT_DIRECTOR, true);
    }

    @Test
    @AllureId("26696")
    @DisplayName("ТК5. Проверка при изменении значения времени на этапе")
    public void changeSettingTimeOnStage() {
        candidateManager.setStage(candidate, vacancy, CUSTOMER_RESUME);
        page(CandidateViewPage.class)
                .openSelectionStagesPanel()
                .openStagesOnVacancy(vacancy)
                .checkTimeOnStage(CUSTOMER_RESUME, 3, false);
        sql.getSQLSelectionStage().setSLATimeOnStage(stageTemplateId, CUSTOMER_RESUME, AUTHOR, stageTemplateId, 3);
        refreshPage();
        page(CandidateViewPage.class)
                .openSelectionStagesPanel()
                .openStagesOnVacancy(vacancy)
                .checkTimeOnStage(CUSTOMER_RESUME, 3, false);
    }
}
