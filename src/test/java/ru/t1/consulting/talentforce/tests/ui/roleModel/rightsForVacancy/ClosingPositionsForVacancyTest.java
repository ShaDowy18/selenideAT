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
@TmsLink("HRCRM-9394")
@Priority(PriorityLevel.HIGH)
@Epic("Ролевая модель")
@Feature("Права для вакансий")
@DisplayName("Закрыть позиции")
public class ClosingPositionsForVacancyTest extends BaseTest {

    private UserModel user;
    private String roleId;
    private UserModel admin;
    private VacancyModel vacancy;
    private VacancyModel vacancyByAdmin;
    private VacancyModel addRecruiterVacancy;

    @BeforeEach
    public void createTD() {
        admin = userManager.createAdmin();
        roleId = userManager.createRole("Access to closing positions");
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
    @AllureId("1049")
    @DisplayName("ТК1. Отмена позиций. Доступ Все")
    public void accessToClosingPositionsForAllVacancy() {
        step("Проверить отмену позиций, где пользователь указан как рекрутер", () ->
                openPage(user, VacancyViewPage.class, vacancy.getId())
                        .selectAction(VacancyViewPage.AdditionalAction.CANCEL_POSITION, EditPositionModalWindow.class)
                        .checkVisible(true));
        step("Проверить отмену позиций, где пользователь указан не как рекрутер, создатель и пр.", () ->
                openPage(VacancyViewPage.class, vacancyByAdmin.getId())
                        .selectAction(VacancyViewPage.AdditionalAction.CANCEL_POSITION, EditPositionModalWindow.class)
                        .checkVisible(true));
    }

    @Test
    @AllureId("1050")
    @DisplayName("ТК2. Отмена позиций. Доступ \"Нет\"")
    public void accessToClosingPositionsForNonVacancy() {
        step("Подготовка ТД", () -> {
            EditRoleRequestModel recruiter = EditRoleRequestModel.builder()
                    .record(roleId)
                    .returnRecord(roleId)
                    .hrpacVacancyCancelPositions(CommonRolePermission.NOT.getValue())
                    .build();
            new Role(admin).editRole(roleId, recruiter);
        });
        step("Проверить отсутствие доступа к отмене позиций, где пользователь указан как рекрутер", () ->
                openPage(user, VacancyViewPage.class, vacancy.getId())
                        .clickButton(ADDITIONAL_ACTION_BUTTON, VacancyViewPage.class)
                        .checkActionVisible(OPEN_POSITION, true)
                        .checkActionVisible(CANCEL_POSITION, false));
        step("Проверить отсутствие доступа к отмене позиций, где пользователь не указан как рекрутер, создатель и пр.", () ->
                openPage(VacancyViewPage.class, vacancyByAdmin.getId())
                        .clickButton(ADDITIONAL_ACTION_BUTTON, VacancyViewPage.class)
                        .checkActionVisible(OPEN_POSITION, true)
                        .checkActionVisible(CANCEL_POSITION, false));
    }

    @Test
    @AllureId("1051")
    @DisplayName("ТК3. Отмена позиций. Доступ \"Создано\"")
    public void accessToClosingPositionsForCreatedVacancy() {
        step("Подготовка ТД", () -> {
            EditRoleRequestModel recruiter = EditRoleRequestModel.builder()
                    .record(roleId)
                    .returnRecord(roleId)
                    .hrpacVacancyCancelPositions(ParticipantVacancyPermission.CREATED_BY_NAME.getValue())
                    .build();
            new Role(admin).editRole(roleId, recruiter);
        });
        step("Проверить отмену позиций вакансии, где пользователь указан как создатель", () ->
                openPage(user, VacancyViewPage.class, vacancy.getId())
                        .selectAction(VacancyViewPage.AdditionalAction.CANCEL_POSITION, EditPositionModalWindow.class)
                        .checkVisible(true));
        step("Проверить отмену позиций вакансии, где пользователь НЕ указан как создатель", () ->
                openPage(VacancyViewPage.class, vacancyByAdmin.getId())
                        .clickButton(ADDITIONAL_ACTION_BUTTON, VacancyViewPage.class)
                        .checkActionVisible(OPEN_POSITION, true)
                        .checkActionVisible(CANCEL_POSITION, false));
    }

    @Ui
    @Nested
    @Epic("Ролевая модель")
    @Feature("Права для вакансий")
    @DisplayName("Закрыть позиции")
    class UserIsRecruiter {

        @BeforeEach
        public void createTD() {
            addRecruiterVacancy = vacancyManager.createVacancy(OPEN, 1);
            vacancyManager.addAdditionalRecruiters(addRecruiterVacancy.getId(), user.getId());
        }

        @AfterEach
        public void cleanUp() {
            vacancyManager.deleteVacancy(addRecruiterVacancy);
        }

        @Test
        @AllureId("1052")
        @DisplayName("ТК4. Отмена позиций. Доступ \"Рекрутер\" и \"Дополнительные рекрутеры\"")
        public void accessToClosingPositionsForVacancyWhereUserIsRecruiter() {
            step("Подготовка ТД", () -> {
                EditRoleRequestModel recruiter = EditRoleRequestModel.builder()
                        .record(roleId)
                        .returnRecord(roleId)
                        .hrpacVacancyCancelPositions(ParticipantVacancyPermission.ASSIGNED_USER_NAME.getValue())
                        .build();
                new Role(admin).editRole(roleId, recruiter, "custom_role[HRPAC_VACANCY][cancel_positions][]", ParticipantVacancyPermission.ADDITIONAL_ASSIGNED_IDS.getValue());
            });
            step("Проверить отмену позиций вакансии, где пользователь указан как рекрутер", () ->
                    openPage(user, VacancyViewPage.class, vacancy.getId())
                            .selectAction(VacancyViewPage.AdditionalAction.CANCEL_POSITION, EditPositionModalWindow.class)
                            .checkVisible(true));
            step("Проверить отмену позиций вакансии, где пользователь указан как доп. рекрутер", () ->
                    openPage(VacancyViewPage.class, addRecruiterVacancy.getId())
                            .selectAction(VacancyViewPage.AdditionalAction.CANCEL_POSITION, EditPositionModalWindow.class)
                            .checkVisible(true));
            step("Проверить отмену позиций вакансии, где пользователь не указан ни как рекрутер, ни как доп. рекрутер", () ->
                    openPage(VacancyViewPage.class, vacancyByAdmin.getId())
                            .clickButton(ADDITIONAL_ACTION_BUTTON, VacancyViewPage.class)
                            .checkActionVisible(OPEN_POSITION, true)
                            .checkActionVisible(CANCEL_POSITION, false));
        }
    }
}
