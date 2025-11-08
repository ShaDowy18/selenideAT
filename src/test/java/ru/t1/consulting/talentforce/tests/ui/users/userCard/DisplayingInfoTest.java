package ru.t1.consulting.talentforce.tests.ui.users.userCard;

import com.codeborne.selenide.Selenide;
import io.qameta.allure.*;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import ru.t1.consulting.talentforce.api.schema.role.request.EditRoleRequestModel;
import ru.t1.consulting.talentforce.api.service.administration.Recovery;
import ru.t1.consulting.talentforce.api.service.administration.Role;
import ru.t1.consulting.talentforce.db.model.UserModel;
import ru.t1.consulting.talentforce.pages.BasePage;
import ru.t1.consulting.talentforce.pages.LoginPage;
import ru.t1.consulting.talentforce.pages.administrationPanel.Administration.AdministrationPage;
import ru.t1.consulting.talentforce.pages.administrationPanel.Administration.PasswordManagementPage;
import ru.t1.consulting.talentforce.pages.elements.modalwindows.users.PasswordModalWindow;
import ru.t1.consulting.talentforce.pages.elements.modalwindows.users.RoleModalWindow;
import ru.t1.consulting.talentforce.pages.elements.modalwindows.users.StatusModalWindow;
import ru.t1.consulting.talentforce.pages.elements.table.UserRoleTable;
import ru.t1.consulting.talentforce.pages.elements.tabs.MainNavigationSidebar;
import ru.t1.consulting.talentforce.pages.users.UsersEditPage;
import ru.t1.consulting.talentforce.pages.users.UsersViewPage;
import ru.t1.consulting.talentforce.tests.BaseTest;
import ru.t1.consulting.talentforce.utils.annotation.Ui;

import static com.codeborne.selenide.Selenide.page;
import static io.qameta.allure.Allure.parameter;
import static io.qameta.allure.Allure.step;
import static ru.t1.consulting.talentforce.api.schema.rolesPermissions.CommonRolePermission.ALL;
import static ru.t1.consulting.talentforce.api.schema.rolesPermissions.GlobalRolePermissions.AVAILABLE;
import static ru.t1.consulting.talentforce.pages.administrationPanel.Administration.AdministrationPage.AdministrationSections.PASSWORD_MANAGMENT;
import static ru.t1.consulting.talentforce.pages.users.UsersEditPage.Sections.ADDITIONAL;
import static ru.t1.consulting.talentforce.steps.LoginSteps.openPage;
import static ru.t1.consulting.talentforce.utils.extentions.UiTestExtension.idRoleAutoRecruiter;

@Ui
@Owner("svfedorov")
@TmsLinks({@TmsLink("HRCRM-13792"), @TmsLink("HRCRM-13792")})
@Epic("Пользователи")
@Feature("Карточка пользователя")
@DisplayName("Отображение информации")
public class DisplayingInfoTest extends BaseTest {

    private UserModel admin;
    private UserModel regularUser;
    private UserModel testUser;

    @BeforeEach
    public void setUp() {
        admin = userManager.createAdmin();
        regularUser = userManager.createUser(idRoleAutoRecruiter);
        new Role(admin).editRole(idRoleAutoRecruiter,
                EditRoleRequestModel.builder()
                        .record(idRoleAutoRecruiter)
                        .returnRecord(idRoleAutoRecruiter)
                        .userGlobalPermission(AVAILABLE.getValue())
                        .userDeletePermission(ALL.getValue())
                        .userEditPermission(ALL.getValue())
                        .build());
        testUser = userManager.createUser();
    }

    @AfterEach
    public void cleanUser() {
        userManager.deleteUser(testUser);
        userManager.deleteUser(regularUser);
        userManager.deleteUser(admin);
    }


    @Test
    @AllureId("28118")
    @DisplayName("Смена статуса пользователя в профиле")
    public void changeStatus() {
        String oldStatus = testUser.getStatus().equals("Active") ? "Активен" : "Неактивен";
        String newStatus = testUser.getStatus().equals("Active") ? "Неактивен" : "Активен";
        UsersViewPage userPage = openPage(admin, UsersViewPage.class, testUser.getId())
                .clickButton("Изменить статус", StatusModalWindow.class)
                .checkModalWindow()
                .setStatus(newStatus)
                .clickButton("Изменить", UsersViewPage.class);
        Selenide.sleep(500);
        refreshPage();
        userPage.checkField("Статус", newStatus)
                .goToTab(UsersViewPage.Tabs.HISTORY)
                .getHistoryTab()
                .checkUserHistoryRecord(admin, "Статус", oldStatus, newStatus);
    }

    @Test
    @AllureId("28119")
    @DisplayName("Загрузка фото в профиле пользователя")
    public void uploadPhoto() {
        openPage(admin, UsersViewPage.class, testUser.getId()).clickButton("Редактировать", UsersEditPage.class)
                .goToSection(UsersEditPage.Sections.GENERAL, UsersEditPage.GeneralSettings.class)
                .uploadPhoto()
                .clickButton("Сохранить", UsersEditPage.class)
                .clickButton("Вернуться в профиль", UsersViewPage.class)
                .checkPhoto(testUser, true);
    }

