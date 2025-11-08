package ru.t1.consulting.talentforce.tests.ui.roleModel.rightsForCandidates;

import io.qameta.allure.AllureId;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.TmsLink;
import org.junit.jupiter.api.*;
import ru.t1.consulting.talentforce.api.schema.role.request.EditRoleRequestModel;
import ru.t1.consulting.talentforce.api.schema.rolesPermissions.ApplyForCandidatePermissions;
import ru.t1.consulting.talentforce.api.schema.rolesPermissions.CommonRolePermission;
import ru.t1.consulting.talentforce.api.schema.rolesPermissions.ParticipantVacancyPermission;
import ru.t1.consulting.talentforce.api.service.administration.Recovery;
import ru.t1.consulting.talentforce.api.service.administration.Role;
import ru.t1.consulting.talentforce.api.service.candidate.CandidateVacancyApi;
import ru.t1.consulting.talentforce.db.model.CandidateModel;
import ru.t1.consulting.talentforce.db.model.UserModel;
import ru.t1.consulting.talentforce.db.model.VacancyModel;
import ru.t1.consulting.talentforce.pages.candidates.CandidateViewPage;
import ru.t1.consulting.talentforce.pages.elements.tabs.vacancy.CandidatesListTab;
import ru.t1.consulting.talentforce.pages.vacancies.VacancyViewPage;
import ru.t1.consulting.talentforce.tests.BaseTest;
import ru.t1.consulting.talentforce.utils.annotation.Priority;
import ru.t1.consulting.talentforce.utils.annotation.PriorityLevel;
import ru.t1.consulting.talentforce.utils.annotation.Ui;

import static com.codeborne.selenide.Selenide.page;
import static io.qameta.allure.Allure.step;
import static ru.t1.consulting.talentforce.pages.candidates.CandidatePage.CandidateListButton.MASS_ACTION;
import static ru.t1.consulting.talentforce.pages.elements.table.VacancyTable.VacancyTableColumns.TITLE;
import static ru.t1.consulting.talentforce.steps.LoginSteps.openPage;

@Ui
@TmsLink("HRCRM-9498")
@Priority(PriorityLevel.HIGH)
@Epic("Ролевая модель")
@Feature("Права для кандидатов")
@DisplayName("Прикрепить кандидата к вакансии")
public class AttachCandidateToVacancyTest extends BaseTest {

    private UserModel user;
    private UserModel admin;
    private String roleId;
    private CandidateModel candidate;
    private CandidateModel candidate2;
    private VacancyModel vacancy;
    private VacancyModel vacancyByAdmin;
    private VacancyModel addRecruiterVacancy;

    @BeforeEach
    public void createTD() {
        admin = userManager.createAdmin();
        roleId = userManager.createRole("attach to vacancy");
        new Role(admin).editRole(roleId);
        user = userManager.createUser(roleId);
        candidate = candidateManager.createCandidate(user);
        candidate2 = candidateManager.createCandidate();
        vacancy = vacancyManager.createVacancy(user);
        vacancyByAdmin = vacancyManager.createVacancy(admin);
        new Recovery(admin).clearRedisCache();
    }

    @AfterEach
    public void deleteTD() {
        userManager.deleteRole(roleId);
        userManager.deleteUser(user);
        userManager.deleteUser(admin);
        candidateManager.deleteCandidate(candidate);
        candidateManager.deleteCandidate(candidate2);
        vacancyManager.deleteVacancy(vacancy);
        vacancyManager.deleteVacancy(vacancyByAdmin);
    }

    @Test
    @AllureId("1079")
    @DisplayName("ТК1. Прикрепить кандидата к вакансии. Доступ Все")
    public void accessToAttachAllCandidatesToVacancy() {
        openPage(user, CandidateViewPage.class, candidate.getId())
                .clickOnButtonTakeOn()
                .checkBreadCrumbs("Кандидаты", candidate.getName(), "Прикрепление к вакансии")
                .getVacancyTable()
                .checkFieldValue(TITLE, vacancyByAdmin, vacancyByAdmin.getName());
    }

    @Test
    @AllureId("1080")
    @DisplayName("ТК2. Прикрепить кандидата к вакансии. Доступ \"Нет доступа\"")
    public void accessToAttachNonCandidateToVacancy() {
        step("Подготовка ТД", () -> {
            EditRoleRequestModel recruiter = EditRoleRequestModel.builder()
                    .record(roleId)
                    .returnRecord(roleId)
                    .hrpacCandidatesApplyFor(CommonRolePermission.NOT.getValue())
                    .build();
            new Role(admin).editRole(roleId, recruiter);
        });
        openPage(user, CandidateViewPage.class, candidate.getId())
                .checkButtonVisibility("Прикрепить к вакансии", false);
    }

