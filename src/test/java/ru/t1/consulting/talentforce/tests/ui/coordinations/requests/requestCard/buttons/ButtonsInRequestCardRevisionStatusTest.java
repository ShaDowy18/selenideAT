package ru.t1.consulting.talentforce.tests.ui.coordinations.requests.requestCard.buttons;

import com.codeborne.selenide.Selenide;
import io.qameta.allure.AllureId;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Story;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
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
@Story("Кнопки в форме просмотра заявки в статусе \"На доработке\"")
public class ButtonsInRequestCardRevisionStatusTest extends BaseTest {

    private static UserModel user;
    private static UserModel recruiter;
    private static String requestId;

    @BeforeAll
    public static void prepareTD() {
        user = userManager.createUser(idRoleAutoRecruiter);
        recruiter = userManager.createUser(idRoleAutoRecruiter);

        scenarioManager.inactiveMainCoordinationScenario(CoordinationScenarioManager.EntityType.REQUEST);
        sql.getSQLCoordination().deleteNotConfirmedRequest();
        sql.setAllDaysAsWorking();
        Selenide.sleep(100);
        scenarioManager.createScenario("Автотестовый", user.getId(), recruiter);
        requestId = new CoordinationApiManager(user).createVacancyRequest(user, recruiter);
        new CoordinationApiManager(user).sendCoordination(requestId);
        new CoordinationApiManager(recruiter).toRevision(requestId);
    }

    @AfterAll
    public static void deleteTD() {
        scenarioManager.activeMainCoordinationScenario(CoordinationScenarioManager.EntityType.REQUEST);
        userManager.deleteUser(user);
        userManager.deleteUser(recruiter);
        vacancyRequestManager.deleteRequest(requestId);
    }

    @Test
    @AllureId("28445")
    @DisplayName("Просмотр заявки в статусе \"На доработке\" от лица автора")
    public void buttonsInRequestCardByAuthor() {
        openPage(user, RequestViewPage.class, requestId)
                .checkButtonVisible("Отменить")
                .checkButtonVisible("Редактировать");
    }

    @Test
    @AllureId("28446")
    @DisplayName("Просмотр заявки в статусе \"На доработке\" от лица согласующего")
    public void buttonsInRequestCardByActiveCoordinator() {
        openPage(recruiter, RequestViewPage.class, requestId)
                .checkNoButton();
    }
}
