package ru.t1.consulting.talentforce.tests.ui.notifications;

import com.codeborne.selenide.Selenide;
import io.qameta.allure.AllureId;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Owner;
import org.junit.jupiter.api.*;
import ru.t1.consulting.talentforce.db.model.UserModel;
import ru.t1.consulting.talentforce.db.model.VacancyModel;
import ru.t1.consulting.talentforce.pages.BasePage;
import ru.t1.consulting.talentforce.pages.administrationPanel.Administration.NotificationsConfigPage;
import ru.t1.consulting.talentforce.pages.notifications.NotificationsPage;
import ru.t1.consulting.talentforce.pages.vacancies.VacancyViewPage;
import ru.t1.consulting.talentforce.tests.BaseTest;
import ru.t1.consulting.talentforce.utils.annotation.Priority;
import ru.t1.consulting.talentforce.utils.annotation.PriorityLevel;
import ru.t1.consulting.talentforce.utils.annotation.Ui;
import ru.t1.consulting.talentforce.utils.extentions.UiTestExtension;

import static com.codeborne.selenide.Selenide.page;
import static io.qameta.allure.Allure.step;
import static ru.t1.consulting.talentforce.steps.LoginSteps.openPage;

@Ui
@Priority(PriorityLevel.MEDIUM)
@Owner("atsurupa")
@Epic("Уведомления")
@Feature("Отображение")
@DisplayName("Страница уведомлений")
public class CheckOfNotificationPageTest extends BaseTest {

    private static UserModel admin;
    private static int quantityOfDays;
    private UserModel user;
    private VacancyModel vacancy;
    private VacancyModel vacancy2;
    private String date1;
    private String date2;

    @BeforeAll
    public static void getQuantityOfDays() {
        admin = userManager.createAdmin();
        quantityOfDays = openPage(admin, NotificationsConfigPage.class).getStorageTimeOfNotification();
        Selenide.closeWebDriver();
    }

    @AfterAll
    public static void deleteAdmin() {
        userManager.deleteUser(admin);
    }

    @BeforeEach
    public void createTD() {
        user = userManager.createUser(UiTestExtension.idRoleAutoRecruiter);
        vacancy = vacancyManager.createVacancy(user);
        vacancy2 = vacancyManager.createVacancy(user);
        date1 = userManager.addNotification(user.getId(), vacancy, true);
        Selenide.sleep(1000);
        date2 = userManager.addNotification(user.getId(), vacancy2, false);
        openPage(user, NotificationsPage.class);
    }

    @AfterEach
    public void deleteTD() {
        userManager.deleteUser(user);
        vacancyManager.deleteVacancy(vacancy);
        vacancyManager.deleteVacancy(vacancy2);
    }

    @Test
    @Tag("Smoke")
    @AllureId("27850")
    @DisplayName("ТК2. Отображение элементов страницы уведомлений")
    public void checkPageElements() {
        step("Проверить навигационную цепочку", () ->
                page(NotificationsPage.class)
//                        .checkBreadCrumbs(BasePage.PageItems.NOTIFICATION, "Уведомления(1)")
                        .checkMessageBelowBreadCrumbs("События об изменениях статуса кандидатов, вакансий, новых комментариях"));
        step("Проверить отображение элементов страницы", () ->
                page(NotificationsPage.class)
                        .checkNumberOfAllNotifications(2)
                        .checkSettingsButton()
                        .checkReadAllButton(true, 1)
                        .checkMessageAboutStorageTime(quantityOfDays));
        step("Проверить отображение элементов уведомления", () -> {
            page(NotificationsPage.class)
                    .getNotification(1)
                    .checkNotification("Вакансия " + vacancy2.getName() + " отменена", date1)
                    .checkReadOfNotification(false);
            page(NotificationsPage.class)
                    .getNotification(2)
                    .checkNotification("Вакансия " + vacancy.getName() + " отменена", date2)
                    .checkReadOfNotification(true);
        });
        page(NotificationsPage.class)
                .getNotification(1)
                .checkTooltip();
        step("Проверить гиперссылку в уведомлении", () -> {
            page(NotificationsPage.class)
                    .getNotification(vacancy2.getName(), 1)
                    .goToLink(vacancy2.getName());
            page(VacancyViewPage.class)
                    .checkNameVacancy(vacancy2.getName());
        });
    }

    @Test
    @AllureId("27856")
    @DisplayName("ТК3. Пометить все уведомления как прочитанные")
    public void goToLinkFromNotification() {
        page(NotificationsPage.class)
                .clickReadAllButton(1)
                .checkReadAllButton(false, 0)
                .getNotification(1)
                .checkReadOfNotification(true);
        page(NotificationsPage.class)
                .getNotification(2)
                .checkReadOfNotification(true);
    }
}
