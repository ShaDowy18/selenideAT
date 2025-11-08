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
import ru.t1.consulting.talentforce.pages.vacancies.VacancyPage;
import ru.t1.consulting.talentforce.tests.BaseTest;
import ru.t1.consulting.talentforce.utils.annotation.Priority;
import ru.t1.consulting.talentforce.utils.annotation.PriorityLevel;
import ru.t1.consulting.talentforce.utils.annotation.Ui;

import static io.qameta.allure.Allure.step;
import static ru.t1.consulting.talentforce.steps.LoginSteps.openPage;

@Ui
@Owner("atsurupa")
@TmsLink("HRCRM-9343")
@Priority(PriorityLevel.HIGH)
@Epic("Ролевая модель")
@Feature("Права для вакансий")
@DisplayName("Создание вакансии")
public class VacancyCreationTest extends BaseTest {

    private UserModel admin;
    private UserModel user;
    private String roleId;

    @BeforeEach
    public void createTD() {
        admin = userManager.createAdmin();
        roleId = userManager.createRole("Access to create");
        new Role(admin).editRole(roleId);
        user = userManager.createUser(roleId);
    }

    @AfterEach
    public void cleanUp() {
        userManager.deleteRole(roleId);
        userManager.deleteUser(admin);
        userManager.deleteUser(user);
    }

    @Test
    @AllureId("1044")
    @DisplayName("ТК1. Проверка доступа к созданию вакансии")
    public void accessToVacancyCreation() {
        openPage(user, VacancyPage.class)
                .checkCreateButtonVisibility(true)
                .clickButtonCreateVacancy()
                .checkBreadCrumbs("Создание");
    }

    @Test
    @AllureId("1245")
    @DisplayName("ТК2. Проверка отсутствия доступа к созданию вакансии")
    public void absenceOfAccessToVacancyCreation() {
        step("Подготовка ТД", () -> {
            EditRoleRequestModel recruiter = EditRoleRequestModel.builder()
                    .record(roleId)
                    .returnRecord(roleId)
                    .hrpacVacancyCreate(CommonRolePermission.NOT.getValue())
                    .build();
            new Role(admin).editRole(roleId, recruiter);
        });
        openPage(user, VacancyPage.class)
                .checkCreateButtonVisibility(false);
    }
}
