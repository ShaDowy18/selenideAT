package ru.t1.consulting.talentforce.tests.ui.system.mainMenu;

import io.qameta.allure.AllureId;
import io.qameta.allure.Epic;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import ru.t1.consulting.talentforce.db.model.UserModel;
import ru.t1.consulting.talentforce.pages.HomePage;
import ru.t1.consulting.talentforce.pages.administrationPanel.PanelAdministrationPage;
import ru.t1.consulting.talentforce.pages.elements.tabs.MainNavigationSidebar;
import ru.t1.consulting.talentforce.pages.profile.ReferencePage;
import ru.t1.consulting.talentforce.tests.BaseTest;
import ru.t1.consulting.talentforce.utils.annotation.Priority;
import ru.t1.consulting.talentforce.utils.annotation.PriorityLevel;
import ru.t1.consulting.talentforce.utils.annotation.Ui;

import java.util.List;

import static ru.t1.consulting.talentforce.pages.administrationPanel.PanelAdministrationPage.AdminTab.*;
import static ru.t1.consulting.talentforce.pages.elements.tabs.MainNavigationSidebar.MainModule.*;
import static ru.t1.consulting.talentforce.steps.LoginSteps.openPage;
import static ru.t1.consulting.talentforce.utils.extentions.UiTestExtension.idRoleAutoRecruiter;

@Ui
@Priority(PriorityLevel.VERY_HIGH)
@Epic("Навигационное меню")
public class MainSidebarTest extends BaseTest {

    private final List<MainNavigationSidebar.MainModule> modules = List.of(DASHBOARD, COORDINATIONS, REQUESTS, VACANCIES,
            CANDIDATES, CALENDAR, REPORTS, CANDIDATES_VERIFICATION, USERS, ADMINISTRATOR_PANEL, NOTIFICATIONS);
    private final List<PanelAdministrationPage.AdminTab> adminTabs = List.of(REFERENCE, PROCESSES, COLLECT_DATA,
            RULES, CANDIDATES_VERIFICATION_ADMIN);
    private UserModel user;
    private HomePage homePage;

    @BeforeEach
    public void setUp() {
        user = userManager.createUser(idRoleAutoRecruiter);
        homePage = openPage(user, HomePage.class);
    }

    @AfterEach
    public void cleanUp() {
        userManager.deleteUser(user);
    }

    @Test
    @AllureId("25082")
    @DisplayName("ТК1. Отображение в свернутом/развернутом виде")
    public void showHideMainMenu() {
        homePage.openNavigationSidebar()
                .checkModulesVisible(modules, true)
                .checkExtraBlockItems()
                .checkSearchInputVisible(true)
                .checkExtraBlockIconsLocation(true)
                .hideNavigationSidebar()
                .checkModulesVisible(modules, false)
                .checkExtraBlockItems()
                .checkSearchInputVisible(false)
                .checkExtraBlockIconsLocation(false);
    }

    @Test
    @AllureId("25084")
    @DisplayName("ТК2. Проверка перехода в панель администратора")
    public void openAdminPanel() {
        homePage.openNavigationSidebar()
                .goToModule(PanelAdministrationPage.class)
                .checkAdminPageOpened(adminTabs);
    }

    @Test
    @AllureId("25085")
    @DisplayName("ТК3. Проверка работы кнопок меню")
    public void eachModuleOpens() {
        for (MainNavigationSidebar.MainModule module : modules) {
            new MainNavigationSidebar().checkModuleOpened(module);
            openPage(HomePage.class);
        }
    }

    @Test
    @AllureId("25166")
    @DisplayName("ТК4. Проверка обновления версии релиза")
    public void referenceDisplayReleaseVersion() {
        String releaseVersion = "1.88.0"; //Запрос справки и возвращает актуальную версию. С чем проверять - не понятно
        homePage.openNavigationSidebar()
                .openProfileMenu()
                .goToUserMenuOption(ReferencePage.class)
                .checkReleaseVersion(releaseVersion);
    }

}
