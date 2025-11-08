package ru.t1.consulting.talentforce.tests.ui.LKK.workWithQuestionnaires;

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
import ru.t1.consulting.talentforce.pages.candidatesVerification.BoardVerificationStagesPage;
import ru.t1.consulting.talentforce.pages.elements.Alert;
import ru.t1.consulting.talentforce.pages.lkk.LKKLoginPage;
import ru.t1.consulting.talentforce.pages.lkk.LKKQuestionnairePage;
import ru.t1.consulting.talentforce.testdata.entitiesManager.CandidateManager;
import ru.t1.consulting.talentforce.tests.BaseTest;
import ru.t1.consulting.talentforce.utils.annotation.Priority;
import ru.t1.consulting.talentforce.utils.annotation.PriorityLevel;
import ru.t1.consulting.talentforce.utils.annotation.Ui;

import static com.codeborne.selenide.Selenide.open;
import static com.codeborne.selenide.Selenide.page;
import static ru.t1.consulting.talentforce.testdata.entitiesManager.CandidateManager.VerificationStage.FILLING_IN;

@Ui
@Owner("slavrentev")
@TmsLink("HRCRM-9208")
@Priority(PriorityLevel.HIGH)
@Epic("ЛКК")
@Feature("Работа с анкетами")
@DisplayName("Переключение между анкетами")
public class SwitchingQuestionnairesTest extends BaseTest {

    private CandidateModel candidate;
    private VacancyModel vacancy;
    private UserModel user;

    @BeforeEach
    @Step("Подготовка тестовых данных")
    void setUp() {
        user = userManager.createAdmin();
        candidate = candidateManager.createCandidate();
        vacancy = vacancyManager.createVacancy();
        new CandidateVacancyApi(user).addCandidateToVacancy(candidate.getId(), vacancy.getId());
        candidateManager.setStage(candidate, vacancy, CandidateManager.SelectionStage.SECURITY_SERVICE);
        candidateManager.createHRQuestionnaire(candidate.getId(), vacancy.getId(), FILLING_IN, "1");
        open(TestConfig.config.urlLkk());
        page(LKKLoginPage.class).inputLogin(candidate.getLogin())
                .clickSendOneTimePassword();
        new Alert().checkText("Пароль отправлен вам на почту");
        String pass = sql.getPasswordLKK(candidate.getId());
        page(LKKLoginPage.class).inputPassword(pass)
                .clickLogIn();
    }

    @AfterEach
    @Step("Удаление тестовых данных")
    void cleanUp() {
        candidateManager.deleteCandidate(candidate);
        vacancyManager.deleteVacancy(vacancy);
    }

    @Test
    @AllureId("858")
    @DisplayName("ТК. Проверка корректного переключения между анкетами в ЛКК")
    public void switchingQuestionnaires() {
        page(LKKQuestionnairePage.class)
                .checkActiveQuestionnaireTab("Анкета СБ", true)
                .checkCurrentPage("Личные данные")
                .checkFieldVisible("Фамилия", true)
                .goToQuestionnaireTab(BoardVerificationStagesPage.BoardsPages.HR)
                .checkActiveQuestionnaireTab("Анкета для трудоустройства", true)
                .checkCurrentPage("Личные документы");


    }

}
