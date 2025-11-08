package ru.t1.consulting.talentforce.tests.ui.users.userList;

import io.qameta.allure.*;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import ru.t1.consulting.talentforce.api.service.administration.Recovery;
import ru.t1.consulting.talentforce.db.model.UserModel;
import ru.t1.consulting.talentforce.pages.elements.modalwindows.FilterModalWindow;
import ru.t1.consulting.talentforce.pages.users.UsersPage;
import ru.t1.consulting.talentforce.tests.BaseTest;
import ru.t1.consulting.talentforce.utils.annotation.Priority;
import ru.t1.consulting.talentforce.utils.annotation.PriorityLevel;
import ru.t1.consulting.talentforce.utils.annotation.Ui;

import java.util.List;

import static com.codeborne.selenide.Selenide.page;
import static io.qameta.allure.Allure.step;
import static ru.t1.consulting.talentforce.pages.elements.modalwindows.FilterModalWindow.UserFilter.LOGIN;
import static ru.t1.consulting.talentforce.pages.elements.modalwindows.FilterModalWindow.UserFilter.USER;
import static ru.t1.consulting.talentforce.pages.elements.table.Table.TableAlert.USER_FILTERS;
import static ru.t1.consulting.talentforce.pages.users.UsersPage.UserListButton.USERS_FILTER;
import static ru.t1.consulting.talentforce.steps.LoginSteps.openPage;

@Ui
@Owner("slavrentev")
@TmsLinks({@TmsLink("HRCRM-13792"), @TmsLink("HRCRM-12811")})
@Priority(PriorityLevel.HIGH)
@Epic("Пользователи")
@Feature("Список пользователей")
@DisplayName("Фильтр")
public class UserListFilterTest extends BaseTest {

    private final List<String> listFields = List.of("Шаблон", "Пользователь", "Имя", "Фамилия", "Отчество",
            "Логин", "Должность", "Основная роль", "Почта", "Телефон", "Тип пользователя", "Статус");
    private UserModel admin;
    private FilterModalWindow filer;
    private List<String> listUsers;

    @BeforeEach
    public void setUp() {
        admin = userManager.createAdmin();
        new Recovery(admin).clearRedisCache();
        listUsers = sql.getSQLUsers().getListUsersByFilter(LOGIN, admin.getUser_name()).stream().map(UserModel::getUser_name).toList();
        filer = openPage(admin, UsersPage.class).clickButton(USERS_FILTER, FilterModalWindow.class);
    }

    @AfterEach
    public void cleanUp() {
        userManager.deleteUser(admin);
    }

    @Test
    @AllureId("28123")
    @DisplayName("ТК1. Отображение информации фильтра")
    public void checkUserFilerInfo() {
        filer.checkFieldsClickable(listFields, true)
                .checkButtonClickable("Сбросить", false)
                .checkButtonClickable("Сохранить как шаблон", false)
                .checkButtonClickable("Применить", true);
    }

    @Test
    @AllureId("28127")
    @DisplayName("ТК2. Проверка фильтрации")
    public void checkUserFiltering() {
        filer.setValue(LOGIN, admin.getUser_name())
                .checkButtonClickable("Сбросить", true)
                .clickButton("Применить");
        step("Проверить применение фильтра", () ->
                page(UsersPage.class)
                        .checkUserCountInfo(listUsers.size())
                        .checkFilterActivityIcon(true)
                        .getUserTable()
                        .checkListValues(LOGIN.getName(), listUsers)
        );
        step("Проверить сохранение фильтра", () ->
                page(UsersPage.class).clickButton(USERS_FILTER, FilterModalWindow.class)
                        .checkCurrentFieldValue(LOGIN, admin.getUser_name())
                        .checkButtonClickable("Сбросить", true)
        );
    }

    @Test
    @AllureId("28128")
    @DisplayName("ТК3. Отображение заглушки")
    public void checkUserListStub() {
        filer.setValue(USER, "28128_check_stub")
                .clickButton("Применить");
        page(UsersPage.class)
                .checkUserCountInfo(0)
                .getUserTable()
                .checkTableAlert(USER_FILTERS);
    }
}
