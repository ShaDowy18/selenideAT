package ru.t1.consulting.talentforce.tests.ui.coordinations.offers;

import io.qameta.allure.AllureId;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.TmsLink;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.parallel.Isolated;
import ru.t1.consulting.talentforce.api.service.administration.coordination.Scenario;
import ru.t1.consulting.talentforce.api.service.candidate.CandidateVacancyApi;
import ru.t1.consulting.talentforce.api.service.coordination.CoordinationApiManager;
import ru.t1.consulting.talentforce.db.model.CandidateModel;
import ru.t1.consulting.talentforce.db.model.UserModel;
import ru.t1.consulting.talentforce.db.model.VacancyModel;
import ru.t1.consulting.talentforce.pages.coordinations.CoordinationViewPage;
import ru.t1.consulting.talentforce.pages.elements.tabs.vacancy.HistoryTab;
import ru.t1.consulting.talentforce.testdata.entitiesManager.CoordinationScenarioManager;
import ru.t1.consulting.talentforce.tests.BaseTest;
import ru.t1.consulting.talentforce.utils.annotation.Ui;

import java.time.LocalDateTime;

import static com.codeborne.selenide.Selenide.page;
import static ru.t1.consulting.talentforce.pages.elements.tabs.CoordinationPlanTab.Stage.Coordinator.Icons.*;
import static ru.t1.consulting.talentforce.steps.LoginSteps.openPage;
import static ru.t1.consulting.talentforce.utils.extentions.UiTestExtension.idRoleAutoRecruiter;

@Ui
@Isolated
@TmsLink("HRCRM-17617")
@Epic("Согласование 3.0")
@Feature("Согласование офферов")
@DisplayName("Согласование офферов из системы")
public class ApprovalOfferFromSystemTest extends BaseTest {

    private static UserModel user;
    private UserModel recruiter;
    private UserModel anotherUser;
    private CandidateModel candidate;
    private VacancyModel vacancy;
    private String coordinationId;

    @BeforeAll
    public static void createScenario() {
        scenarioManager.inactiveMainCoordinationScenario(CoordinationScenarioManager.EntityType.OFFER);
        user = userManager.createUser(idRoleAutoRecruiter);
        new Scenario(user).createScenarioOneStage("Автотестовый_Оффер",
                CoordinationScenarioManager.EntityType.OFFER, "Автотестовый первый этап",
                CoordinationScenarioManager.Operator.AND, 1,
                CoordinationScenarioManager.RelatedEntry.ASSIGNED_USER);
    }

    @AfterAll
    public static void deleteScenario() {
        scenarioManager.activeMainCoordinationScenario(CoordinationScenarioManager.EntityType.OFFER);
        userManager.deleteUser(user);
    }

    @BeforeEach
    public void prepareTD() {
        recruiter = userManager.createUser(idRoleAutoRecruiter);
        anotherUser = userManager.createUser(idRoleAutoRecruiter);
        candidate = candidateManager.createCandidate();
        vacancy = vacancyManager.createVacancy();
        vacancyManager.setAssignedUser(vacancy.getId(), recruiter.getId());
        new CandidateVacancyApi(user).addCandidateToVacancy(candidate.getId(), vacancy.getId());
        coordinationId = new CoordinationApiManager(user).createOfferCoordination(candidate, vacancy, "60 000");
        new CoordinationApiManager(user).sendCoordination(coordinationId);
    }

    @AfterEach
    public void deleteTD() {
        userManager.deleteUser(recruiter);
        userManager.deleteUser(anotherUser);
        candidateManager.deleteCandidate(candidate);
        vacancyManager.deleteVacancy(vacancy);
    }

    @Test
    @AllureId("28717")
    @DisplayName("Согласовать")
    public void approve() {
        openPage(recruiter, CoordinationViewPage.class, coordinationId)
                .clickApprove()
                .fillCommentAndClickButton("", "Согласовать");
        LocalDateTime changeTime = LocalDateTime.now();
        page(CoordinationViewPage.class)
                .openPlanPanel()
                .getStage("Автотестовый первый этап")
                .getCoordinator(recruiter)
                .checkIconVisibility(APPROVED);
        page(CoordinationViewPage.class)
                .goToTab(CoordinationViewPage.Tabs.HISTORY)
                .getHistoryTab()
                .checkRecord(HistoryTab.RecordType.CHANGE_STATUS_RECORD, changeTime, recruiter,
                        "На согласовании", "Согласовано")
                .checkRecord(HistoryTab.RecordType.APPROVE, changeTime, recruiter);
    }

