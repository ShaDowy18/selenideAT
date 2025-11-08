package ru.t1.consulting.talentforce.tests.ui.roleModel.rightsForCandidates;

import io.qameta.allure.AllureId;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.TmsLink;
import org.junit.jupiter.api.*;
import ru.t1.consulting.talentforce.api.schema.role.request.EditRoleRequestModel;
import ru.t1.consulting.talentforce.api.schema.rolesPermissions.CommonRolePermission;
import ru.t1.consulting.talentforce.api.schema.rolesPermissions.ParticipantVacancyPermission;
import ru.t1.consulting.talentforce.api.service.administration.Role;
import ru.t1.consulting.talentforce.api.service.candidate.CandidateVacancyApi;
import ru.t1.consulting.talentforce.db.model.CandidateModel;
import ru.t1.consulting.talentforce.db.model.UserModel;
import ru.t1.consulting.talentforce.db.model.VacancyModel;
import ru.t1.consulting.talentforce.pages.candidates.CandidateViewPage;
import ru.t1.consulting.talentforce.tests.BaseTest;
import ru.t1.consulting.talentforce.utils.annotation.Priority;
import ru.t1.consulting.talentforce.utils.annotation.PriorityLevel;
import ru.t1.consulting.talentforce.utils.annotation.Ui;

import static io.qameta.allure.Allure.step;
import static ru.t1.consulting.talentforce.steps.LoginSteps.openPage;

@Ui
@TmsLink("HRCRM-9497")
@Priority(PriorityLevel.HIGH)
@Epic("Ролевая модель")
@Feature("Права для кандидатов")
@DisplayName("Правка кандидата")
public class EditCandidateTest extends BaseTest {

    private UserModel user;
    private UserModel admin;
    private String roleId;
    private CandidateModel candidate;
    private VacancyModel vacancy;
    private VacancyModel vacancyByAdmin;
    private VacancyModel addRecruiterVacancy;
    private CandidateModel candidateByAdmin;
    private CandidateModel candidateWithVacancy;
    private CandidateModel candidateWithVacancyWhereUserIsAddRecruiter;
    private CandidateModel candidateWithAdminVacancy;


    @BeforeEach
    public void createTD() {
        admin = userManager.createAdmin();
        roleId = userManager.createRole("Edit candidate");
        new Role(admin).editRole(roleId);
        user = userManager.createUser(roleId);
        candidate = candidateManager.createCandidate(user);
        candidateByAdmin = candidateManager.createCandidate(admin);
        candidateWithVacancy = candidateManager.createCandidate(user);
        candidateWithAdminVacancy = candidateManager.createCandidate(user);
        vacancy = vacancyManager.createVacancy(user);
        vacancyByAdmin = vacancyManager.createVacancy(admin);
    }

