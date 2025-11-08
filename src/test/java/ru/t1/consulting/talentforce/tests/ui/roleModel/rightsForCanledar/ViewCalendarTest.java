package ru.t1.consulting.talentforce.tests.ui.roleModel.rightsForCanledar;

import io.qameta.allure.*;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import ru.t1.consulting.talentforce.api.schema.role.request.EditRoleRequestModel;
import ru.t1.consulting.talentforce.api.schema.rolesPermissions.GlobalRolePermissions;
import ru.t1.consulting.talentforce.api.service.administration.Role;
import ru.t1.consulting.talentforce.db.model.UserModel;
import ru.t1.consulting.talentforce.pages.CalendarPage;
import ru.t1.consulting.talentforce.pages.HomePage;
import ru.t1.consulting.talentforce.utils.annotation.Priority;
import ru.t1.consulting.talentforce.utils.annotation.PriorityLevel;
import ru.t1.consulting.talentforce.utils.annotation.Ui;

import static io.qameta.allure.Allure.step;
import static ru.t1.consulting.talentforce.TFProject.userManager;
import static ru.t1.consulting.talentforce.steps.LoginSteps.openPage;

@Ui
@Owner("atsurupa")
@Priority(PriorityLevel.HIGH)
@Epic("Ролевая модель")
@Feature("Доступы к модулю")
@DisplayName("Доступ к Календарю")
@Story("Отображение календаря")
public class ViewCalendarTest {

    private static UserModel admin;
    private static UserModel user;
    private static String roleId;

    @BeforeAll
    public static void createTD() {
        admin = userManager.createAdmin();
        user = userManager.createUser();
        roleId = userManager.createRole("View calendar");
        userManager.setRole(user, roleId);
    }

    @AfterAll
    public static void cleanUp() {
        userManager.deleteRole(roleId);
        userManager.deleteUser(admin);
        userManager.deleteUser(user);
    }

    @Test
    @AllureId("25076")
    @DisplayName(" ТК1. Доступ к календарю")
    public void accessToCalendar() {
        step("Настройка роли", () -> {
            EditRoleRequestModel recruiter = EditRoleRequestModel.builder()
                    .record(roleId)
                    .returnRecord(roleId)
                    .hrpacCalendarPermission(GlobalRolePermissions.AVAILABLE.getValue())
                    .build();
            new Role(admin).editRole(roleId, recruiter);
        });
        openPage(user, HomePage.class)
                .checkModule("Календарь", true);
        openPage(CalendarPage.class)
                .checkCalendarVisibility();
    }

    @Test
    @AllureId("25077")
    @DisplayName("ТК2. Отсутствие доступа к календарю")
    public void noAccessToCalendar() {
        step("Настройка роли", () -> {
            EditRoleRequestModel recruiter = EditRoleRequestModel.builder()
                    .record(roleId)
                    .returnRecord(roleId)
                    .hrpacCalendarPermission(GlobalRolePermissions.BLOCKED.getValue())
                    .build();
            new Role(admin).editRole(roleId, recruiter);
        });
        openPage(user, HomePage.class)
                .checkModule("Календарь", false);
        openPage(CalendarPage.class)
                .checkOldNoAccess();
    }
}
