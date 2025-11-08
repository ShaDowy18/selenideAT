package ru.t1.consulting.talentforce.tests.ui.vacancies.vacancyPositions;

import io.qameta.allure.*;
import org.assertj.core.api.SoftAssertions;
import org.junit.jupiter.api.*;
import ru.t1.consulting.talentforce.db.model.CandidateModel;
import ru.t1.consulting.talentforce.db.model.UserModel;
import ru.t1.consulting.talentforce.db.model.VacancyModel;
import ru.t1.consulting.talentforce.pages.candidates.CandidateViewPage;
import ru.t1.consulting.talentforce.pages.elements.tabs.candidates.SelectionStageCandidateTab;
import ru.t1.consulting.talentforce.tests.BaseTest;
import ru.t1.consulting.talentforce.utils.annotation.Priority;
import ru.t1.consulting.talentforce.utils.annotation.PriorityLevel;
import ru.t1.consulting.talentforce.utils.annotation.Ui;

import java.util.List;

import static io.qameta.allure.Allure.step;
import static org.assertj.core.api.Assertions.assertThat;
import static ru.t1.consulting.talentforce.steps.LoginSteps.openPage;
import static ru.t1.consulting.talentforce.testdata.entitiesManager.CandidateManager.SelectionStage.APPROVED;
import static ru.t1.consulting.talentforce.testdata.entitiesManager.CandidateManager.SelectionStage.EXIT_PREPARATION;
import static ru.t1.consulting.talentforce.utils.extentions.UiTestExtension.idRoleAutoRecruiter;

@Ui
@Owner("slavrentev")
@TmsLink("HRCRM-7054")
@Priority(PriorityLevel.HIGH)
@Epic("Вакансии")
@Feature("Позиции по вакансии")
@DisplayName("Проверка перевода позиций в статус \"closed\" ")
public class TransferOfPositionToClosedStatusWhenAcceptingCandidateTest extends BaseTest {

    private VacancyModel vacancy;
    private CandidateModel candidate;
    private UserModel user;

    @BeforeEach
    @Step("Подготовка тестовых данных")
    public void setUp() {
        user = userManager.createUser(idRoleAutoRecruiter);
        vacancy = vacancyManager.createVacancy(2);
        candidate = candidateManager.createCandidate();
        candidateManager.addCandidateToVacancyOnStage(candidate, vacancy, EXIT_PREPARATION);
        List<String> vacancyPositions = sql.getSQLVacancies().getVacancyPositionStatus(vacancy.getId());
        assertThat(vacancyPositions.size()).isEqualTo(2);
        assertThat(vacancyPositions.get(0)).isEqualTo("opened");
        assertThat(vacancyPositions.get(1)).isEqualTo("opened");
    }

    @AfterEach
    @Step("Удаление тестовых данных")
    public void cleanUp() {
        vacancyManager.deleteVacancy(vacancy);
        candidateManager.deleteCandidate(candidate);
        userManager.deleteUser(user);
    }

    @Test
    @AllureId("729")
    @Tag("Smoke")
    @DisplayName("ТК. Перевод кандидата на этап \"Принят\"")
    public void transferOfPositionToClosedStatusWhenAcceptingCandidate() {
        openPage(user, CandidateViewPage.class, candidate.getId())
                .openSelectionStagesPanel()
                .openStagesOnVacancy(vacancy)
                .goToStage(APPROVED, SelectionStageCandidateTab.StageBlock.class);
        step("Проверить статусы позиций вакансии в таблице hrpac_vacancy_positions", () -> {
            List<String> vacancyPositions = sql.getSQLVacancies().getVacancyPositionStatus(vacancy.getId());
            SoftAssertions softAssertions = new SoftAssertions();
            softAssertions.assertThat(vacancyPositions.size()).isEqualTo(2);
            softAssertions.assertThat(vacancyPositions.get(0)).isEqualTo("opened");
            softAssertions.assertThat(vacancyPositions.get(1)).isEqualTo("closed");
            softAssertions.assertAll();
        });
        step("Проверить значение candidate_id hrpac_vacancy_positions", () -> {
            assertThat(sql.getSQLCandidates().getVacancyPositionCandidateId(vacancy.getId()).get(0)).isEqualTo(candidate.getId());
        });
    }
}
