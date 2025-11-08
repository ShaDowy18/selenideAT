package ru.t1.consulting.talentforce.pages.administrationPanel.References.selectionStages;

import com.codeborne.selenide.CollectionCondition;
import com.codeborne.selenide.Condition;
import com.codeborne.selenide.SelenideElement;
import io.qameta.allure.Step;
import lombok.Getter;
import ru.t1.consulting.talentforce.pages.BasePage;
import ru.t1.consulting.talentforce.pages.components.regular.RegularButton;
import ru.t1.consulting.talentforce.pages.elements.fields.DropDownListField;
import ru.t1.consulting.talentforce.pages.elements.fields.InputField;
import ru.t1.consulting.talentforce.utils.annotation.BackPage;
import ru.t1.consulting.talentforce.utils.annotation.Page;
import ru.t1.consulting.talentforce.utils.annotation.Title;

import java.time.Duration;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;

import static com.codeborne.selenide.Condition.*;
import static com.codeborne.selenide.Selenide.*;
import static org.junit.jupiter.api.Assertions.fail;

/**
 * Класс для работы со страницей редактирования "Этапа подбора"
 */

@BackPage
@Title(name = "Редактирование этапа подбора")
@Page(url = "/index.php?module=HRPAC_SELECTION_STAGE&action=EditView&record={0}")
public class SelectionStageEditViewPage extends BasePage {

    @Step("Заполнить поле {field.name} значением {values}")
    public SelectionStageEditViewPage fillField(StageFormField field, String... values) {
        DropDownListField valueDropDownList = new DropDownListField(field.name);
        switch (field.type) {
            case "input" -> new InputField(field.name).clearAndInput(List.of(values).get(0));
            case "dropdownSomeValue" -> fillSomeValueField(field, values);
            case "dropdownValue" -> valueDropDownList.select(List.of(values).get(0));
            default -> fail("Неизвестный тип элемента доля выбора значения поля " + field.name);
        }
        return this;
    }

    @Step("Заполнить Номер позиции")
    public SelectionStageEditViewPage fillItemNumber(Integer value) {
        new InputField($x("//input[@role='spinbutton']")).clearAndInput(value.toString());
        return this;
    }

    @Step("Заполнить поле {field.name} значением {values}")
    public void fillSomeValueField(StageFormField field, String... values) {
        SelenideElement fieldEl = $x("//*[normalize-space(text())='" + field.name + "']//following::input[@class='el-select__input is-big'][1]");
        fieldEl.scrollIntoView("{block: \"center\"}").click();
        Arrays.stream(values).forEach(option -> $x("//div[@x-placement]//li[normalize-space(.)='" + option.trim() + "']")
                .shouldBe(clickable, Duration.ofSeconds(30)).click());
        actions().moveToElement(fieldEl).click().perform();
    }

    @Step("Очистить поле {field.name}")
    public SelectionStageEditViewPage cleanField(StageFormField field) {
        switch (field.type) {
            case "input" -> new InputField(field.name).clear();
            case "dropdownSomeValue" -> $$x("//*[normalize-space(text())='" + field.name + "']" +
                    "//following::div[@class='el-select__tags'][1]//*[@class='el-tag__close el-icon-close']")
                    .asFixedIterable().forEach(SelenideElement::click);
        }
        return this;
    }

    @Step("Проверить что поле {vacancyFormField.fieldName} - пустое")
    public void checkEmptyField(StageFormField field) {
        $x("//*[normalize-space(text())='" + field.getName() + "']//following::input[contains(@class,'el-input__inner')][1]")
                .shouldBe(empty);
    }

    @Step("Проставить значение чекбокса \"{checkboxName.title}\" - {expectedActivity}")
    public SelectionStageEditViewPage setCheckbox(CheckBox name, boolean expectedActivity) {
        SelenideElement checkbox = $x("//label[.//span[normalize-space(text())='" + name.name + "']]");
        if (expectedActivity) {
            if (!Objects.requireNonNull(checkbox.getAttribute("class")).contains("is-checked"))
                checkbox.scrollIntoView("{block: \"center\"}").click();
        } else {
            if (Objects.requireNonNull(checkbox.getAttribute("class")).contains("is-checked"))
                checkbox.scrollIntoView("{block: \"center\"}").click();
        }
        return this;
    }

    @Step("Проверить валидацию обязательных полей \"Этап подбора\" и \"Обязательный этап\"")
    public void checkValidationOfFields() {
        new InputField(StageFormField.NAME.name).getSelf()
                .shouldHave(Condition.cssValue("border", "1px solid rgb(204, 14, 14)"));
        new InputField(StageFormField.REQUIRED_STAGE.name).getSelf()
                .shouldHave(Condition.cssValue("border", "1px solid rgb(204, 14, 14)"));
    }

    @Step("Проверить отображение блока \"Действия при переводе на этап\"")
    public SelectionStageEditViewPage checkAddActionBlock() {
        SelenideElement addActionBlock = $x("//div[contains(@class,'actions_when_moving_to_a_stage')]");
        addActionBlock.shouldBe(visible).$x(".//h4").shouldHave(text("Действия при переводе на этап"));
        return this;
    }

