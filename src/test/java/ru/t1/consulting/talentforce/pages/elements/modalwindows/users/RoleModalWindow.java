package ru.t1.consulting.talentforce.pages.elements.modalwindows.users;

import io.qameta.allure.Step;
import ru.t1.consulting.talentforce.pages.elements.fields.DropDownListField;
import ru.t1.consulting.talentforce.pages.elements.modalwindows.ModalWindow;

import static com.codeborne.selenide.Condition.cssValue;
import static com.codeborne.selenide.Condition.text;

public class RoleModalWindow extends ModalWindow {
    private final DropDownListField roleDropDown = new DropDownListField("Дополнительная роль пользователя");

    public RoleModalWindow() {
        super("Изменить дополнительные роли пользователя");
    }

    @Step("Проверить, что отобразился поп-ап \"{this.name}\"")
    public RoleModalWindow checkModalWindow() {
        checkVisible(true);
        checkButtonVisible("Отменить");
        checkButtonVisible("Изменить");
        return this;
    }

    @Step("Проверить видимость выпадающего списка \"Дополнительная роль пользователя\"")
    public RoleModalWindow checkVisibilityDropDown() {
        roleDropDown.getSelf().shouldBe(visible);
        return this;
    }

    @Step("Выбрать значение выпадающего списка \"{option}\"")
    public RoleModalWindow chooseOption(String option) {
        roleDropDown.selectWithInput(option);
        roleDropDown.getSelf().click();
        return this;
    }

    @Step("Проверить список значений выпадающего списка \"Дополнительная роль пользователя\"")
    public RoleModalWindow checkDropDownOptions() {
        roleDropDown.checkValues(sql.getListRoleName());
        return this;
    }

    @Step("Проверить ошибку у выпадающего списка")
    public RoleModalWindow checkErrorField() {
        clickButton("Изменить");
        roleDropDown.getSelf().shouldHave(cssValue("border-color", "rgb(252, 49, 30)"));
        roleDropDown.getSelf().$x(".//following::div[@class='el-form-item__error']")
                .shouldHave(text("Необходимо заполнить поле"));
        return this;
    }

}
