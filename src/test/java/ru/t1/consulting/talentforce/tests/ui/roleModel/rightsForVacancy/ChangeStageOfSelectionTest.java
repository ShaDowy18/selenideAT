package ru.t1.consulting.talentforce.tests.ui.roleModel.rightsForVacancy;

import io.qameta.allure.*;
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
import ru.t1.consulting.talentforce.pages.elements.Alert;
import ru.t1.consulting.talentforce.pages.elements.tabs.candidates.SelectionStageCandidateTab;
import ru.t1.consulting.talentforce.pages.elements.tabs.vacancy.CandidatesListTab;
import ru.t1.consulting.talentforce.pages.vacancies.VacancyViewPage;
import ru.t1.consulting.talentforce.tests.BaseTest;
import ru.t1.consulting.talentforce.utils.annotation.Priority;
import ru.t1.consulting.talentforce.utils.annotation.PriorityLevel;
import ru.t1.consulting.talentforce.utils.annotation.Ui;

import static com.codeborne.selenide.Selenide.page;
import static io.qameta.allure.Allure.step;
import static ru.t1.consulting.talentforce.pages.candidates.CandidatePage.CandidateListButton.MASS_ACTION;
import static ru.t1.consulting.talentforce.steps.LoginSteps.openPage;
import static ru.t1.consulting.talentforce.testdata.entitiesManager.CandidateManager.SelectionStage.CUSTOMER_RESUME;
import static ru.t1.consulting.talentforce.testdata.entitiesManager.VacancyManager.VacancyStatus.OPEN;

@Ui
@Owner("atsurupa")
@TmsLink("HRCRM-9459")
@Priority(PriorityLevel.MEDIUM)
@Epic("Ролевая модель")
@Feature("Права для вакансий")
@DisplayName("Смена этапа подбора кандидата")
public class ChangeStageOfSelectionTest extends BaseTest {

    private UserModel admin;
    private UserModel user;
    private String roleId;
    private VacancyModel vacancy;
    private VacancyModel vacancyByAdmin;
    private VacancyModel addRecruiterVacancy;
    private CandidateModel candidate;


    @BeforeEach
    @Step("Подготовка тестовых данных")
    public void setUp() {
        admin = userManager.createAdmin();
        roleId = userManager.createRole("Access to change stage");
        new Role(admin).editRole(roleId);
        user = userManager.createUser(roleId);
        candidate = candidateManager.createCandidate();
        vacancy = vacancyManager.createVacancy(user);
        vacancyByAdmin = vacancyManager.createVacancy(OPEN, admin, 1);
        new CandidateVacancyApi(user).addCandidateToVacancy(candidate.getId(), vacancy.getId());
        new CandidateVacancyApi(admin).addCandidateToVacancy(candidate.getId(), vacancyByAdmin.getId());
    }

    @AfterEach
    @Step("Удаление тестовых данных")
    public void cleanUp() {
        userManager.deleteRole(roleId);
        userManager.deleteUser(admin);
        userManager.deleteUser(user);
        candidateManager.deleteCandidate(candidate);
        vacancyManager.deleteVacancy(vacancy);
        vacancyManager.deleteVacancy(vacancyByAdmin);
    }

    @Test
    @AllureId("1057")
    @DisplayName("ТК1. Смена этапа подбора. Доступ \"Все\"")
    public void accessToChangeStageOfSelectionAllVacancy() {
        step("Проверить смену этапа подбора на вакансии, где пользователь указан как рекрутер", () ->
                openPage(user, CandidateViewPage.class, candidate.getId())
                        .openSelectionStagesPanel()
                        .openStagesOnVacancy(vacancy)
                        .goToStage(CUSTOMER_RESUME, SelectionStageCandidateTab.StageBlock.class)
                        .checkCurrentStage(CUSTOMER_RESUME));
        step("Проверить смену этапа подбора на вакансии, где пользователь указан не как рекрутер, создатель и пр.", () ->
                openPage(CandidateViewPage.class, candidate.getId())
                        .openSelectionStagesPanel()
                        .openStagesOnVacancy(vacancyByAdmin)
                        .goToStage(CUSTOMER_RESUME, SelectionStageCandidateTab.StageBlock.class)
                        .checkCurrentStage(CUSTOMER_RESUME));
    }

