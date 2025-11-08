package ru.t1.consulting.talentforce.tests.ui.roleModel.rightsForCandidates;

import io.qameta.allure.AllureId;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.TmsLink;
import org.junit.jupiter.api.*;
import ru.t1.consulting.talentforce.api.schema.role.request.EditRoleRequestModel;
import ru.t1.consulting.talentforce.api.schema.rolesPermissions.AccessToStagesPermission;
import ru.t1.consulting.talentforce.api.schema.rolesPermissions.CommonRolePermission;
import ru.t1.consulting.talentforce.api.schema.rolesPermissions.GlobalRolePermissions;
import ru.t1.consulting.talentforce.api.service.administration.Recovery;
import ru.t1.consulting.talentforce.api.service.administration.Role;
import ru.t1.consulting.talentforce.api.service.candidate.CandidateVacancyApi;
import ru.t1.consulting.talentforce.db.model.CandidateModel;
import ru.t1.consulting.talentforce.db.model.UserModel;
import ru.t1.consulting.talentforce.db.model.VacancyModel;
import ru.t1.consulting.talentforce.pages.candidates.CandidatePage;
import ru.t1.consulting.talentforce.pages.elements.modalwindows.FilterModalWindow;
import ru.t1.consulting.talentforce.tests.BaseTest;
import ru.t1.consulting.talentforce.utils.annotation.Priority;
import ru.t1.consulting.talentforce.utils.annotation.PriorityLevel;
import ru.t1.consulting.talentforce.utils.annotation.Ui;

import java.util.List;

import static io.qameta.allure.Allure.step;
import static ru.t1.consulting.talentforce.api.schema.rolesPermissions.CommonRolePermission.*;
import static ru.t1.consulting.talentforce.api.schema.rolesPermissions.ParticipantVacancyPermission.*;
import static ru.t1.consulting.talentforce.pages.elements.modalwindows.SortingModalWindow.SortField.DATE_CREATED;
import static ru.t1.consulting.talentforce.pages.elements.modalwindows.SortingModalWindow.SortType.DESCENDING;
import static ru.t1.consulting.talentforce.pages.elements.table.CandidateTable.CandidateTableColumns.FULL_NAME;
import static ru.t1.consulting.talentforce.pages.elements.table.Table.TableAlert.CANDIDATE_NOT_EXIST;
import static ru.t1.consulting.talentforce.steps.LoginSteps.openPage;

@Ui
@TmsLink("HRCRM-9500")
@Priority(PriorityLevel.HIGH)
@Epic("Ролевая модель")
@Feature("Права для кандидатов")
@DisplayName("Список кандидатов")
public class ViewCandidateListTest extends BaseTest {

    private static UserModel user;
    private static UserModel admin;
    private static String roleId;
    private static VacancyModel vacancy;
    private static VacancyModel vacancyByAdmin;
    private static CandidateModel candidate;
    private static CandidateModel candidateByAdmin;
    private static CandidateModel candidateWithVacancy;
    private static CandidateModel candidateWithAdminVacancy;
    private VacancyModel addRecruiterVacancy;
    private CandidateModel candidateWithVacancyWhereUserIsAddRecruiter;
    private List<String> listCandidates;

    @BeforeAll
    public static void createTD() {
        admin = userManager.createAdmin();
        roleId = userManager.createRole("view candidate list");
        new Role(admin).editRole(roleId);
        user = userManager.createUser(roleId);
        candidate = candidateManager.createCandidate(user);
        candidateByAdmin = candidateManager.createCandidate(admin);
        candidateWithVacancy = candidateManager.createCandidate(user);
        candidateWithAdminVacancy = candidateManager.createCandidate(user);
        vacancy = vacancyManager.createVacancy(user);
        vacancyByAdmin = vacancyManager.createVacancy(admin);

        new CandidateVacancyApi(user).addCandidateToVacancy(candidateWithVacancy.getId(), vacancy.getId());
        new CandidateVacancyApi(admin).addCandidateToVacancy(candidateWithAdminVacancy.getId(), vacancyByAdmin.getId());

    }

    @AfterAll
    public static void deleteTD() {
        userManager.deleteRole(roleId);
        userManager.deleteUser(user);
        userManager.deleteUser(admin);
        candidateManager.deleteCandidate(candidate);
        candidateManager.deleteCandidate(candidateByAdmin);
        candidateManager.deleteCandidate(candidateWithVacancy);
        candidateManager.deleteCandidate(candidateWithAdminVacancy);
        vacancyManager.deleteVacancy(vacancy);
        vacancyManager.deleteVacancy(vacancyByAdmin);
    }

