package ru.t1.consulting.talentforce.tests.ui.coordinations.requests.requestCard.tabs;

import io.qameta.allure.*;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.parallel.Isolated;
import ru.t1.consulting.talentforce.api.service.coordination.CoordinationApiManager;
import ru.t1.consulting.talentforce.db.model.CoordinationModel;
import ru.t1.consulting.talentforce.db.model.UserModel;
import ru.t1.consulting.talentforce.pages.coordinations.RequestViewPage;
import ru.t1.consulting.talentforce.pages.elements.tabs.vacancy.VacancyTab;
import ru.t1.consulting.talentforce.testdata.entitiesManager.CoordinationScenarioManager;
import ru.t1.consulting.talentforce.tests.BaseTest;
import ru.t1.consulting.talentforce.utils.annotation.Ui;

import static ru.t1.consulting.talentforce.pages.elements.tabs.vacancy.DescriptionTab.DescriptionFields.*;
import static ru.t1.consulting.talentforce.steps.LoginSteps.openPage;
import static ru.t1.consulting.talentforce.utils.extentions.UiTestExtension.idRoleAutoRecruiter;

@Ui
@Isolated
@Owner("svfedorov")
@TmsLink("HRCRM-13791")
@Epic("Согласование 3.0")
@Feature("Согласование заявок")
@DisplayName("Карточка просмотра заявки")
@Story("Вкладка \"Вакансия\"")
public class VacancyTabTest extends BaseTest {

    private UserModel user;
    private UserModel recruiter;
    private UserModel coordinatingUser;
    private CoordinationModel request;
    private String requestId;

    @BeforeEach
    public void createTD() {
        scenarioManager.inactiveMainCoordinationScenario(CoordinationScenarioManager.EntityType.REQUEST);
        user = userManager.createUser(idRoleAutoRecruiter);
        recruiter = userManager.createUser(idRoleAutoRecruiter);
        coordinatingUser = userManager.createUser(idRoleAutoRecruiter);
        scenarioManager.createScenario("Автотестовый", user.getId(), recruiter);
        requestId = new CoordinationApiManager(user).createVacancyRequest(user, recruiter);
        new CoordinationApiManager(user).sendCoordination(requestId);
        request = sql.getSQLCoordination().getCoordination(requestId);
    }

    @AfterEach
    public void clean() {
        scenarioManager.activeMainCoordinationScenario(CoordinationScenarioManager.EntityType.REQUEST);
        userManager.deleteUser(user);
        userManager.deleteUser(recruiter);
        userManager.deleteUser(coordinatingUser);
        sql.getSQLCoordination().deleteRequest(requestId);
    }

    @Test
    @AllureId("28481")
    @DisplayName("Вкладка \"Вакансия\"")
    public void vacancyTab() {
        openPage(user, RequestViewPage.class, requestId)
                .checkHeader(request)
                .goToTab(VacancyTab.class)
                .checkValueVisible(NAME, true)
                .checkValueVisible(CUSTOM_NAME, true)
                .checkValueVisible(LOCATION, true)
                .checkValueVisible(COUNT_POSITION, true)
                .checkValueVisible(REASON_FOR_OPENING, true)
                .checkValueVisible(LAST_ACTION, true)
                .checkValueVisible(DIFFICULTY_LEVEL, true)
                .checkValueVisible(KEY_SKILLS, true)
                .checkValueVisible(SALARY, true)
                .checkValueVisible(BONUS_VALUE, true)
                .checkValueVisible(EXPERIENCE, true)
                .checkValueVisible(GRADE, true)
                .checkValueVisible(BUSINESS_UNIT, true)
                .checkValueVisible(DEPARTMENT, true)
                .checkValueVisible(ADDRESS, true)
                .checkValueVisible(PROJECT, true)
                .checkValueVisible(DIRECTOR, true)
                .checkValueVisible(PROJECT_DIRECTOR, true)
                .checkValueVisible(LINE_MANAGER, true)
                .checkValueVisible(EXTERNAL_CUSTOMER, true)
                .checkValueVisible(RECRUITER, true)
                .checkValueVisible(RECRUITER_ADD, true)
                .checkValueVisible(MANAGER_ADD, true)
                .checkValueVisible(SPECTATORS, true)
                .checkValueVisible(TECHNICAL_EXP, true)
                .checkValueVisible(HR_BP, true)
                .checkValueVisible(EMPLOYEE_CB, true)
                .checkValueVisible(AUTHOR, true)
                .checkValueVisible(DESIRABLE_SKILLS, true)
                .checkValueVisible(DEMANDS, true)
                .checkValueVisible(RESPONSIBILITIES, true)
                .checkValueVisible(CONDITIONS, true);
    }
}
