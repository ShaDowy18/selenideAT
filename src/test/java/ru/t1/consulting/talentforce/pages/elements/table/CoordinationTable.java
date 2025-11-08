package ru.t1.consulting.talentforce.pages.elements.table;

import com.codeborne.selenide.CollectionCondition;
import com.codeborne.selenide.Selenide;
import com.codeborne.selenide.SelenideElement;
import io.qameta.allure.Step;
import lombok.Getter;

import java.time.Duration;
import java.util.List;

import static com.codeborne.selenide.CollectionCondition.containExactTextsCaseSensitive;
import static com.codeborne.selenide.CollectionCondition.size;
import static com.codeborne.selenide.Condition.text;
import static com.codeborne.selenide.Selenide.$x;

/**
 * Таблица Согласования
 */
public class CoordinationTable extends Table {

    public CoordinationTable(SelenideElement self) {
        super(self);
    }

    @Step("Проверка соответствия столбцов")
    public CoordinationTable checkHeadings() {
        List<String> headings = List.of("Наименование", "Тип согласования", "Автор", "Статус согласования", "Финальная дата согласования", "");
        getHeadingElements(false)
                .shouldHave(size(headings.size()))
                .shouldHave(containExactTextsCaseSensitive(headings));
        return this;
    }

    @Step("Проверить список значений столбца \"{field.name}\"")
    public CoordinationTable checkListValues(CoordinationTableColumns field, List<String> values) {
        if (values.isEmpty()) {
            checkTableAlert(TableAlert.COORDINATION_FILTERS);
        } else {
            getMapColumnsAndListValues().get(field.getName())
                    .shouldHave(CollectionCondition.textsInAnyOrder(values), Duration.ofSeconds(5));
        }
        return this;
    }

    @Step("Проверить отображение подсказки \"{icon.iconMessage}\" при наведении на пиктограмму решения согласующего")
    public CoordinationTable checkTooltipMessage(String tooltipText, String... values) {
        getRow(values).last().hover();
        $x("//div[@role='tooltip']").shouldBe(visible).shouldHave(text(tooltipText));
        Selenide.refresh();
        return this;
    }

    @Getter
    public enum CoordinationTableColumns {
        NAME("Наименование"),
        TYPE("Тип согласования"),
        AUTHOR("Автор"),
        STATUS("Статус согласования"),
        FINAL_DATE("Согласовать до");


        private final String name;

        CoordinationTableColumns(String name) {
            this.name = name;

        }
    }
}
