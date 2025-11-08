package ru.t1.consulting.talentforce.tests.ui.administration.roleManagment;

import io.qameta.allure.AllureId;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.TmsLink;
import org.junit.jupiter.api.*;
import ru.t1.consulting.talentforce.db.model.UserModel;
import ru.t1.consulting.talentforce.pages.users.UsersEditPage;
import ru.t1.consulting.talentforce.pages.users.UsersViewPage;
import ru.t1.consulting.talentforce.tests.BaseTest;
import ru.t1.consulting.talentforce.utils.annotation.Priority;
import ru.t1.consulting.talentforce.utils.annotation.PriorityLevel;
import ru.t1.consulting.talentforce.utils.annotation.Ui;

import static ru.t1.consulting.talentforce.pages.users.UsersEditPage.Sections.GENERAL;
import static ru.t1.consulting.talentforce.steps.LoginSteps.openPage;


@Ui
@TmsLink("HRCRM-2974")
@Priority(PriorityLevel.HIGH)
@Epic("Администрирование")
@Feature("Управление ролями")
@DisplayName("Назначение роли пользователю")
public class AssignRoleToUserTest extends BaseTest {

    private UserModel testUser;
    private UserModel admin;
    private String nameRole;

    @BeforeEach
    public void preparedTD() {
        testUser = userManager.createUser();
        admin = userManager.createAdmin();
        nameRole = sql.getNameUserRole();
    }

    @AfterEach
    public void deleteTD() {
        userManager.deleteUser(testUser);
        userManager.deleteUser(admin);
    }

    @Test
    @AllureId("653")
    @Tag("Smoke")
    @DisplayName("ТК. Назначение роли пользователю")
    public void assignRoleToUser() {
        openPage(admin, UsersViewPage.class, testUser.getId())
                .clickButton("Редактировать", UsersEditPage.class)
                .goToSection(GENERAL, UsersEditPage.GeneralSettings.class)
                .chooseOption("Основная роль пользователя", nameRole)
                .clickSave()
                .backToProfile()
                .checkField("Основная роль", nameRole);
    }
}