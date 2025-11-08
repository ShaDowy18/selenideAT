package ru.t1.consulting.talentforce.pages.elements.table;

import com.codeborne.selenide.CollectionCondition;
import com.codeborne.selenide.SelenideElement;
import io.qameta.allure.Step;
import lombok.Getter;

import java.time.Duration;
import java.util.List;

import static com.codeborne.selenide.CollectionCondition.containExactTextsCaseSensitive;
import static com.codeborne.selenide.CollectionCondition.size;
import static com.codeborne.selenide.Condition.text;

/**
 * Таблица Заявки
 */
public class RequestsTable extends Table {

    public RequestsTable(SelenideElement self) {
        super(self);
    }

    @Step("Проверка соответствия столбцов")
    public RequestsTable checkHeadings() {
        List<String> headings = List.of("Наименование", "Тип согласования", "Автор", "Статус согласования", "Согласовать до", "Номер заявки");
        getHeadingElements(false)
                .shouldHave(size(headings.size()))
                .shouldHave(containExactTextsCaseSensitive(headings));
        return this;
    }

    @Step("Проверить список значений столбца \"{field.name}\"")
    public RequestsTable checkListValues(RequestsTableColumns field, List<String> values) {
        if (values.isEmpty()) {
            checkTableAlert(TableAlert.REQUESTS_FILTERS);
        } else {
            getMapColumnsAndListValues().get(field.getName())
                    .shouldHave(CollectionCondition.textsInAnyOrder(values), Duration.ofSeconds(5));
        }
        return this;
    }

    @Step("Проверить список значений столбца \"{field.name}\"")
    public RequestsTable checkListValues(RequestsTableColumns field, String value) {
        if (value.isEmpty()) {
            checkTableAlert(TableAlert.REQUESTS_FILTERS);
        } else {
            getMapColumnsAndListValues().get(field.getName())
                    .forEach(row -> row.shouldHave(text(value), Duration.ofSeconds(5)));
        }
        return this;
    }

    @Getter
    public enum RequestsTableColumns {
        TITLE("Наименование"),
        TYPE("Тип согласования"),
        AUTHOR("Автор"),
        STATUS("Статус согласования"),
        FINAL_DATE("Согласовать до"),
        REQUEST_NUMBER("Номер заявки");


        private final String name;

        RequestsTableColumns(String name) {
            this.name = name;

        }
    }
}
