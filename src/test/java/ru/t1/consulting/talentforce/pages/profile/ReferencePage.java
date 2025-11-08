package ru.t1.consulting.talentforce.pages.profile;

import com.codeborne.selenide.Condition;
import com.codeborne.selenide.SelenideElement;
import io.qameta.allure.Step;
import lombok.Getter;
import org.openqa.selenium.By;
import ru.t1.consulting.talentforce.pages.BasePage;
import ru.t1.consulting.talentforce.utils.annotation.Page;
import ru.t1.consulting.talentforce.utils.annotation.Title;

import static com.codeborne.selenide.Condition.text;
import static com.codeborne.selenide.Selenide.$;

/**
 * Класс для работы со страницей "Справка"
 */

@Getter
@Title(name = "Справка")
@Page(url = "about")
public class ReferencePage extends BasePage {

    String upperInfo = "#about_header > p";
    SelenideElement t1RFVersion = $(By.id("about_menu"));

    @Step("Проверить версию релиза")
    public void checkReleaseVersion(String version) {
        t1RFVersion.shouldBe(Condition.visible).shouldHave(text("Текущая версия системы — " + version));
    }
}
