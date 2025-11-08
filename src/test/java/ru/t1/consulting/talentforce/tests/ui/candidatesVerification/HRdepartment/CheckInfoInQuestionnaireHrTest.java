package ru.t1.consulting.talentforce.tests.ui.candidatesVerification.HRdepartment;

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
import ru.t1.consulting.talentforce.tests.BaseTest;
import ru.t1.consulting.talentforce.utils.annotation.Priority;
import ru.t1.consulting.talentforce.utils.annotation.PriorityLevel;
import ru.t1.consulting.talentforce.utils.annotation.Ui;

import static com.codeborne.selenide.Selenide.page;
import static ru.t1.consulting.talentforce.pages.candidateQuestionnaire.CandidateQuestionnaireDetailViewPage.BlockName.MAIN_INFORMATION;
import static ru.t1.consulting.talentforce.steps.LoginSteps.openPage;
import static ru.t1.consulting.talentforce.testdata.entitiesManager.CandidateManager.SelectionStage.SECURITY_SERVICE;
import static ru.t1.consulting.talentforce.testdata.entitiesManager.CandidateManager.VerificationStage.FILLING_OUT;
import static ru.t1.consulting.talentforce.utils.extentions.UiTestExtension.idRoleAutoRecruiter;


@Ui
@Owner("slavrentev")
@TmsLink("HRCRM-9293")
@Priority(PriorityLevel.HIGH)
@Epic("Проверка кандидатов")
@Feature("Проверка HR")
@DisplayName("Проверка информации в анкете кадров")
public class CheckInfoInQuestionnaireHrTest extends BaseTest {

    private UserModel user;
    private CandidateModel candidate;
    private VacancyModel vacancy;

    @BeforeEach
    @Step("Подготовка тестовых данных")
    public void setUp() {
        user = userManager.createUser(idRoleAutoRecruiter);
        candidate = candidateManager.createCandidate();
        vacancy = vacancyManager.createVacancy();
        new CandidateVacancyApi(user).addCandidateToVacancy(candidate.getId(), vacancy.getId());
        candidateManager.setStage(candidate, vacancy, SECURITY_SERVICE);
        String idQuestionnaire = candidateManager.createHRQuestionnaire(candidate.getId(), vacancy.getId(), FILLING_OUT, user.getId());
        openPage(user, CandidateQuestionnaireDetailViewPage.class, idQuestionnaire);
    }

    @AfterEach
    @Step("Удаление тестовых данных ")
    public void cleanUp() {
        userManager.deleteUser(user);
        candidateManager.deleteCandidate(candidate);
        vacancyManager.deleteVacancy(vacancy);
    }


    @Test
    @AllureId("870")
    @DisplayName("ТК. Проверка информации в анкете HR")
    public void checkInformationInQuestionnaireCard() {
        page(CandidateQuestionnaireDetailViewPage.class)
                .checkValueFieldQuestionnaire("Кандидат:", candidate.getName(), MAIN_INFORMATION)
                .checkValueFieldQuestionnaire("Статус кадры:", FILLING_OUT.getName(), MAIN_INFORMATION)
                .checkValueFieldQuestionnaire("Дата создания заявки:", sql.getDateCreateFromLKKQuestionnaire(candidate.getId()), MAIN_INFORMATION)
                .checkValueFieldQuestionnaire("Вакансия:", vacancy.getName(), MAIN_INFORMATION)
                .checkValueFieldQuestionnaire("Форма оформления:", sql.getSQLCandidates().getLayoutForm(candidate.getId(), vacancy.getId(), true), MAIN_INFORMATION);
    }
}
