package ru.t1.consulting.talentforce.tests.ui.roleModel.rightsForVacancy;

import io.qameta.allure.*;
import org.junit.jupiter.api.*;
import ru.t1.consulting.talentforce.api.schema.role.request.EditRoleRequestModel;
import ru.t1.consulting.talentforce.api.schema.rolesPermissions.CommonRolePermission;
import ru.t1.consulting.talentforce.api.schema.rolesPermissions.ParticipantVacancyPermission;
import ru.t1.consulting.talentforce.api.service.administration.Recovery;
import ru.t1.consulting.talentforce.api.service.administration.Role;
import ru.t1.consulting.talentforce.db.model.CandidateModel;
import ru.t1.consulting.talentforce.db.model.UserModel;
import ru.t1.consulting.talentforce.db.model.VacancyModel;
import ru.t1.consulting.talentforce.pages.candidates.CandidateViewPage;
import ru.t1.consulting.talentforce.pages.elements.modalwindows.FilterModalWindow;
import ru.t1.consulting.talentforce.pages.vacancies.VacancyPage;
import ru.t1.consulting.talentforce.tests.BaseTest;
import ru.t1.consulting.talentforce.utils.annotation.Priority;
import ru.t1.consulting.talentforce.utils.annotation.PriorityLevel;
import ru.t1.consulting.talentforce.utils.annotation.Ui;

import java.util.ArrayList;
import java.util.List;

import static io.qameta.allure.Allure.step;
import static ru.t1.consulting.talentforce.pages.elements.modalwindows.SortingModalWindow.SortField.DATE_CREATED;
import static ru.t1.consulting.talentforce.pages.elements.modalwindows.SortingModalWindow.SortType.DESCENDING;
import static ru.t1.consulting.talentforce.pages.elements.table.Table.TableAlert.VACANCY_NOT_EXIST;
import static ru.t1.consulting.talentforce.pages.elements.table.VacancyTable.VacancyTableColumns.TITLE;
import static ru.t1.consulting.talentforce.steps.LoginSteps.openPage;

@Ui
@Owner("atsurupa")
@TmsLink("HRCRM-9454")
@Priority(PriorityLevel.MEDIUM)
@Epic("Ролевая модель")
@Feature("Права для вакансий")
@DisplayName("Список вакансий")
public class ViewVacancyListTest extends BaseTest {

    private UserModel user;
    private String roleId;
    private UserModel admin;
    private VacancyModel vacancy;
    private CandidateModel candidate;
    private VacancyModel addRecruiterVacancy;
    private List<String> listVacancies = new ArrayList<>();

    @BeforeEach
    @Step("Подготовка тестовых данных")
    public void setUp() {
        admin = userManager.createAdmin();
        roleId = userManager.createRole("Access to view vacancy list");
        user = userManager.createUser(roleId);
        vacancy = vacancyManager.createVacancy(user);
        candidate = candidateManager.createCandidate();
    }

    @AfterEach
    @Step("Удаление тестовых данных")
    public void cleanUp() {
        userManager.deleteRole(roleId);
        userManager.deleteUser(admin);
        userManager.deleteUser(user);
        candidateManager.deleteCandidate(candidate);
        vacancyManager.deleteVacancy(vacancy);
    }

    @Test
    @AllureId("1023")
    @DisplayName("ТК1. Список вакансий. Доступ \"Все\"")
    public void allAccessToViewVacancyList() {
        new Role(admin).editRole(roleId);
        new Recovery(admin).clearRedisCache();
        listVacancies = sql.getSQLVacancies().getListVacanciesBySort(DATE_CREATED, DESCENDING);
        openPage(user, VacancyPage.class)
                .checkHeader()
                .checkVacancyTable(true)
                .getVacancyTable()
                .checkListValues(TITLE, listVacancies);
    }

    @Test
    @AllureId("1025")
    @DisplayName("ТК2. Список вакансий. Доступ \"Нет\"")
    public void noAccessToViewVacancyList() {
        step("Подготовка ТД", () -> {
            EditRoleRequestModel recruiter = EditRoleRequestModel.builder()
                    .record(roleId)
                    .returnRecord(roleId)
                    .hrpacVacancyList(CommonRolePermission.NOT.getValue())
                    .build();
            new Role(admin).editRole(roleId, recruiter);
        });
        openPage(user, VacancyPage.class)
                .checkHeader()
                .checkVacancyTable(true)
                .getVacancyTable()
                .checkTableAlert(VACANCY_NOT_EXIST);
    }

