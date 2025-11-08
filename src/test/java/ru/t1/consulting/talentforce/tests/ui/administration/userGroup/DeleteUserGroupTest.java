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

import static com.codeborne.selenide.Selenide.page;
import static ru.t1.consulting.talentforce.steps.LoginSteps.openPage;

@Ui
@TmsLink("HRCRM-13172")
@Priority(PriorityLevel.HIGH)
@Epic("Администрирование")
@Feature("Пользователи")
@DisplayName("Группы пользователей")
public class DeleteUserGroupTest extends BaseTest {

    private final String groupName = "Тестовая группа 386";
    private final String groupName2 = "Тестовая группа 386-2";
    private UserModel admin;
    private String groupId;
    private String groupId2;

    @BeforeEach
    public void createTD() {
        admin = userManager.createAdmin();
        groupId = sql.getSQLUsers().createUserGroup(groupName);
        groupId2 = sql.getSQLUsers().createUserGroup(groupName2);
        new Recovery(admin).clearRedisCache();
        openPage(admin, UserGroupDetailViewPage.class, groupId);
    }

    @AfterEach
    public void deleteTD() {
        userManager.deleteUser(admin);
        sql.getSQLUsers().deleteUserGroupById(groupId);
        sql.getSQLUsers().deleteUserGroupById(groupId2);
    }

    @Test
    @AllureId("386")
    @DisplayName("ТК3. Удаление группы пользователей")
    public void deleteUserGroup() {
        page(UserGroupDetailViewPage.class)
                .deleteGroup()
                .checkUserGroupVisibility(groupName2, true)
                .checkUserGroupVisibility(groupName, false)
                .selectGroups(groupName2)
                .massDeleteGroups(1)
                .checkUserGroupVisibility(groupName2, false);
    }
}
