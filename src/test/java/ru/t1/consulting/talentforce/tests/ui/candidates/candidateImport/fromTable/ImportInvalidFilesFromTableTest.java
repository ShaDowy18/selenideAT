package ru.t1.consulting.talentforce.tests.ui.candidates.candidateImport.fromTable;

import io.qameta.allure.*;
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
@Issue("HRCRM-10597") //FRONT. Переименовать текст в попапах импорта
@TmsLink("HRCRM-6960")
@Owner("atsurupa")
@Priority(PriorityLevel.LOW)
@Epic("Кандидаты")
@Feature("Импорт кандидатов из таблицы")
@DisplayName("Негативные проверки. Импорт кандидатов. Загрузка файлов разных форматов")
public class ImportInvalidFilesFromTableTest extends BaseTest {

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
    @AllureId("718")
    @DisplayName("ТК1. Файл недопустимого формата")
    public void importInvalidFormatFile() {
        openPage(user, CandidatePage.class)
                .addCandidateImport()
                .clickImportType("Импорт через шаблон")
                .uploadInvalidDocument("src/test/resources/file/MichaelScott.png", "Неверный формат файла");
    }

    @Test
    @AllureId("780")
    @DisplayName("ТК2. Файл недопустимого размера")
    public void importInvalidSizeFile() {
        openPage(user, CandidatePage.class)
                .addCandidateImport()
                .clickImportType("Импорт через шаблон")
                .uploadInvalidDocument("src/test/resources/file/import_from_table/29mb-file.xlsx", "Документ не более 20 Мб");
    }
}
