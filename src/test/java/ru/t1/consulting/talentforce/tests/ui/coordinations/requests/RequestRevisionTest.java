package ru.t1.consulting.talentforce.tests.ui.coordinations.requests;

import io.qameta.allure.*;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.parallel.Isolated;
import ru.t1.consulting.talentforce.api.service.coordination.CoordinationApiManager;
import ru.t1.consulting.talentforce.db.model.UserModel;
import ru.t1.consulting.talentforce.pages.coordinations.CoordinationPlanEditPage;
import ru.t1.consulting.talentforce.pages.coordinations.CoordinationPlanViewPage;
import ru.t1.consulting.talentforce.pages.coordinations.RequestEditPage;
import ru.t1.consulting.talentforce.pages.coordinations.RequestViewPage;
import ru.t1.consulting.talentforce.pages.elements.tabs.vacancy.DescriptionTab;
import ru.t1.consulting.talentforce.pages.elements.tabs.vacancy.VacancyTab;
import ru.t1.consulting.talentforce.testdata.entitiesManager.CoordinationScenarioManager;
import ru.t1.consulting.talentforce.tests.BaseTest;
import ru.t1.consulting.talentforce.tests.ui.system.mainMenu.MainSidebarTest;
import ru.t1.consulting.talentforce.utils.annotation.Ui;

import static com.codeborne.selenide.Selenide.page;
import static ru.t1.consulting.talentforce.pages.vacancies.VacancyEditPage.VacancyFormField.DEMANDS;
import static ru.t1.consulting.talentforce.pages.vacancies.VacancyEditPage.VacancyFormField.LINE_MANAGER;
import static ru.t1.consulting.talentforce.steps.LoginSteps.openPage;
import static ru.t1.consulting.talentforce.utils.extentions.UiTestExtension.idRoleAutoRecruiter;

@Ui
@Isolated
@Owner("svfedorov")
@TmsLink("HRCRM-13791")
@Epic("Согласование 3.0")
@Feature("Согласование заявок")
@DisplayName("Заявка в статусе на Доработке")
public class RequestRevisionTest extends BaseTest {

    private UserModel user;
    private UserModel recruiter;
    private String revisionId;

    @BeforeEach
    public void createTD() {
        scenarioManager.inactiveMainCoordinationScenario(CoordinationScenarioManager.EntityType.REQUEST);
        user = userManager.createUser(idRoleAutoRecruiter);
        recruiter = userManager.createUser(idRoleAutoRecruiter);
        scenarioManager.createScenario("Автотестовый", user.getId(), recruiter);
        revisionId = new CoordinationApiManager(user).createVacancyRequest(user, recruiter);
        new CoordinationApiManager(user).sendCoordination(revisionId);
    }

    @AfterEach
    public void clean() {
        scenarioManager.activeMainCoordinationScenario(CoordinationScenarioManager.EntityType.REQUEST);
        userManager.deleteUser(user);
        userManager.deleteUser(recruiter);
        sql.getSQLCoordination().deleteRequest(revisionId);
    }

    @Test
    @AllureId("29198")
    @DisplayName("Редактирования заявки в статусе \"На доработке\"")
    public void editingRevisionRequest() {
        openPage(recruiter, RequestViewPage.class, revisionId)
                .clickForRevision()
                .fillCommentAndClickButton("АТ Доработка", "Отправить");
        page(MainSidebarTest.class).logOut();
        openPage(user, RequestViewPage.class, revisionId)
                .clickButton("Редактировать", RequestEditPage.class)
                .checkBreadCrumbs("Редактирование")
                .fillField(DEMANDS, "Новые требования для заявки")
                .clickFurther()
                .clickButton("Редактировать план", CoordinationPlanEditPage.class)
                .getStage(0)
                .addCoordinator()
                .checkCoordinatorsCount(2)
                .getCoordinator(1)
                .checkCoordinatorDeleteButton(true)
                .selectTypeOfCoordinator("Связанная запись")
                .selectCoordinator(LINE_MANAGER.getName())
                .getPlan()
                .clickButton("Сохранить", CoordinationPlanViewPage.class)
                .checkCountCoordinators(2)
                .clickButton("Отправить на согласование", RequestViewPage.class)
                .goToTab(VacancyTab.class)
                .checkValue(DescriptionTab.DescriptionFields.DEMANDS, "Новые требования для заявки");
    }
}
