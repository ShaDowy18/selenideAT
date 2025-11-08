package ru.t1.consulting.talentforce.tests.ui.LKK.questionnaireHR;

import com.codeborne.selenide.Selenide;
import io.qameta.allure.*;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import ru.t1.consulting.talentforce.api.service.candidate.CandidateVacancyApi;
import ru.t1.consulting.talentforce.db.model.CandidateModel;
import ru.t1.consulting.talentforce.db.model.UserModel;
import ru.t1.consulting.talentforce.db.model.VacancyModel;
import ru.t1.consulting.talentforce.pages.lkk.LKKQuestionnairePage;
import ru.t1.consulting.talentforce.testdata.entitiesManager.CandidateManager;
import ru.t1.consulting.talentforce.tests.BaseTest;
import ru.t1.consulting.talentforce.utils.annotation.Priority;
import ru.t1.consulting.talentforce.utils.annotation.PriorityLevel;
import ru.t1.consulting.talentforce.utils.annotation.Ui;

import static com.codeborne.selenide.Selenide.page;
import static io.qameta.allure.Allure.step;
import static ru.t1.consulting.talentforce.utils.extentions.UiTestExtension.idRoleAutoRecruiter;

@Ui
@Owner("salvrentev")
@TmsLink("HRCRM-9545")
@Priority(PriorityLevel.HIGH)
@Epic("ЛКК")
@Feature("Анкета HR")
@DisplayName("Уведомления")
public class NotificationResponsibleHrFillingOutTest extends BaseTest {

    private UserModel user;
    private CandidateModel candidate;
    private VacancyModel vacancy;

    @BeforeEach
    @Step("Подготовка тестовых данных")
    void setUp() {
        step("Проверка активности процессов", () -> {
            String notificationResponsibleProcess = "Анкета HR: уведомление ответственного HR о заполнении анкеты";
            workflowManager.activateWorkflow(notificationResponsibleProcess);
        });
        user = userManager.createUser(idRoleAutoRecruiter);
        candidate = candidateManager.createCandidate();
        vacancy = vacancyManager.createVacancy();
        new CandidateVacancyApi(user).addCandidateToVacancy(candidate.getId(), vacancy.getId());
        candidateManager.setStage(candidate, vacancy, CandidateManager.SelectionStage.DOCUMENTS_COLLECTION);
        page(LKKQuestionnairePage.class).fillingQuestionnaireHR(candidate);
        Selenide.sleep(3000); //чтобы успел отработать процесс
    }

    @AfterEach
    @Step("Удаление тестовых данных")
    void cleanUp() {
        vacancyManager.deleteVacancy(vacancy);
        candidateManager.deleteCandidate(candidate);
        userManager.deleteUser(user);
    }

    @Test
    @AllureId("964")
    @DisplayName("ТК2. Уведомление ответственного HR")
    public void notificationResponsibleHrFillingOut() {
//        workflowManager.checkLastProcessCall(notificationResponsibleProcessId, sendQuestionnaireTime);
        step("Проверка отправки уведомления для ответственного HR", () -> {
            getMailHogHelper().openMessage("Кандидат " + candidate.getName() + " заполнил анкету с документами")
                    .containsText("Ознакомьтесь с заполненной анкетой кандидата " + candidate.getName() + " по вакансии")
                    .containsText(candidate.getName());
        });
    }
}
