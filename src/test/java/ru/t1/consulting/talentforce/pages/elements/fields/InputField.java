package ru.t1.consulting.talentforce.pages.elements.fields;

import com.codeborne.selenide.SelenideElement;
import io.qameta.allure.Step;
import org.openqa.selenium.Keys;

public class InputField extends Field {

    public InputField(SelenideElement elem) {
        super(elem, FieldType.INPUT);
    }

    public InputField(String name) {
        super(name, FieldType.INPUT);
    }

    public InputField(SelenideElement parent, String name) {
        super(parent, name, FieldType.INPUT);
    }

    @Step("Ввести значение {value} в поле \"{this.name}\"")
    public void input(String value) {
        getSelf().shouldBe(clickable).scrollIntoView("{block: \"center\"}");
        getSelf().clear();
        getSelf().click();
        getSelf().sendKeys(value);
    }

    public void clear() {
        getSelf().shouldBe(clickable).scrollIntoView("{block: \"center\"}");
        getSelf().sendKeys(Keys.chord(Keys.CONTROL, "a", Keys.DELETE), "");
    }

    @Step("Ввести значение {value} в поле \"{this.name}\"")
    public void clearAndInput(String value) {
        clear();
        input(value);
    }
}
