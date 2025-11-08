package ru.t1.consulting.talentforce.tests.ui.candidates.candidateImport.fromFile;

import io.qameta.allure.AllureId;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.TmsLink;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import ru.t1.consulting.talentforce.db.model.UserModel;
import ru.t1.consulting.talentforce.pages.candidates.CandidatePage;
import ru.t1.consulting.talentforce.tests.BaseTest;
import ru.t1.consulting.talentforce.utils.annotation.Priority;
import ru.t1.consulting.talentforce.utils.annotation.PriorityLevel;
import ru.t1.consulting.talentforce.utils.annotation.Ui;
import ru.t1.consulting.talentforce.utils.extentions.UiTestExtension;

import static ru.t1.consulting.talentforce.steps.LoginSteps.openPage;

@Ui
@TmsLink("HRCRM-6854")
@Priority(PriorityLevel.LOW)
@Epic("Кандидаты")
@Feature("Импорт кандидатов из файлов")
@DisplayName("Негативные проверки. Импорт файлов разных форматов, размера")
public class ImportInvalidFilesTest extends BaseTest {

    private UserModel user;

    @BeforeEach
    public void prepareTD() {
        user = userManager.createUser();
        userManager.setRole(user, UiTestExtension.idRoleAutoRecruiter);
    }

    @AfterEach
    public void cleanTD() {
        userManager.deleteUser(user);
    }

    @Test
    @AllureId("721")
    @DisplayName("ТК1. Файл недопустимого формата")
    public void importInvalidFormatFile() {
        openPage(user, CandidatePage.class)
                .addCandidateImport()
                .clickImportType("Групповой импорт резюме")
                .uploadInvalidDocument("src/test/resources/file/MichaelScott.png", "Один из файлов имеет неверный формат");
    }

    @Test
    @AllureId("772")
    @DisplayName("ТК2. Файл недопустимого размера")
    public void importInvalidSizeFile() {
        openPage(user, CandidatePage.class)
                .addCandidateImport()
                .clickImportType("Групповой импорт резюме")
                .uploadInvalidDocument("src/test/resources/file/29mb-file.docx", "Документы не более 20 Мб");
    }
}
