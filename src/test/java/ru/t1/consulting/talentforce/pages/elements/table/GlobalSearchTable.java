package ru.t1.consulting.talentforce.pages.elements.table;

import com.codeborne.selenide.CollectionCondition;
import io.qameta.allure.Step;
import lombok.Getter;
import org.openqa.selenium.Keys;
import ru.t1.consulting.talentforce.db.model.CandidateModel;
import ru.t1.consulting.talentforce.pages.candidates.CandidateViewPage;

import java.util.Arrays;
import java.util.List;

import static com.codeborne.selenide.Condition.not;
import static com.codeborne.selenide.Selenide.$x;
import static com.codeborne.selenide.Selenide.actions;
import static org.assertj.core.api.Assertions.assertThat;

/**
 * Таблица результатов глобального поиска
 */
public class GlobalSearchTable extends Table {
    public GlobalSearchTable() {
        super($x("//div[@class='search-page__bottom']"));
    }

    @Step("Проверить наличие искомой строки \"{field.name}\"")
    public GlobalSearchTable checkFieldValue(SearchTableColumns field, CandidateModel candidate, boolean expectedVisibility) {
        getCell(field.getName(), candidate.getName(), sql.getSQLCandidates().getCandidateMainEmail(candidate.getId()))
                .shouldBe(expectedVisibility ? visible : not(visible));
        return this;
    }

    @Step("Проверить видимость столбца \"{columnName}\"")
    public void checkVisibleColumn(SearchTableColumns columnName, boolean expectedVisibility) {
        assertThat(getHeadingElements(true).texts().contains(columnName.getName())).isEqualTo(expectedVisibility);
    }

    @Step("Проверить порядок столбцов")
    public void checkColumnsOrder(List<String> columns) {
        getHeadingElements(true).should(CollectionCondition.containExactTextsCaseSensitive(columns));
    }

    @Step("Проверить значения столбца \"{columnName}\"")
    public GlobalSearchTable checkColumnValue(SearchTableColumns column, String... values) {
        assertThat(
                getMapColumnsAndListValues()
                        .get(column.getName())
                        .texts()
                        .stream()
                        .anyMatch(columnValue -> Arrays.stream(values).anyMatch(columnValue::contains))
        ).isTrue();
        return this;
    }

    @Step("Кликнуть по записи кандидата с ФИО \"{candidateFIO}\"")
    public void clickCandidateRow(String candidateFIO) {
        clickRow(candidateFIO, CandidateViewPage.class);
    }

    @Step("Кликнуть средней кнопкой мыши по записи кандидата с ФИО \"{candidateFIO}\"")
    public void middleClickCandidateRow(String candidateFIO) {
        actions().keyDown(Keys.LEFT_CONTROL).click(getRow(candidateFIO).get(0)).perform();
    }

    @Getter
    public enum SearchTableColumns {
        FULL_NAME("Полное имя"),
        PHONE("Телефон"),
        EMAIL("Почта"),
        ADDED("Добавил"),
        LAST_COMMENT("Последний Комментарий"),
        LAST_POST("Последняя должность"),
        LAST_WORK("Последнее место работы"),
        LOCATION("Локация"),
        GENDER("Пол"),
        STAGE("Этап"),
        TAGS("hrcrm"),
        ;


        private final String name;

        SearchTableColumns(String name) {
            this.name = name;

        }
    }
}
