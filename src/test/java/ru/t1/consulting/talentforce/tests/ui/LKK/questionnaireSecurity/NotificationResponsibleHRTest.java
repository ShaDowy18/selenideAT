package ru.t1.consulting.talentforce.tests.ui.LKK.questionnaireSecurity;


import io.qameta.allure.*;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import ru.t1.consulting.talentforce.api.service.candidate.CandidateVacancyApi;
import ru.t1.consulting.talentforce.db.model.CandidateModel;
import ru.t1.consulting.talentforce.db.model.UserModel;
import ru.t1.consulting.talentforce.db.model.VacancyModel;
import ru.t1.consulting.talentforce.pages.candidates.CandidateViewPage;
import ru.t1.consulting.talentforce.pages.elements.tabs.candidates.SelectionStageCandidateTab;
import ru.t1.consulting.talentforce.tests.BaseTest;
import ru.t1.consulting.talentforce.utils.annotation.Priority;
import ru.t1.consulting.talentforce.utils.annotation.PriorityLevel;
import ru.t1.consulting.talentforce.utils.annotation.Ui;

import static com.codeborne.selenide.Selenide.page;
import static io.qameta.allure.Allure.step;
import static ru.t1.consulting.talentforce.steps.LoginSteps.openPage;
import static ru.t1.consulting.talentforce.testdata.entitiesManager.CandidateManager.MeansOfCommunication.EMAIL;
import static ru.t1.consulting.talentforce.testdata.entitiesManager.CandidateManager.SelectionStage.OFFER;
import static ru.t1.consulting.talentforce.testdata.entitiesManager.CandidateManager.SelectionStage.SECURITY_SERVICE;

@Ui
@Owner("slavrentev")
@TmsLink("HRCRM-3223")
@Priority(PriorityLevel.VERY_HIGH)
@Epic("ЛКК")
@Feature("Анкета СБ")
@DisplayName("Уведомление ответственного HR")
public class NotificationResponsibleHRTest extends BaseTest {

    private final String mailSubject = "Новый кандидат перешел на этап \"Служба безопасности\"";
    private UserModel user;
    private CandidateModel candidate;
    private VacancyModel vacancy;
    private String emailCandidate;
    private String notificationTransferToStageProcessId;
    private CandidateViewPage candidateViewPage;

    @BeforeEach
    @Step("Подготовка тестовых данных")
    void setUp() {
        workflowManager.activateWorkflow("Перевод кандидата на этап СБ (часть 2. Уведомление ответственного HR )");
        user = userManager.createAdmin();
        candidate = candidateManager.createCandidate(user);
        emailCandidate = sql.getSQLCandidates().getValueCommunication(candidate.getId(), EMAIL);
        vacancy = vacancyManager.createVacancy(user);
        new CandidateVacancyApi(user).addCandidateToVacancy(candidate.getId(), vacancy.getId());
        candidateManager.setStage(candidate, vacancy, OFFER);
        candidateViewPage = openPage(user, CandidateViewPage.class, candidate.getId());
    }

    @AfterEach
    @Step("Удаление тестовых данных")
    void cleanUp() {
        userManager.deleteUser(user);
        candidateManager.deleteCandidate(candidate);
        vacancyManager.deleteVacancy(vacancy);
    }

    @Test
    @AllureId("657")
    @DisplayName("ТК. Переход кандидата на этап \"Служба безопасности\"")
    public void transferToSecurityServiceStage() {
        step("Перевод кандидата на этап СБ", () -> {
            candidateViewPage
                    .openSelectionStagesPanel()
                    .openStagesOnVacancy(vacancy);
            page(SelectionStageCandidateTab.StageBlock.class)
                    .goToStage(SECURITY_SERVICE, SelectionStageCandidateTab.StageBlock.class)
                    .checkCurrentStage(SECURITY_SERVICE);
        });
        step("Проверить получение письма", () -> {
            getMailHogHelper().openMessage(mailSubject)
                    .containsText("Ф.И.О.: " + candidate.getName())
                    .containsText("E-mail: " + emailCandidate)
                    .containsText("Рекрутер, который работал с кандидатом: " + user.getLast_name() + " " + user.getFirst_name());
        });
    }
}
