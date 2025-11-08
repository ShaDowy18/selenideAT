package ru.t1.consulting.talentforce.tests.ui.coordinations.offers;

import io.qameta.allure.*;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.parallel.Isolated;
import ru.t1.consulting.talentforce.api.service.administration.coordination.Scenario;
import ru.t1.consulting.talentforce.api.service.candidate.CandidateVacancyApi;
import ru.t1.consulting.talentforce.api.service.coordination.CoordinationApiManager;
import ru.t1.consulting.talentforce.db.model.CandidateModel;
import ru.t1.consulting.talentforce.db.model.UserModel;
import ru.t1.consulting.talentforce.db.model.VacancyModel;
import ru.t1.consulting.talentforce.pages.coordinations.CoordinationViewPage;
import ru.t1.consulting.talentforce.testdata.entitiesManager.CoordinationScenarioManager;
import ru.t1.consulting.talentforce.tests.BaseTest;
import ru.t1.consulting.talentforce.utils.annotation.Ui;

import static ru.t1.consulting.talentforce.steps.LoginSteps.openPage;
import static ru.t1.consulting.talentforce.utils.extentions.UiTestExtension.idRoleAutoRecruiter;

@Ui
@Isolated
@TmsLink("HRCRM-17617")
@Epic("Согласование 3.0")
@Feature("Согласование офферов")
@Story("Уведомление автора оффера")
@DisplayName("Уведомление участников согласования оффера")
public class OfferAgreementNotificationAuthorTest extends BaseTest {

    private static UserModel user;
    private static UserModel recruiter;
    private static UserModel anotherUser;
    private CandidateModel candidate;
    private VacancyModel vacancy;
    private String coordinationId;

    @BeforeAll
    public static void createScenario() {
        scenarioManager.inactiveMainCoordinationScenario(CoordinationScenarioManager.EntityType.OFFER);
        user = userManager.createUser(idRoleAutoRecruiter);
        recruiter = userManager.createUser(idRoleAutoRecruiter);
        anotherUser = userManager.createUser(idRoleAutoRecruiter);
        new Scenario(user).createScenarioTwoStage("Автотестовый_Оффер",
                CoordinationScenarioManager.EntityType.OFFER, "Автотестовый первый этап",
                "Автотестовый второй этап", CoordinationScenarioManager.Operator.AND,
                recruiter.getId(), anotherUser.getId());
    }

    @AfterAll
    public static void deleteScenario() {
        scenarioManager.activeMainCoordinationScenario(CoordinationScenarioManager.EntityType.OFFER);
        userManager.deleteUser(user);
        userManager.deleteUser(recruiter);
        userManager.deleteUser(anotherUser);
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
    @AllureId("28961")
    @DisplayName("Уведомление автора о согласовании оффера")
    public void approve() {
        new CoordinationApiManager(recruiter).approve(coordinationId);
        openPage(recruiter, CoordinationViewPage.class, coordinationId);
        getMailHogHelper().openMessage("Новое решение по согласованию оффера")
                .containsText("Добрый день!")
                .containsText(recruiter.getLast_name() + " " + recruiter.getFirst_name() + " согласовал/а оффер на вакансию " + vacancy.getName())
                .containsText("АТ Согласовано");
    }

    @Test
    @AllureId("28962")
    @DisplayName("Уведомление автора об отклонении оффера")
    public void reject() {
        new CoordinationApiManager(recruiter).reject(coordinationId);
        openPage(recruiter, CoordinationViewPage.class, coordinationId);
        getMailHogHelper().openMessage("Изменен статус согласования оффера")
                .containsText("Добрый день!")
                .containsText(recruiter.getLast_name() + " " + recruiter.getFirst_name() +
                        " отклонил/а согласование оффера по вакансии " + vacancy.getName())
                .containsText("АТ Отклонено")
                .checkLink("Перейти к согласованию оффера");
    }

    @Test
    @AllureId("28963")
    @DisplayName("Уведомление автора об от отправке оффера на доработку")
    public void onRevision() {
        new CoordinationApiManager(recruiter).toRevision(coordinationId);
        openPage(recruiter, CoordinationViewPage.class, coordinationId);
        getMailHogHelper().openMessage("Изменен статус согласования оффера")
                .containsText("Добрый день!")
                .containsText(recruiter.getLast_name() + " " + recruiter.getFirst_name() +
                        " отправил/а на доработку оффер по вакансии " + vacancy.getName())
                .containsText("АТ На доработку")
                .checkLink("Перейти к согласованию оффера");
    }

    @Test
    @AllureId("28964")
    @DisplayName("Уведомление автора о перенаправлении оффера")
    public void redirect() {
        new CoordinationApiManager(recruiter).redirect(coordinationId, anotherUser);
        openPage(recruiter, CoordinationViewPage.class, coordinationId);
        getMailHogHelper().openMessage("Новое решение по согласованию оффера " + candidate.getName())
                .containsText("Добрый день!")
                .containsText(recruiter.getLast_name() + " " + recruiter.getFirst_name() +
                        " перенаправил/а согласование оффера по вакансии " + vacancy.getName() + " на " +
                        anotherUser.getLast_name() + " " + anotherUser.getFirst_name())
                .containsText("АТ Перенаправлено на " + anotherUser.getUser_name())
                .checkLink("Перейти к согласованию оффера");
    }

    @Test
    @AllureId("28965")
    @DisplayName("Уведомление автора о полном согласовании оффера")
    public void fullApprove() {
        new CoordinationApiManager(recruiter).approve(coordinationId);
        new CoordinationApiManager(anotherUser).approve(coordinationId);
        openPage(recruiter, CoordinationViewPage.class, coordinationId);
        getMailHogHelper().openMessage("Согласован оффер " + candidate.getName())
                .containsText("Согласование оффера по вакансии " + vacancy.getName() + " было согласовано всеми участниками. ")
                .containsText("Для подробного ознакомления с согласованием перейдите по ");
    }
}
