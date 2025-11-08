package ru.t1.consulting.talentforce.pages.elements.tabs.candidates;

import lombok.Getter;
import org.openqa.selenium.By;
import ru.t1.consulting.talentforce.pages.elements.Element;
import ru.t1.consulting.talentforce.pages.elements.table.QuestionnaireTable;
import ru.t1.consulting.talentforce.utils.annotation.Id;
import ru.t1.consulting.talentforce.utils.annotation.Title;

import static com.codeborne.selenide.Selenide.$;
import static com.codeborne.selenide.Selenide.$x;

@Id(value = "tab-candidate_questionnaire")
@Title(name = "Анкеты")
public class QuestionnaireTab extends Element {

    @Getter
    QuestionnaireTable questionnaireTable;

    public QuestionnaireTab() {
        super($(By.id("tab-candidate_questionnaire")));
        this.questionnaireTable = new QuestionnaireTable($x("//div[@class='questionnaires-tab']"));
    }
}