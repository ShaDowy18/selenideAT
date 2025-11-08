package ru.t1.consulting.talentforce.tests.ui.roleModel.massActions;

import io.qameta.allure.AllureId;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Owner;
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
import ru.t1.consulting.talentforce.pages.elements.tabs.vacancy.CandidatesListTab;
import ru.t1.consulting.talentforce.pages.vacancies.VacancyViewPage;
import ru.t1.consulting.talentforce.tests.BaseTest;
import ru.t1.consulting.talentforce.utils.annotation.Priority;
import ru.t1.consulting.talentforce.utils.annotation.PriorityLevel;
import ru.t1.consulting.talentforce.utils.annotation.Ui;

import java.util.List;

import static com.codeborne.selenide.Selenide.page;
import static ru.t1.consulting.talentforce.pages.candidates.CandidatePage.CandidateListButton.MASS_ACTION;
import static ru.t1.consulting.talentforce.pages.elements.table.VacancyTable.VacancyTableColumns.TITLE;
import static ru.t1.consulting.talentforce.steps.LoginSteps.openPage;
import static ru.t1.consulting.talentforce.testdata.entitiesManager.VacancyManager.VacancyStatus.OPEN;

@Ui
@Owner("atsurupa")
@Priority(PriorityLevel.MEDIUM)
@Epic("Ролевая модель")
@Feature("Массовые действия")
@DisplayName("Массовые действия при ограничениях в ролях")
public class MassAttachToVacancyTest extends BaseTest {

    private UserModel user;
    private UserModel admin;
    private String roleId;
    private CandidateModel candidate;
    private CandidateModel candidate2;
    private VacancyModel vacancy;
    private VacancyModel addRecruiterVacancy;

    @BeforeEach
    public void createTD() {
        user = userManager.createUser();
        admin = userManager.createAdmin();
        roleId = userManager.createRole("mass attach to vacancy");
        EditRoleRequestModel recruiter = EditRoleRequestModel.builder()
                .record(roleId)
                .returnRecord(roleId)
                .hrpacCandidatesApplyFor(ParticipantVacancyPermission.ADDITIONAL_ASSIGNED_IDS.getValue())
                .hrpacVacancyList(CommonRolePermission.ALL.getValue())
                .build();
        new Role(admin).editRole(roleId, recruiter);
        userManager.setRole(user, roleId);

        candidate = candidateManager.createCandidate();
        candidate2 = candidateManager.createCandidate();
        vacancy = vacancyManager.createVacancy();
        candidateManager.addCandidateToVacancy(candidate, vacancy);
        candidateManager.addCandidateToVacancy(candidate2, vacancy);
        addRecruiterVacancy = vacancyManager.createVacancy(OPEN, admin, 1);
        vacancyManager.addAdditionalRecruiters(addRecruiterVacancy.getId(), user.getId());
        vacancyManager.addAdditionalRecruiters(vacancy.getId(), user.getId());
        openPage(user, VacancyViewPage.class, vacancy.getId());
    }

    @AfterEach
    public void cleanUp() {
        userManager.deleteRole(roleId);
        userManager.deleteUser(user);
        userManager.deleteUser(admin);
        candidateManager.deleteCandidate(candidate);
        candidateManager.deleteCandidate(candidate2);
        vacancyManager.deleteVacancy(vacancy);
        vacancyManager.deleteVacancy(addRecruiterVacancy);
    }

    @Test
    @AllureId("1406")
    @DisplayName("ТК. Массовое прикрепление к вакансии. Доступ \"Рекрутер\" и \"Дополнительные рекрутеры\"")
    public void massAttachToVacancyWhereUserIsRecruiter() {
        page(VacancyViewPage.class)
                .goToTab(CandidatesListTab.class)
                .clickButton(MASS_ACTION)
                .getCandidateTable()
                .selectAll();
        page(CandidatesListTab.class)
                .attachToVacancy()
                .getVacancyTable()
                .checkListValues(TITLE, List.of(addRecruiterVacancy.getName()));
    }
}
