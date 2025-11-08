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
import static com.codeborne.selenide.Selenide.refresh;
import static ru.t1.consulting.talentforce.steps.LoginSteps.openPage;

@Ui
@TmsLink("HRCRM-6830")
@Priority(PriorityLevel.MEDIUM)
@Epic("Кандидаты")
@Feature("Импорт кандидатов из файлов")
@DisplayName("Отображение статуса при повторном открытии окна импорта")
public class ReopeningImportWindowTest extends BaseTest {

    private UserModel user;

    @BeforeEach
    public void prepareTD() {
        user = userManager.createUser(UiTestExtension.idRoleAutoRecruiter);
    }

    @AfterEach
    public void afterEach() {
        userManager.deleteUser(user);
    }

    @Test
    @AllureId("724")
    @DisplayName("ТК1. Проверка отображения статуса при выполнении импорта")
    public void performingImport() {
        openPage(user, CandidatePage.class)
                .addCandidateImport()
                .clickImportType("Групповой импорт резюме")
                .uploadDocuments("src/test/resources/file/resumes");
        refresh();
        page(CandidatePage.class)
                .addCandidateImport()
                .clickImportType("Групповой импорт резюме")
                .checkImportStatus("Распознавание файлов резюме")
                .checkImportStatus("Распознавание завершено")
                .clickComplete()
                .checkCandidateTable(true);
    }

    @Test
    @AllureId("774")
    @DisplayName("ТК2. Проверка отмены импорта при повторном открытии окна импорта")
    public void cancelImportAfterReopeningWindow() {
        openPage(user, CandidatePage.class)
                .addCandidateImport()
                .clickImportType("Групповой импорт резюме")
                .uploadValidDocument("src/test/resources/file/standard_resume.doc")
                .checkButtonActivity("Завершить", true);
        CandidateModel candidate = sql.getSQLCandidates().getLastCandidate(user.getId());
        ImportingCandidateModalWindow importWindow = page(ImportingCandidateModalWindow.class)
                .checkDeleteCandidate(candidate.getId(), false);
        refresh();
        page(CandidatePage.class)
                .addCandidateImport()
                .clickImportType("Групповой импорт резюме")
                .checkImportStatus("Распознавание завершено")
                .checkButtonActivity("Завершить", true)
                .clickCancel();
        Selenide.sleep(1000);
        importWindow
                .checkDeleteCandidate(candidate.getId(), true);
    }

    //    @Test
//    @DisplayName("ТК3. Проверка процесса отображения статуса при отмене импорта")
//    public void cancelingImport() {
//
//        step("Выполнить процесс импорта",() -> {
//            step(" Импорт выполнен, отображается кнопки Завершить и Отмена");
//});
//        step("Нажать на кнопку Отмена",() -> {
//            step(" Начался процесс отмены импорта, отображается список кандидатов");
//});
//        step("В момент отмены импорта, нажать Импортировать, выбрать импорт из шаблона", () -> {
//            step("Отображается процесс отмены импорта");
//        });
//    }
    //todo написать, после того как будет реализована отмена импорта в фоновом режиме
}
