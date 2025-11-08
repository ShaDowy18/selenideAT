package ru.t1.consulting.talentforce.tests.ui.users.userCard;

import com.codeborne.selenide.Selenide;
import io.qameta.allure.*;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import ru.t1.consulting.talentforce.api.service.administration.Recovery;
import ru.t1.consulting.talentforce.db.model.UserModel;
import ru.t1.consulting.talentforce.pages.elements.modalwindows.users.RoleModalWindow;
import ru.t1.consulting.talentforce.pages.elements.modalwindows.users.StatusModalWindow;
import ru.t1.consulting.talentforce.pages.users.UsersViewPage;
import ru.t1.consulting.talentforce.tests.BaseTest;
import ru.t1.consulting.talentforce.utils.annotation.Ui;

import java.util.List;

import static ru.t1.consulting.talentforce.pages.elements.table.UserRoleTable.RoleTableColumn.DESCRIPTION;
import static ru.t1.consulting.talentforce.pages.elements.table.UserRoleTable.RoleTableColumn.NAME;
import static ru.t1.consulting.talentforce.steps.LoginSteps.openPage;

@Ui
@Owner("svfedorov")
@TmsLinks(@TmsLink("HRCRM-13792"))
@Epic("Пользователи")
@Feature("Карточка пользователя")
@DisplayName("Отображение информации")
@Story("Сабпанели")
public class SubPanelsTest extends BaseTest {


    private UserModel admin;
    private UserModel testUser;

    @BeforeEach
    public void setUp() {
        admin = userManager.createAdmin();
        testUser = userManager.createUser();
        new Recovery(admin).clearRedisCache();
    }

    @AfterEach
    public void cleanUser() {
        userManager.deleteUser(testUser);
        userManager.deleteUser(admin);
    }


    @Test
    @AllureId("28235")
    @DisplayName("Проверка сабпанели История")
    public void checkHistorySubPanel() {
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
    @AllureId("28236")
    @DisplayName("Проверка сабпанели Роли")
    public void checkRoleSubPanel() {
        String randomRole = sql.getNameUserRole();
        UsersViewPage userPage = openPage(admin, UsersViewPage.class, testUser.getId());
        userPage.goToTab(UsersViewPage.Tabs.ROLES)
                .checkButtonVisible("Добавить роль", true)
                .getRoleTable()
                .checkHeadings(List.of(NAME.getName(), DESCRIPTION.getName()));
        userPage.clickButton("Добавить роль", RoleModalWindow.class)
                .checkModalWindow()
                .checkErrorField()
//                .checkDropDownOptions()
                .chooseOption(randomRole)
                .clickButton("Изменить", UsersViewPage.class)
                .checkAlert("Роли успешно изменены")
                .getRoleTable()
                .checkValue(NAME, randomRole);
    }
}
