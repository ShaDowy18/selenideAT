package ru.t1.consulting.talentforce.tests.ui.coordinations.offers;

import io.qameta.allure.*;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.parallel.Isolated;
import ru.t1.consulting.talentforce.api.service.administration.Scheduler;
import ru.t1.consulting.talentforce.api.service.administration.coordination.Scenario;
import ru.t1.consulting.talentforce.api.service.candidate.CandidateVacancyApi;
import ru.t1.consulting.talentforce.api.service.coordination.CoordinationApiManager;
import ru.t1.consulting.talentforce.db.model.CandidateModel;
import ru.t1.consulting.talentforce.db.model.UserModel;
import ru.t1.consulting.talentforce.db.model.VacancyModel;
import ru.t1.consulting.talentforce.pages.coordinations.CoordinationViewPage;
import ru.t1.consulting.talentforce.testdata.entitiesManager.CoordinationScenarioManager;
import ru.t1.consulting.talentforce.tests.BaseTest;
import ru.t1.consulting.talentforce.utils.MoscowDateAndTimeConverter;
import ru.t1.consulting.talentforce.utils.annotation.Ui;

import java.sql.Date;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

import static ru.t1.consulting.talentforce.steps.LoginSteps.openPage;
import static ru.t1.consulting.talentforce.testdata.SQL.SQLCoordination.CoordinationType.OFFER;
import static ru.t1.consulting.talentforce.utils.extentions.UiTestExtension.idRoleAutoRecruiter;

@Ui
@Isolated
@TmsLink("HRCRM-17617")
@Epic("Согласование 3.0")
@Feature("Согласование офферов")
@Story("Уведомление согласующих по офферу")
@DisplayName("Уведомление участников согласования оффера")
public class OfferAgreementNotificationApproversTest extends BaseTest {

    private static UserModel admin;
    private static UserModel user;
    private static UserModel recruiter;
    private CandidateModel candidate;
    private VacancyModel vacancy;
    private String coordinationId;

    @BeforeAll
    public static void createScenario() {
        admin = userManager.createAdmin();
        scenarioManager.inactiveMainCoordinationScenario(CoordinationScenarioManager.EntityType.OFFER);
        user = userManager.createUser(idRoleAutoRecruiter);
        recruiter = userManager.createUser(idRoleAutoRecruiter);
        new Scenario(user).createScenarioOneStage("Автотестовый_Оффер",
                CoordinationScenarioManager.EntityType.OFFER, "Автотестовый первый этап",
                CoordinationScenarioManager.Operator.AND, 0, recruiter.getId());
    }

    @AfterAll
    public static void deleteScenario() {
        scenarioManager.activeMainCoordinationScenario(CoordinationScenarioManager.EntityType.OFFER);
        userManager.deleteUser(admin);
        userManager.deleteUser(user);
        userManager.deleteUser(recruiter);
    }

    @BeforeEach
    public void prepareTD() {
        candidate = candidateManager.createCandidate();
        vacancy = vacancyManager.createVacancy();
        new CandidateVacancyApi(user).addCandidateToVacancy(candidate.getId(), vacancy.getId());
        coordinationId = new CoordinationApiManager(user).createOfferCoordination(candidate, vacancy, "60 000");
        new CoordinationApiManager(user).sendCoordination(coordinationId);
    }

    @AfterEach
    public void deleteTD() {
        candidateManager.deleteCandidate(candidate);
        vacancyManager.deleteVacancy(vacancy);
    }

