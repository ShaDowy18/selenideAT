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

import static com.codeborne.selenide.Selenide.page;
import static ru.t1.consulting.talentforce.steps.LoginSteps.openPage;

@Ui
@Owner("atsurupa")
@Priority(PriorityLevel.MEDIUM)
@Epic("Ролевая модель")
@Feature("Массовые действия")
@DisplayName("Отображение кнопок в зависимости от настроек роли")
public class HidingVacancyMassActionsTest extends BaseTest {

    private UserModel user;
    private UserModel admin;
    private String roleId;
    private CandidateModel candidate;
    private VacancyModel vacancy;

    @BeforeEach
    public void createTD() {
        user = userManager.createUser();
        admin = userManager.createAdmin();
        roleId = userManager.createRole("vacancy mass actions");
        EditRoleRequestModel recruiter = EditRoleRequestModel.builder()
                .record(roleId)
                .returnRecord(roleId)
                .hrpacCandidatesApplyFor(CommonRolePermission.NOT.getValue())
                .hrpacCandidatesExportResume(null)
                .hrpacCandidatesSaveResume(null)
                .hrpacVacancyChangeSelectionStage(CommonRolePermission.NOT.getValue())
                .build();
        new Role(admin).editRole(roleId, recruiter);
        userManager.setRole(user, roleId);
        candidate = candidateManager.createCandidate();
        vacancy = vacancyManager.createVacancy(user);
        candidateManager.addCandidateToVacancy(candidate, vacancy);
        openPage(user, VacancyViewPage.class, vacancy.getId());
    }

    @AfterEach
    public void deleteTD() {
        userManager.deleteRole(roleId);
        userManager.deleteUser(user);
        userManager.deleteUser(admin);
        candidateManager.deleteCandidate(candidate);
        vacancyManager.deleteVacancy(vacancy);
    }


    @Test
    @AllureId("1409")
    @DisplayName("ТК1. Отсутствие кнопки Массовые действия  в модуле вакансии")
    public void vacancyMassAction() {
        page(VacancyViewPage.class)
                .goToTab(CandidatesListTab.class)
                .checkMassActionButton(false);
    }
}
