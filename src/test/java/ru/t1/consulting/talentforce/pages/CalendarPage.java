package ru.t1.consulting.talentforce.pages;

import com.codeborne.selenide.Condition;
import io.qameta.allure.Step;
import org.openqa.selenium.By;
import ru.t1.consulting.talentforce.utils.annotation.Page;
import ru.t1.consulting.talentforce.utils.annotation.Title;

import static com.codeborne.selenide.Condition.not;
import static com.codeborne.selenide.Selenide.$;
import static com.codeborne.selenide.Selenide.$x;

/**
 * Класс для работы с календарем
 */

@Title(name = "Календарь")
@Page(url = "/calendar")
public class CalendarPage extends BasePage {

    @Step("Проверить отображение календаря")
    public CalendarPage checkCalendarVisibility() {
        $(By.className("calendar-tf")).shouldBe(Condition.visible);
        return this;
    }

    @Step("Проверить отображение события")
    public CalendarPage checkEventVisibility(String timeOfEvent, String eventName) {
        $x("//div[@class='v-event v-event-start v-event-end primary' and .//*[normalize-space(text())='" + timeOfEvent + " " +
                eventName + "']]").shouldBe(Condition.visible);
        return this;
    }

    @Step("Проверить видимость кнопки \"{buttonName}\"")
    public CalendarPage checkButtonVisibility(String buttonName, boolean expectedVisibility) {
        $x("//span[@role='button' and normalize-space(text())='" + buttonName + "']")
                .shouldBe(expectedVisibility ? visible : not(visible));
        return this;
    }

    @Step("Проверить видимость кнопки \"{action}\"")
    public CalendarPage checkActionVisibility(String action, boolean expectedVisibility) {
        $x("//div[contains(@class, 'dropdown-el') and .//*[normalize-space(text())='" + action + "']]")
                .shouldBe(expectedVisibility ? visible : not(visible));
        return this;
    }

    @Step("Нажать на кнопку \"Создать\" событие")
    public void createEvent() {
        $x("//span[@role='button' and normalize-space(text())='Создать']").click();
    }
}
