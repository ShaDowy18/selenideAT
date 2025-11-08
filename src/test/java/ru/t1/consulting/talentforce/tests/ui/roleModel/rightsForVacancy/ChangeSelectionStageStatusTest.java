package ru.t1.consulting.talentforce.tests.ui.roleModel.rightsForVacancy;

import io.qameta.allure.*;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import ru.t1.consulting.talentforce.api.schema.role.request.EditRoleRequestModel;
import ru.t1.consulting.talentforce.api.schema.rolesPermissions.CommonRolePermission;
import ru.t1.consulting.talentforce.api.schema.rolesPermissions.ParticipantVacancyPermission;
import ru.t1.consulting.talentforce.api.service.administration.Role;
import ru.t1.consulting.talentforce.db.model.CandidateModel;
import ru.t1.consulting.talentforce.db.model.UserModel;
import ru.t1.consulting.talentforce.db.model.VacancyModel;
import ru.t1.consulting.talentforce.pages.candidates.CandidateViewPage;
import ru.t1.consulting.talentforce.pages.elements.tabs.candidates.SelectionStageCandidateTab;
import ru.t1.consulting.talentforce.tests.BaseTest;
import ru.t1.consulting.talentforce.utils.annotation.Priority;
import ru.t1.consulting.talentforce.utils.annotation.PriorityLevel;
import ru.t1.consulting.talentforce.utils.annotation.Ui;

import static io.qameta.allure.Allure.step;
import static ru.t1.consulting.talentforce.steps.LoginSteps.openPage;
import static ru.t1.consulting.talentforce.testdata.entitiesManager.CandidateManager.SelectionStage.CUSTOMER_RESUME;


@Ui
@Owner("slavrentev")
@TmsLink("HRCRM-13738")
@Priority(PriorityLevel.HIGH)
@Epic("Ролевая модель")
@Feature("Права для вакансий")
@DisplayName("Смена статуса этапа подбора кандидата")
public class ChangeSelectionStageStatusTest extends BaseTest {

    private UserModel admin;
    private UserModel user;
    private String roleId;
    private VacancyModel vacancy;
    private VacancyModel vacancyWithCreator;
    private VacancyModel vacancyWithRecruiter;
    private CandidateModel candidate;
    private CandidateViewPage candidateViewPage;

    @BeforeEach
    public void setUp() {
        admin = userManager.createAdmin();
        roleId = userManager.createRole("stage_status_change");
        new Role(admin).editRole(roleId);
        user = userManager.createUser(roleId);
        candidate = candidateManager.createCandidate();
        vacancy = vacancyManager.createVacancy();
        candidateManager.addCandidateToVacancy(candidate, vacancy);
        candidateViewPage = openPage(user, CandidateViewPage.class, candidate.getId());
    }

    @AfterEach
    public void cleanUp() {
        candidateManager.deleteCandidate(candidate);
        userManager.deleteRole(roleId);
        vacancyManager.deleteVacancy(vacancy);
        userManager.deleteUser(user);
        userManager.deleteUser(admin);
    }

    @Test
    @AllureId("25630")
    @DisplayName("ТК1. Смена статуса этапа подбора. Доступ «Все»")
    public void changeSelectionStageAccessAll() {
        step("Подготовка данных", () -> {
            EditRoleRequestModel recruiter = EditRoleRequestModel.builder()
                    .record(roleId)
                    .returnRecord(roleId)
                    .hrpacVacancyChangeSelectionStageStatus(CommonRolePermission.ALL.getValue())
                    .build();
            new Role(admin).editRole(roleId, recruiter);
        });
        candidateViewPage
                .openSelectionStagesPanel()
                .openStagesOnVacancy(vacancy)
                .goToStage(CUSTOMER_RESUME, SelectionStageCandidateTab.StageBlock.class)
                .checkCurrentStatus(CUSTOMER_RESUME, "Отправлено на согласование");
    }

    @Test
    @AllureId("25631")
    @DisplayName("ТК2. Смена статуса этапа подбора. Доступ «Не установлено»")
    public void changeSelectionStageAccessNotInstalled() {
        step("Подготовка данных", () -> {
            EditRoleRequestModel recruiter = EditRoleRequestModel.builder()
                    .record(roleId)
                    .returnRecord(roleId)
                    .hrpacVacancyChangeSelectionStageStatus(CommonRolePermission.NOT_INSTALLED.getValue())
                    .build();
            new Role(admin).editRole(roleId, recruiter);
        });
        candidateViewPage
                .openSelectionStagesPanel()
                .openStagesOnVacancy(vacancy)
                .goToStage(CUSTOMER_RESUME, SelectionStageCandidateTab.StageBlock.class).checkStatusVisible(CUSTOMER_RESUME, false);
    }

