package ru.t1.consulting.talentforce.tests.ui.coordinations.requests.requestCard;

import io.qameta.allure.*;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.parallel.Isolated;
import ru.t1.consulting.talentforce.api.service.coordination.CoordinationApiManager;
import ru.t1.consulting.talentforce.db.model.UserModel;
import ru.t1.consulting.talentforce.pages.coordinations.RequestViewPage;
import ru.t1.consulting.talentforce.testdata.entitiesManager.CoordinationScenarioManager;
import ru.t1.consulting.talentforce.tests.BaseTest;
import ru.t1.consulting.talentforce.utils.annotation.Ui;

import java.util.List;

import static ru.t1.consulting.talentforce.steps.LoginSteps.openPage;
import static ru.t1.consulting.talentforce.utils.extentions.UiTestExtension.idRoleAutoRecruiter;

@Ui
@Isolated
@TmsLink("HRCRM-9788")
@Epic("Согласование 3.0")
@Feature("Согласование заявок")
@DisplayName("Карточка просмотра заявки")
@Story("Правая панель \"План\" в форме просмотра заявки на вакансию")
public class ViewPlanBlockInRequestCardTest extends BaseTest {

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
        scenarioManager.createScenarioWithTwoStages("Автотестовый первый этап", user.getId(), admin, gtd.getValueX(), gtd.getValueX());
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

    @Test
    @AllureId("28451")
    @DisplayName("Отображение информации в блоке план")
    public void displayingPlanBlock() {
        openPage(user, RequestViewPage.class, requestId)
                .checkPanelVisible(false)
                .openPlanPanel()
                .checkPanelVisible(true)
                .checkStages(List.of("Автотестовый первый этап", "Автотестовый второй этап"))
                .checkStageActivity("Автотестовый первый этап")
                .checkStageCoordinators("Автотестовый первый этап", admin)
                .checkCoordinationIcon("Автотестовый первый этап", "Ожидается согласование");
    }
}
