package ru.t1.consulting.talentforce.tests.ui.LKK.questionnaireSecurity;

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
import ru.t1.consulting.talentforce.pages.elements.Alert;
import ru.t1.consulting.talentforce.tests.BaseTest;
import ru.t1.consulting.talentforce.utils.annotation.Priority;
import ru.t1.consulting.talentforce.utils.annotation.PriorityLevel;
import ru.t1.consulting.talentforce.utils.annotation.Ui;
import ru.t1.consulting.talentforce.utils.extentions.UiTestExtension;

import static ru.t1.consulting.talentforce.steps.LoginSteps.openPage;
import static ru.t1.consulting.talentforce.testdata.entitiesManager.CandidateManager.MeansOfCommunication.EMAIL;
import static ru.t1.consulting.talentforce.testdata.entitiesManager.CandidateManager.SelectionStage.OFFER;
import static ru.t1.consulting.talentforce.testdata.entitiesManager.CandidateManager.SelectionStage.SECURITY_SERVICE;

@Ui
@Owner("slavrentev")
@TmsLink("HRCRM-3313")
@Priority(PriorityLevel.HIGH)
@Epic("ЛКК")
@Feature("Анкета СБ")
@DisplayName("Проверка наличия email у кандидата при переходе на этап СБ")
public class CheckCandidateEmailWhenGoingSSTest extends BaseTest {

    private CandidateModel candidate;
    private VacancyModel vacancy;
    private UserModel user;

    @BeforeEach
    @Step("Подготовка тестовых данных")
    public void setUp() {
        user = userManager.createUser(UiTestExtension.idRoleAutoRecruiter);
        candidate = candidateManager.createCandidate();
        vacancy = vacancyManager.createVacancy();
        new CandidateVacancyApi(user).addCandidateToVacancy(candidate.getId(), vacancy.getId());
        candidateManager.setStage(candidate, vacancy, OFFER);
        String email = sql.getSQLCandidates().getValueCommunication(candidate.getId(), EMAIL);
        sql.getSQLCandidates().deleteMeansOfCommunication(email, candidate.getId());
        sql.setRequiredCandidateEmailForStage(SECURITY_SERVICE);
    }

    @AfterEach
    @Step("Удаление тестовых данных")
    void cleanUp() {
        userManager.deleteUser(user);
        candidateManager.deleteCandidate(candidate);
        vacancyManager.deleteVacancy(vacancy);
    }

    @Test
    @AllureId("659")
    @DisplayName("ТК. Проверка наличия email у кандидата при переходе на этап СБ")
    public void checkCandidateEmailWhenGoingSS() {
        openPage(user, CandidateViewPage.class, candidate.getId())
                .openSelectionStagesPanel()
                .openStagesOnVacancy(vacancy)
                .clickOnStage(SECURITY_SERVICE)
                .checkCurrentStage(OFFER);
        new Alert().checkText("Нельзя перевести на этап. Отсутствует почта у кандидата")
                .checkStatus(false);
    }
}
