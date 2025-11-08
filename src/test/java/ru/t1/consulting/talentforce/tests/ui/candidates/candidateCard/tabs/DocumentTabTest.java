package ru.t1.consulting.talentforce.tests.ui.candidates.candidateCard.tabs;

import io.qameta.allure.*;
import org.junit.jupiter.api.*;
import ru.t1.consulting.talentforce.db.model.CandidateModel;
import ru.t1.consulting.talentforce.db.model.UserModel;
import ru.t1.consulting.talentforce.pages.candidates.CandidateViewPage;
import ru.t1.consulting.talentforce.pages.candidates.CandidateViewPage.Tabs;
import ru.t1.consulting.talentforce.pages.elements.table.DocumentTable;
import ru.t1.consulting.talentforce.tests.BaseTest;
import ru.t1.consulting.talentforce.utils.MoscowDateAndTimeConverter;
import ru.t1.consulting.talentforce.utils.annotation.Priority;
import ru.t1.consulting.talentforce.utils.annotation.PriorityLevel;
import ru.t1.consulting.talentforce.utils.annotation.Ui;
import ru.t1.consulting.talentforce.utils.extentions.UiTestExtension;

import java.io.File;

import static com.codeborne.selenide.Selenide.page;
import static com.codeborne.selenide.Selenide.refresh;
import static ru.t1.consulting.talentforce.pages.elements.table.DocumentTable.DocumentTableColumns.AUTHOR;
import static ru.t1.consulting.talentforce.pages.elements.table.DocumentTable.DocumentTableColumns.DATE_AND_TIME;
import static ru.t1.consulting.talentforce.steps.LoginSteps.openPage;

@Ui
@Owner("atsurupa")
@TmsLink("HRCRM-1672")
@Priority(PriorityLevel.HIGH)
@Epic("Кандидаты")
@Feature("Карточка кандидата")
@DisplayName("Вкладки")
@Story("Вкладка \"Документы\"")
public class DocumentTabTest extends BaseTest {

    private final static String documentName = "test_document.docx";
    private CandidateModel candidate;
    private UserModel user;
    private String date;

    @BeforeEach
    public void prepareTD() {
        user = userManager.createUser(UiTestExtension.idRoleAutoRecruiter);
        candidate = candidateManager.createCandidate();
        date = MoscowDateAndTimeConverter.formatDDMMYYYY_HH();
    }

    @AfterEach
    public void clearTD() {
        userManager.deleteUser(user);
        candidateManager.deleteCandidate(candidate);
    }

    @Test
    @AllureId("609")
    @Tag("Smoke")
    @Issue("HRCRM-12629")
    @DisplayName("ТК. Работа с сабпанелью \"Документы\"")
    public void workingWithDocuments() {
        DocumentTable documents = openPage(user, CandidateViewPage.class, candidate.getId())
                .goToTab(Tabs.DOCUMENTS)
                .getDocumentTab()
                .checkPresenceDocuments(false)
                .uploadDocument("src/test/resources/file/29mb-file.docx")
                .checkErrorMessage()
                .checkPresenceDocuments(false)
                .uploadDocument("src/test/resources/file/" + documentName)
                .getDocumentTable()
                .checkCountDocuments(1)
                .checkDocumentVisible(documentName, true)
                .checkDocumentField(AUTHOR, documentName, user.getFirst_name())
                .checkDocumentField(DATE_AND_TIME, documentName, date);
        File doc = documents.downloadDocument(documentName);
        checkDownloadWordDocument(doc, "Тест");
        documents.deleteDocument(documentName);
        refresh();
        page(CandidateViewPage.class)
                .goToTab(Tabs.DOCUMENTS)
                .getDocumentTab()
                .checkPresenceDocuments(false);
    }
}