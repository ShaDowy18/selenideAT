package ru.t1.consulting.talentforce.tests.ui.candidates.candidateImport.fromTable;

import com.codeborne.selenide.Selenide;
import io.qameta.allure.*;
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

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static ru.t1.consulting.talentforce.steps.LoginSteps.openPage;

@Ui
@TmsLink("HRCRM-6871")
@Owner("atsurupa")
@Priority(PriorityLevel.HIGH)
@Epic("Кандидаты")
@Feature("Импорт кандидатов из таблицы")
@DisplayName("Отмена импорта кандидатов из таблицы")
public class CancelCandidateImportFromTableTest extends BaseTest {

    private UserModel user;

    @BeforeEach
    public void prepareTD() {
        user = userManager.createUser(UiTestExtension.idRoleAutoRecruiter);
    }

    @AfterEach
    public void afterEach() {
        candidateManager.deleteAllCandidatesOfUser(user);
        userManager.deleteUser(user);
    }

    @Test
    @AllureId("681")
    @DisplayName("ТК1. Отмена импорта на шаге загрузки XLSX-файла")
    public void canselImportAtFileUploadStep() {
        openPage(user, CandidatePage.class)
                .addCandidateImport()
                .clickImportType("Импорт через шаблон")
                .clickCancel();
        new CandidatePage()
                .checkCandidateTable(true);
    }

    @Test
    @AllureId("778")
    @DisplayName("ТК2. Отмена импорта в окне с превью таблицы")
    public void canselImportInTablePreviewWindow() {
        openPage(user, CandidatePage.class)
                .addCandidateImport()
                .clickImportType("Импорт через шаблон")
                .uploadValidDocument("src/test/resources/file/import_from_table/Candidates_for_import.xlsx")
                .checkButtonActivity("Далее", true)
                .clickCancel();
        new CandidatePage()
                .checkCandidateTable(true);
    }

    @Test
    @AllureId("779")
    @DisplayName("ТК3. Отмена импорта после завершения")
    public void cancelImportAfterCompletion() {
        ImportingCandidateModalWindow importWindow = openPage(user, CandidatePage.class)
                .addCandidateImport()
                .clickImportType("Импорт через шаблон")
                .uploadValidDocument("src/test/resources/file/import_from_table/Candidates_for_import.xlsx")
                .checkButtonActivity("Далее", true)
                .clickFurther()
                .checkButtonActivity("Завершить", true);
        List<CandidateModel> candidates = sql.getSQLCandidates().getLastCandidates(user.getId());
        assertThat(candidates).hasSize(2);
        importWindow
                .checkDeleteCandidateWhenCancelImportFromTable(candidates.get(0).getId(), false)
                .checkDeleteCandidateWhenCancelImportFromTable(candidates.get(1).getId(), false)
                .clickCancel();
        Selenide.sleep(2000);
        new CandidatePage()
                .checkCandidateTable(true);
        assertThat(sql.getSQLCandidates().getLastCandidates(user.getId())).hasSize(0);
    }
}
