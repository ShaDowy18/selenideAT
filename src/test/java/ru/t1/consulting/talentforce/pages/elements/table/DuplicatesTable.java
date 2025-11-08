package ru.t1.consulting.talentforce.pages.elements.table;

import com.codeborne.selenide.SelenideElement;
import io.qameta.allure.Step;
import lombok.Getter;

import java.util.List;

import static com.codeborne.selenide.CollectionCondition.containExactTextsCaseSensitive;

/**
 * Таблица дублей
 */
public class DuplicatesTable extends Table {

    public DuplicatesTable(SelenideElement self) {
        super(self);
    }

    @Step("Проверить соответствие столбцов")
    public void checkHeadings() {
        getHeadingElements(false)
                .shouldHave(containExactTextsCaseSensitive(
                        List.of(
                                DuplicateTableColumns.LAST_NAME.getName(),
                                DuplicateTableColumns.FIRST_NAME.getName(),
                                DuplicateTableColumns.MIDDLE_NAME.getName(),
                                DuplicateTableColumns.PHONE.getName(),
                                DuplicateTableColumns.EMAIL.getName()
                        )
                ));
    }

    @Step("Проверить значение столбца \"{column.name}\"")
    public DuplicatesTable checkValue(DuplicateTableColumns column, String rowName, String value) {
        checkValue(column.getName(), rowName, value);
        return this;
    }

    @Getter
    public enum DuplicateTableColumns {
        LAST_NAME("Фамилия"),
        FIRST_NAME("Имя"),
        MIDDLE_NAME("Отчество"),
        PHONE("Телефон"),
        EMAIL("Почта");


        private final String name;

        DuplicateTableColumns(String name) {
            this.name = name;

        }
    }
}
