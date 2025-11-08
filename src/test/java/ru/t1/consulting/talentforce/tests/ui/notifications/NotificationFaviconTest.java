package ru.t1.consulting.talentforce.tests.ui.notifications;

import io.qameta.allure.AllureId;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Owner;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import ru.t1.consulting.talentforce.db.model.UserModel;
import ru.t1.consulting.talentforce.db.model.VacancyModel;
import ru.t1.consulting.talentforce.pages.HomePage;
import ru.t1.consulting.talentforce.pages.elements.tabs.MainNavigationSidebar;
import ru.t1.consulting.talentforce.tests.BaseTest;
import ru.t1.consulting.talentforce.utils.annotation.Priority;
import ru.t1.consulting.talentforce.utils.annotation.PriorityLevel;
import ru.t1.consulting.talentforce.utils.annotation.Ui;
import ru.t1.consulting.talentforce.utils.extentions.UiTestExtension;

import static com.codeborne.selenide.Selenide.page;
import static io.qameta.allure.Allure.step;
import static ru.t1.consulting.talentforce.steps.LoginSteps.openPage;

@Ui
@Owner("atsurupa")
@Priority(PriorityLevel.LOW)
@Epic("Уведомления")
@Feature("Фавикон")
@DisplayName("Фавикон непрочитанных уведомлений")
public class NotificationFaviconTest extends BaseTest {

    private UserModel user;
    private VacancyModel vacancy;

    @BeforeEach
    public void createTD() {
        user = userManager.createUser(UiTestExtension.idRoleAutoRecruiter);
        vacancy = vacancyManager.createVacancy(user);
        userManager.addNotification(user.getId(), vacancy, false);
        openPage(user, HomePage.class);
    }

    @AfterEach
    public void deleteTD() {
        userManager.deleteUser(user);
        vacancyManager.deleteVacancy(vacancy);
    }

    @Test
    @AllureId("27878")
    @DisplayName("Проверка фавикона непрочитанных уведомлений")
    public void checkNotificationFavicon() {
        page(HomePage.class)
                .checkFavicon(true);
        step("Проверить, что на иконке уведомлений в боковом меню отображается индикатор непрочитанных уведомлений (синяя точка)", () ->
                page(MainNavigationSidebar.class)
                        .checkNewNotificationIcon(true));
        step("Проверить текст модуля уведомлений (при наличии новых уведомлений) ", () ->
                page(MainNavigationSidebar.class)
                        .openNavigationSidebar()
                        .checkNotificationModule(1));
    }
}
