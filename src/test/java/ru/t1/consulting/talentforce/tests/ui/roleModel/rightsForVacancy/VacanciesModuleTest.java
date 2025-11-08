package ru.t1.consulting.talentforce.tests.ui.roleModel.rightsForVacancy;

import io.qameta.allure.AllureId;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.TmsLink;
import org.junit.jupiter.api.*;
import ru.t1.consulting.talentforce.api.schema.role.request.EditRoleRequestModel;
import ru.t1.consulting.talentforce.api.schema.rolesPermissions.GlobalRolePermissions;
import ru.t1.consulting.talentforce.api.service.administration.Recovery;
import ru.t1.consulting.talentforce.api.service.administration.Role;
import ru.t1.consulting.talentforce.db.model.UserModel;
import ru.t1.consulting.talentforce.db.model.VacancyModel;
import ru.t1.consulting.talentforce.pages.HomePage;
import ru.t1.consulting.talentforce.pages.elements.Alert;
import ru.t1.consulting.talentforce.pages.vacancies.VacancyPage;
import ru.t1.consulting.talentforce.pages.vacancies.VacancyViewPage;
import ru.t1.consulting.talentforce.tests.BaseTest;
import ru.t1.consulting.talentforce.utils.annotation.Priority;
import ru.t1.consulting.talentforce.utils.annotation.PriorityLevel;
import ru.t1.consulting.talentforce.utils.annotation.Ui;

import static io.qameta.allure.Allure.step;
import static ru.t1.consulting.talentforce.steps.LoginSteps.openPage;

@Ui
@TmsLink("HRCRM-9107")
@Priority(PriorityLevel.HIGH)
@Epic("Ролевая модель")
@Feature("Права для вакансий")
@DisplayName("Доступ к модулю Вакансии")
public class VacanciesModuleTest extends BaseTest {

    private UserModel admin;
    private UserModel user;
    private String roleId;
    private VacancyModel vacancy;

    @BeforeEach
    public void createTD() {
        admin = userManager.createAdmin();
        user = userManager.createUser();
        roleId = userManager.createRole("Access to vacancies");
        userManager.setRole(user, roleId);
        vacancy = vacancyManager.createVacancy();
    }

    @AfterEach
    public void deleteUser() {
        userManager.deleteRole(roleId);
        userManager.deleteUser(admin);
        userManager.deleteUser(user);
        vacancyManager.deleteVacancy(vacancy);
    }

    @Test
    @AllureId("1011")
    @Tag("Smoke")
    @DisplayName("ТК1. Доступ к модулю Вакансии")
    public void accessToVacanciesModule() {
        step("Подготовка ТД", () -> new Role(admin).editRole(roleId));
        openPage(user, HomePage.class)
                .checkModule("Вакансии", true);
        openPage(VacancyPage.class)
                .checkHeader();
        openPage(VacancyViewPage.class, vacancy.getId())
                .checkNameVacancy(vacancy.getName());
    }

    @Test
    @AllureId("25071")
    @DisplayName("ТК2. Отсутствие доступа к модулю Вакансии")
    public void noAccessToVacanciesModule() {
        step("Подготовка ТД", () -> {
            new Recovery(admin).clearRedisCache();
            EditRoleRequestModel recruiter = EditRoleRequestModel.builder()
                    .record(roleId)
                    .returnRecord(roleId)
                    .hrpacVacancyPermission(GlobalRolePermissions.BLOCKED.getValue())
                    .build();
            new Role(admin).editRole(roleId, recruiter);
        });
        openPage(user, HomePage.class)
                .checkModule("Вакансии", false);
        openPage(VacancyViewPage.class, vacancy.getId())
                .checkOldNoAccess();
        new Alert()
                .checkText("У Вас нет доступа к данной странице. Свяжитесь с вашим системным администратором для получения соответствующих прав.");
        openPage(VacancyPage.class)
                .checkOldNoAccess();
    }
}
