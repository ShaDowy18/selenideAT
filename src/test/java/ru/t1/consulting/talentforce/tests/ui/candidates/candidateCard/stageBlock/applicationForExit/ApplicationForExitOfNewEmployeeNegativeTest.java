package ru.t1.consulting.talentforce.tests.ui.candidates.candidateCard.stageBlock.applicationForExit;

import io.qameta.allure.*;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import ru.t1.consulting.talentforce.api.service.candidate.CandidateVacancyApi;
import ru.t1.consulting.talentforce.db.model.CandidateModel;
import ru.t1.consulting.talentforce.db.model.UserModel;
import ru.t1.consulting.talentforce.db.model.VacancyModel;
import ru.t1.consulting.talentforce.pages.candidates.CandidateViewPage;
import ru.t1.consulting.talentforce.pages.elements.modalwindows.candidates.WorkPreparationModalWindow;
import ru.t1.consulting.talentforce.pages.elements.tabs.candidates.SelectionStageCandidateTab;
import ru.t1.consulting.talentforce.tests.BaseTest;
import ru.t1.consulting.talentforce.utils.annotation.Priority;
import ru.t1.consulting.talentforce.utils.annotation.PriorityLevel;
import ru.t1.consulting.talentforce.utils.annotation.Ui;
import ru.t1.consulting.talentforce.utils.extentions.UiTestExtension;

import static com.codeborne.selenide.Selenide.page;
import static io.qameta.allure.Allure.step;
import static ru.t1.consulting.talentforce.steps.LoginSteps.openPage;
import static ru.t1.consulting.talentforce.testdata.entitiesManager.CandidateManager.SelectionStage.EXIT_PREPARATION;
import static ru.t1.consulting.talentforce.testdata.entitiesManager.CandidateManager.SelectionStage.SECURITY_SERVICE;

@Ui
@TmsLink("HRCRM-1916")
@Priority(PriorityLevel.MEDIUM)
@Epic("Кандидаты")
@Feature("Карточка кандидата")
@DisplayName("Этапы подбора")
@Story("Негативные проверки. Заявка на выход нового сотрудника")
public class ApplicationForExitOfNewEmployeeNegativeTest extends BaseTest {

    private CandidateModel candidate;
    private UserModel user;
    private VacancyModel vacancy;

    @BeforeEach
    public void prepareTestData() {
        step("Подготовка ТД", () -> {
            user = userManager.createUser(UiTestExtension.idRoleAutoRecruiter);
            candidate = candidateManager.createCandidate();
            vacancy = vacancyManager.createVacancy();
            new CandidateVacancyApi(user).addCandidateToVacancy(candidate.getId(), vacancy.getId());
            candidateManager.setStage(candidate, vacancy, SECURITY_SERVICE);
        });
    }

    @AfterEach
    public void deleteWorkflow() {
        vacancyManager.deleteVacancy(vacancy);
        candidateManager.deleteCandidate(candidate);
        userManager.deleteUser(user);
    }

    @Test
    @AllureId("628")
    @Issue("HRCRM-4927") //Отображается информационное сообщение для поля "Дата окончания договора"
    @DisplayName("ТК. Проверка негативных значений в заявке на выход нового сотрудника")
    public void negativeVerificationWorkPreparation() {
        openPage(user, CandidateViewPage.class, candidate.getId())
                .openSelectionStagesPanel()
                .openStagesOnVacancy(vacancy)
                .goToStage(EXIT_PREPARATION, WorkPreparationModalWindow.class)
                .setFormRegistration("Договор ГПХ")
                .deleteValueAllEditableFields()
                .checkTextErrorDifferentDate()
                .checkTextErrorWrongPhoneNumber()
                .clickCancel();
        page(SelectionStageCandidateTab.StageBlock.class)
                .checkCurrentStage(SECURITY_SERVICE);
    }
}