    @Test
    @AllureId("1058")
    @DisplayName("ТК2. Смена этапа подбора. Доступ \"Нет\"")
    public void accessToChangeStageOfSelectionNonVacancy() {
        step("Подготовка ТД", () -> {
            EditRoleRequestModel recruiter = EditRoleRequestModel.builder()
                    .record(roleId)
                    .returnRecord(roleId)
                    .hrpacVacancyChangeSelectionStage(CommonRolePermission.NOT.getValue())
                    .hrpacVacancyList(CommonRolePermission.ALL.getValue())
                    .build();
            new Role(admin).editRole(roleId, recruiter);
        });
        step("Проверить смену этапа подбора на вакансии, где пользователь указан как рекрутер", () -> {
            openPage(user, CandidateViewPage.class, candidate.getId())
                    .openSelectionStagesPanel()
                    .openStagesOnVacancy(vacancy)
                    .goToStage(CUSTOMER_RESUME, SelectionStageCandidateTab.StageBlock.class);
            new Alert()
                    .checkStatus(false)
                    .checkText("У Вас нет доступа к данному действию. " +
                            "Свяжитесь с вашим системным администратором для получения соответствующих прав.");
        });
        step("Проверить смену этапа подбора на вакансии, где пользователь указан не как рекрутер, создатель и пр.", () -> {
            openPage(CandidateViewPage.class, candidate.getId())
                    .openSelectionStagesPanel()
                    .openStagesOnVacancy(vacancyByAdmin)
                    .goToStage(CUSTOMER_RESUME, SelectionStageCandidateTab.StageBlock.class);
            new Alert()
                    .checkStatus(false)
                    .checkText("У Вас нет доступа к данному действию. " +
                            "Свяжитесь с вашим системным администратором для получения соответствующих прав.");
        });
    }

    @Test
    @AllureId("1059")
    @DisplayName("ТК3. Смена этапа подбора. Доступ \"Создано\"")
    public void accessTChangeStageOfSelectionCreatedVacancy() {
        step("Подготовка ТД", () -> {
            EditRoleRequestModel recruiter = EditRoleRequestModel.builder()
                    .record(roleId)
                    .returnRecord(roleId)
                    .hrpacVacancyChangeSelectionStage(ParticipantVacancyPermission.CREATED_BY_NAME.getValue())
                    .hrpacVacancyList(CommonRolePermission.ALL.getValue())
                    .build();
            new Role(admin).editRole(roleId, recruiter);
        });
        step("Проверить смену этапа подбора на вакансии, где пользователь указан как создатель", () ->
                openPage(user, CandidateViewPage.class, candidate.getId())
                        .openSelectionStagesPanel()
                        .openStagesOnVacancy(vacancy)
                        .goToStage(CUSTOMER_RESUME, SelectionStageCandidateTab.StageBlock.class)
                        .checkCurrentStage(CUSTOMER_RESUME));
        step("Проверить смену этапа подбора на вакансии, где пользователь НЕ указан как создатель", () -> {
            openPage(CandidateViewPage.class, candidate.getId())
                    .openSelectionStagesPanel()
                    .openStagesOnVacancy(vacancyByAdmin)
                    .goToStage(CUSTOMER_RESUME, SelectionStageCandidateTab.StageBlock.class);
            new Alert()
                    .checkStatus(false)
                    .checkText("У Вас нет доступа к данному действию. " +
                            "Свяжитесь с вашим системным администратором для получения соответствующих прав.");
        });
    }

