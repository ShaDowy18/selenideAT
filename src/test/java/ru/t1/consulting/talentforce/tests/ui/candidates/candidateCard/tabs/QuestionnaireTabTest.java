package ru.t1.consulting.talentforce.tests.ui.candidates.candidateCard.tabs;

import io.qameta.allure.*;
import org.junit.jupiter.api.*;
import ru.t1.consulting.talentforce.db.model.CandidateModel;
import ru.t1.consulting.talentforce.db.model.QuestionnaireModel;
import ru.t1.consulting.talentforce.db.model.UserModel;
import ru.t1.consulting.talentforce.db.model.VacancyModel;
import ru.t1.consulting.talentforce.pages.candidates.CandidateViewPage;
import ru.t1.consulting.talentforce.pages.elements.table.QuestionnaireTable;
import ru.t1.consulting.talentforce.pages.elements.tabs.candidates.QuestionnaireTab;
import ru.t1.consulting.talentforce.testdata.entitiesManager.QuestionnaireManager;
import ru.t1.consulting.talentforce.tests.BaseTest;
import ru.t1.consulting.talentforce.utils.MoscowDateAndTimeConverter;
import ru.t1.consulting.talentforce.utils.annotation.Priority;
import ru.t1.consulting.talentforce.utils.annotation.PriorityLevel;
import ru.t1.consulting.talentforce.utils.annotation.Ui;
import static io.qameta.allure.Allure.step;
import static ru.t1.consulting.talentforce.pages.elements.table.QuestionnaireTable.QuestionnaireTableColumns.*;
import static ru.t1.consulting.talentforce.pages.elements.table.QuestionnaireTable.QuestionnaireTableColumns.VACANCY;
import static ru.t1.consulting.talentforce.steps.LoginSteps.openPage;
import static ru.t1.consulting.talentforce.testdata.entitiesManager.CandidateManager.SelectionStage.DOCUMENTS_COLLECTION;
import static ru.t1.consulting.talentforce.testdata.entitiesManager.CandidateManager.SelectionStage.SECURITY_SERVICE;

@Ui
@Owner("apavlovichev")
@Priority(PriorityLevel.MEDIUM)
@Epic("Кандидаты")
@Feature("Карточка кандидата")
@DisplayName("Вкладки")
@Story("Вкладка \"Анкеты\"")
public class QuestionnaireTabTest extends BaseTest {

    private UserModel user;
    private CandidateModel candidate;
    private VacancyModel vacancy1;
    private VacancyModel vacancy2;
    private QuestionnaireModel securityService;
    private QuestionnaireModel hr;
    private QuestionnaireTab questionnaireTab;

    @BeforeEach
    public void preparedTD() {
        step("Создание данных", () -> {
            user = userManager.createAdmin();
            candidate = candidateManager.createCandidate(user);
            vacancy1 = vacancyManager.createVacancy(user);
            vacancy2 = vacancyManager.createVacancy(user);
            securityService = questionnaireManager.createNewQuestionnaireSecurityService(user.getId(), candidate.getId(), vacancy1.getId());
            hr = questionnaireManager.createNewQuestionnaireHR(user.getId(), candidate.getId(), vacancy2.getId());
        });

        step("Прикрепление кандидатов к вакансиям, перевод на этапы, подготовка анкеты СБ", () -> {
            candidateManager.addCandidateToVacancy(candidate, vacancy1, user);
            candidateManager.addCandidateToVacancy(candidate, vacancy2, user);
            candidateManager.setStage(candidate, vacancy1, SECURITY_SERVICE);
            candidateManager.setStage(candidate, vacancy2, DOCUMENTS_COLLECTION);
            questionnaireManager.setInspectorForCandidateQuestionnaire(securityService, user);
            questionnaireManager.setStatusCandidateQuestionnaireSecurityService(securityService, QuestionnaireManager.VerificationStage.PENDING_VERIFICATION);
        });
        questionnaireTab = openPage(user, CandidateViewPage.class, candidate.getId())
                .goToTab(CandidateViewPage.Tabs.QUESTIONNAIRE, QuestionnaireTab.class);
    }


    @AfterEach
    public void deleteTD() {
        userManager.deleteUser(user);
        candidateManager.deleteCandidate(candidate);
        vacancyManager.deleteVacancy(vacancy1);
        vacancyManager.deleteVacancy(vacancy2);
        questionnaireManager.deleteCandidateQuestionnaire(securityService);
        questionnaireManager.deleteCandidateQuestionnaire(hr);
    }

    @Test
    @AllureId("28139")
    @DisplayName("ТК1 .Отображение элементов во вкладке Анкеты")
    public void checkElementsInTabQuestionnaire() {
        step("Проверка отображения столбцов таблицы анкеты СБ", () -> {
            questionnaireTab.getQuestionnaireTable()
                    .checkHeadings()
                    .checkFieldValue(securityService, TYPE_QUESTIONNAIRE, QuestionnaireTable.QuestionnaireType.SECURITY_SERVICE.getName(), true)
                    .checkFieldValue(securityService, INSPECTOR, user.getLast_name() + " " + user.getFirst_name(), true)
                    .checkFieldValue(securityService, VACANCY, vacancy1.getName(), true)
                    .checkFieldValue(securityService, STATUS, QuestionnaireManager.VerificationStage.PENDING_VERIFICATION.getValue(), true)
                    .checkFieldValue(securityService, DATE_CHANGED_STATUS, MoscowDateAndTimeConverter.formatDDMMYYYY_HHMM(securityService.getDate_modified_status()), true);
        });
            step("Проверка отображения столбцов таблицы анкеты кадров", () -> {
                questionnaireTab.getQuestionnaireTable()
                        .checkHeadings()
                        .checkFieldValue(hr, TYPE_QUESTIONNAIRE, QuestionnaireTable.QuestionnaireType.HR.getName(), true)
                        .checkFieldValue(hr, INSPECTOR, "", false)
                        .checkFieldValue(hr, VACANCY, vacancy2.getName(), true)
                        .checkFieldValue(hr, STATUS, QuestionnaireManager.VerificationStage.FILLING_IN.getValue(), true)
                        .checkFieldValue(hr, DATE_CHANGED_STATUS, MoscowDateAndTimeConverter.formatDDMMYYYY_HHMM(securityService.getDate_modified_status()), true);
        });
    }
}