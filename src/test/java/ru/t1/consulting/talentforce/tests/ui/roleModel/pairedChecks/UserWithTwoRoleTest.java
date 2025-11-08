package ru.t1.consulting.talentforce.tests.ui.roleModel.pairedChecks;

import io.qameta.allure.*;
import org.junit.jupiter.api.*;
import ru.t1.consulting.talentforce.api.schema.role.request.EditRoleRequestModel;
import ru.t1.consulting.talentforce.api.schema.rolesPermissions.ApplyForCandidatePermissions;
import ru.t1.consulting.talentforce.api.schema.rolesPermissions.CommonRolePermission;
import ru.t1.consulting.talentforce.api.schema.rolesPermissions.GlobalRolePermissions;
import ru.t1.consulting.talentforce.api.schema.rolesPermissions.ParticipantVacancyPermission;
import ru.t1.consulting.talentforce.api.service.administration.Role;
import ru.t1.consulting.talentforce.api.service.candidate.CandidateVacancyApi;
import ru.t1.consulting.talentforce.db.model.CandidateModel;
import ru.t1.consulting.talentforce.db.model.UserModel;
import ru.t1.consulting.talentforce.db.model.VacancyModel;
import ru.t1.consulting.talentforce.pages.HomePage;
import ru.t1.consulting.talentforce.pages.administrationPanel.Administration.RolePages.RoleDetailViewPage;
import ru.t1.consulting.talentforce.pages.candidates.CandidatePage;
import ru.t1.consulting.talentforce.pages.candidates.CandidateViewPage;
import ru.t1.consulting.talentforce.pages.elements.Alert;
import ru.t1.consulting.talentforce.pages.elements.table.CandidateTable;
import ru.t1.consulting.talentforce.pages.elements.tabs.MainNavigationSidebar;
import ru.t1.consulting.talentforce.pages.vacancies.VacancyPage;
import ru.t1.consulting.talentforce.pages.vacancies.VacancyViewPage;
import ru.t1.consulting.talentforce.tests.BaseTest;
import ru.t1.consulting.talentforce.utils.annotation.Ui;

import java.util.List;

import static io.qameta.allure.Allure.step;
import static ru.t1.consulting.talentforce.pages.administrationPanel.Administration.RolePages.RoleDetailViewPage.CustomSettingsActions.ACCESS;
import static ru.t1.consulting.talentforce.steps.LoginSteps.openPage;

@Ui
@Owner("atsurupa")
@Epic("Ролевая модель")
@Feature("Парные проверки")
@DisplayName("Пользователь с двумя и более ролями")
public class UserWithTwoRoleTest extends BaseTest {

    private UserModel user;
    private UserModel admin;
    private String roleId1;
    private String roleId2;
    private CandidateModel candidate;

    @BeforeEach
    public void createTD() {
        user = userManager.createUser();
        admin = userManager.createAdmin();
        roleId1 = userManager.createRole("role 1");
        roleId2 = userManager.createRole("role 2");
        candidate = candidateManager.createCandidate();
        userManager.setRole(user, roleId1);
        userManager.addAnotherRole(user, roleId2);
        new Role(admin).commonRole(roleId1);
        new Role(admin).commonRole(roleId2);
    }

    @AfterEach
    public void deleteTD() {
        userManager.deleteRole(roleId1);
        userManager.deleteRole(roleId2);
        userManager.deleteUser(user);
        userManager.deleteUser(admin);
        candidateManager.deleteCandidate(candidate);
    }

    @Ui
    @Nested
    @Epic("Ролевая модель")
    @Feature("Парные проверки")
    @DisplayName("Пользователь с двумя и более ролями")
    @Story("Список кандидатов")
    class CandidateListTest {
        private VacancyModel vacancy;
        private CandidateModel candidateUser;
        private String roleId3;

        @BeforeEach
        public void createTD() {
            vacancy = vacancyManager.createVacancy(user);
            candidate = candidateManager.createCandidate();
            candidateUser = candidateManager.createCandidate(user);
            new CandidateVacancyApi(user).addCandidateToVacancy(candidate.getId(), vacancy.getId());
            new CandidateVacancyApi(user).addCandidateToVacancy(candidateUser.getId(), vacancy.getId());
            roleId3 = userManager.createRole("role 3");
        }

