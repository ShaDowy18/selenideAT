package ru.t1.consulting.talentforce.tests.ui.administration.roleManagment;

import io.qameta.allure.*;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import ru.t1.consulting.talentforce.api.service.administration.Role;
import ru.t1.consulting.talentforce.db.model.UserModel;
import ru.t1.consulting.talentforce.pages.administrationPanel.Administration.RolePages.RoleDetailViewPage;
import ru.t1.consulting.talentforce.pages.candidates.CandidatePage;
import ru.t1.consulting.talentforce.tests.BaseTest;
import ru.t1.consulting.talentforce.utils.annotation.Priority;
import ru.t1.consulting.talentforce.utils.annotation.PriorityLevel;
import ru.t1.consulting.talentforce.utils.annotation.Ui;

import java.util.List;

import static com.codeborne.selenide.Selenide.page;
import static ru.t1.consulting.talentforce.pages.administrationPanel.Administration.RolePages.RoleDetailViewPage.RoleCheckbox.ADMINISTRATION_PANEL_ACCESS;
import static ru.t1.consulting.talentforce.pages.administrationPanel.Administration.RolePages.RoleDetailViewPage.RoleFields.*;
import static ru.t1.consulting.talentforce.steps.LoginSteps.openPage;

@Ui
@Owner("slavrentev")
@TmsLink("HRCRM-13790")
@Priority(PriorityLevel.HIGH)
@Epic("Администрирование")
@Feature("Управление ролями")
@DisplayName("Редактирование роли")
public class EditRoleTest extends BaseTest {

    private UserModel admin;
    private UserModel user;
    private String roleId;

    @BeforeEach
    public void stepUp() {
        admin = userManager.createAdmin();
        roleId = userManager.createRole("test_role_390");
        user = userManager.createUser(roleId);
    }

    @AfterEach
    public void cleanUp() {
        userManager.deleteRole(roleId);
        userManager.deleteUser(admin);
        userManager.deleteUser(user);
    }

    @Test
    @AllureId("390")
    @DisplayName("ТК. Редактирование роли")
    public void editRole() {
        openPage(admin, RoleDetailViewPage.class, roleId)
                .setCheckbox(ADMINISTRATION_PANEL_ACCESS, false)
                .selectValue(ACCESS_TO_CANDIDATE, "Заблокирован")
                .save();
        logOut();
        openPage(user, CandidatePage.class)
                .checkOldNoAccess()
                .checkModule("Панель администрирования", false);
    }

    @Test
    @AllureId("53667")
    @DisplayName("Сохранение роли с пустым значением")
    public void saveRoleWithEmptyValue() {
        new Role(admin).editRole(roleId);
        openPage(admin, RoleDetailViewPage.class, roleId)
                .unselectValues(CANDIDATE_LIST)
                .save()
                .checkValue(CANDIDATE_LIST, List.of("Не установлено"));
    }

    @Test
    @AllureId("53668")
    @DisplayName("Проверка автоматического выбора всех этапов, если \"Список=Нет/Не установлено\"")
    public void checkAutoselectingStages() {
        new Role(admin).editRole(roleId);
        openPage(admin, RoleDetailViewPage.class, roleId)
                .unselectValues(CANDIDATE_LIST)
                .selectValue(CANDIDATE_LIST, "Нет")
                .selectValue(CANDIDATE_LIST, "Рекрутер")
                .save();
        refreshPage();
        page(RoleDetailViewPage.class)
                .checkValue(CANDIDATE_LIST, List.of("Нет", "Рекрутер"))
                .checkValueAllChecked(CHANGING_SELECTION_STAGE);
    }
}
