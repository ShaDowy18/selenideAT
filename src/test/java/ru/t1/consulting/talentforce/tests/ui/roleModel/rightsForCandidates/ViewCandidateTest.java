package ru.t1.consulting.talentforce.tests.ui.roleModel.rightsForCandidates;

import io.qameta.allure.AllureId;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.TmsLink;
import org.junit.jupiter.api.*;
import ru.t1.consulting.talentforce.api.schema.role.request.EditRoleRequestModel;
import ru.t1.consulting.talentforce.api.schema.rolesPermissions.AccessToStagesPermission;
import ru.t1.consulting.talentforce.api.schema.rolesPermissions.CommonRolePermission;
import ru.t1.consulting.talentforce.api.schema.rolesPermissions.ParticipantVacancyPermission;
import ru.t1.consulting.talentforce.api.service.administration.Role;
import ru.t1.consulting.talentforce.api.service.candidate.CandidateVacancyApi;
import ru.t1.consulting.talentforce.db.model.CandidateModel;
import ru.t1.consulting.talentforce.db.model.UserModel;
import ru.t1.consulting.talentforce.db.model.VacancyModel;
import ru.t1.consulting.talentforce.pages.candidates.CandidatePage;
import ru.t1.consulting.talentforce.pages.candidates.CandidateViewPage;
import ru.t1.consulting.talentforce.pages.elements.Alert;
import ru.t1.consulting.talentforce.tests.BaseTest;
import ru.t1.consulting.talentforce.utils.annotation.Priority;
import ru.t1.consulting.talentforce.utils.annotation.PriorityLevel;
import ru.t1.consulting.talentforce.utils.annotation.Ui;

import static com.codeborne.selenide.Selenide.page;
import static io.qameta.allure.Allure.step;
import static ru.t1.consulting.talentforce.steps.LoginSteps.openPage;

@Ui
@TmsLink("HRCRM-9499")
@Priority(PriorityLevel.HIGH)
@Epic("Ролевая модель")
@Feature("Права для кандидатов")
@DisplayName("Просмотр кандидата")
public class ViewCandidateTest extends BaseTest {

    private final String textAlert = "У Вас нет доступа к данной странице. Свяжитесь с вашим системным администратором для получения соответствующих прав.";
    private UserModel user;
    private UserModel admin;
    private String roleId;
    private VacancyModel vacancy;
    private VacancyModel vacancyByAdmin;
    private VacancyModel addRecruiterVacancy;
    private CandidateModel candidate;
    private CandidateModel candidateByAdmin;
    private CandidateModel candidateWithVacancy;
    private CandidateModel candidateWithVacancyWhereUserIsAddRecruiter;
    private CandidateModel candidateWithAdminVacancy;