    @AfterEach
    public void deleteTD() {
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

    @Test
    @AllureId("1067")
    @DisplayName("ТК1. Правка кандидата. Доступ Все")
    public void accessToEditAllCandidates() {
        step("Проверить доступ к редактированию созданных кандидатов", () ->
                openPage(user, CandidateViewPage.class, candidate.getId())
                        .checkEditCandidateButton(true)
                        .goToEditCandidate()
                        .checkBreadCrumbs("Кандидаты", candidate.getName(), "Редактирование"));
        step("Проверить доступ к редактированию кандидатов, созданных другими пользователями", () ->
                openPage(CandidateViewPage.class, candidateByAdmin.getId())
                        .checkEditCandidateButton(true)
                        .goToEditCandidate()
                        .checkBreadCrumbs("Кандидаты", candidateByAdmin.getName(), "Редактирование"));
    }

    @Test
    @AllureId("1069")
    @DisplayName("ТК2. Правка кандидата. Доступ \"Нет\"")
    public void accessToEditNonCandidate() {
        step("Подготовка ТД", () -> {
            EditRoleRequestModel recruiter = EditRoleRequestModel.builder()
                    .record(roleId)
                    .returnRecord(roleId)
                    .hrpacCandidatesEdit(CommonRolePermission.NOT.getValue())
                    .build();
            new Role(admin).editRole(roleId, recruiter);
        });
        step("Проверить отсутствие доступа к редактированию созданных кандидатов", () ->
                openPage(user, CandidateViewPage.class, candidate.getId())
                        .checkEditCandidateButton(false));
        step("Проверить отсутствие доступа к редактированию кандидатов, созданных другими пользователями", () ->
                openPage(CandidateViewPage.class, candidateByAdmin.getId())
                        .checkEditCandidateButton(false));
    }

    @Test
    @AllureId("1068")
    @DisplayName("ТК3. Правка кандидата. Доступ \"Создатель\"")
    public void accessToEditCreatedCandidate() {
        step("Подготовка ТД", () -> {
            EditRoleRequestModel recruiter = EditRoleRequestModel.builder()
                    .record(roleId)
                    .returnRecord(roleId)
                    .hrpacCandidatesEdit(CommonRolePermission.CREATOR.getValue())
                    .build();
            new Role(admin).editRole(roleId, recruiter);
        });
        step("Проверить доступ к редактированию кандидата, где пользователь указан как создатель", () ->
                openPage(user, CandidateViewPage.class, candidate.getId())
                        .checkEditCandidateButton(true)
                        .goToEditCandidate()
                        .checkBreadCrumbs("Кандидаты", candidate.getName(), "Редактирование"));
        step("Проверить отсутствие доступа к редактированию кандидата, где пользователь НЕ указан как создатель", () ->
                openPage(CandidateViewPage.class, candidateByAdmin.getId())
                        .checkEditCandidateButton(false));

    }


    @Test
    @AllureId("1075")
    @DisplayName("ТК4. Правка кандидата. Доступ \"Создано\"")
    public void accessToEditCandidateAttachedToCreatedVacancy() {
        step("Подготовка ТД", () -> {
            EditRoleRequestModel recruiter = EditRoleRequestModel.builder()
                    .record(roleId)
                    .returnRecord(roleId)
                    .hrpacCandidatesEdit(ParticipantVacancyPermission.CREATED_BY_NAME.getValue())
                    .build();
            new Role(admin).editRole(roleId, recruiter);
            new CandidateVacancyApi(user).addCandidateToVacancy(candidateWithVacancy.getId(), vacancy.getId());
            new CandidateVacancyApi(admin).addCandidateToVacancy(candidate.getId(), vacancyByAdmin.getId());
        });
        step("Проверить правку кандидата, который прикреплен к вакансиям, где пользователь указан как создатель", () ->
                openPage(user, CandidateViewPage.class, candidateWithVacancy.getId())
                        .checkEditCandidateButton(true)
                        .goToEditCandidate()
                        .checkBreadCrumbs("Кандидаты", candidateWithVacancy.getName(), "Редактирование"));
        step("Проверить правку кандидата, который прикреплен к вакансиям, где пользователь НЕ указан как создатель", () ->
                openPage(CandidateViewPage.class, candidateWithAdminVacancy.getId())
                        .checkCandidateFio(candidateWithAdminVacancy.getName())
                        .checkEditCandidateButton(false));
        step("Проверить правку кандидата, который не прикреплен к вакансиям", () ->
                openPage(CandidateViewPage.class, candidate.getId())
                        .checkCandidateFio(candidate.getName())
                        .checkEditCandidateButton(false));
    }

    @Ui
    @Nested
    @Epic("Ролевая модель")
    @Feature("Права для кандидатов")
    @DisplayName("Правка кандидата")
    class UserIsRecruiter {

        @BeforeEach
        public void createTD() {
            addRecruiterVacancy = vacancyManager.createVacancy();
            candidateWithVacancyWhereUserIsAddRecruiter = candidateManager.createCandidate();
            vacancyManager.addAdditionalRecruiters(addRecruiterVacancy.getId(), user.getId());
            new CandidateVacancyApi(user).addCandidateToVacancy(candidateWithVacancy.getId(), vacancy.getId());
            new CandidateVacancyApi(admin).addCandidateToVacancy(candidateWithAdminVacancy.getId(), vacancyByAdmin.getId());
            new CandidateVacancyApi(user).addCandidateToVacancy(candidateWithVacancyWhereUserIsAddRecruiter.getId(), addRecruiterVacancy.getId());
        }

        @AfterEach
        public void cleanUp() {
            vacancyManager.deleteVacancy(addRecruiterVacancy);
            candidateManager.deleteCandidate(candidateWithVacancyWhereUserIsAddRecruiter);
        }

        @Test
        @AllureId("1070")
        @DisplayName("ТК5. Правка кандидата. Доступ \"Рекрутер\" и \"Дополнительные рекрутеры\"")
        public void accessToEditCandidateWhereUserIsRecruiter() {
            step("Подготовка ТД", () -> {
                EditRoleRequestModel recruiter = EditRoleRequestModel.builder()
                        .record(roleId)
                        .returnRecord(roleId)
                        .hrpacCandidatesEdit(ParticipantVacancyPermission.ASSIGNED_USER_NAME.getValue())
                        .build();
                new Role(admin).editRole(roleId, recruiter, "custom_role[HRPAC_CANDIDATES][edit][]", ParticipantVacancyPermission.ADDITIONAL_ASSIGNED_IDS.getValue());
            });
            step("Проверить правку кандидата, который прикреплен к вакансии,где пользователь указан как рекрутер", () ->
                    openPage(user, CandidateViewPage.class, candidateWithVacancy.getId())
                            .checkEditCandidateButton(true)
                            .goToEditCandidate()
                            .checkBreadCrumbs("Кандидаты", candidateWithVacancy.getName(), "Редактирование"));
            step("Проверить правку кандидата, который прикреплен к вакансии, где пользователь указан как доп. рекрутер", () ->
                    openPage(CandidateViewPage.class, candidateWithVacancyWhereUserIsAddRecruiter.getId())
                            .checkEditCandidateButton(true)
                            .goToEditCandidate()
                            .checkBreadCrumbs("Кандидаты", candidateWithVacancyWhereUserIsAddRecruiter.getName(), "Редактирование"));
            step("Проверить правку кандидата, который прикреплен к вакансии,где пользователь не указан ни как рекрутер, ни как доп. рекрутер", () ->
                    openPage(CandidateViewPage.class, candidateWithAdminVacancy.getId()).clickMenuItem()
                            .checkCandidateFio(candidateWithAdminVacancy.getName())
                            .checkEditCandidateButton(false));
            step("Проверить правку кандидата, который не прикреплен к вакансиям", () ->
                    openPage(CandidateViewPage.class, candidate.getId())
                            .checkCandidateFio(candidate.getName())
                            .checkEditCandidateButton(false));
        }
    }
}
