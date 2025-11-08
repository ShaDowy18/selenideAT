package ru.t1.consulting.talentforce.tests.ui.roleModel.pairedChecks;

import io.qameta.allure.AllureId;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.TmsLink;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import ru.t1.consulting.talentforce.api.schema.role.request.EditRoleRequestModel;
import ru.t1.consulting.talentforce.api.schema.rolesPermissions.AccessToStagesPermission;
import ru.t1.consulting.talentforce.api.schema.rolesPermissions.CommonRolePermission;
import ru.t1.consulting.talentforce.api.service.administration.Role;
import ru.t1.consulting.talentforce.api.service.coordination.CoordinationApiManager;
import ru.t1.consulting.talentforce.db.model.UserModel;
import ru.t1.consulting.talentforce.db.model.VacancyModel;
import ru.t1.consulting.talentforce.pages.elements.Alert;
import ru.t1.consulting.talentforce.pages.vacancies.VacancyMassEditPage;
import ru.t1.consulting.talentforce.pages.vacancies.VacancyPage;
import ru.t1.consulting.talentforce.pages.vacancies.VacancyViewPage;
import ru.t1.consulting.talentforce.testdata.entitiesManager.CoordinationScenarioManager;
import ru.t1.consulting.talentforce.tests.BaseTest;
import ru.t1.consulting.talentforce.utils.annotation.Ui;

import static com.codeborne.selenide.Selenide.page;
import static com.codeborne.selenide.Selenide.sleep;
import static ru.t1.consulting.talentforce.api.schema.rolesPermissions.CommonRolePermission.NOT;
import static ru.t1.consulting.talentforce.api.schema.rolesPermissions.ParticipantVacancyPermission.*;
import static ru.t1.consulting.talentforce.steps.LoginSteps.openPage;

@Ui
@TmsLink("HRCRM-13765")
@Epic("Ролевая модель")
@Feature("Парные проверки")
@DisplayName("Правка вакансий")
public class VacancyEditingTest extends BaseTest {

    private static UserModel admin;
    private static UserModel user;
    private static UserModel recruiter;
    private static VacancyModel vacancy;
    private static VacancyModel secondVacancy;
    private static String roleId;
    private static String requestId;
    private final String textAlert = "Среди выбранных вакансий есть недоступные для редактирования. Выберите только доступные вакансии и попробуйте снова";


    @BeforeAll
    public static void setUp() {
        admin = userManager.createAdmin();
        roleId = userManager.createRole("Paired available to editing");
        new Role(admin).editRole(roleId);
        user = userManager.createUser(roleId);
        recruiter = userManager.createUser();

        vacancy = vacancyManager.createVacancy(user);

        scenarioManager.inactiveMainCoordinationScenario(CoordinationScenarioManager.EntityType.REQUEST);
    }

    @AfterAll
    public static void cleanUp() {
        scenarioManager.activeMainCoordinationScenario(CoordinationScenarioManager.EntityType.REQUEST);
        new Role(admin).deleteRole(roleId);
        vacancyManager.deleteVacancy(vacancy);
        userManager.deleteUser(user);
        userManager.deleteUser(recruiter);
        userManager.deleteUser(admin);
    }

    @Test
    @AllureId("1115")
    @DisplayName("ТК. Проверка настроек \"Правка\" и \"Правка (согласованные)\" в вакансиях")
    public void shouldAllowEditingInDraftAndApprovedVacancies() {
        scenarioManager.createScenario("Автотестовый", user.getId(), recruiter);
        requestId = new CoordinationApiManager(admin).createVacancyRequest(user, recruiter);
        new CoordinationApiManager(recruiter).sendCoordination(requestId);
        new CoordinationApiManager(recruiter).approve(requestId);
        sleep(5000);
        secondVacancy = sql.getSQLVacancies().getLastVacancy(user.getId());
        EditRoleRequestModel customRole = EditRoleRequestModel.builder()
                .record(roleId)
                .returnRecord(roleId)
                .hrpacVacancyEdit(ASSIGNED_USER_NAME.getValue())
                .hrpacVacancyEditCoordination(MANAGER_ID.getValue())
                .hrpacCandidatesAccessToStages(AccessToStagesPermission.ADDED.getIdStage())
                .build();
        new Role(admin).editRole(roleId, customRole);
        openPage(user, VacancyViewPage.class, vacancy.getId())
                .checkButtonVisible(VacancyViewPage.VacancyButton.EDIT_BUTTON, true)
                .checkButtonClickable(VacancyViewPage.VacancyButton.EDIT_BUTTON, true);
        openPage(VacancyViewPage.class, secondVacancy.getId())
                .checkButtonVisible(VacancyViewPage.VacancyButton.EDIT_BUTTON, false);

    }

