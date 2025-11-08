package ru.t1.consulting.talentforce.tests.ui.candidates.candidateCard.stageBlock;

import io.qameta.allure.*;
import org.junit.jupiter.api.*;
import ru.t1.consulting.talentforce.api.service.candidate.CandidateVacancyApi;
import ru.t1.consulting.talentforce.db.model.CandidateModel;
import ru.t1.consulting.talentforce.db.model.UserModel;
import ru.t1.consulting.talentforce.db.model.VacancyModel;
import ru.t1.consulting.talentforce.pages.candidates.CandidateViewPage;
import ru.t1.consulting.talentforce.pages.elements.tabs.candidates.SelectionStageCandidateTab;
import ru.t1.consulting.talentforce.tests.BaseTest;
import ru.t1.consulting.talentforce.utils.annotation.Priority;
import ru.t1.consulting.talentforce.utils.annotation.PriorityLevel;
import ru.t1.consulting.talentforce.utils.annotation.Ui;
import ru.t1.consulting.talentforce.utils.extentions.UiTestExtension;

import static io.qameta.allure.Allure.step;
import static ru.t1.consulting.talentforce.steps.LoginSteps.openPage;
import static ru.t1.consulting.talentforce.testdata.entitiesManager.CandidateManager.SelectionStage.ADDED;
import static ru.t1.consulting.talentforce.testdata.entitiesManager.CandidateManager.SelectionStage.CUSTOMER_RESUME;

@Ui
@Owner("atsurupa")
@TmsLink("HRCRM-1158")
@Priority(PriorityLevel.VERY_HIGH)
@Epic("Кандидаты")
@Feature("Карточка кандидата")
@DisplayName("Этапы подбора")
@Story("Смена этапа подбора")
public class ChangingSelectionStageTest extends BaseTest {

    private UserModel user;
    private CandidateModel candidate;
    private VacancyModel vacancy;

    @BeforeEach
    void setUp() {
        step("Подготовка тестовых данных", () -> {
            user = userManager.createUser(UiTestExtension.idRoleAutoRecruiter);
            candidate = candidateManager.createCandidate();
            vacancy = vacancyManager.createVacancy();
            new CandidateVacancyApi().addCandidateToVacancy(user, candidate.getId(), vacancy.getId());
        });
    }

    @AfterEach
    public void deleteTD() {
        userManager.deleteUser(user);
        candidateManager.deleteCandidate(candidate);
        vacancyManager.deleteVacancy(vacancy);
    }

    //todo неплохо бы параметризировать тест и делать один перевод с разных стадий
    //todo неплохо бы прроверить через БД или АПИ, что стадия корректная

    @Test
    @AllureId("593")
    @Tag("Smoke")
    @DisplayName("ТК. Смена этапа подбора")
    public void changingSelectionStage() {
        openPage(user, CandidateViewPage.class, candidate.getId())
                .openSelectionStagesPanel()
                .openStagesOnVacancy(vacancy)
                .goToStage(CUSTOMER_RESUME, SelectionStageCandidateTab.StageBlock.class)
                .checkCurrentStage(CUSTOMER_RESUME)
                .goToStage(ADDED, SelectionStageCandidateTab.StageBlock.class)
                .checkCurrentStage(ADDED);
    }

}
