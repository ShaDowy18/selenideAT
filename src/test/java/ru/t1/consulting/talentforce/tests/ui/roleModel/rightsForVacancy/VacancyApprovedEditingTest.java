package ru.t1.consulting.talentforce.tests.ui.roleModel.rightsForVacancy;

import io.qameta.allure.AllureId;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.TmsLink;
import org.junit.jupiter.api.*;
import ru.t1.consulting.talentforce.api.schema.role.request.EditRoleRequestModel;
import ru.t1.consulting.talentforce.api.schema.rolesPermissions.ParticipantVacancyPermission;
import ru.t1.consulting.talentforce.api.service.administration.Role;
import ru.t1.consulting.talentforce.api.service.coordination.CoordinationApiManager;
import ru.t1.consulting.talentforce.db.model.UserModel;
import ru.t1.consulting.talentforce.db.model.VacancyModel;
import ru.t1.consulting.talentforce.pages.vacancies.VacancyViewPage;
import ru.t1.consulting.talentforce.testdata.entitiesManager.CoordinationScenarioManager;
import ru.t1.consulting.talentforce.tests.BaseTest;
import ru.t1.consulting.talentforce.utils.annotation.Ui;

import static ru.t1.consulting.talentforce.api.schema.rolesPermissions.CommonRolePermission.*;
import static ru.t1.consulting.talentforce.steps.LoginSteps.openPage;

@Ui
@TmsLink("HRCRM-13765")
@Epic("Ролевая модель")
@Feature("Права для вакансий")
@DisplayName("Правка (согласованные)")
public class VacancyApprovedEditingTest extends BaseTest {

    private static UserModel admin;
    private static UserModel user;
    private static UserModel recruiter;
    private static VacancyModel vacancy;
    private static VacancyModel anotherVacancy;
    private static String roleId;


    @BeforeAll
    public static void setUp() {
        admin = userManager.createAdmin();
        roleId = userManager.createRole("Vacancy approved to editing");
        new Role(admin).editRole(roleId);
        user = userManager.createUser(roleId);
        recruiter = userManager.createUser();
        scenarioManager.inactiveMainCoordinationScenario(CoordinationScenarioManager.EntityType.REQUEST);

        scenarioManager.createScenario("Автотестовый", user.getId(), recruiter);

        String requestId = new CoordinationApiManager(admin).createVacancyRequest(user, user);
        new CoordinationApiManager(recruiter).sendCoordination(requestId);
        new CoordinationApiManager(recruiter).approve(requestId);
        vacancy = sql.getSQLVacancies().getLastVacancy(user.getId());

        String anotherRequestId = new CoordinationApiManager(admin).createVacancyRequest(recruiter, recruiter);
        new CoordinationApiManager(recruiter).sendCoordination(anotherRequestId);
        new CoordinationApiManager(recruiter).approve(anotherRequestId);
        anotherVacancy = sql.getSQLVacancies().getLastVacancy(recruiter.getId());
    }

    @AfterAll
    public static void cleanUp() {
        scenarioManager.activeMainCoordinationScenario(CoordinationScenarioManager.EntityType.REQUEST);

        new Role(admin).deleteRole(roleId);
        vacancyManager.deleteVacancy(vacancy.getId(), false);
        vacancyManager.deleteVacancy(anotherVacancy.getId(), false);
        userManager.deleteUser(user);
        userManager.deleteUser(recruiter);
        userManager.deleteUser(admin);
    }

    @Test
    @AllureId("1036")
    @DisplayName("ТК1. Доступ \"Все\"")
    public void fullAccess() {
        EditRoleRequestModel customRole = EditRoleRequestModel.builder()
                .record(roleId)
                .returnRecord(roleId)
                .hrpacVacancyEditCoordination(ALL.getValue())
                .build();
        new Role(admin).editRole(roleId, customRole);
        openPage(user, VacancyViewPage.class, vacancy.getId())
                .checkButtonVisible(VacancyViewPage.VacancyButton.EDIT_BUTTON, true)
                .checkButtonClickable(VacancyViewPage.VacancyButton.EDIT_BUTTON, true);
        openPage(VacancyViewPage.class, anotherVacancy.getId())
                .checkButtonVisible(VacancyViewPage.VacancyButton.EDIT_BUTTON, true)
                .checkButtonClickable(VacancyViewPage.VacancyButton.EDIT_BUTTON, true);

    }