        @AfterEach
        public void deleteTD() {
            candidateManager.deleteCandidate(candidateUser);
            vacancyManager.deleteVacancy(vacancy);
            userManager.deleteRole(roleId3);
        }

        @Test
        @AllureId("1122")
        @DisplayName("ТК. Проверка доступа для пользователя с двумя ролями")
        @Disabled("Логика работы ролевой модели изменена")
        public void generalAccess() {
            openPage(user, CandidatePage.class)
                    .checkNoAccess();
            openPage(CandidateViewPage.class, candidate.getId())
                    .checkNoAccess();
            new Alert().checkText("У Вас нет доступа к данной странице. Свяжитесь с вашим системным администратором для получения соответствующих прав.");
        }

        @Test
        @AllureId("53660")
        @DisplayName("Доступ к списку кандидатов с 2 ролями \"Все\" и \"Нет\\Не установлено\"")
        public void allNoAccess() {
            step("Подготовка роли", () -> {
                EditRoleRequestModel firstCustomRole = EditRoleRequestModel.builder()
                        .record(roleId1)
                        .returnRecord(roleId1)
                        .hrpacCandidatesList(CommonRolePermission.ALL.getValue())
                        .build();
                new Role(admin).editRole(firstCustomRole);
                EditRoleRequestModel secondCustomRole = EditRoleRequestModel.builder()
                        .record(roleId2)
                        .returnRecord(roleId2)
                        .hrpacCandidatesList(CommonRolePermission.NOT.getValue())
                        .build();
                new Role(admin).editRole(secondCustomRole);
            });
            openPage(user, CandidatePage.class)
                    .checkHeader()
                    .checkCandidateTable(true);
        }

        @Test
        @AllureId("53662")
        @DisplayName("Доступ к списку кандидатов с 2 ролями \"Создатель\" и \"Нет\\Не установлено\"")
        public void creatorNoAccess() {
            step("Подготовка роли", () -> {
                EditRoleRequestModel firstCustomRole = EditRoleRequestModel.builder()
                        .record(roleId1)
                        .returnRecord(roleId1)
                        .hrpacCandidatesList(CommonRolePermission.CREATOR.getValue())
                        .build();
                new Role(admin).editRole(firstCustomRole);
                EditRoleRequestModel secondCustomRole = EditRoleRequestModel.builder()
                        .record(roleId2)
                        .returnRecord(roleId2)
                        .hrpacCandidatesList(CommonRolePermission.NOT.getValue())
                        .build();
                new Role(admin).editRole(secondCustomRole);
            });
            openPage(user, CandidatePage.class)
                    .checkHeader()
                    .getCandidateTable()
                    .checkListValues(CandidateTable.CandidateTableColumns.FULL_NAME, List.of(candidateUser.getName()));
        }

        @Test
        @AllureId("53663")
        @DisplayName("Доступ к списку кандидатов с 2 ролями \"Создатель\" и \"Нет\\Не установлено + указан в поле вакансии\"")
        public void creatorRecruiterNoAccess() {
            step("Подготовка роли", () -> {
                EditRoleRequestModel firstCustomRole = EditRoleRequestModel.builder()
                        .record(roleId1)
                        .returnRecord(roleId1)
                        .hrpacCandidatesList(CommonRolePermission.CREATOR.getValue())
                        .build();
                new Role(admin).editRole(firstCustomRole);
                EditRoleRequestModel secondCustomRole = EditRoleRequestModel.builder()
                        .record(roleId2)
                        .returnRecord(roleId2)
                        .hrpacCandidatesList(CommonRolePermission.NOT.getValue())
                        .build();
                new Role(admin).editRole(roleId2, secondCustomRole, "custom_role[HRPAC_CANDIDATES][list][]", ParticipantVacancyPermission.ASSIGNED_USER_NAME.getValue());
            });
            openPage(user, CandidatePage.class)
                    .checkHeader()
                    .getCandidateTable()
                    .checkListValues(CandidateTable.CandidateTableColumns.FULL_NAME, List.of(candidateUser.getName(), candidate.getName()));
        }

