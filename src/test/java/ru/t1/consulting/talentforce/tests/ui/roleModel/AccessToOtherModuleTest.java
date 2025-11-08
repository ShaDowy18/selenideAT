package ru.t1.consulting.talentforce.tests.ui.roleModel;

import com.codeborne.selenide.Selenide;
import io.qameta.allure.*;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import ru.t1.consulting.talentforce.api.service.administration.Role;
import ru.t1.consulting.talentforce.db.model.UserModel;
import ru.t1.consulting.talentforce.pages.HomePage;
import ru.t1.consulting.talentforce.pages.administrationPanel.Administration.AdministrationPage;
import ru.t1.consulting.talentforce.pages.administrationPanel.Administration.CatalogsPage;
import ru.t1.consulting.talentforce.pages.administrationPanel.Administration.DataCollectionPage;
import ru.t1.consulting.talentforce.pages.administrationPanel.Administration.RolePages.RoleDetailViewPage;
import ru.t1.consulting.talentforce.pages.administrationPanel.Rules.RulePage;
import ru.t1.consulting.talentforce.pages.administrationPanel.Workflows.WorkflowPage;
import ru.t1.consulting.talentforce.pages.candidatesVerification.BoardVerificationStagesPage;
import ru.t1.consulting.talentforce.pages.elements.tabs.MainNavigationSidebar;
import ru.t1.consulting.talentforce.pages.reportsModule.ReportsPage;
import ru.t1.consulting.talentforce.utils.annotation.Priority;
import ru.t1.consulting.talentforce.utils.annotation.PriorityLevel;
import ru.t1.consulting.talentforce.utils.annotation.Ui;

import static com.codeborne.selenide.Selenide.page;
import static io.qameta.allure.Allure.step;
import static ru.t1.consulting.talentforce.TFProject.userManager;
import static ru.t1.consulting.talentforce.pages.administrationPanel.Administration.RolePages.RoleDetailViewPage.CustomSettingsActions.ACCESS;
import static ru.t1.consulting.talentforce.pages.administrationPanel.PanelAdministrationPage.AdminTab.*;
import static ru.t1.consulting.talentforce.steps.LoginSteps.openPage;

@Ui
@Owner("atsurupa")
@Issue("HRCRM-13922")
@Priority(PriorityLevel.MEDIUM)
@Epic("Ролевая модель")
@Feature("Доступы к модулю")
@DisplayName("Прочие модули")
public class AccessToOtherModuleTest {

    private UserModel admin;
    private UserModel user;
    private String roleId;

    @BeforeEach
    public void createTD() {
        admin = userManager.createAdmin();
        roleId = userManager.createRole("access to other module");
        new Role(admin).editRole(roleId);
        user = userManager.createUser(roleId);
        openPage(user, HomePage.class);
    }

    @AfterEach
    public void deleteTD() {
        userManager.deleteRole(roleId);
        userManager.deleteUser(admin);
        userManager.deleteUser(user);
    }

    @Test
    @AllureId("1013")
    @DisplayName("ТК1. Доступ к прочим модулям")
    public void absenceOfAccessForOtherModules() {
        step("Проверить отображение модулей", () ->
                page(MainNavigationSidebar.class)
                        .openNavigationSidebar()
                        .checkModule("Отчеты", true)
                        .checkModule("Проверка кандидатов", true));
        Selenide.closeWindow();
        step("Заблокировать доступ к модулям", () ->
                openPage(admin, RoleDetailViewPage.class, roleId)
                        .selectValueById("ACLEditView_Access_AOR_Reports", ACCESS, "Заблокирован")
                        .selectValueById("ACLEditView_Access_BOARD_VERIFICATION_STAGES", ACCESS, "Заблокирован")
                        .save());
        Selenide.closeWindow();
        step("Проверить, что заблокированные модули не отображаются и не доступны пользователю", () -> {
            openPage(user, HomePage.class);
            page(MainNavigationSidebar.class)
                    .openNavigationSidebar()
                    .checkModule("Отчеты", false)
                    .checkModule("Проверка кандидатов", false);
            openPage(ReportsPage.class)
                    .checkOldNoAccess();
            openPage(BoardVerificationStagesPage.class)
                    .checkMessageAboutAbsenceOfAccessToOldPage();
        });
    }

    @Test
    @AllureId("28111")
    @DisplayName("ТК2. Доступ к модулям администрирования")
    public void absenceOfAccessForOtherAdminModules() {
        step("Проверить отображение модулей", () ->
                openPage(AdministrationPage.class)
                        .checkModule(PROCESSES, true)
                        .checkModule(COLLECT_DATA, true)
                        .checkModule(RULES, true)
                        .checkModule(CANDIDATES_VERIFICATION_ADMIN, true));
        Selenide.closeWindow();
        step("Заблокировать доступ к модулям", () ->
                openPage(admin, RoleDetailViewPage.class, roleId)
                        .selectValue("Процессы", ACCESS, "Заблокирован")
                        .selectValue("Модуль сбора данных", ACCESS, "Заблокирован")
                        .selectValue("Правила", ACCESS, "Заблокирован")
                        .selectValueById("ACLEditView_Access_BOARD_VERIFICATION_STAGES", ACCESS, "Заблокирован")
                        .save());
        Selenide.closeWindow();
        step("Проверить, что заблокированные модули не отображаются и не доступны пользователю", () -> {
            openPage(user, CatalogsPage.class)
                    .checkModule(REFERENCE, true)
                    .checkModule(PROCESSES, false)
                    .checkModule(COLLECT_DATA, false)
                    .checkModule(RULES, false)
                    .checkModule(CANDIDATES_VERIFICATION_ADMIN, false);
            openPage(WorkflowPage.class)
                    .checkNoAccessToAdminPage();
            openPage(DataCollectionPage.class)
                    .checkNoAccessToAdminPage();
            openPage(RulePage.class)
                    .checkNoAccessToAdminPage();
            openPage(BoardVerificationStagesPage.class)
                    .checkNoAccessToAdminPage();
        });
    }
}
