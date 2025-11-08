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
import ru.t1.consulting.talentforce.pages.candidatesVerification.BoardVerificationStagesPage;
import ru.t1.consulting.talentforce.pages.candidatesVerification.BoardVerificationStagesSettingsPage;
import ru.t1.consulting.talentforce.tests.BaseTest;
import ru.t1.consulting.talentforce.utils.annotation.Priority;
import ru.t1.consulting.talentforce.utils.annotation.PriorityLevel;
import ru.t1.consulting.talentforce.utils.annotation.Ui;
import ru.t1.consulting.talentforce.utils.extentions.UiTestExtension;

import static com.codeborne.selenide.Selenide.page;
import static io.qameta.allure.Allure.step;
import static ru.t1.consulting.talentforce.pages.candidatesVerification.BoardVerificationStagesPage.BoardsPages.HR;
import static ru.t1.consulting.talentforce.steps.LoginSteps.openPage;
import static ru.t1.consulting.talentforce.testdata.entitiesManager.CandidateManager.SelectionStage.DOCUMENTS_COLLECTION;
import static ru.t1.consulting.talentforce.testdata.entitiesManager.CandidateManager.VerificationStage.*;

@Ui
@Owner("slavrentev")
@TmsLink("HRCRM-9230")
@Priority(PriorityLevel.VERY_HIGH)
@Epic("Проверка кандидатов")
@Feature("Проверка HR")
@DisplayName("Изменение статуса анкеты кадров")
public class ChangingStatusHRQuestionnaireTest extends BaseTest {

    private UserModel admin;
    private UserModel user;
    private CandidateModel candidate;
    private VacancyModel vacancy;
    private String idQuestionnaire;
    private BoardVerificationStagesPage page;


    @BeforeEach
    @Step("Подготовка тестовых данных")
    public void setUp() {
        admin = userManager.createAdmin();
        user = userManager.createUser(UiTestExtension.idRoleAutoRecruiter);
        candidate = candidateManager.createCandidate();
        vacancy = vacancyManager.createVacancy();
        new CandidateVacancyApi(user).addCandidateToVacancy(candidate.getId(), vacancy.getId());
        candidateManager.setStage(candidate, vacancy, DOCUMENTS_COLLECTION);
        idQuestionnaire = sql.getIdCandidateQuestionnaire(candidate.getId(), HR);
        page = openPage(admin, BoardVerificationStagesSettingsPage.class, HR.getValue())
                .settingUpHR();
    }

    @AfterEach
    @Step("Удаление тестовых данных")
    public void cleanUp() {
        userManager.deleteUser(admin);
        candidateManager.deleteCandidate(candidate);
        vacancyManager.deleteVacancy(vacancy);
        userManager.deleteUser(user);
    }


    @Test
    @AllureId("868")
    @DisplayName("ТК1. Статус анкеты - \"Ожидаем заполнение анкеты\"")
    public void changeStatusFillingIn() {
        step("Изменение этапа проверки в редактировании анкеты", () -> {
            refreshPage();
            page.checkVerificationStage(idQuestionnaire, FILLING_IN)
                    .openCandidateQuestionnaire(idQuestionnaire)
                    .clickEdit()
                    .selectVerificationStageHR(FILLING_OUT)
                    .setNameQuestionnaire("Анкета: " + candidate.getName())
                    .clickSave();
        });
        step("Проверка смены этапа", () -> {
            page(BoardVerificationStagesPage.class)
                    .closeCandidateQuestionnaire()
                    .checkVerificationStage(idQuestionnaire, FILLING_OUT);
        });
    }

    @Test
    @AllureId("869")
    @DisplayName("ТК2. Статус анкеты - \"Анкета отправлена\"")
    public void changeStatusQuestionnaireSent() {
        step("Создание анкеты в статусе \"Анкета отправлена\"", () ->
                idQuestionnaire = candidateManager.createHRQuestionnaire(candidate.getId(), vacancy.getId(), FILLING_OUT, user.getId())
        );
        refreshPage();
        page.checkVerificationStage(idQuestionnaire, FILLING_OUT)
                .moveCandidateCardToStage(idQuestionnaire, QUESTIONNAIRE_VERIFIED)
                .checkVerificationStage(idQuestionnaire, QUESTIONNAIRE_VERIFIED);
    }
}
