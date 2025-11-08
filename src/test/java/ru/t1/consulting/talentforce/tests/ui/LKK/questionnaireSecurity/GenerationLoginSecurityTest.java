package ru.t1.consulting.talentforce.tests.ui.LKK.questionnaireSecurity;


import io.qameta.allure.*;
import org.junit.jupiter.api.*;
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
import ru.t1.consulting.talentforce.utils.extentions.UiTestExtension;

import java.time.LocalDateTime;

import static com.codeborne.selenide.Selenide.page;
import static io.qameta.allure.Allure.step;
import static org.assertj.core.api.Assertions.assertThat;
import static ru.t1.consulting.talentforce.steps.LoginSteps.openPage;
import static ru.t1.consulting.talentforce.testdata.entitiesManager.CandidateManager.SelectionStage.SECURITY_SERVICE;
import static ru.t1.consulting.talentforce.testdata.entitiesManager.CandidateManager.SelectionStage.TEST_TASK;

@Ui
@Owner("slavrentev")
@TmsLink("HRCRM-4771")
@Priority(PriorityLevel.VERY_HIGH)
@Epic("ЛКК")
@Feature("Анкета СБ")
@DisplayName("Генерация")
public class GenerationLoginSecurityTest extends BaseTest {

    private final String mailSubject = "НОТА ЮНИОН: электронная анкета для отдела кадров";
    private UserModel user;
    private CandidateModel candidate;
    private VacancyModel vacancy;
    private String email;
    private String createLoginProcessId1;
    private String createLoginProcessId2;

    @BeforeEach
    @Step("Подготовка тестовых данных")
    void setUp() {
//        step("Проверка активности процессов", () -> {
//            String createLoginProcess1 = "Анкета СБ: Уведомление кандидата (логин есть). Часть 1";
//            String createLoginProcess2 = "Анкета СБ: Уведомление кандидата (логин есть). Часть 1";
//            createLoginProcessId1 = workflowManager.getIDWorkflowByName(createLoginProcess1);
//            createLoginProcessId2 = workflowManager.getIDWorkflowByName(createLoginProcess2);
//            workflowManager.activateWorkflow(createLoginProcess1);
//            workflowManager.activateWorkflow(createLoginProcess2);
//        });
        user = userManager.createUser(UiTestExtension.idRoleAutoRecruiter);
        candidate = candidateManager.createCandidate(user);
        vacancy = vacancyManager.createVacancy(user);
        email = sql.getSQLCandidates().getCandidateMainEmail(candidate.getId());
        new CandidateVacancyApi(user).addCandidateToVacancy(candidate.getId(), vacancy.getId());
        candidateManager.setStage(candidate, vacancy, TEST_TASK);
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
    @AllureId("662")
    @Tag("Smoke")
    @DisplayName("ТК2. Генерация логина")
    public void loginGeneration() {
        LocalDateTime timeTransferToStage = LocalDateTime.now();
        step("Перевод кандидата на этап СБ", () -> {
            page(CandidateViewPage.class)
                    .openSelectionStagesPanel()
                    .openStagesOnVacancy(vacancy)
                    .goToStage(SECURITY_SERVICE, SelectionStageCandidateTab.StageBlock.class)
                    .checkCurrentStage(SECURITY_SERVICE);
        });

        assertThat(sql.getLoginLKK(candidate.getId())).isEqualTo(email).as("Проверить создания логина в БД");
//        step("Проверить вызов процессов,", () -> {
//            workflowManager.checkLastProcessCall(createLoginProcessId1, timeTransferToStage);
//            workflowManager.checkLastProcessCall(createLoginProcessId2, timeTransferToStage);
//        });
        step("Проверить получение письма с логином", () -> {
            getMailHogHelper().openMessage(email, mailSubject)
                    .containsText(candidate.getFirst_name() + ", здравствуйте!")
                    .containsText("Заполните, пожалуйста, электронную анкету для отдела кадров:")
                    .containsText("Пароль для входа можно получить при авторизации в личном кабинете кандидата.")
                    .containsText("Рекомендуем использовать браузер Google Chrome.")
                    .containsText("Ваш логин: " + email);
        });
    }
}
