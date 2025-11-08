package ru.t1.consulting.talentforce.pages.candidateQuestionnaire;

import com.codeborne.selenide.Condition;
import com.codeborne.selenide.SelenideElement;
import io.qameta.allure.Step;
import ru.t1.consulting.talentforce.utils.annotation.Page;
import ru.t1.consulting.talentforce.utils.annotation.Title;

import static com.codeborne.selenide.Selenide.$x;

/**
 * Класс для работы со страницей просмотра "Журнала изменений анкеты кандидата"
 */

@Title(name = "Журнал изменений анкеты кандидата")
@Page(url = "/index.php?module=Audit&action=Popup&query=true&record={0}&module_name=LKK_CANDIDATE_QUESTIONNAIRE&mode=single&create=false")
public class CandidateQuestionnaireChangeLogPage {

    @Step("Проверить последнюю запись с полем: {nameField}")
    public CandidateQuestionnaireChangeLogPage checkLastRecord(String nameField, String oldValue, String newValue, String fioUser, String date) {
        String lastRecordWithName = "(//td[@valign='top' and text()='%s'])[1]/..";
        SelenideElement lastRecord = $x(String.format(lastRecordWithName, nameField));
        lastRecord.$x("./td[2]").shouldHave(Condition.text(nameField));
        lastRecord.$x("./td[3]").shouldHave(Condition.text(oldValue));
        lastRecord.$x("./td[4]").shouldHave(Condition.text(newValue));
        lastRecord.$x("./td[5]").shouldHave(Condition.text(fioUser));
        lastRecord.$x("./td[6]").shouldHave(Condition.text(date));
        return new CandidateQuestionnaireChangeLogPage();
    }
}
