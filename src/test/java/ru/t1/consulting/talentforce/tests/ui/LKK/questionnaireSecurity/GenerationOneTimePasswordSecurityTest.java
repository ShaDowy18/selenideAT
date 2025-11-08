package ru.t1.consulting.talentforce.tests.ui.LKK.questionnaireSecurity;

import io.qameta.allure.*;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import ru.t1.consulting.talentforce.api.service.candidate.CandidateVacancyApi;
import ru.t1.consulting.talentforce.config.TestConfig;
import ru.t1.consulting.talentforce.db.model.CandidateModel;
import ru.t1.consulting.talentforce.db.model.UserModel;
import ru.t1.consulting.talentforce.db.model.VacancyModel;
import ru.t1.consulting.talentforce.pages.lkk.LKKLoginPage;
import ru.t1.consulting.talentforce.tests.BaseTest;
import ru.t1.consulting.talentforce.utils.MoscowDateAndTimeConverter;
import ru.t1.consulting.talentforce.utils.annotation.Priority;
import ru.t1.consulting.talentforce.utils.annotation.PriorityLevel;
import ru.t1.consulting.talentforce.utils.annotation.Ui;

import java.time.LocalDateTime;

import static com.codeborne.selenide.Selenide.open;
import static com.codeborne.selenide.Selenide.page;
import static io.qameta.allure.Allure.step;
import static org.assertj.core.api.Assertions.assertThat;
import static ru.t1.consulting.talentforce.testdata.entitiesManager.CandidateManager.MeansOfCommunication.EMAIL;
import static ru.t1.consulting.talentforce.testdata.entitiesManager.CandidateManager.SelectionStage.OFFER;
import static ru.t1.consulting.talentforce.utils.extentions.UiTestExtension.idRoleAutoRecruiter;

@Ui
@Owner("slavrentev")
@TmsLink("HRCRM-4772")
@Priority(PriorityLevel.VERY_HIGH)
@Epic("ЛКК")
@Feature("Анкета СБ")
@DisplayName("Генерация")
public class GenerationOneTimePasswordSecurityTest extends BaseTest {

    private final String mailSubject = "Личный кабинет кандидата: пароль для входа";
    private CandidateModel candidate;
    private VacancyModel vacancy;
    private String emailCandidate;
    private String sendPassProcessId;
    private String oneTimePassword;
    private UserModel user;

    @BeforeEach
    @Step("Подготовка тестовых данных")
    void setUp() {
        step("Проверка процессов СБ", () -> {
            String sendPassProcess = "Проверка СБ: Разовый пароль для входа в ЛКК";
            sendPassProcessId = workflowManager.getIDWorkflowByName(sendPassProcess);
            workflowManager.activateWorkflow(sendPassProcess);
        });
        user = userManager.createUser(idRoleAutoRecruiter);
        candidate = candidateManager.createCandidate();
        emailCandidate = sql.getSQLCandidates().getValueCommunication(candidate.getId(), EMAIL);
        vacancy = vacancyManager.createVacancy();
        new CandidateVacancyApi(user).addCandidateToVacancy(candidate.getId(), vacancy.getId());
        candidateManager.setStage(candidate, vacancy, OFFER);
        candidate = sql.setLoginLKK(candidate);
    }

    @AfterEach
    @Step("Удаление тестовых данных")
    void cleanUp() {
        candidateManager.deleteCandidate(candidate);
        vacancyManager.deleteVacancy(vacancy);
        userManager.deleteUser(user);
    }

    @Test
    @AllureId("663")
    @DisplayName("ТК3. Генерация разового пароля")
    public void oneTimePasswordGeneration() {
        LocalDateTime sendPassTime = MoscowDateAndTimeConverter.getCurrentMoscowTime().toLocalDateTime();
        open(TestConfig.config.urlLkk());
        page(LKKLoginPage.class).inputLogin(emailCandidate)
                .clickSendOneTimePassword()
                .checkAlertMessage("Пароль отправлен вам на почту");
        oneTimePassword = sql.getPasswordLKK(candidate.getId());
        step("Проверить создание пароля в базе данных", () -> {
            assertThat(oneTimePassword).isNotEmpty();
        });
        step("Проверить получения письма с паролем для ЛКК", () -> {
            getMailHogHelper().openMessage(emailCandidate, mailSubject)
                    .containsText(oneTimePassword);
        });
        workflowManager.checkLastProcessCall(sendPassProcessId, sendPassTime);
    }
}
