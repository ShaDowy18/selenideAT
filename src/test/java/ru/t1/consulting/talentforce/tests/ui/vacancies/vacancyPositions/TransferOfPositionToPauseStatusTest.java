package ru.t1.consulting.talentforce.tests.ui.vacancies.vacancyPositions;

import com.codeborne.selenide.Selenide;
import io.qameta.allure.*;
import org.assertj.core.api.SoftAssertions;
import org.junit.jupiter.api.*;
import ru.t1.consulting.talentforce.api.service.candidate.CandidateVacancyApi;
import ru.t1.consulting.talentforce.db.model.CandidateModel;
import ru.t1.consulting.talentforce.db.model.UserModel;
import ru.t1.consulting.talentforce.db.model.VacancyModel;
import ru.t1.consulting.talentforce.pages.vacancies.VacancyViewPage;
import ru.t1.consulting.talentforce.testdata.entitiesManager.CandidateManager;
import ru.t1.consulting.talentforce.tests.BaseTest;
import ru.t1.consulting.talentforce.utils.annotation.Priority;
import ru.t1.consulting.talentforce.utils.annotation.PriorityLevel;
import ru.t1.consulting.talentforce.utils.annotation.Ui;
import ru.t1.consulting.talentforce.utils.extentions.UiTestExtension;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static ru.t1.consulting.talentforce.steps.LoginSteps.openPage;
import static ru.t1.consulting.talentforce.testdata.entitiesManager.VacancyManager.VacancyStatus.ON_PAUSE;
import static ru.t1.consulting.talentforce.testdata.entitiesManager.VacancyManager.VacancyStatus.OPEN;

@Ui
@Owner("slavrentev")
@TmsLink("HRCRM-7056")
@Priority(PriorityLevel.HIGH)
@Epic("Вакансии")
@Feature("Позиции по вакансии")
@DisplayName("Проверка перевода позиций в статус \"paused\"")
public class TransferOfPositionToPauseStatusTest extends BaseTest {

    private VacancyModel vacancy;
    private UserModel user;
    private CandidateModel candidate;

    @BeforeEach
    @Step("Подготовка тестовых данных")
    public void setUp() {
        user = userManager.createUser(UiTestExtension.idRoleAutoRecruiter);
        vacancy = vacancyManager.createVacancy(OPEN, user, 3);
        vacancyManager.cancelPositionVacancy(vacancy.getId(), user.getId(), 1);
        candidate = candidateManager.createCandidate();
        new CandidateVacancyApi(user).addCandidateToVacancy(candidate.getId(), vacancy.getId());
        candidateManager.setStage(candidate, vacancy, CandidateManager.SelectionStage.APPROVED);
        vacancyManager.cancelPositionVacancy(vacancy.getId(), user.getId(), 1);
        List<String> vacancyPositions = sql.getSQLVacancies().getVacancyPositionStatus(vacancy.getId());
        SoftAssertions softAssertions = new SoftAssertions();
        assertThat(vacancyPositions.size()).isEqualTo(3);
        softAssertions.assertThat(vacancyPositions.get(0)).isEqualTo("cancelled");
        softAssertions.assertThat(vacancyPositions.get(1)).isEqualTo("opened");
        softAssertions.assertThat(vacancyPositions.get(2)).isEqualTo("closed");
        softAssertions.assertAll();
    }

    @AfterEach
    @Step("Удаление тестовых данных")
    public void cleanUp() {
        userManager.deleteUser(user);
        vacancyManager.deleteVacancy(vacancy);
        candidateManager.deleteCandidate(candidate);
    }

    @Test
    @AllureId("728")
    @Tag("Smoke")
    @DisplayName("ТК. Перевод вакансии в статус \"На паузе\"")
    public void transferOfPositionToPauseStatus() {
        openPage(user, VacancyViewPage.class, vacancy.getId())
                .changeStatus(ON_PAUSE)
                .checkStatus(ON_PAUSE, true);
        Selenide.sleep(2000);
        List<String> vacancyPositions = sql.getSQLVacancies().getVacancyPositionStatus(vacancy.getId());
        SoftAssertions softAssertions = new SoftAssertions();
        softAssertions.assertThat(vacancyPositions.size()).isEqualTo(3);
        softAssertions.assertThat(vacancyPositions.get(0)).isEqualTo("cancelled");
        softAssertions.assertThat(vacancyPositions.get(1)).isEqualTo("paused");
        softAssertions.assertThat(vacancyPositions.get(2)).isEqualTo("closed");
        softAssertions.assertAll();
    }
}
