package ru.t1.consulting.talentforce.pages.elements;

import com.codeborne.selenide.Condition;
import io.qameta.allure.Step;

import java.time.Duration;

import static com.codeborne.selenide.Condition.partialText;
import static com.codeborne.selenide.Condition.text;
import static com.codeborne.selenide.Selenide.$x;


/**
 * Класс для работы с алертами
 */
public class Alert extends Element {


    public Alert(String text) {
        super($x(String.format("//h2[normalize-space(.)='%s']/ancestor::div[@role='alert']", text)));
        this.name = text;
    }

    public Alert() {
        super($x("(//div[@role='alert'])[last()]").shouldBe(Condition.visible, Duration.ofSeconds(30)));
    }

    @Step("Проверить заголовок алерта")
    public Alert checkHeader(String headerName) {
        getSelf().$x(".//h2").shouldHave(text(headerName));
        return this;
    }

    @Step("Проверить отображение алерта")
    public Alert checkVisible() {
        getSelf().shouldBe(Condition.visible, Duration.ofSeconds(10));
        return this;
    }

    @Step("Проверить статус алерта")
    public Alert checkStatus(boolean success) {
        String status = success ? "success" : "error";
        getSelf().$x("./i").shouldBe(Condition.attributeMatching("class", ".*" + status + ".*"));
        return this;
    }

    @Step("Проверить текст алерта")
    public Alert checkText(String text) {
        getSelf().$x(".//p[text()]").shouldHave(partialText(text));
        return this;
    }

    @Step("Проверить алерт")
    public Alert checkAlert(String text, boolean status) {
        checkStatus(status);
        checkText(text);
        return this;
    }
}
