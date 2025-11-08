package ru.t1.consulting.talentforce.tests.ui.roleModel.rightsForVacancy;

import io.qameta.allure.*;
import org.junit.jupiter.api.*;
import ru.t1.consulting.talentforce.api.schema.role.request.EditRoleRequestModel;
import ru.t1.consulting.talentforce.api.schema.rolesPermissions.CommonRolePermission;
import ru.t1.consulting.talentforce.api.service.administration.Role;
import ru.t1.consulting.talentforce.db.model.CandidateModel;
import ru.t1.consulting.talentforce.db.model.UserModel;
import ru.t1.consulting.talentforce.db.model.VacancyModel;
import ru.t1.consulting.talentforce.pages.vacancies.VacancyViewPage;
import ru.t1.consulting.talentforce.tests.BaseTest;
import ru.t1.consulting.talentforce.utils.annotation.Priority;
import ru.t1.consulting.talentforce.utils.annotation.PriorityLevel;
import ru.t1.consulting.talentforce.utils.annotation.Ui;

import static io.qameta.allure.Allure.step;
import static ru.t1.consulting.talentforce.pages.vacancies.VacancyViewPage.VacancyButton.ATTACH_CANDIDATE_BUTTON;
import static ru.t1.consulting.talentforce.steps.LoginSteps.openPage;

@Ui
@Owner("atsurupa")
@TmsLink("HRCRM-9342")
@Priority(PriorityLevel.HIGH)
@Epic("Ролевая модель")
@Feature("Права для вакансий")
@DisplayName("Прикрепить кандидата")
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
public class AttachToVacancyTest extends BaseTest {

    private UserModel admin;
    private UserModel user;
    private String roleId;
    private VacancyModel vacancy;
    private CandidateModel candidate1;
    private CandidateModel candidate2;

    @BeforeEach
    @Step("Подготовка тестовых данных")
    public void setUp() {
        admin = userManager.createAdmin();
        roleId = userManager.createRole("Access to attach to vacancy");
        new Role(admin).editRole(roleId);
        user = userManager.createUser(roleId);
        candidate1 = candidateManager.createCandidate();
        candidate2 = candidateManager.createCandidate();
        vacancy = vacancyManager.createVacancy();
    }

    @AfterEach
    @Step("Удаление тестовых данных")
    public void cleanUp() {
        userManager.deleteRole(roleId);
        userManager.deleteUser(admin);
        userManager.deleteUser(user);
        candidateManager.deleteCandidate(candidate1);
        candidateManager.deleteCandidate(candidate2);
        vacancyManager.deleteVacancy(vacancy);
    }

    @Test
    @AllureId("1061")
    @DisplayName("ТК1. Проверка доступа к прикреплению кандидата к вакансии")
    public void accessToAttachToVacancy() {
        openPage(user, VacancyViewPage.class, vacancy.getId())
                .checkButtonVisible(ATTACH_CANDIDATE_BUTTON, true);
    }

    @Test
    @AllureId("1244")
    @DisplayName("ТК2. Проверка отсутствия доступа к прикреплению кандидата к вакансии")
    public void absenceOfAccessToAttachToVacancy() {
        step("Подготовка ТД", () -> {
            EditRoleRequestModel recruiter = EditRoleRequestModel.builder()
                    .record(roleId)
                    .returnRecord(roleId)
                    .hrpacVacancyPickCandidate(CommonRolePermission.NOT.getValue())
                    .build();
            new Role(admin).editRole(roleId, recruiter);
        });
        openPage(user, VacancyViewPage.class, vacancy.getId())
                .checkButtonVisible(ATTACH_CANDIDATE_BUTTON, false);
    }
}