    @Test
    @AllureId("1037")
    @DisplayName("ТК2. Доступ \"Нет\"")
    public void noAccessTest() {
        EditRoleRequestModel customRole = EditRoleRequestModel.builder()
                .record(roleId)
                .returnRecord(roleId)
                .hrpacVacancyEditCoordination(NOT.getValue())
                .build();
        new Role(admin).editRole(roleId, customRole);
        openPage(user, VacancyViewPage.class, vacancy.getId())
                .checkButtonVisible(VacancyViewPage.VacancyButton.EDIT_BUTTON, false);
        openPage(VacancyViewPage.class, anotherVacancy.getId())
                .checkButtonVisible(VacancyViewPage.VacancyButton.EDIT_BUTTON, false);
    }

    @Test
    @AllureId("1038")
    @DisplayName("ТК3. Доступ \"Создано\"")
    public void createdAccessTest() {
        EditRoleRequestModel customRole = EditRoleRequestModel.builder()
                .record(roleId)
                .returnRecord(roleId)
                .hrpacVacancyEditCoordination(CREATOR.getValue())
                .build();
        new Role(admin).editRole(roleId, customRole);
        openPage(user, VacancyViewPage.class, anotherVacancy.getId())
                .checkButtonVisible(VacancyViewPage.VacancyButton.EDIT_BUTTON, false);
        openPage(VacancyViewPage.class, vacancy.getId())
                .checkButtonVisible(VacancyViewPage.VacancyButton.EDIT_BUTTON, true);
    }

    @Ui
    @Nested
    @Epic("Ролевая модель")
    @Feature("Права для вакансий")
    @DisplayName("Правка (согласованные)")
    class UserIsRecruiter {
        private VacancyModel addRecruiterVacancy;

        @BeforeEach
        public void createTD() {
            String requestId = new CoordinationApiManager(admin).createVacancyRequest(recruiter, recruiter);
            new CoordinationApiManager(recruiter).sendCoordination(requestId);
            new CoordinationApiManager(recruiter).approve(requestId);
            addRecruiterVacancy = sql.getSQLVacancies().getLastVacancy(recruiter.getId());

            vacancyManager.addAdditionalRecruiters(addRecruiterVacancy.getId(), user.getId());

            EditRoleRequestModel customRole = EditRoleRequestModel.builder()
                    .record(roleId)
                    .returnRecord(roleId)
                    .hrpacVacancyEditCoordination(ParticipantVacancyPermission.ASSIGNED_USER_NAME.getValue())
                    .build();
            new Role(admin).editRole(roleId, customRole, "custom_role[HRPAC_VACANCY][edit_coordination][]", ParticipantVacancyPermission.ADDITIONAL_ASSIGNED_IDS.getValue());
        }

        @AfterEach
        public void cleanUp() {
            vacancyManager.deleteVacancy(addRecruiterVacancy.getId(), false);
        }

        @Test
        @AllureId("1039")
        @DisplayName("ТК4. Доступ \"Рекрутер\" и \"Дополнительные рекрутеры\"")
        public void recruiterAccessTest() {
            openPage(user, VacancyViewPage.class, anotherVacancy.getId())
                    .checkButtonVisible(VacancyViewPage.VacancyButton.EDIT_BUTTON, false);
            openPage(VacancyViewPage.class, vacancy.getId())
                    .checkButtonVisible(VacancyViewPage.VacancyButton.EDIT_BUTTON, true);
            openPage(VacancyViewPage.class, addRecruiterVacancy.getId())
                    .checkButtonVisible(VacancyViewPage.VacancyButton.EDIT_BUTTON, true);
        }
    }
}
