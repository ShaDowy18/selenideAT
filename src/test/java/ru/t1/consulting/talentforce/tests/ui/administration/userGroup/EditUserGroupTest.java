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
import ru.t1.consulting.talentforce.pages.administrationPanel.Administration.UserGroupsPages.UserGroupsEditViewPage;
import ru.t1.consulting.talentforce.pages.administrationPanel.Administration.UserGroupsPages.UserGroupsPage;
import ru.t1.consulting.talentforce.tests.BaseTest;
import ru.t1.consulting.talentforce.utils.annotation.Priority;
import ru.t1.consulting.talentforce.utils.annotation.PriorityLevel;
import ru.t1.consulting.talentforce.utils.annotation.Ui;

import static com.codeborne.selenide.Selenide.page;
import static io.qameta.allure.Allure.step;
import static ru.t1.consulting.talentforce.pages.administrationPanel.Administration.UserGroupsPages.UserGroupDetailViewPage.Fields.*;
import static ru.t1.consulting.talentforce.steps.LoginSteps.openPage;

@Ui
@TmsLink("HRCRM-13172")
@Priority(PriorityLevel.HIGH)
@Epic("Администрирование")
@Feature("Пользователи")
@DisplayName("Группы пользователей")
public class EditUserGroupTest extends BaseTest {

    private final String groupName = "Тестовая группа 387";
    private UserModel admin;
    private String groupId;

    @BeforeEach
    public void createTD() {
        admin = userManager.createAdmin();
        groupId = sql.getSQLUsers().createUserGroup(groupName);
        new Recovery(admin).clearRedisCache();
        openPage(admin, UserGroupsPage.class);
    }

    @AfterEach
    public void deleteTD() {
        userManager.deleteUser(admin);
        sql.getSQLUsers().deleteUserGroupById(groupId);
    }

    @Test
    @AllureId("387")
    @DisplayName("ТК2. Редактирование группы пользователей")
    public void editUserGroup() {
        String groupNameNew = "Тестовая группа отредактированная";
        page(UserGroupsPage.class)
                .editUserGroup(groupName);
        step("Внести изменения в форме редактирования Группы пользователей", () ->
                page(UserGroupsEditViewPage.class)
                        .setGroupName(groupNameNew)
                        .setCheckbox(true)
                        .inputDescription("Описание для \"" + groupNameNew + "\"")
                        .inputAssigner(admin.getLast_name() + " " + admin.getFirst_name()))
                .clickSave();
        step("Проверить, что внесенные изменения сохранены в форме просмотре Группы пользователей", () -> {
            page(UserGroupDetailViewPage.class)
                    .checkField(name, groupNameNew)
                    .checkField(assigned_user_id, admin.getLast_name() + " " + admin.getFirst_name())
                    .checkField(description, "Описание для \"" + groupNameNew + "\"");
            openPage(UserGroupsPage.class)
                    .checkActiveInheritedCheckbox(groupNameNew);
        });
    }
}
