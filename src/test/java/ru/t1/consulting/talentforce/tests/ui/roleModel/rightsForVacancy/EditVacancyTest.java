package ru.t1.consulting.talentforce.tests.ui.roleModel.rightsForVacancy;

import io.qameta.allure.*;
import org.junit.jupiter.api.*;
import ru.t1.consulting.talentforce.api.schema.role.request.EditRoleRequestModel;
import ru.t1.consulting.talentforce.api.schema.rolesPermissions.CommonRolePermission;
import ru.t1.consulting.talentforce.api.schema.rolesPermissions.ParticipantVacancyPermission;
import ru.t1.consulting.talentforce.api.service.administration.Role;
import ru.t1.consulting.talentforce.db.model.UserModel;
import ru.t1.consulting.talentforce.db.model.VacancyModel;
import ru.t1.consulting.talentforce.pages.vacancies.VacancyEditPage;
import ru.t1.consulting.talentforce.pages.vacancies.VacancyViewPage;
import ru.t1.consulting.talentforce.tests.BaseTest;
import ru.t1.consulting.talentforce.utils.annotation.Priority;
import ru.t1.consulting.talentforce.utils.annotation.PriorityLevel;
import ru.t1.consulting.talentforce.utils.annotation.Ui;

import static io.qameta.allure.Allure.step;
import static ru.t1.consulting.talentforce.pages.vacancies.VacancyViewPage.VacancyButton.EDIT_BUTTON;
import static ru.t1.consulting.talentforce.steps.LoginSteps.openPage;
import static ru.t1.consulting.talentforce.testdata.entitiesManager.VacancyManager.VacancyStatus.NEW;

@Ui
@Owner("atsurupa")
@TmsLink("HRCRM-9431")
@Priority(PriorityLevel.HIGH)
@Epic("Ролевая модель")
@Feature("Права для вакансий")
@DisplayName("Правка вакансии")
public class EditVacancyTest extends BaseTest {

    private UserModel user;
    private String roleId;
    private UserModel admin;
    private VacancyModel vacancy;
    private VacancyModel vacancyByAdmin;
    private VacancyModel addRecruiterVacancy;


    @BeforeEach
    public void createTD() {
        admin = userManager.createAdmin();
        roleId = userManager.createRole("Access to edit");
        new Role(admin).editRole(roleId);
        user = userManager.createUser(roleId);
        vacancy = vacancyManager.createVacancy(user);
        vacancyByAdmin = vacancyManager.createVacancy(admin);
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
    @AllureId("1032")
    @DisplayName("ТК1. Правка. Доступ Все")
    public void accessToEditAllVacancy() {
        step("Проверить правку вакансии, где пользователь указан как рекрутер", () ->
                openPage(user, VacancyViewPage.class, vacancy.getId())
                        .checkButtonVisible(EDIT_BUTTON, true)
                        .clickButton(EDIT_BUTTON, VacancyEditPage.class)
                        .checkBreadCrumbs(vacancy.getName(), "Редактирование"));
        step("Проверить правку вакансии, где пользователь указан не как рекрутер, создатель и пр.", () ->
                openPage(VacancyViewPage.class, vacancyByAdmin.getId())
                        .checkButtonVisible(EDIT_BUTTON, true)
                        .clickButton(EDIT_BUTTON, VacancyEditPage.class)
                        .checkBreadCrumbs(vacancyByAdmin.getName(), "Редактирование"));
    }

    @Test
    @AllureId("1033")
    @DisplayName("ТК2. Правка. Доступ \"Нет\"")
    public void accessToEditNonVacancy() {
        step("Подготовка ТД", () -> {
            EditRoleRequestModel recruiter = EditRoleRequestModel.builder()
                    .record(roleId)
                    .returnRecord(roleId)
                    .hrpacVacancyEdit(CommonRolePermission.NOT.getValue())
                    .build();
            new Role(admin).editRole(roleId, recruiter);
        });
        openPage(user, VacancyViewPage.class, vacancy.getId())
                .checkButtonVisible(EDIT_BUTTON, false);
        openPage(VacancyViewPage.class, vacancyByAdmin.getId())
                .checkButtonVisible(EDIT_BUTTON, false);
    }

    @Test
    @AllureId("1034")
    @DisplayName("ТК3. Правка. Доступ \"Создано\"")
    public void accessToEditCreatedVacancy() {
        step("Подготовка ТД", () -> {
            EditRoleRequestModel recruiter = EditRoleRequestModel.builder()
                    .record(roleId)
                    .returnRecord(roleId)
                    .hrpacVacancyEdit(ParticipantVacancyPermission.CREATED_BY_NAME.getValue())
                    .build();
            new Role(admin).editRole(roleId, recruiter);
        });
        step("Проверить правку вакансии, где пользователь указан как создатель", () ->
                openPage(user, VacancyViewPage.class, vacancy.getId())
                        .clickButton(EDIT_BUTTON, VacancyEditPage.class)
                        .checkBreadCrumbs(vacancy.getName(), "Редактирование"));
        step("Проверить правку вакансии, где пользователь НЕ указан как создатель", () ->
                openPage(VacancyViewPage.class, vacancyByAdmin.getId())
                        .checkButtonVisible(EDIT_BUTTON, false));
    }

    @Ui
    @Nested
    @Epic("Ролевая модель")
    @Feature("Права для вакансий")
    @DisplayName("Правка вакансии")
    class UserIsRecruiter {

        @BeforeEach
        public void createTD() {
            addRecruiterVacancy = vacancyManager.createVacancy(NEW);
        }

        @AfterEach
        public void cleanUp() {
            vacancyManager.deleteVacancy(addRecruiterVacancy);
        }

        @Test
        @AllureId("1035")
        @DisplayName("ТК4. Правка. Доступ \"Рекрутер\" и \"Дополнительные рекрутеры\"")
        public void accessToEditVacancyWhereUserIsRecruiter() {
            step("Подготовка ТД", () -> {
                vacancyManager.addAdditionalRecruiters(addRecruiterVacancy.getId(), user.getId());
                EditRoleRequestModel recruiter = EditRoleRequestModel.builder()
                        .record(roleId)
                        .returnRecord(roleId)
                        .hrpacVacancyEdit(ParticipantVacancyPermission.ASSIGNED_USER_NAME.getValue())
                        .build();
                new Role(admin).editRole(roleId, recruiter, "custom_role[HRPAC_VACANCY][edit][]", ParticipantVacancyPermission.ADDITIONAL_ASSIGNED_IDS.getValue());
            });
            step("Проверить правку вакансии, где пользователь указан как рекрутер", () ->
                    openPage(user, VacancyViewPage.class, vacancy.getId())
                            .clickButton(EDIT_BUTTON, VacancyEditPage.class)
                            .checkBreadCrumbs(vacancy.getName(), "Редактирование"));
            step("Проверить правку вакансии, где пользователь указан как доп. рекрутер", () ->
                    openPage(VacancyViewPage.class, addRecruiterVacancy.getId())
                            .clickButton(EDIT_BUTTON, VacancyEditPage.class)
                            .checkBreadCrumbs(addRecruiterVacancy.getName(), "Редактирование"));
            step("Проверить правку вакансии, где пользователь не указан ни как рекрутер, ни как доп. рекрутер", () ->
                    openPage(VacancyViewPage.class, vacancyByAdmin.getId())
                            .checkButtonVisible(EDIT_BUTTON, false));
        }
    }
}
