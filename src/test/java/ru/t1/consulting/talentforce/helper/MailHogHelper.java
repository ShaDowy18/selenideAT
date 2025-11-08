package ru.t1.consulting.talentforce.helper;

import com.codeborne.selenide.Selenide;
import com.codeborne.selenide.SelenideElement;
import io.qameta.allure.Step;

import java.time.Duration;

import static com.codeborne.selenide.Condition.*;
import static com.codeborne.selenide.Selenide.*;

/**
 * Класс для работы с сервисом просмотра сообщений MailHog
 */
public class MailHogHelper {

    private final SelenideElement messageBody = $x("//body");
    private final SelenideElement messageContent = $x("//div[@class='mail-content']/div[@class='tab-content']/iframe");
    private final String message = "(//div[@ng-click]//div[@ng-repeat and contains(.,'%s')]/following::span[@class='subject unread ng-binding' and normalize-space()='%s'])[1]";

    public MailHogHelper() {
        open("https://webmail.t1tf.ru/");
    }

    /**
     * Открыть последнее письмо
     *
     * @param emailTo - email получателя
     * @param subject - тема письма
     */
    @Step("Открыть письмо с темой \"{subject}\"")
    public MailHogHelper openMessage(String emailTo, String subject) {
        SelenideElement elementMessage = $x(String.format(message, emailTo, subject));
        waitMessage(elementMessage);

        if (messageContent.is(enabled)) {
            Selenide.switchTo().frame(messageContent);
        }
        return this;
    }

    public MailHogHelper openMessage(String subject) {
        openMessage("", subject);
        return this;
    }

    /**
     * Проверить содержание текста в теле письма
     */
    @Step("Проверить, что письмо содержит текст: \"{text}\"")
    public MailHogHelper containsText(String text) {
        messageBody.shouldBe(visible).shouldHave(text(text));
        return this;
    }

    /**
     * Проверить присутствия кнопки в теле письма
     */
    @Step("Проверить, что письмо содержит кнопку: \"{linkText}\"")
    public MailHogHelper checkLink(String linkText) {
        $x(".//*[normalize-space()='" + linkText + "']/a").shouldBe(visible).shouldBe(clickable);
        return this;
    }

    /**
     * Перейти по ссылке в тексте
     */
    @Step("Перейти по ссылке в тексте: \"{text}\"")
    public <F> void clickLink(String text) {
        $x(".//*[normalize-space()='" + text + "']/a").click();
    }

    private void refresh() {
        $("button[title='Refresh']").click();
    }

    private void waitMessage(SelenideElement elementMessage) {
        for (int i = 0; i < 5; i++) {
            if (elementMessage.is(not(visible), Duration.ofSeconds(10))) {
                refresh();
            } else {
                elementMessage.click();
                break;
            }
        }
    }
}
