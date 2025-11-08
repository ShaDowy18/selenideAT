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
import ru.t1.consulting.talentforce.pages.candidates.CandidateViewPage;
import ru.t1.consulting.talentforce.pages.elements.tabs.candidates.SelectionStageCandidateTab;
import ru.t1.consulting.talentforce.testdata.entitiesManager.CandidateManager;
import ru.t1.consulting.talentforce.tests.BaseTest;
import ru.t1.consulting.talentforce.utils.MoscowDateAndTimeConverter;
import ru.t1.consulting.talentforce.utils.annotation.Priority;
import ru.t1.consulting.talentforce.utils.annotation.PriorityLevel;
import ru.t1.consulting.talentforce.utils.annotation.Ui;

import java.time.LocalDateTime;

import static com.codeborne.selenide.Selenide.page;
import static io.qameta.allure.Allure.step;
import static org.assertj.core.api.Assertions.assertThat;
import static ru.t1.consulting.talentforce.steps.LoginSteps.openPage;
import static ru.t1.consulting.talentforce.testdata.entitiesManager.CandidateManager.SelectionStage.DOCUMENTS_COLLECTION;

@Ui
@TmsLink("HRCRM-9620")
@Priority(PriorityLevel.VERY_HIGH)
@Epic("ЛКК")
@Feature("Анкета HR")
@DisplayName("Генерация")
public class GenerateLoginHRTest extends BaseTest {

    private final String mailSubject = "НОТА ЮНИОН: электронная анкета для отдела кадров";
    private UserModel user;
    private CandidateModel candidate;
    private VacancyModel vacancy;
    private String email;
    private String createLoginProcessId;

    @BeforeEach
    @Step("Подготовка тестовых данных")
    void setUp() {
        step("Проверка активности процессов", () -> {
            String createLoginProcess = "Анкета HR: Уведомление кандидата (Создание анкеты)";
            createLoginProcessId = workflowManager.getIDWorkflowByName(createLoginProcess);
            assertThat(workflowManager.getStatusWorkflow(createLoginProcess)).isEqualTo("Active");
        });
        user = userManager.createAdmin();
        candidate = candidateManager.createCandidate();
        email = sql.getSQLCandidates().getCandidateMainEmail(candidate.getId());
        vacancy = vacancyManager.createVacancy();
        new CandidateVacancyApi(user).addCandidateToVacancy(candidate.getId(), vacancy.getId());
        candidateManager.setStage(candidate, vacancy, CandidateManager.SelectionStage.SECURITY_SERVICE);
        openPage(user, CandidateViewPage.class, candidate.getId());
    }

    @AfterEach
    @Step("Удаление тестовых данных")
    void cleanUp() {
        userManager.deleteUser(user);
        candidateManager.deleteCandidate(candidate);
        vacancyManager.deleteVacancy(vacancy);
    }

    @Test
    @AllureId("846")
    @DisplayName("ТК2. Генерация логина")
    public void loginHRGeneration() {
        LocalDateTime timeTransferToStage = MoscowDateAndTimeConverter.getCurrentMoscowTime().toLocalDateTime();
        step("Перевести кандидата на этап \"Сбор документов\"", () ->
                page(CandidateViewPage.class)
                        .openSelectionStagesPanel()
                        .openStagesOnVacancy(vacancy)
                        .goToStage(DOCUMENTS_COLLECTION, SelectionStageCandidateTab.StageBlock.class)
                        .checkCurrentStage(DOCUMENTS_COLLECTION)
        );
        workflowManager.checkLastProcessCall(createLoginProcessId, timeTransferToStage);
        step("Проверка создания логина в БД", () ->
                assertThat(sql.getLoginLKK(candidate.getId())).isEqualTo(email));
        step("Проверить получение письма с логином", () -> {
            getMailHogHelper().openMessage(email, mailSubject)
                    .containsText(candidate.getFirst_name())
                    .containsText("Заполните, пожалуйста, электронную анкету для отдела кадров")
                    .containsText("Ваш логин: " + email);
        });
    }
}
