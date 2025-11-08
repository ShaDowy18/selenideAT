package ru.t1.consulting.talentforce.tests.ui.candidates.candidateImport.fromTable;

import io.qameta.allure.AllureId;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Owner;
import org.assertj.core.api.SoftAssertions;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import ru.t1.consulting.talentforce.db.model.CandidateModel;
import ru.t1.consulting.talentforce.db.model.CandidateResumeModel;
import ru.t1.consulting.talentforce.db.model.UserModel;
import ru.t1.consulting.talentforce.pages.candidates.CandidatePage;
import ru.t1.consulting.talentforce.pages.candidates.CandidateViewPage;
import ru.t1.consulting.talentforce.tests.BaseTest;
import ru.t1.consulting.talentforce.utils.annotation.Priority;
import ru.t1.consulting.talentforce.utils.annotation.PriorityLevel;
import ru.t1.consulting.talentforce.utils.annotation.Ui;
import ru.t1.consulting.talentforce.utils.extentions.UiTestExtension;

import static ru.t1.consulting.talentforce.steps.LoginSteps.openPage;
import static ru.t1.consulting.talentforce.testdata.entitiesManager.CandidateManager.MeansOfCommunication.EMAIL;

@Ui
@Owner("atsurupa")
@Priority(PriorityLevel.HIGH)
@Epic("Кандидаты")
@Feature("Импорт кандидатов из таблицы")
@DisplayName("Проверка на символы при импорте из таблицы")
public class NegativeFieldChecksAtImportFromTableTest extends BaseTest {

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
    @AllureId("990")
    @DisplayName("ТК. Проверка на символы при импорте из таблицы")
    public void checkSymbolsInImport() {
        String testText = "~!@#$%^&(){}|:”>?<Ё!”№;%:?()/Ъ,/.,;’[]|'«»-";
        openPage(user, CandidatePage.class)
                .addCandidateImport()
                .clickImportType("Импорт через шаблон")
                .checkElemsOfTemplateImport()
                .uploadValidDocument("src/test/resources/file/import_from_table/Candidates_for_import_NegativFieldTest.xlsx")
                .checkButtonActivity("Далее", true)
                .checkImportFromTableExecution(testText)
                .clickFurther()
                .checkImportExecutionFromTable("Candidates_for_import_NegativFieldTest.xlsx")
                .clickComplete();
        CandidateModel candidate = sql.getSQLCandidates().getLastCandidate(user.getId());
        CandidateResumeModel resume = sql.getSQLCandidates().getCandidateResume(candidate.getId());
        openPage(CandidateViewPage.class, candidate.getId())
                .checkCandidateFio(testText + " " + testText + " " + testText);
        SoftAssertions softAssertions = new SoftAssertions();
        softAssertions.assertThat(candidate.getFirst_name()).isEqualTo(testText);
        softAssertions.assertThat(candidate.getLast_name()).isEqualTo(testText);
        softAssertions.assertThat(candidate.getMiddle_name()).isEqualTo(testText);
        softAssertions.assertThat(candidate.getCity()).isEqualTo(testText);
        softAssertions.assertThat(resume.getResume_url()).isEqualTo("https://" + testText);
        softAssertions.assertThat(resume.getSpecialty()).isEqualTo(testText);
        softAssertions.assertThat(sql.getSQLCandidates().getValueCommunication(candidate.getId(), EMAIL)).contains("test@" + testText + ".test");
        softAssertions.assertAll();
    }
}

