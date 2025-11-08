package ru.t1.consulting.talentforce.tests.ui.administration.userGroup;

import io.qameta.allure.AllureId;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.TmsLink;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import ru.t1.consulting.talentforce.api.service.administration.Recovery;
import ru.t1.consulting.talentforce.db.model.UserModel;
import ru.t1.consulting.talentforce.pages.administrationPanel.Administration.UserGroupsPages.UserGroupDetailViewPage;
import ru.t1.consulting.talentforce.tests.BaseTest;
import ru.t1.consulting.talentforce.utils.annotation.Priority;
import ru.t1.consulting.talentforce.utils.annotation.PriorityLevel;
import ru.t1.consulting.talentforce.utils.annotation.Ui;
import ru.t1.consulting.talentforce.utils.extentions.UiTestExtension;

import static com.codeborne.selenide.Selenide.page;
import static ru.t1.consulting.talentforce.steps.LoginSteps.openPage;

@Ui
@TmsLink("HRCRM-13172")
@Priority(PriorityLevel.HIGH)
@Epic("Администрирование")
@Feature("Пользователи")
@DisplayName("Группы пользователей")
public class AddUserToGroupTest extends BaseTest {

    private UserModel admin;
    private UserModel user;
    private String groupId;

    @BeforeEach
    public void createTD() {
        admin = userManager.createAdmin();
        user = userManager.createUser(UiTestExtension.idRoleAutoRecruiter);
        groupId = sql.getSQLUsers().createUserGroup("Тестовая группа 385");
        new Recovery(admin).clearRedisCache();
        openPage(admin, UserGroupDetailViewPage.class, groupId);
    }

    @AfterEach
    public void deleteTD() {
        userManager.deleteUser(admin);
        userManager.deleteUser(user);
        sql.getSQLUsers().deleteUserGroupById(groupId);
    }

    @Test
    @AllureId("385")
    @DisplayName("ТК4. Добавление пользователя в группу")
    public void addUserToGroup() {
        page(UserGroupDetailViewPage.class)
                .clickAddUserToGroup()
                .clickChoose()
                .addUserToGroup(user)
                .checkVisibilityOfUserInGroup(user);
    }
}