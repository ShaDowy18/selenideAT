package ru.t1.consulting.talentforce.tests.ui.system.autorization;

import com.codeborne.selenide.Selenide;
import io.qameta.allure.AllureId;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.TmsLink;
import org.junit.jupiter.api.*;
import ru.t1.consulting.talentforce.api.service.Logout;
import ru.t1.consulting.talentforce.db.model.UserModel;
import ru.t1.consulting.talentforce.pages.HomePage;
import ru.t1.consulting.talentforce.pages.LoginPage;
import ru.t1.consulting.talentforce.pages.candidates.CandidatePage;
import ru.t1.consulting.talentforce.pages.elements.tabs.MainNavigationSidebar;
import ru.t1.consulting.talentforce.tests.BaseTest;
import ru.t1.consulting.talentforce.utils.annotation.Priority;
import ru.t1.consulting.talentforce.utils.annotation.PriorityLevel;
import ru.t1.consulting.talentforce.utils.annotation.Ui;

import static com.codeborne.selenide.Selenide.page;
import static io.qameta.allure.Allure.step;
import static ru.t1.consulting.talentforce.steps.LoginSteps.openPage;
import static ru.t1.consulting.talentforce.utils.extentions.UiTestExtension.idRoleAutoRecruiter;


@Ui
@TmsLink("HRCRM-1677")
@Priority(PriorityLevel.VERY_HIGH)
@Epic("Авторизация")
@Feature("Авторизация в системе")
@DisplayName("Авторизация в системе")
public class AuthorizationInSystemTest extends BaseTest {

    private UserModel user;

    @BeforeEach
    public void prepareTD() {
        user = userManager.createUser(idRoleAutoRecruiter);
        new Logout(user).logout();
    }

    @AfterEach
    public void deleteTD() {
        userManager.deleteUser(user);
    }

    @Test
    @AllureId("612")
    @Tag("Smoke")
    @DisplayName("ТК1. Авторизация с корректными данными")
    public void correctAuthorization() {
        openPage(LoginPage.class)
                .inputLogPass(user)
                .clickPassEye()
                .checkPassVisibility(true)
                .clickPassEye()
                .checkPassVisibility(false)
                .clickLoginButton();
        page(MainNavigationSidebar.class)
                .checkCompanyLogo();
    }

    @Test
    @AllureId("553")
    @DisplayName("ТК2. Авторизация с некорректными данными")
    public void incorrectAuthorization() {
        openPage(LoginPage.class)
                .inputLogPass(gtd.getRandomFirstName(), gtd.getPassword())
                .clickLoginButton()
                .checkErrorIncorrectLoginOrPass();
    }

    @Test
    @AllureId("552")
    @DisplayName("ТК3. Авторизация с пустым полем логина")
    public void authorizationWithEmptyLogin() {
        openPage(LoginPage.class)
                .clickLoginButton()
                .checkErrorEmptyLogin();
    }

    @Test
    @AllureId("25079")
    @Tag("Smoke")
    @DisplayName("ТК4. Авторизация в системе с активной сессией (дизайн 3.0)")
    public void authorizationWithActiveSession() {
        step("Авторизоваться первым пользователем ", () ->
                openPage(user, HomePage.class));
        Selenide.closeWebDriver();
        step("Авторизоваться вторым пользователем под УЗ первого", () ->
                openPage(LoginPage.class)
                        .inputLogPass(user)
                        .clickLoginButton())
                .checkActiveSessionAlert("По данному аккаунту есть активная сессия. При новой авторизации текущая активная сессия завершится.")
                .clickConfirmLoginButton()
                .checkCompanyLogo();
    }

    @Test
    @AllureId("25080")
    @Tag("Smoke")
    @DisplayName("ТК5. Уведомление пользователя об окончании сессии (дизайн 3.0)")
    public void notifyingUserAboutEndOfTheSession() {
        openPage(user, CandidatePage.class)
                .checkHeader();
        step("Авторизоваться вторым пользователем под УЗ первого", () -> {
            Selenide.inNewBrowser(() ->
                    openPage(user, CandidatePage.class)
                            .checkHeader());
            Selenide.closeWebDriver();
        });
        step("Проверить, что первого пользователя принудительно выкидывает на страницу авторизации при попытке совершить действие", () -> {
            Selenide.switchTo().window(0);
            page(LoginPage.class)
                    .checkActiveSessionAlert("Произведен вход с другого устройства. Если это не вы обратитесь к администратору.");
        });
    }

}
