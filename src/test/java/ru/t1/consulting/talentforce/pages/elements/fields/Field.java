package ru.t1.consulting.talentforce.pages.elements.fields;

import com.codeborne.selenide.Condition;
import com.codeborne.selenide.SelenideElement;
import io.qameta.allure.Step;
import lombok.Getter;
import ru.t1.consulting.talentforce.pages.elements.Element;

import java.util.List;

import static com.codeborne.selenide.Condition.*;
import static com.codeborne.selenide.Selenide.$x;
import static io.qameta.allure.Allure.step;
import static org.junit.jupiter.api.Assertions.fail;

public class Field extends Element {

    protected FieldType type;

    public Field(String name, FieldType type) {
        super($x(String.format(type.getXPath(), name)));
        this.name = name;
        this.type = type;
    }

    public Field(SelenideElement element, FieldType type) {
        super(element);
        this.type = type;
    }

    public Field(SelenideElement parent, String name, FieldType type) {
        super(parent.$x(String.format(type.getXPath(), name)));
        this.name = name;
        this.type = type;
    }

    @Step("Проверить кликабельность поля \"{this.name}\"")
    public void checkClickable(boolean expectedClickable) {
        getSelf().shouldBe((expectedClickable ? clickable : not(clickable)).because("Доступность поля: " + name));
    }

    @Step("Проверить отображение поля \"{this.name}\"")
    public void checkVisible(boolean expectedVisible) {
        getSelf().shouldBe((expectedVisible ? visible : not(visible)).because("Видимость поля: " + name));
    }

    @Step("Проверить редактируемость поля \"{this.name}\"")
    public void checkEditable(boolean expected) {
        getSelf().shouldBe((expected ? enabled : not(enabled)).because("Редактируемость поля: " + name));
    }

    @Step("Проверить текущее(-ие) значение(-я) поля \"{this.name}\"")
    public void checkCurrentValue(List<String> values) {
        switch (type) {
            case DROPDOWN_MULTI -> values.forEach(value ->
                    getSelf().parent().shouldHave(value.isEmpty() ? exactText(value) : text(value)));
            case INPUT, DROPDOWN_SINGLE -> getSelf().shouldHave(Condition.value(values.get(0)));
            case DATE, TEXT_AREA -> getSelf().shouldHave(Condition.text(values.get(0)));
        }
    }

    @Step("Проверить текущее значение поля \"{this.name}\"")
    public Field checkCurrentValue(String value) {
        checkCurrentValue(List.of(value));
        //getSelf().shouldBe(visible).shouldHave(Condition.attribute("value", value));
        return this;
    }

    @Step("Проверить значение поля \"по умолчанию\" (placeholder)")
    public void checkPlaceholder(String expectedValue) {
        getSelf().shouldHave(Condition.attribute("placeholder", expectedValue));
    }

    public Field fillField(String... values) {
        step("Заполнить поле \"{name}\"", () -> {
                    DropDownListField valueDropDownList = new DropDownListField(name);
                    switch (type) {
                        case INPUT -> new InputField(name).input(List.of(values).get(0));
                        case DROPDOWN_MULTI -> new DropDownListField(name).selectWithInput(values);
                        case DROPDOWN_SINGLE -> valueDropDownList.selectWithInput(List.of(values).get(0));
                        case DROPDOWN_WITHOUT_INPUT -> valueDropDownList.select(List.of(values).get(0));
                        case TEXT_AREA -> new TextAreaField(name).inputText(List.of(values).get(0));
                        case TEXT_AREA_BY_PLACEHOLDER -> new TextAreaField(name, true).inputText(List.of(values).get(0));
                        case DATE -> new DateField(name).selectDate(List.of(values).get(0));
                        default -> fail("Неизвестный тип поля: " + name);
                    }
                }
        );
        return this;
    }

    @Getter
    public enum FieldType {
        TEXT_AREA(".//span[normalize-space(text())='%s']//following::div[@role='textbox'][1]/p"),
        TEXT_AREA_BY_PLACEHOLDER(".//div[contains(@class,'textarea')][p[@data-placeholder='%s']]"),
        DATE(".//*[normalize-space(text())='%s']//following::input[contains(@class,'el-input__inner')][1]"),
        INPUT(".//*[normalize-space(text())='%s']//following::input[contains(@class,'el-input__inner')][1]"),
        //todo проверить на следующем прогоне - будет ли работать такой xpath с другими методами
        DROPDOWN_MULTI(".//*[normalize-space(text())='%s']//following-sibling::div//child::input[@class='el-select__input is-big']"),
        DROPDOWN_WITHOUT_INPUT(".//*[normalize-space(text())='%s']//following::input[contains(@class,'el-input__inner')][1]"),
        DROPDOWN_SINGLE(".//*[normalize-space(text())='%s']//following::input[contains(@class,'el-input__inner')][1]");

        private final String xPath;

        FieldType(String xPath) {
            this.xPath = xPath;
        }
    }
}
