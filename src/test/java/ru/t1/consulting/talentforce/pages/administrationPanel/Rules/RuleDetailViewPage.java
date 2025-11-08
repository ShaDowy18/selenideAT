package ru.t1.consulting.talentforce.pages.administrationPanel.Rules;

import com.codeborne.selenide.CollectionCondition;
import com.codeborne.selenide.Condition;
import io.qameta.allure.Step;
import org.openqa.selenium.By;
import ru.t1.consulting.talentforce.pages.BasePage;
import ru.t1.consulting.talentforce.utils.annotation.BackPage;
import ru.t1.consulting.talentforce.utils.annotation.Page;

import static com.codeborne.selenide.Selenide.$;

@BackPage
@Page(url = "/index.php?module=HRPAC_FIELD_RULES&action=DetailView&record={0}")
public class RuleDetailViewPage extends BasePage {

    @Step("Проверить наименование правила")
    public RuleDetailViewPage checkRuleName(String value) {
        $(By.id("name")).shouldHave(Condition.text(value));
        return this;
    }

    @Step("Проверить условие скрытия")
    public RuleDetailViewPage checkCondition(int rowNumber, String module, String form, String type, String name) {
        $(By.id("conditionRow" + rowNumber))
                .$$x("./td")
                .shouldHave(CollectionCondition.texts(module, form, type, name, ""));
        return this;
    }

    @Step("Проверить условие для пользователя")
    public RuleDetailViewPage checkConditionForUser(int rowNumber, String type, String operator, String name) {
        $(By.id("actionRow" + rowNumber))
                .$$x("./td")
                .shouldHave(CollectionCondition.texts(type, operator, name, ""));
        return this;
    }
}
