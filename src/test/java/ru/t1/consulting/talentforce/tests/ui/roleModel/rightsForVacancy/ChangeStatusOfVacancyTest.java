package ru.t1.consulting.talentforce.tests.ui.roleModel.rightsForVacancy;

import io.qameta.allure.*;
import org.junit.jupiter.api.*;
import ru.t1.consulting.talentforce.api.schema.role.request.EditRoleRequestModel;
import ru.t1.consulting.talentforce.api.schema.rolesPermissions.CommonRolePermission;
import ru.t1.consulting.talentforce.api.schema.rolesPermissions.ParticipantVacancyPermission;
import ru.t1.consulting.talentforce.api.service.administration.Role;
import ru.t1.consulting.talentforce.db.model.UserModel;
import ru.t1.consulting.talentforce.db.model.VacancyModel;
import ru.t1.consulting.talentforce.pages.vacancies.VacancyViewPage;
import ru.t1.consulting.talentforce.testdata.entitiesManager.VacancyManager;
import ru.t1.consulting.talentforce.tests.BaseTest;
import ru.t1.consulting.talentforce.utils.annotation.Priority;
import ru.t1.consulting.talentforce.utils.annotation.PriorityLevel;
import ru.t1.consulting.talentforce.utils.annotation.Ui;

import static com.codeborne.selenide.Selenide.page;
import static io.qameta.allure.Allure.step;
import static ru.t1.consulting.talentforce.steps.LoginSteps.openPage;
import static ru.t1.consulting.talentforce.testdata.entitiesManager.VacancyManager.VacancyStatus.OPEN;

@Ui
@Owner("atsurupa")
@TmsLink("HRCRM-9445")
@Priority(PriorityLevel.HIGH)
@Epic("Ролевая модель")
@Feature("Права для вакансий")
@DisplayName("Смена статуса вакансии")
public class ChangeStatusOfVacancyTest extends BaseTest {

    private final VacancyManager.VacancyStatus oldStatus = OPEN;
    private final VacancyManager.VacancyStatus newStatus = VacancyManager.VacancyStatus.ON_PAUSE;
    private UserModel user;
    private String roleId;
    private UserModel admin;
    private VacancyModel vacancy;
    private VacancyModel vacancyByAdmin;
    private VacancyModel addRecruiterVacancy;

    @BeforeEach
    public void createTD() {
        admin = userManager.createAdmin();
        roleId = userManager.createRole("Access to change status");
        new Role(admin).editRole(roleId);
        user = userManager.createUser(roleId);
        vacancy = vacancyManager.createVacancy(user);
        vacancyByAdmin = vacancyManager.createVacancy(oldStatus, admin);
    }

    @AfterEach
    public void deleteTD() {
        userManager.deleteUser(user);
        userManager.deleteRole(roleId);
        userManager.deleteUser(admin);
        vacancyManager.deleteVacancy(vacancy);
        vacancyManager.deleteVacancy(vacancyByAdmin);
    }

    @Test
    @AllureId("1053")
    @DisplayName("ТК1. Смена статуса. Доступ Все")
    public void accessToChangeStatusOfAllVacancy() {
        step("Проверить смену статуса вакансии, где пользователь указан как рекрутер", () -> {
            openPage(user, VacancyViewPage.class, vacancy.getId())
                    .checkStatus(oldStatus, true)
                    .changeStatus(newStatus)
                    .checkStatus(newStatus, true);
            refreshPage();
            page(VacancyViewPage.class)
                    .checkStatus(newStatus, true);
        });
        step("Проверить смену статуса вакансии, где пользователь указан не как рекрутер, создатель и пр.", () -> {
            openPage(VacancyViewPage.class, vacancyByAdmin.getId())
                    .checkStatus(oldStatus, true)
                    .changeStatus(newStatus)
                    .checkStatus(newStatus, true);
            refreshPage();
            page(VacancyViewPage.class)
                    .checkStatus(newStatus, true);
        });
    }