        @Test
        @AllureId("53664")
        @DisplayName("Доступ к списку кандидатов с 3 ролями \"Все\", \"Нет\\Не установлено\" и \"Создатель\"")
        public void allCreatorNoAccess() {
            step("Подготовка роли", () -> {
                EditRoleRequestModel firstCustomRole = EditRoleRequestModel.builder()
                        .record(roleId1)
                        .returnRecord(roleId1)
                        .hrpacCandidatesList(CommonRolePermission.CREATOR.getValue())
                        .build();
                new Role(admin).editRole(firstCustomRole);
                EditRoleRequestModel secondCustomRole = EditRoleRequestModel.builder()
                        .record(roleId2)
                        .returnRecord(roleId2)
                        .hrpacCandidatesList(CommonRolePermission.NOT.getValue())
                        .build();
                new Role(admin).editRole(secondCustomRole);
                EditRoleRequestModel thirdCustomRole = EditRoleRequestModel.builder()
                        .record(roleId3)
                        .returnRecord(roleId3)
                        .hrpacCandidatesList(CommonRolePermission.CREATOR.getValue())
                        .build();
                new Role(admin).editRole(thirdCustomRole);
            });
            openPage(user, CandidatePage.class)
                    .checkHeader()
                    .getCandidateTable()
                    .checkListValues(CandidateTable.CandidateTableColumns.FULL_NAME, List.of(candidateUser.getName()));
        }

        @Test
        @AllureId("53669")
        @DisplayName("Доступ к списку кандидатов с 2 ролями \"Все\" и \"Создатель\"")
        public void allCreatorAccess() {
            step("Подготовка роли", () -> {
                EditRoleRequestModel firstCustomRole = EditRoleRequestModel.builder()
                        .record(roleId1)
                        .returnRecord(roleId1)
                        .hrpacCandidatesList(CommonRolePermission.ALL.getValue())
                        .build();
                new Role(admin).editRole(firstCustomRole);
                EditRoleRequestModel secondCustomRole = EditRoleRequestModel.builder()
                        .record(roleId2)
                        .returnRecord(roleId2)
                        .hrpacCandidatesList(CommonRolePermission.CREATOR.getValue())
                        .build();
                new Role(admin).editRole(roleId2, secondCustomRole);
            });
            openPage(user, CandidatePage.class)
                    .checkHeader()
                    .checkCandidateTable(true);
        }
    }

    @Ui
    @Nested
    @Epic("Ролевая модель")
    @Feature("Парные проверки")
    @DisplayName("Пользователь с двумя и более ролями")
    @Story("Список вакансий")
    class VacancyListTest {

        @Test
        @AllureId("53682")
        @DisplayName("Доступ к списку вакансий с 2 ролями \"Создано\" и \"Нет\\Не установлено + указан в поле вакансии\"")
        public void allCreatorRecruiterAccess() {
            step("Подготовка роли", () -> {
                EditRoleRequestModel firstCustomRole = EditRoleRequestModel.builder()
                        .record(roleId1)
                        .returnRecord(roleId1)
                        .hrpacVacancyList(CommonRolePermission.ALL.getValue())
                        .build();
                new Role(admin).editRole(firstCustomRole);
                EditRoleRequestModel secondCustomRole = EditRoleRequestModel.builder()
                        .record(roleId2)
                        .returnRecord(roleId2)
                        .hrpacVacancyList(CommonRolePermission.CREATOR.getValue())
                        .build();
                new Role(admin).editRole(roleId2, secondCustomRole, "custom_role[HRPAC_VACANCY][list][]", ParticipantVacancyPermission.ASSIGNED_USER_NAME.getValue());
            });
            openPage(user, VacancyPage.class)
                    .checkHeader()
                    .checkVacancyTable(true);
        }

        @Test
        @AllureId("53683")
        @DisplayName("Доступ к списку вакансий с 2 ролями \"Все\" и \"Создано\"")
        public void allCreatorAccess() {
            step("Подготовка роли", () -> {
                EditRoleRequestModel firstCustomRole = EditRoleRequestModel.builder()
                        .record(roleId1)
                        .returnRecord(roleId1)
                        .hrpacVacancyList(CommonRolePermission.ALL.getValue())
                        .build();
                new Role(admin).editRole(firstCustomRole);
                EditRoleRequestModel secondCustomRole = EditRoleRequestModel.builder()
                        .record(roleId2)
                        .returnRecord(roleId2)
                        .hrpacVacancyList(CommonRolePermission.CREATOR.getValue())
                        .build();
                new Role(admin).editRole(secondCustomRole);
            });
            openPage(user, VacancyPage.class)
                    .checkHeader()
                    .checkVacancyTable(true);
        }