    @Test
    @AllureId("28718")
    @DisplayName("Перенаправить")
    public void redirect() {
        openPage(recruiter, CoordinationViewPage.class, coordinationId)
                .clickRedirect()
                .chooseRedirectUser(anotherUser)
                .fillCommentAndClickButton("АТ Перенаправлено", "Перенаправить");
        LocalDateTime changeTime = LocalDateTime.now();
        page(CoordinationViewPage.class)
                .checkStatusCoordination("На согласовании")
                .openPlanPanel()
                .getStage("Автотестовый первый этап")
                .getCoordinator(recruiter)
                .checkStrikethroughCoordinators()
                .checkIconVisibility(REDIRECT)
                .getStage("Автотестовый первый этап")
                .getCoordinator(anotherUser)
                .checkIconVisibility(WAITING_FOR_APPROVAL);
        page(CoordinationViewPage.class)
                .goToTab(CoordinationViewPage.Tabs.HISTORY)
                .getHistoryTab()
                .checkRecord(HistoryTab.RecordType.REDIRECTED, changeTime, recruiter,
                        anotherUser.getLast_name() + " " + anotherUser.getFirst_name(), "АТ Перенаправлено")
                .checkRecord(HistoryTab.RecordType.COMMENT, changeTime, recruiter);
    }

    @Test
    @AllureId("28807")
    @DisplayName("Отклонить")
    public void reject() {
        openPage(recruiter, CoordinationViewPage.class, coordinationId)
                .clickReject()
                .checkRequiredCommentField("Отклонить")
                .fillCommentAndClickButton("АТ Отклонено", "Отклонить");
        LocalDateTime changeTime = LocalDateTime.now();
        refreshPage();
        page(CoordinationViewPage.class)
                .checkStatusCoordination("Отклонено")
                .openPlanPanel()
                .getStage("Автотестовый первый этап")
                .getCoordinator(recruiter)
                .checkIconVisibility(REJECT)
                .checkTooltipMessage(REJECT);
        page(CoordinationViewPage.class)
                .goToTab(CoordinationViewPage.Tabs.HISTORY)
                .getHistoryTab()
                .checkRecord(HistoryTab.RecordType.CHANGE_STATUS_RECORD, changeTime, recruiter,
                        "На согласовании", "Отклонено")
                .checkRecord(HistoryTab.RecordType.COMMENT, changeTime, recruiter);
    }

    @Test
    @AllureId("28808")
    @DisplayName("На доработку")
    public void revision() {
        openPage(recruiter, CoordinationViewPage.class, coordinationId)
                .clickForRevision()
                .checkActionWindow()
                .checkRequiredCommentField("Отправить")
                .fillCommentAndClickButton("АТ Доработка", "Отправить");
        LocalDateTime changeTime = LocalDateTime.now();
        refreshPage();
        page(CoordinationViewPage.class)
                .checkStatusCoordination("На доработке");
        page(CoordinationViewPage.class)
                .goToTab(CoordinationViewPage.Tabs.HISTORY)
                .getHistoryTab()
                .checkRecord(HistoryTab.RecordType.CHANGE_STATUS_RECORD, changeTime, recruiter,
                        "На согласовании", "На доработке")
                .checkRecord(HistoryTab.RecordType.SENT_FOR_REVISION, changeTime, recruiter,
                        "АТ Доработка")
                .checkRecord(HistoryTab.RecordType.COMMENT, changeTime, recruiter);
    }

    @Test
    @AllureId("28809")
    @DisplayName("Перенаправить от другого лица")
    public void redirectFormAnotherUser() {
        openPage(anotherUser, CoordinationViewPage.class, coordinationId)
                .clickRedirectFromAnotherUser()
                .checkRequiredFromToFields()
                .checkOptionFromField(recruiter)
                .chooseRedirectFromAnotherUser(recruiter, anotherUser)
                .fillCommentAndClickButton("АТ Перенаправлено", "Перенаправить");
        LocalDateTime changeTime = LocalDateTime.now();
        refreshPage();
        page(CoordinationViewPage.class)
                .checkStatusCoordination("На согласовании")
                .checkButtons("Согласовать", "Отклонить", "Перенаправить", "На доработку", "Перенаправить от другого лица")
                .openPlanPanel()
                .getStage("Автотестовый первый этап")
                .getCoordinator(recruiter)
                .checkStrikethroughCoordinators()
                .checkIconVisibility(REDIRECT)
                .getStage("Автотестовый первый этап")
                .getCoordinator(anotherUser)
                .checkIconVisibility(WAITING_FOR_APPROVAL);
        page(CoordinationViewPage.class)
                .goToTab(CoordinationViewPage.Tabs.HISTORY)
                .getHistoryTab()
                .checkRecord(HistoryTab.RecordType.REDIRECTED_FROM_ANOTHER_USER, changeTime, anotherUser,
                        recruiter.getLast_name() + " " + recruiter.getFirst_name(),
                        anotherUser.getLast_name() + " " + anotherUser.getFirst_name(), "АТ Перенаправлено")
                .checkRecord(HistoryTab.RecordType.COMMENT, changeTime, anotherUser);
    }
}