    @Test
    @AllureId("1054")
    @DisplayName("ТК2. Смена статуса. Доступ \"Нет\"")
    public void accessToChangeStatusOfNonVacancy() {
        step("Подготовка ТД", () -> {
            EditRoleRequestModel recruiter = EditRoleRequestModel.builder()
                    .record(roleId)
                    .returnRecord(roleId)
                    .hrpacVacancyStatusId(CommonRolePermission.NOT.getValue())
                    .build();
            new Role(admin).editRole(roleId, recruiter);
        });
        step("Проверить смену статуса вакансии, где пользователь указан как рекрутер", () ->
                openPage(user, VacancyViewPage.class, vacancy.getId())
                        .checkStatus(oldStatus, false));
        step("Проверить смену статуса вакансии, где пользователь указан не как рекрутер, создатель и пр.", () ->
                openPage(VacancyViewPage.class, vacancyByAdmin.getId())
                        .checkStatus(oldStatus, false));
    }

    @Test
    @AllureId("1055")
    @DisplayName("ТК3. Смена статуса. Доступ \"Создано\"")
    public void accessToChangeStatusOfCreatedVacancy() {
        step("Подготовка ТД", () -> {
            EditRoleRequestModel recruiter = EditRoleRequestModel.builder()
                    .record(roleId)
                    .returnRecord(roleId)
                    .hrpacVacancyStatusId(ParticipantVacancyPermission.CREATED_BY_NAME.getValue())
                    .build();
            new Role(admin).editRole(roleId, recruiter);
        });
        step("Проверить смену статуса вакансии, где пользователь указан как создатель", () -> {
            openPage(user, VacancyViewPage.class, vacancy.getId())
                    .checkStatus(oldStatus, true)
                    .changeStatus(newStatus)
                    .checkStatus(newStatus, true);
            refreshPage();
            page(VacancyViewPage.class)
                    .checkStatus(newStatus, true);
        });
        step("Проверить смену статуса вакансии, где пользователь НЕ указан как создатель", () ->
                openPage(VacancyViewPage.class, vacancyByAdmin.getId())
                        .checkStatus(oldStatus, false));
    }

    @Ui
    @Nested
    @Epic("Ролевая модель")
    @Feature("Права для вакансий")
    @DisplayName("Смена статуса вакансии")
    class UserIsRecruiter {

        @BeforeEach
        public void createTD() {
            addRecruiterVacancy = vacancyManager.createVacancy(oldStatus);
            vacancyManager.addAdditionalRecruiters(addRecruiterVacancy.getId(), user.getId());
        }

        @AfterEach
        public void cleanUp() {
            vacancyManager.deleteVacancy(addRecruiterVacancy);
        }

        @Test
        @AllureId("1056")
        @DisplayName("ТК4. Смена статуса. Доступ \"Рекрутер\" и \"Дополнительные рекрутеры\"")
        public void accessToChangeStatusOfVacancyWhereUserIsRecruiter() {
            step("Подготовка ТД", () -> {
                EditRoleRequestModel recruiter = EditRoleRequestModel.builder()
                        .record(roleId)
                        .returnRecord(roleId)
                        .hrpacVacancyStatusId(ParticipantVacancyPermission.ASSIGNED_USER_NAME.getValue())
                        .build();
                new Role(admin).editRole(roleId, recruiter, "custom_role[HRPAC_VACANCY][status_id][]", ParticipantVacancyPermission.ADDITIONAL_ASSIGNED_IDS.getValue());
            });
            step("Проверить смену статуса вакансии, где пользователь указан как рекрутер", () -> {
                openPage(user, VacancyViewPage.class, vacancy.getId())
                        .checkStatus(oldStatus, true)
                        .changeStatus(newStatus)
                        .checkStatus(newStatus, true);
                refreshPage();
                page(VacancyViewPage.class)
                        .checkStatus(newStatus, true);
            });
            step("Проверить смену статуса вакансии, где пользователь указан как доп. рекрутер", () -> {
                openPage(VacancyViewPage.class, addRecruiterVacancy.getId())
                        .checkStatus(oldStatus, true)
                        .changeStatus(newStatus)
                        .checkStatus(newStatus, true);
                refreshPage();
                page(VacancyViewPage.class)
                        .checkStatus(newStatus, true);
            });
            step("Проверить смену статуса вакансии, где пользователь не указан ни как рекрутер, ни как доп. рекрутер", () -> {
                openPage(VacancyViewPage.class, vacancyByAdmin.getId())
                        .checkStatus(oldStatus, false);
            });
        }
    }
}
