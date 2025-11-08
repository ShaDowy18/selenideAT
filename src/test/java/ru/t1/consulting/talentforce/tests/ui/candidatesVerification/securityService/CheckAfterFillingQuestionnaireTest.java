package ru.t1.consulting.talentforce.tests.ui.candidatesVerification.securityService;

import io.qameta.allure.*;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import ru.t1.consulting.talentforce.api.service.candidate.CandidateVacancyApi;
import ru.t1.consulting.talentforce.api.testdata.CandidateQuestionnaireApiManager;
import ru.t1.consulting.talentforce.db.model.CandidateModel;
import ru.t1.consulting.talentforce.db.model.UserModel;
import ru.t1.consulting.talentforce.db.model.VacancyModel;
import ru.t1.consulting.talentforce.pages.candidateQuestionnaire.CandidateQuestionnaireDetailViewPage;
import ru.t1.consulting.talentforce.pages.candidateQuestionnaire.CandidateQuestionnaireDetailViewPage.BlockName;
import ru.t1.consulting.talentforce.pages.candidatesVerification.BoardVerificationStagesSettingsPage;
import ru.t1.consulting.talentforce.testdata.entitiesManager.CandidateManager;
import ru.t1.consulting.talentforce.testdata.entitiesManager.UserManager;
import ru.t1.consulting.talentforce.tests.BaseTest;
import ru.t1.consulting.talentforce.utils.annotation.Priority;
import ru.t1.consulting.talentforce.utils.annotation.PriorityLevel;
import ru.t1.consulting.talentforce.utils.annotation.Ui;

import static io.qameta.allure.Allure.step;
import static org.assertj.core.api.Assertions.assertThat;
import static ru.t1.consulting.talentforce.pages.candidatesVerification.BoardVerificationStagesPage.BoardsPages.SECURITY;
import static ru.t1.consulting.talentforce.steps.LoginSteps.openPage;
import static ru.t1.consulting.talentforce.testdata.entitiesManager.CandidateManager.VerificationStage.PENDING_VERIFICATION;


@Ui
@Owner("slavrentev")
@TmsLink("HRCRM-3110")
@Priority(PriorityLevel.VERY_HIGH)
@Epic("Проверка кандидатов")
@Feature("Проверка СБ")
@DisplayName("Заполнение анкеты СБ")
public class CheckAfterFillingQuestionnaireTest extends BaseTest {

    private final String fileMini = "src/test/resources/file/test_document.docx";
    private UserModel user;
    private CandidateModel candidate;
    private VacancyModel vacancy;
    private String idQuestionnaire;

    @BeforeEach
    @Step("Подготовка тестовых данных")
    public void setUp() {
        user = userManager.createUser(UserManager.Roles.SECURITY_EMPLOYEE);
        candidate = candidateManager.createCandidate(user);
        vacancy = vacancyManager.createVacancy(user);
        new CandidateVacancyApi(user).addCandidateToVacancy(candidate.getId(), vacancy.getId());
        candidateManager.setStage(candidate, vacancy, CandidateManager.SelectionStage.SECURITY_SERVICE);
        idQuestionnaire = sql.getIdCandidateQuestionnaire(candidate.getId(), SECURITY);
        new CandidateQuestionnaireApiManager().fillingSecurityQuestionnaire(candidate);
        step("Проверка процесса СБ", () -> {
            String status = workflowManager.getStatusWorkflow("Анкета СБ: Перевод анкеты в статус \"Ожидает проверки\"");
            assertThat(status).isEqualTo("Active");
        });
    }

    @AfterEach
    @Step("Удаление тестовых данных")
    void cleanUp() {
        userManager.deleteUser(user);
        candidateManager.deleteCandidate(candidate);
        vacancyManager.deleteVacancy(vacancy);

    }

    @Test
    @AllureId("655")
    @DisplayName("ТК1. Проверка обновления статуса на канбан-доске")
    public void changeStatusWhenFillingQuestionnaire() {
        openPage(user, BoardVerificationStagesSettingsPage.class, SECURITY.getValue())
                .settingUpSecurity()
                .checkVerificationStage(idQuestionnaire, PENDING_VERIFICATION)
                .openCandidateQuestionnaire(idQuestionnaire)
                .checkQuestionnaireVisible()
                .checkValueFieldQuestionnaire("Фамилия", candidate.getLast_name(), BlockName.PERSONAL_DATA)
                .checkValueFieldQuestionnaire("Имя", candidate.getFirst_name(), BlockName.PERSONAL_DATA);
    }

    @Test
    @AllureId("525")
    @DisplayName("ТК2. Уведомление ответственного HR")
    public void checkEmailSendingWithPdf() {
        openPage(user, CandidateQuestionnaireDetailViewPage.class, idQuestionnaire);
        getMailHogHelper().openMessage("Анкета СБ заполнена. Кандидат " + candidate.getName())
                .containsText(candidate.getName())
                .containsText("Содержание анкеты и прикрепленные документы можно найти по [ссылке]");

    }
}
