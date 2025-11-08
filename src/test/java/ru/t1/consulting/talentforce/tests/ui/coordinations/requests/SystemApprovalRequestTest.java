package ru.t1.consulting.talentforce.tests.ui.coordinations.requests;

import io.qameta.allure.*;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.parallel.Isolated;
import ru.t1.consulting.talentforce.api.service.administration.coordination.Scenario;
import ru.t1.consulting.talentforce.api.service.coordination.CoordinationApiManager;
import ru.t1.consulting.talentforce.db.model.UserModel;
import ru.t1.consulting.talentforce.pages.coordinations.CoordinationViewPage;
import ru.t1.consulting.talentforce.pages.coordinations.RequestEditPage;
import ru.t1.consulting.talentforce.pages.coordinations.RequestViewPage;
import ru.t1.consulting.talentforce.pages.elements.tabs.CoordinationPlanTab;
import ru.t1.consulting.talentforce.pages.elements.tabs.vacancy.HistoryTab;
import ru.t1.consulting.talentforce.pages.vacancies.VacancyViewPage;
import ru.t1.consulting.talentforce.testdata.entitiesManager.CoordinationScenarioManager;
import ru.t1.consulting.talentforce.tests.BaseTest;
import ru.t1.consulting.talentforce.utils.MoscowDateAndTimeConverter;
import ru.t1.consulting.talentforce.utils.annotation.Ui;

import java.time.LocalDateTime;

import static com.codeborne.selenide.Selenide.page;
import static ru.t1.consulting.talentforce.pages.elements.tabs.CoordinationPlanTab.Stage.Coordinator.Icons.*;
import static ru.t1.consulting.talentforce.steps.LoginSteps.openPage;
import static ru.t1.consulting.talentforce.testdata.entitiesManager.CoordinationScenarioManager.EntityType.REQUEST;
import static ru.t1.consulting.talentforce.utils.extentions.UiTestExtension.idRoleAutoRecruiter;

@Ui
@Isolated
@Owner("svfedorov")
@TmsLink("HRCRM-13791")
@Epic("Согласование 3.0")
@Feature("Согласование заявок")
@DisplayName("Согласование из системы")
public class SystemApprovalRequestTest extends BaseTest {

    private static UserModel user;
    private static UserModel anotherUser;
    private static UserModel recruiter;
    private String requestId;

    @BeforeAll
    public static void createScenario() {
        scenarioManager.inactiveMainCoordinationScenario(REQUEST);
        user = userManager.createUser(idRoleAutoRecruiter);
        anotherUser = userManager.createUser(idRoleAutoRecruiter);
        recruiter = userManager.createUser(idRoleAutoRecruiter);
        new Scenario(user).createScenarioTwoStage("Автотестовый_Вакансия",
                REQUEST, "Автотестовый первый этап",
                "Автотестовый второй этап", CoordinationScenarioManager.Operator.AND,
                recruiter.getId(), anotherUser.getId());
    }

    @AfterAll
    public static void deleteScenario() {
        scenarioManager.activeMainCoordinationScenario(REQUEST);
        userManager.deleteUser(user);
        userManager.deleteUser(anotherUser);
        userManager.deleteUser(recruiter);
    }

    @BeforeEach
    public void preparedTD() {
        requestId = new CoordinationApiManager(user).createVacancyRequest(user, recruiter);
        new CoordinationApiManager(user).sendCoordination(requestId);
    }
//
//    @AfterEach
//    public void cleanCookie() {
//        new UserAuthService().clearCookie(user);
//    }

    @Test
    @AllureId("28502")
    @Story("Кнопка \"На доработку\"")
    @DisplayName("Кнопка \"На доработку\"")
    public void revisionRequest() {
        openPage(recruiter, RequestViewPage.class, requestId)
                .clickForRevision()
                .checkActionWindow()
                .checkRequiredCommentField("Отправить")
                .fillCommentAndClickButton("АТ Доработка", "Отправить");
        LocalDateTime changeTime = MoscowDateAndTimeConverter.getCurrentMoscowTime().toLocalDateTime();
        refreshPage();
        page(RequestViewPage.class)
                .checkStatusCoordination("На доработке")
                .goToTab(CoordinationViewPage.Tabs.HISTORY)
                .getHistoryTab()
                .checkRecord(HistoryTab.RecordType.CHANGE_STATUS_RECORD, changeTime, recruiter,
                        "На согласовании", "На доработке")
                .checkRecord(HistoryTab.RecordType.SENT_FOR_REVISION, changeTime, recruiter,
                        "АТ Доработка")
                .checkRecord(HistoryTab.RecordType.COMMENT, changeTime, recruiter);
    }

