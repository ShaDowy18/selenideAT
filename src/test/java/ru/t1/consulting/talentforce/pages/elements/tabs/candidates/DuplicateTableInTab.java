package ru.t1.consulting.talentforce.pages.elements.tabs.candidates;

import io.qameta.allure.Step;
import lombok.Getter;
import ru.t1.consulting.talentforce.pages.candidates.CandidateViewPage;
import ru.t1.consulting.talentforce.pages.elements.table.Table;

import java.util.List;

import static com.codeborne.selenide.CollectionCondition.containExactTextsCaseSensitive;
import static com.codeborne.selenide.Selenide.$x;

/**
 * Класс для работы с таблицей Дубли в карточке кандидата
 */
public class DuplicateTableInTab extends Table {
    public DuplicateTableInTab() {
        super($x("//div[@class='doubles-sub-tab']/div[@class='table__wrapper']"));
    }

    @Step("Проверить значение столбца \"{column.name}\"")
    public DuplicateTableInTab checkValue(DuplicateTableColumns column, String rowName, String value) {
        checkValue(column.getName(), rowName, value);
        return this;
    }

    @Step("Проверить значение столбца \"{column.name}\"")
    public DuplicateTableInTab checkHeadings() {
        getHeadingElements(false).shouldHave(containExactTextsCaseSensitive(
                List.of(
                        DuplicateTableColumns.LAST_NAME.getName(),
                        DuplicateTableColumns.FIRST_NAME.getName(),
                        DuplicateTableColumns.MIDDLE_NAME.getName(),
                        DuplicateTableColumns.DATE.getName(),
                        DuplicateTableColumns.ACTION.getName()
                )
        ));
        return this;
    }

    @Step("Кликнуть по ячейке столбца \"{column.name}\"")
    public void click(DuplicateTableColumns column) {
        clickRow(column.getName(), CandidateViewPage.class);
    }

    @Getter
    public enum DuplicateTableColumns {
        LAST_NAME("Фамилия"),
        FIRST_NAME("Имя"),
        MIDDLE_NAME("Отчество"),
        DATE("Дата"),
        ACTION("Действие");

        public final String name;

        DuplicateTableColumns(String name) {
            this.name = name;
        }
    }

}
