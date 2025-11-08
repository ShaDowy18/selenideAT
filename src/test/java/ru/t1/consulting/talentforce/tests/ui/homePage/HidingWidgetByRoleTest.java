package ru.t1.consulting.talentforce.tests.ui.homePage;

import com.codeborne.selenide.Selenide;
import io.qameta.allure.AllureId;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Owner;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import ru.t1.consulting.talentforce.api.schema.role.request.EditRoleRequestModel;
import ru.t1.consulting.talentforce.api.schema.rolesPermissions.CommonRolePermission;
import ru.t1.consulting.talentforce.api.service.administration.Recovery;
import ru.t1.consulting.talentforce.api.service.administration.Role;
import ru.t1.consulting.talentforce.db.model.UserModel;
import ru.t1.consulting.talentforce.pages.HomePage;
import ru.t1.consulting.talentforce.pages.administrationPanel.Administration.RolePages.RoleDetailViewPage;
import ru.t1.consulting.talentforce.tests.BaseTest;
import ru.t1.consulting.talentforce.utils.annotation.Priority;
import ru.t1.consulting.talentforce.utils.annotation.PriorityLevel;
import ru.t1.consulting.talentforce.utils.annotation.Ui;

import static io.qameta.allure.Allure.step;
import static ru.t1.consulting.talentforce.pages.administrationPanel.Administration.RolePages.RoleDetailViewPage.CustomSettingsActions.VIEW;
import static ru.t1.consulting.talentforce.steps.LoginSteps.openPage;

@Ui
@Owner("atsurupa")
@Priority(PriorityLevel.MEDIUM)
@Epic("Главная страница")
@Feature("Скрытие виджетов")
@DisplayName("Скрытие виджетов")
public class HidingWidgetByRoleTest extends BaseTest {

    private UserModel user;
    private UserModel admin;
    private String roleId;

    @BeforeEach
    public void preparedTD() {
        user = userManager.createUser();
        admin = userManager.createAdmin();
        roleId = userManager.createRole("Тест. Проверка скрытие виджета");
        new Role(admin).editRole(roleId);
        userManager.setRole(user, roleId);
    }

    @AfterEach
    public void deleteUser() {
        userManager.deleteUser(user);
        userManager.deleteRole(roleId);
        userManager.deleteUser(admin);
    }

    @Test
    @AllureId("921")
    @DisplayName("ТК1. Скрытие виджета \"Быстрые действия\"")
    public void hidingQuickActionWidget() {
        step("Подготовка ТД", () -> {
            EditRoleRequestModel recruiter = EditRoleRequestModel.builder()
                    .record(roleId)
                    .returnRecord(roleId)
                    .hrpacCoordinationRequestsCreate(CommonRolePermission.NOT.getValue())
                    .hrpacCandidatesCreate(CommonRolePermission.NOT.getValue())
                    .hrpacVacancyCreate(CommonRolePermission.NOT.getValue())
                    .build();
            new Role(admin).editRole(roleId, recruiter);
        });
        new Recovery(admin).clearRedisCache();
        openPage(user, HomePage.class)
                .checkVisibleWidget("Сохраненные шаблоны фильтров", true)
                .checkVisibleWidget("Инструкция", true)
                .checkVisibleWidget("Быстрые действия", false);
    }

    @Test
    @AllureId("912")
    @DisplayName("ТК2. Скрытие виджета \"Сохраненные шаблоны фильтров\"")
    public void hidingFilterTemplatesWidget() {
        step("Подготовка ТД", () -> {
            EditRoleRequestModel recruiter = EditRoleRequestModel.builder()
                    .record(roleId)
                    .returnRecord(roleId)
                    .hrpacCandidatesList(CommonRolePermission.NOT.getValue())
                    .hrpacVacancyList(CommonRolePermission.NOT.getValue())
                    .build();
            new Role(admin).editRole(roleId, recruiter);
        });
        openPage(user, HomePage.class)
                .checkVisibleWidget("Сохраненные шаблоны фильтров", false)
                .checkVisibleWidget("Инструкция", true)
                .checkVisibleWidget("Быстрые действия", true);
    }

    @Test
    @AllureId("906")
    @DisplayName("ТК3. Скрытие виджета \"Последние действия\"")
    public void hidingLastActionsWidget() {
        step("Подготовка ТД", () -> {
            EditRoleRequestModel recruiter = EditRoleRequestModel.builder()
                    .record(roleId)
                    .returnRecord(roleId)
                    .hrpacCandidatesDetail(CommonRolePermission.NOT.getValue())
                    .hrpacVacancyDetail(CommonRolePermission.NOT.getValue())
                    .build();
            new Role(admin).editRole(roleId, recruiter);
            openPage(admin, RoleDetailViewPage.class, roleId)
                    .selectValue("Отчеты и Дашборды", VIEW, "Нет")
                    .save();
            Selenide.closeWindow();
        });
        openPage(user, HomePage.class)
                .checkVisibleWidget("Сохраненные шаблоны фильтров", true)
                .checkVisibleWidget("Инструкция", true)
                .checkVisibleWidget("Быстрые действия", true)
                .checkVisibleWidget("Последние действия", false);
    }
}
