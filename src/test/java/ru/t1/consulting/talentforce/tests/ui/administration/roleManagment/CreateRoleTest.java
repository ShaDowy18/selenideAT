package ru.t1.consulting.talentforce.tests.ui.administration.roleManagment;

import io.qameta.allure.*;
import org.junit.jupiter.api.*;
import ru.t1.consulting.talentforce.db.model.UserModel;
import ru.t1.consulting.talentforce.pages.administrationPanel.Administration.RolePages.RoleManagmentPage;
import ru.t1.consulting.talentforce.testdata.faker.GeneratorTestData;
import ru.t1.consulting.talentforce.tests.BaseTest;
import ru.t1.consulting.talentforce.utils.annotation.Priority;
import ru.t1.consulting.talentforce.utils.annotation.PriorityLevel;
import ru.t1.consulting.talentforce.utils.annotation.Ui;

import static ru.t1.consulting.talentforce.steps.LoginSteps.openPage;

@Ui
@TmsLinks({@TmsLink("HRCRM-2973"), @TmsLink("HRCRM-13790")})
@Priority(PriorityLevel.HIGH)
@Epic("Администрирование")
@Feature("Управление ролями")
@DisplayName("Создание роли")
public class CreateRoleTest extends BaseTest {

    private final String roleName = "Тестовая_роль_" + new GeneratorTestData().getValue1XX();
    private UserModel admin;

    @BeforeEach
    public void preparedTD() {
        admin = userManager.createAdmin();
    }

    @AfterEach
    public void deleteTD() {
        userManager.deleteUser(admin);
        userManager.deleteRoleByName(roleName);
    }

    @Test
    @AllureId("652")
    @Tag("Smoke")
    @DisplayName("ТК. Создание роли")
    public void createRole() {
        openPage(admin, RoleManagmentPage.class)
                .createRole()
                .inputNameRole(roleName)
                .save()
                .checkTitleRole(roleName);
    }
}
