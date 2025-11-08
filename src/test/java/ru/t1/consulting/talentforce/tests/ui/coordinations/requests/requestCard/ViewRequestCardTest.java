package ru.t1.consulting.talentforce.tests.ui.coordinations.requests.requestCard;

import io.qameta.allure.AllureId;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.TmsLink;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.parallel.Isolated;
import ru.t1.consulting.talentforce.api.schema.coordination.request.VacancyRequestModel;
import ru.t1.consulting.talentforce.api.service.coordination.CoordinationApiManager;
import ru.t1.consulting.talentforce.db.model.UserModel;
import ru.t1.consulting.talentforce.pages.coordinations.RequestViewPage;
import ru.t1.consulting.talentforce.pages.coordinations.RequestsListPage;
import ru.t1.consulting.talentforce.testdata.entitiesManager.CoordinationScenarioManager;
import ru.t1.consulting.talentforce.tests.BaseTest;
import ru.t1.consulting.talentforce.utils.annotation.Priority;
import ru.t1.consulting.talentforce.utils.annotation.PriorityLevel;
import ru.t1.consulting.talentforce.utils.annotation.Ui;

import static ru.t1.consulting.talentforce.pages.coordinations.RequestViewPage.RequestValues.*;
import static ru.t1.consulting.talentforce.pages.coordinations.RequestViewPage.Tabs.*;
import static ru.t1.consulting.talentforce.steps.LoginSteps.openPage;
import static ru.t1.consulting.talentforce.utils.extentions.UiTestExtension.idRoleAutoRecruiter;

@Ui
@Isolated
@TmsLink("HRCRM-9793")
@Priority(PriorityLevel.HIGH)
@Epic("Согласование 3.0")
@Feature("Согласование заявок")
@DisplayName("Карточка просмотра заявки")
public class ViewRequestCardTest extends BaseTest {

    private UserModel user;
    private UserModel recruiter;
    private VacancyRequestModel vacancyRequestModel;
    private String requestId;

    @BeforeEach
    public void prepareTD() {
        sql.getSQLCoordination().deleteNotConfirmedRequest();
        scenarioManager.inactiveMainCoordinationScenario(CoordinationScenarioManager.EntityType.REQUEST);

        user = userManager.createUser(idRoleAutoRecruiter);
        recruiter = userManager.createUser(idRoleAutoRecruiter);

        scenarioManager.createScenario("Автотестовый", user.getId(), recruiter);
        vacancyRequestModel = new CoordinationApiManager().generateTDForRequest(user, recruiter);
        requestId = new CoordinationApiManager(user).createVacancyRequest(vacancyRequestModel);
        new CoordinationApiManager(user).sendCoordination(requestId);
    }

    @AfterEach
    public void deleteTD() {
        scenarioManager.activeMainCoordinationScenario(CoordinationScenarioManager.EntityType.REQUEST);
        userManager.deleteUser(user);
        userManager.deleteUser(recruiter);
        vacancyRequestManager.deleteRequest(requestId);
    }

    @Test
    @AllureId("1335")
    @DisplayName("Отображение информации в форме просмотра заявки на вакансию")
    public void displayingInformationInRequestCard() {
        openPage(user, RequestsListPage.class);
        RequestViewPage requestPage = openPage(RequestViewPage.class, requestId)
                .checkStatusCoordination("На согласовании")
                .checkCoordinationName(vacancyRequestModel.getNameId())
                .checkDifLevelVisibility(vacancyRequestModel.getDifficultyLevelName())
                .checkLocation(vacancyRequestModel.getLocation())
                .checkNumberOfPosition(1)
                .checkReasonOpening(vacancyRequestModel.getReasonForOpening())
                .checkButtonRow()
                .checkButtonAction()
                .checkLastActivity()
                .checkFieldVisibility(SKILL)
                .checkFieldVisibility(SALARY)
                .checkFieldVisibility(BONUS_VALUE)
                .checkFieldVisibility(EXPERIENCE)
                .checkFieldVisibility(GRADE)
                .checkFieldVisibility(BUSINESS_UNIT)
                .checkFieldVisibility(DEPARTMENT)
                .checkFieldVisibility(ADDRESS)
                .checkFieldVisibility(PROJECT)
                .checkFieldVisibility(PROJECT_DESCRIPTION)
                .checkFieldVisibility(DIRECTOR_NAME)
                .checkFieldVisibility(PROJECT_DIRECTOR_NAME)
                .checkFieldVisibility(LINE_MANAGER_NAME)
                .checkFieldVisibility(RECRUITER_NAME)
                .checkFieldVisibility(AUTHOR)
                .checkFieldVisibility(SKILL_DIS)
                .checkFieldVisibility(REQUIREMENT)
                .checkFieldVisibility(ROLE);
        requestPage
                .checkTab(HISTORY)
                .checkTab(DOCUMENTS)
                .checkTab(COMMENTS);
    }
}