    @Test
    @AllureId("1081")
    @DisplayName("ТК3. Прикрепить кандидата к вакансии. Доступ \"Создано\"")
    public void accessToAttachCreatedCandidateToVacancy() {
        step("Подготовка ТД", () -> {
            EditRoleRequestModel recruiter = EditRoleRequestModel.builder()
                    .record(roleId)
                    .returnRecord(roleId)
                    .hrpacCandidatesApplyFor(ParticipantVacancyPermission.CREATED_BY_NAME.getValue())
                    .hrpacVacancyList(ParticipantVacancyPermission.CREATED_BY_NAME.getValue())
                    .build();
            new Role(admin).editRole(roleId, recruiter);
        });
        openPage(user, CandidateViewPage.class, candidate.getId())
                .clickOnButtonTakeOn()
                .checkBreadCrumbs("Кандидаты", candidate.getName(), "Прикрепление к вакансии")
                .getVacancyTable()
                .checkVacancyCount(1)
                .checkFieldValue(TITLE, vacancy, vacancy.getName());
    }

    @Test
    @AllureId("1003")
    @DisplayName("ТК5. Проверка отсутствия доступа к массовому прикреплению кандидата к вакансии")
    public void attachmentToVacancyByUserWithRoleRestriction() {
        step("Подготовка роли", () -> {
            EditRoleRequestModel recruiter = EditRoleRequestModel.builder()
                    .record(roleId)
                    .returnRecord(roleId)
                    .hrpacCandidatesApplyFor(CommonRolePermission.NOT.getValue())
                    .build();
            new Role(admin).editRole(roleId, recruiter);
            candidateManager.addCandidateToVacancy(candidate, vacancy);
            candidateManager.addCandidateToVacancy(candidate2, vacancy);
        });

        openPage(user, VacancyViewPage.class, vacancy.getId())
                .goToTab(CandidatesListTab.class)
                .clickButton(MASS_ACTION)
                .getCandidateTable()
                .selectRow(candidate.getName())
                .selectRow(candidate2.getName());
        page(CandidatesListTab.class)
                .clickMassActionButton()
                .checkMassActionItemMenu("Сменить этап подбора", true)
                .checkMassActionItemMenu("Прикрепить к вакансии", false);
    }

    @Test
    @AllureId("40678")
    @DisplayName("Проверка доступа к откреплению кандидата от вакансии")
    public void checkDetachCandidate() {
        step("Подготовка роли", () -> {
            EditRoleRequestModel recruiter = EditRoleRequestModel.builder()
                    .record(roleId)
                    .returnRecord(roleId)
                    .hrpacCandidatesEdit(CommonRolePermission.NOT.getValue())
                    .hrpacCandidatesApplyFor(ApplyForCandidatePermissions.ALL.getValue())
                    .build();
            new Role(admin).editRole(roleId, recruiter);
            candidateManager.addCandidateToVacancy(candidate, vacancy);
        });

        openPage(user, CandidateViewPage.class, candidate.getId())
                .openSelectionStagesPanel()
                .openStagesOnVacancy(vacancy)
                .clickDetachFromVacancy(vacancy)
                .clickButton("Ок");
        openPage(VacancyViewPage.class, vacancy.getId())
                .checkTabText(VacancyViewPage.Tabs.CANDIDATES, "Кандидаты");
    }

    @Ui
    @Nested
    @Epic("Ролевая модель")
    @Feature("Права для кандидатов")
    @DisplayName("Прикрепить кандидата к вакансии")
    class UserIsRecruiter {

        @BeforeEach
        public void createTD() {
            addRecruiterVacancy = vacancyManager.createVacancy(admin);
            vacancyManager.addAdditionalRecruiters(addRecruiterVacancy.getId(), user.getId());
            new CandidateVacancyApi(admin).addCandidateToVacancy(candidate.getId(), addRecruiterVacancy.getId());
        }

        @AfterEach
        public void cleanUp() {
            vacancyManager.deleteVacancy(addRecruiterVacancy);
        }

        @Test
        @AllureId("1082")
        @DisplayName("ТК4. Прикрепить кандидата к вакансии. Доступ \"Рекрутер\" и \"Дополнительные рекрутеры\"")
        public void accessToAttachCandidateToVacancyWhereUserIsRecruiter() {
            step("Подготовка роли", () -> {
                EditRoleRequestModel recruiter = EditRoleRequestModel.builder()
                        .record(roleId)
                        .returnRecord(roleId)
                        .hrpacCandidatesApplyFor(ParticipantVacancyPermission.ASSIGNED_USER_NAME.getValue())
                        .hrpacVacancyList(ParticipantVacancyPermission.ASSIGNED_USER_NAME.getValue())
                        .build();
                new Role(admin).editRole(roleId, recruiter, "custom_role[HRPAC_CANDIDATES][apply_for][]", ParticipantVacancyPermission.ADDITIONAL_ASSIGNED_IDS.getValue());
            });
            openPage(user, CandidateViewPage.class, candidate.getId())
                    .clickOnButtonTakeOn()
                    .checkBreadCrumbs("Кандидаты", candidate.getName(), "Прикрепление к вакансии")
                    .getVacancyTable()
                    .checkVacancyCount(2)
                    .checkFieldValue(TITLE, vacancy, vacancy.getName())
                    .checkFieldValue(TITLE, addRecruiterVacancy, addRecruiterVacancy.getName());
        }
    }
}