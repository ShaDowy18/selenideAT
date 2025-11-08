package ru.t1.consulting.talentforce.pages.administrationPanel.Rules;

import com.codeborne.selenide.CollectionCondition;
import com.codeborne.selenide.Condition;
import com.codeborne.selenide.SelenideElement;
import io.qameta.allure.Step;
import org.openqa.selenium.By;
import ru.t1.consulting.talentforce.pages.BasePage;
import ru.t1.consulting.talentforce.utils.annotation.BackPage;
import ru.t1.consulting.talentforce.utils.annotation.Page;

import static com.codeborne.selenide.Selenide.$;
import static com.codeborne.selenide.Selenide.$x;
import static io.qameta.allure.Allure.step;

@BackPage
@Page(url = "/index.php?module=HRPAC_FIELD_RULES&return_module=HRPAC_FIELD_RULES&action=EditView&record={0}")
public class RuleEditViewPage extends BasePage {

    SelenideElement saveButton = $(By.id("SAVE"));
    SelenideElement cancelButton = $(By.id("CANCEL"));
    SelenideElement ruleNameField = $(By.id("name"));

    @Step("Проверить кнопки")
    public RuleEditViewPage checkButton() {
        saveButton.shouldBe(Condition.visible);
        cancelButton.shouldBe(Condition.visible);
        return this;
    }

    @Step("Проверить форму создания правила")
    public RuleEditViewPage checkForm() {
        step("- блок Основная информация", () ->
                $x("//div[@class='panel panel-default']").shouldBe(Condition.visible));
        step("- поле Правило(обязательное, текстовое)", () -> {
            $x("//div[@data-label='LBL_NAME']/span")
                    .shouldHave(Condition.attribute("class", "required"));
            ruleNameField.shouldBe(Condition.visible);
        });
        step("- поле Активность(значение по умолчанию Активен)", () ->
                $(By.id("activity")).shouldBe(Condition.visible)
                        .$x("./option[@selected]")
                        .shouldHave(Condition.text("Активен")));
        step("- кнопка \"Скрывать\"", () ->
                $(By.id("extcondition")).shouldBe(Condition.visible)
                        .$x(".//button").shouldBe(Condition.visible, Condition.enabled));
        step("- столбцы Модуль, Форма, Тип, Название", () ->
                $(By.id("extcondition")).$x(".//table[@id='conditionscustom']").shouldBe(Condition.visible)
                        .$$x(".//td")
                        .shouldHave(CollectionCondition.texts("Модуль", "Форма", "Тип", "Название", "")));
        step("- кнопка \"Для пользователей\"", () ->
                $(By.id("extaction")).shouldBe(Condition.visible)
                        .$x(".//button").shouldBe(Condition.visible, Condition.enabled));
        step("- столбцы Тип, Оператор сравнения, Название", () ->
                $(By.id("extaction")).$x(".//table[@id='actionscustom']").shouldBe(Condition.visible)
                        .$$x(".//td").shouldHave(CollectionCondition.texts("Тип", "Оператор сравнения", "Название", "")));
        return this;
    }

    @Step("Ввести наименование правила")
    public RuleEditViewPage setRuleName(String value) {
        ruleNameField.clear();
        ruleNameField.sendKeys(value);
        return this;
    }

    @Step("Добавить условие скрытия")
    public RuleEditViewPage addCondition() {
        $(By.id("extcondition")).$x(".//button").click();
        return this;
    }

    @Step("Установить условия скрытия")
    public RuleEditViewPage setCondition(int rowNumber, String module, String form, String type, String name) {
        SelenideElement conditionRow = $(By.id("conditionRow" + rowNumber));
        conditionRow.$x(".//select[contains(@name,'parent_module')]")
                .selectOption(module);
        conditionRow.$x(".//select[contains(@name,'view_name')]")
                .selectOption(form);
        conditionRow.$x(".//select[contains(@name,'condition_type')]")
                .selectOption(type);
        conditionRow.$x(".//select[contains(@name,'[name]')]").shouldBe(Condition.visible)
                .selectOption(name);
        return this;
    }

    @Step("Добавить условие для пользователя")
    public RuleEditViewPage addConditionForUser() {
        $(By.id("extaction")).$x(".//button").click();
        return this;
    }

    @Step("Установить условие для пользователя")
    public RuleEditViewPage setConditionForUser(int rowNumber, String type, String operator, String name) {
        SelenideElement conditionRow = $(By.id("actionRow" + rowNumber));
        conditionRow.$x(".//select[contains(@name,'action_type')]")
                .selectOption(type);
        conditionRow.$x(".//select[contains(@name,'operator_type')]")
                .selectOption(operator);
        conditionRow.$x(".//select[contains(@name,'[name]')]")
                .selectOption(name);
        return this;
    }

    @Step("нажать Сохранить")
    public RuleDetailViewPage clickSave() {
        saveButton.click();
        return new RuleDetailViewPage();
    }
}
