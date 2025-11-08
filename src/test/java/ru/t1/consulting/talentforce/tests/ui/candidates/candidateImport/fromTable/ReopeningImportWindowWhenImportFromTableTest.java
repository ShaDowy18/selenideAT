package ru.t1.consulting.talentforce.tests.ui.candidates.candidateImport.fromTable;

import com.codeborne.selenide.Condition;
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

import java.time.Duration;

import static com.codeborne.selenide.Selenide.page;
import static com.codeborne.selenide.Selenide.refresh;
import static ru.t1.consulting.talentforce.steps.LoginSteps.openPage;

@Ui
@TmsLink("HRCRM-6141")
@Owner("atsurupa")
@Priority(PriorityLevel.MEDIUM)
@Epic("Кандидаты")
@Feature("Импорт кандидатов из таблицы")
@DisplayName("Отображения статуса при повторном открытии окна импорта из таблицы")
public class ReopeningImportWindowWhenImportFromTableTest extends BaseTest {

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
    @AllureId("678")
    @DisplayName("ТК1. Проверка процесса статуса при выполнении импорта")
    public void reopeningImportWindowWhenCompleteImport() {
        openPage(user, CandidatePage.class)
                .addCandidateImport()
                .clickImportType("Импорт через шаблон")
                .uploadValidDocument("src/test/resources/file/import_from_table/Candidates_for_import_CheckStatus.xlsx")
                .checkButtonActivity("Далее", true)
                .clickFurther();
        refresh();
        openPage(CandidatePage.class)
                .addCandidateImport()
                .clickImportType("Импорт через шаблон")
                .checkImportStatus("Импорт файла...")
                .checkButtonActivity("Отменить", true, 60)
                .clickComplete();
    }

    @Test
    @AllureId("820")
    @DisplayName("ТК2. Проверка процесса статуса при отмене импорта")
    public void reopeningImportWindowWhenCancelImport() {
        openPage(user, CandidatePage.class)
                .addCandidateImport()
                .clickImportType("Импорт через шаблон")
                .uploadValidDocument("src/test/resources/file/import_from_table/Candidates_for_import_CheckStatus.xlsx")
                .checkButtonActivity("Далее", true)
                .clickFurther()
                .checkButtonActivity("Завершить", true, 60)
                .clickCancel();
        refresh();
        page(CandidatePage.class)
                .addCandidateImport()
                .clickImportType("Импорт через шаблон")
                .checkImportStatus("Отмена импорта...")
                .getSelf().shouldNotBe(Condition.visible, Duration.ofSeconds(120));
    }
}
