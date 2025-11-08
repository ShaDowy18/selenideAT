package ru.t1.consulting.talentforce.tests.ui.vacancies.vacancyPositions;

import com.codeborne.selenide.Selenide;
import io.qameta.allure.*;
import org.assertj.core.api.SoftAssertions;
import org.junit.jupiter.api.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import ru.t1.consulting.talentforce.db.model.CandidateModel;
import ru.t1.consulting.talentforce.db.model.UserModel;
import ru.t1.consulting.talentforce.db.model.VacancyModel;
import ru.t1.consulting.talentforce.pages.elements.modalwindows.vacancy.EditPositionModalWindow;
import ru.t1.consulting.talentforce.pages.elements.tabs.vacancy.DescriptionTab;
import ru.t1.consulting.talentforce.pages.vacancies.VacancyAttachmentPage;
import ru.t1.consulting.talentforce.pages.vacancies.VacancyViewPage;
import ru.t1.consulting.talentforce.testdata.entitiesManager.CandidateManager;
import ru.t1.consulting.talentforce.testdata.entitiesManager.VacancyManager;
import ru.t1.consulting.talentforce.tests.BaseTest;
import ru.t1.consulting.talentforce.utils.annotation.Priority;
import ru.t1.consulting.talentforce.utils.annotation.PriorityLevel;
import ru.t1.consulting.talentforce.utils.annotation.Ui;
import ru.t1.consulting.talentforce.utils.extentions.UiTestExtension;

import java.util.List;
import java.util.stream.Stream;

import static com.codeborne.selenide.Selenide.page;
import static io.qameta.allure.Allure.step;
import static org.assertj.core.api.Assertions.assertThat;
import static ru.t1.consulting.talentforce.pages.elements.tabs.vacancy.DescriptionTab.DescriptionFields.COUNT_POSITION;
import static ru.t1.consulting.talentforce.pages.vacancies.VacancyViewPage.AdditionalAction.OPEN_POSITION;
import static ru.t1.consulting.talentforce.pages.vacancies.VacancyViewPage.VacancyButton.ATTACH_CANDIDATE_BUTTON;
import static ru.t1.consulting.talentforce.steps.LoginSteps.openPage;
import static ru.t1.consulting.talentforce.testdata.entitiesManager.VacancyManager.VacancyStatus.*;

@Ui
@Owner("slavrentev")
@TmsLink("HRCRM-7024")
@Priority(PriorityLevel.HIGH)
@Epic("Вакансии")
@Feature("Позиции по вакансии")
@DisplayName("Проверка перевода позиций в статус \"cancelled\"")
public class TransferOfPositionToCancelledStatusTest extends BaseTest {

    private VacancyModel vacancy;
    private UserModel user;

    static Stream<VacancyManager.VacancyStatus> argsProviderFactory() {
        return Stream.of(CLOSED, CANCELED);
    }

    @BeforeEach
    @Step("Подготовка тестовых данных")
    public void setUp() {
        user = userManager.createUser(UiTestExtension.idRoleAutoRecruiter);
    }

    @AfterEach
    @Step("Удаление тестовых данных")
    public void cleanUp() {
        userManager.deleteUser(user);
    }

    @Test
    @AllureId("726")
    @Tag("Smoke")
    @DisplayName("ТК1. Отмена позиций")
    public void cancelledStatusWhenCancelingPosition() {
        step("Подготовка тестовых данных", () -> {
            vacancy = vacancyManager.createVacancy(OPEN, user, 2);
            step("Проверка позиций", () -> {
                List<String> vacancyPositions = sql.getSQLVacancies().getVacancyPositionStatus(vacancy.getId());
                SoftAssertions softAssertions = new SoftAssertions();
                softAssertions.assertThat(vacancyPositions.size()).isEqualTo(2);
                softAssertions.assertThat(vacancyPositions.get(0)).isEqualTo("opened");
                softAssertions.assertThat(vacancyPositions.get(1)).isEqualTo("opened");
                softAssertions.assertAll();
            });
        });
        openPage(user, VacancyViewPage.class, vacancy.getId())
                .selectAction(VacancyViewPage.AdditionalAction.CANCEL_POSITION, EditPositionModalWindow.class)
                .inputCount(1)
                .clickButton("Ок");
        page(VacancyViewPage.class).goToTab(DescriptionTab.class)
                .checkValue(COUNT_POSITION, 1);
        Selenide.sleep(1000);
        step("Проверить позиции в таблице \"hrpac_vacancy_positions\"", () -> {
            List<String> vacancyPositions = sql.getSQLVacancies().getVacancyPositionStatus(vacancy.getId());
            SoftAssertions softAssertions = new SoftAssertions();
            softAssertions.assertThat(vacancyPositions.size()).isEqualTo(2);
            softAssertions.assertThat(vacancyPositions.get(0)).isEqualTo("cancelled");
            softAssertions.assertThat(vacancyPositions.get(1)).isEqualTo("opened");
            softAssertions.assertAll();
        });
    }

