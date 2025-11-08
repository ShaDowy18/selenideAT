package ru.t1.consulting.talentforce.tests.ui.globalSearch;

import io.qameta.allure.AllureId;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import ru.t1.consulting.talentforce.api.schema.role.request.EditRoleRequestModel;
import ru.t1.consulting.talentforce.api.schema.rolesPermissions.AccessToStagesPermission;
import ru.t1.consulting.talentforce.api.schema.rolesPermissions.ParticipantVacancyPermission;
import ru.t1.consulting.talentforce.api.service.administration.Role;
import ru.t1.consulting.talentforce.db.model.CandidateModel;
import ru.t1.consulting.talentforce.db.model.UserModel;
import ru.t1.consulting.talentforce.db.model.VacancyModel;
import ru.t1.consulting.talentforce.pages.HomePage;
import ru.t1.consulting.talentforce.pages.elements.modalwindows.FilterModalWindow;
import ru.t1.consulting.talentforce.pages.elements.table.GlobalSearchTable;
import ru.t1.consulting.talentforce.testdata.entitiesManager.CandidateManager;
import ru.t1.consulting.talentforce.tests.BaseTest;
import ru.t1.consulting.talentforce.utils.annotation.Ui;

import static com.codeborne.selenide.Selenide.page;
import static ru.t1.consulting.talentforce.steps.LoginSteps.openPage;

@Ui
@Epic("Глобальный поиск")
@Feature("Отображение информации")
@DisplayName("Ограничение просмотра")
public class TransitionWithoutStageAccessTest extends BaseTest {

    private UserModel admin;
    private VacancyModel vacancy;
    private CandidateModel candidate;
    private CandidateModel accessCandidate;
    private UserModel user;
    private String roleId;

    @BeforeEach
    public void setUp() {
        roleId = userManager.createRole("check global search Role");
        admin = userManager.createAdmin();
        user = userManager.createUser(roleId);

        candidate = candidateManager.createCandidate();
        accessCandidate = candidateManager.createCandidate();
        vacancy = vacancyManager.createVacancy(user);

        candidateManager.addCandidateToVacancyOnStage(accessCandidate, vacancy, CandidateManager.SelectionStage.ADDED);
        candidateManager.addCandidateToVacancyOnStage(candidate, vacancy, CandidateManager.SelectionStage.PHONE_INTERVIEW);

        EditRoleRequestModel recruiter = EditRoleRequestModel.builder()
                .record(roleId)
                .returnRecord(roleId)
                .hrpacCandidatesDetail(ParticipantVacancyPermission.CREATED_BY_NAME.getValue())
                .hrpacCandidatesList(ParticipantVacancyPermission.CREATED_BY_NAME.getValue())
                .hrpacCandidatesAccessToStages(AccessToStagesPermission.ADDED.getIdStage())
                .build();
        new Role(admin).editRole(roleId, recruiter);
        openPage(user, HomePage.class);
    }

    @AfterEach
    public void cleanUp() {
        userManager.deleteRole(roleId);
        userManager.deleteUser(admin);
        userManager.deleteUser(user);
        candidateManager.deleteCandidate(candidate);
        candidateManager.deleteCandidate(accessCandidate);
        vacancyManager.deleteVacancy(vacancy);
    }

    @Test
    @AllureId("26604")
    @DisplayName("ТК. Скрытие кандидатов из результатов поиска. Ограничение роли - \"Кандидат доступен на этапах\"")
    public void transitionWithoutStageAccess() {
        page(HomePage.class)
                .openNavigationSidebar()
                .search(candidate.getLast_name() + " " + candidate.getFirst_name())
                .checkResultCount();
        openPage(HomePage.class)
                .openNavigationSidebar()
                .search(accessCandidate.getLast_name() + " " + accessCandidate.getFirst_name())
                .checkResultCount(sql.getSQLCandidates()
                        .getCountCandidatesByFilter(FilterModalWindow.CandidateFiller.FULL_NAME,
                                candidate.getLast_name() + " " + candidate.getFirst_name(), true))
                .getResultTable()
                .checkFieldValue(GlobalSearchTable.SearchTableColumns.FULL_NAME, accessCandidate, true);
    }
}
