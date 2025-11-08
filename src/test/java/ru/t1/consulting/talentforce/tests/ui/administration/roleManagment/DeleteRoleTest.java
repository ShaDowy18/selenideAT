package ru.t1.consulting.talentforce.tests.ui.administration.roleManagment;

import io.qameta.allure.*;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import ru.t1.consulting.talentforce.api.service.administration.Recovery;
import ru.t1.consulting.talentforce.db.model.UserModel;
import ru.t1.consulting.talentforce.pages.administrationPanel.Administration.RolePages.RoleDetailViewPage;
import ru.t1.consulting.talentforce.pages.administrationPanel.Administration.RolePages.RoleManagmentPage;
import ru.t1.consulting.talentforce.tests.BaseTest;
import ru.t1.consulting.talentforce.utils.annotation.Priority;
import ru.t1.consulting.talentforce.utils.annotation.PriorityLevel;
import ru.t1.consulting.talentforce.utils.annotation.Ui;

import static com.codeborne.selenide.Selenide.page;
import static ru.t1.consulting.talentforce.steps.LoginSteps.openPage;

@Ui
@Owner("slavrentev")
@TmsLink("HRCRM-13790")
@Priority(PriorityLevel.HIGH)
@Epic("Администрирование")
@Feature("Управление ролями")
@DisplayName("Удаление роли")
public class DeleteRoleTest extends BaseTest {

    private final String roleName = "test_role_389";
    private UserModel admin;
    private String roleId;

    @BeforeEach
    public void stepUp() {
        admin = userManager.createAdmin();
        roleId = userManager.createRole(roleName);
        new Recovery(admin).clearRedisCache();
    }

    @AfterEach
    public void cleanUp() {
        userManager.deleteRole(roleId);
        userManager.deleteUser(admin);
    }

    @Test
    @AllureId("389")
    @DisplayName("ТК1. Удаление роли из списка")
    public void deleteRoleFromList() {
        openPage(admin, RoleManagmentPage.class)
                .getTable()
                .selectRecord(roleName, true)
                .massAction()
                .delete(true)
                .checkRecord(roleName, false);
    }

    @Test
    @AllureId("28047")
    @DisplayName("ТК2. Удаление роли из карточки")
    public void deleteRoleFromPageView() {
        openPage(admin, RoleDetailViewPage.class, roleId)
                .delete(true);
        page(RoleManagmentPage.class)
                .getTable()
                .checkRecord(roleName, false);

    }
}
