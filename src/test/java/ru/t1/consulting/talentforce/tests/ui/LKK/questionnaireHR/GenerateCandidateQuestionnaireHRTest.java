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
import ru.t1.consulting.talentforce.pages.candidateQuestionnaire.CandidateQuestionnaireDetailViewPage;
import ru.t1.consulting.talentforce.pages.candidates.CandidateViewPage;
import ru.t1.consulting.talentforce.pages.elements.tabs.candidates.SelectionStageCandidateTab;
import ru.t1.consulting.talentforce.tests.BaseTest;
import ru.t1.consulting.talentforce.utils.MoscowDateAndTimeConverter;
import ru.t1.consulting.talentforce.utils.annotation.Priority;
import ru.t1.consulting.talentforce.utils.annotation.PriorityLevel;
import ru.t1.consulting.talentforce.utils.annotation.Ui;

import java.time.LocalDateTime;

import static com.codeborne.selenide.Selenide.page;
import static io.qameta.allure.Allure.step;
import static org.assertj.core.api.Assertions.assertThat;
import static ru.t1.consulting.talentforce.pages.candidatesVerification.BoardVerificationStagesPage.BoardsPages.HR;
import static ru.t1.consulting.talentforce.steps.LoginSteps.openPage;
import static ru.t1.consulting.talentforce.testdata.entitiesManager.CandidateManager.SelectionStage.DOCUMENTS_COLLECTION;
import static ru.t1.consulting.talentforce.testdata.entitiesManager.CandidateManager.VerificationStage.FILLING_IN;
import static ru.t1.consulting.talentforce.utils.extentions.UiTestExtension.idRoleAutoRecruiter;

@Ui
@Owner("slavrentev")
@TmsLink("HRCRM-9628")
@Priority(PriorityLevel.VERY_HIGH)
@Epic("ЛКК")
@Feature("Анкета HR")
@DisplayName("Генерация")
public class GenerateCandidateQuestionnaireHRTest extends BaseTest {

    private UserModel user;
    private CandidateModel candidate;
    private VacancyModel vacancy;
    private String createQuestionnaireProcessId;

    @BeforeEach
    @Step("Подготовка тестовых данных")
    void setUp() {
        step("Проверка активности процесса", () -> {
            String createQuestionnaireProcess = "Анкета HR: Создание анкеты кадров";
            createQuestionnaireProcessId = workflowManager.getIDWorkflowByName(createQuestionnaireProcess);
            workflowManager.activateWorkflow(createQuestionnaireProcess);
        });
        user = userManager.createUser(idRoleAutoRecruiter);
        candidate = candidateManager.createCandidate();
        vacancy = vacancyManager.createVacancy();
        new CandidateVacancyApi(user).addCandidateToVacancy(candidate.getId(), vacancy.getId());
        openPage(user, CandidateViewPage.class, candidate.getId());
    }

    @AfterEach
    @Step("Удаление тестовых данных")
    void cleanUp() {
        vacancyManager.deleteVacancy(vacancy);
        candidateManager.deleteCandidate(candidate);
        userManager.deleteUser(user);
    }

    @Test
    @AllureId("847")
    @DisplayName("ТК1. Генерация анкеты кадров")
    public void generateCandidateQuestionnaire() {
        LocalDateTime timeTransferToStage = MoscowDateAndTimeConverter.getCurrentMoscowTime().toLocalDateTime();
        step("Перевести кандидата на этап \"Сбор документов\"", () -> {
            page(CandidateViewPage.class)
                    .openSelectionStagesPanel()
                    .openStagesOnVacancy(vacancy)
                    .goToStage(DOCUMENTS_COLLECTION, SelectionStageCandidateTab.StageBlock.class);
//        кастом, сейчас отключено на стендах
//        new ModalWindow("Анкета отправлена")
//                .checkText(candidate.getLogin())
//                .checkText("Письмо со ссылкой на личный кабинет кандидата отправлено кандидату на адрес")
//                .clickButton("Хорошо");
            page(SelectionStageCandidateTab.StageBlock.class)
                    .checkCurrentStage(DOCUMENTS_COLLECTION);
        });
        String questionnaireId = sql.getIdCandidateQuestionnaire(candidate.getId(), HR);
        assertThat(questionnaireId).isNotEmpty().as("Проверить создание записи в БД");

        step("Проверить создание анкеты в модуле \"Проверка кандидатов\"", () ->
                openPage(CandidateQuestionnaireDetailViewPage.class, questionnaireId)
                        .checkQuestionnaireVisible()
                        .checkStageHr(FILLING_IN)
        );
        workflowManager.checkLastProcessCall(createQuestionnaireProcessId, timeTransferToStage);
    }

}
