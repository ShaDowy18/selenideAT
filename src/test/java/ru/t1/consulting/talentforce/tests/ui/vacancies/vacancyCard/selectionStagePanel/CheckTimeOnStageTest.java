package ru.t1.consulting.talentforce.tests.ui.vacancies.vacancyCard.selectionStagePanel;

import io.qameta.allure.*;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import ru.t1.consulting.talentforce.db.model.CandidateModel;
import ru.t1.consulting.talentforce.db.model.UserModel;
import ru.t1.consulting.talentforce.db.model.VacancyModel;
import ru.t1.consulting.talentforce.pages.elements.tabs.candidates.SelectionStageCandidateTab.StageBlock;
import ru.t1.consulting.talentforce.pages.elements.tabs.vacancy.CandidatesListTab;
import ru.t1.consulting.talentforce.pages.vacancies.VacancyViewPage;
import ru.t1.consulting.talentforce.tests.BaseTest;
import ru.t1.consulting.talentforce.utils.annotation.Priority;
import ru.t1.consulting.talentforce.utils.annotation.PriorityLevel;
import ru.t1.consulting.talentforce.utils.annotation.Ui;
import ru.t1.consulting.talentforce.utils.extentions.UiTestExtension;

import static com.codeborne.selenide.Selenide.page;
import static io.qameta.allure.Allure.step;
import static ru.t1.consulting.talentforce.pages.elements.modalwindows.SettingUpStageModalWindow.ResponsibleUser.AUTHOR;
import static ru.t1.consulting.talentforce.steps.LoginSteps.openPage;
import static ru.t1.consulting.talentforce.testdata.entitiesManager.CandidateManager.SelectionStage.ADDED;

@Ui
@Owner("slavrentev")
@TmsLink("HRCRM-13341")
@Priority(PriorityLevel.HIGH)
@Epic("Вакансии")
@Feature("Карточка вакансии")
@DisplayName("Панель \"Этапы подбора\"")
public class CheckTimeOnStageTest extends BaseTest {

    private final int daysOnStage = 5;
    private UserModel user;
    private CandidateModel candidate;
    private VacancyModel vacancy;

    @BeforeEach
    public void setUp() {
        user = userManager.createUser(UiTestExtension.idRoleAutoRecruiter);
        candidate = candidateManager.createCandidate(user);
        vacancy = vacancyManager.createVacancy(user);
        candidateManager.addCandidateToVacancy(candidate, vacancy, user);
        String stageTemplateId = sql.getSQLVacancies().getStageTemplateIdOnVacancy(vacancy.getId());
        sql.getSQLSelectionStage().setSLATimeOnStage(stageTemplateId, ADDED, AUTHOR, sql.getEmailTemplateIdForSla(), daysOnStage);
        candidateManager.setSLATime(candidate, vacancy, ADDED, daysOnStage * 24 * 60 * 60, 0, 0);
        openPage(user, VacancyViewPage.class, vacancy.getId());
    }

    @AfterEach
    public void cleanUp() {
        candidateManager.deleteCandidate(candidate);
        vacancyManager.deleteVacancy(vacancy);
        userManager.deleteUser(user);
    }

    @Test
    @AllureId("26534")
    @DisplayName("ТК1. Проверка отображения времени")
    public void checkTimeDisplaying() {
        step("Выбрать кандидата", () ->
                page(VacancyViewPage.class)
                        .goToTab(CandidatesListTab.class)
                        .getCandidateTable()
                        .clickRow(candidate.getName())
        );
        step("Проверить статус времени на этапе", () ->
                page(StageBlock.class)
                        .checkTimeOnStage(ADDED, daysOnStage, true)
        );
    }
}
