package ru.t1.consulting.talentforce.pages;

import com.codeborne.selenide.Condition;
import com.codeborne.selenide.Selenide;
import com.codeborne.selenide.SelenideElement;
import io.qameta.allure.Step;
import ru.t1.consulting.talentforce.db.model.UserModel;
import ru.t1.consulting.talentforce.pages.components.regular.RegularButton;
import ru.t1.consulting.talentforce.pages.elements.Alert;
import ru.t1.consulting.talentforce.utils.annotation.Page;
import ru.t1.consulting.talentforce.utils.annotation.Title;

import java.time.Duration;

import static com.codeborne.selenide.Condition.cssValue;
import static com.codeborne.selenide.Condition.text;
import static com.codeborne.selenide.Selenide.$x;
import static io.qameta.allure.Allure.step;

/**
 * Страница авторизации
 */

@Title(name = "Авторизация")
@Page(url = "")
public class LoginPage extends BasePage {

    SelenideElement name = $x("//input[@name='login']");
    SelenideElement pass = $x("//input[@name='password']");

    public void login(UserModel user) {
        step("Авторизоваться под пользователем: " + user.getUser_name(), () -> {
            inputLogPass(user);
            clickLoginButton();
            Selenide.sleep(1000);
            $x("//*[@class='circular']").shouldNotBe(visible, Duration.ofSeconds(30));
            if ($x("//div[contains(@class,'alert')]/child::p[contains(text(), 'По данному аккаунту есть активная сессия.')]").is(visible)) {
                Selenide.sleep(1000);
                clickConfirmLoginButton();
            }
            checkCompanyLogo();
        });
    }

    public LoginPage inputLogPass(UserModel user) {
        step("Ввести логин и пароль", () -> {
            name.shouldBe(Condition.enabled, Duration.ofSeconds(30)).sendKeys(user.getUser_name());
            pass.sendKeys("1");
        });
        return this;
    }

    public LoginPage inputLogPass(final String login, final String password) {
        step("Ввести логин и пароль", () -> {
            name.sendKeys(login);
            pass.sendKeys(password);
        });
        return this;
    }

    /**
     * Кликнуть по кнопке "Войти"
     */
    public LoginPage clickLoginButton() {
        RegularButton.byText("Войти").click();
        return this;
    }

    /**
     * Кликнуть по кнопке "Подтвердить вход"
     */
    public LoginPage clickConfirmLoginButton() {
        RegularButton.byText("Подтвердить вход").click();
        return this;
    }

    @Step("Кликнуть по пиктограмме видимости пароля")
    public LoginPage clickPassEye() {
        $x("//ancestor::i[@class='el-input__icon el-icon-eye']").click();
        return this;
    }

    @Step("Проверить отображение уведомления с текстом \"{alertText}\"")
    public LoginPage checkActiveSessionAlert(String alertText) {
        $x("//div[contains(@class,'alert')]")
                .shouldBe(visible)
                .shouldHave(text(alertText));
        return this;
    }

    @Step("Проверить видимость пароля")
    public LoginPage checkPassVisibility(boolean expectedVisibility) {
        pass.shouldHave(Condition.attribute("type", expectedVisibility ? "text" : "password"));
        return this;
    }

    @Step("Проверить отображение информационного сообщения с текстом \"Вы должны указать правильные логин и пароль.\"")
    public void checkErrorIncorrectLoginOrPass() {
        new Alert().checkStatus(false).checkText("Вы должны указать правильные логин и пароль.");
        $x("//*[@class='authError']").shouldHave(text("Неверная пара логин-пароль"));
    }

    @Step("Проверить наличие временного всплывающего сообщения \"Заполните это поле\"")
    public void checkErrorEmptyLogin() {
        name.shouldHave(cssValue("background-color", "rgba(255, 225, 222, 1)"))
                .shouldHave(cssValue("border-top-color", "rgba(252, 49, 30, 1)"));
        pass.shouldHave(cssValue("background-color", "rgba(255, 225, 222, 1)"))
                .shouldHave(cssValue("border-top-color", "rgba(252, 49, 30, 1)"));
        $x("//div[./*[@class='el-input big']]//div[@class='el-form-item__error']").shouldHave(Condition.text("Необходимо заполнить поле"));
        $x("//div[./*[@class='password']]//div[@class='el-form-item__error']").shouldHave(Condition.text("Необходимо заполнить поле"));
    }
}
