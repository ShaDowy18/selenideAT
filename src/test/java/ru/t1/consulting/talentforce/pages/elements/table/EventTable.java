package ru.t1.consulting.talentforce.pages.elements.table;

import com.codeborne.selenide.CollectionCondition;
import com.codeborne.selenide.Condition;
import com.codeborne.selenide.SelenideElement;
import io.qameta.allure.Step;
import lombok.Getter;
import ru.t1.consulting.talentforce.pages.elements.modalwindows.ModalWindow;
import ru.t1.consulting.talentforce.pages.elements.modalwindows.candidates.EventDetailViewModalWindow;

import java.time.Duration;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

import static com.codeborne.selenide.Condition.cssValue;
import static com.codeborne.selenide.Condition.text;
import static com.codeborne.selenide.Selenide.sleep;


/**
 * Таблица событий
 */
public class EventTable extends Table {
    public EventTable(SelenideElement parent) {
        super(parent.$x(".//div[contains(@class,'table__wrapper')]"));
    }

    @Step("Проверить видимость таблицы")
    public EventTable checkTableVisibility() {
        getSelf().shouldBe(visible);
        return this;
    }

    @Step("Проверить количество событий")
    public EventTable checkCountEvents(int count) {
        String row = ".//div[contains(@class,'el-table__body-wrapper')]//tr";
        if (!getSelf().$x(row).exists()) {
            //sometimes there no meeting!
            getSelf().scrollIntoView(true);
            getSelf().shouldBe(visible);
        }
        getRows().shouldHave(CollectionCondition.size(count));
        return this;
    }

    @Step("Проверить видимость события")
    public EventTable checkEventVisible(String name, boolean expectedVisible) {
        checkVisibleByColumnName(Headers.NAME.name, name, expectedVisible);
        return this;
    }

    @Step("Проверить список значений столбца \"{header.name}\"")
    public EventTable checkListValues(Headers header, List<String> values) {
        if (values.isEmpty()) {
            checkTableAlert(TableAlert.CANDIDATE_FILTERS);
        } else {
            getMapColumnsAndListValues().get(header.getName())
                    .shouldHave(CollectionCondition.exactTexts(values));
        }
        return this;
    }

    @Step("Нажать на событие {eventName} для детального просмотра")
    public EventDetailViewModalWindow openEventForDetailView(String eventName) {
        getRow(eventName).get(0)
                .hover()
                .shouldHave(cssValue("background-color", "rgba(214, 236, 255, 1)"))
                .click();
        return new EventDetailViewModalWindow();
    }

    @Step("Проверить, что значения поля {header.name}  = \"{value}\"")
    public EventTable checkEventField(Headers header, String eventName, String value) {
        getCell(header.getName(), eventName).shouldHave(text(value));
        return this;
    }

    public EventTable checkEventDateField(String eventName, LocalDateTime localDateTime) {
        String value = localDateTime.format(DateTimeFormatter.ofPattern("dd.MM.yyyy"));
        checkEventField(Headers.DATE, eventName, value);
        return this;
    }

    @Step("Проверить отображение кнопки удаления события")
    public void checkDeleteEventButton(String nameEvent) {
        getSelf().$x(".//tr[.//*[contains(text(),'" + nameEvent + "')]]//button")
                .shouldBe(Condition.visible, Condition.enabled);
    }

    @Step("Удалить событие")
    public void deleteEvent(String name) {
        getSelf().$x(".//tr[.//*[contains(text(),'" + name + "')]]//button").click();
        new ModalWindow("Удалить встречу?")
                .checkVisible(true)
                .clickButton("Удалить")
                .checkVisible(false);
    }

    @Getter
    public enum Headers {
        DATE("Дата"),
        TIME("Время"),
        CALENDAR("Календарь"),
        NAME("Тема");

        private final String name;

        Headers(String name) {
            this.name = name;
        }
    }
}
