package ru.t1.consulting.talentforce.tests.ui.roleModel.rightsForVacancy;

import io.qameta.allure.*;
import org.junit.jupiter.api.*;
import ru.t1.consulting.talentforce.api.schema.role.request.EditRoleRequestModel;
import ru.t1.consulting.talentforce.api.schema.rolesPermissions.CommonRolePermission;
import ru.t1.consulting.talentforce.api.schema.rolesPermissions.ParticipantVacancyPermission;
import ru.t1.consulting.talentforce.api.service.administration.Role;
import ru.t1.consulting.talentforce.db.model.UserModel;
import ru.t1.consulting.talentforce.db.model.VacancyModel;
import ru.t1.consulting.talentforce.pages.elements.modalwindows.ModalWindow;
import ru.t1.consulting.talentforce.pages.vacancies.VacancyViewPage;
import ru.t1.consulting.talentforce.tests.BaseTest;
import ru.t1.consulting.talentforce.utils.annotation.Priority;
import ru.t1.consulting.talentforce.utils.annotation.PriorityLevel;
import ru.t1.consulting.talentforce.utils.annotation.Ui;

import static io.qameta.allure.Allure.step;
import static ru.t1.consulting.talentforce.pages.vacancies.VacancyViewPage.AdditionalAction.DELETE;
import static ru.t1.consulting.talentforce.pages.vacancies.VacancyViewPage.VacancyButton.ADDITIONAL_ACTION_BUTTON;
import static ru.t1.consulting.talentforce.steps.LoginSteps.openPage;
import static ru.t1.consulting.talentforce.testdata.entitiesManager.VacancyManager.VacancyStatus.NEW;

@Ui
@Owner("atsurupa")
@TmsLink("HRCRM-9370")
@Priority(PriorityLevel.MEDIUM)
@Epic("Ролевая модель")
@Feature("Права для вакансий")
@DisplayName("Удаление вакансии")
public class VacancyDeletionTest extends BaseTest {

    private UserModel user;
    private String roleId;
    private UserModel admin;
    private VacancyModel vacancy;
    private VacancyModel vacancyByAdmin;
    private VacancyModel addRecruiterVacancy;

    @BeforeEach
    public void createTD() {
        admin = userManager.createAdmin();
        roleId = userManager.createRole("Access to deletion");
        new Role(admin).editRole(roleId);
        user = userManager.createUser(roleId);
        vacancy = vacancyManager.createVacancy(NEW, user);
        vacancyByAdmin = vacancyManager.createVacancy(NEW, admin);
    }

    @AfterEach
    public void cleanUp() {
        userManager.deleteRole(roleId);
        userManager.deleteUser(admin);
        userManager.deleteUser(user);
        vacancyManager.deleteVacancy(vacancy);
        vacancyManager.deleteVacancy(vacancyByAdmin);
    }


    @Test
    @AllureId("1028")
    @DisplayName("ТК1. Удаление. Доступ Все")
    public void accessToDeleteAllVacancy() {
        step("Проверить удаление вакансии, где пользователь указан как рекрутер", () -> {
            openPage(user, VacancyViewPage.class, vacancy.getId())
                    .clickButton(ADDITIONAL_ACTION_BUTTON, VacancyViewPage.class)
                    .checkActionVisible(VacancyViewPage.AdditionalAction.DELETE, true)
                    .clickActionVacancy(DELETE);
            new ModalWindow("Удалить").checkVisible(true);
        });
        step("Проверить удаление вакансии, где пользователь указан не как рекрутер, создатель и пр.", () -> {
            openPage(VacancyViewPage.class, vacancyByAdmin.getId())
                    .clickButton(ADDITIONAL_ACTION_BUTTON, VacancyViewPage.class)
                    .checkActionVisible(VacancyViewPage.AdditionalAction.DELETE, true)
                    .clickActionVacancy(DELETE);
            new ModalWindow("Удалить").checkVisible(true);
        });
    }

    @Test
    @AllureId("1029")
    @DisplayName("ТК2. Удаление. Доступ \"Нет\"")
    public void accessToDeleteNonVacancy() {
        step("Подготовка ТД", () -> {
            EditRoleRequestModel recruiter = EditRoleRequestModel.builder()
                    .record(roleId)
                    .returnRecord(roleId)
                    .hrpacVacancyDelete(CommonRolePermission.NOT.getValue())
                    .build();
            new Role(admin).editRole(roleId, recruiter);
        });
        openPage(user, VacancyViewPage.class, vacancy.getId())
                .clickButton(ADDITIONAL_ACTION_BUTTON, VacancyViewPage.class)
                .checkActionVisible(VacancyViewPage.AdditionalAction.DELETE, false);
        openPage(VacancyViewPage.class, vacancyByAdmin.getId())
                .clickButton(ADDITIONAL_ACTION_BUTTON, VacancyViewPage.class)
                .checkActionVisible(VacancyViewPage.AdditionalAction.DELETE, false);
    }

