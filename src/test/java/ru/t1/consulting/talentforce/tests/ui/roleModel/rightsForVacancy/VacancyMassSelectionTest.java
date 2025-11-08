package ru.t1.consulting.talentforce.tests.ui.roleModel.rightsForVacancy;

import io.qameta.allure.AllureId;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.TmsLink;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import ru.t1.consulting.talentforce.api.schema.role.request.EditRoleRequestModel;
import ru.t1.consulting.talentforce.api.service.administration.Role;
import ru.t1.consulting.talentforce.db.model.UserModel;
import ru.t1.consulting.talentforce.pages.vacancies.VacancyPage;
import ru.t1.consulting.talentforce.tests.BaseTest;
import ru.t1.consulting.talentforce.utils.annotation.Ui;

import static ru.t1.consulting.talentforce.api.schema.rolesPermissions.CommonRolePermission.INSTALL;
import static ru.t1.consulting.talentforce.api.schema.rolesPermissions.CommonRolePermission.NOT;
import static ru.t1.consulting.talentforce.steps.LoginSteps.openPage;

@Ui
@TmsLink("HRCRM-13765")
@Epic("Ролевая модель")
@Feature("Права для вакансий")
@DisplayName("Массовый выбор")
public class VacancyMassSelectionTest extends BaseTest {

    private static UserModel admin;
    private static UserModel user;
    private static String roleId;


    @BeforeAll
    public static void setUp() {
        admin = userManager.createAdmin();
        roleId = userManager.createRole("Vacancy mass selection");
        new Role(admin).editRole(roleId);
        user = userManager.createUser(roleId);
    }

    @AfterAll
    public static void cleanUp() {
        new Role(admin).deleteRole(roleId);
        userManager.deleteUser(user);
        userManager.deleteUser(admin);
    }

    @Test
    @AllureId("40381")
    @DisplayName("Массовый выбор = true")
    public void massSelectionTrue() {
        EditRoleRequestModel customRole = EditRoleRequestModel.builder()
                .record(roleId)
                .returnRecord(roleId)
                .hrpacVacancyMassUpdate(INSTALL.getValue())
                .build();
        new Role(admin).editRole(roleId, customRole);
        openPage(user, VacancyPage.class)
                .checkButtonMassSelect(true);
    }

    @Test
    @AllureId("40382")
    @DisplayName("Массовый выбор = false")
    public void massSelectionFalse() {
        EditRoleRequestModel customRole = EditRoleRequestModel.builder()
                .record(roleId)
                .returnRecord(roleId)
                .hrpacVacancyMassUpdate(NOT.getValue())
                .build();
        new Role(admin).editRole(roleId, customRole);
        openPage(user, VacancyPage.class)
                .checkButtonMassSelect(false);
    }
}