    @BeforeEach
    public void initRole() {
        new Role(admin).commonRole(roleId);
    }


    @Test
    @AllureId("1005")
    @DisplayName("ТК1. Список кандидатов. Доступ \"Все\"")
    public void accessToViewAllCandidateList() {
        step("Подготовка ТД", () -> listCandidates = sql.getSQLCandidates().getListCandidateBySorting(DATE_CREATED, DESCENDING));
        new Recovery(admin).clearRedisCache();
        openPage(user, CandidatePage.class)
                .checkHeader()
                .checkCandidateTable(true)
                .getCandidateTable()
                .checkListValues(FULL_NAME, listCandidates);
    }

    @Test
    @AllureId("1007")
    @DisplayName("ТК2. Список кандидатов. Доступ \"Создатель\"")
    public void accessToViewCreatedCandidateList() {
        step("Подготовка ТД", () -> {
            listCandidates = sql.getSQLCandidates().getListCandidatesByFilter(FilterModalWindow.CandidateFiller.ADDED, user.getId(), false);
            EditRoleRequestModel customRole = EditRoleRequestModel.builder()
                    .record(roleId)
                    .returnRecord(roleId)
                    .hrpacCandidatesList(CREATOR.getValue())
                    .build();
            new Role(admin).editRole(roleId, customRole);
        });
        openPage(user, CandidatePage.class)
                .checkHeader()
                .checkCandidateTable(true)
                .getCandidateTable()
                .checkListValues(FULL_NAME, listCandidates);
    }

    @Test
    @AllureId("1006")
    @DisplayName("ТК3. Список кандидатов. Доступ \"Нет\"")
    public void accessToViewNonCandidateList() {
        step("Подготовка ТД", () -> {
            EditRoleRequestModel customRole = EditRoleRequestModel.builder()
                    .record(roleId)
                    .returnRecord(roleId)
                    .hrpacCandidatesList(NOT.getValue())
                    .build();
            new Role(admin).editRole(roleId, customRole);
        });
        openPage(user, CandidatePage.class)
                .checkHeader()
                .checkCandidateTable(true)
                .getCandidateTable()
                .checkTableAlert(CANDIDATE_NOT_EXIST);
    }

    @Test
    @AllureId("1008")
    @DisplayName("ТК4. Список кандидатов. Доступ \"Указан в поле - Создано\"")
    public void accessToViewListOfCandidateAttachedToCreatedVacancy() {
        step("Подготовка роли", () -> {
            EditRoleRequestModel customRole = EditRoleRequestModel.builder()
                    .record(roleId)
                    .returnRecord(roleId)
                    .hrpacCandidatesList(CREATED_BY_NAME.getValue())
                    .hrpacCandidatesAccessToStages(AccessToStagesPermission.ADDED.getIdStage())
                    .build();
            new Role(admin).editRole(roleId, customRole);
            listCandidates = sql.getSQLCandidates().getListOfCandidatesAttachedToCreatedVacancy(user.getId());
        });
        openPage(user, CandidatePage.class)
                .checkHeader()
                .checkCandidateTable(true)
                .getCandidateTable()
                .checkListValues(FULL_NAME, listCandidates);
    }

    @Test
    @AllureId("53661")
    @DisplayName("ТК6. Список кандидатов. Доступ \"Создатель\" + указан в поле вакансии")
    public void accessToCreatorAndVacancyRecruiter() {
        step("Подготовка роли", () -> {
            new CandidateVacancyApi(user).addCandidateToVacancy(candidateByAdmin.getId(), vacancy.getId());
            EditRoleRequestModel customRole = EditRoleRequestModel.builder()
                    .record(roleId)
                    .returnRecord(roleId)
                    .hrpacCandidatesList(CREATOR.getValue())
                    .build();
            new Role(admin).editRole(roleId, customRole, "custom_role[HRPAC_CANDIDATES][list][]", ASSIGNED_USER_NAME.getValue());
        });
        openPage(user, CandidatePage.class)
                .checkHeader()
                .checkCandidateTable(true)
                .getCandidateTable()
                .checkCandidateCount(4)
                .checkListValues(FULL_NAME, List.of(candidate.getName(), candidateByAdmin.getName(), candidateWithVacancy.getName(), candidateWithAdminVacancy.getName()));
    }

