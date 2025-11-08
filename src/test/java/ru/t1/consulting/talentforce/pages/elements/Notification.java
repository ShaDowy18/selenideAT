package ru.t1.consulting.talentforce.pages.elements;

import com.codeborne.selenide.Condition;
import io.qameta.allure.Step;

import java.time.Duration;

import static com.codeborne.selenide.Condition.not;
import static com.codeborne.selenide.Condition.text;
import static com.codeborne.selenide.Selenide.$x;
import static io.qameta.allure.Allure.step;

public class Notification extends Element {

    public Notification(String text) {
        super($x("//div[@class='push-notification push-notifications__item' and .//*[contains(text(),'" + text + "')]]")
                .shouldBe(Condition.visible, Duration.ofSeconds(20)));
    }

    @Step("Проверить отображение push-уведомления")
    public Notification checkVisible(boolean expectedVisibility) {
        getSelf().shouldBe(expectedVisibility ? Condition.visible : not(visible), Duration.ofSeconds(10));
        return this;
    }

    @Step("Проверить push-уведомления")
    public Notification checkNotification(String notificationText) {
        step("Заголовок", () -> getSelf().$x(".//div[@class='push-notification__title']")
                .shouldHave(text("Новое уведомление")));
        step("Текст уведомления", () -> getSelf().$x(".//div[@class='push-notification__text']")
                .shouldHave(text(notificationText)));
        step("Кнопка \"Отметить прочитанным\"", () -> getSelf().$x(".//div[@class='push-notification__action']/button")
                .shouldHave(text("Отметить прочитанным")));
        step("Кнопка закрытия push-уведомления", () -> getSelf().$x(".//div[@class='push-notification__close']/button")
                .shouldBe(visible));
        return this;
    }

    @Step("Закрыть push-уведомление")
    public Notification closeNotification() {
        getSelf().$x(".//div[@class='push-notification__close']/button").shouldBe(visible).click();
        return this;
    }

    @Step("Отметить прочитанным push-уведомление")
    public Notification readNotification() {
        getSelf().$x(".//div[@class='push-notification__action']/button").shouldBe(visible).click();
        return this;
    }

    @Step("Перейти по ссылке {linkText}")
    public void goToLink(String linkText) {
        getSelf().$x(".//a[.//*[normalize-space(text())='" + linkText + "']]").shouldBe(visible).click();
    }

}
