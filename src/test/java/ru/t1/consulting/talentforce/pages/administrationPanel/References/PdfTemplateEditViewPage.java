package ru.t1.consulting.talentforce.pages.administrationPanel.References;

import com.codeborne.selenide.Condition;
import com.codeborne.selenide.SelenideElement;
import io.qameta.allure.Step;
import org.openqa.selenium.By;
import org.openqa.selenium.Keys;
import ru.t1.consulting.talentforce.pages.BasePage;
import ru.t1.consulting.talentforce.utils.annotation.BackPage;
import ru.t1.consulting.talentforce.utils.annotation.Page;
import ru.t1.consulting.talentforce.utils.annotation.Title;

import java.awt.*;
import java.awt.datatransfer.Clipboard;
import java.awt.datatransfer.StringSelection;

import static com.codeborne.selenide.Selenide.$;
import static com.codeborne.selenide.Selenide.$x;

/**
 * Страница создания/редактирования PDF шаблона
 */
@BackPage
@Title(name = "Редактирование PDF шаблона")
@Page(url = "/index.php?module=AOS_PDF_Templates&action=EditView&record={0}")
public class PdfTemplateEditViewPage extends BasePage {

    @Step("Ввести название для шаблона в поле PDF-шаблон - {name}")
    public PdfTemplateEditViewPage fillTemplateName(String name) {
        editText($(By.id("name")), name);
        return this;
    }

    @Step("Выбрать тип шаблона - {type}")
    public PdfTemplateEditViewPage selectType(String type) {
        $(By.id("type")).selectOption(type);
        return this;
    }

    @Step("Проверить текст поля - {field}")
    public PdfTemplateEditViewPage checkSelectField(String field, String value, String text) {
        SelenideElement fieldEl = $x("//*[normalize-space(text())='" + field + "']//following::select[1]");
        fieldEl.shouldHave(Condition.value(value));
        fieldEl.$x("./option[@value='" + value + "']").shouldHave(Condition.text(text));
        return this;
    }

    @Step("Проверить текст поля - {field}")
    public PdfTemplateEditViewPage checkInputField(String field, String text) {
        $x("//*[normalize-space(text())='" + field + "']//following::input[1]")
                .shouldHave(Condition.value(text));
        return this;
    }

    @Step("Установить чекбокс - \"Отправить только текст\"")
    public PdfTemplateEditViewPage setCheckbox() {
        if ($(By.id("only_text")).shouldBe(Condition.enabled).getDomProperty("checked").equals("false"))
            $(By.id("only_text")).click();
        $(By.id("description_toolbargroup")).shouldNotBe(Condition.visible);
        return this;
    }

    @Step("Заполнить поле Содержание шаблона (html код для карьерной страницы)")
    public PdfTemplateEditViewPage fillTemplateContent(String content) {
        StringSelection selection = new StringSelection(content);
        Clipboard clipboard = Toolkit.getDefaultToolkit().getSystemClipboard();
        clipboard.setContents(selection, selection);
        $(By.id("description_textarea")).sendKeys(Keys.CONTROL + "v");
        return this;
    }

    @Step("Нажать сохранить")
    public PdfTemplateDetailViewPage clickSave() {
        $(By.id("SAVE")).shouldBe(Condition.enabled).scrollIntoView("{block: \"center\"}").click();
        return new PdfTemplateDetailViewPage();
    }
}