        @Test
        @AllureId("53684")
        @DisplayName("Доступ к списку вакансий с 2 ролями \"Все\" и \"Нет\\Не установлено\"")
        public void allNoAccess() {
            step("Подготовка роли", () -> {
                EditRoleRequestModel firstCustomRole = EditRoleRequestModel.builder()
                        .record(roleId1)
                        .returnRecord(roleId1)
                        .hrpacVacancyList(CommonRolePermission.ALL.getValue())
                        .build();
                new Role(admin).editRole(firstCustomRole);
                EditRoleRequestModel secondCustomRole = EditRoleRequestModel.builder()
                        .record(roleId2)
                        .returnRecord(roleId2)
                        .hrpacVacancyList(CommonRolePermission.NOT.getValue())
                        .build();
                new Role(admin).editRole(secondCustomRole);
            });
            openPage(user, VacancyPage.class)
                    .checkHeader()
                    .checkVacancyTable(true);
        }
    }

    @Ui
    @Nested
    @Epic("Ролевая модель")
    @Feature("Парные проверки")
    @DisplayName("Пользователь с двумя и более ролями")
    @Story("Боковое меню")
    class SideMenuTest {

        @Test
        @AllureId("53686")
        @DisplayName("Проверка отображения иконки \"Панель администратора\" при частичном доступе")
        public void adminPanelAccess() {
            step("Подготовка роли", () -> {
                EditRoleRequestModel firstCustomRole = EditRoleRequestModel.builder()
                        .record(roleId1)
                        .returnRecord(roleId1)
                        .accessToAdministration(CommonRolePermission.INSTALL.getValue())
                        .build();
                new Role(admin).editRole(firstCustomRole);
                EditRoleRequestModel secondCustomRole = EditRoleRequestModel.builder()
                        .record(roleId2)
                        .returnRecord(roleId2)
                        .accessToAdministration(CommonRolePermission.NOT.getValue())
                        .build();
                new Role(admin).editRole(secondCustomRole);
            });
            openPage(user, HomePage.class)
                    .openNavigationSidebar()
                    .checkModuleVisible(MainNavigationSidebar.MainModule.ADMINISTRATOR_PANEL, true);
        }

        @Test
        @AllureId("53687")
        @DisplayName("Проверка отображения иконки \"Проверка кандидатов\" при частичном доступе")
        public void candidateVarificationAccess() {
            step("Подготовка роли", () -> {
                openPage(admin, RoleDetailViewPage.class, roleId1)
                        .selectValue("Проверка кандидатов", ACCESS, "Доступен")
                        .save();
                openPage(RoleDetailViewPage.class, roleId2)
                        .selectValue("Проверка кандидатов", ACCESS, "Заблокирован")
                        .save()
                        .logOut();
            });
            openPage(user, HomePage.class)
                    .openNavigationSidebar()
                    .checkModuleVisible(MainNavigationSidebar.MainModule.CANDIDATES_VERIFICATION, true);
        }

        @Test
        @AllureId("53688")
        @DisplayName("Проверка отображения иконки \"Согласование\" при частичном доступе")
        public void coordinationAccess() {
            step("Подготовка роли", () -> {
                EditRoleRequestModel firstCustomRole = EditRoleRequestModel.builder()
                        .record(roleId1)
                        .returnRecord(roleId1)
                        .hrpacCoordinationPermission(GlobalRolePermissions.AVAILABLE.getValue())
                        .build();
                new Role(admin).editRole(firstCustomRole);
                EditRoleRequestModel secondCustomRole = EditRoleRequestModel.builder()
                        .record(roleId2)
                        .returnRecord(roleId2)
                        .hrpacCoordinationPermission(GlobalRolePermissions.BLOCKED.getValue())
                        .build();
                new Role(admin).editRole(secondCustomRole);
            });
            openPage(user, HomePage.class)
                    .openNavigationSidebar()
                    .checkModuleVisible(MainNavigationSidebar.MainModule.COORDINATIONS, true);
        }

