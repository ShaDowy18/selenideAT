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
import ru.t1.consulting.talentforce.db.model.VacancyModel;
import ru.t1.consulting.talentforce.pages.elements.tabs.vacancy.PublicationTab;
import ru.t1.consulting.talentforce.pages.vacancies.VacancyViewPage;
import ru.t1.consulting.talentforce.tests.BaseTest;
import ru.t1.consulting.talentforce.utils.annotation.Ui;

import static ru.t1.consulting.talentforce.api.schema.rolesPermissions.CommonRolePermission.INSTALL;
import static ru.t1.consulting.talentforce.api.schema.rolesPermissions.CommonRolePermission.NOT;
import static ru.t1.consulting.talentforce.steps.LoginSteps.openPage;

@Ui
@TmsLink("HRCRM-13765")
@Epic("Ролевая модель")
@Feature("Права для вакансий")
@DisplayName("Чек-бокс Публикация")
public class VacancyPublicationTest extends BaseTest {

    private static UserModel admin;
    private static UserModel user;
    private static String roleId;
    private static VacancyModel vacancy;


    @BeforeAll
    public static void setUp() {
        admin = userManager.createAdmin();
        roleId = userManager.createRole("Vacancy publication");
        new Role(admin).editRole(roleId);
        user = userManager.createUser(roleId);
        vacancy = vacancyManager.createVacancy(user);
    }

    @AfterAll
    public static void cleanUp() {
        vacancyManager.deleteVacancy(vacancy);
        new Role(admin).deleteRole(roleId);
        userManager.deleteUser(user);
        userManager.deleteUser(admin);
    }

    @Test
    @AllureId("28672")
    @DisplayName("Публикация = true")
    public void publishTrue() {
        EditRoleRequestModel customRole = EditRoleRequestModel.builder()
                .record(roleId)
                .returnRecord(roleId)
                .hrpacVacancyPublish(INSTALL.getValue())
                .build();
        new Role(admin).editRole(roleId, customRole);
        openPage(user, VacancyViewPage.class, vacancy.getId())
                .goToTab(PublicationTab.class)
                .checkVisibleButton(true)
                .checkPresencePublications(false);
    }

    @Test
    @AllureId("28673")
    @DisplayName("Публикация = false")
    public void publishFalse() {
        EditRoleRequestModel customRole = EditRoleRequestModel.builder()
                .record(roleId)
                .returnRecord(roleId)
                .hrpacVacancyPublish(NOT.getValue())
                .build();
        new Role(admin).editRole(roleId, customRole);
        openPage(user, VacancyViewPage.class, vacancy.getId())
                .goToTab(PublicationTab.class)
                .checkVisibleButton(false)
                .checkPresencePublications(false);
    }
}
