package ru.t1.consulting.talentforce.tests.ui.candidates.candidateCard.stageBlock;

import io.qameta.allure.*;
import org.junit.jupiter.api.*;
import ru.t1.consulting.talentforce.api.service.candidate.CandidateVacancyApi;
import ru.t1.consulting.talentforce.db.model.CandidateModel;
import ru.t1.consulting.talentforce.db.model.UserModel;
import ru.t1.consulting.talentforce.db.model.VacancyModel;
import ru.t1.consulting.talentforce.pages.candidates.CandidateViewPage;
import ru.t1.consulting.talentforce.tests.BaseTest;
import ru.t1.consulting.talentforce.utils.annotation.Priority;
import ru.t1.consulting.talentforce.utils.annotation.PriorityLevel;
import ru.t1.consulting.talentforce.utils.annotation.Ui;

import static com.codeborne.selenide.Selenide.page;
import static com.codeborne.selenide.Selenide.refresh;
import static io.qameta.allure.Allure.step;
import static ru.t1.consulting.talentforce.steps.LoginSteps.openPage;
import static ru.t1.consulting.talentforce.testdata.entitiesManager.CandidateManager.SelectionStage.PHONE_INTERVIEW;
import static ru.t1.consulting.talentforce.utils.extentions.UiTestExtension.idRoleAutoRecruiter;

@Ui
@Owner("atsurupa")
@TmsLink("HRCRM-1772")
@Priority(PriorityLevel.MEDIUM)
@Epic("Кандидаты")
@Feature("Карточка кандидата")
@DisplayName("Открепление кандидата от вакансии")
public class DetachingCandidateFromVacancyTest extends BaseTest {

    private UserModel user;
    private CandidateModel candidate;
    private VacancyModel vacancy;

    @BeforeEach
    public void prepareTD() {
        user = userManager.createUser(idRoleAutoRecruiter);
        candidate = candidateManager.createCandidate(user);
        vacancy = vacancyManager.createVacancy(user);
        new CandidateVacancyApi(user).addCandidateToVacancy(candidate.getId(), vacancy.getId());
    }

    @AfterEach
    public void deleteTD() {
        candidateManager.deleteCandidate(candidate);
        vacancyManager.deleteVacancy(vacancy);
        userManager.deleteUser(user);
    }

    @Test
    @AllureId("617")
    @Tag("Smoke")
    @DisplayName("ТК1. Кандидат на этапе = \"Добавлен\"")
    public void stageAdded() {
        openPage(user, CandidateViewPage.class, candidate.getId())
                .openSelectionStagesPanel()
                .openStagesOnVacancy(vacancy)
                .checkDetachFromVacancyButton(true)
                .clickDetachFromVacancy(vacancy)
                .clickButton("Ок");
        refresh();
        page(CandidateViewPage.class)
                .openSelectionStagesPanel()
                .checkAbsenceOfVacancy();
    }

    @Test
    @AllureId("522")
    @DisplayName("ТК2. Кандидат на этапе != \"Добавлен\"")
    public void stageNotAdded() {
        step("Подготовка ТД - перевод кандидата на этапе \"Телефонное интервью\"", () ->
                candidateManager.setStage(candidate, vacancy, PHONE_INTERVIEW));
        openPage(user, CandidateViewPage.class, candidate.getId())
                .openSelectionStagesPanel()
                .openStagesOnVacancy(vacancy)
                .checkDetachFromVacancyButton(false);
    }


}
