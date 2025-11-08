package ru.t1.consulting.talentforce.tests.ui.administration.userGroup;

import io.qameta.allure.AllureId;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.TmsLink;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import ru.t1.consulting.talentforce.db.model.UserModel;
import ru.t1.consulting.talentforce.pages.administrationPanel.Administration.AdministrationPage;
import ru.t1.consulting.talentforce.pages.administrationPanel.Administration.UserGroupsPages.UserGroupDetailViewPage;
import ru.t1.consulting.talentforce.pages.administrationPanel.Administration.UserGroupsPages.UserGroupsPage;
import ru.t1.consulting.talentforce.tests.BaseTest;
import ru.t1.consulting.talentforce.utils.annotation.Priority;
import ru.t1.consulting.talentforce.utils.annotation.PriorityLevel;
import ru.t1.consulting.talentforce.utils.annotation.Ui;

import static com.codeborne.selenide.Selenide.page;
import static ru.t1.consulting.talentforce.pages.administrationPanel.Administration.AdministrationPage.AdministrationSections.CREATE_USER_GROUPS;
import static ru.t1.consulting.talentforce.pages.administrationPanel.Administration.UserGroupsPages.UserGroupDetailViewPage.Fields.name;
import static ru.t1.consulting.talentforce.steps.LoginSteps.openPage;

@Ui
@TmsLink("HRCRM-13172")
@Priority(PriorityLevel.HIGH)
@Epic("Администрирование")
@Feature("Пользователи")
@DisplayName("Группы пользователей")
public class CreateUserGroupTest extends BaseTest {

    private final String groupName = "Тестовая группа 388";
    private UserModel admin;

    @BeforeEach
    public void createTD() {
        admin = userManager.createAdmin();
        openPage(admin, AdministrationPage.class);
    }

    @AfterEach
    public void deleteTD() {
        userManager.deleteUser(admin);
        sql.getSQLUsers().deleteUserGroup(groupName);
    }

    @Test
    @AllureId("388")
    @DisplayName("ТК1. Создание группы пользователей")
    public void createUserGroup() {
        page(AdministrationPage.class)
                .goToSubsection(CREATE_USER_GROUPS, UserGroupsPage.class)
                .createUserGroup()
                .setGroupName(groupName)
                .clickSave();
        page(UserGroupDetailViewPage.class)
                .checkField(name, groupName);
    }
}
