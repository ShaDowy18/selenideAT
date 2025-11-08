package ru.t1.consulting.talentforce.tests.ui.roleModel.rightsForCandidates;

import io.qameta.allure.AllureId;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.TmsLink;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import ru.t1.consulting.talentforce.api.schema.role.request.EditRoleRequestModel;
import ru.t1.consulting.talentforce.api.schema.rolesPermissions.AccessToStagesPermission;
import ru.t1.consulting.talentforce.api.schema.rolesPermissions.ParticipantVacancyPermission;
import ru.t1.consulting.talentforce.api.service.administration.Role;
import ru.t1.consulting.talentforce.api.service.candidate.CandidateVacancyApi;
import ru.t1.consulting.talentforce.db.model.CandidateModel;
import ru.t1.consulting.talentforce.db.model.UserModel;
import ru.t1.consulting.talentforce.db.model.VacancyModel;
import ru.t1.consulting.talentforce.pages.elements.tabs.vacancy.CandidatesListTab;
import ru.t1.consulting.talentforce.pages.vacancies.VacancyViewPage;
import ru.t1.consulting.talentforce.tests.BaseTest;
import ru.t1.consulting.talentforce.utils.annotation.Priority;
import ru.t1.consulting.talentforce.utils.annotation.PriorityLevel;
import ru.t1.consulting.talentforce.utils.annotation.Ui;

import java.util.List;

import static com.codeborne.selenide.Selenide.page;
import static ru.t1.consulting.talentforce.steps.LoginSteps.openPage;
import static ru.t1.consulting.talentforce.testdata.entitiesManager.CandidateManager.SelectionStage.ADDED;
import static ru.t1.consulting.talentforce.testdata.entitiesManager.CandidateManager.SelectionStage.TEST_TASK;

@Ui
@TmsLink("HRCRM-9498")
@Priority(PriorityLevel.HIGH)
@Epic("Ролевая модель")
@Feature("Права для кандидатов")
@DisplayName("Кандидат доступен на этапах")
public class CandidateAvailableAtStageTest extends BaseTest {

    private UserModel admin;
    private VacancyModel vacancy;
    private CandidateModel candidate;
    private CandidateModel negativeCandidate;
    private UserModel user;
    private String roleId;

    @BeforeEach
    public void setUp() {
        admin = userManager.createAdmin();
        roleId = userManager.createRole("available at stage");
        user = userManager.createUser(roleId);

        candidate = candidateManager.createCandidate();
        negativeCandidate = candidateManager.createCandidate();
        vacancy = vacancyManager.createVacancy(user);
        new CandidateVacancyApi(user).addCandidateToVacancy(candidate.getId(), vacancy.getId());
        new CandidateVacancyApi(user).addCandidateToVacancy(negativeCandidate.getId(), vacancy.getId());
        candidateManager.setStage(negativeCandidate, vacancy, TEST_TASK);

        EditRoleRequestModel recruiter = EditRoleRequestModel.builder()
                .record(roleId)
                .returnRecord(roleId)
                .hrpacCandidatesDetail(ParticipantVacancyPermission.CREATED_BY_NAME.getValue())
                .hrpacCandidatesList(ParticipantVacancyPermission.CREATED_BY_NAME.getValue())
                .hrpacCandidatesAccessToStages(AccessToStagesPermission.ADDED.getIdStage())
                .build();
        new Role(admin).editRole(roleId, recruiter);
    }

    @AfterEach
    public void cleanUp() {
        userManager.deleteRole(roleId);
        userManager.deleteUser(admin);
        userManager.deleteUser(user);
        candidateManager.deleteCandidate(candidate);
        candidateManager.deleteCandidate(negativeCandidate);
        vacancyManager.deleteVacancy(vacancy);
    }

    @Test
    @AllureId("976")
    @DisplayName("ТК. Видимость кандидатов на вакансии. Ограничение роли - \"Кандидат доступен на этапах\"")
    public void massTransferOfCandidatesToStageWithoutAccessToStage() {
        openPage(user, VacancyViewPage.class, vacancy.getId())
                .goToTab(CandidatesListTab.class)
                .checkCandidates(List.of(candidate.getName()));
        page(VacancyViewPage.class)
                .openSelectionStagesPanel()
                .checkStage(ADDED, 1, true)
                .checkStage(TEST_TASK, 1, true);
    }
}
