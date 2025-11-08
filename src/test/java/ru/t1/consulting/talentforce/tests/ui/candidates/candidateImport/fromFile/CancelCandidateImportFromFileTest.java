package ru.t1.consulting.talentforce.tests.ui.candidates.candidateImport.fromFile;

import com.codeborne.selenide.Selenide;
import io.qameta.allure.AllureId;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.TmsLink;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import ru.t1.consulting.talentforce.db.model.CandidateModel;
import ru.t1.consulting.talentforce.db.model.UserModel;
import ru.t1.consulting.talentforce.pages.candidates.CandidatePage;
import ru.t1.consulting.talentforce.pages.elements.modalwindows.candidates.ImportingCandidateModalWindow;
import ru.t1.consulting.talentforce.tests.BaseTest;
import ru.t1.consulting.talentforce.utils.annotation.Priority;
import ru.t1.consulting.talentforce.utils.annotation.PriorityLevel;
import ru.t1.consulting.talentforce.utils.annotation.Ui;
import ru.t1.consulting.talentforce.utils.extentions.UiTestExtension;

import static com.codeborne.selenide.Selenide.page;
import static org.assertj.core.api.AssertionsForClassTypes.assertThat;
import static ru.t1.consulting.talentforce.steps.LoginSteps.openPage;

@Ui
@TmsLink("HRCRM-6808")
@Priority(PriorityLevel.MEDIUM)
@Epic("Кандидаты")
@Feature("Импорт кандидатов из файлов")
@DisplayName("Отмена импорта кандидатов из файлов")
public class CancelCandidateImportFromFileTest extends BaseTest {

    private UserModel user;


    @BeforeEach
    public void prepareTD() {
        user = userManager.createUser();
        userManager.setRole(user, UiTestExtension.idRoleAutoRecruiter);
    }

    @AfterEach
    public void afterEach() {
        userManager.deleteUser(user);
    }

    @Test
    @AllureId("723")
    @DisplayName("ТК1. Отмена импорта до загрузки файлов")
    public void cancelImportAtFileUploadStep() {
        openPage(user, CandidatePage.class)
                .addCandidateImport()
                .clickImportType("Групповой импорт резюме")
                .clickCancel();
        page(CandidatePage.class)
                .checkCandidateTable(true);
    }

    @Test
    @AllureId("773")
    @DisplayName("ТК2. Отмена импорта после завершения загрузки файлов")
    public void cancelImportAfterFileUpload() {
        openPage(user, CandidatePage.class)
                .addCandidateImport()
                .clickImportType("Групповой импорт резюме")
                .uploadValidDocument("src/test/resources/file/standard_resume.doc")
                .checkImportStatus("Распознавание завершено")
                .checkButtonActivity("Завершить", true);
        CandidateModel candidate = sql.getSQLCandidates().getLastCandidate(user.getId());
        assertThat(candidate.getLast_name()).isEqualTo("Дасаев");
        ImportingCandidateModalWindow importWindow = page(ImportingCandidateModalWindow.class)
                .checkDeleteCandidate(candidate.getId(), false)
                .clickCancel();
        Selenide.sleep(1000);
        importWindow
                .checkDeleteCandidate(candidate.getId(), true);
    }
}
