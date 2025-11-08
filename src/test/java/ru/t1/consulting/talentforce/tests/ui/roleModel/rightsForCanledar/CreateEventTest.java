package ru.t1.consulting.talentforce.tests.ui.roleModel.rightsForCanledar;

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
import ru.t1.consulting.talentforce.pages.CalendarPage;
import ru.t1.consulting.talentforce.tests.BaseTest;
import ru.t1.consulting.talentforce.utils.annotation.Priority;
import ru.t1.consulting.talentforce.utils.annotation.PriorityLevel;
import ru.t1.consulting.talentforce.utils.annotation.Ui;

import static io.qameta.allure.Allure.step;
import static ru.t1.consulting.talentforce.steps.LoginSteps.openPage;

@Ui
@Owner("atsurupa")
@Priority(PriorityLevel.HIGH)
@Epic("Ролевая модель")
@Feature("Доступы к модулю")
@DisplayName("Доступ к Календарю")
@Story("Создание событий")
public class CreateEventTest extends BaseTest {

    private UserModel admin;
    private UserModel user;
    private String roleId;

    @BeforeEach
    public void createTD() {
        admin = userManager.createAdmin();
        roleId = userManager.createRole("Create event");
        user = userManager.createUser(roleId);
    }

    @AfterEach
    public void deleteUser() {
        userManager.deleteRole(roleId);
        userManager.deleteUser(admin);
        userManager.deleteUser(user);
    }

    @Test
    @AllureId("25074")
    @DisplayName("ТК1. Доступ к созданию событий")
    public void accessToCreateEvent() {
        step("Подготовка ТД", () -> {
            EditRoleRequestModel recruiter = EditRoleRequestModel.builder()
                    .record(roleId)
                    .returnRecord(roleId)
                    .hrpacCalendarCreateEvents(CommonRolePermission.INSTALL.getValue())
                    .build();
            new Role(admin).editRole(roleId, recruiter);
        });
        openPage(user, CalendarPage.class)
                .checkButtonVisibility("Создать", true)
                .createEvent();
    }

    @Test
    @AllureId("25075")
    @DisplayName("ТК2. Отсутствие доступа к созданию событий")
    public void noAccessToCreateEvent() {
        step("Подготовка ТД", () -> {
            EditRoleRequestModel recruiter = EditRoleRequestModel.builder()
                    .record(roleId)
                    .returnRecord(roleId)
                    .hrpacCalendarPermission(GlobalRolePermissions.AVAILABLE.getValue())
                    .hrpacCalendarCreateEvents("")
                    .build();
            new Role(admin).editRole(roleId, recruiter);
        });
        openPage(user, CalendarPage.class)
                .checkCalendarVisibility()
                .checkButtonVisibility("Создать", true)
                .checkActionVisibility("Встреча", false)
                .checkActionVisibility("Напоминание", true);
    }
}