    @Test
    @AllureId("1306")
    @Story("Кнопка \"На доработку\"")
    @DisplayName("Поп-ап \"Отправить заявку на доработку\"")
    public void popUpaRevisionRequest() {
        openPage(recruiter, RequestViewPage.class, requestId)
                .clickForRevision()
                .checkActionWindow()
                .checkRequiredCommentField("Отправить")
                .clickCancel()
                .checkStatusCoordination("На согласовании");
    }

    @Test
    @AllureId("28523")
    @Story("Кнопка \"Отклонить\"")
    @DisplayName("Кнопка \"Отклонить\"")
    public void rejectRequest() {
        openPage(recruiter, RequestViewPage.class, requestId)
                .clickReject()
                .checkRequiredCommentField("Отклонить")
                .fillCommentAndClickButton("АТ Отклонено", "Отклонить");
        LocalDateTime changeTime = MoscowDateAndTimeConverter.getCurrentMoscowTime().toLocalDateTime();
        refreshPage();
        page(RequestViewPage.class)
                .checkStatusCoordination("Отклонено")
                .openPlanPanel()
                .getStage("Автотестовый первый этап")
                .getCoordinator(recruiter)
                .checkIconVisibility(REJECT)
                .checkTooltipMessage(REJECT);
        page(RequestViewPage.class)
                .goToTab(CoordinationViewPage.Tabs.HISTORY)
                .getHistoryTab()
                .checkRecord(HistoryTab.RecordType.CHANGE_STATUS_RECORD, changeTime, recruiter,
                        "На согласовании", "Отклонено")
                .checkRecord(HistoryTab.RecordType.COMMENT, changeTime, recruiter);
    }

    @Test
    @AllureId("1304")
    @Story("Кнопка \"Отклонить\"")
    @DisplayName("Поп-ап \"Отклонить заявку\"")
    public void popUpRejectRequest() {
        openPage(recruiter, RequestViewPage.class, requestId)
                .clickReject()
                .checkActionWindow()
                .checkRequiredCommentField("Отклонить")
                .clickCancel()
                .checkStatusCoordination("На согласовании");
    }

    @Test
    @AllureId("28497")
    @Story("Кнопка \"Отменить\"")
    @DisplayName("Отмена согласования в статусе \"На доработке\"")
    public void cancelRevisionRequest() {
        new CoordinationApiManager(recruiter).toRevision(requestId);
        LocalDateTime changeTime = MoscowDateAndTimeConverter.getCurrentMoscowTime().toLocalDateTime();
        openPage(user, RequestViewPage.class, requestId)
                .clickCancel()
                .cancelCoordination()
                .checkStatusCoordination("Отменено")
                .goToTab(CoordinationViewPage.Tabs.HISTORY)
                .getHistoryTab()
                .checkRecord(HistoryTab.RecordType.CHANGE_STATUS_RECORD, changeTime, user,
                        "На доработке", "Отменено");
    }

    @Test
    @AllureId("29161")
    @Story("Кнопка \"Отменить\"")
    @DisplayName("Отмена согласования в статусе \"На согласовании\"")
    public void cancelApprovalRequest() {
        LocalDateTime changeTime = MoscowDateAndTimeConverter.getCurrentMoscowTime().toLocalDateTime();
        openPage(user, RequestViewPage.class, requestId)
                .clickCancel()
                .cancelCoordination()
                .checkStatusCoordination("Отменено")
                .goToTab(CoordinationViewPage.Tabs.HISTORY)
                .getHistoryTab()
                .checkRecord(HistoryTab.RecordType.CHANGE_STATUS_RECORD, changeTime, user,
                        "На согласовании", "Отменено");
    }

    @Test
    @AllureId("28500")
    @Story("Кнопка \"Перенаправить\"")
    @DisplayName("Кнопка \"Перенаправить\"")
    public void redirectRequest() {
        openPage(recruiter, RequestViewPage.class, requestId)
                .clickRedirect()
                .chooseRedirectUser(user)
                .fillCommentAndClickButton("АТ Перенаправлено", "Перенаправить");
        LocalDateTime changeTime = MoscowDateAndTimeConverter.getCurrentMoscowTime().toLocalDateTime();
        refreshPage();
        page(RequestViewPage.class)
                .checkStatusCoordination("На согласовании")
                .goToTab(CoordinationViewPage.Tabs.HISTORY)
                .getHistoryTab()
                .checkRecord(HistoryTab.RecordType.REDIRECTED, changeTime, recruiter,
                        user.getLast_name() + " " + user.getFirst_name(), "АТ Перенаправлено")
                .checkRecord(HistoryTab.RecordType.COMMENT, changeTime, recruiter);
    }

