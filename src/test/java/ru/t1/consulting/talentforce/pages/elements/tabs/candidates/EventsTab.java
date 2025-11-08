package ru.t1.consulting.talentforce.pages.elements.tabs.candidates;

import io.qameta.allure.Step;
import lombok.Getter;
import org.openqa.selenium.By;
import ru.t1.consulting.talentforce.pages.elements.Element;
import ru.t1.consulting.talentforce.pages.elements.table.EventTable;

import static com.codeborne.selenide.Condition.not;
import static com.codeborne.selenide.Condition.text;
import static com.codeborne.selenide.Selenide.$;


public class EventsTab extends Element {
    @Getter
    EventTable eventTable = new EventTable(getSelf());

    public EventsTab() {
        super($(By.id("pane-events")));
    }

    @Step("Проверить наличие событий")
    public EventsTab checkPresenceEvents(boolean expectedPresence) {
        $(By.className("event-tab")).$x(".//*[@class='alert alert--info']")
                .should(expectedPresence ? not(visible) : text("Событий еще нет"));
        return this;
    }

}
