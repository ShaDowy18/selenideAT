package ru.t1.consulting.talentforce.tests.ui.roleModel.pairedChecks;

import io.qameta.allure.AllureId;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.TmsLink;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import ru.t1.consulting.talentforce.api.schema.role.request.EditRoleRequestModel;
import ru.t1.consulting.talentforce.api.schema.rolesPermissions.AccessToStagesPermission;
import ru.t1.consulting.talentforce.api.service.administration.Role;
import ru.t1.consulting.talentforce.api.service.candidate.CandidateVacancyApi;
import ru.t1.consulting.talentforce.db.model.CandidateModel;
import ru.t1.consulting.talentforce.db.model.UserModel;
import ru.t1.consulting.talentforce.db.model.VacancyModel;
import ru.t1.consulting.talentforce.pages.elements.table.CandidateTable;
import ru.t1.consulting.talentforce.pages.elements.tabs.vacancy.CandidatesListTab;
import ru.t1.consulting.talentforce.pages.vacancies.VacancyAttachmentPage;
import ru.t1.consulting.talentforce.pages.vacancies.VacancyViewPage;
import ru.t1.consulting.talentforce.tests.BaseTest;
import ru.t1.consulting.talentforce.utils.annotation.Ui;

import java.util.List;

import static ru.t1.consulting.talentforce.api.schema.rolesPermissions.ParticipantVacancyPermission.ASSIGNED_USER_NAME;
import static ru.t1.consulting.talentforce.steps.LoginSteps.openPage;
import static ru.t1.consulting.talentforce.testdata.entitiesManager.CandidateManager.SelectionStage.ADDED;
import static ru.t1.consulting.talentforce.testdata.entitiesManager.CandidateManager.SelectionStage.TEST_TASK;

@Ui
@TmsLink("HRCRM-13765")
@Epic("Ролевая модель")
@Feature("Парные проверки")
@DisplayName("Доступность кандидата на этапах")
public class CandidateAvailableAtStageTest extends BaseTest {

    private static UserModel admin;
    private static VacancyModel vacancy;
    private static VacancyModel secondVacancy;
    private static CandidateModel candidate;
    private static CandidateModel secondCandidate;
    private static CandidateModel negativeCandidate;
    private static UserModel user;
    private static String roleId;

    @BeforeAll
    public static void setUp() {
        admin = userManager.createAdmin();
        roleId = userManager.createRole("Paired available at stage");
        new Role(admin).editRole(roleId);
        user = userManager.createUser(roleId);

        candidate = candidateManager.createCandidate(user);
        secondCandidate = candidateManager.createCandidate(user);
        negativeCandidate = candidateManager.createCandidate();
        vacancy = vacancyManager.createVacancy(user);
        secondVacancy = vacancyManager.createVacancy(user);
        new CandidateVacancyApi(user).addCandidateToVacancy(candidate.getId(), vacancy.getId());
        new CandidateVacancyApi(user).addCandidateToVacancy(secondCandidate.getId(), vacancy.getId());
        new CandidateVacancyApi(user).addCandidateToVacancy(negativeCandidate.getId(), vacancy.getId());
        candidateManager.setStage(negativeCandidate, vacancy, TEST_TASK);

        EditRoleRequestModel recruiter = EditRoleRequestModel.builder()
                .record(roleId)
                .returnRecord(roleId)
                .hrpacCandidatesList(ASSIGNED_USER_NAME.getValue())
                .hrpacCandidatesAccessToStages(AccessToStagesPermission.ADDED.getIdStage())
                .build();
        new Role(admin).editRole(roleId, recruiter);
    }

    @AfterAll
    public static void cleanUp() {
        new Role(admin).deleteRole(roleId);
        vacancyManager.deleteVacancy(vacancy);
        candidateManager.deleteCandidate(candidate);
        candidateManager.deleteCandidate(secondCandidate);
        candidateManager.deleteCandidate(negativeCandidate);
        userManager.deleteUser(user);
        userManager.deleteUser(admin);
    }

    @Test
    @AllureId("1018")
    @DisplayName("ТК1. Отображение прикрепленных кандидатов в вакансии")
    public void shouldDisplayAttachedCandidatesInVacancy() {
        openPage(user, VacancyViewPage.class, vacancy.getId())
                .goToTab(CandidatesListTab.class)
                .checkCandidates(List.of(candidate.getName(), secondCandidate.getName()));
    }

    @Test
    @AllureId("1017")
    @DisplayName("ТК2. Список кандидатов")
    public void candidateList() {
        openPage(user, VacancyViewPage.class, vacancy.getId())
                .goToTab(CandidatesListTab.class)
                .checkCandidates(List.of(candidate.getName(), secondCandidate.getName()))
                .getCandidateTable()
                .checkListValues(CandidateTable.CandidateTableColumns.STAGE, List.of(ADDED.getName(), ADDED.getName()));
    }

    @Test
    @AllureId("1015")
    @DisplayName("ТК3. Поп-ап прикрепления кандидата к вакансии")
    public void attachCandidatePopupAppears() {
        openPage(user, VacancyViewPage.class, secondVacancy.getId())
                .clickButton(VacancyViewPage.VacancyButton.ATTACH_CANDIDATE_BUTTON, VacancyAttachmentPage.class)
                .getCandidateTable()
                .checkListValues(CandidateTable.CandidateTableColumns.FULL_NAME, List.of(candidate.getName(), secondCandidate.getName()));
    }
}
