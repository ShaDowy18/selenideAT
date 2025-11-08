package ru.t1.consulting.talentforce.pages.elements.blocks;

import com.codeborne.selenide.Condition;
import com.codeborne.selenide.Selenide;
import com.codeborne.selenide.SelenideElement;
import com.codeborne.selenide.WebElementCondition;
import io.qameta.allure.Step;
import ru.t1.consulting.talentforce.pages.candidates.CandidateViewPage;
import ru.t1.consulting.talentforce.pages.elements.Element;

import static com.codeborne.selenide.Condition.not;
import static com.codeborne.selenide.Selenide.$x;

public class CandidateCard extends Element {

    public CandidateCard(String candidateId) {
        super($x("//div[@class='candidate' and .//a[contains(@href, '" + candidateId + "')]]"));
    }

    @Step("Проверить, что чек-бокс {expectedValue}")
    public CandidateCard checkSelectCandidateCheckbox(boolean expectedValue) {
        WebElementCondition condition = Condition.attributeMatching("class", ".*is-checked.*");
        getSelf().$x(".//label[contains(@class, 'el-checkbox')]").shouldHave(expectedValue ? condition : not(condition));
        return this;
    }

    @Step("Выбрать кандидата")
    public CandidateCard selectCandidates() {
        getSelf().$x(".//label/span[contains(@class,'el-checkbox__input')]").click();
        return this;
    }

    @Step("Переход на страницу кандидата")
    public CandidateViewPage goToCandidateDetailViewPage() {
        SelenideElement elem = getSelf().$x(".//h3");
        Selenide.executeJavaScript("arguments[0].click();", elem);
        return new CandidateViewPage();
    }
}
