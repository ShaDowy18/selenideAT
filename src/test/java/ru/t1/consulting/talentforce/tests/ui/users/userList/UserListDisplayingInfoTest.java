package ru.t1.consulting.talentforce.tests.ui.users.userList;

import com.codeborne.selenide.Selenide;
import io.qameta.allure.*;
import org.junit.jupiter.api.*;
import ru.t1.consulting.talentforce.db.model.UserModel;
import ru.t1.consulting.talentforce.pages.administrationPanel.Administration.ConfigurationSettingsPage;
import ru.t1.consulting.talentforce.pages.users.UsersPage;
import ru.t1.consulting.talentforce.tests.BaseTest;
import ru.t1.consulting.talentforce.utils.annotation.Priority;
import ru.t1.consulting.talentforce.utils.annotation.PriorityLevel;
import ru.t1.consulting.talentforce.utils.annotation.Ui;

import java.util.List;

import static com.codeborne.selenide.Selenide.page;
import static io.qameta.allure.Allure.step;
import static ru.t1.consulting.talentforce.pages.elements.table.UserTable.UserTableColumn.*;
import static ru.t1.consulting.talentforce.pages.users.UsersPage.UserListButton.*;
import static ru.t1.consulting.talentforce.steps.LoginSteps.openPage;

@Ui
@Owner("slavrentev")
@TmsLinks({@TmsLink("HRCRM-13792"), @TmsLink("HRCRM-12811")})
@Priority(PriorityLevel.HIGH)
@Epic("Пользователи")
@Feature("Список пользователей")
@DisplayName("Отображение информации")
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
public class UserListDisplayingInfoTest extends BaseTest {

    private final List<String> headings = List.of("Пользователь", "Логин", "Основная роль", "Должность", "Почта", "Телефон", "Тип пользователя");
    public UserModel admin;
    public int countUsers;
    public int numberVisibleUsers;
    private UsersPage usersPage;

    @BeforeAll
    public void beforeAll() {
        UserModel testAdmin = userManager.createAdmin();
        numberVisibleUsers = openPage(testAdmin, ConfigurationSettingsPage.class)
                .getMaxEntries();
        userManager.deleteUser(testAdmin);
        Selenide.closeWebDriver();
    }

    @BeforeEach
    public void setUp() {
        admin = userManager.createAdmin();
        countUsers = sql.getSQLUsers().getListUsers().size();
        usersPage = openPage(admin, UsersPage.class);
    }

    public void cleanUp() {
        userManager.deleteUser(admin);
    }

    @Test
    @AllureId("28122")
    @DisplayName("ТК1. Отображение общей информации")
    public void checkGeneralInformation() {
        usersPage.checkHeader();
        step("Проверить кликабельность кнопок", () ->
                usersPage.checkClickableButton(USERS_FILTER, true)
                        .checkClickableButton(USERS_SORTING, true)
                        .checkClickableButton(USER_CREATE, true)
        );
        usersPage.checkUserCountInfo(countUsers)
                .getUserTable()
                .checkButtonColumnsSettings()
                .checkHeadings(headings)
                .checkCountRecords(numberVisibleUsers);
    }

    @Test
    @AllureId("28125")
    @DisplayName("ТК2. Отображение информации о пользователе")
    public void checkUserInformation() {
        UserModel testUser = usersPage
                .getUserTable()
                .getFirstUser();
        step("Проверить значения всех полей для пользователя \"" + testUser.getLast_name() + " " + testUser.getFirst_name() + "\"", () ->
                page(UsersPage.class)
                        .getUserTable()
                        .checkValue(USER, testUser.getLast_name() + " " + testUser.getFirst_name())
                        .checkValue(LOGIN, testUser.getUser_name())
                        .checkValue(MAIN_ROLE, sql.getSQLUsers().getRoleNameById(testUser.getRole_user_id()))
                        .checkValue(STATUS, testUser.getStatus().equals("Active") ? "Активен" : "Неактивен")
                        .checkValue(POSITION, testUser.getTitle() == null ? " " : testUser.getTitle())
                        .checkValue(PHONE, testUser.getPhone() == null ? "" : testUser.getPhone())
                        .checkValue(USER_TYPE, testUser.getIs_admin() ? "Администратор" : "Обычный пользователь"));
    }
}
