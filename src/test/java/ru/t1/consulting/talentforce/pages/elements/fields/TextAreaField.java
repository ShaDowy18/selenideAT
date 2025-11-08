package ru.t1.consulting.talentforce.pages.elements.fields;

import com.codeborne.selenide.Condition;
import com.codeborne.selenide.SelenideElement;
import io.qameta.allure.Step;
import org.openqa.selenium.Keys;

public class TextAreaField extends Field {

    public TextAreaField(String name) {
        super(name, FieldType.TEXT_AREA);
    }

    public TextAreaField(SelenideElement parent, String name) {
        super(parent, name, FieldType.TEXT_AREA);
    }

    public TextAreaField(String placeHolder, boolean placeholder) {
        super(placeHolder, FieldType.TEXT_AREA_BY_PLACEHOLDER);
    }

    @Step("Ввести текст в поле")
    public void inputText(String text) {
        getSelf().shouldBe(Condition.enabled);
        getSelf().sendKeys(Keys.CONTROL + "a");
        getSelf().sendKeys(Keys.BACK_SPACE);
        getSelf().sendKeys(text);
    }
}