    @Test
    @AllureId("53665")
    @DisplayName("ТК7. Список кандидатов. Доступ Нет/Не установлено + Указан в поле вакансии + Кандидат доступен на этапе")
    public void noAccessAndVacancyRecruiter() {
        step("Подготовка роли", () -> {
            EditRoleRequestModel customRole = EditRoleRequestModel.builder()
                    .record(roleId)
                    .returnRecord(roleId)
                    .hrpacCandidatesList(NOT.getValue())
                    .hrpacCandidatesAccessToStages(AccessToStagesPermission.ADDED.getIdStage())
                    .build();
            new Role(admin).editRole(roleId, customRole, "custom_role[HRPAC_CANDIDATES][list][]", ASSIGNED_USER_NAME.getValue());
        });
        openPage(user, CandidatePage.class)
                .checkHeader()
                .checkCandidateTable(true)
                .getCandidateTable()
                .checkListValues(FULL_NAME, List.of(candidateWithVacancy.getName()));
    }

    @Test
    @AllureId("53666")
    @DisplayName("ТК8. Список кандидатов Доступ \"Не установлено\"")
    public void notInstalledAccessAndVacancyRecruiter() {
        step("Подготовка роли", () -> {
            EditRoleRequestModel customRole = EditRoleRequestModel.builder()
                    .record(roleId)
                    .returnRecord(roleId)
                    .hrpacCandidatesPermission(GlobalRolePermissions.AVAILABLE.getValue())
                    .hrpacCandidatesList(NOT_INSTALLED.getValue())
                    .build();
            new Role(admin).editRole(roleId, customRole);
        });
        openPage(user, CandidatePage.class)
                .checkHeader()
                .getCandidateTable()
                .checkTableAlert(CANDIDATE_NOT_EXIST);
    }

    @Test
    @AllureId("53702")
    @DisplayName("ТК9. Список кандидатов. Все+ Указан в поле вакансии + Кандидат доступен на этапах")
    public void allRecruiterStages() {
        step("Подготовка роли", () -> {
            EditRoleRequestModel customRole = EditRoleRequestModel.builder()
                    .record(roleId)
                    .returnRecord(roleId)
                    .hrpacCandidatesPermission(GlobalRolePermissions.AVAILABLE.getValue())
                    .hrpacCandidatesList(CommonRolePermission.ALL.getValue())
                    .hrpacCandidatesAccessToStages("")
                    .build();
            new Role(admin).editRole(roleId, customRole, "custom_role[HRPAC_CANDIDATES][list][]", ASSIGNED_USER_NAME.getValue());
        });
        openPage(user, CandidatePage.class)
                .checkHeader()
                .checkCandidateTable(true);
    }

    @Ui
    @Nested
    @Epic("Ролевая модель")
    @Feature("Права для кандидатов")
    @DisplayName("Список кандидатов")
    class UserIsRecruiter {

        @BeforeEach
        public void createTD() {
            addRecruiterVacancy = vacancyManager.createVacancy();
            candidateWithVacancyWhereUserIsAddRecruiter = candidateManager.createCandidate();
            vacancyManager.addAdditionalRecruiters(addRecruiterVacancy.getId(), user.getId());
            new CandidateVacancyApi(user).addCandidateToVacancy(candidateWithVacancyWhereUserIsAddRecruiter.getId(), addRecruiterVacancy.getId());
        }

        @AfterEach
        public void cleanUp() {
            vacancyManager.deleteVacancy(addRecruiterVacancy);
            candidateManager.deleteCandidate(candidateWithVacancyWhereUserIsAddRecruiter);
        }

        @Test
        @AllureId("1009")
        @DisplayName("ТК5. Список кандидатов. Доступ \"Рекрутер\" и \"Дополнительные рекрутеры\"")
        public void accessToViewListOfCandidateAttachedToVacancyWhereUserIsRecruiter() {
            step("Подготовка роли", () -> {
                EditRoleRequestModel customRole = EditRoleRequestModel.builder()
                        .record(roleId)
                        .returnRecord(roleId)
                        .hrpacCandidatesList(ASSIGNED_USER_NAME.getValue())
                        .hrpacCandidatesAccessToStages(AccessToStagesPermission.ADDED.getIdStage())
                        .build();
                new Role(admin).editRole(roleId, customRole, "custom_role[HRPAC_CANDIDATES][list][]", ADDITIONAL_ASSIGNED_IDS.getValue());
                listCandidates = sql.getSQLCandidates().getListOfCandidatesAttachedToVacancyWhereUserIsRecruiter(user.getId());
            });
            openPage(user, CandidatePage.class)
                    .checkHeader()
                    .checkCandidateTable(true)
                    .getCandidateTable()
                    .checkListValues(FULL_NAME, listCandidates);
        }
    }
}
