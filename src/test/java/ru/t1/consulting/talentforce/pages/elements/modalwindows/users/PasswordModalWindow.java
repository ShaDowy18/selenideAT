package ru.t1.consulting.talentforce.pages.elements.modalwindows.users;

import io.qameta.allure.Step;
import ru.t1.consulting.talentforce.pages.elements.fields.InputField;
import ru.t1.consulting.talentforce.pages.elements.modalwindows.ModalWindow;

import static com.codeborne.selenide.Condition.*;

public class PasswordModalWindow extends ModalWindow {
    public PasswordModalWindow() {
        super("Изменить пароль");
    }

    @Step("Проверить, что отобразился поп-ап \"{this.name}\"")
    public PasswordModalWindow checkModalWindow() {
        checkVisible(true);
        checkButtonVisible("Отменить");
        checkButtonVisible("Изменить");
        return this;
    }

    @Step("Проверить видимость свитчера \"Внешняя аутентификация\", ожидается - {expected}")
    public PasswordModalWindow checkSwitcher(Boolean expected) {
        getSelf().$x(".//div[@role='switch']").shouldBe(expected ? visible : not(visible));
        return this;
    }

    @Step("Заполнить поле \"{field}\"")
    public PasswordModalWindow inputText(String field, String value) {
        new InputField(field).input(value);
        return this;
    }

    @Step("Проверить ошибку у поля {field}")
    public PasswordModalWindow checkErrorField(String field, boolean isPasswordMatch) {
        new InputField("Текущий пароль").getSelf().click();
        new InputField(field).getSelf().shouldHave(cssValue("border-color", "rgb(252, 49, 30)"));
        new InputField(field).getSelf().$x(".//following::div[@class='el-form-item__error']")
                .shouldHave(isPasswordMatch ? text("Необходимо заполнить поле") : text("Пароли не совпадают"));
        return this;
    }
}