    @Test
    @AllureId("975")
    @DisplayName("ТК5. Массовая смена этапа. Ограничение роли - \"Нет доступа\"")
    public void massTransferOfCandidatesToStageWithoutAccessRights() {
        step("Подготовка ТД", () -> {
            EditRoleRequestModel recruiter = EditRoleRequestModel.builder()
                    .record(roleId)
                    .returnRecord(roleId)
                    .hrpacVacancyChangeSelectionStage(CommonRolePermission.NOT.getValue())
                    .build();
            new Role(admin).editRole(roleId, recruiter);
        });
        openPage(user, VacancyViewPage.class, vacancy.getId())
                .goToTab(CandidatesListTab.class)
                .clickButton(MASS_ACTION)
                .getCandidateTable()
                .selectRow(candidate.getName());
        page(CandidatesListTab.class)
                .clickMassActionButton()
                .checkMassActionItemMenu("Прикрепить к вакансии", true)
                .checkMassActionItemMenu("Сменить этап подбора", false);
    }

    @Ui
    @Nested
    @Epic("Ролевая модель")
    @Feature("Права для вакансий")
    @DisplayName("Смена этапа подбора кандидата")
    class UserIsRecruiter {

        @BeforeEach
        public void createTD() {
            addRecruiterVacancy = vacancyManager.createVacancy(OPEN, admin, 1);
            vacancyManager.addAdditionalRecruiters(addRecruiterVacancy.getId(), user.getId());
            new CandidateVacancyApi(user).addCandidateToVacancy(candidate.getId(), addRecruiterVacancy.getId());
        }

        @AfterEach
        public void cleanUp() {
            vacancyManager.deleteVacancy(addRecruiterVacancy);
        }

        @Test
        @AllureId("1060")
        @DisplayName("ТК4. Смена этапа подбора. Доступ \"Рекрутер\" и \"Дополнительные рекрутеры\"")
        public void accessToChangeStageOfSelectionVacancyWhereUserIsRecruiter() {
            step("Подготовка ТД", () -> {
                EditRoleRequestModel recruiter = EditRoleRequestModel.builder()
                        .record(roleId)
                        .returnRecord(roleId)
                        .hrpacVacancyChangeSelectionStage(ParticipantVacancyPermission.ASSIGNED_USER_NAME.getValue())
                        .hrpacVacancyList(CommonRolePermission.ALL.getValue())
                        .build();
                new Role(admin).editRole(roleId, recruiter, "custom_role[HRPAC_VACANCY][change_selection_stage][]", ParticipantVacancyPermission.ADDITIONAL_ASSIGNED_IDS.getValue());
            });
            step("Проверить смену этапа подбора на вакансии, где пользователь указан как рекрутер", () ->
                    openPage(user, CandidateViewPage.class, candidate.getId())
                            .openSelectionStagesPanel()
                            .openStagesOnVacancy(vacancy)
                            .goToStage(CUSTOMER_RESUME, SelectionStageCandidateTab.StageBlock.class)
                            .checkCurrentStage(CUSTOMER_RESUME));

            step("Проверить смену этапа подбора на вакансии, где пользователь указан как доп. рекрутер", () ->
                    openPage(CandidateViewPage.class, candidate.getId())
                            .openSelectionStagesPanel()
                            .openStagesOnVacancy(addRecruiterVacancy)
                            .goToStage(CUSTOMER_RESUME, SelectionStageCandidateTab.StageBlock.class)
                            .checkCurrentStage(CUSTOMER_RESUME)
                            .closeStageBlock());

            step("Проверить смену этапа подбора на вакансии, где пользователь не указан ни как рекрутер, ни как доп. рекрутер", () -> {
                openPage(CandidateViewPage.class, candidate.getId())
                        .openSelectionStagesPanel()
                        .openStagesOnVacancy(vacancyByAdmin)
                        .goToStage(CUSTOMER_RESUME, SelectionStageCandidateTab.StageBlock.class);
                new Alert()
                        .checkStatus(false)
                        .checkText("У Вас нет доступа к данному действию. " +
                                "Свяжитесь с вашим системным администратором для получения соответствующих прав.");
            });
        }
    }
}
