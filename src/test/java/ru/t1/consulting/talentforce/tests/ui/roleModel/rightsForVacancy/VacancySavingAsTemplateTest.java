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
import static ru.t1.consulting.talentforce.pages.vacancies.VacancyViewPage.AdditionalAction.SAVE_AS_TEMPLATE;
import static ru.t1.consulting.talentforce.pages.vacancies.VacancyViewPage.VacancyButton.ADDITIONAL_ACTION_BUTTON;
import static ru.t1.consulting.talentforce.steps.LoginSteps.openPage;

@Ui
@Owner("atsurupa")
@TmsLink("HRCRM-9344")
@Priority(PriorityLevel.MEDIUM)
@Epic("Ролевая модель")
@Feature("Права для вакансий")
@DisplayName("Сохранить как шаблон")
public class VacancySavingAsTemplateTest extends BaseTest {

    private UserModel admin;
    private UserModel user;
    private String roleId;
    private VacancyModel vacancy;

    @BeforeEach
    public void createTD() {
        admin = userManager.createAdmin();
        roleId = userManager.createRole("Access to saving as template");
        new Role(admin).editRole(roleId);
        user = userManager.createUser(roleId);
        vacancy = vacancyManager.createVacancy(user);
    }

    @AfterEach
    public void cleanUp() {
        userManager.deleteRole(roleId);
        userManager.deleteUser(user);
        userManager.deleteUser(admin);
        vacancyManager.deleteVacancy(vacancy);
    }

    @Test
    @AllureId("1063")
    @DisplayName("ТК1. Проверка доступа к сохранению вакансии как шаблона")
    public void accessToVacancySavingAsTemplate() {
        openPage(user, VacancyViewPage.class, vacancy.getId())
                .clickButton(ADDITIONAL_ACTION_BUTTON, VacancyViewPage.class)
                .checkActionVisible(SAVE_AS_TEMPLATE, true)
                .clickActionVacancy(SAVE_AS_TEMPLATE);
        page(VacancyEditPage.class)
                .checkBreadCrumbs("Создание", "Шаблоны Вакансий");
    }

    @Test
    @AllureId("1246")
    @DisplayName("ТК2. Проверка отсутствия доступа к сохранению вакансии как шаблона")
    public void absenceAccessToVacancySavingAsTemplate() {
        step("Подготовка ТД", () -> {
            EditRoleRequestModel recruiter = EditRoleRequestModel.builder()
                    .record(roleId)
                    .returnRecord(roleId)
                    .hrpacVacancySaveAsTemplate(CommonRolePermission.NOT.getValue())
                    .build();
            new Role(admin).editRole(roleId, recruiter);
        });
        openPage(user, VacancyViewPage.class, vacancy.getId())
                .clickButton(ADDITIONAL_ACTION_BUTTON, VacancyViewPage.class)
                .checkActionVisible(SAVE_AS_TEMPLATE, false);
    }
}