    @Test
    @AllureId("28958")
    @DisplayName("Уведомление согласующего о приближении окончания срока согласования")
    public void coordinationDeadlineNotification() {
        sql.getSQLCoordination().updateCoordinationTerm(OFFER, Date.valueOf(LocalDate.now().plusDays(1)), coordinationId);
        new Scheduler(admin).oneTimeStartup("904e70b7-6199-96d4-c62f-62b5945dbcaa");
        openPage(recruiter, CoordinationViewPage.class, coordinationId);
        getMailHogHelper().openMessage("Истекает срок согласования оффера “" + candidate.getName() + "”")
                .containsText("Истекает срок согласования оффера по вакансии " + vacancy.getName())
                .containsText("Срок согласования до:")
                .containsText(LocalDate.now().format(DateTimeFormatter.ofPattern("dd.MM.yyyy")))
                .containsText("Инициатор согласования:")
                .containsText(user.getLast_name() + " " + user.getFirst_name())
                .containsText("Вакансия:")
                .containsText(vacancy.getName())
                .containsText("Заработная плата:")
                .containsText("60 000.00 рублей")
                .containsText("Испытательный срок с продолжительностью:")
                .containsText("месяцев")
                .containsText("Заработная плата во время испытательного срока:")
                .containsText("0.00 рублей")
                .containsText("Режим работы на данной позиции:")
                .containsText("Гибкий график с продолжительностью 40 часов в неделю")
                .containsText("Основные задачи:")
                .containsText(vacancy.getDescription())
                .checkLink("Согласовать")
                .checkLink("На доработку")
                .checkLink("Отклонить");
    }

    @Test
    @AllureId("28959")
    @DisplayName("Уведомление согласующих о начале согласования")
    public void coordinationStartNotification() {
        openPage(recruiter, CoordinationViewPage.class, coordinationId);
        getMailHogHelper().openMessage("Согласование оффера " + candidate.getName())
                .containsText("Согласование оффера по вакансии " + vacancy.getName())
                .containsText("Срок согласования до:")
                .containsText(LocalDate.now().format(DateTimeFormatter.ofPattern("dd.MM.yyyy")))
                .containsText("Инициатор согласования:")
                .containsText(user.getLast_name() + " " + user.getFirst_name())
                .containsText("Вакансия:")
                .containsText(vacancy.getName())
                .containsText("Заработная плата:")
                .containsText("60 000.00 рублей")
                .containsText("Испытательный срок с продолжительностью:")
                .containsText("месяцев")
                .containsText("Заработная плата во время испытательного срока:")
                .containsText("0.00 рублей")
                .containsText("Режим работы на данной позиции:")
                .containsText("Гибкий график с продолжительностью 40 часов в неделю")
                .containsText("Основные задачи:")
                .containsText(vacancy.getDescription())
                .containsText("После принятия решения рекрутер получит уведомление")
                .checkLink("Согласовать")
                .checkLink("На доработку")
                .checkLink("Отклонить");
    }

    @Test
    @AllureId("28960")
    @DisplayName("Уведомление пользователя, на которого перенаправили оффер")
    public void redirectedNotification() {
        new CoordinationApiManager(recruiter).redirect(coordinationId, admin);
        openPage(admin, CoordinationViewPage.class, coordinationId);
        getMailHogHelper().openMessage("Согласование оффера " + candidate.getName())
                .containsText(recruiter.getLast_name() + " " + recruiter.getFirst_name() + " перенаправил/а на Вас согласование оффера по вакансии " + vacancy.getName())
                .containsText("Срок согласования до:")
                .containsText(MoscowDateAndTimeConverter.formatDDMMYYYY())
                .containsText("Инициатор согласования:")
                .containsText(user.getLast_name() + " " + user.getFirst_name())
                .containsText("Вакансия:")
                .containsText(vacancy.getName())
                .containsText("Заработная плата:")
                .containsText("60 000.00 рублей")
                .containsText("Испытательный срок с продолжительностью:")
                .containsText("месяцев")
                .containsText("Заработная плата во время испытательного срока:")
                .containsText("0.00 рублей")
                .containsText("Режим работы на данной позиции:")
                .containsText("Гибкий график с продолжительностью 40 часов в неделю")
                .containsText("Основные задачи:")
                .containsText(vacancy.getDescription())
                .checkLink("Согласовать")
                .checkLink("На доработку")
                .checkLink("Отклонить");
    }
}
