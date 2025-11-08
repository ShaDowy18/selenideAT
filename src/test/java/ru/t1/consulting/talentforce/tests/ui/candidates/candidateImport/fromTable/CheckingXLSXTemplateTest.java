package ru.t1.consulting.talentforce.tests.ui.candidates.candidateImport.fromTable;

import io.qameta.allure.*;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import ru.t1.consulting.talentforce.db.model.UserModel;
import ru.t1.consulting.talentforce.pages.candidates.CandidatePage;
import ru.t1.consulting.talentforce.pages.elements.modalwindows.candidates.ImportingCandidateModalWindow;
import ru.t1.consulting.talentforce.tests.BaseTest;
import ru.t1.consulting.talentforce.utils.annotation.Priority;
import ru.t1.consulting.talentforce.utils.annotation.PriorityLevel;
import ru.t1.consulting.talentforce.utils.annotation.Ui;
import ru.t1.consulting.talentforce.utils.extentions.UiTestExtension;

import java.io.File;

import static ru.t1.consulting.talentforce.steps.LoginSteps.openPage;

@Ui
@TmsLink("HRCRM-6961")
@Owner("atsurupa")
@Priority(PriorityLevel.MEDIUM)
@Epic("Кандидаты")
@Feature("Импорт кандидатов из таблицы")
@DisplayName("Проверка шаблона XLSX")
public class CheckingXLSXTemplateTest extends BaseTest {

    public UserModel user;

    @BeforeEach
    public void preparedTD() {
        user = userManager.createUser(UiTestExtension.idRoleAutoRecruiter);
    }

    @AfterEach
    public void deleteTD() {
        userManager.deleteUser(user);
    }

    @Test
    @AllureId("719")
    @DisplayName("Проверка шаблона XLSX")
    public void checkingXLSXTemplate() {
        ImportingCandidateModalWindow importWindow = openPage(user, CandidatePage.class)
                .addCandidateImport()
                .clickImportType("Импорт через шаблон");
        File doc = importWindow
                .downloadImportTemplate();
        importWindow
                .checkDownloadImportTemplate(doc);
    }

}
