package ru.t1.consulting.talentforce.pages.administrationPanel.References;

import com.codeborne.selenide.Condition;
import io.qameta.allure.Step;
import ru.t1.consulting.talentforce.pages.BasePage;
import ru.t1.consulting.talentforce.utils.annotation.Page;
import ru.t1.consulting.talentforce.utils.annotation.ProxyPage;
import ru.t1.consulting.talentforce.utils.annotation.Title;

import static com.codeborne.selenide.Selenide.$x;
import static com.codeborne.selenide.Selenide.switchTo;


/**
 * Страница просмотра PDF шаблона
 */

@ProxyPage
@Title(name = "Карточка PDF шаблона")
@Page(url = "/index.php?module=AOS_PDF_Templates&action=DetailView&record={0}")
public class PdfTemplateDetailViewPage extends BasePage {

    @Step("Проверить отображение элемента сформированной на основе html кода страницы")
    public void checkElem(String path, String text) {
        switchTo().frame($x("//iframe[contains(@src, 'PDF_Templates')]"));
        $x(path).shouldBe(Condition.visible).shouldHave(Condition.text(text));
    }

}
