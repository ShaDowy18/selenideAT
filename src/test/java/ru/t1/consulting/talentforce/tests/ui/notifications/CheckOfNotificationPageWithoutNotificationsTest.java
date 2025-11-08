package ru.t1.consulting.talentforce.tests.ui.notifications;

import com.codeborne.selenide.Selenide;
import io.qameta.allure.AllureId;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Owner;
import org.junit.jupiter.api.*;
import ru.t1.consulting.talentforce.db.model.UserModel;
import ru.t1.consulting.talentforce.pages.BasePage;
import ru.t1.consulting.talentforce.pages.administrationPanel.Administration.NotificationsConfigPage;
import ru.t1.consulting.talentforce.pages.notifications.NotificationsPage;
import ru.t1.consulting.talentforce.tests.BaseTest;
import ru.t1.consulting.talentforce.utils.annotation.Priority;
import ru.t1.consulting.talentforce.utils.annotation.PriorityLevel;
import ru.t1.consulting.talentforce.utils.annotation.Ui;
import ru.t1.consulting.talentforce.utils.extentions.UiTestExtension;

import static com.codeborne.selenide.Selenide.page;
import static ru.t1.consulting.talentforce.steps.LoginSteps.openPage;

@Ui
@Priority(PriorityLevel.MEDIUM)
@Owner("atsurupa")
@Epic("Уведомления")
@Feature("Отображение")
@DisplayName("Страница уведомлений")
public class CheckOfNotificationPageWithoutNotificationsTest extends BaseTest {

    private static int quantityOfDays;
    private UserModel user;

    @BeforeAll
    public static void getQuantityOfDays() {
        UserModel admin = userManager.createAdmin();
        quantityOfDays = openPage(admin, NotificationsConfigPage.class).getStorageTimeOfNotification();
        Selenide.closeWebDriver();
        userManager.deleteUser(admin);
    }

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
    @AllureId("27847")
    @DisplayName("ТК1. Отображение элементов страницы уведомлений (при отсутствии уведомлений)")
    public void checkPageNoNotifications() {
        page(NotificationsPage.class)
                .checkBreadCrumbs(BasePage.PageItems.NOTIFICATION, "Уведомления")
                .checkMessageBelowBreadCrumbs("События об изменениях статуса кандидатов, вакансий, новых комментариях");
        page(NotificationsPage.class)
                .checkMessageAboutStorageTime(quantityOfDays)
                .checkSettingsButton()
                .checkReadAllButton(false, 0);
    }
}
