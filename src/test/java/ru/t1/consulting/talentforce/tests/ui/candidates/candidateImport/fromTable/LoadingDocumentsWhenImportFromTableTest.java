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
import ru.t1.consulting.talentforce.pages.elements.table.DocumentTable;
import ru.t1.consulting.talentforce.tests.BaseTest;
import ru.t1.consulting.talentforce.utils.annotation.Priority;
import ru.t1.consulting.talentforce.utils.annotation.PriorityLevel;
import ru.t1.consulting.talentforce.utils.annotation.Ui;
import ru.t1.consulting.talentforce.utils.extentions.UiTestExtension;

import java.io.File;
import java.util.List;

import static com.codeborne.selenide.Selenide.page;
import static org.assertj.core.api.Assertions.assertThat;
import static ru.t1.consulting.talentforce.steps.LoginSteps.openPage;

@Ui
@TmsLink("HRCRM-6959")
@Owner("atsurupa")
@Priority(PriorityLevel.HIGH)
@Epic("Кандидаты")
@Feature("Импорт кандидатов из таблицы")
@DisplayName("Загрузка документов при импорте из таблицы")
public class LoadingDocumentsWhenImportFromTableTest extends BaseTest {

    private UserModel user;

    @BeforeEach
    public void prepareTD() {
        user = userManager.createUser();
        userManager.setRole(user, UiTestExtension.idRoleAutoRecruiter);
    }

    @AfterEach
    public void cleanTD() {
        candidateManager.deleteAllCandidatesOfUser(user);
        userManager.deleteUser(user);
    }

    @Test
    @AllureId("717")
    @DisplayName("Загрузка документов при импорте из таблицы")
    public void loadingDocumentsWhenImportFromTable() {
        openPage(user, CandidatePage.class)
                .addCandidateImport()
                .clickImportType("Импорт через шаблон")
                .uploadValidDocument("src/test/resources/file/import_from_table/Candidates_for_import.xlsx")
                .checkButtonActivity("Далее", true)
                .clickCheckboxAddResumeFiles(true)
                .checkVisibilityOfDocumentUploadField()
                .uploadValidDocument("src/test/resources/file/import_from_table/4444.docx")
                .checkButtonActivity("Добавить ещё", true)
                .clickAddMore()
                .checkVisibilityOfDocumentUploadField()
                .uploadValidDocument("src/test/resources/file/import_from_table/5555.docx")
                .checkButtonActivity("Добавить ещё", true)
                .clickFurther()
                .checkImportStatus("Завершено.")
                .clickComplete();
        List<CandidateModel> candidates = sql.getSQLCandidates().getLastCandidates(user.getId());
        assertThat(candidates).hasSize(2);
        String documentName0;
        String documentName1;
        if (candidates.get(0).getLast_name().equals("Автотестовый_1")) {
            documentName0 = "4444";
            documentName1 = "5555";
        } else {
            documentName0 = "5555";
            documentName1 = "4444";
        }
        openPage(CandidateViewPage.class, candidates.get(0).getId())
                .checkCandidateFio(candidates.get(0).getName())
                .getResumeTab()
                .checkDesiredPosition("MEGA worker");
        page(CandidateViewPage.class)
                .goToTab(CandidateViewPage.Tabs.DOCUMENTS)
                .getDocumentTable()
                .checkTableVisibility()
                .checkDocumentVisible(documentName0, true);
        File doc = page(DocumentTable.class)
                .downloadDocument(documentName0);
        checkDownloadWordDocument(doc, candidates.get(0).getLast_name());

        openPage(CandidateViewPage.class, candidates.get(1).getId())
                .checkCandidateFio(candidates.get(1).getName()).getResumeTab()
                .checkDesiredPosition("MEGA worker");
        page(CandidateViewPage.class)
                .goToTab(CandidateViewPage.Tabs.DOCUMENTS)
                .getDocumentTable()
                .checkTableVisibility()
                .checkDocumentVisible(documentName1, true);
        doc = page(DocumentTable.class)
                .downloadDocument(documentName1);
        checkDownloadWordDocument(doc, candidates.get(1).getLast_name());
    }
}
