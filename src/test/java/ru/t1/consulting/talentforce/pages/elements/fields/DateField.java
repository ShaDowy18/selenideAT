package ru.t1.consulting.talentforce.pages.elements.fields;

import com.codeborne.selenide.SelenideElement;
import io.qameta.allure.Step;
import org.openqa.selenium.Keys;

import static com.codeborne.selenide.Selenide.actions;

public class DateField extends Field {

    public DateField(String name) {
        super(name, FieldType.DATE);
    }

    public DateField(SelenideElement parent, String name) {
        super(parent, name, FieldType.DATE);
    }

    @Step("Выбрать дату в поле \"{this.name}\"")
    public void selectDate(String date) {
        getSelf().setValue(date);
        actions().sendKeys(Keys.ENTER);
    }
}
