package ru.t1.consulting.talentforce.pages.elements.table;

import com.codeborne.selenide.SelenideElement;
import io.qameta.allure.Step;
import lombok.Getter;
import ru.t1.consulting.talentforce.db.model.ResponseModel;
import java.util.List;
import static com.codeborne.selenide.CollectionCondition.containExactTextsCaseSensitive;
import static com.codeborne.selenide.CollectionCondition.size;
import static com.codeborne.selenide.Condition.empty;
import static com.codeborne.selenide.Condition.text;

public class ResponseTable extends Table{

    /**
     * Класс таблицы откликов
     */
    public ResponseTable(SelenideElement self) {
        super(self);
    }

    @Step("Проверить значение поля \"{field.name}\" для {response.name} и его наличие")
    public ResponseTable checkFieldValue(ResponseModel response, ResponseTable.ResponseTableColumns field, String value, boolean shouldExist) {
        SelenideElement cell = getCell(field.getName(), response.getName());
        if (shouldExist) {
            cell.shouldHave(text(value));
        } else {
            cell.shouldBe(empty);
        }
        return this;
    }

    @Step("Проверить количество откликов")
    public ResponseTable checkResponseCount(int count) {
        checkCountRecords(count);
        return this;
    }

    @Step("Проверить наличие строки со значениями: {values}")
    public ResponseTable checkRowResponseExists(String... values) {
        checkRowExists(values);
        return this;
    }

    @Step("Проверить отсутствие строки со значениями: {values}")
    public ResponseTable checkRowResponseNotExists(String... values) {
        checkRowNotExists(values);
        return this;
    }

    @Getter
    public enum ResponseTableColumns {
        FULL_NAME("Полное имя"),
        RESPONSE_STATUS("Статус отклика"),
        AGE("Возраст"),
        DESIRABLE_POSITION("Желаемая должность"),
        SOURCE("Источник"),
        DATE_CREATED("Дата создания");

        final String name;

        ResponseTableColumns(String name) {
            this.name = name;
        }
    }
}