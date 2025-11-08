package ru.t1.consulting.talentforce.tests.ui.homePage.widgetSavedTemplatesFilters;

import io.qameta.allure.*;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import ru.t1.consulting.talentforce.api.schema.role.request.EditRoleRequestModel;
import ru.t1.consulting.talentforce.api.schema.rolesPermissions.CommonRolePermission;
import ru.t1.consulting.talentforce.api.schema.rolesPermissions.GlobalRolePermissions;
import ru.t1.consulting.talentforce.api.service.administration.Role;
import ru.t1.consulting.talentforce.db.model.UserModel;
import ru.t1.consulting.talentforce.pages.HomePage;
import ru.t1.consulting.talentforce.tests.BaseTest;
import ru.t1.consulting.talentforce.utils.annotation.Priority;
import ru.t1.consulting.talentforce.utils.annotation.PriorityLevel;
import ru.t1.consulting.talentforce.utils.annotation.Ui;

import static io.qameta.allure.Allure.step;
import static ru.t1.consulting.talentforce.steps.LoginSteps.openPage;
import static ru.t1.consulting.talentforce.testdata.SQL.SQL.HrpacModule.HRPAC_CANDIDATES;
import static ru.t1.consulting.talentforce.testdata.SQL.SQL.HrpacModule.HRPAC_VACANCY;

@Ui
@Owner("apavlovichev")
@TmsLink("HRCRM-10184")
@Priority(PriorityLevel.MEDIUM)
@Epic("Главная страница")
@Feature("Виджет \"Сохраненные шаблоны фильтров\"")
@DisplayName("Скрытие разделов при блокировке доступа")
public class HidingPartitionsWhenAccessListBlockingTest extends BaseTest {

    private UserModel admin;
    private UserModel user;
    private String roleId;

    @BeforeEach
    public void prepareTD() {
        admin = userManager.createAdmin();
        user = userManager.createUser();
        roleId = userManager.createRole("check hiding");
        new Role(admin).editRole(roleId);
        userManager.setRole(user, roleId);
        sql.createFilterTemplate("Фильтр по вакансиям", HRPAC_VACANCY, user.getId());
        sql.createFilterTemplate("Фильтр по кандидатам", HRPAC_CANDIDATES, user.getId());
    }

    @AfterEach
    public void afterEach() {
        userManager.deleteRole(roleId);
        userManager.deleteUser(admin);
        userManager.deleteUser(user);
        sql.deleteFilterTemplate(user.getId());
    }

    @Test
    @AllureId("914")
    @DisplayName("ТК1. Скрытие разделов при блокировке доступа к списку")
    public void checkHidingPartitionsWhenAccessToListBlocking() {
        step("Подготовка ТД", () -> {
            EditRoleRequestModel recruiter = EditRoleRequestModel.builder()
                    .record(roleId)
                    .returnRecord(roleId)
                    .hrpacVacancyList(CommonRolePermission.NOT.getValue())
                    .build();
            new Role(admin).editRole(roleId, recruiter);
        });
        openPage(user, HomePage.class)
                .checkSavedSearchBlocks("Кандидаты", true)
                .checkSavedSearchBlocks("Вакансии", false);
    }

    @Test
    @AllureId("913")
    @DisplayName("ТК2. Скрытие разделов при блокировке доступа к модулю")
    public void hidingPartitionsWhenAccessToModuleBlocking() {
        step("Подготовка ТД", () -> {
            EditRoleRequestModel recruiter = EditRoleRequestModel.builder()
                    .record(roleId)
                    .returnRecord(roleId)
                    .hrpacCandidatesPermission(GlobalRolePermissions.BLOCKED.getValue())
                    .build();
            new Role(admin).editRole(roleId, recruiter);
        });
        openPage(user, HomePage.class)
                .checkSavedSearchBlocks("Вакансии", true)
                .checkSavedSearchBlocks("Кандидаты", false);
    }
}