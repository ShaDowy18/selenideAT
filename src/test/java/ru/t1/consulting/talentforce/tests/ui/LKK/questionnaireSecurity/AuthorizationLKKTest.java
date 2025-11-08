package ru.t1.consulting.talentforce.tests.ui.LKK.questionnaireSecurity;


import io.qameta.allure.*;
import org.junit.jupiter.api.*;
import ru.t1.consulting.talentforce.api.service.candidate.CandidateVacancyApi;
import ru.t1.consulting.talentforce.config.TestConfig;
import ru.t1.consulting.talentforce.db.model.CandidateModel;
import ru.t1.consulting.talentforce.db.model.UserModel;
import ru.t1.consulting.talentforce.db.model.VacancyModel;
import ru.t1.consulting.talentforce.pages.lkk.LKKLoginPage;
import ru.t1.consulting.talentforce.pages.lkk.LKKQuestionnairePage;
import ru.t1.consulting.talentforce.tests.BaseTest;
import ru.t1.consulting.talentforce.utils.annotation.Priority;
import ru.t1.consulting.talentforce.utils.annotation.PriorityLevel;
import ru.t1.consulting.talentforce.utils.annotation.Ui;

import static com.codeborne.selenide.Selenide.open;
import static com.codeborne.selenide.Selenide.page;
import static io.qameta.allure.Allure.step;
import static org.assertj.core.api.Assertions.assertThat;
import static ru.t1.consulting.talentforce.testdata.entitiesManager.CandidateManager.SelectionStage.SECURITY_SERVICE;
import static ru.t1.consulting.talentforce.testdata.entitiesManager.VacancyManager.VacancyStatus.OPEN;
import static ru.t1.consulting.talentforce.utils.extentions.UiTestExtension.idRoleAutoRecruiter;

@Ui
@Owner("slavrentev")
@TmsLink("HRCRM-3268")
@Priority(PriorityLevel.VERY_HIGH)
@Epic("ЛКК")
@Feature("Анкета СБ")
@DisplayName("Авторизация в ЛКК")
public class AuthorizationLKKTest extends BaseTest {

    private CandidateModel candidate;
    private VacancyModel vacancy;
    private UserModel user;


    @BeforeEach
    @Step("Подготовка тестовых данных")
    public void setUp() {
        step("Проверка процессов СБ", () -> {
            workflowManager.activateWorkflow("Анкета СБ: Создание анкеты службы безопасности");
            workflowManager.activateWorkflow("Проверка СБ: Разовый пароль для входа в ЛКК");
        });
        user = userManager.createUser(idRoleAutoRecruiter);
        candidate = candidateManager.createCandidate();
        vacancy = vacancyManager.createVacancy(OPEN);
        new CandidateVacancyApi(user).addCandidateToVacancy(candidate.getId(), vacancy.getId());
        candidateManager.setStage(candidate, vacancy, SECURITY_SERVICE);
    }

    @AfterEach
    @Step("Удаление тестовых данных")
    void cleanUp() {
        candidateManager.deleteCandidate(candidate);
        vacancyManager.deleteVacancy(vacancy);
        userManager.deleteUser(user);
    }

    @Test
    @AllureId("658")
    @Tag("Smoke")
    @DisplayName("ТК. Авторизация в ЛКК")
    public void authorizationLKK() {
        open(TestConfig.config.urlLkk());
        page(LKKLoginPage.class).checkConsentPersonalDataProcessing()
                .inputLogin(candidate.getLogin())
                .clickSendOneTimePassword()
                .checkAlertMessage("Пароль отправлен вам на почту");
        String passLKK = sql.getPasswordLKK(candidate.getId());
        page(LKKLoginPage.class)
                .inputPassword(passLKK)
                .clickLogIn();
        page(LKKQuestionnairePage.class)
                .checkCurrentPage("Личные данные");
        passLKK = sql.getPasswordLKK(candidate.getId());
        assertThat(passLKK).as("Проверка удаление разового пароля").isNull();

    }
}