        @Test
        @AllureId("53689")
        @DisplayName("Проверка отображения иконки \"Заявки\" при частичном доступе")
        public void requestsAccess() {
            step("Подготовка роли", () -> {
                EditRoleRequestModel firstCustomRole = EditRoleRequestModel.builder()
                        .record(roleId1)
                        .returnRecord(roleId1)
                        .hrpacCoordinationRequestsPermission(GlobalRolePermissions.AVAILABLE.getValue())
                        .build();
                new Role(admin).editRole(firstCustomRole);
                EditRoleRequestModel secondCustomRole = EditRoleRequestModel.builder()
                        .record(roleId2)
                        .returnRecord(roleId2)
                        .hrpacCoordinationRequestsPermission(GlobalRolePermissions.BLOCKED.getValue())
                        .build();
                new Role(admin).editRole(secondCustomRole);
            });
            openPage(user, HomePage.class)
                    .openNavigationSidebar()
                    .checkModuleVisible(MainNavigationSidebar.MainModule.REQUESTS, true);
        }

        @Test
        @AllureId("53690")
        @DisplayName("Проверка отображения иконки \"Вакансии\" при частичном доступе")
        public void vacanciesAccess() {
            step("Подготовка роли", () -> {
                EditRoleRequestModel firstCustomRole = EditRoleRequestModel.builder()
                        .record(roleId1)
                        .returnRecord(roleId1)
                        .hrpacVacancyPermission(GlobalRolePermissions.AVAILABLE.getValue())
                        .build();
                new Role(admin).editRole(firstCustomRole);
                EditRoleRequestModel secondCustomRole = EditRoleRequestModel.builder()
                        .record(roleId2)
                        .returnRecord(roleId2)
                        .hrpacVacancyPermission(GlobalRolePermissions.BLOCKED.getValue())
                        .build();
                new Role(admin).editRole(secondCustomRole);
            });
            openPage(user, HomePage.class)
                    .openNavigationSidebar()
                    .checkModuleVisible(MainNavigationSidebar.MainModule.VACANCIES, true);
        }

        @Test
        @AllureId("53691")
        @DisplayName("Проверка отображения иконки \"Кандидаты\" при частичном доступе")
        public void candidatesAccess() {
            step("Подготовка роли", () -> {
                EditRoleRequestModel firstCustomRole = EditRoleRequestModel.builder()
                        .record(roleId1)
                        .returnRecord(roleId1)
                        .hrpacCandidatesPermission(GlobalRolePermissions.AVAILABLE.getValue())
                        .build();
                new Role(admin).editRole(firstCustomRole);
                EditRoleRequestModel secondCustomRole = EditRoleRequestModel.builder()
                        .record(roleId2)
                        .returnRecord(roleId2)
                        .hrpacCandidatesPermission(GlobalRolePermissions.BLOCKED.getValue())
                        .build();
                new Role(admin).editRole(secondCustomRole);
            });
            openPage(user, HomePage.class)
                    .openNavigationSidebar()
                    .checkModuleVisible(MainNavigationSidebar.MainModule.CANDIDATES, true);
        }

        @Test
        @AllureId("53692")
        @DisplayName("Проверка отображения иконки \"Календарь\" при частичном доступе")
        public void calendarAccess() {
            step("Подготовка роли", () -> {
                EditRoleRequestModel firstCustomRole = EditRoleRequestModel.builder()
                        .record(roleId1)
                        .returnRecord(roleId1)
                        .hrpacCalendarPermission(GlobalRolePermissions.AVAILABLE.getValue())
                        .build();
                new Role(admin).editRole(firstCustomRole);
                EditRoleRequestModel secondCustomRole = EditRoleRequestModel.builder()
                        .record(roleId2)
                        .returnRecord(roleId2)
                        .hrpacCalendarPermission(GlobalRolePermissions.BLOCKED.getValue())
                        .build();
                new Role(admin).editRole(secondCustomRole);
            });
            openPage(user, HomePage.class)
                    .openNavigationSidebar()
                    .checkModuleVisible(MainNavigationSidebar.MainModule.CALENDAR, true);
        }
    }

