package ru.t1.consulting.talentforce.pages.elements.table;

import com.codeborne.selenide.CollectionCondition;
import com.codeborne.selenide.SelenideElement;
import io.qameta.allure.Step;
import lombok.Getter;
import ru.t1.consulting.talentforce.db.model.CandidateModel;

import java.time.Duration;
import java.util.List;

import static com.codeborne.selenide.CollectionCondition.containExactTextsCaseSensitive;
import static com.codeborne.selenide.CollectionCondition.size;
import static com.codeborne.selenide.Condition.text;
import static com.codeborne.selenide.Selenide.$x;

/**
 * Таблица кандидатов
 */
public class CandidateTable extends Table {

    public CandidateTable(SelenideElement self) {
        super(self);
    }

    @Step("Проверка значения поля \"{field.name}\"")
    public CandidateTable checkFieldValue(CandidateTableColumns field, CandidateModel candidate, String value) {
        getCell(field.getName(), candidate.getName(), sql.getSQLCandidates().getCandidateMainEmail(candidate.getId())).shouldHave(text(value));
        return this;
    }

    @Step("Проверка соответствия столбцов")
    public CandidateTable checkHeadings(List<String> headings) {
        getHeadingElements(false)
                .shouldHave(size(headings.size()))
                .shouldHave(containExactTextsCaseSensitive(headings));
        return this;
    }

    @Step("Проверка количества кандидатов")
    public CandidateTable checkCandidateCount(int count) {
        getRows().shouldHave(CollectionCondition.size(count));
        return this;
    }

    @Step("Проверка кликабельности кнопки настройки столбцов")
    public CandidateTable checkButtonColumnsSettings() {
        $x("//div[@class='table-settings__button']/button").shouldBe(clickable);
        return this;
    }

    @Step("Проверить список значений столбца \"{field.name}\"")
    public CandidateTable checkListValues(CandidateTableColumns field, List<String> values) {
        if (values.isEmpty()) {
            checkTableAlert(TableAlert.CANDIDATE_FILTERS);
        } else {
            getMapColumnsAndListValues().get(field.getName())
                    .shouldHave(CollectionCondition.textsInAnyOrder(values), Duration.ofSeconds(10));
        }
        return this;
    }

    @Getter
    public enum CandidateTableColumns {
        AVATAR("Аватар"),
        FULL_NAME("Полное имя"),
        PHONE("Телефон"),
        EMAIL("Почта"),
        ADDED("Добавил"),
        EXPERIENCE("Опыт работы (лет)"),
        LAST_WORK("Последнее место работы"),
        LAST_POST("Последняя должность"),
        AGE("Возраст"),
        LOCATION("Локация"),
        TAGS("Теги"),
        RESUME_SOURCE("Резюме, Источник (Связано с ID Модуля )"),
        SPECIALITY("Желаемая должность"),
        SALARY("Желаемая зарплата"),
        NATIONALITY("Гражданство"),
        GENDER("Пол"),
        DATE_MODIFIED("Дата изменения"),
        DATE_CREATED("Дата создания"),
        STAGE("Этап");


        private final String name;

        CandidateTableColumns(String name) {
            this.name = name;

        }
    }
}
