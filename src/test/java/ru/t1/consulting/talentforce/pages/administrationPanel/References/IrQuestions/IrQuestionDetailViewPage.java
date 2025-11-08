package ru.t1.consulting.talentforce.pages.administrationPanel.References.IrQuestions;

import com.codeborne.selenide.CollectionCondition;
import com.codeborne.selenide.SelenideElement;
import io.qameta.allure.Step;
import ru.t1.consulting.talentforce.pages.BasePage;
import ru.t1.consulting.talentforce.pages.administrationPanel.References.IrQuestions.IrQuestionEditViewPage.QuestionFields;
import ru.t1.consulting.talentforce.utils.annotation.Page;
import ru.t1.consulting.talentforce.utils.annotation.ProxyPage;

import java.util.Objects;

import static com.codeborne.selenide.Condition.text;
import static com.codeborne.selenide.Selenide.$$x;
import static com.codeborne.selenide.Selenide.$x;

@ProxyPage
@Page(url = "/index.php?module=IR_QUESTIONS&action=DetailView&record={0}")
public class IrQuestionDetailViewPage extends BasePage {

    @Step("Проверить что значение поля {vacancyFormField.fieldName} - {value}")
    public IrQuestionDetailViewPage checkField(QuestionFields questionField, String value) {
        $x("//div[contains(text(), '" + questionField.getName() + "')]/following::div[1]").shouldHave(text(value));
        return this;
    }

    @Step("Проверить сохраненные ответы")
    public IrQuestionDetailViewPage checkSavedAnswers(String... answers) {
        SelenideElement subPanel = $x("//a[@id='subpanel_title_ansver_options']");
        $$x("//div[@type='AnswerOptions']/div[@class='item']").shouldHave(CollectionCondition.texts(answers));
        if (Objects.requireNonNull(subPanel.getAttribute("aria-expanded")).equals("false"))
            subPanel.click();
        $$x("//tr[@class='oddListRowS1' or @class='evenListRowS1']//td/a").shouldHave(CollectionCondition.texts(answers));
        return this;
    }
}
