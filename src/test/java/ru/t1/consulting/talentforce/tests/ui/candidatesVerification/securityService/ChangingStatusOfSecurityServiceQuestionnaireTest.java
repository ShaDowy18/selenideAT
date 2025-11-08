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
import ru.t1.consulting.talentforce.pages.candidatesVerification.BoardVerificationStagesPage;
import ru.t1.consulting.talentforce.pages.candidatesVerification.BoardVerificationStagesSettingsPage;
import ru.t1.consulting.talentforce.testdata.entitiesManager.CandidateManager;
import ru.t1.consulting.talentforce.testdata.entitiesManager.CandidateManager.VerificationStage;
import ru.t1.consulting.talentforce.tests.BaseTest;
import ru.t1.consulting.talentforce.utils.annotation.Priority;
import ru.t1.consulting.talentforce.utils.annotation.PriorityLevel;
import ru.t1.consulting.talentforce.utils.annotation.Ui;

import static com.codeborne.selenide.Selenide.page;
import static io.qameta.allure.Allure.step;
import static ru.t1.consulting.talentforce.pages.candidatesVerification.BoardVerificationStagesPage.BoardsPages.SECURITY;
import static ru.t1.consulting.talentforce.steps.LoginSteps.openPage;
import static ru.t1.consulting.talentforce.testdata.entitiesManager.CandidateManager.VerificationStage.ON_VERIFYING;
import static ru.t1.consulting.talentforce.testdata.entitiesManager.CandidateManager.VerificationStage.PENDING_VERIFICATION;

@Ui
@Owner("slavrentev")
@TmsLink("HRCRM-3111")
@Priority(PriorityLevel.VERY_HIGH)
@Epic("Проверка кандидатов")
@Feature("Проверка СБ")
@DisplayName("Изменение статуса анкеты СБ")
public class ChangingStatusOfSecurityServiceQuestionnaireTest extends BaseTest {

    private UserModel user;
    private CandidateModel candidate;
    private VacancyModel vacancy;
    private String idQuestionnaire;

    @BeforeEach
    @Step("Подготовка тестовых данных")
    public void setUp() {
        user = userManager.createAdmin();
        candidate = candidateManager.createCandidate(user);
        vacancy = vacancyManager.createVacancy(user);
        new CandidateVacancyApi(user).addCandidateToVacancy(candidate.getId(), vacancy.getId());
        candidateManager.setStage(candidate, vacancy, CandidateManager.SelectionStage.SECURITY_SERVICE);
        idQuestionnaire = sql.getIdCandidateQuestionnaire(candidate.getId(), SECURITY);
    }

    @AfterEach
    @Step("Удаление созданной анкеты")
    public void cleanUp() {
        userManager.deleteUser(user);
        vacancyManager.deleteVacancy(vacancy);
        candidateManager.deleteCandidate(candidate);
    }

    @Test
    @AllureId("656")
    @DisplayName("ТК1. Изменение статуса в карточке анкеты")
    public void changeStatusPendingVerification() {
        step("Создание анкеты в статусе \"Ожидает проверки\"", () ->
                candidateManager.setStageCandidateQuestionnaire(idQuestionnaire, PENDING_VERIFICATION)
        );
        step("Изменение этапа проверки в редактировании анкеты", () -> {
            openPage(user, BoardVerificationStagesSettingsPage.class, SECURITY.getValue())
                    .settingUpSecurity()
                    .openCandidateQuestionnaire(idQuestionnaire)
                    .clickEdit()
                    .selectVerificationStage(VerificationStage.ON_VERIFYING)
                    .setNameQuestionnaire("Анкета: " + candidate.getName())
                    .clickSave();
        });
        step("Проверка смены этапа", () -> {
            page(BoardVerificationStagesPage.class).closeCandidateQuestionnaire()
                    .checkVerificationStage(idQuestionnaire, VerificationStage.ON_VERIFYING);
        });
    }

    @Test
    @AllureId("521")
    @DisplayName("ТК2. Перевод в статус на канбан-доске")
    public void changeStatusOnVerifying() {
        step("Создание анкеты в статусе \"На проверке\"", () ->
                candidateManager.setStageCandidateQuestionnaire(idQuestionnaire, ON_VERIFYING));
        openPage(user, BoardVerificationStagesSettingsPage.class, SECURITY.getValue())
                .settingUpSecurity()
                .moveCandidateCardToStage(idQuestionnaire, VerificationStage.POLYGRAPH)
                .checkVerificationStage(idQuestionnaire, VerificationStage.POLYGRAPH);
    }
}
