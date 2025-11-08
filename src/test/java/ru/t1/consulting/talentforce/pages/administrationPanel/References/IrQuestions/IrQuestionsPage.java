package ru.t1.consulting.talentforce.pages.administrationPanel.References.IrQuestions;

import io.qameta.allure.Step;
import ru.t1.consulting.talentforce.pages.administrationPanel.PanelAdministrationPage;
import ru.t1.consulting.talentforce.utils.annotation.BackPage;
import ru.t1.consulting.talentforce.utils.annotation.Page;
import ru.t1.consulting.talentforce.utils.annotation.Title;

import static com.codeborne.selenide.Selenide.$x;

/**
 * Класс для работы со страницей "Вопросы для собеседования"
 */
@BackPage
@Deprecated(forRemoval = true)
@Title(name = "Вопросы для собеседования")
@Page(url = "/index.php?module=IR_QUESTIONS")
public class IrQuestionsPage extends PanelAdministrationPage {

    @Step("Перейти к созданию вопроса")
    public IrQuestionEditViewPage goToCreateQuestion() {
        $x("//a[normalize-space(text())='Создать' and @class='btn btn-default']").click();
        return new IrQuestionEditViewPage();
    }
}
