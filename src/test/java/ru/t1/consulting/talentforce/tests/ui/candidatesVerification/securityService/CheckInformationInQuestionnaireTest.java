package ru.t1.consulting.talentforce.tests.ui.candidatesVerification.securityService;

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

import static com.codeborne.selenide.Selenide.page;
import static io.qameta.allure.Allure.step;
import static ru.t1.consulting.talentforce.pages.candidateQuestionnaire.CandidateQuestionnaireDetailViewPage.BlockName.MAIN_INFORMATION;
import static ru.t1.consulting.talentforce.pages.candidateQuestionnaire.CandidateQuestionnaireDetailViewPage.BlockName.PERSONAL_DATA;
import static ru.t1.consulting.talentforce.pages.candidatesVerification.BoardVerificationStagesPage.BoardsPages.SECURITY;
import static ru.t1.consulting.talentforce.steps.LoginSteps.openPage;
import static ru.t1.consulting.talentforce.testdata.entitiesManager.CandidateManager.VerificationStage.PENDING_VERIFICATION;


@Ui
@Owner("slavrentev")
@TmsLink("HRCRM-3112")
@Priority(PriorityLevel.HIGH)
@Epic("Проверка кандидатов")
@Feature("Проверка СБ")
@DisplayName("Проверка информации в анкете СБ")
public class CheckInformationInQuestionnaireTest extends BaseTest {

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
        step("Создание анкеты в статусе \"Ожидает проверки\"", () ->
                candidateManager.setStageCandidateQuestionnaire(idQuestionnaire, PENDING_VERIFICATION)
        );
        openPage(user, CandidateQuestionnaireDetailViewPage.class, idQuestionnaire);
    }

    @AfterEach
    @Step("Удаление тестовых данных")
    void cleanUp() {
        userManager.deleteUser(user);
        vacancyManager.deleteVacancy(vacancy);
        candidateManager.deleteCandidate(candidate);
    }


    @Test
    @AllureId("403")
    @DisplayName("ТК. Проверка информации в карточке анкеты СБ")
    public void checkInformationInSBQuestionnaireCard() {
        step("Проверить основную информацию", () ->
                page(CandidateQuestionnaireDetailViewPage.class)
                        .checkValueFieldQuestionnaire("Кандидат:", candidate.getName(), MAIN_INFORMATION)
                        .checkValueFieldQuestionnaire("Этап проверки СБ:", PENDING_VERIFICATION.getName(), MAIN_INFORMATION)
                        .checkValueFieldQuestionnaire("Дата создания заявки:", sql.getDateCreateFromLKKQuestionnaire(candidate.getId()), MAIN_INFORMATION)
                        .checkValueFieldQuestionnaire("Вакансия:", vacancy.getName(), MAIN_INFORMATION)
                        .checkValueFieldQuestionnaire("Форма оформления:", sql.getSQLCandidates().getLayoutForm(candidate.getId(), vacancy.getId(), true), MAIN_INFORMATION)
        );
        step("Проверить ответы в анкете", () -> {
            page(CandidateQuestionnaireDetailViewPage.class)
                    .checkValueFieldQuestionnaire("Фамилия", candidate.getLast_name(), PERSONAL_DATA)
                    .checkValueFieldQuestionnaire("Имя", candidate.getFirst_name(), PERSONAL_DATA)
                    .checkValueFieldQuestionnaire("Отчество", candidate.getMiddle_name(), PERSONAL_DATA);
        });
    }
}
