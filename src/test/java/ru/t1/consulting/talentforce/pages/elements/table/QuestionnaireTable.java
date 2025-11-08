package ru.t1.consulting.talentforce.pages.elements.table;

import com.codeborne.selenide.SelenideElement;
import io.qameta.allure.Step;
import lombok.Getter;
import ru.t1.consulting.talentforce.db.model.CandidateModel;
import ru.t1.consulting.talentforce.db.model.QuestionnaireModel;
import java.util.List;
import static com.codeborne.selenide.CollectionCondition.containExactTextsCaseSensitive;
import static com.codeborne.selenide.CollectionCondition.size;
import static com.codeborne.selenide.Condition.empty;
import static com.codeborne.selenide.Condition.text;

public class QuestionnaireTable extends Table{

    /**
     * Класс таблицы анкет кандидата
     */
    public QuestionnaireTable(SelenideElement self) {
        super(self);
    }

    @Step("Проверка соответствия столбцов")
    public QuestionnaireTable checkHeadings() {
        List<String> headings = List.of("Тип анкеты", "Проверяющий", "Вакансия", "Статус анкеты", "Дата смены статуса этапа анкеты");
        getHeadingElements(false)
                .shouldHave(size(headings.size()))
                .shouldHave(containExactTextsCaseSensitive(headings));
        return this;
    }

    @Step("Проверить значение поля \"{field.name}\" для {questionnaire.name} и его наличие")
    public QuestionnaireTable checkFieldValue(QuestionnaireModel questionnaire, QuestionnaireTableColumns field, String value, boolean shouldExist) {

        SelenideElement cell = getCell(field.getName(), questionnaire.getName());
        if (shouldExist) {
            cell.shouldHave(text(value));
        } else {
            cell.shouldBe(empty);
        }
        return this;
    }

    @Step("Проверка значения поля \"{field.name}\"")
    public QuestionnaireTable checkFieldValue(CandidateTable.CandidateTableColumns field, CandidateModel candidate, String value) {
        getCell(field.getName(), candidate.getName(), sql.getSQLCandidates().getCandidateMainEmail(candidate.getId())).shouldHave(text(value));
        return this;
    }

    @Getter
    public enum QuestionnaireTableColumns {
        TYPE_QUESTIONNAIRE("Тип анкеты"),
        INSPECTOR("Проверяющий"),
        VACANCY("Вакансия"),
        STATUS("Статус анкеты"),
        DATE_CHANGED_STATUS("Дата смены статуса этапа анкеты");

        final String name;

        QuestionnaireTableColumns(String name) {
            this.name = name;
        }
    }

    @Getter
    public enum QuestionnaireType {
        SECURITY_SERVICE("Анкета СБ"),
        HR("Анкета Кадры");

        final String name;

        QuestionnaireType(String name) {
            this.name = name;
        }
    }
}