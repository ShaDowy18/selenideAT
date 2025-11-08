package ru.t1.consulting.talentforce.pages.administrationPanel.Rules;

import com.codeborne.selenide.Condition;
import io.qameta.allure.Step;
import org.openqa.selenium.By;
import ru.t1.consulting.talentforce.pages.administrationPanel.PanelAdministrationPage;
import ru.t1.consulting.talentforce.utils.annotation.BackPage;
import ru.t1.consulting.talentforce.utils.annotation.Page;
import ru.t1.consulting.talentforce.utils.annotation.Title;

import static com.codeborne.selenide.Selenide.$;
import static com.codeborne.selenide.Selenide.$x;

@BackPage
@Title(name = "Правила")
@Page(url = "/index.php?module=HRPAC_FIELD_RULES")
public class RulePage extends PanelAdministrationPage {

    @Step("Перейти к созданию правила")
    public RuleEditViewPage createRule() {
        $(By.id("buttontoggle")).click();
        $(By.id("actionMenuSidebar")).shouldBe(Condition.visible)
                .$x(".//a[@data-action-name='Add']").click();
        return new RuleEditViewPage();
    }

    @Step("Перейти к редактированию правила")
    public RuleEditViewPage editRule(String ruleName) {
        $x("//tr[.//a[normalize-space(text())='" + ruleName + "']]//a[@class='edit-link']").click();
        return new RuleEditViewPage();
    }
}