    @Step("Добавить действие при переводе на этап (клик по кнопку \"Добавить\")")
    public SelectionStageEditViewPage clickAddAction() {
        RegularButton.byText("Добавить").checkClickable(true).click();
        return this;
    }

    @Step("Проверить количество действий")
    public SelectionStageEditViewPage checkCountOfActions(int count) {
        $$x("//div[@class='actions-item']").shouldHave(CollectionCondition.size(count));
        return this;
    }

    @Step("Заполнить поля действия")
    public SelectionStageEditViewPage fillAction(int actionNumber, Actions actionName, boolean skip) {
        SelenideElement action = getAction(actionNumber);
        new DropDownListField(action, "Действие").select(actionName.name);
        SelenideElement checkbox = $x("//label[.//*[normalize-space(text())='Можно пропустить']]//span[contains(@class,'el-checkbox__input')]");
        if (skip) {
            if (!Objects.requireNonNull(checkbox.getAttribute("class")).contains("is-checked"))
                checkbox.scrollIntoView("{block: \"center\"}").click();
        } else {
            if (Objects.requireNonNull(checkbox.getAttribute("class")).contains("is-checked"))
                checkbox.scrollIntoView("{block: \"center\"}").click();
        }
        return this;
    }

    @Step("Проверить значение чекбокса \"{checkboxName.title}\" - {expectedActivity}")
    public SelectionStageEditViewPage checkCheckbox(CheckBox checkbox, boolean expectedActivity) {
        $x("//label[.//*[normalize-space(text())='" + checkbox.name + "']]//span[contains(@class,'el-checkbox__input')]")
                .shouldHave(attribute("class", expectedActivity ? "el-checkbox__input is-checked" : "el-checkbox__input"));
        return this;
    }

    public SelenideElement getAction(int actionNumber) {
        return $x("//div[@class='actions-item'][" + actionNumber + "]");
    }

    @Step("Удалить действия при переводе на этап")
    public SelectionStageEditViewPage deleteAction(int actionNumber) {
        getAction(actionNumber).$x(".//div[@class='button-content']").shouldBe(clickable).click();
        return this;
    }

    @Step("Проверить поля действия")
    public SelectionStageEditViewPage checkAction(int actionNumber, Actions actionName, boolean skip) {
        SelenideElement action = getAction(actionNumber);
        new InputField(action, "Действие").checkCurrentValue(actionName.name);
        $x("(//label[.//*[normalize-space(text())='Можно пропустить']])[" + actionNumber + "]" +
                "//span[contains(@class,'el-checkbox__input')]")
                .shouldHave(attribute("class", skip ? "el-checkbox__input is-checked" : "el-checkbox__input"));
        return this;
    }

    public SelectionStageDetailViewPage clickSave() {
        RegularButton.byText("Сохранить").click();
        return new SelectionStageDetailViewPage();
    }

    @Step("Нажать кнопку {button}")
    public SelectionStageEditViewPage clickButton(String button) {
        RegularButton.byText(button).click();
        return this;
    }

    @Getter
    public enum StageFormField {
        NAME("Этап подбора", "input"),
        REQUIRED_STAGE("Этап по умолчанию в шаблонах этапов подбора", "dropdownValue"),
        STATUS("Статусы у этапа", "dropdownSomeValue"),
        ORDERED("Упорядочивание этапа", "dropdownValue"),
        ITEM_NUMBER("Номер позиции", "input"),
        CHECKS("Проверки при переводе на этап", "dropdownSomeValue");

        private final String name;
        private final String type;

        StageFormField(String name, String type) {
            this.name = name;
            this.type = type;
        }
    }

    public enum Actions {
        NO_ACTION("", null),
        EXIT_REQUEST("Заявка на выход: вывод формы", "[{\"skip\":\"0\",\"actions\":\"HRPAC_NEW_EPLOYEE_EXIT\"}]"),
        SEND_EMAIL("Отправить письмо", "[{\"skip\":\"0\",\"actions\":\"Emails\"}]"),
        OFFER("Оффер: вывод формы", "[{\"skip\":\"0\",\"actions\":\"HRPAC_OFFERS\"}]"),
        SECURITY_QUESTIONS("Вопросы СБ", "[{\"skip\":\"0\",\"actions\":\"HRPAC_CUSTOM_POPUP\"}]"),
        MAKE_MEETING("Назначить встречу", "[{\"skip\":\"0\",\"actions\":\"HRPAC_EVENT\"}]"),
        FILL_EMAIL("Окно ввода корпоративной почты", "[{\"skip\":\"0\",\"actions\":\"CORPORATE_EMAIL\"}]");
        @Getter
        private final String name;
        @Getter
        private final String sqlAction;

        Actions(String name, String sqlAction) {
            this.name = name;
            this.sqlAction = sqlAction;
        }
    }

    public enum CheckBox {
        ATTACH_TO_VACANCY("Разрешено прикрепить к вакансии"),
        //VIEW_POPUP("Отображение попапа для отправки анкеты кадров"),
        MASS_TRANSFER("Можно массово перевести на этот этап");

        @Getter
        private final String name;

        CheckBox(String name) {
            this.name = name;
        }
    }
}
