package ru.t1.consulting.talentforce.tests.ui.roleModel.rightsForVacancy;

import io.qameta.allure.*;
import org.junit.jupiter.api.*;
import ru.t1.consulting.talentforce.api.schema.role.request.EditRoleRequestModel;
import ru.t1.consulting.talentforce.api.schema.rolesPermissions.CommonRolePermission;
import ru.t1.consulting.talentforce.api.schema.rolesPermissions.ParticipantVacancyPermission;
import ru.t1.consulting.talentforce.api.service.administration.Role;
import ru.t1.consulting.talentforce.db.model.UserModel;
import ru.t1.consulting.talentforce.db.model.VacancyModel;
import ru.t1.consulting.talentforce.pages.elements.Alert;
import ru.t1.consulting.talentforce.pages.vacancies.VacancyViewPage;
import ru.t1.consulting.talentforce.utils.annotation.Priority;
import ru.t1.consulting.talentforce.utils.annotation.PriorityLevel;
import ru.t1.consulting.talentforce.utils.annotation.Ui;

import static io.qameta.allure.Allure.step;
import static ru.t1.consulting.talentforce.TFProject.userManager;
import static ru.t1.consulting.talentforce.TFProject.vacancyManager;
import static ru.t1.consulting.talentforce.steps.LoginSteps.openPage;
import static ru.t1.consulting.talentforce.testdata.entitiesManager.VacancyManager.VacancyStatus.OPEN;

@Ui
@Owner("atsurupa")
@TmsLink("HRCRM-9432")
@Priority(PriorityLevel.HIGH)
@Epic("Ролевая модель")
@Feature("Права для вакансий")
@DisplayName("Просмотр вакансии")
public class ViewVacancyTest {

    private final String errorText = "У Вас нет доступа к данной странице. Свяжитесь с вашим системным администратором для получения соответствующих прав.";
    private UserModel user;
    private String roleId;
    private UserModel admin;
    private VacancyModel vacancy;
    private VacancyModel vacancyByAdmin;
    private VacancyModel addRecruiterVacancy;

    @BeforeEach
    public void createTD() {
        admin = userManager.createAdmin();
        roleId = userManager.createRole("Access to view vacancy");
        new Role(admin).editRole(roleId);
        user = userManager.createUser(roleId);
        vacancy = vacancyManager.createVacancy(user);
        vacancyByAdmin = vacancyManager.createVacancy(OPEN, admin, 1);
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
    @AllureId("1040")
    @DisplayName("ТК1. Просмотр. Доступ Все")
    public void accessToViewAllVacancy() {
        step("Проверить просмотр вакансии, где пользователь указан как рекрутер", () ->
                openPage(user, VacancyViewPage.class, vacancy.getId())
                        .checkNameVacancy(vacancy.getName()));

        step("Проверить просмотр вакансии, где пользователь указан не как рекрутер, создатель и пр.", () ->
                openPage(VacancyViewPage.class, vacancyByAdmin.getId())
                        .checkNameVacancy(vacancyByAdmin.getName()));
    }

    @Test
    @AllureId("1041")
    @DisplayName("ТК2. Просмотр. Доступ \"Нет\"")
    public void accessToViewNonVacancy() {
        step("Подготовка ТД", () -> {
            EditRoleRequestModel recruiter = EditRoleRequestModel.builder()
                    .record(roleId)
                    .returnRecord(roleId)
                    .hrpacVacancyDetail(CommonRolePermission.NOT.getValue())
                    .build();
            new Role(admin).editRole(roleId, recruiter);
        });
        openPage(user, VacancyViewPage.class, vacancy.getId());
        new Alert().checkStatus(false).checkText(errorText);
        openPage(VacancyViewPage.class, vacancyByAdmin.getId());
        new Alert().checkStatus(false).checkText(errorText);
    }

    @Test
    @AllureId("1042")
    @DisplayName("ТК3. Просмотр. Доступ \"Создано\"")
    public void accessToViewCreatedVacancy() {
        step("Подготовка ТД", () -> {
            EditRoleRequestModel recruiter = EditRoleRequestModel.builder()
                    .record(roleId)
                    .returnRecord(roleId)
                    .hrpacVacancyDetail(ParticipantVacancyPermission.CREATED_BY_NAME.getValue())
                    .build();
            new Role(admin).editRole(roleId, recruiter);
        });
        step("Проверить просмотр вакансии, где пользователь указан как создатель", () ->
                openPage(user, VacancyViewPage.class, vacancy.getId())
                        .checkNameVacancy(vacancy.getName()));
        step("Проверить просмотр вакансии, где пользователь НЕ указан как создатель", () -> {
            openPage(VacancyViewPage.class, vacancyByAdmin.getId());
            new Alert().checkStatus(false).checkText(errorText);
        });
    }

    @Ui
    @Nested
    @Epic("Ролевая модель")
    @Feature("Права для вакансий")
    @DisplayName("Просмотр вакансии")
    class UserIsRecruiter {

        @BeforeEach
        public void createTD() {
            addRecruiterVacancy = vacancyManager.createVacancy();
            vacancyManager.addAdditionalRecruiters(addRecruiterVacancy.getId(), user.getId());
        }

        @AfterEach
        public void cleanUp() {
            vacancyManager.deleteVacancy(addRecruiterVacancy);
        }

        @Test
        @AllureId("1043")
        @DisplayName("ТК4. Просмотр. Доступ \"Рекрутер\" и \"Дополнительные рекрутеры\"")
        public void accessToViewVacancyWhereUserIsRecruiter() {
            step("Подготовка ТД", () -> {
                EditRoleRequestModel recruiter = EditRoleRequestModel.builder()
                        .record(roleId)
                        .returnRecord(roleId)
                        .hrpacVacancyDetail(ParticipantVacancyPermission.ASSIGNED_USER_NAME.getValue())
                        .build();
                new Role(admin).editRole(roleId, recruiter, "custom_role[HRPAC_VACANCY][detail][]", ParticipantVacancyPermission.ADDITIONAL_ASSIGNED_IDS.getValue());
            });
            step("Проверить просмотр вакансии, где пользователь указан как рекрутер", () ->
                    openPage(user, VacancyViewPage.class, vacancy.getId())
                            .checkNameVacancy(vacancy.getName()));
            step("Проверить просмотр вакансии, где пользователь указан как доп. рекрутер", () ->
                    openPage(VacancyViewPage.class, addRecruiterVacancy.getId())
                            .checkNameVacancy(addRecruiterVacancy.getName()));
            step("Проверить просмотр вакансии, где пользователь не указан ни как рекрутер, ни как доп. рекрутер", () -> {
                openPage(VacancyViewPage.class, vacancyByAdmin.getId());
                new Alert().checkStatus(false).checkText(errorText);
            });
        }
    }
}
