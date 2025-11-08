package ru.t1.consulting.talentforce.tests.ui.roleModel.rightsForCandidates;

import io.qameta.allure.*;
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
import ru.t1.consulting.talentforce.pages.candidates.CandidateViewPage;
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
@Feature("Права для кандидатов")
@DisplayName("Вакансии на рассмотрении")
public class SelectionStagesWhenNoAccessToListVacancyTest extends BaseTest {

    private UserModel user;
    private String roleId;
    private UserModel admin;
    private VacancyModel vacancy;
    private CandidateModel candidate;
    private VacancyModel vacancy2;

    @BeforeEach
    @Step("Подготовка тестовых данных")
    public void setUp() {
        admin = userManager.createAdmin();
        roleId = userManager.createRole("Access to view vacancy list for AT-1365");
        EditRoleRequestModel recruiter = EditRoleRequestModel.builder()
                .record(roleId)
                .returnRecord(roleId)
                .hrpacVacancyList(CommonRolePermission.NOT.getValue())
                .build();
        new Role(admin).editRole(roleId, recruiter);
        user = userManager.createUser(roleId);
        vacancy = vacancyManager.createVacancy(user);
        vacancy2 = vacancyManager.createVacancy(user);
        candidate = candidateManager.createCandidate();
        candidateManager.addCandidateToVacancy(candidate, vacancy);
        candidateManager.addCandidateToVacancy(candidate, vacancy2);
        openPage(user, CandidateViewPage.class, candidate.getId());
    }

    @AfterEach
    @Step("Удаление тестовых данных")
    public void cleanUp() {
        userManager.deleteRole(roleId);
        userManager.deleteUser(admin);
        userManager.deleteUser(user);
        candidateManager.deleteCandidate(candidate);
        vacancyManager.deleteVacancy(vacancy);
        vacancyManager.deleteVacancy(vacancy2);
    }

    @Test
    @AllureId("1365")
    @DisplayName("ТК. Кандидат привязан к вакансиям. В роли нет доступа к списку вакансий")
    public void accessToViewNonVacancyList() {
        page(CandidateViewPage.class)
                .openSelectionStagesPanel()
                .checkNoAccessToVacancyList();
    }

}