    @Test
    @AllureId("28240")
    @DisplayName("Корректность отображения карточки просмотра (не текущий пользователь)")
    public void anotherUserCheck() {
        UsersViewPage userPage = openPage(regularUser, UsersViewPage.class, testUser.getId());
        userPage.checkBreadCrumbs(BasePage.PageItems.USERS, "Пользователи", testUser.getLast_name(), testUser.getFirst_name());
        userPage.checkButtonVisible("Редактировать", true)
                .checkButtonVisible("Удалить", true)
                .checkPhoto(testUser, false)
                .checkFIO(testUser)
                .checkVisibleField("Логин", true)
                .checkVisibleField("Тип пользователя", true)
                .checkVisibleField("Статус", true)
                .checkVisibleField("Основная роль", true)
                .checkVisibleField("Почта", true)
                .checkVisibleField("Телефон", true)
                .checkTab(UsersViewPage.Tabs.ROLES, true)
                .checkTab(UsersViewPage.Tabs.HISTORY, true);
    }

    @ParameterizedTest(name = "при чекбоксе LDAP-аутентификации {0}")
    @ValueSource(booleans = {true, false})
    @AllureId("28250")
    @DisplayName("Проверка отображения свитчера Внешняя аутентификация в попапе изменения пароля ")
    public void checkLDAPSwitcher(Boolean flag) {
        parameter("Чекбокс LDAP-аутентификации", flag);
        step("Установка флага LDAP-аутентификации", () -> {
            openPage(admin, AdministrationPage.class)
                    .goToSubsection(PASSWORD_MANAGMENT, PasswordManagementPage.class)
                    .setLDAPAuth(flag)
                    .clickSave();
        });
        try {
            openPage(UsersViewPage.class, testUser.getId())
                    .clickButton("Изменить пароль", PasswordModalWindow.class)
                    .checkModalWindow()
                    .checkSwitcher(flag)
                    .clickButton("Отменить", UsersViewPage.class);
        } finally {
            step("Снятие флага LDAP-аутентификации", () -> {
                openPage(AdministrationPage.class)
                        .goToSubsection(PASSWORD_MANAGMENT, PasswordManagementPage.class)
                        .setLDAPAuth(flag)
                        .clickSave();
            });
        }
    }

    @Test
    @AllureId("28257")
    @DisplayName("Проверка попапа Изменение пароля")
    public void passwordPopupCheck() {
        String password = gtd.generateRandomString(7, true, true) + "!";
        openPage(regularUser, UsersViewPage.class, testUser.getId())
                .clickButton("Изменить пароль", PasswordModalWindow.class)
                .inputText("Текущий пароль", "1")
                .clickButton("Изменить", PasswordModalWindow.class)
                .checkModalWindow()
                .checkErrorField("Новый пароль", true)
                .checkErrorField("Подтвердите пароль", true)
                .inputText("Новый пароль", password)
                .inputText("Подтвердите пароль", "12")
                .clickButton("Изменить", PasswordModalWindow.class)
                .checkModalWindow()
                .checkErrorField("Подтвердите пароль", false)
                .inputText("Подтвердите пароль", password)
                .clickButton("Изменить", UsersViewPage.class)
                .checkAlert("Пароль изменён");
        page(MainNavigationSidebar.class)
                .logOut();
        new Recovery(admin).clearRedisCache();
        page(LoginPage.class)
                .inputLogPass(testUser.getUser_name(), password)
                .clickLoginButton()
                .checkCompanyLogo();
    }

    @Test
    @AllureId("28263")
    @DisplayName("Проверка попапа Смены роли")
    public void rolePopupCheck() {
        openPage(regularUser, UsersViewPage.class, testUser.getId())
                .clickButton("Добавить роль", RoleModalWindow.class)
                .checkModalWindow()
                .checkVisibilityDropDown()
                .chooseOption("Рекрутер")
                .clickButton("Изменить", UsersViewPage.class)
                .checkAlert("Роли успешно изменены")
                .getRoleTable()
                .checkValue(UserRoleTable.RoleTableColumn.NAME, "Рекрутер");
    }

    @Test
    @AllureId("28269")
    @DisplayName("Проверка попапа Смены статуса")
    public void statusPopupCheck() {
        openPage(admin, UsersViewPage.class, testUser.getId())
                .checkField("Статус", "Активен")
                .clickButton("Изменить статус", StatusModalWindow.class)
                .checkModalWindow()
                .checkStatus()
                .clickButton("Отменить", UsersViewPage.class)
                .clickButton("Изменить статус", StatusModalWindow.class)
                .setStatus("Неактивен")
                .clickButton("Изменить", UsersViewPage.class)
                .checkAlert("Статус изменён");
        refreshPage();
        page(UsersViewPage.class)
                .checkField("Статус", "Неактивен");
    }

    @Test
    @AllureId("28287")
    @DisplayName("Проверка работы кнопки \"Войти как\"")
    public void loginAsButtonCheck() {
        openPage(admin, UsersViewPage.class, testUser.getId())
                .clickButton("Редактировать", UsersEditPage.class)
                .goToSection(ADDITIONAL, UsersEditPage.Additional.class)
                .clickSave()
                .backToProfile()
                .clickButton("Войти как " + testUser.getLast_name() + " " + testUser.getFirst_name());
        page(MainNavigationSidebar.class).openNavigationSidebar().checkUserFirstName(testUser);
    }
}
