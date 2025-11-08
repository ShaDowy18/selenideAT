package ru.t1.consulting.talentforce.tests.ui.coordinations.requests.requestCard.buttons;

import com.codeborne.selenide.Selenide;
import io.qameta.allure.AllureId;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Story;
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

import static ru.t1.consulting.talentforce.steps.LoginSteps.openPage;
import static ru.t1.consulting.talentforce.utils.extentions.UiTestExtension.idRoleAutoRecruiter;

@Ui
@Isolated
@Epic("Согласование 3.0")
@Feature("Согласование заявок")
@DisplayName("Карточка просмотра заявки")
@Story("Кнопки в форме просмотра заявки в статусе \"Отменено\"")
public class ButtonsInRequestCardCancelStatusTest extends BaseTest {

    private UserModel user;
    private UserModel recruiter;
    private String requestId;

    @BeforeEach
    public void prepareTD() {
        user = userManager.createUser(idRoleAutoRecruiter);
        recruiter = userManager.createUser(idRoleAutoRecruiter);

        scenarioManager.inactiveMainCoordinationScenario(CoordinationScenarioManager.EntityType.REQUEST);
        sql.getSQLCoordination().deleteNotConfirmedRequest();
        sql.setAllDaysAsWorking();
        Selenide.sleep(100);
        scenarioManager.createScenario("Автотестовый", user.getId(), recruiter);
        requestId = new CoordinationApiManager(user).createVacancyRequest(user, recruiter);
        new CoordinationApiManager(user).sendCoordination(requestId);
        new CoordinationApiManager(user).cancel(requestId);
    }

    @AfterEach
    public void deleteTD() {
        scenarioManager.activeMainCoordinationScenario(CoordinationScenarioManager.EntityType.REQUEST);
        userManager.deleteUser(user);
        userManager.deleteUser(recruiter);
        vacancyRequestManager.deleteRequest(requestId);
    }

    @Test
    @AllureId("28448")
    @DisplayName("Форма просмотра заявки в статусе \"Отменено\"")
    public void buttonsInRequestCardByAuthor() {
        openPage(user, RequestViewPage.class, requestId)
                .checkNoButton();
    }
}
