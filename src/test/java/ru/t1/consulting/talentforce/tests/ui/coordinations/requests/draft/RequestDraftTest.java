package ru.t1.consulting.talentforce.tests.ui.coordinations.requests.draft;

import io.qameta.allure.*;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.parallel.Isolated;
import ru.t1.consulting.talentforce.api.service.coordination.CoordinationApiManager;
import ru.t1.consulting.talentforce.db.model.CoordinationModel;
import ru.t1.consulting.talentforce.db.model.UserModel;
import ru.t1.consulting.talentforce.pages.coordinations.RequestEditPage;
import ru.t1.consulting.talentforce.pages.coordinations.RequestViewPage;
import ru.t1.consulting.talentforce.pages.coordinations.RequestsListPage;
import ru.t1.consulting.talentforce.pages.elements.tabs.vacancy.DescriptionTab;
import ru.t1.consulting.talentforce.pages.elements.tabs.vacancy.VacancyTab;
import ru.t1.consulting.talentforce.testdata.entitiesManager.CoordinationScenarioManager;
import ru.t1.consulting.talentforce.tests.BaseTest;
import ru.t1.consulting.talentforce.utils.annotation.Ui;

import static com.codeborne.selenide.Selenide.page;
import static ru.t1.consulting.talentforce.pages.vacancies.VacancyEditPage.VacancyFormField.DEMANDS;
import static ru.t1.consulting.talentforce.steps.LoginSteps.openPage;
import static ru.t1.consulting.talentforce.utils.extentions.UiTestExtension.idRoleAutoRecruiter;

@Ui
@Isolated
@Owner("svfedorov")
@TmsLink("HRCRM-13791")
@Epic("Согласование 3.0")
@Feature("Согласование заявок")
@DisplayName("Заявка в статусе Черновик")
public class RequestDraftTest extends BaseTest {

    private UserModel user;
    private UserModel recruiter;
    private CoordinationModel draft;
    private String draftId;

    @BeforeEach
    public void createTD() {
        scenarioManager.inactiveMainCoordinationScenario(CoordinationScenarioManager.EntityType.REQUEST);
        user = userManager.createUser(idRoleAutoRecruiter);
        recruiter = userManager.createUser(idRoleAutoRecruiter);
        scenarioManager.createScenario("Автотестовый", user.getId(), recruiter);
        draftId = new CoordinationApiManager(user).createVacancyRequest(user, recruiter);
        new CoordinationApiManager(user).saveDraft(draftId);
        draft = sql.getSQLCoordination().getCoordination(draftId);
    }

    @AfterEach
    public void clean() {
        scenarioManager.activeMainCoordinationScenario(CoordinationScenarioManager.EntityType.REQUEST);
        userManager.deleteUser(user);
        userManager.deleteUser(recruiter);
        sql.getSQLCoordination().deleteRequest(draftId);
    }


    @Test
    @AllureId("28528")
    @DisplayName("Удаление Черновика")
    public void deletingDraft() {
        openPage(user, RequestViewPage.class, draftId)
                .clickDelete()
                .clickButton("Удалить", RequestsListPage.class)
                .checkVisiblePage();

    }

    @Test
    @AllureId("28567")
    @DisplayName("Редактирование заявки в статусе Черновик")
    public void editingDraftRequest() {
        openPage(user, RequestViewPage.class, draftId)
                .clickButton("Редактировать", RequestEditPage.class)
                .fillField(DEMANDS, "Новые требования для заявки")
                .clickFurther()
                .checkBreadCrumbs()
                .clickButton("Сохранить как черновик", RequestViewPage.class)
                .checkHeader(draft)
                .goToTab(VacancyTab.class)
                .checkValue(DescriptionTab.DescriptionFields.DEMANDS, "Новые требования для заявки")
                .clickEditDescriptionButton();
        page(RequestEditPage.class)
                .checkField(DEMANDS, "Новые требования для заявки");
    }
}
