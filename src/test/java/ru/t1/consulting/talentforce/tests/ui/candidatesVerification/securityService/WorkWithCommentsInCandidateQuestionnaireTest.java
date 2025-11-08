package ru.t1.consulting.talentforce.tests.ui.candidatesVerification.securityService;

import com.codeborne.selenide.Selenide;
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
import ru.t1.consulting.talentforce.testdata.entitiesManager.CandidateManager;
import ru.t1.consulting.talentforce.testdata.entitiesManager.UserManager;
import ru.t1.consulting.talentforce.tests.BaseTest;
import ru.t1.consulting.talentforce.utils.annotation.Priority;
import ru.t1.consulting.talentforce.utils.annotation.PriorityLevel;
import ru.t1.consulting.talentforce.utils.annotation.Ui;

import static io.qameta.allure.Allure.step;
import static ru.t1.consulting.talentforce.pages.candidatesVerification.BoardVerificationStagesPage.BoardsPages.SECURITY;
import static ru.t1.consulting.talentforce.steps.LoginSteps.openPage;
import static ru.t1.consulting.talentforce.testdata.entitiesManager.CandidateManager.SelectionStage.SECURITY_SERVICE;
import static ru.t1.consulting.talentforce.testdata.entitiesManager.CandidateManager.VerificationStage.PENDING_VERIFICATION;
import static ru.t1.consulting.talentforce.utils.extentions.UiTestExtension.idRoleAutoRecruiter;


@Ui
@Owner("slavrentev")
@TmsLink("HRCRM-4783")
@Priority(PriorityLevel.HIGH)
@Epic("Проверка кандидатов")
@Feature("Проверка СБ")
@DisplayName("Работа с комментариями в анкете кандидата")
public class WorkWithCommentsInCandidateQuestionnaireTest extends BaseTest {

    private UserModel recruiter;
    private UserModel securityEmployee;
    private CandidateModel candidate;
    private VacancyModel vacancy;
    private String idQuestionnaire;

    @BeforeEach
    @Step("Подготовка тестовых данных")
    void setUp() {
        recruiter = userManager.createUser(idRoleAutoRecruiter);
        securityEmployee = userManager.createUser(UserManager.Roles.SECURITY_EMPLOYEE);
        new CandidateVacancyApi(recruiter).addCandidateToVacancy(candidate.getId(), vacancy.getId());
        candidateManager.setStage(candidate, vacancy, CandidateManager.SelectionStage.SECURITY_SERVICE);
        candidate = candidateManager.createCandidate();
        vacancy = vacancyManager.createVacancy();
        candidateManager.addCandidateToVacancyOnStage(candidate, vacancy, SECURITY_SERVICE);
        idQuestionnaire = sql.getIdCandidateQuestionnaire(candidate.getId(), SECURITY);
    }

    @AfterEach
    @Step("Удаление тестовых данных")
    void cleanUp() {
        userManager.deleteUser(recruiter);
        userManager.deleteUser(securityEmployee);
        candidateManager.deleteCandidate(candidate);
        vacancyManager.deleteVacancy(vacancy);
    }


    @Test
    @AllureId("328")
    @DisplayName("ТК1. Роль пользователя - Рекрутер")
    public void userRoleRecruiter() {
        step("Установить статус анкеты - \"Ожидает проверки\"", () ->
                candidateManager.setStageCandidateQuestionnaire(idQuestionnaire, PENDING_VERIFICATION)
        );
        openPage(recruiter, CandidateQuestionnaireDetailViewPage.class, idQuestionnaire)
                .openSubPanel("Комментарии")
                .clickCreateComment()
                .inputComment("Новый комментарий")
                .clickSaveComment()
                .checkLastComment("Новый комментарий", false)
                .clickEditLastComment()
                .inputComment("Новый комментарий. Изменено")
                .clickSave()
                .checkLastComment("Новый комментарий. Изменено", false);
    }

    @Test
    @AllureId("783")
    @DisplayName("ТК2. Роль пользователя - Сотрудник СБ")
    public void userRoleSecurityEmployee() {
        step("Установить статус анкеты - \"Ожидает проверки\"", () ->
                candidateManager.setStageCandidateQuestionnaire(idQuestionnaire, PENDING_VERIFICATION)
        );
        openPage(securityEmployee, CandidateQuestionnaireDetailViewPage.class, idQuestionnaire)
                .openSubPanel("Комментарии")
                .clickCreateComment()
                .inputComment("Новый комментарий")
                .checkboxOnlyForSB()
                .clickSaveComment()
                .checkLastComment("Новый комментарий", true);
        Selenide.clearBrowserCookies();
        openPage(recruiter, CandidateQuestionnaireDetailViewPage.class, idQuestionnaire)
                .openSubPanel("Комментарии")
                .checkListCommentsIsEmpty();
    }
}
