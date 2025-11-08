package ru.t1.consulting.talentforce.tests.ui.candidates.candidateImport.fromTable;

import io.qameta.allure.AllureId;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Owner;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import ru.t1.consulting.talentforce.db.model.CandidateModel;
import ru.t1.consulting.talentforce.db.model.UserModel;
import ru.t1.consulting.talentforce.pages.candidates.CandidatePage;
import ru.t1.consulting.talentforce.pages.candidates.CandidateViewPage;
import ru.t1.consulting.talentforce.tests.BaseTest;
import ru.t1.consulting.talentforce.utils.MoscowDateAndTimeConverter;
import ru.t1.consulting.talentforce.utils.annotation.Priority;
import ru.t1.consulting.talentforce.utils.annotation.PriorityLevel;
import ru.t1.consulting.talentforce.utils.annotation.Ui;
import ru.t1.consulting.talentforce.utils.extentions.UiTestExtension;

import static ru.t1.consulting.talentforce.pages.candidates.CandidateViewPage.CandidateValues.*;
import static ru.t1.consulting.talentforce.pages.elements.tabs.candidates.ResumeTab.ResumeValues.ADDED;
import static ru.t1.consulting.talentforce.steps.LoginSteps.openPage;
import static ru.t1.consulting.talentforce.testdata.entitiesManager.CandidateManager.MeansOfCommunication.EMAIL;
import static ru.t1.consulting.talentforce.testdata.entitiesManager.CandidateManager.MeansOfCommunication.PHONE_NUMBER;

@Ui
@Owner("atsurupa")
@Priority(PriorityLevel.HIGH)
@Epic("Кандидаты")
@Feature("Импорт кандидатов из таблицы")
@DisplayName("Процесс импорта кандидатов из таблицы")
public class ImportingCandidatesFromTableTest extends BaseTest {
    String date = MoscowDateAndTimeConverter.formatDDMMYYYY();
    private UserModel user;

    @BeforeEach
    public void prepareTD() {
        user = userManager.createUser(UiTestExtension.idRoleAutoRecruiter);
    }

    @AfterEach
    public void cleanTD() {
        candidateManager.deleteAllCandidatesOfUser(user);
        userManager.deleteUser(user);
    }

    @Test
    @AllureId("682")
    @DisplayName("ТК. Процесс импорта кандидатов из таблицы")
    public void importProcess() {
        openPage(user, CandidatePage.class)
                .addCandidateImport()
                .clickImportType("Импорт через шаблон")
                .checkElemsOfTemplateImport()
                .uploadValidDocument("src/test/resources/file/import_from_table/Candidates_for_import.xlsx")
                .checkButtonActivity("Далее", true)
                .checkImportFromTableExecution("Автотестовый_1", "Автотестовый_2")
                .clickFurther()
                .checkImportExecutionFromTable("Candidates_for_import.xlsx")
                .clickComplete()
                .checkCandidateTable(true);
        CandidateModel candidate = sql.getSQLCandidates().getLastCandidate(user.getId());
        openPage(CandidateViewPage.class, candidate.getId())
                .checkCandidateFio("Автотестовый")
                .checkCandidateFio("ИмпортТест")
                .checkCandidateFio("Тест Документа")
                .checkContact(PHONE_NUMBER, "78889992828")
                .checkContact(EMAIL, "test@test.test")
                .checkField(GENDER, "Мужской")
                .checkField(BIRTH_DATE, "09.01.1996")
                .checkField(DATE_ENTERED, date)
                .getResumeTab()
                .checkDesiredPosition("MEGA worker")
                .checkField(ADDED, user.getLast_name());
    }
}
