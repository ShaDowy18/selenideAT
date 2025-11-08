package ru.t1.consulting.talentforce.pages.candidateQuestionnaire;

import com.codeborne.selenide.Condition;
import com.codeborne.selenide.SelenideElement;
import io.qameta.allure.Step;
import ru.t1.consulting.talentforce.pages.BasePage;
import ru.t1.consulting.talentforce.testdata.entitiesManager.CandidateManager.VerificationStage;
import ru.t1.consulting.talentforce.utils.annotation.Page;
import ru.t1.consulting.talentforce.utils.annotation.ProxyPage;
import ru.t1.consulting.talentforce.utils.annotation.Title;

import static com.codeborne.selenide.Selenide.$x;
import static com.codeborne.selenide.Selenide.page;


/**
 * Класс для работы со страницей редактирования Анкеты кандидата
 */

@ProxyPage
@Title(name = "Редактирование анкеты кандитата")
@Page(url = "/index.php?module=LKK_CANDIDATE_QUESTIONNAIRE&action=EditView&record={0}")
public class CandidateQuestionnaireEditViewPage extends BasePage {

    @Step("Проверить видимость формы редактирования")
    public void checkFormVisible(boolean expectedVisible) {
        if (expectedVisible)
            $x("//div[contains(@class,'panel-body')]").shouldBe(visible);
        else
            $x("//div[@id='pagecontent' and normalize-space()='У Вас нет доступа к данной странице. Свяжитесь с вашим системным администратором для получения соответствующих прав.']")
                    .shouldBe(Condition.visible);

    }

    @Step("Перевести анкету СБ в статус \"{nameStage.name}\"")
    public CandidateQuestionnaireEditViewPage selectVerificationStage(VerificationStage nameStage) {
        $x("//select[@name='verification_stage']").selectOptionByValue(nameStage.getValue());
        return this;
    }

    @Step("Перевести анкету HR в статус \"{nameStage.name}\"")
    public CandidateQuestionnaireEditViewPage selectVerificationStageHR(VerificationStage nameStage) {
        $x("//select[@name='status_hr']").selectOptionByValue(nameStage.getValue());
        return this;
    }

    @Step("Установить значение поле \"Кандидат будет работать в банке\"")
    public CandidateQuestionnaireEditViewPage selectForBank(boolean forBank) {
        $x("//select[@name='for_bank']").selectOptionByValue(forBank ? "yes" : "no");
        return this;
    }

    @Step("Установить значение поле \"Можно ли звонить кандидату на последнее место работы?\"")
    public CandidateQuestionnaireEditViewPage selectCanCall(boolean canCall) {
        $x("//select[@name='check_format']").selectOptionByValue(canCall ? "one_step" : "two_step");
        return this;
    }

    @Step("Сохранить анкету")
    public CandidateQuestionnaireDetailViewPage clickSave() {
        $x("(//form[@name='EditView']//input[@title='Сохранить'])[1]").shouldBe(Condition.enabled).hover().click();
        return page(CandidateQuestionnaireDetailViewPage.class);
    }

    @Step("Ввести значение в поле \"Название\"")
    public CandidateQuestionnaireEditViewPage setNameQuestionnaire(String name) {
        $x("//input[@name='name']").sendKeys(name);
        return this;
    }

    @Step("Ввести комментарий")
    public CandidateQuestionnaireEditViewPage inputComment(String text) {
        SelenideElement textArea = $x("//div[contains(.,'Текст') or contains(.,'Комментарий')]/following::textarea[1]");
        textArea.clear();
        textArea.sendKeys(text);
        return this;
    }
}