    @Test
    @AllureId("40404")
    @DisplayName("ТК2. Массовый выбор и Правка (создано)")
    public void bulkEditCreatedVacancies() {
        EditRoleRequestModel customRole = EditRoleRequestModel.builder()
                .record(roleId)
                .returnRecord(roleId)
                .hrpacVacancyEdit(CREATED_BY_NAME.getValue())
                .hrpacVacancyMassUpdate(CommonRolePermission.INSTALL.getValue())
                .build();
        new Role(admin).editRole(roleId, customRole);
        openPage(user, VacancyPage.class)
                .clickButtonMassSelect()
                .getVacancyTable()
                .selectAll();
        page(VacancyPage.class)
                .clickMassAction()
                .clickAction("Массовое редактирование", VacancyPage.class);
        new Alert().checkStatus(false).checkText(textAlert);
        page(VacancyPage.class)
                .getVacancyTable()
                .selectAll();
        page(VacancyPage.class)
                .getVacancyTable()
                .selectVacancy(vacancy);
        page(VacancyPage.class)
                .clickMassAction()
                .clickAction("Массовое редактирование", VacancyMassEditPage.class)
                .checkHeader();
    }

    @Test
    @AllureId("40405")
    @DisplayName("ТК3. Массовый выбор и Правка (нет)")
    public void bulkEditDisabled() {
        EditRoleRequestModel customRole = EditRoleRequestModel.builder()
                .record(roleId)
                .returnRecord(roleId)
                .hrpacVacancyEdit(NOT.getValue())
                .hrpacVacancyMassUpdate(CommonRolePermission.INSTALL.getValue())
                .build();
        new Role(admin).editRole(roleId, customRole);
        openPage(user, VacancyPage.class)
                .clickButtonMassSelect()
                .getVacancyTable()
                .selectVacancy(vacancy);
        page(VacancyPage.class)
                .clickMassAction()
                .clickAction("Массовое редактирование", VacancyPage.class);
        new Alert().checkStatus(false).checkText(textAlert);
    }

    @Test
    @AllureId("40406")
    @DisplayName("ТК4. Массовый выбор и Правка (рекрутер)")
    public void bulkEditAsRecruiter() {
        EditRoleRequestModel customRole = EditRoleRequestModel.builder()
                .record(roleId)
                .returnRecord(roleId)
                .hrpacVacancyEdit(ASSIGNED_USER_NAME.getValue())
                .hrpacVacancyMassUpdate(CommonRolePermission.INSTALL.getValue())
                .build();
        new Role(admin).editRole(roleId, customRole);
        openPage(user, VacancyPage.class)
                .clickButtonMassSelect()
                .getVacancyTable()
                .selectAll();
        page(VacancyPage.class)
                .clickMassAction()
                .clickAction("Массовое редактирование", VacancyPage.class);
        new Alert().checkStatus(false).checkText(textAlert);
        page(VacancyPage.class)
                .getVacancyTable()
                .selectAll();
        page(VacancyPage.class)
                .getVacancyTable()
                .selectVacancy(vacancy);
        page(VacancyPage.class)
                .clickMassAction()
                .clickAction("Массовое редактирование", VacancyMassEditPage.class)
                .checkHeader();
    }
}
