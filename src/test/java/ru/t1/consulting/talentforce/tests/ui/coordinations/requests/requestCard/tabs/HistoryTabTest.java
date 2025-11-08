package ru.t1.consulting.talentforce.tests.ui.coordinations.requests.requestCard.tabs;

import io.qameta.allure.*;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.parallel.Isolated;
import ru.t1.consulting.talentforce.api.service.coordination.CoordinationApiManager;
import ru.t1.consulting.talentforce.db.model.UserModel;
import ru.t1.consulting.talentforce.pages.coordinations.RequestViewPage;
import ru.t1.consulting.talentforce.pages.elements.tabs.vacancy.HistoryTab;
import ru.t1.consulting.talentforce.testdata.entitiesManager.CoordinationScenarioManager;
import ru.t1.consulting.talentforce.tests.BaseTest;
import ru.t1.consulting.talentforce.utils.annotation.Ui;

import java.time.LocalDateTime;

import static ru.t1.consulting.talentforce.steps.LoginSteps.openPage;
import static ru.t1.consulting.talentforce.utils.extentions.UiTestExtension.idRoleAutoRecruiter;

@Ui
@Isolated
@Owner("svfedorov")
@TmsLink("HRCRM-13791")
@Epic("Согласование 3.0")
@Feature("Согласование заявок")
@DisplayName("Карточка просмотра заявки")
@Story("Вкладка \"История\"")
public class HistoryTabTest extends BaseTest {

    private UserModel user;
    private UserModel recruiter;
    private UserModel coordinatingUser;
    private String requestId;

    @BeforeEach
    public void createTD() {
        scenarioManager.inactiveMainCoordinationScenario(CoordinationScenarioManager.EntityType.REQUEST);
        user = userManager.createUser(idRoleAutoRecruiter);
        recruiter = userManager.createUser(idRoleAutoRecruiter);
        coordinatingUser = userManager.createUser(idRoleAutoRecruiter);
        scenarioManager.createScenario("Автотестовый", user.getId(), recruiter);
        requestId = new CoordinationApiManager(user).createVacancyRequest(user, recruiter);
        new CoordinationApiManager(user).sendCoordination(requestId);
    }

    @AfterEach
    public void clean() {
        scenarioManager.activeMainCoordinationScenario(CoordinationScenarioManager.EntityType.REQUEST);
        userManager.deleteUser(user);
        userManager.deleteUser(recruiter);
        userManager.deleteUser(coordinatingUser);
        sql.getSQLCoordination().deleteRequest(requestId);
    }

    @Test
    @AllureId("28407")
    @DisplayName("Вкладка \"История\"")
    public void historyTab() {
        new CoordinationApiManager(recruiter).redirect(requestId, coordinatingUser);
        LocalDateTime changeTime = LocalDateTime.now();
        new CoordinationApiManager(coordinatingUser).toRevision(requestId);
        openPage(user, RequestViewPage.class, requestId)
                .goToTab(HistoryTab.class)
                .checkRecord(HistoryTab.RecordType.REDIRECTED, changeTime, recruiter, coordinatingUser.getLast_name() + " " + coordinatingUser.getFirst_name())
                .checkRecord(HistoryTab.RecordType.SENT_FOR_REVISION, changeTime, coordinatingUser, "АТ На доработку")
                .checkRecord(HistoryTab.RecordType.CHANGE_VALUE_RECORD, changeTime, coordinatingUser, "Статус согласования", "На согласовании", "На доработке");
    }
}
