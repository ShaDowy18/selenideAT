package ru.t1.consulting.talentforce.tests.ui.candidatesVerification.securityService;

import com.codeborne.pdftest.PDF;
import io.qameta.allure.*;
import org.assertj.core.api.Assertions;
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
import java.io.IOException;

import static com.codeborne.pdftest.PDF.containsText;
import static com.codeborne.selenide.Selenide.page;
import static io.qameta.allure.Allure.step;
import static org.hamcrest.MatcherAssert.assertThat;
import static ru.t1.consulting.talentforce.pages.candidatesVerification.BoardVerificationStagesPage.BoardsPages.SECURITY;
import static ru.t1.consulting.talentforce.steps.LoginSteps.openPage;


@Ui
@Owner("slavrentev")
@TmsLink("HRCRM-8386")
@Priority(PriorityLevel.HIGH)
@Epic("Проверка кандидатов")
@Feature("Проверка СБ")
@DisplayName("Сохранение анкеты в PDF")
public class SaveQuestionnaireTest extends BaseTest {

    private UserModel user;
    private CandidateModel candidate;
    private VacancyModel vacancy;

    @BeforeEach
    @Step("Подготовка тестовых данных")
    public void setUp() {
        user = userManager.createAdmin();
        candidate = candidateManager.createCandidate();
        sql.getSQLCandidates().setCandidateFIO(candidate);
        vacancy = vacancyManager.createVacancy();
        new CandidateVacancyApi(user).addCandidateToVacancy(candidate.getId(), vacancy.getId());
        candidateManager.setStage(candidate, vacancy, CandidateManager.SelectionStage.SECURITY_SERVICE);
        new CandidateQuestionnaireApiManager().fillingSecurityQuestionnaire(candidate);
        String idQuestionnaire = sql.getIdCandidateQuestionnaire(candidate.getId(), SECURITY);
        openPage(user, CandidateQuestionnaireDetailViewPage.class, idQuestionnaire);
    }

    @AfterEach
    @Step("Удаление тестовых данных")
    void cleanUp() {
        userManager.deleteUser(user);
        candidateManager.deleteCandidate(candidate);
        vacancyManager.deleteVacancy(vacancy);
    }

    @Test
    @AllureId("901")
    @DisplayName("ТК. Сохранение анкеты в PDF")
    public void saveQuestionnaireToPDF() throws IOException {
        File pdfFile = page(CandidateQuestionnaireDetailViewPage.class)
                .clickSaveToPDF();
        Assertions.assertThat(pdfFile.getName()).isEqualTo(candidate.getName() + ".pdf").as("Проверка наименование файла");
        PDF pdfRead = new PDF(pdfFile);
        step("Проверка содержимого файла", () -> {
            assertThat(pdfRead, containsText(candidate.getFirst_name()));
            assertThat(pdfRead, containsText(candidate.getLast_name()));
            assertThat(pdfRead, containsText(candidate.getMiddle_name()));
            assertThat(pdfRead, containsText("+7 123 456 78 77")); //todo заменить на получение данные из БД (метод получения ответа анкеты по id и question)
        });

    }
}

