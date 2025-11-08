package ru.t1.consulting.talentforce.tests.ui.coordinations.module;

import io.qameta.allure.*;
import org.junit.jupiter.api.*;
import ru.t1.consulting.talentforce.api.schema.coordination.request.VacancyRequestModel;
import ru.t1.consulting.talentforce.api.service.administration.coordination.Scenario;
import ru.t1.consulting.talentforce.api.service.coordination.CoordinationApiManager;
import ru.t1.consulting.talentforce.db.model.UserModel;
import ru.t1.consulting.talentforce.pages.coordinations.CoordinationListPage;
import ru.t1.consulting.talentforce.pages.elements.table.CoordinationTable;
import ru.t1.consulting.talentforce.testdata.SQL.SQLCoordination;
import ru.t1.consulting.talentforce.testdata.entitiesManager.CoordinationScenarioManager;
import ru.t1.consulting.talentforce.tests.BaseTest;
import ru.t1.consulting.talentforce.utils.annotation.Ui;

import java.sql.Date;
import java.time.LocalDate;
import java.util.List;

import static com.codeborne.selenide.Selenide.page;
import static io.qameta.allure.Allure.step;
import static ru.t1.consulting.talentforce.steps.LoginSteps.openPage;
import static ru.t1.consulting.talentforce.testdata.entitiesManager.CoordinationScenarioManager.EntityType.REQUEST;
import static ru.t1.consulting.talentforce.utils.extentions.UiTestExtension.idRoleAutoRecruiter;

@Ui
@Owner("svfedorov")
@TmsLink("HRCRM-13791")
@Epic("Согласование 3.0")
@Feature("Модуль Согласования")
@DisplayName("Список согласований")
public class CoordinationListTest extends BaseTest {

    private static UserModel user;
    private static String coordinatingRequestID;
    private static String authorRequestID;
    private static UserModel recruiter;
    private VacancyRequestModel coordinatingVacancy;
    private VacancyRequestModel authorVacancy;

    @BeforeAll
    public static void preparedTD() {
        scenarioManager.inactiveMainCoordinationScenario(CoordinationScenarioManager.EntityType.REQUEST);
        user = userManager.createUser(idRoleAutoRecruiter);
        recruiter = userManager.createUser(idRoleAutoRecruiter);
        new Scenario(user).createScenarioOneStage("Автотестовый_Вакансия", REQUEST,
                "Автотестовый первый этап", CoordinationScenarioManager.Operator.AND, 1, recruiter.getId());
    }

    @AfterAll
    public static void deleteCoordination() {
        userManager.deleteUser(user);
        userManager.deleteUser(recruiter);
        scenarioManager.activeMainCoordinationScenario(CoordinationScenarioManager.EntityType.REQUEST);
    }

    @BeforeEach
    public void createRequests() {
        coordinatingVacancy = new CoordinationApiManager(user).generateTDForRequest(user, recruiter);
        coordinatingRequestID = new CoordinationApiManager(user).createVacancyRequest(coordinatingVacancy);
        new CoordinationApiManager(user).sendCoordination(coordinatingRequestID);

        authorVacancy = new CoordinationApiManager(user).generateTDForRequest(user, recruiter);
        authorRequestID = new CoordinationApiManager(user).createVacancyRequest(authorVacancy);
        new CoordinationApiManager(user).sendCoordination(authorRequestID);
    }

    @AfterEach
    public void deleteTD() {
        vacancyRequestManager.deleteRequest(coordinatingRequestID);
        vacancyRequestManager.deleteRequest(authorRequestID);
    }

    @Test
    @AllureId("28362")
    @DisplayName("Отображение списка")
    public void displayingList() {
        openPage(user, CoordinationListPage.class)
                .checkVisiblePage()
                .checkUserCountInfo(sql.getSQLCoordination().getCountCoordination())
                .checkSwitcher(false)
                .setSwitcher(true)
                .getCoordinationTable()
                .checkHeadings();
    }

    @Test
    @AllureId("28505")
    @DisplayName("Свитчер Требуют действия")
    public void checkSwitcher() {
        openPage(recruiter, CoordinationListPage.class)
                .checkVisiblePage();
        page(CoordinationListPage.class)
                .setSwitcher(true)
                .getCoordinationTable()
                .checkListValues(CoordinationTable.CoordinationTableColumns.NAME, List.of(coordinatingVacancy.getNameId(), authorVacancy.getNameId()));
    }

    @Test
    @AllureId("28573")
    @DisplayName("Элементы таблицы которые требуют срочных действий")
    public void checkUrgentActions() {
        step("Изменение сроков", () -> {
            sql.getSQLCoordination().updateCoordinationTerm(SQLCoordination.CoordinationType.REQUEST, Date.valueOf(LocalDate.now()), coordinatingRequestID);
            sql.getSQLCoordination().updateCoordinationTerm(SQLCoordination.CoordinationType.REQUEST, Date.valueOf(LocalDate.now().minusDays(1)), authorRequestID);
        });
        openPage(recruiter, CoordinationListPage.class)
                .checkVisiblePage()
                .checkUserCountInfo(sql.getSQLCoordination().getCountCoordination())
                .setSwitcher(true)
                .getCoordinationTable()
                .checkTooltipMessage("Срок согласования истекает сегодня", coordinatingVacancy.getNameId(), user.getLast_name() + " " + user.getFirst_name())
                .checkTooltipMessage("Срок согласования истёк", authorVacancy.getNameId(), user.getLast_name() + " " + user.getFirst_name());
    }
}
