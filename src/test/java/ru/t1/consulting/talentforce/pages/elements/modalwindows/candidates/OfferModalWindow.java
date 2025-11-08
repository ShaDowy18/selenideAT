package ru.t1.consulting.talentforce.pages.elements.modalwindows.candidates;

import com.codeborne.selenide.Condition;
import com.codeborne.selenide.Selenide;
import com.codeborne.selenide.SelenideElement;
import io.qameta.allure.Step;
import lombok.Getter;
import lombok.SneakyThrows;
import org.openqa.selenium.Keys;
import ru.t1.consulting.talentforce.pages.candidates.CandidateViewPage;
import ru.t1.consulting.talentforce.pages.components.regular.RegularButton;
import ru.t1.consulting.talentforce.pages.elements.fields.DropDownListField;
import ru.t1.consulting.talentforce.pages.elements.fields.InputField;
import ru.t1.consulting.talentforce.pages.elements.modalwindows.ModalWindow;

import java.io.File;
import java.util.List;
import java.util.Objects;

import static com.codeborne.selenide.Condition.*;
import static com.codeborne.selenide.Selenide.$x;
import static com.codeborne.selenide.files.FileFilters.withExtension;
import static org.junit.jupiter.api.Assertions.fail;

public class OfferModalWindow extends ModalWindow {

    //Локатор для поля ввода значение по его наименованию (для текста)
    private final String fieldValueInputText = ".//span[contains(@class,'el-form-item__label') and normalize-space(text())='%s']/following::input[1]";
    //Локатор для поля ввода значения по его наименованию (для текстбокса)
    private final String fieldValueInputTextBox = ".//span[contains(@class,'el-form-item__label') and normalize-space(text())='%s']/following::div[@role='textbox'][1]";


    public OfferModalWindow(String stage) {
        super(stage);
    }

    @Step("Проверить, что значение поля {fieldName} - {expectedValue}")
    public OfferModalWindow checkValueOfField(String fieldName, String expectedValue) {
        new DropDownListField(fieldName).getSelf().shouldHave(value(expectedValue));
        return this;
    }

    @Step("Проверить, что значение поля {fieldName} - {expectedValue}")
    public OfferModalWindow checkValueOfField(OfferFormField field, String expectedValue) {
        new InputField(field.fieldName).checkCurrentValue(expectedValue);
        return this;
    }

    @Step("Проверить, что поле {fieldName} пустое")
    public OfferModalWindow checkEmptyField(String fieldName) {
        new DropDownListField(fieldName).getSelf().shouldBe(empty);
        return this;
    }

    @Step("Проверить поле {fieldName} на редактируемость")
    public OfferModalWindow checkEditableField(OfferFormField field, boolean isEditable) {
        new InputField(field.fieldName).checkEditable(isEditable);
        return this;
    }

    @Step("Очистить Шаблон оффера")
    public OfferModalWindow clearTemplateField() {
        new DropDownListField(OfferFormField.OFFER_TEMPLATE.fieldName).clearDropDownField();
        return this;
    }

    @Step("Заполнить поле {name} значением {option}")
    public OfferModalWindow input(String name, String option) {
        getSelf().$x(String.format(fieldValueInputText, name)).clear();
        getSelf().$x(String.format(fieldValueInputText, name)).sendKeys(option);
        return this;
    }

    public void editTextInTextbox(SelenideElement webElement, String text) {
        webElement.shouldBe(Condition.enabled).sendKeys(Keys.CONTROL + "a");
        webElement.sendKeys(Keys.BACK_SPACE);
        webElement.sendKeys(text);
    }

    public OfferModalWindow fillField(OfferFormField offerFormField, String... values) {
        return fillField(offerFormField, List.of(values));
    }

