package ru.t1.consulting.talentforce.tests.ui.roleModel.rightsForVacancy;

import io.qameta.allure.*;
import org.junit.jupiter.api.*;
import ru.t1.consulting.talentforce.api.schema.role.request.EditRoleRequestModel;
import ru.t1.consulting.talentforce.api.schema.rolesPermissions.CommonRolePermission;
import ru.t1.consulting.talentforce.api.schema.rolesPermissions.ParticipantVacancyPermission;
import ru.t1.consulting.talentforce.api.service.administration.Role;
import ru.t1.consulting.talentforce.db.model.UserModel;
import ru.t1.consulting.talentforce.db.model.VacancyModel;
import ru.t1.consulting.talentforce.pages.elements.modalwindows.vacancy.EditPositionModalWindow;
import ru.t1.consulting.talentforce.pages.vacancies.VacancyViewPage;
import ru.t1.consulting.talentforce.tests.BaseTest;
import ru.t1.consulting.talentforce.utils.annotation.Priority;
import ru.t1.consulting.talentforce.utils.annotation.PriorityLevel;
import ru.t1.consulting.talentforce.utils.annotation.Ui;

import static io.qameta.allure.Allure.step;
import static ru.t1.consulting.talentforce.pages.vacancies.VacancyViewPage.AdditionalAction.CANCEL_POSITION;
import static ru.t1.consulting.talentforce.pages.vacancies.VacancyViewPage.AdditionalAction.OPEN_POSITION;
import static ru.t1.consulting.talentforce.pages.vacancies.VacancyViewPage.VacancyButton.ADDITIONAL_ACTION_BUTTON;
import static ru.t1.consulting.talentforce.steps.LoginSteps.openPage;
import static ru.t1.consulting.talentforce.testdata.entitiesManager.VacancyManager.VacancyStatus.OPEN;

@Ui
@Owner("atsurupa")
@TmsLink("HRCRM-9417")
@Priority(PriorityLevel.HIGH)
@Epic("Ролевая модель")
@Feature("Права для вакансий")
@DisplayName("Открыть позиции")
public class OpeningPositionsForVacancyTest extends BaseTest {

    private UserModel user;
    private String roleId;
    private UserModel admin;
    private VacancyModel vacancy;
    private VacancyModel vacancyByAdmin;
    private VacancyModel addRecruiterVacancy;

