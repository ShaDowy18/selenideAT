package ru.t1.consulting.talentforce.tests.ui.candidates.candidateCard;

import io.qameta.allure.*;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import ru.t1.consulting.talentforce.api.service.candidate.CandidateVacancyApi;
import ru.t1.consulting.talentforce.db.model.CandidateModel;
import ru.t1.consulting.talentforce.db.model.UserModel;
import ru.t1.consulting.talentforce.db.model.VacancyModel;
import ru.t1.consulting.talentforce.pages.administrationPanel.References.selectionStages.SelectionStageEditViewPage;
import ru.t1.consulting.talentforce.pages.candidateQuestionnaire.CandidateQuestionnaireDetailViewPage;
import ru.t1.consulting.talentforce.pages.candidates.CandidateViewPage;
import ru.t1.consulting.talentforce.pages.elements.modalwindows.ModalWindow;
import ru.t1.consulting.talentforce.pages.elements.tabs.candidates.SelectionStageCandidateTab;
import ru.t1.consulting.talentforce.utils.annotation.Priority;
import ru.t1.consulting.talentforce.utils.annotation.PriorityLevel;
import ru.t1.consulting.talentforce.utils.annotation.Ui;

import static com.codeborne.selenide.Selenide.switchTo;
import static io.qameta.allure.Allure.step;
import static ru.t1.consulting.talentforce.TFProject.*;
import static ru.t1.consulting.talentforce.pages.candidateQuestionnaire.CandidateQuestionnaireDetailViewPage.BlockName.MAIN_INFORMATION;
import static ru.t1.consulting.talentforce.steps.LoginSteps.openPage;
import static ru.t1.consulting.talentforce.testdata.entitiesManager.CandidateManager.SelectionStage.*;
import static ru.t1.consulting.talentforce.utils.extentions.UiTestExtension.idRoleAutoRecruiter;

@Ui
@Owner("atsurupa")
@TmsLink("HRCRM-4531")
@Priority(PriorityLevel.MEDIUM)
@Epic("Кандидаты")
@Feature("Карточка кандидата")
@DisplayName("Ссылки на оффер, анкету СБ, заявку на выход")
public class LinksToOfferSBFormAndExitApplicationTest {

    private UserModel user;
    private CandidateModel candidate;
    private VacancyModel vacancy;

    @BeforeEach
    public void preparedTD() {
        user = userManager.createUser(idRoleAutoRecruiter);
        candidate = candidateManager.createCandidate();
        vacancy = vacancyManager.createVacancy();
        sql.getSQLSelectionStage().changeStageAction(OFFER, SelectionStageEditViewPage.Actions.OFFER);
        sql.getSQLSelectionStage().changeStageAction(SECURITY_SERVICE, SelectionStageEditViewPage.Actions.SECURITY_QUESTIONS);
        sql.getSQLSelectionStage().changeStageAction(EXIT_PREPARATION, SelectionStageEditViewPage.Actions.EXIT_REQUEST);
    }

    @AfterEach
    public void clearTD() {
        userManager.deleteUser(user);
        candidateManager.deleteCandidate(candidate);
        vacancyManager.deleteVacancy(vacancy);
    }

    @Test
    @AllureId("394")
    @DisplayName("ТК1. Ссылка на оффер")
    public void offerLink() {
        step("Подготовка ТД", () -> {
            new CandidateVacancyApi(user).addCandidateToVacancy(candidate.getId(), vacancy.getId());
            candidateManager.setStage(candidate, vacancy, OFFER);
        });
        openPage(user, CandidateViewPage.class, candidate.getId())
                .openSelectionStagesPanel()
                .checkVacancyStage(vacancy, OFFER)
                .openStagesOnVacancy(vacancy)
                .checkLinkAtStage(OFFER, true)
                .clickLinkAtStage(OFFER);
        new ModalWindow("Оффер: вывод формы")
                .checkButtonVisible("Предпросмотр")
                .checkButtonVisible("Сохранить и скачать")
                .checkVisible(true)
                .closeWindow()
                .checkVisible(false);
    }

    @Test
    @AllureId("752")
    @DisplayName("ТК2. Ссылка на анкету СБ")
    public void sBForm() {
        step("Подготовка ТД", () -> {
            new CandidateVacancyApi(user).addCandidateToVacancy(candidate.getId(), vacancy.getId());
            candidateManager.setStage(candidate, vacancy, SECURITY_SERVICE);
        });
        openPage(user, CandidateViewPage.class, candidate.getId())
                .openSelectionStagesPanel()
                .checkVacancyStage(vacancy, SECURITY_SERVICE)
                .openStagesOnVacancy(vacancy)
                .checkLinkAtStage(OFFER, true)
                .checkLinkAtStage(SECURITY_SERVICE, true)
                .clickLinkAtStage(SECURITY_SERVICE);
        switchTo().window(1);
        new CandidateQuestionnaireDetailViewPage()
                .getFrame();
        new CandidateQuestionnaireDetailViewPage()
                .openSubPanel("Основная информация")
                .checkValueFieldQuestionnaire("Кандидат:", candidate.getLast_name(), MAIN_INFORMATION);
    }

    @Test
    @AllureId("753")
    @DisplayName("ТК3. Ссылка на заявку на выход")
    public void exitRequest() {
        step("Подготовка ТД", () -> {
            new CandidateVacancyApi(user).addCandidateToVacancy(candidate.getId(), vacancy.getId());
            candidateManager.setStage(candidate, vacancy, EXIT_PREPARATION);
        });
        openPage(user, CandidateViewPage.class, candidate.getId())
                .openSelectionStagesPanel()
                .checkVacancyStage(vacancy, EXIT_PREPARATION)
                .openStagesOnVacancy(vacancy)
                .checkLinkAtStage(OFFER, true)
                .checkLinkAtStage(SECURITY_SERVICE, true)
                .checkLinkAtStage(EXIT_PREPARATION, true)
                .clickLinkAtStage(EXIT_PREPARATION);
        new ModalWindow("Заявка на выход: вывод формы")
                .checkVisible(true)
                .closeWindow()
                .checkVisible(false);
    }

    @Test
    @AllureId("25262")
    @DisplayName("ТК4. Проверка отсутствия ссылок на этапах при прямом переводе на этап Принят")
    public void noLinks() {
        step("Подготовка ТД", () -> candidateManager.addCandidateToVacancy(candidate, vacancy));
        openPage(user, CandidateViewPage.class, candidate.getId())
                .openSelectionStagesPanel()
                .openStagesOnVacancy(vacancy)
                .goToStage(APPROVED, SelectionStageCandidateTab.StageBlock.class)
                .checkLinkAtStage(OFFER, false)
                .checkLinkAtStage(SECURITY_SERVICE, false)
                .checkLinkAtStage(EXIT_PREPARATION, false);
    }
}
