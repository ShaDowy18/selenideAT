package ru.t1.consulting.talentforce.tests.ui.candidates.candidateCard.stageBlock;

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
import ru.t1.consulting.talentforce.pages.elements.modalwindows.ReturnFromRejectStageModalWindow;
import ru.t1.consulting.talentforce.pages.elements.tabs.candidates.SelectionStageCandidateTab;
import ru.t1.consulting.talentforce.tests.BaseTest;
import ru.t1.consulting.talentforce.utils.annotation.Priority;
import ru.t1.consulting.talentforce.utils.annotation.PriorityLevel;
import ru.t1.consulting.talentforce.utils.annotation.Ui;
import ru.t1.consulting.talentforce.utils.extentions.UiTestExtension;

import static com.codeborne.selenide.Selenide.page;
import static com.codeborne.selenide.Selenide.refresh;
import static io.qameta.allure.Allure.step;
import static ru.t1.consulting.talentforce.steps.LoginSteps.openPage;
import static ru.t1.consulting.talentforce.testdata.entitiesManager.CandidateManager.SelectionStage.*;

@Ui
@Owner("atsurupa")
@TmsLink("HRCRM-1816")
@Priority(PriorityLevel.LOW)
@Epic("Кандидаты")
@Feature("Карточка кандидата")
@DisplayName("Этапы подбора")
@Story("Возвращение кандидата с этапа \"Отказ\"")
public class ReturnFromRejectionStageTest extends BaseTest {

    private CandidateModel candidate;
    private UserModel user;
    private VacancyModel vacancy;

    @BeforeEach
    public void setUp() {
        step("Подготовка ТД", () -> {
            user = userManager.createUser(UiTestExtension.idRoleAutoRecruiter);
            candidate = candidateManager.createCandidate(user);
            vacancy = vacancyManager.createVacancy(user);
            new CandidateVacancyApi(user).addCandidateToVacancy(candidate.getId(), vacancy.getId());
            candidateManager.setStage(candidate, vacancy, REJECTION);
        });
    }

    @AfterEach
    public void cleanTD() {
        userManager.deleteUser(user);
        candidateManager.deleteCandidate(candidate);
        vacancyManager.deleteVacancy(vacancy);
    }

    @Test
    @AllureId("622")
    @DisplayName("ТК. Возвращение кандидата с этапа \"Отказ\"")
    public void returnFromRejectionStage() {
        openPage(user, CandidateViewPage.class, candidate.getId())
                .openSelectionStagesPanel()
                .openStagesOnVacancy(vacancy)
                .checkCurrentStage(REJECTION)
//                .checkStageIsClickable(EXIT_PREPARATION, false) //todo уточняется у аналитиков, актуально ли
                .goToStep(CUSTOMER_RESUME, ReturnFromRejectStageModalWindow.class)
                .chooseSubMenu("Возврат кандидата из отказа")
                .fillingReturnReason("Передумал");
        refresh();
        page(SelectionStageCandidateTab.class)
                .openStagesOnVacancy(vacancy)
                .checkCurrentStage(CUSTOMER_RESUME)
                .checkDoneStage(PHONE_INTERVIEW, true);
    }
}
