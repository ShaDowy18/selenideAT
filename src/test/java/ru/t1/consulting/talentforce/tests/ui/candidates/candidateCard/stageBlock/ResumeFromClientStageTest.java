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

import static ru.t1.consulting.talentforce.steps.LoginSteps.openPage;
import static ru.t1.consulting.talentforce.testdata.entitiesManager.CandidateManager.SelectionStage.CUSTOMER_RESUME;

@Ui
@Disabled //неактуальный кейс
@Owner("atsurupa")
@TmsLink("HRCRM-4754")
@Priority(PriorityLevel.MEDIUM)
@Epic("Кандидаты")
@Feature("Карточка кандидата")
@DisplayName("Этапы подбора")
@Story("Резюме у заказчика")
public class ResumeFromClientStageTest extends BaseTest {

    private UserModel user;
    private CandidateModel candidate;
    private VacancyModel vacancy;
    private VacancyModel additionalVacancy;
    private VacancyModel newVacancy;

    //todo В Пользовательских конфигурационных настройках в настройке шаблонов E-Mail : шаблон E-Mail уведомления = Резюме у заказчика, Этап подбора для отправки = Резюме у заказчика.
    //todo добавить настройку системной почты через API

    @BeforeEach
    public void preparedTD() {
        user = userManager.createUser(UiTestExtension.idRoleAutoRecruiter);
        candidate = candidateManager.createCandidate();
        vacancy = vacancyManager.createVacancy();
        additionalVacancy = vacancyManager.createVacancy();
        newVacancy = vacancyManager.createVacancy();
        new CandidateVacancyApi(user).addCandidateToVacancy(candidate.getId(), vacancy.getId());
        vacancyManager.setProjectDirector(vacancy.getId(), vacancy.getAssigned_user_id());
    }

    @AfterEach
    public void clearTD() {
        userManager.deleteUser(user);
        candidateManager.deleteCandidate(candidate);
        vacancyManager.deleteVacancy(vacancy);
    }

    @Test
    @AllureId("356")
    @DisplayName("ТК1. Переход на этап Резюме у заказчика")
    public void resumeFromClientStage() {
        openPage(user, CandidateViewPage.class, candidate.getId())
                .openSelectionStagesPanel()
                .openStagesOnVacancy(vacancy)
                .goToStage(CUSTOMER_RESUME, SelectionStageCandidateTab.StageBlock.class);
        getMailHogHelper().openMessage("Новое резюме по")
                .containsText("Ознакомьтесь с резюме кандидата " + candidate.getName() + "  по вакансии " + vacancy.getName())
                .containsText("Для ознакомления перейдите по [ссылке]")
                .containsText("Это сообщение отправлено автоматически из системы [TalentForce]");
    }


    @Test
    @AllureId("1242")
    @DisplayName("ТК2. Переход на этап Резюме у заказчика (Кандидат прикреплен к нескольким вакансиям)")
    public void resumeFromClientStageWhenCandidateWithSomeVacancies() {
        new CandidateVacancyApi(user).addCandidateToVacancy(candidate.getId(), additionalVacancy.getId());
        new CandidateVacancyApi(user).addCandidateToVacancy(candidate.getId(), newVacancy.getId());
        vacancyManager.setProjectDirector(newVacancy.getId(), newVacancy.getAssigned_user_id());
        openPage(user, CandidateViewPage.class, candidate.getId())
                .openSelectionStagesPanel()
                .openStagesOnVacancy(newVacancy)
                .goToStage(CUSTOMER_RESUME, SelectionStageCandidateTab.StageBlock.class);
        getMailHogHelper().openMessage("Новое резюме по")
                .containsText("Ознакомьтесь с резюме кандидата " + candidate.getName() + "  по вакансии " + newVacancy.getName())
                .containsText("Для ознакомления перейдите по [ссылке]")
                .containsText("Это сообщение отправлено автоматически из системы [TalentForce]");
    }
}