    @Ui
    @Nested
    @Epic("Ролевая модель")
    @Feature("Парные проверки")
    @DisplayName("Пользователь с двумя и более ролями")
    @Story("Карточка вакансии")
    class VacancyCardTest {

        private VacancyModel vacancy;

        @BeforeEach
        public void createTD() {
            vacancy = vacancyManager.createVacancy(user);
        }

        @AfterEach
        public void deleteTD() {
            vacancyManager.deleteVacancy(vacancy);
        }

        @Test
        @AllureId("53693")
        @DisplayName("Отображение таба Публикатора")
        public void publicationTabAccess() {
            step("Подготовка роли", () -> {
                EditRoleRequestModel firstCustomRole = EditRoleRequestModel.builder()
                        .record(roleId1)
                        .returnRecord(roleId1)
                        .hrpacVacancyPublish(CommonRolePermission.INSTALL.getValue())
                        .build();
                new Role(admin).editRole(firstCustomRole);
                EditRoleRequestModel secondCustomRole = EditRoleRequestModel.builder()
                        .record(roleId2)
                        .returnRecord(roleId2)
                        .hrpacVacancyPublish(CommonRolePermission.NOT.getValue())
                        .build();
                new Role(admin).editRole(secondCustomRole);
            });
            openPage(user, VacancyViewPage.class, vacancy.getId())
                    .checkTabVisible("Публикатор", true);
        }
    }

    @Ui
    @Nested
    @Epic("Ролевая модель")
    @Feature("Парные проверки")
    @DisplayName("Пользователь с двумя и более ролями")
    @Story("Карточка кандидата")
    class CandidateCardTest {

        private VacancyModel vacancy;

        @BeforeEach
        public void createTD() {
            vacancy = vacancyManager.createVacancy(user);
        }

        @AfterEach
        public void deleteTD() {
            vacancyManager.deleteVacancy(vacancy);
        }

        @Test
        @AllureId("53685")
        @DisplayName("Проверка доступа к табу \"Комментарии\" при частичном доступе")
        public void commentTabAccess() {
            step("Подготовка роли", () -> {
                openPage(admin, RoleDetailViewPage.class, roleId1)
                        .selectValue("Комментарии", ACCESS, "Доступен")
                        .save();
                openPage(RoleDetailViewPage.class, roleId2)
                        .selectValue("Комментарии", ACCESS, "Заблокирован")
                        .save()
                        .logOut();
            });
            openPage(user, CandidateViewPage.class, candidate.getId())
                    .checkSubPanelTabs("Комментарии", true);
        }

        @Test
        @AllureId("53694")
        @DisplayName("Проверка отображения кнопки \"Прикрепить к вакансии\" при частичном доступе")
        public void attachButtonAccess() {
            step("Подготовка роли", () -> {
                new  CandidateVacancyApi(user).addCandidateToVacancy(candidate.getId(), vacancy.getId());
                EditRoleRequestModel firstCustomRole = EditRoleRequestModel.builder()
                        .record(roleId1)
                        .returnRecord(roleId1)
                        .hrpacCandidatesPermission(GlobalRolePermissions.AVAILABLE.getValue())
                        .hrpacCandidatesCreate(CommonRolePermission.INSTALL.getValue())
                        .hrpacCandidatesApplyFor(ApplyForCandidatePermissions.ALL.getValue())
                        .build();
                new Role(admin).editRole(firstCustomRole);
                EditRoleRequestModel secondCustomRole = EditRoleRequestModel.builder()
                        .record(roleId2)
                        .returnRecord(roleId2)
                        .hrpacCandidatesPermission(GlobalRolePermissions.AVAILABLE.getValue())
                        .hrpacCandidatesCreate(CommonRolePermission.INSTALL.getValue())
                        .hrpacCandidatesApplyFor("")
                        .build();
                new Role(admin).editRole(roleId2, secondCustomRole, "custom_role[HRPAC_CANDIDATES][apply_for][]", ParticipantVacancyPermission.ASSIGNED_USER_NAME.getValue());
            });
            openPage(user, CandidateViewPage.class, candidate.getId())
                    .checkButtonVisibility("Прикрепить к вакансии", true)
                    .clickOnButtonTakeOn()
                    .checkBreadCrumbs("Кандидаты", candidate.getName(), "Прикрепление к вакансии");
        }
    }
}
