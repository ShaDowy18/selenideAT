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
import ru.t1.consulting.talentforce.pages.candidateQuestionnaire.CandidateQuestionnaireEditViewPage;
import ru.t1.consulting.talentforce.testdata.entitiesManager.CandidateManager;
import ru.t1.consulting.talentforce.testdata.entitiesManager.UserManager;
import ru.t1.consulting.talentforce.tests.BaseTest;
import ru.t1.consulting.talentforce.utils.MoscowDateAndTimeConverter;
import ru.t1.consulting.talentforce.utils.annotation.Priority;
import ru.t1.consulting.talentforce.utils.annotation.PriorityLevel;
import ru.t1.consulting.talentforce.utils.annotation.Ui;

import static com.codeborne.selenide.Selenide.page;
import static ru.t1.consulting.talentforce.pages.candidateQuestionnaire.CandidateQuestionnaireDetailViewPage.BlockName.YOURSELF;
import static ru.t1.consulting.talentforce.pages.candidatesVerification.BoardVerificationStagesPage.BoardsPages.SECURITY;
import static ru.t1.consulting.talentforce.steps.LoginSteps.openPage;
import static ru.t1.consulting.talentforce.testdata.entitiesManager.CandidateManager.VerificationStage.ON_VERIFYING;

@Ui
@Owner("slavrentev")
@TmsLink("HRCRM-3174")
@Priority(PriorityLevel.HIGH)
@Epic("Проверка кандидатов")
@Feature("Проверка СБ")
@DisplayName("Работа с историей изменений анкеты")
public class WorkWithChangeHistoryTest extends BaseTest {

    private CandidateModel candidate;
    private VacancyModel vacancy;
    private String idQuestionnaire;
    private UserModel securityEmployee;
    private String currentDate;

    @BeforeEach
    @Step("Подготовка тестовых данных")
    public void setUp() {
        securityEmployee = userManager.createUser(UserManager.Roles.SECURITY_EMPLOYEE);
        candidate = candidateManager.createCandidate();
        vacancy = vacancyManager.createVacancy();
        new CandidateVacancyApi(securityEmployee).addCandidateToVacancy(candidate.getId(), vacancy.getId());
        candidateManager.setStage(candidate, vacancy, CandidateManager.SelectionStage.SECURITY_SERVICE);
        new CandidateQuestionnaireApiManager().fillingSecurityQuestionnaire(candidate);
        idQuestionnaire = sql.getIdCandidateQuestionnaire(candidate.getId(), SECURITY);
        currentDate = MoscowDateAndTimeConverter.formatDDMMYYYY();
        openPage(securityEmployee, CandidateQuestionnaireEditViewPage.class, idQuestionnaire);
    }

    @AfterEach
    @Step("Удаление тестовых данных")
    public void cleanUp() {
        candidateManager.deleteCandidate(candidate);
        vacancyManager.deleteVacancy(vacancy);
        userManager.deleteUser(securityEmployee);
    }

    @Test
    @AllureId("401")
    @DisplayName("ТК. Работа с историей изменений анкеты")
    public void workWithChangeHistory() {
        page(CandidateQuestionnaireEditViewPage.class)
                .selectVerificationStage(ON_VERIFYING)
                .setNameQuestionnaire(candidate.getName())
                .clickSave();
        openPage(CandidateQuestionnaireDetailViewPage.class, idQuestionnaire)
                .clickEditFormForField(YOURSELF, "Место выдачи")
                .editValueForField(YOURSELF, "Место выдачи", "Новое значение", true)
                .openChangeLog()
                .checkLastRecord("Этап проверки СБ",
                        "Ожидает проверки",
                        "На проверке",
                        securityEmployee.getLast_name() + " " + securityEmployee.getFirst_name(),
                        currentDate)
                .checkLastRecord("Место выдачи",
                        "РОВД города Рязани",
                        "Новое значение",
                        securityEmployee.getLast_name() + " " + securityEmployee.getFirst_name(),
                        currentDate);


    }
}
