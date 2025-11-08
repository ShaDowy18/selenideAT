package ru.t1.consulting.talentforce.tests.ui.users.userList;

import io.qameta.allure.*;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import ru.t1.consulting.talentforce.db.model.UserModel;
import ru.t1.consulting.talentforce.pages.elements.modalwindows.ColumnSettingModalWindow;
import ru.t1.consulting.talentforce.pages.elements.table.UserTable;
import ru.t1.consulting.talentforce.pages.users.UsersPage;
import ru.t1.consulting.talentforce.tests.BaseTest;
import ru.t1.consulting.talentforce.utils.annotation.Priority;
import ru.t1.consulting.talentforce.utils.annotation.PriorityLevel;
import ru.t1.consulting.talentforce.utils.annotation.Ui;

import java.util.ArrayList;
import java.util.List;

import static com.codeborne.selenide.Selenide.page;
import static io.qameta.allure.Allure.step;
import static ru.t1.consulting.talentforce.pages.elements.table.UserTable.UserTableColumn.*;
import static ru.t1.consulting.talentforce.steps.LoginSteps.openPage;

@Ui
@Owner("slavrentev")
@TmsLinks({@TmsLink("HRCRM-13792"), @TmsLink("HRCRM-12811")})
@Priority(PriorityLevel.HIGH)
@Epic("Пользователи")
@Feature("Список пользователей")
@DisplayName("Настройка столбцов")
public class UserListColumnSettingsTest extends BaseTest {

    private UserModel admin;
    private UserTable userTable;
    private List<String> listColumns;

    @BeforeEach
    public void setUp() {
        listColumns = new ArrayList<>(List.of("Пользователь", "Логин", "Основная роль", "Статус", "Должность", "Почта", "Телефон", "Тип пользователя"));
        admin = userManager.createAdmin();
        userTable = openPage(admin, UsersPage.class).getUserTable();
    }

    @AfterEach
    public void cleanUp() {
        userManager.deleteUser(admin);
    }

    @Test
    @AllureId("28129")
    @DisplayName("ТК1. Отображение полей настройки столбцов")
    public void checkDisplayingUserTableColumnSettings() {
        userTable.clickSettingColumnsButton()
                .checkColumns(listColumns);
        step("Проверить возможность изменения полей", () -> {
            page(ColumnSettingModalWindow.class)
                    .checkColumn(USER, false, false)
                    .checkColumn(LOGIN, true, true)
                    .checkColumn(MAIN_ROLE, true, true)
                    .checkColumn(STATUS, true, true)
                    .checkColumn(EMAIL, true, true)
                    .checkColumn(PHONE, true, true)
                    .checkColumn(USER_TYPE, true, true);
        });
        step("Проверить отображение кнопок", () -> {
            page(ColumnSettingModalWindow.class)
                    .checkButtonClickable("Применить", true)
                    .checkButtonClickable("Сбросить", false);
        });
    }

    @Test
    @AllureId("28130")
    @DisplayName("ТК2. Проверка настройки столбцов")
    public void checkSetUpUserTableColumns() {
        userTable.clickSettingColumnsButton()
                .setColumnVisible(USER_TYPE, false)
                .checkButtonClickable("Сбросить", true)
                .clickButton("Сбросить");
        page(ColumnSettingModalWindow.class)
                .checkColumn(USER_TYPE, true, true)
                .setColumnVisible(USER_TYPE, false)
                .clickButton("Применить");
        listColumns.remove(USER_TYPE.getName());
        userTable.checkHeadings(listColumns)
                .clickSettingColumnsButton().checkColumn(USER_TYPE, true, false)
                .checkButtonClickable("Сбросить", false);
    }
}
