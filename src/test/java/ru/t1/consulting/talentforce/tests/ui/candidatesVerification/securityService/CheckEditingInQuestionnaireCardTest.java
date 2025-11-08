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
import ru.t1.consulting.talentforce.testdata.entitiesManager.CandidateManager;
import ru.t1.consulting.talentforce.testdata.entitiesManager.UserManager;
import ru.t1.consulting.talentforce.tests.BaseTest;
import ru.t1.consulting.talentforce.utils.annotation.Priority;
import ru.t1.consulting.talentforce.utils.annotation.PriorityLevel;
import ru.t1.consulting.talentforce.utils.annotation.Ui;

import java.util.Date;

import static com.codeborne.selenide.Selenide.page;
import static io.qameta.allure.Allure.step;
import static ru.t1.consulting.talentforce.pages.candidatesVerification.BoardVerificationStagesPage.BoardsPages.SECURITY;
import static ru.t1.consulting.talentforce.steps.LoginSteps.openPage;

@Ui
@Owner("slavrentev")
@TmsLink("HRCRM-3113")
@Priority(PriorityLevel.VERY_HIGH)
@Epic("Проверка кандидатов")
@Feature("Проверка СБ")
@DisplayName("Проверка редактирования анкеты СБ")
public class CheckEditingInQuestionnaireCardTest extends BaseTest {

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
        openPage(user, CandidateQuestionnaireDetailViewPage.class, idQuestionnaire);
    }

    @AfterEach
    @Step("Удаление тестовых данных")
    public void cleanUp() {
        userManager.deleteUser(user);
        vacancyManager.deleteVacancy(vacancy);
        candidateManager.deleteCandidate(candidate);
    }


    @Test
    @AllureId("402")
    @DisplayName("Проверка редактирования анкеты СБ")
    public void     checkEditingInSBQuestionnaireCard() {
        final String currentDate = new Date().toString();
        step("Открыть форму редактирования поля \"Место рождения (как в паспорте)\"", () -> {
            page(CandidateQuestionnaireDetailViewPage.class)
                    .clickEditFormForField(BlockName.YOURSELF, "Место выдачи");
        });
        step("Ввести и сохранить новое значение в поле \"Место выдачи\"", () -> {
            page(CandidateQuestionnaireDetailViewPage.class)
                    .editValueForField(BlockName.YOURSELF, "Место выдачи", currentDate, true)
                    .checkValueFieldQuestionnaire("Место выдачи", currentDate, BlockName.YOURSELF);
        });
        step("Открыть форму редактирования поля \"Место выдачи\"", () -> {
            page(CandidateQuestionnaireDetailViewPage.class)
                    .clickEditFormForField(BlockName.YOURSELF, "Место выдачи");
        });
        step("НЕ вносить изменения и сохранить значение в поле \"Место выдачи\"", () -> {
            page(CandidateQuestionnaireDetailViewPage.class)
                    .editValueForField(BlockName.YOURSELF, "Место выдачи", null, true)
                    .checkValueFieldQuestionnaire("Место выдачи", currentDate, BlockName.YOURSELF);
        });
        step("Открыть форму редактирования поля \"Дата выдачи\"", () -> {
            page(CandidateQuestionnaireDetailViewPage.class)
                    .clickEditFormForField(BlockName.YOURSELF, "Дата выдачи");
        });
        step("Ввести и сохранить новое значение в поле \"Дата выдачи\"", () -> {
            page(CandidateQuestionnaireDetailViewPage.class)
                    .editValueForField(BlockName.YOURSELF, "Дата выдачи", "2022-09-07", true)
                    .checkValueFieldQuestionnaire("Дата выдачи", "07.09.2022", BlockName.YOURSELF);
        });
    }
}
