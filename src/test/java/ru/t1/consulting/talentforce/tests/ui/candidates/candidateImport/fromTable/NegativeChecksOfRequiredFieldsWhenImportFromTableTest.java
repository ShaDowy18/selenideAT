package ru.t1.consulting.talentforce.tests.ui.candidates.candidateImport.fromTable;

import io.qameta.allure.*;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import ru.t1.consulting.talentforce.db.model.CandidateModel;
import ru.t1.consulting.talentforce.db.model.UserModel;
import ru.t1.consulting.talentforce.pages.candidates.CandidatePage;
import ru.t1.consulting.talentforce.pages.candidates.CandidateViewPage;
import ru.t1.consulting.talentforce.pages.elements.tabs.candidates.ResumeTab;
import ru.t1.consulting.talentforce.tests.BaseTest;
import ru.t1.consulting.talentforce.utils.annotation.Priority;
import ru.t1.consulting.talentforce.utils.annotation.PriorityLevel;
import ru.t1.consulting.talentforce.utils.annotation.Ui;
import ru.t1.consulting.talentforce.utils.extentions.UiTestExtension;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static ru.t1.consulting.talentforce.steps.LoginSteps.openPage;
import static ru.t1.consulting.talentforce.testdata.entitiesManager.CandidateManager.MeansOfCommunication.EMAIL;

@Ui
@TmsLink("HRCRM-6962")
@Owner("atsurupa")
@Priority(PriorityLevel.LOW)
@Epic("Кандидаты")
@Feature("Импорт кандидатов из таблицы")
@DisplayName("Негативные проверки. Обязательные поля")
public class NegativeChecksOfRequiredFieldsWhenImportFromTableTest extends BaseTest {

    private UserModel user;

    @BeforeEach
    public void prepareTD() {
        user = userManager.createUser();
        userManager.setRole(user, UiTestExtension.idRoleAutoRecruiter);
    }

    @AfterEach
    public void afterEach() {
        candidateManager.deleteAllCandidatesOfUser(user);
        userManager.deleteUser(user);
    }

    @Test
    @AllureId("720")
    @DisplayName("Негативные проверки. Импорт кандидатов. Обязательные поля")
    public void negativeChecksOfRequiredFields() {
        openPage(user, CandidatePage.class)
                .addCandidateImport()
                .clickImportType("Импорт через шаблон")
                .uploadValidDocument("src/test/resources/file/import_from_table/Candidates_for_import_NegativeTest.xlsx")
                .checkButtonActivity("Далее", true)
                .clickFurther()
                .checkImportStatus("Завершено. 1 / 2")
                .clickComplete();
        List<CandidateModel> candidates = sql.getSQLCandidates().getLastCandidates(user.getId());
        assertThat(candidates).hasSize(1);
        CandidateModel candidate = candidates.get(0);
        openPage(CandidateViewPage.class, candidate.getId())
                .checkExactCandidateFio("ИмпортТест Тест Документа 2")
                .checkContactsCount(1)
                .checkContact(EMAIL, "test@test.test")
                .getResumeTab()
                .checkField(ResumeTab.ResumeValues.RESUME_SOURCE, "Архив");
    }
}
