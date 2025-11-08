package ru.t1.consulting.talentforce.pages.administrationPanel.References.IrQuestions;

import com.codeborne.selenide.*;
import io.qameta.allure.Step;
import lombok.Getter;
import ru.t1.consulting.talentforce.pages.administrationPanel.PanelAdministrationPage;
import ru.t1.consulting.talentforce.pages.components.regular.RegularButton;
import ru.t1.consulting.talentforce.pages.elements.fields.DropDownListField;
import ru.t1.consulting.talentforce.pages.elements.fields.InputField;
import ru.t1.consulting.talentforce.utils.annotation.BackPage;
import ru.t1.consulting.talentforce.utils.annotation.Page;

import java.util.List;

import static com.codeborne.selenide.Condition.not;
import static com.codeborne.selenide.Selenide.$$x;
import static com.codeborne.selenide.Selenide.$x;
import static org.junit.jupiter.api.Assertions.fail;

@BackPage
@Page(url = "/index.php?module=IR_QUESTIONS&action=EditView")
public class IrQuestionEditViewPage extends PanelAdministrationPage {

    // Локатор поля по имени
    private final String fieldWithLabelByName = "//div[contains(@class, 'el-form-item') and descendant::label[.='%s']]";

    private final ElementsCollection optionFields = $$x(String.format(fieldWithLabelByName, "Вариант"));

    @Step("Проверить видимость полей \"{fieldsName}\"")
    public IrQuestionEditViewPage checkFieldsVisible(boolean expectedVisibility, String... fieldsName) {
        for (String field : fieldsName) {
            new InputField(field).checkVisible(expectedVisibility);
        }
        return this;
    }

    @Step("Проверить обязательность поля - {questionField.name}")
    public IrQuestionEditViewPage checkRequiredField(QuestionFields questionField, boolean expectedRequired) {
        WebElementCondition requiredFields = Condition.attributeMatching("class", ".*is-required.*");
        $x(String.format(fieldWithLabelByName, questionField.name))
                .shouldHave(expectedRequired ? requiredFields : not(requiredFields));
        return this;
    }

    @Step("Клик по кнопке \"{buttonName}\"")
    public IrQuestionEditViewPage clickButton(String buttonName) {
        RegularButton.byText(buttonName).click();
        return this;
    }

    @Step("Проверить, выделение обязательных полей и отображение информационного сообщения")
    public IrQuestionEditViewPage checkHighlightingRequiredFields(QuestionFields questionField) {
        SelenideElement field = $x(String.format(fieldWithLabelByName, questionField.name));
        field.$x(".//input").shouldHave(Condition.cssValue("border", "1px solid rgb(204, 14, 14)"));
        field.$x(".//div[@class='el-form-item__error']").shouldHave(Condition.text("Необходимо заполнить поле"));
        return this;
    }

    @Step("Заполнить поле {questionField.name} значением {values}")
    public IrQuestionEditViewPage fillField(QuestionFields questionField, String... values) {
        switch (questionField.fieldType) {
            case "input" -> new InputField(questionField.name).input(List.of(values).get(0));
            case "dropdownValue" -> new DropDownListField(questionField.name).select(List.of(values).get(0));
            case "dropdownValueInput" ->
                    new DropDownListField(questionField.name).selectWithInput(List.of(values).get(0));
            default -> fail("Неизвестный тип элемента доля выбора значения поля " + questionField.name);
        }

        return this;
    }

    @Step("Нажимаем на кнопку Плюс в поле Вариант под номером \"{numOfRow}\"")
    public IrQuestionEditViewPage clickPlusForOptionInRow(int numOfRow) {
        optionFields.get(numOfRow - 1).$x(".//button[ .//*[contains(@d,'M11')]]").click();
        return this;
    }

    @Step("Нажимаем на кнопку Крестик в поле Вариант под номером \"{numOfRow}\"")
    public IrQuestionEditViewPage clickDeleteForOptionInRow(int numOfRow) {
        optionFields.get(numOfRow - 1).$x(".//button[ .//*[contains(@d,'M10')]]").click();
        return this;
    }

    @Step("Проверить количество полей \"Вариант\"")
    public IrQuestionEditViewPage checkCountOptionFields(int count) {
        optionFields.shouldHave(CollectionCondition.size(count));
        return this;
    }

    @Step("Вводим текст в поле \"Вариант\" под номером \"{numOfRow}\"")
    public IrQuestionEditViewPage inputTextInOptionFieldWithNumber(int numOfRow, String text) {
        optionFields.get(numOfRow - 1).$x("./descendant::input").sendKeys(text);
        return this;
    }

    public enum QuestionFields {
        CATEGORY("Категория вопроса", "dropdownValue"),
        SKILL("Навык", "dropdownValueInput"),
        TEXT("Текст вопроса", "input"),
        TYPE("Тип ответа", "dropdownValue"),
        OPTION("Вариант", "input"),
        SORTING("Сортировка вопроса внутри типа", "input");

        @Getter
        private final String name;
        private final String fieldType;

        QuestionFields(String name, String fieldType) {
            this.name = name;
            this.fieldType = fieldType;
        }
    }
}
