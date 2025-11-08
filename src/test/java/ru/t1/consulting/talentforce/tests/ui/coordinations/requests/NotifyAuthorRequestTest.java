package ru.t1.consulting.talentforce.tests.ui.coordinations.requests;

import io.qameta.allure.*;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.parallel.Isolated;
import ru.t1.consulting.talentforce.api.service.coordination.CoordinationApiManager;
import ru.t1.consulting.talentforce.db.model.UserModel;
import ru.t1.consulting.talentforce.pages.coordinations.RequestViewPage;
import ru.t1.consulting.talentforce.pages.elements.tabs.MainNavigationSidebar;
import ru.t1.consulting.talentforce.testdata.entitiesManager.CoordinationScenarioManager;
import ru.t1.consulting.talentforce.tests.BaseTest;
import ru.t1.consulting.talentforce.utils.annotation.Ui;

import static com.codeborne.selenide.Selenide.page;
import static ru.t1.consulting.talentforce.steps.LoginSteps.openPage;
import static ru.t1.consulting.talentforce.utils.extentions.UiTestExtension.idRoleAutoRecruiter;

@Ui
@Isolated
@Owner("svfedorov")
@TmsLink("HRCRM-13791")
@Epic("Согласование 3.0")
@Feature("Согласование заявок")
@DisplayName("Уведомление участников согласования заявки на вакансию")
@Story("Уведомление автора заявки на вакансию")
public class NotifyAuthorRequestTest extends BaseTest {

    private UserModel user;
    private UserModel anotherUser;
    private UserModel recruiter;
    private String requestId;

    @BeforeEach
    public void preparedTD() {
        user = userManager.createUser(idRoleAutoRecruiter);
        anotherUser = userManager.createUser(idRoleAutoRecruiter);
        recruiter = userManager.createUser(idRoleAutoRecruiter);
        scenarioManager.inactiveMainCoordinationScenario(CoordinationScenarioManager.EntityType.REQUEST);
        String scenarioId = scenarioManager.createScenario("Автотестовый", user.getId(), true);
        scenarioManager.addStageWithTwoCoordinators("Автотестовый второй этап", scenarioId, user.getId(), recruiter, 0, CoordinationScenarioManager.Operator.OR);
        scenarioManager.addStageWithOneCoordinators("Автотестовый первый этап", scenarioId, user.getId(), anotherUser, 1, CoordinationScenarioManager.Operator.AND);
        requestId = new CoordinationApiManager(user).createVacancyRequest(user, recruiter);
        new CoordinationApiManager(user).sendCoordination(requestId);
    }

    @AfterEach
    public void deleteTD() {
        userManager.deleteUser(user);
        userManager.deleteUser(anotherUser);
        userManager.deleteUser(recruiter);
        scenarioManager.activeMainCoordinationScenario(CoordinationScenarioManager.EntityType.REQUEST);
    }

    @Test
    @AllureId("28554")
    @DisplayName("Уведомление автора о согласовании заявки")
    public void partialApproveNotification() {
        String vacancyName = sql.getSQLCoordination().getCoordination(requestId).getName();
        openPage(recruiter, RequestViewPage.class, requestId)
                .clickApprove()
                .fillCommentAndClickButton("АТ Согласовано", "Согласовать");
        getMailHogHelper().openMessage("Новое решение по согласованию заявки " + vacancyName)
                .containsText(recruiter.getLast_name() + " " + recruiter.getFirst_name() + " согласовал/а заявку на подбор " + vacancyName)
                .containsText("АТ Согласовано");
    }

    @Test
    @AllureId("28555")
    @DisplayName("Уведомление автора об отклонении заявки")
    public void rejectNotification() {
        String vacancyName = sql.getSQLCoordination().getCoordination(requestId).getName();
        openPage(recruiter, RequestViewPage.class, requestId)
                .clickReject()
                .checkRequiredCommentField("Отклонить")
                .fillCommentAndClickButton("АТ Отклонено", "Отклонить");
        getMailHogHelper().openMessage("Изменен статус согласования заявки " + vacancyName)
                .containsText(recruiter.getLast_name() + " " + recruiter.getFirst_name() + " отклонил/а заявку на подбор " + vacancyName)
                .containsText("АТ Отклонено");
    }

    @Test
    @AllureId("28556")
    @DisplayName("Уведомление автора об от отправки заявки на доработку")
    public void revisionNotification() {
        String vacancyName = sql.getSQLCoordination().getCoordination(requestId).getName();
        openPage(recruiter, RequestViewPage.class, requestId)
                .clickForRevision()
                .fillCommentAndClickButton("АТ Доработка", "Отправить");
        getMailHogHelper().openMessage("Изменен статус согласования заявки " + vacancyName)
                .containsText(recruiter.getLast_name() + " " + recruiter.getFirst_name() + " отправил/а на доработку заявку на подбор " + vacancyName)
                .containsText("АТ Доработка");
    }

    @Test
    @AllureId("28557")
    @DisplayName("Уведомление автора о перенаправлении заявки")
    public void redirectNotification() {
        String vacancyName = sql.getSQLCoordination().getCoordination(requestId).getName();
        openPage(recruiter, RequestViewPage.class, requestId)
                .clickRedirect()
                .chooseRedirectUser(user)
                .fillCommentAndClickButton("АТ Перенаправлено", "Перенаправить");
        getMailHogHelper().openMessage("Новое решение по согласованию заявки " + vacancyName)
                .containsText(recruiter.getLast_name() + " " + recruiter.getFirst_name() + " перенаправил/а заявку на подбор "
                        + vacancyName + " на " + user.getLast_name() + " " + user.getFirst_name())
                .containsText("АТ Перенаправлено");
    }

    @Test
    @AllureId("28558")
    @DisplayName("Уведомление автора о полном согласовании заявки")
    public void fullApproveNotification() {
        String vacancyName = sql.getSQLCoordination().getCoordination(requestId).getName();
        openPage(recruiter, RequestViewPage.class, requestId)
                .clickApprove()
                .fillCommentAndClickButton("АТ Согласовано", "Согласовать");
        page(MainNavigationSidebar.class).logOut();
        openPage(anotherUser, RequestViewPage.class, requestId)
                .clickApprove()
                .fillCommentAndClickButton("АТ Согласовано", "Согласовать");
        getMailHogHelper().openMessage("Согласована заявка " + vacancyName)
                .containsText("Заявка на подбор")
                .containsText(vacancyName)
                .containsText("была согласована всеми участниками.")
                .containsText("Для подробного ознакомления с согласованием перейдите по ссылке")
                .containsText("Данное письмо было отправлено автоматически из системы подбора персонала НОТА ЮНИОН");
    }
}