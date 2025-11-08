package ru.t1.consulting.talentforce.tests.ui.notifications.notificationSettings;

import io.qameta.allure.AllureId;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Owner;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import ru.t1.consulting.talentforce.db.model.UserModel;
import ru.t1.consulting.talentforce.pages.BasePage;
import ru.t1.consulting.talentforce.pages.notifications.NotificationSettingsPage;
import ru.t1.consulting.talentforce.pages.notifications.NotificationsPage;
import ru.t1.consulting.talentforce.tests.BaseTest;
import ru.t1.consulting.talentforce.utils.annotation.Priority;
import ru.t1.consulting.talentforce.utils.annotation.PriorityLevel;
import ru.t1.consulting.talentforce.utils.annotation.Ui;
import ru.t1.consulting.talentforce.utils.extentions.UiTestExtension;

import static com.codeborne.selenide.Selenide.page;
import static ru.t1.consulting.talentforce.steps.LoginSteps.openPage;

@Ui
@Owner("atsurupa")
@Priority(PriorityLevel.MEDIUM)
@Epic("Уведомления")
@Feature("Настройка")
@DisplayName("Настройка уведомлений")
public class CheckNotificationSettingsPageWithoutNotificationsTest extends BaseTest {

    private UserModel user;

    @BeforeEach
    public void createTD() {
        user = userManager.createUser(UiTestExtension.idRoleAutoRecruiter);
        openPage(user, NotificationsPage.class);
    }

    @AfterEach
    public void deleteTD() {
        userManager.deleteUser(user);
    }

    @Test
    @AllureId("27848")
    @DisplayName("ТК1. Отображение элементов страницы Настройки уведомлений (при отсутствии уведомлений)")
    public void checkNotificationSettingsPage() {
        page(NotificationsPage.class)
                .clickSettingsButton()
                .checkBreadCrumbs(BasePage.PageItems.NOTIFICATION, "Уведомления", "Настройки уведомлений")
                .checkMessageBelowBreadCrumbs("События об изменениях статуса кандидатов, вакансий, новых комментариях");
        page(NotificationSettingsPage.class)
                .checkButton("Включить все", false)
                .checkButton("Отключить все", false)
                .checkNoNotificationSettings(user)
                .goToNotificationPage()
                .checkSettingsButton();
    }
}