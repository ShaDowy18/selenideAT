package ru.t1.consulting.talentforce.pages.dashboard;

import io.qameta.allure.Step;
import lombok.Getter;
import ru.t1.consulting.talentforce.pages.elements.table.Table;

import java.util.List;

import static com.codeborne.selenide.Selenide.$x;
import static com.codeborne.selenide.Selenide.sleep;

/**
 * Класс для работы с виджетом "Время на этапах"
 */
public class SlaWidget extends Table {
    public SlaWidget() {
        super($x("//div[@class='table__wrapper widget-block__table']"));
    }

    public SlaWidget(boolean access) {
        super($x("//div[@class='widget-block widget-block--with-padding']"));
    }

    @Step("Проверить значение столбца \"{column.name}\"")
    public SlaWidget checkValue(SlaTableColumns column, String rowName, String value) {
        sleep(500);
        checkValue(column.getName(), rowName, value);
        return this;
    }

    @Step("Проверить список значений столбца \"{column.name}\"")
    public void checkSorting(SlaTableColumns column, List<String> listValues) {
        checkListValues(column.getName(), listValues);
    }

    @Getter
    public enum SlaTableColumns {
        FULL_NAME("Полное имя"),
        STATUS("Статус"),
        EXPIRATION_DATE("Дата и время окончания"),
        VACANCY("Вакансия"),
        SELECTION_STAGE("Этап подбора"),
        RESPONSIBLE("Ответственный");

        public final String name;

        SlaTableColumns(String name) {
            this.name = name;
        }
    }

}