    @Step("Заполнить поле {offerFormField.fieldName} значениями {values}")
    public OfferModalWindow fillField(OfferFormField offerFormField, List<String> values) {
        DropDownListField valueDropDownList = new DropDownListField(offerFormField.fieldName);

        switch (offerFormField.fieldType) {
            case "input" -> input(offerFormField.fieldName, values.get(0));
            case "dropdownValue" -> valueDropDownList.selectWithInput(values.get(0));
            case "dropdownValueWithoutInput" -> valueDropDownList.select(values.get(0));
            case "inputTextarea" ->
                    editTextInTextbox($x(String.format(fieldValueInputTextBox, offerFormField.fieldName)), values.get(0));
            default -> fail("Неизвестный тип элемента доля выбора значения поля " + offerFormField.fieldName);
        }
        return this;
    }

    @Step("Сохранить и закрыть окно")
    public CandidateViewPage clickSave() {
        getSelf().$x(".//button[normalize-space() ='Перевести']").click();
        return new CandidateViewPage();
    }

    @Step("Проверить кликабельность кнопки {buttonName}")
    public OfferModalWindow checkButton(String buttonName, boolean expectedClickable) {
        RegularButton.byText(buttonName, getSelf()).checkClickable(expectedClickable);
        return this;
    }

    @Step("Перевести свитчер \"{switcherName}\" в положение {position}")
    public OfferModalWindow setSwitcher(String switcherName, boolean position) {
        SelenideElement switcher = $x("(//div[normalize-space()='" + switcherName + "'])[last()]");
        if (position && !Objects.requireNonNull(switcher.getAttribute("class")).contains("is-checked"))
            switcher.click();
        if (!position && Objects.requireNonNull(switcher.getAttribute("class")).contains("is-checked"))
            switcher.click();
        return this;
    }

    @Step("Нажать Предпросмотр")
    public void clickPreview() {
        RegularButton.byText("Предпросмотр", getSelf()).click();
        Selenide.switchTo().window(1).close();
        Selenide.switchTo().window(0);
    }

    @Step("Нажать \"Сохранить и скачать\"")
    @SneakyThrows
    public File downloadOffer() {
        return getSelf().$x(".//button[normalize-space() ='Сохранить и скачать']").download(20000, withExtension("pdf"));
    }

    @Step("Проверить текст предупреждения")
    public OfferModalWindow checkAlertMessage(String expectedText) {
        getSelf().$x(".//div[@class='alert__body']").shouldHave(text(expectedText));
        return this;
    }

    @Step("Проверить текст предупреждения")
    public OfferModalWindow checkAlertMessageNoAccess() {
        getSelf().$x(".//div[@class='dialog__content__right']").shouldHave(text("Создание оффера запрещено настройками вашей роли.\n" +
                "Для создания оффера измените настройки роли или настройки этапа."));
        return this;
    }

    @Step("Проверить наличие гиперссылки у предупреждения")
    public OfferModalWindow checkAlertLink() {
        getSelf().$x(".//div[@class='alert__body']/a").shouldBe(clickable).shouldHave(innerText("Согласованию"));
        return this;
    }

    public enum OfferFormField {
        //Основная информация
        OFFER_TEMPLATE("Шаблон оффера", "dropdownValue"),
        MIDDLE_NAME("Отчество", "input"),
        LOCATION("Локация", "input"),
        SALARY("Заработная плата (Gross)", "input"),
        SALARY_FOR_TRIAL_PERIOD("Заработная плата (Gross) на исп. срок", "input"),
        BONUSES("Бонусы", "inputTextarea"),
        TRIAL_PERIOD("Испытательный срок", "input"),
        WORKING_HOURS("Режим работы", "dropdownValueWithoutInput"),
        BUSINESS_TRIPS("Командировки", "dropdownValueWithoutInput"),
        MAIN_TASKS("Основные задачи", "inputTextarea");

        @Getter
        private final String fieldName;
        private final String fieldType;

        OfferFormField(String fieldName, String fieldType) {
            this.fieldName = fieldName;
            this.fieldType = fieldType;
        }
    }
}
