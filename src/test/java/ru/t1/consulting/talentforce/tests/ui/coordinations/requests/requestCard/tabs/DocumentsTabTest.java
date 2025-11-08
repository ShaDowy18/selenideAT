package ru.t1.consulting.talentforce.tests.ui.coordinations.requests.requestCard.tabs;

import io.qameta.allure.*;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.parallel.Isolated;
import ru.t1.consulting.talentforce.api.service.coordination.CoordinationApiManager;
import ru.t1.consulting.talentforce.db.model.UserModel;
import ru.t1.consulting.talentforce.pages.coordinations.CoordinationViewPage;
import ru.t1.consulting.talentforce.pages.coordinations.RequestViewPage;
import ru.t1.consulting.talentforce.pages.elements.tabs.DocumentTab;
import ru.t1.consulting.talentforce.testdata.entitiesManager.CoordinationScenarioManager;
import ru.t1.consulting.talentforce.tests.BaseTest;
import ru.t1.consulting.talentforce.utils.MoscowDateAndTimeConverter;
import ru.t1.consulting.talentforce.utils.annotation.Ui;

import java.io.File;

import static ru.t1.consulting.talentforce.steps.LoginSteps.openPage;
import static ru.t1.consulting.talentforce.utils.extentions.UiTestExtension.idRoleAutoRecruiter;

@Ui
@Isolated
//@ResourceLock("requestPlan")
@TmsLink("HRCRM-9791")
@Epic("Согласование 3.0")
@Feature("Согласование заявок")
@DisplayName("Карточка просмотра заявки")
@Story("Вкладка \"Документы\"")
public class DocumentsTabTest extends BaseTest {

    private UserModel user;
    private UserModel recruiter;
    private String requestId;

    @BeforeEach
    public void prepareTD() {
        scenarioManager.inactiveMainCoordinationScenario(CoordinationScenarioManager.EntityType.REQUEST);
        sql.getSQLCoordination().deleteNotConfirmedRequest();
        sql.setAllDaysAsWorking();
        user = userManager.createUser(idRoleAutoRecruiter);
        recruiter = userManager.createUser(idRoleAutoRecruiter);
        scenarioManager.createScenario("Автотестовый", user.getId(), recruiter);
        requestId = new CoordinationApiManager(user).createVacancyRequest(user, recruiter);
        new CoordinationApiManager(user).sendCoordination(requestId);
    }

    @AfterEach
    public void deleteTD() {
        scenarioManager.activeMainCoordinationScenario(CoordinationScenarioManager.EntityType.REQUEST);
        userManager.deleteUser(user);
        userManager.deleteUser(recruiter);
        sql.getSQLCoordination().deleteRequest(requestId);
    }

    @Test
    @AllureId("1285")
    @DisplayName("Вкладка \"Документы\"")
    public void documentsTab() {
        DocumentTab tab = openPage(recruiter, RequestViewPage.class, requestId)
                .goToTab(CoordinationViewPage.Tabs.DOCUMENTS)
                .getDocumentTab();
        int countDoc = tab.getCountDocuments();
        String date = MoscowDateAndTimeConverter.formatDDMMYYYY_HHMM();
        tab.uploadDocument("src/test/resources/file/29mb-file.docx")
                .checkErrorMessage()
                .checkCountDocuments(0)
                .uploadDocument("src/test/resources/file/test_document.docx")
                .checkCountDocuments(1)
                .checkDocument("test_document.docx", recruiter, date);
        File doc = tab
                .downloadVacancyDocument();
        checkDownloadWordDocument(doc, "Тест");
        tab.deleteDocument()
                .checkCountDocuments(countDoc);
    }
}