    @Test
    @AllureId("25632")
    @DisplayName("ТК3. Смена статуса этапа подбора. Доступ «Нет»")
    public void changeSelectionStageAccessNot() {
        step("Подготовка данных", () -> {
            EditRoleRequestModel recruiter = EditRoleRequestModel.builder()
                    .record(roleId)
                    .returnRecord(roleId)
                    .hrpacVacancyChangeSelectionStageStatus(CommonRolePermission.NOT.getValue())
                    .build();
            new Role(admin).editRole(roleId, recruiter);
        });
        candidateViewPage
                .openSelectionStagesPanel()
                .openStagesOnVacancy(vacancy)
                .goToStage(CUSTOMER_RESUME, SelectionStageCandidateTab.StageBlock.class)
                .checkStatusVisible(CUSTOMER_RESUME, false);
    }

    @Test
    @AllureId("25633")
    @DisplayName("ТК4. Смена статуса этапа подбора. Доступ «Создано»")
    public void changeSelectionStageAccessCreator() {
        step("Подготовка данных", () -> {
            vacancyWithCreator = vacancyManager.createVacancy(user);
            candidateManager.addCandidateToVacancy(candidate, vacancyWithCreator);
            EditRoleRequestModel recruiter = EditRoleRequestModel.builder()
                    .record(roleId)
                    .returnRecord(roleId)
                    .hrpacVacancyChangeSelectionStageStatus(ParticipantVacancyPermission.CREATED_BY_NAME.getValue())
                    .build();
            new Role(admin).editRole(roleId, recruiter);
        });
        step("Проверить отображение статуса на вакансии созданной другим пользователем", () ->
                candidateViewPage
                        .openSelectionStagesPanel()
                        .openStagesOnVacancy(vacancy)
                        .goToStage(CUSTOMER_RESUME, SelectionStageCandidateTab.StageBlock.class)
                        .checkStatusVisible(CUSTOMER_RESUME, false)
        );
        step("Проверить отображение статуса на вакансии созданной текущим пользователем", () ->
                openPage(CandidateViewPage.class, candidate.getId())
                        .openSelectionStagesPanel()
                        .openStagesOnVacancy(vacancyWithCreator)
                        .goToStage(CUSTOMER_RESUME, SelectionStageCandidateTab.StageBlock.class)
                        .checkStatusVisible(CUSTOMER_RESUME, true)
        );
    }

    @Test
    @AllureId("25634")
    @DisplayName("ТК5. Смена статуса этапа подбора. Доступ «Рекрутер»")
    public void changeSelectionStageAccessRecruiter() {
        step("Подготовка данных", () -> {
            vacancyWithRecruiter = vacancyManager.createVacancy(user);
            candidateManager.addCandidateToVacancy(candidate, vacancyWithRecruiter);
            EditRoleRequestModel recruiter = EditRoleRequestModel.builder()
                    .record(roleId)
                    .returnRecord(roleId)
                    .hrpacVacancyChangeSelectionStageStatus(ParticipantVacancyPermission.ASSIGNED_USER_NAME.getValue())
                    .build();
            new Role(admin).editRole(roleId, recruiter);
        });
        step("Проверить отображение статуса на вакансии в которой рекрутер другой пользователь", () ->
                candidateViewPage
                        .openSelectionStagesPanel()
                        .openStagesOnVacancy(vacancy)
                        .goToStage(CUSTOMER_RESUME, SelectionStageCandidateTab.StageBlock.class)
                        .checkStatusVisible(CUSTOMER_RESUME, false)
        );
        step("Проверить отображение статуса на вакансии в которой рекрутер текущий пользователь", () ->
                openPage(CandidateViewPage.class, candidate.getId())
                        .openSelectionStagesPanel()
                        .openStagesOnVacancy(vacancyWithRecruiter)
                        .goToStage(CUSTOMER_RESUME, SelectionStageCandidateTab.StageBlock.class)
                        .checkStatusVisible(CUSTOMER_RESUME, true)
        );
    }
}