    @ParameterizedTest(name = "статус \"{0}\"")
    @AllureId("716")
    @Tag("Smoke")
    @MethodSource("argsProviderFactory")
    @DisplayName("ТК2. Перевод вакансии из статуса \"Открыта\" в ")
    public void cancelledStatusWhenTransferVacancyFromOpenToClosedStatusTest(VacancyManager.VacancyStatus status) {
        step("Подготовка тестовых данных", () -> {
            vacancy = vacancyManager.createVacancy(OPEN, user);
            CandidateModel candidate = candidateManager.createCandidate();
            openPage(user, VacancyViewPage.class, vacancy.getId())
                    .selectAction(OPEN_POSITION, EditPositionModalWindow.class)
                    .inputCount(1)
                    .clickButton("Ок");
            page(VacancyViewPage.class)
                    .clickButton(ATTACH_CANDIDATE_BUTTON, VacancyAttachmentPage.class)
                    .inputSearch(candidate.getName())
                    .getCandidateTable()
                    .selectRow(candidate.getName());
            candidateManager.addCandidateToVacancyOnStage(candidate, vacancy, CandidateManager.SelectionStage.APPROVED);
            step("Проверка позиций", () -> {
                List<String> vacancyPositions = sql.getSQLVacancies().getVacancyPositionStatus(vacancy.getId());
                SoftAssertions softAssertions = new SoftAssertions();
                softAssertions.assertThat(vacancyPositions.get(0)).isEqualTo("opened");
                softAssertions.assertThat(vacancyPositions.get(1)).isEqualTo("closed");
                softAssertions.assertAll();
            });
        });
        openPage(VacancyViewPage.class, vacancy.getId())
                .changeStatus(status)
                .checkStatus(status, false);
        step("Проверить позиции в таблице \"hrpac_vacancy_positions\"", () -> {
            Selenide.sleep(2000);
            List<String> vacancyPositions = sql.getSQLVacancies().getVacancyPositionStatus(vacancy.getId());
            SoftAssertions softAssertions = new SoftAssertions();
            softAssertions.assertThat(vacancyPositions.get(0)).isEqualTo("cancelled");
            softAssertions.assertThat(vacancyPositions.get(1)).isEqualTo("closed");
            softAssertions.assertAll();
        });
    }

    @ParameterizedTest(name = "статус \"{0}\"")
    @AllureId("785")
    @Tag("Smoke")
    @MethodSource("argsProviderFactory")
    @DisplayName("ТК3. Перевод вакансии из статуса \"На паузе\" в ")
    public void cancelledStatusWhenTransferVacancyFromOnPauseToClosedStatusTest(VacancyManager.VacancyStatus status) {
        step("Подготовка тестовых данных", () -> {
            vacancy = vacancyManager.createVacancy();
            openPage(user, VacancyViewPage.class, vacancy.getId())
                    .changeStatus(ON_PAUSE);
            Selenide.sleep(2000);
            step("Проверка позиций", () -> {
                List<String> vacancyPositions = sql.getSQLVacancies().getVacancyPositionStatus(vacancy.getId());
                SoftAssertions softAssertions = new SoftAssertions();
                softAssertions.assertThat(vacancyPositions.size()).isEqualTo(1);
                softAssertions.assertThat(vacancyPositions.get(0)).isEqualTo("paused");
                softAssertions.assertAll();
            });
        });
        page(VacancyViewPage.class)
                .changeStatus(status);
        step("Проверить позиции в таблице \"hrpac_vacancy_positions\"", () -> {
            Selenide.sleep(2000);
            List<String> vacancyPositions = sql.getSQLVacancies().getVacancyPositionStatus(vacancy.getId());
            assertThat(vacancyPositions.get(0)).isEqualTo("cancelled");
        });
    }
}
