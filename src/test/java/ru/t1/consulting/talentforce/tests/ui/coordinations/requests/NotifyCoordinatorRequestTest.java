package ru.t1.consulting.talentforce.tests.ui.coordinations.requests;

import com.codeborne.selenide.Selenide;
import io.qameta.allure.*;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.parallel.Isolated;
import ru.t1.consulting.talentforce.api.schema.coordination.request.VacancyRequestModel;
import ru.t1.consulting.talentforce.api.service.administration.Scheduler;
import ru.t1.consulting.talentforce.api.service.coordination.CoordinationApiManager;
import ru.t1.consulting.talentforce.db.model.UserModel;
import ru.t1.consulting.talentforce.pages.coordinations.CoordinationViewPage;
import ru.t1.consulting.talentforce.pages.coordinations.RequestViewPage;
import ru.t1.consulting.talentforce.testdata.entitiesManager.CoordinationScenarioManager;
import ru.t1.consulting.talentforce.tests.BaseTest;
import ru.t1.consulting.talentforce.utils.annotation.Ui;

import java.sql.Date;
import java.time.LocalDate;

import static com.codeborne.selenide.Selenide.page;
import static ru.t1.consulting.talentforce.steps.LoginSteps.openPage;
import static ru.t1.consulting.talentforce.testdata.SQL.SQLCoordination.CoordinationType.COORDINATION;
import static ru.t1.consulting.talentforce.utils.extentions.UiTestExtension.idRoleAutoRecruiter;

@Ui
@Isolated
@Owner("svfedorov")
@TmsLink("HRCRM-13791")
@Epic("Согласование 3.0")
@Feature("Согласование заявок")
@DisplayName("Уведомление участников согласования заявки на вакансию")
@Story("Уведомление согласующих по заявке на вакансию")
public class NotifyCoordinatorRequestTest extends BaseTest {

    private UserModel user;
    private UserModel admin;
    private UserModel anotherUser;
    private UserModel recruiter;
    private String requestId;
    private VacancyRequestModel request;

    @BeforeEach
    public void preparedTD() {
        admin = userManager.createAdmin();
        user = userManager.createUser(idRoleAutoRecruiter);
        anotherUser = userManager.createUser(idRoleAutoRecruiter);
        recruiter = userManager.createUser(idRoleAutoRecruiter);
        scenarioManager.inactiveMainCoordinationScenario(CoordinationScenarioManager.EntityType.REQUEST);
        String scenarioId = scenarioManager.createScenario("Автотестовый", user.getId(), true);
        scenarioManager.addStageWithOneCoordinators("Автотестовый первый этап", scenarioId, user.getId(), anotherUser, 0, CoordinationScenarioManager.Operator.AND);
        scenarioManager.addStageWithTwoCoordinators("Автотестовый второй этап", scenarioId, user.getId(), recruiter, 1, CoordinationScenarioManager.Operator.OR);
        request = new CoordinationApiManager().generateTDForRequest(user, recruiter);
        requestId = new CoordinationApiManager(user).createVacancyRequest(request);
        new CoordinationApiManager(user).sendCoordination(requestId);
    }

    @AfterEach
    public void deleteTD() {
        userManager.deleteUser(user);
        userManager.deleteUser(admin);
        userManager.deleteUser(anotherUser);
        userManager.deleteUser(recruiter);
        scenarioManager.activeMainCoordinationScenario(CoordinationScenarioManager.EntityType.REQUEST);
    }

    @Test
    @AllureId("28585")
    @DisplayName("Уведомление согласующего о приближении окончания срока согласования")
    public void approveDeadlineNotification() {
        sql.getSQLCoordination().updateCoordinationTerm(COORDINATION, Date.valueOf(LocalDate.now().plusDays(1)), requestId);
        new Scheduler(admin).oneTimeStartup(
                sql.getSchedulerId("Отправка уведомлений об окончании срока согласования"));
        getMailHogHelper().openMessage("Истекает срок согласования заявки на подбор \"" + request.getNameId() + "\"")
                .containsText("Истекает срок согласования заявки на подбор \"" + request.getNameId() + "\"");
    }

    @Test
    @AllureId("28586")
    @DisplayName("Уведомление согласующих о начале согласования")
    public void approveStartingNotification() {
        openPage(anotherUser, RequestViewPage.class, requestId);
        getMailHogHelper().openMessage("Согласование заявки на подбор “" + request.getNameId() + "”")
                .containsText("Согласование заявки на подбор " + request.getNameId())
                .containsText("Инициатор согласования:")
                .containsText(user.getLast_name() + " " + user.getFirst_name())
                .containsText("Причина открытия:")
                .containsText(request.getReasonForOpening())
                .containsText("Бизнес Юнит:")
                .containsText(request.getBusinessUnitId())
                .containsText("Оклад от:")
                .containsText(request.getSalaryMin())
                .containsText("Должностные требования:")
                .containsText(request.getDemands())
                .containsText("Руководитель проекта:")
                .containsText(request.getProjectDirectorName())
                .checkLink("Согласовать")
                .checkLink("На доработку")
                .checkLink("Отклонить")
                .containsText("Для подробного ознакомления перейдите по ссылке")
                .clickLink("Для подробного ознакомления перейдите по ссылке");
        Selenide.switchTo().window(1);
        page(CoordinationViewPage.class)
                .checkHeader(sql.getSQLCoordination().getCoordination(requestId));
    }

    @Test
    @AllureId("28587")
    @DisplayName("Уведомление пользователя, на которого перенаправили заявку")
    public void approveRedirectNotification() {
        openPage(anotherUser, RequestViewPage.class, requestId)
                .clickRedirect()
                .chooseRedirectUser(user)
                .fillCommentAndClickButton("АТ Перенаправлено", "Перенаправить");
        getMailHogHelper().openMessage("Новое решение по согласованию заявки " + request.getNameId())
                .containsText(anotherUser.getLast_name() + " " + anotherUser.getFirst_name() + " перенаправил/а заявку на подбор "
                        + request.getNameId() + " на " + user.getLast_name() + " " + user.getFirst_name())
                .containsText("АТ Перенаправлено");
    }
}