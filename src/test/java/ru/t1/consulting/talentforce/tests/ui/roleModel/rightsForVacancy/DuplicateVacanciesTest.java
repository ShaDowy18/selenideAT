package ru.t1.consulting.talentforce.tests.ui.roleModel.rightsForVacancy;

import io.qameta.allure.*;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import ru.t1.consulting.talentforce.api.schema.role.request.EditRoleRequestModel;
import ru.t1.consulting.talentforce.api.schema.rolesPermissions.CommonRolePermission;
import ru.t1.consulting.talentforce.api.service.administration.Role;
import ru.t1.consulting.talentforce.db.model.UserModel;
import ru.t1.consulting.talentforce.db.model.VacancyModel;
import ru.t1.consulting.talentforce.pages.vacancies.VacancyEditPage;
import ru.t1.consulting.talentforce.pages.vacancies.VacancyViewPage;
import ru.t1.consulting.talentforce.tests.BaseTest;
import ru.t1.consulting.talentforce.utils.annotation.Priority;
import ru.t1.consulting.talentforce.utils.annotation.PriorityLevel;
import ru.t1.consulting.talentforce.utils.annotation.Ui;

import static com.codeborne.selenide.Selenide.page;
import static io.qameta.allure.Allure.step;
import static ru.t1.consulting.talentforce.pages.vacancies.VacancyViewPage.VacancyButton.ADDITIONAL_ACTION_BUTTON;
import static ru.t1.consulting.talentforce.steps.LoginSteps.openPage;

@Ui
@Owner("atsurupa")
@TmsLink("HRCRM-9341")
@Priority(PriorityLevel.LOW)
@Epic("Ролевая модель")
@Feature("Права для вакансий")
@DisplayName("Дублировать вакансию")
public class DuplicateVacanciesTest extends BaseTest {

    private UserModel admin;
    private UserModel user;
    private String roleId;
    private VacancyModel vacancy;

    @BeforeEach
    public void createTD() {
        admin = userManager.createAdmin();
        user = userManager.createUser();
        roleId = userManager.createRole("Access to duplicate");
        new Role(admin).editRole(roleId);
        user = userManager.createUser(roleId);
        vacancy = vacancyManager.createVacancy(user);
    }

    @AfterEach
    public void cleanUp() {
        userManager.deleteRole(roleId);
        userManager.deleteUser(admin);
        userManager.deleteUser(user);
        vacancyManager.deleteVacancy(vacancy);
    }

    @Test
    @AllureId("1062")
    @DisplayName("ТК1. Проверка доступа к дублированию вакансии")
    public void accessToDuplicateVacancies() {
        openPage(user, VacancyViewPage.class, vacancy.getId())
                .clickButton(ADDITIONAL_ACTION_BUTTON, VacancyViewPage.class)
                .checkActionVisible(VacancyViewPage.AdditionalAction.DUPLICATE, true)
                .clickActionVacancy(VacancyViewPage.AdditionalAction.DUPLICATE);
        page(VacancyEditPage.class)
                .checkBreadCrumbs("Создание");
    }

    @Test
    @AllureId("1243")
    @DisplayName("ТК2. Проверка отсутствия доступа к дублированию вакансии")
    public void absenceAccessToDuplicateVacancies() {
        step("Подготовка ТД", () -> {
            EditRoleRequestModel recruiter = EditRoleRequestModel.builder()
                    .record(roleId)
                    .returnRecord(roleId)
                    .hrpacVacancyCreate(CommonRolePermission.NOT.getValue())
                    .build();
            new Role(admin).editRole(roleId, recruiter);
        });
        openPage(user, VacancyViewPage.class, vacancy.getId())
                .clickButton(ADDITIONAL_ACTION_BUTTON, VacancyViewPage.class)
                .checkActionVisible(VacancyViewPage.AdditionalAction.CANCEL_POSITION, true)
                .checkActionVisible(VacancyViewPage.AdditionalAction.DUPLICATE, false);
    }
}