    @Test
    @AllureId("1026")
    @DisplayName("ТК3. Список вакансий. Доступ \"Создано\"")
    public void createAccessToViewVacancyList() {
        step("Подготовка ТД", () -> {
            listVacancies = sql.getSQLVacancies().getListVacanciesByFilter(FilterModalWindow.VacancyFiller.ADDED, user.getId(), false);
            EditRoleRequestModel recruiter = EditRoleRequestModel.builder()
                    .record(roleId)
                    .returnRecord(roleId)
                    .hrpacVacancyList(ParticipantVacancyPermission.CREATED_BY_NAME.getValue())
                    .build();
            new Role(admin).editRole(roleId, recruiter);
        });
        openPage(user, VacancyPage.class)
                .checkHeader()
                .checkVacancyTable(true)
                .getVacancyTable()
                .checkListValues(TITLE, listVacancies);
    }

    @Test
    @AllureId("1014")
    @DisplayName("ТК5. Прикрепление к вакансии. Доступ - \"Нет\"")
    public void noAccessToViewVacancyListOnAttachPage() {
        step("Подготовка ТД", () -> {
            EditRoleRequestModel recruiter = EditRoleRequestModel.builder()
                    .record(roleId)
                    .returnRecord(roleId)
                    .hrpacVacancyList(CommonRolePermission.NOT.getValue())
                    .build();
            new Role(admin).editRole(roleId, recruiter);
        });
        openPage(user, CandidateViewPage.class, candidate.getId())
                .clickOnButtonTakeOn()
                .checkBreadCrumbs("Кандидаты", candidate.getName(), "Прикрепление к вакансии")
                .checkVacancyTable()
                .getVacancyTable()
                .checkTableAlert(VACANCY_NOT_EXIST);
    }

    @Test
    @AllureId("53703")
    @DisplayName("ТК6. Список вакансий. Доступ - Нет/не установлено + Линейный руководитель")
    public void accessToViewVacancyListWhereUserIsLineManager() {
        step("Подготовка роли", () -> {
            EditRoleRequestModel recruiter = EditRoleRequestModel.builder()
                    .record(roleId)
                    .returnRecord(roleId)
                    .hrpacVacancyList(CommonRolePermission.NOT.getValue())
                    .build();
            new Role(admin).editRole(roleId, recruiter, "custom_role[HRPAC_VACANCY][list][]", ParticipantVacancyPermission.LINE_MANAGER_NAME.getValue());
            sql.getSQLVacancies().updateLineManager(vacancy.getId(), user.getId());
        });
        openPage(user, VacancyPage.class)
                .checkHeader()
                .checkVacancyTable(true)
                .getVacancyTable()
                .checkListValues(TITLE, List.of(vacancy.getName()));
    }

    @Test
    @AllureId("53704")
    @DisplayName("ТК7. Список вакансий. Доступ - Ничего не выбрано")
    public void notInstalledAccess() {
        step("Подготовка роли", () -> {
            EditRoleRequestModel customRole = EditRoleRequestModel.builder()
                    .record(roleId)
                    .returnRecord(roleId)
                    .hrpacVacancyList(CommonRolePermission.NOT_INSTALLED.getValue())
                    .build();
            new Role(admin).editRole(customRole);
        });
        openPage(user, VacancyPage.class)
                .checkHeader()
                .getVacancyTable()
                .checkTableAlert(VACANCY_NOT_EXIST);
    }

    @Ui
    @Nested
    @Epic("Ролевая модель")
    @Feature("Права для вакансий")
    @DisplayName("Список вакансий")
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
        @AllureId("1027")
        @DisplayName("ТК4. Список вакансий. Доступ \"Рекрутер\" и \"Дополнительные рекрутеры\"")
        public void accessToViewVacancyListWhereUserIsRecruiter() {
            step("Подготовка роли", () -> {
                EditRoleRequestModel recruiter = EditRoleRequestModel.builder()
                        .record(roleId)
                        .returnRecord(roleId)
                        .hrpacVacancyList(ParticipantVacancyPermission.ASSIGNED_USER_NAME.getValue())
                        .build();
                new Role(admin).editRole(roleId, recruiter, "custom_role[HRPAC_VACANCY][list][]", ParticipantVacancyPermission.ADDITIONAL_ASSIGNED_IDS.getValue());
                sql.getSQLVacancies().getListOfVacanciesWhereUserIsRecruiter(user.getId()).forEach(vac -> listVacancies.add(vac.getName()));
            });
            new Recovery(admin).clearRedisCache();
            openPage(user, VacancyPage.class)
                    .checkHeader()
                    .checkVacancyTable(true)
                    .getVacancyTable()
                    .checkListValues(TITLE, listVacancies);
        }
    }
}