    @BeforeEach
    public void createTD() {
        admin = userManager.createAdmin();
        roleId = userManager.createRole("Access to open positions");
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
    @AllureId("1045")
    @DisplayName("ТК1. Открытие позиций. Доступ Все")
    public void accessToOpeningPositionsForAllVacancy() {
        step("Проверить открытие позиций, где пользователь указан как рекрутер", () ->
                openPage(user, VacancyViewPage.class, vacancy.getId())
                        .selectAction(OPEN_POSITION, EditPositionModalWindow.class)
                        .checkVisible(true));
        step("Проверить открытие позиций, где пользователь указан не как рекрутер, создатель и пр.", () ->
                openPage(VacancyViewPage.class, vacancyByAdmin.getId())
                        .selectAction(OPEN_POSITION, EditPositionModalWindow.class)
                        .checkVisible(true));
    }

    @Test
    @AllureId("1046")
    @DisplayName("ТК2. Открытие позиций. Доступ \"Нет\"")
    public void accessToOpeningPositionsForNonVacancy() {
        step("Подготовка ТД", () -> {
            EditRoleRequestModel recruiter = EditRoleRequestModel.builder()
                    .record(roleId)
                    .returnRecord(roleId)
                    .hrpacVacancyOpenPositions(CommonRolePermission.NOT.getValue())
                    .build();
            new Role(admin).editRole(roleId, recruiter);
        });
        step("Проверить отсутствие доступа к открытие позиций, где пользователь указан как рекрутер", () ->
                openPage(user, VacancyViewPage.class, vacancy.getId())
                        .clickButton(ADDITIONAL_ACTION_BUTTON, VacancyViewPage.class)
                        .checkActionVisible(CANCEL_POSITION, true)
                        .checkActionVisible(OPEN_POSITION, false));
        step("Проверить отсутствие доступа к открытие позиций, где пользователь не указан как рекрутер, создатель и пр.", () ->
                openPage(VacancyViewPage.class, vacancyByAdmin.getId())
                        .clickButton(ADDITIONAL_ACTION_BUTTON, VacancyViewPage.class)
                        .checkActionVisible(CANCEL_POSITION, true)
                        .checkActionVisible(OPEN_POSITION, false));
    }

    @Test
    @AllureId("1047")
    @DisplayName("ТК3. Открытие позиций. Доступ \"Создано\"")
    public void accessToOpeningPositionsForCreatedVacancy() {
        step("Подготовка ТД", () -> {
            EditRoleRequestModel recruiter = EditRoleRequestModel.builder()
                    .record(roleId)
                    .returnRecord(roleId)
                    .hrpacVacancyOpenPositions(ParticipantVacancyPermission.CREATED_BY_NAME.getValue())
                    .build();
            new Role(admin).editRole(roleId, recruiter);
        });
        step("Проверить открытие позиций вакансии, где пользователь указан как создатель", () ->
                openPage(user, VacancyViewPage.class, vacancy.getId())
                        .selectAction(OPEN_POSITION, EditPositionModalWindow.class)
                        .checkVisible(true));
        step("Проверить открытие позиций вакансии, где пользователь НЕ указан как создатель", () ->
                openPage(VacancyViewPage.class, vacancyByAdmin.getId())
                        .clickButton(ADDITIONAL_ACTION_BUTTON, VacancyViewPage.class)
                        .checkActionVisible(CANCEL_POSITION, true)
                        .checkActionVisible(OPEN_POSITION, false));
    }

    @Ui
    @Nested
    @Epic("Ролевая модель")
    @Feature("Права для вакансий")
    @DisplayName("Открыть позиции")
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
        @AllureId("1048")
        @DisplayName("ТК4. Открытие позиций. Доступ \"Рекрутер\" и \"Дополнительные рекрутеры\"")
        public void accessToOpeningPositionsForVacancyWhereUserIsRecruiter() {
            step("Подготовка ТД", () -> {
                EditRoleRequestModel recruiter = EditRoleRequestModel.builder()
                        .record(roleId)
                        .returnRecord(roleId)
                        .hrpacVacancyOpenPositions(ParticipantVacancyPermission.ASSIGNED_USER_NAME.getValue())
                        .build();
                new Role(admin).editRole(roleId, recruiter, "custom_role[HRPAC_VACANCY][open_positions][]", ParticipantVacancyPermission.ADDITIONAL_ASSIGNED_IDS.getValue());
            });
            step("Проверить открытие позиций вакансии, где пользователь указан как рекрутер", () ->
                    openPage(user, VacancyViewPage.class, vacancy.getId())
                            .selectAction(OPEN_POSITION, EditPositionModalWindow.class)
                            .checkVisible(true));
            step("Проверить открытие позиций вакансии, где пользователь указан как доп. рекрутер", () ->
                    openPage(VacancyViewPage.class, addRecruiterVacancy.getId())
                            .selectAction(OPEN_POSITION, EditPositionModalWindow.class)
                            .checkVisible(true));
            step("Проверить открытие позиций вакансии, где пользователь не указан ни как рекрутер, ни как доп. рекрутер", () ->
                    openPage(VacancyViewPage.class, vacancyByAdmin.getId())
                            .clickButton(ADDITIONAL_ACTION_BUTTON, VacancyViewPage.class)
                            .checkActionVisible(CANCEL_POSITION, true)
                            .checkActionVisible(OPEN_POSITION, false));
        }
    }
}
