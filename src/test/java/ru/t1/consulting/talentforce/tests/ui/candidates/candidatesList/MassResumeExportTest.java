package ru.t1.consulting.talentforce.tests.ui.candidates.candidatesList;

import io.qameta.allure.AllureId;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.TmsLink;
import org.junit.jupiter.api.*;
import ru.t1.consulting.talentforce.api.service.administration.Recovery;
import ru.t1.consulting.talentforce.config.TestConfig;
import ru.t1.consulting.talentforce.db.model.CandidateModel;
import ru.t1.consulting.talentforce.db.model.UserModel;
import ru.t1.consulting.talentforce.pages.candidates.CandidatePage;
import ru.t1.consulting.talentforce.pages.elements.Alert;
import ru.t1.consulting.talentforce.pages.elements.modalwindows.candidates.ExportResumeModalWindow;
import ru.t1.consulting.talentforce.testdata.SQL.SQL;
import ru.t1.consulting.talentforce.tests.BaseTest;
import ru.t1.consulting.talentforce.utils.annotation.Priority;
import ru.t1.consulting.talentforce.utils.annotation.PriorityLevel;
import ru.t1.consulting.talentforce.utils.annotation.Ui;
import ru.t1.consulting.talentforce.utils.extentions.UiTestExtension;

import java.io.File;

import static com.codeborne.selenide.Selenide.page;
import static io.qameta.allure.Allure.step;
import static ru.t1.consulting.talentforce.pages.elements.modalwindows.candidates.ExportResumeModalWindow.ColumnResume.*;
import static ru.t1.consulting.talentforce.steps.LoginSteps.openPage;

@Ui
@TmsLink("HRCRM-9229")
@Priority(PriorityLevel.MEDIUM)
@Epic("Кандидаты")
@Feature("Список кандидатов")
@DisplayName("Массовые Экспорт резюме в xls")
public class MassResumeExportTest extends BaseTest {

    private UserModel user;
    private UserModel admin;
    private CandidateModel candidate1;
    private CandidateModel candidate2;

    @BeforeEach
    public void prepareTD() {
        user = userManager.createUser(UiTestExtension.idRoleAutoRecruiter);
        candidate1 = candidateManager.createCandidate(user);
        candidate2 = candidateManager.createCandidate(user);
        admin = userManager.createAdmin();
        new Recovery(admin).clearRedisCache();
    }

    @AfterEach
    public void deleteTD() {
        userManager.deleteUser(user);
        candidateManager.deleteCandidate(candidate1);
        candidateManager.deleteCandidate(candidate2);
        userManager.deleteUser(admin);
    }

    @Test
    @AllureId("1186")
    @Tag("Smoke")
    @DisplayName("ТК1. Экспорт резюме в xls ")
    public void exportResumeToXls() {
        openPage(user, CandidatePage.class)
                .clickMassSelectButton()
                .selectRow(candidate1.getName())
                .selectRow(candidate2.getName());
        ExportResumeModalWindow exportResumeModalWindow = page(CandidatePage.class)
                .massExportResume()
                .checkDisableFIO()
                .checkCheckboxes(false)
                .clickSelectAll()
                .checkCheckboxes(true);
        File doc = exportResumeModalWindow
                .clickButtonSave();
        new Alert().checkStatus(true).checkText("Кандидаты экспортированы в XLS формате");
        exportResumeModalWindow
                .checkDownloadExportFile(doc, candidate1, candidate2);
    }

    @Test
    @AllureId("1187")
    @DisplayName("ТК2. Отмена Экспорт резюме в xls ")
    public void cancelResumeExportToXls() {
        openPage(user, CandidatePage.class)
                .clickMassSelectButton()
                .selectRow(candidate1.getName())
                .selectRow(candidate2.getName());
        page(CandidatePage.class)
                .massExportResume()
                .checkDisableFIO()
                .checkCheckboxes(false)
                .clickSelectAll()
                .checkCheckboxes(true)
                .clickButtonCancel();
    }

    @Test
    @AllureId("25177")
    @DisplayName("ТК3. Выгрузка при нескольких резюме кандидата")
    public void exportCandidateWithSeveralResume() {
        SQL.NameId source = sql.getSourceCandidate();
        step("Подготовка ТД", () ->
                candidateManager.addResume(candidate1.getId(), user.getId(), source.getId(), 0));
        openPage(user, CandidatePage.class)
                .clickMassSelectButton()
                .selectRow(candidate1.getName());
        ExportResumeModalWindow exportResumeModalWindow = page(CandidatePage.class)
                .massExportResume()
                .checkDisableFIO()
                .checkCheckboxes(false)
                .clickSelectAll()
                .checkCheckboxes(true);
        File doc = exportResumeModalWindow
                .clickButtonSave();
        new Alert().checkStatus(true).checkText("Кандидаты экспортированы в XLS формате");
        exportResumeModalWindow
                .checkDownloadExportFile(doc, candidate1)
                .checkFieldOfDownloadExportFile(doc, RESUME_LINK, 1, "https://" + source.getName() + ".ru/");
    }

    @Test
    @AllureId("25482")
    @DisplayName("ТК4. Проверка ссылки на страницу кандидата при экспорте")
    public void checkLinkToPageWhenExportResume() {
        openPage(user, CandidatePage.class)
                .clickMassSelectButton()
                .selectRow(candidate1.getName())
                .selectRow(candidate2.getName());
        ExportResumeModalWindow exportResumeModalWindow = page(CandidatePage.class)
                .massExportResume()
                .checkDisableFIO()
                .checkCheckboxes(false)
                .clickSelectField(LINK)
                .checkCheckboxActivity(LINK, true);
        File doc = exportResumeModalWindow
                .clickButtonSave();
        new Alert()
                .checkAlert("Кандидаты экспортированы в XLS формате", true);
        exportResumeModalWindow
                .checkFieldOfDownloadExportFile(doc, FIO, 1, 0,
                        candidate1.getName())
                .checkFieldOfDownloadExportFile(doc, LINK, 1, 1,
                        TestConfig.config.url() + "/candidates/" + candidate1.getId());
    }
}
