package ru.t1.consulting.talentforce.tests.ui.coordinations.requests.requestCard;

import io.qameta.allure.*;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.parallel.Isolated;
import ru.t1.consulting.talentforce.api.service.coordination.CoordinationApiManager;
import ru.t1.consulting.talentforce.db.model.UserModel;
import ru.t1.consulting.talentforce.pages.coordinations.RequestViewPage;
import ru.t1.consulting.talentforce.testdata.entitiesManager.CoordinationScenarioManager;
import ru.t1.consulting.talentforce.tests.BaseTest;
import ru.t1.consulting.talentforce.utils.annotation.Ui;

import static ru.t1.consulting.talentforce.steps.LoginSteps.openPage;
import static ru.t1.consulting.talentforce.utils.extentions.UiTestExtension.idRoleAutoRecruiter;

@Ui
@Isolated
@TmsLink("HRCRM-9788")
@Epic("Согласование 3.0")
@Feature("Карточка заявки на вакансию")
@DisplayName("Карточка просмотра заявки")
@Story("Отображение просроченной даты согласования")
public class OverdueStageDateTest extends BaseTest {

    private final UserModel admin = sql.getSQLUsers().getAdmin();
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
        scenarioManager.createScenario("Автотестовый первый этап", user.getId(), recruiter, 1);
        requestId = new CoordinationApiManager(user).createVacancyRequest(user, recruiter);
        new CoordinationApiManager(user).sendCoordination(requestId);
    }

    @AfterEach
    public void afterEach() {
        scenarioManager.deleteStages();
        scenarioManager.deleteScenario();
        sql.getSQLCoordination().deleteRequest(requestId);
        scenarioManager.activeMainCoordinationScenario(CoordinationScenarioManager.EntityType.REQUEST);
        userManager.deleteUser(user);
        userManager.deleteUser(recruiter);
    }

    //    @Test
    @AllureId("885")
    @DisplayName("Просроченность даты этапа")
    public void displayingPlanBlock() {
        openPage(user, RequestViewPage.class, requestId);
        // TODO узнать как сделать просроченную заявку
    }
}
