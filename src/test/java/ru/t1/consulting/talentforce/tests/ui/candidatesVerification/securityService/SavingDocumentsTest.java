package ru.t1.consulting.talentforce.tests.ui.candidatesVerification.securityService;

import com.codeborne.selenide.Selenide;
import io.qameta.allure.*;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import ru.t1.consulting.talentforce.api.service.candidate.CandidateVacancyApi;
import ru.t1.consulting.talentforce.api.testdata.CandidateQuestionnaireApiManager;
import ru.t1.consulting.talentforce.db.model.CandidateModel;
import ru.t1.consulting.talentforce.db.model.UserModel;
import ru.t1.consulting.talentforce.db.model.VacancyModel;
import ru.t1.consulting.talentforce.pages.candidateQuestionnaire.CandidateQuestionnaireDetailViewPage;
import ru.t1.consulting.talentforce.testdata.entitiesManager.CandidateManager;
import ru.t1.consulting.talentforce.tests.BaseTest;
import ru.t1.consulting.talentforce.utils.annotation.Priority;
import ru.t1.consulting.talentforce.utils.annotation.PriorityLevel;
import ru.t1.consulting.talentforce.utils.annotation.Ui;

import java.io.File;
import java.util.List;

import static com.codeborne.selenide.Selenide.page;
import static io.qameta.allure.Allure.step;
import static org.assertj.core.api.Assertions.assertThat;
import static ru.t1.consulting.talentforce.pages.candidatesVerification.BoardVerificationStagesPage.BoardsPages.SECURITY;
import static ru.t1.consulting.talentforce.steps.LoginSteps.openPage;

@Ui
@Owner("slavrentev")
@TmsLink("HRCRM-8602")
@Priority(PriorityLevel.MEDIUM)
@Epic("Проверка кандидатов")
@Feature("Проверка СБ")
@DisplayName("Сохранение документов")
public class SavingDocumentsTest extends BaseTest {

    private UserModel user;
    private CandidateModel candidate;
    private VacancyModel vacancy;
    private String idQuestionnaire;

    @BeforeEach
    @Step("Подготовка тестовых данных")
    public void setUp() {
        user = userManager.createAdmin();
        candidate = candidateManager.createCandidate();
        vacancy = vacancyManager.createVacancy();
        new CandidateVacancyApi(user).addCandidateToVacancy(candidate.getId(), vacancy.getId());
        candidateManager.setStage(candidate, vacancy, CandidateManager.SelectionStage.SECURITY_SERVICE);
        new CandidateQuestionnaireApiManager().fillingSecurityQuestionnaire(candidate);
        idQuestionnaire = sql.getIdCandidateQuestionnaire(candidate.getId(), SECURITY);
        openPage(user, CandidateQuestionnaireDetailViewPage.class, idQuestionnaire);
    }

    @AfterEach
    @Step("Удаление тестовых данных")
    void cleanUp() {
        userManager.deleteUser(user);
        vacancyManager.deleteVacancy(vacancy);
        candidateManager.deleteCandidate(candidate);
    }

    @Test
    @AllureId("938")
    @DisplayName("ТК. Сохранение архива с документами")
    public void savingArchiveDocuments() {
        File archive = page(CandidateQuestionnaireDetailViewPage.class)
                .openSubPanel("Документы")
                .clickSaveAllDocuments();
        Selenide.sleep(2000);
        step("Проверить скаченные документы", () -> {
            assertThat(archive.getName())
                    .as("Проверка наименования архива")
                    .isEqualTo(candidate.getName() + " документы для трудоустройства.zip");
            List<String> filesName = getFilesNameFromArchive(archive);
            for (int i = 1; i <= filesName.size(); i++)
                assertThat(filesName).contains("Паспорт/Паспорт_" + i + "_" + candidate.getLast_name() + ".docx");
        });
    }
}