    @Test
    @AllureId("1305")
    @Story("Кнопка \"Перенаправить\"")
    @DisplayName("Поп-ап \"Перенаправить заявку\"")
    public void popUpRedirectRequest() {
        openPage(recruiter, RequestViewPage.class, requestId)
                .clickRedirect()
                .checkActionWindow()
                .checkRequiredCoordinatorField()
                .clickCancel()
                .checkStatusCoordination("На согласовании")
                .checkButtons();
    }

    @Test
    @AllureId("28501")
    @Story("Кнопка \"Перенаправить от другого лица\"")
    @DisplayName("Кнопка \"Перенаправить от другого лица\"")
    public void redirectRequestFromAnotherUser() {
        openPage(anotherUser, RequestViewPage.class, requestId)
                .clickRedirectFromAnotherUser()
                .checkRequiredFromToFields()
                .checkOptionFromField(recruiter)
                .chooseRedirectFromAnotherUser(recruiter, anotherUser)
                .fillCommentAndClickButton("АТ Перенаправлено", "Перенаправить");
        LocalDateTime changeTime = MoscowDateAndTimeConverter.getCurrentMoscowTime().toLocalDateTime();
        CoordinationPlanTab.Stage stage = page(RequestViewPage.class)
                .checkStatusCoordination("На согласовании")
                .checkButtons("Согласовать", "Отклонить", "Перенаправить", "На доработку", "Перенаправить от другого лица")
                .openPlanPanel()
                .getStage("Автотестовый первый этап");
        stage.getCoordinator(recruiter)
                .checkStrikethroughCoordinators()
                .checkIconVisibility(REDIRECT);
        stage.getCoordinator(anotherUser)
                .checkIconVisibility(WAITING_FOR_APPROVAL);
        page(RequestViewPage.class)
                .goToTab(CoordinationViewPage.Tabs.HISTORY)
                .getHistoryTab()
                .checkRecord(HistoryTab.RecordType.REDIRECTED_FROM_ANOTHER_USER, changeTime, anotherUser,
                        recruiter.getLast_name() + " " + recruiter.getFirst_name(),
                        anotherUser.getLast_name() + " " + anotherUser.getFirst_name(), "АТ Перенаправлено")
                .checkRecord(HistoryTab.RecordType.COMMENT, changeTime, anotherUser);
    }

    @Test
    @AllureId("28499")
    @Story("Кнопка \"Согласовать\"")
    @DisplayName("Кнопка \"Согласовать\"")
    public void approveRequest() {
        new CoordinationApiManager(recruiter).approve(requestId);
        openPage(anotherUser, RequestViewPage.class, requestId)
                .clickApprove()
                .fillCommentAndClickButton("", "Согласовать");
        LocalDateTime changeTime = MoscowDateAndTimeConverter.getCurrentMoscowTime().toLocalDateTime();
        page(RequestViewPage.class)
                .openPlanPanel()
                .getStage("Автотестовый второй этап")
                .getCoordinator(anotherUser)
                .checkIconVisibility(APPROVED);
        page(RequestViewPage.class)
                .goToTab(CoordinationViewPage.Tabs.HISTORY)
                .getHistoryTab()
                .checkRecord(HistoryTab.RecordType.CHANGE_STATUS_RECORD, changeTime, anotherUser,
                        "На согласовании", "Согласовано")
                .checkRecord(HistoryTab.RecordType.APPROVE, changeTime, anotherUser);
    }

    @Test
    @AllureId("28644")
    @Story("Кнопка \"Согласовать\"")
    @DisplayName("Финализация согласования")
    public void finalApproveRequest() {
        new CoordinationApiManager(recruiter).approve(requestId);
        String vacancyName = sql.getSQLCoordination().getCoordination(requestId).getName();
        openPage(anotherUser, RequestViewPage.class, requestId)
                .clickApprove()
                .fillCommentAndClickButton("АТ Согласовано", "Согласовать");
        page(RequestViewPage.class)
                .checkStatusCoordination("Согласовано")
                .clickButton("Перейти в вакансию", VacancyViewPage.class)
                .checkBreadCrumbs(vacancyName);
    }


    @Test
    @AllureId("1313")
    @Story("Кнопка \"Согласовать\"")
    @DisplayName("Отправка на согласование заявки после доработки")
    public void sendingRequestForApprovalAfterRevision() {
        new CoordinationApiManager(anotherUser).approve(requestId);
        new CoordinationApiManager(recruiter).toRevision(requestId);
        openPage(user, RequestViewPage.class, requestId)
                .clickButton("Редактировать", RequestEditPage.class)
                .clickFurther()
                .clickButton("Отправить на согласование", RequestViewPage.class)
                .openPlanPanel()
                .checkStageActivity("Автотестовый первый этап", true)
                .checkStageActivity("Автотестовый второй этап", true);
    }

}