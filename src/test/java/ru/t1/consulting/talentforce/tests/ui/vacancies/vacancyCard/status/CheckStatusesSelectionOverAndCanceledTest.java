package ru.t1.consulting.talentforce.tests.ui.vacancies.vacancyCard.status;

import io.qameta.allure.*;
import org.junit.jupiter.api.*;
import ru.t1.consulting.talentforce.api.service.candidate.CandidateVacancyApi;
import ru.t1.consulting.talentforce.db.model.CandidateModel;
import ru.t1.consulting.talentforce.db.model.UserModel;
import ru.t1.consulting.talentforce.db.model.VacancyModel;
import ru.t1.consulting.talentforce.pages.candidates.CandidateViewPage;
import ru.t1.consulting.talentforce.pages.elements.modalwindows.vacancy.EditPositionModalWindow;
import ru.t1.consulting.talentforce.pages.elements.tabs.candidates.SelectionStageCandidateTab;
import ru.t1.consulting.talentforce.pages.elements.tabs.vacancy.DescriptionTab;
import ru.t1.consulting.talentforce.pages.vacancies.VacancyViewPage;
import ru.t1.consulting.talentforce.tests.BaseTest;
import ru.t1.consulting.talentforce.utils.annotation.Priority;
import ru.t1.consulting.talentforce.utils.annotation.PriorityLevel;
import ru.t1.consulting.talentforce.utils.annotation.Ui;

import static com.codeborne.selenide.Selenide.page;
import static com.codeborne.selenide.Selenide.sleep;
import static ru.t1.consulting.talentforce.pages.elements.tabs.vacancy.DescriptionTab.DescriptionFields.COUNT_POSITION;
import static ru.t1.consulting.talentforce.steps.LoginSteps.openPage;
import static ru.t1.consulting.talentforce.testdata.entitiesManager.CandidateManager.SelectionStage.APPROVED;
import static ru.t1.consulting.talentforce.testdata.entitiesManager.CandidateManager.SelectionStage.EXIT_PREPARATION;
import static ru.t1.consulting.talentforce.testdata.entitiesManager.VacancyManager.VacancyStatus.*;
import static ru.t1.consulting.talentforce.utils.extentions.UiTestExtension.idRoleAutoRecruiter;

@Ui
@Owner("slavrentev")
@TmsLink("HRCRM-1815")
@Priority(PriorityLevel.HIGH)
@Epic("Вакансии")
@Feature("Карточка вакансии")
@DisplayName("Статус вакансии")
@Story("Проверка статусов \"Подбор окончен\" и \"Отменена\"")
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
public class CheckStatusesSelectionOverAndCanceledTest extends BaseTest {

    private VacancyModel vacancy;
    private CandidateModel candidate;
    private UserModel user;

    @BeforeEach
    @Step("Подготовка тестовых данных")
    void setUp() {
        user = userManager.createUser(idRoleAutoRecruiter);
        candidate = candidateManager.createCandidate(user);
        vacancy = vacancyManager.createVacancy();
    }

    @AfterEach
    @Step("Удаление тестовых данных")
    public void cleanUp() {
        userManager.deleteUser(user);
        candidateManager.deleteCandidate(candidate);
        vacancyManager.deleteVacancy(vacancy);
    }

    @Test
    @AllureId("621")
    @Tag("Smoke")
    @DisplayName("ТК1. Перевод кандидата на этап \"Принят\"")
    public void transferToStageApproved() {
        new CandidateVacancyApi(user).addCandidateToVacancy(candidate.getId(), vacancy.getId());
        candidateManager.setStage(candidate, vacancy, EXIT_PREPARATION);
        openPage(user, CandidateViewPage.class, candidate.getId())
                .openSelectionStagesPanel()
                .openStagesOnVacancy(vacancy)
                .goToStage(APPROVED, SelectionStageCandidateTab.StageBlock.class);
        openPage(VacancyViewPage.class, vacancy.getId())
                .checkStatus(RECRUITING_OVER, true);
    }

    @Test
    @AllureId("529")
    @DisplayName("ТК2. К вакансии привязан один или более кандидатов, находящихся на этапе \"Принят\"")
    public void recruitmentOverStatusCancelingPosition() {
        vacancyManager.deleteVacancy(vacancy);
        vacancy = vacancyManager.createVacancy(OPEN, user, 2);
        candidateManager.addCandidateToVacancyOnStage(candidate, vacancy, APPROVED);
        openPage(user, VacancyViewPage.class, vacancy.getId())
                .goToTab(DescriptionTab.class)
                .checkValue(COUNT_POSITION, vacancy.getAmount() - 1);
        page(VacancyViewPage.class)
                .selectAction(VacancyViewPage.AdditionalAction.CANCEL_POSITION, EditPositionModalWindow.class)
                .inputCount(vacancy.getAmount() - 1)
                .clickButton("Ок");
        page(VacancyViewPage.class).goToTab(DescriptionTab.class)
                .checkValue(COUNT_POSITION, 0);
        refreshPage();
        page(VacancyViewPage.class)
                .checkStatus(RECRUITING_OVER, true);
    }

    @Test
    @AllureId("531")
    @Tag("Smoke")
    @DisplayName("ТК3. Статус \"Отменена\". К вакансии не привязан ни один кандидат")
    //todo получать статус из настройки "Статусы вакансий, заблокированные для смены:"
    public void cancelStatusNoCandidates() {
        openPage(user, VacancyViewPage.class, vacancy.getId())
                .goToTab(DescriptionTab.class)
                .checkValue(COUNT_POSITION, vacancy.getAmount());
        page(VacancyViewPage.class)
                .selectAction(VacancyViewPage.AdditionalAction.CANCEL_POSITION, EditPositionModalWindow.class)
                .inputCount(vacancy.getAmount())
                .clickButton("Ок");
        page(VacancyViewPage.class).goToTab(DescriptionTab.class)
                .checkValue(COUNT_POSITION, 0);
        refreshPage();
        page(VacancyViewPage.class)
                .checkStatus(CANCELED, false);
    }

    @Test
    @AllureId("532")
    //todo получать статус из настройки "Статусы вакансий, заблокированные для смены:"
    @DisplayName("ТК4. Статус \"Отменена\". К вакансии привязан кандидат, не находящийся на этапе \"Принят\"")
    public void canselStatusCandidatePositionNotAccepted() {
        new CandidateVacancyApi(user).addCandidateToVacancy(candidate.getId(), vacancy.getId());
        openPage(user, VacancyViewPage.class, vacancy.getId())
                .goToTab(DescriptionTab.class)
                .checkValue(COUNT_POSITION, vacancy.getAmount());
        page(VacancyViewPage.class)
                .selectAction(VacancyViewPage.AdditionalAction.CANCEL_POSITION, EditPositionModalWindow.class)
                .inputCount(vacancy.getAmount())
                .clickButton("Ок");
        sleep(2000);
        refreshPage();
        page(VacancyViewPage.class)
                .checkStatus(CANCELED, false)
                .goToTab(DescriptionTab.class)
                .checkValue(COUNT_POSITION, 0);

    }

}