    @Test
    @AllureId("1030")
    @DisplayName("ТК3. Удаление. Доступ \"Создано\"")
    public void accessToDeleteCreatedVacancy() {
        step("Подготовка ТД", () -> {
            EditRoleRequestModel recruiter = EditRoleRequestModel.builder()
                    .record(roleId)
                    .returnRecord(roleId)
                    .hrpacVacancyDelete(ParticipantVacancyPermission.CREATED_BY_NAME.getValue())
                    .build();
            new Role(admin).editRole(roleId, recruiter);
        });
        step("Проверить удаление вакансии, где пользователь указан как создатель", () -> {
            openPage(user, VacancyViewPage.class, vacancy.getId())
                    .clickButton(ADDITIONAL_ACTION_BUTTON, VacancyViewPage.class)
                    .checkActionVisible(VacancyViewPage.AdditionalAction.DELETE, true)
                    .clickActionVacancy(DELETE);
            new ModalWindow("Удалить").checkVisible(true);
        });
        step("Проверить удаление вакансии, где пользователь НЕ указан как создатель", () ->
                openPage(VacancyViewPage.class, vacancyByAdmin.getId())
                        .clickButton(ADDITIONAL_ACTION_BUTTON, VacancyViewPage.class)
                        .checkActionVisible(VacancyViewPage.AdditionalAction.DELETE, false));
    }

    @Ui
    @Nested
    @Epic("Ролевая модель")
    @Feature("Права для вакансий")
    @DisplayName("Удаление вакансии")
    class UserIsRecruiter {

        @BeforeEach
        public void createTD() {
            addRecruiterVacancy = vacancyManager.createVacancy(NEW);
            vacancyManager.addAdditionalRecruiters(addRecruiterVacancy.getId(), user.getId());
        }

        @AfterEach
        public void cleanUp() {
            vacancyManager.deleteVacancy(addRecruiterVacancy);
        }

        @Test
        @AllureId("1031")
        @DisplayName("ТК4. Удаление. Доступ \"Рекрутер\" и \"Дополнительные рекрутеры\"")
        public void accessToDeleteVacancyWhereUserIsRecruiter() {
            step("Подготовка ТД", () -> {
                EditRoleRequestModel recruiter = EditRoleRequestModel.builder()
                        .record(roleId)
                        .returnRecord(roleId)
                        .hrpacVacancyDelete(ParticipantVacancyPermission.ASSIGNED_USER_NAME.getValue())
                        .build();
                new Role(admin).editRole(roleId, recruiter, "custom_role[HRPAC_VACANCY][delete][]", ParticipantVacancyPermission.ADDITIONAL_ASSIGNED_IDS.getValue());
            });
            step("Проверить удаление вакансии, где пользователь указан как рекрутер", () -> {
                openPage(user, VacancyViewPage.class, vacancy.getId())
                        .clickButton(ADDITIONAL_ACTION_BUTTON, VacancyViewPage.class)
                        .checkActionVisible(VacancyViewPage.AdditionalAction.DELETE, true)
                        .clickActionVacancy(DELETE);
                new ModalWindow("Удалить").checkVisible(true);
            });
            step("Проверить удаление вакансии, где пользователь указан как доп. рекрутер", () -> {
                openPage(VacancyViewPage.class, addRecruiterVacancy.getId())
                        .checkStatus(NEW, true)
                        .clickButton(ADDITIONAL_ACTION_BUTTON, VacancyViewPage.class)
                        .checkActionVisible(VacancyViewPage.AdditionalAction.DELETE, true)
                        .clickActionVacancy(DELETE);
                new ModalWindow("Удалить").checkVisible(true);
            });
            step("Проверить удаление вакансии, где пользователь не указан ни как рекрутер, ни как доп. рекрутер", () ->
                    openPage(VacancyViewPage.class, vacancyByAdmin.getId())
                            .clickButton(ADDITIONAL_ACTION_BUTTON, VacancyViewPage.class)
                            .checkActionVisible(VacancyViewPage.AdditionalAction.DELETE, false));
        }
    }
}