    @BeforeEach
    public void createTD() {
        admin = userManager.createAdmin();
        roleId = userManager.createRole("view candidate");
        new Role(admin).commonRole(roleId);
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
    @AllureId("1071")
    @DisplayName("ТК1. Просмотр кандидата. Доступ \"Все\"")
    public void accessToViewAllCandidates() {
        openPage(user, CandidateViewPage.class, candidate.getId())
                .checkCandidateFio(candidate.getName());
        openPage(CandidateViewPage.class, candidateByAdmin.getId())
                .checkCandidateFio(candidateByAdmin.getName());
    }

    @Test
    @AllureId("1073")
    @DisplayName("ТК2. Просмотр кандидата. Доступ \"Нет\"")
    public void accessToViewNonCandidate() {
        step("Подготовка роли", () -> {
            EditRoleRequestModel customRole = EditRoleRequestModel.builder()
                    .record(roleId)
                    .returnRecord(roleId)
                    .hrpacCandidatesDetail(CommonRolePermission.NOT.getValue())
                    .build();
            new Role(admin).editRole(customRole);
        });
        openPage(user, CandidateViewPage.class, candidate.getId());
        new Alert().checkStatus(false).checkText(textAlert);
        page(CandidatePage.class)
                .checkCandidateTable(true);
        openPage(CandidateViewPage.class, candidateByAdmin.getId());
        new Alert().checkStatus(false).checkText(textAlert);
        refreshPage();
        page(CandidatePage.class)
                .checkCandidateTable(true);
    }

    @Test
    @AllureId("1072")
    @DisplayName("ТК3. Просмотр кандидата. Доступ \"Создатель\"")
    public void accessToViewCreatedCandidate() {
        step("Подготовка роли", () -> {
            EditRoleRequestModel customRole = EditRoleRequestModel.builder()
                    .record(roleId)
                    .returnRecord(roleId)
                    .hrpacCandidatesDetail(CommonRolePermission.CREATOR.getValue())
                    .build();
            new Role(admin).editRole(customRole);
        });
        step("Проверить просмотр кандидата, где пользователь указан как создатель", () ->
                openPage(user, CandidateViewPage.class, candidate.getId())
                        .checkCandidateFio(candidate.getName()));
        step("Проверить просмотр кандидата, где пользователь НЕ указан как создатель", () -> {
            openPage(CandidateViewPage.class, candidateByAdmin.getId());
            new Alert().checkStatus(false).checkText(textAlert);
            refreshPage();
            page(CandidatePage.class)
                    .checkCandidateTable(true);
        });
    }

    @Test
    @AllureId("1076")
    @DisplayName("ТК4. Просмотр кандидата. Доступ \"Указан в поле - Создано\"")
    public void accessToViewCandidateAttachedToCreatedVacancy() {
        step("Подготовка роли", () -> {
            new CandidateVacancyApi(user).addCandidateToVacancy(candidateWithVacancy.getId(), vacancy.getId());
            new CandidateVacancyApi(admin).addCandidateToVacancy(candidateWithAdminVacancy.getId(), vacancyByAdmin.getId());
            EditRoleRequestModel customRole = EditRoleRequestModel.builder()
                    .record(roleId)
                    .returnRecord(roleId)
                    .hrpacCandidatesDetail(ParticipantVacancyPermission.CREATED_BY_NAME.getValue())
                    .hrpacCandidatesAccessToStages(AccessToStagesPermission.ADDED.getIdStage())
                    .build();
            new Role(admin).editRole(customRole);
        });
        step("Проверить просмотр кандидата, который прикреплен к вакансиям,где пользователь указан как создатель", () ->
                openPage(user, CandidateViewPage.class, candidateWithVacancy.getId())
                        .checkCandidateFio(candidateWithVacancy.getName()));
        step("Проверить просмотр кандидата, который не прикреплен к вакансиям", () -> {
            openPage(CandidateViewPage.class, candidate.getId());
            new Alert().checkStatus(false).checkText(textAlert);
            refreshPage();
            page(CandidatePage.class)
                    .checkCandidateTable(true);
        });
        step("Проверить просмотр кандидата, который прикреплен к вакансиям,где пользователь НЕ указан как создатель", () -> {
            openPage(CandidateViewPage.class, candidateWithAdminVacancy.getId());
            new Alert().checkStatus(false).checkText(textAlert);
            refreshPage();
            page(CandidatePage.class)
                    .checkCandidateTable(true);
        });
    }

    @Test
    @AllureId("53709")
    @DisplayName("ТК6. Просмотр кандидата. Список=Нет/Не установлено, Просмотр=Все")
    public void allViewNoList() {
        step("Подготовка роли", () -> {
            EditRoleRequestModel customRole = EditRoleRequestModel.builder()
                    .record(roleId)
                    .returnRecord(roleId)
                    .hrpacCandidatesList(CommonRolePermission.NOT.getValue())
                    .hrpacCandidatesDetail(CommonRolePermission.ALL.getValue())
                    .build();
            new Role(admin).editRole(customRole);
        });
        openPage(user, CandidateViewPage.class, candidate.getId())
                .checkCandidateFio(candidate.getName());
        openPage(CandidateViewPage.class, candidateByAdmin.getId())
                .checkCandidateFio(candidateByAdmin.getName());
    }

    @Test
    @AllureId("53737")
    @DisplayName("ТК7. Просмотр кандидата. Доступ \"Все\"+ Указан в поле вакансии")
    public void allRecruiterNotInstalled() {
        step("Подготовка роли", () -> {
            new CandidateVacancyApi(user).addCandidateToVacancy(candidateWithVacancy.getId(), vacancy.getId());
            new CandidateVacancyApi(admin).addCandidateToVacancy(candidateWithAdminVacancy.getId(), vacancyByAdmin.getId());
            EditRoleRequestModel customRole = EditRoleRequestModel.builder()
                    .record(roleId)
                    .returnRecord(roleId)
                    .hrpacCandidatesList(CommonRolePermission.ALL.getValue())
                    .hrpacCandidatesDetail(CommonRolePermission.ALL.getValue())
                    .build();
            new Role(admin).editRole(roleId, customRole, "custom_role[HRPAC_CANDIDATES][detail][]", ParticipantVacancyPermission.ASSIGNED_USER_NAME.getValue());
        });
        openPage(user, CandidateViewPage.class, candidate.getId())
                .checkCandidateFio(candidate.getName());
        openPage(CandidateViewPage.class, candidateByAdmin.getId())
                .checkCandidateFio(candidateByAdmin.getName());
    }

    @Test
    @AllureId("53738")
    @DisplayName("ТК8. Просмотр кандидата. Доступ \"Создатель\"+ Указан в поле вакансии")
    public void createdRecruiter() {
        step("Подготовка роли", () -> {
            new CandidateVacancyApi(user).addCandidateToVacancy(candidateWithVacancy.getId(), vacancy.getId());
            new CandidateVacancyApi(admin).addCandidateToVacancy(candidateWithAdminVacancy.getId(), vacancyByAdmin.getId());
            EditRoleRequestModel customRole = EditRoleRequestModel.builder()
                    .record(roleId)
                    .returnRecord(roleId)
                    .hrpacCandidatesList(CommonRolePermission.ALL.getValue())
                    .hrpacCandidatesDetail(CommonRolePermission.CREATOR.getValue())
                    .build();
            new Role(admin).editRole(roleId, customRole, "custom_role[HRPAC_CANDIDATES][detail][]", ParticipantVacancyPermission.ASSIGNED_USER_NAME.getValue());
        });
        openPage(user, CandidateViewPage.class, candidateWithVacancy.getId())
                .checkCandidateFio(candidateWithVacancy.getName());
        openPage(CandidateViewPage.class, candidateByAdmin.getId());
        new Alert().checkText(textAlert);
    }

    @Ui
    @Nested
    @Epic("Ролевая модель")
    @Feature("Права для кандидатов")
    @DisplayName("Просмотр кандидата")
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
        @AllureId("1074")
        @DisplayName("ТК5. Просмотр кандидата. Доступ \"Рекрутер\" и \"Дополнительные рекрутеры\"")
        public void accessToViewCandidateWhereUserIsRecruiter() {
            step("Подготовка роли", () -> {
                EditRoleRequestModel customRole = EditRoleRequestModel.builder()
                        .record(roleId)
                        .returnRecord(roleId)
                        .hrpacCandidatesDetail(ParticipantVacancyPermission.ASSIGNED_USER_NAME.getValue())
                        .hrpacCandidatesAccessToStages(AccessToStagesPermission.ADDED.getIdStage())
                        .build();
                new Role(admin).editRole(roleId, customRole, "custom_role[HRPAC_CANDIDATES][detail][]", ParticipantVacancyPermission.ADDITIONAL_ASSIGNED_IDS.getValue());
            });
            step("Проверить просмотр кандидата, который прикреплен к вакансии,где пользователь указан как рекрутер", () ->
                    openPage(user, CandidateViewPage.class, candidateWithVacancy.getId())
                            .checkCandidateFio(candidateWithVacancy.getName()));
            step("Проверить просмотр кандидата, который прикреплен к вакансии,где пользователь указан как доп. рекрутерь", () ->
                    openPage(CandidateViewPage.class, candidateWithVacancyWhereUserIsAddRecruiter.getId())
                            .checkCandidateFio(candidateWithVacancyWhereUserIsAddRecruiter.getName()));
            step("Проверить просмотр кандидата, который не прикреплен к вакансиям", () -> {
                openPage(CandidateViewPage.class, candidate.getId());
                new Alert().checkText(textAlert);
                refreshPage();
                page(CandidatePage.class)
                        .checkCandidateTable(true);
            });
            step("Проверить просмотр кандидата, который прикреплен к вакансии,где пользователь не указан ни как рекрутер, ни как доп. рекрутер", () -> {
                openPage(CandidateViewPage.class, candidateWithAdminVacancy.getId());
                new Alert().checkText(textAlert);
                refreshPage();
                page(CandidatePage.class)
                        .checkCandidateTable(true);
            });
        }
    }
}
