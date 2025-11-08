package ru.t1.consulting.talentforce.tests.ui.administration.configurationLKK;

import io.qameta.allure.*;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import ru.t1.consulting.talentforce.api.service.candidate.CandidateVacancyApi;
import ru.t1.consulting.talentforce.api.service.vacancy.VacancyApiManager;
import ru.t1.consulting.talentforce.config.TestConfig;
import ru.t1.consulting.talentforce.db.model.CandidateModel;
import ru.t1.consulting.talentforce.db.model.UserModel;
import ru.t1.consulting.talentforce.db.model.VacancyModel;
import ru.t1.consulting.talentforce.pages.administrationPanel.Administration.AdministrationPage;
import ru.t1.consulting.talentforce.pages.administrationPanel.Administration.ConfiguratorEditViewLkkPage;
import ru.t1.consulting.talentforce.pages.lkk.LKKLoginPage;
import ru.t1.consulting.talentforce.pages.lkk.LKKQuestionnairePage;
import ru.t1.consulting.talentforce.tests.BaseTest;
import ru.t1.consulting.talentforce.utils.annotation.Priority;
import ru.t1.consulting.talentforce.utils.annotation.PriorityLevel;
import ru.t1.consulting.talentforce.utils.annotation.Ui;

import java.util.List;

import static com.codeborne.selenide.Selenide.*;
import static ru.t1.consulting.talentforce.pages.administrationPanel.Administration.ConfiguratorEditViewLkkPage.QuestionnaireName.FIELD_SECURITY_SERVICE;
import static ru.t1.consulting.talentforce.steps.LoginSteps.openPage;
import static ru.t1.consulting.talentforce.testdata.entitiesManager.CandidateManager.SelectionStage.SECURITY_SERVICE;
import static ru.t1.consulting.talentforce.testdata.entitiesManager.CandidateManager.VerificationStage.*;

@Ui
@Owner("slavrentev")
@TmsLink("HRCRM-9692")
@Priority(PriorityLevel.HIGH)
@Epic("Администрирование")
@Feature("Настройка конфигурации личного кабинета")
@DisplayName("Отображение анкеты в ЛКК")
public class ConfigurationLkkTest extends BaseTest {

    private UserModel admin;
    private String passLKK;
    private CandidateModel candidate;
    private VacancyModel vacancy;

    @BeforeEach
    @Step("Подготовка тестовых данных")
    void setUp() {
        admin = userManager.createAdmin();
        candidate = candidateManager.createCandidate();
        vacancy = vacancyManager.createVacancyModel(sql.getUniqueNumber() + 1);
        vacancy.setId(new VacancyApiManager().createOpenVacancy(admin, vacancy));
        new CandidateVacancyApi(admin).addCandidateToVacancy(candidate.getId(), vacancy.getId());
        candidateManager.setStage(candidate, vacancy, SECURITY_SERVICE);
        passLKK = sql.getPasswordLKK(candidate.getId());
        openPage(admin, ConfiguratorEditViewLkkPage.class)
                .deselectedValue(FIELD_SECURITY_SERVICE, List.of(ON_VERIFYING, PENDING_VERIFICATION, AGREED,
                        PRE_APPROVED, REJECTION, POLYGRAPH, CANCELLED, FINAL_INSPECTION))
                .selectedValue(FIELD_SECURITY_SERVICE, List.of(ON_CLARIFYING, FILLING_IN))
                .clickSave();
        executeJavaScript("window.open('" + TestConfig.config.urlLkk() + "')");
        switchTo().window(1);
    }

    @AfterEach
    @Step("Удаление тестовых данных")
    void cleanUp() {
        switchTo().window(0);
        openPage(ConfiguratorEditViewLkkPage.class)
                .deselectedValue(FIELD_SECURITY_SERVICE, List.of(ON_VERIFYING, PENDING_VERIFICATION, AGREED,
                        PRE_APPROVED, REJECTION, POLYGRAPH, CANCELLED, FINAL_INSPECTION))
                .selectedValue(FIELD_SECURITY_SERVICE, List.of(ON_CLARIFYING, FILLING_IN))
                .clickSave();
        userManager.deleteUser(admin);
        vacancyManager.deleteVacancy(vacancy);
        candidateManager.deleteCandidate(candidate);

    }

    @Test
    @AllureId("857")
    @DisplayName("ТК. Анкета СБ. Этап \"Ожидаем заполнения анкеты\"")
    public void displayingQuestionnaire() {
        page(LKKLoginPage.class).inputLogin(candidate.getLogin())
                .inputPassword(passLKK)
                .clickLogIn();
        page(LKKQuestionnairePage.class).checkCurrentPage("Личные данные");
        switchTo().window(0);
        page(AdministrationPage.class)
                .goToSubsection(AdministrationPage.AdministrationSections.SETTING_UP_CONFIGURATION_PERSONAL_ACCOUNT);
        page(ConfiguratorEditViewLkkPage.class)
                .deselectedValue(FIELD_SECURITY_SERVICE, List.of(FILLING_IN))
                .clickSave();
        switchTo().window(1);
        open(TestConfig.config.urlLkk());
        sql.setPasswordLKK(candidate.getId(), "1");
        page(LKKLoginPage.class).inputLogin(candidate.getLogin())
                .inputPassword(passLKK)
                .clickLogIn();
        page(LKKQuestionnairePage.class).checkMessageEmpty();
    }
}
