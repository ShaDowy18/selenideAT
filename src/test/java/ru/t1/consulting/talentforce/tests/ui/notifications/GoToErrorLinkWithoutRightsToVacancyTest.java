package ru.t1.consulting.talentforce.tests.ui.notifications;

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
import ru.t1.consulting.talentforce.api.service.administration.Role;
import ru.t1.consulting.talentforce.db.model.UserModel;
import ru.t1.consulting.talentforce.db.model.VacancyModel;
import ru.t1.consulting.talentforce.pages.elements.Alert;
import ru.t1.consulting.talentforce.pages.notifications.NotificationsPage;
import ru.t1.consulting.talentforce.tests.BaseTest;
import ru.t1.consulting.talentforce.utils.annotation.Priority;
import ru.t1.consulting.talentforce.utils.annotation.PriorityLevel;
import ru.t1.consulting.talentforce.utils.annotation.Ui;

import static com.codeborne.selenide.Selenide.page;
import static ru.t1.consulting.talentforce.steps.LoginSteps.openPage;

@Ui
@Owner("atsurupa")
@Priority(PriorityLevel.LOW)
@Epic("Уведомления")
@Feature("Отображение")
@DisplayName("Страница уведомлений")
public class GoToErrorLinkWithoutRightsToVacancyTest extends BaseTest {

    private UserModel admin;
    private String roleId;
    private UserModel user;
    private VacancyModel vacancy;

    @BeforeEach
    public void createTD() {
        admin = userManager.createAdmin();
        roleId = userManager.createRole("for test 27877");
        EditRoleRequestModel recruiter = EditRoleRequestModel.builder()
                .record(roleId)
                .returnRecord(roleId)
                .hrpacVacancyDetail(CommonRolePermission.NOT.getValue())
                .build();
        new Role(admin).editRole(roleId, recruiter);
        user = userManager.createUser(roleId);
        vacancy = vacancyManager.createVacancy(user);
        userManager.addNotification(user.getId(), vacancy, true);
        openPage(user, NotificationsPage.class);
    }

    @AfterEach
    public void deleteTD() {
        userManager.deleteRole(roleId);
        userManager.deleteUser(user);
        userManager.deleteUser(admin);
        vacancyManager.deleteVacancy(vacancy);
    }

    @Test
    @AllureId("27877")
    @DisplayName("ТК4. Переход по гиперссылке к сущности, доступ к которой ограничен настройками роли")
    public void goToErrorLink() {
        page(NotificationsPage.class)
                .getNotification(1)
                .goToLink(vacancy.getName());
        new Alert().checkAlert("У Вас нет доступа к данной странице. " +
                "Свяжитесь с вашим системным администратором для получения соответствующих прав.", false);
    }
}