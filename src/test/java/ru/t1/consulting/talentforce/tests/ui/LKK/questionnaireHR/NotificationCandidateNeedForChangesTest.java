package ru.t1.consulting.talentforce.tests.ui.LKK.questionnaireHR;

import io.qameta.allure.*;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import ru.t1.consulting.talentforce.api.service.candidate.CandidateVacancyApi;
import ru.t1.consulting.talentforce.db.model.CandidateModel;
import ru.t1.consulting.talentforce.db.model.UserModel;
import ru.t1.consulting.talentforce.db.model.VacancyModel;
import ru.t1.consulting.talentforce.pages.candidateQuestionnaire.CandidateQuestionnaireEditViewPage;
import ru.t1.consulting.talentforce.pages.candidatesVerification.BoardVerificationStagesPage;
import ru.t1.consulting.talentforce.tests.BaseTest;
import ru.t1.consulting.talentforce.utils.annotation.Priority;
import ru.t1.consulting.talentforce.utils.annotation.PriorityLevel;
import ru.t1.consulting.talentforce.utils.annotation.Ui;

import static com.codeborne.selenide.Selenide.page;
import static io.qameta.allure.Allure.step;
import static ru.t1.consulting.talentforce.steps.LoginSteps.openPage;
import static ru.t1.consulting.talentforce.testdata.entitiesManager.CandidateManager.SelectionStage.DOCUMENTS_COLLECTION;
import static ru.t1.consulting.talentforce.testdata.entitiesManager.CandidateManager.VerificationStage.FILLING_IN;

@Ui
@TmsLink("HRCRM-9659")
@Priority(PriorityLevel.VERY_HIGH)
@Epic("ЛКК")
@Feature("Анкета HR")
@DisplayName("Уведомления")
public class NotificationCandidateNeedForChangesTest extends BaseTest {

    private UserModel user;
    private VacancyModel vacancy;
    private CandidateModel candidate;

    @BeforeEach
    @Step("Подготовка тестовых данных")
    void setUp() {
        workflowManager.activateWorkflow("Анкета HR: Внесение изменений в анкету (Ожидаем заполнения анкеты)");
        user = userManager.createAdmin();
        candidate = candidateManager.createCandidate();
        vacancy = vacancyManager.createVacancy();
        new CandidateVacancyApi(user).addCandidateToVacancy(candidate.getId(), vacancy.getId());
        candidateManager.setStage(candidate, vacancy, DOCUMENTS_COLLECTION);
        String idQuestionnaire = sql.getIdCandidateQuestionnaire(candidate.getId(), BoardVerificationStagesPage.BoardsPages.HR);
        openPage(user, CandidateQuestionnaireEditViewPage.class, idQuestionnaire);
    }

    @AfterEach
    @Step("Удаление тестовых данных")
    void cleanUp() {
        userManager.deleteUser(user);
        candidateManager.deleteCandidate(candidate);
        vacancyManager.deleteVacancy(vacancy);
    }

    @Test
    @AllureId("851")
    @DisplayName("ТК1. Уведомление кандидата о внесении изменений в анкету")
    public void notificationCandidateNeedForChanges() {
        step("Перевести анкету в статус \"Ожидаем заполнения анкеты\"", () ->
                page(CandidateQuestionnaireEditViewPage.class)
                        .setNameQuestionnaire(candidate.getName())
                        .selectVerificationStageHR(FILLING_IN)
                        .clickSave());
//        workflowManager.checkLastProcessCall(changingQuestionnaireProcessId, changingQuestionnaireTime);
        step("Проверить получение письма", () ->
                getMailHogHelper().openMessage(candidate.getLogin(), "Т1 Консалтинг. Нужно внести изменения в анкету")
                        .containsText(candidate.getFirst_name() + ", здравствуйте!")
                        .containsText("Пожалуйста, внесите изменения в анкету:")
                        .containsText("Ваш логин: " + candidate.getLogin())
        );
    }
}
