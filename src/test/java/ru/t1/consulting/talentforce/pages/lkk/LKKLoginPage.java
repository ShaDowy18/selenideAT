package ru.t1.consulting.talentforce.pages.lkk;

import com.codeborne.selenide.Condition;
import com.codeborne.selenide.SelenideElement;
import io.qameta.allure.Step;
import lombok.SneakyThrows;
import ru.t1.consulting.talentforce.pages.BasePage;
import ru.t1.consulting.talentforce.pages.elements.Alert;
import ru.t1.consulting.talentforce.utils.annotation.Page;
import ru.t1.consulting.talentforce.utils.annotation.Title;

import java.util.Objects;

import static com.codeborne.selenide.Selenide.$x;
import static com.codeborne.selenide.Selenide.executeJavaScript;

/**
 * Страница логина в личный кабинет кандидата
 */

@Title(name = "Авторизация в личный кабинет кандидата")
@Page(url = "")
public class LKKLoginPage extends BasePage {

    @Step("Клик по кнопке \"Войти\"")
    public void clickLogIn() {
        $x("//button[text()='Войти']").shouldBe(Condition.enabled).click();
    }

    @Step("Ввести логин")
    public LKKLoginPage inputLogin(String login) {
        $x("//input[@type='login']").shouldBe(Condition.enabled).sendKeys(login);
        return this;
    }

    @Step("Ввести пароль")
    public LKKLoginPage inputPassword(String password) {
        $x("//input[@type='password']").shouldBe(Condition.enabled).sendKeys(password);
        return this;
    }

    @Step("Отправить на почту разовый пароль")
    public LKKLoginPage clickSendOneTimePassword() {
        $x("//button[text()='Отправить пароль на E-mail']").shouldBe(Condition.enabled).click();
        return this;
    }

    @Step("Проверить всплывающее сообщение")
    public LKKLoginPage checkAlertMessage(String textMessage) {
        new Alert().checkText(textMessage);
        return this;
    }

    @SneakyThrows
    @Step("Проверить согласие на обработку персональных данных")
    public LKKLoginPage checkConsentPersonalDataProcessing() {
        // $x("//a[text()='обработку персональных данных']").download(); //todo разобраться с ошибкой на удаленном прогоне
        $x("//a[contains(.,'персональных данных')]").shouldHave(Condition.href("/proxy.php?className=login&action=get_pdf&file_request=true"));
        return this;
    }

    @Step("Проверить выделение полей цветом при некорректных значениях")
    public LKKLoginPage checkFieldHighlighting(String nameField) {
        $x("//input[@placeholder='" + nameField + "']")
                .shouldHave(Condition.cssValue("border", "1px solid rgb(204, 14, 14)"));
        return this;
    }

    @Step("Проверить отображение сообщение об ошибке")
    public LKKLoginPage checkErrorMessage(String textMessage) {
        $x("//p[contains(@class,'error-message')and contains(.,'" + textMessage + "')]")
                .shouldHave(Condition.visible);
        return this;
    }

    @Step("Установить чек-бокс \"Согласие на обработку персональных данных\"")
    public LKKLoginPage setCheckBoxConsentToProcessing(boolean status) {
        SelenideElement checkbox = $x("//label[@for='agreement-checkbox']").shouldBe(Condition.visible);
        boolean checking = Objects.requireNonNull(checkbox.getAttribute("class")).contains("error");
        if (status) {
            if (checking)
                executeJavaScript("arguments[0].click()", checkbox);
        } else if (!checking)
            executeJavaScript("arguments[0].click()", checkbox);
        return this;
    }
}
