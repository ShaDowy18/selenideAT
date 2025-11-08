package ru.t1.consulting.talentforce.tests.ui.homePage.widgetQuickActions;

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

@Ui
@Owner("apavlovichev")
@TmsLink("HRCRM-9020")
@Priority(PriorityLevel.HIGH)
@Epic("Главная страница")
@Feature("Виджет \"Быстрые действия\"")
@DisplayName("Проверка скрытие разделов")
public class HidingPartitionsTest extends BaseTest {

    private UserModel admin;
    private UserModel user;
    private String roleId;

    @BeforeEach
    public void preparedTD() {
        admin = userManager.createAdmin();
        roleId = userManager.createRole("Тест. Проверка скрытие разделов");
        new Role(admin).editRole(roleId);
        user = userManager.createUser(roleId);
    }

    @AfterEach
    public void deleteUser() {
        userManager.deleteRole(roleId);
        userManager.deleteUser(admin);
        userManager.deleteUser(user);
    }

    @Test
    @AllureId("1287")
    @DisplayName("ТК1. Скрытие раздела \"Новая заявка\"")
    public void hidingPartitionsNewCoordinationRequest() {
        step("Подготовка ТД", () -> {
            EditRoleRequestModel recruiter = EditRoleRequestModel.builder()
                    .record(roleId)
                    .returnRecord(roleId)
                    .hrpacCoordinationRequestsPermission(GlobalRolePermissions.BLOCKED.getValue())
                    .hrpacCoordinationPermission(GlobalRolePermissions.BLOCKED.getValue())
                    .hrpacCoordinationRequestsCreate(CommonRolePermission.NOT.getValue())
                    .build();
            new Role(admin).editRole(roleId, recruiter);
        });
        openPage(user, HomePage.class)
                .checkVisibleWidget("Быстрые действия")
                .checkNewActionsBlocks("Новая заявка", false)
                .checkNewActionsBlocks("Новая вакансия", true)
                .checkNewActionsBlocks("Новый кандидат", true);
    }

    @Test
    @AllureId("922")
    @DisplayName("ТК2. Скрытие раздела \"Новая вакансия\"")
    public void hidingPartitionsNewVacancy() {
        step("Подготовка ТД", () -> {
            EditRoleRequestModel recruiter = EditRoleRequestModel.builder()
                    .record(roleId)
                    .returnRecord(roleId)
                    .hrpacVacancyPermission(GlobalRolePermissions.BLOCKED.getValue())
                    .build();
            new Role(admin).editRole(roleId, recruiter);
        });
        openPage(user, HomePage.class)
                .checkVisibleWidget("Быстрые действия")
                .checkNewActionsBlocks("Новая заявка", true)
                .checkNewActionsBlocks("Новая вакансия", false)
                .checkNewActionsBlocks("Новый кандидат", true);
    }

    @Test
    @AllureId("1288")
    @DisplayName("ТК3. Скрытие раздела \"Новый кандидат\"")
    public void hidingPartitionsNewCandidate() {
        step("Подготовка ТД", () -> {
            EditRoleRequestModel recruiter = EditRoleRequestModel.builder()
                    .record(roleId)
                    .returnRecord(roleId)
                    .hrpacCandidatesCreate(CommonRolePermission.NOT.getValue())
                    .build();
            new Role(admin).editRole(roleId, recruiter);
        });
        openPage(user, HomePage.class)
                .checkVisibleWidget("Быстрые действия")
                .checkNewActionsBlocks("Новая заявка", true)
                .checkNewActionsBlocks("Новая вакансия", true)
                .checkNewActionsBlocks("Новый кандидат", false);
    }
}
