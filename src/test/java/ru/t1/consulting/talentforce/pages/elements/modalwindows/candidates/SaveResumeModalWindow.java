package ru.t1.consulting.talentforce.pages.elements.modalwindows.candidates;

import com.codeborne.selenide.Condition;
import com.codeborne.selenide.Selenide;
import io.qameta.allure.Step;
import lombok.SneakyThrows;
import ru.t1.consulting.talentforce.pages.BasePage;
import ru.t1.consulting.talentforce.pages.components.regular.RegularButton;
import ru.t1.consulting.talentforce.pages.elements.fields.DropDownListField;
import ru.t1.consulting.talentforce.pages.elements.modalwindows.ModalWindow;

import java.io.File;

import static com.codeborne.selenide.Selenide.$x;


/**
 * Класс для работы с модальным окном "Сохранить резюме"
 */
public class SaveResumeModalWindow extends ModalWindow {

    public SaveResumeModalWindow() {
        super("Сохранить резюме");
    }

    @Step("Проверить активность кнопки {buttonName} - {expectedActivity}")
    public SaveResumeModalWindow checkButtonActivity(String buttonName, boolean expectedActivity) {
        RegularButton.byText(buttonName).checkClickable(expectedActivity);
        return this;
    }

    @Step("Выбрать вакансию")
    public SaveResumeModalWindow chooseVacancy(String vacancyName) {
        new DropDownListField(getSelf(), "Выберите вакансию").getSelf().click();
        $x("//li[contains(@class, 'el-select-dropdown') and normalize-space(.)='" + vacancyName + "']")
                .shouldBe(Condition.visible, Condition.enabled).click();
        return this;
    }

    @Step("Выбрать шаблон")
    public SaveResumeModalWindow chooseTemplate(String templateName) {
        new DropDownListField(getSelf(), "Выберите шаблон").selectWithInput(templateName);
        return this;
    }

    @Step("Проверить отображение поля {fieldName}")
    public SaveResumeModalWindow checkField(String fieldName, boolean expectedVisibility) {
        new DropDownListField(fieldName).checkVisible(expectedVisibility);
        return this;
    }

    @Step("Проверить поле \"Выберите резюме\"")
    public SaveResumeModalWindow checkFieldResume(String value) {
        new DropDownListField("Выберите резюме").getSelf().shouldHave(Condition.value(value));
        return this;
    }

    @Step("Выбрать резюме")
    public SaveResumeModalWindow chooseResume(String resumeName) {
        new DropDownListField(getSelf(), "Выберите резюме").select(resumeName);
        return this;
    }

    @Step("Заполнить поле \"Комментарий\"")
    public SaveResumeModalWindow addComment(String value) {
        $x("//div[@name='comment']").sendKeys(value);
        Selenide.sleep(1000);
        return this;
    }

    @Step("Проверить чек-бокс \"Сохранить в формате\" (установлено значение {expectedActiveFormat})")
    public SaveResumeModalWindow checkFormat(String expectedActiveFormat) {
        getSelf().$x(".//label[./span[contains(text(),'" + expectedActiveFormat + "')]]")
                .shouldHave(Condition.attributeMatching("class", ".*is-checked"));
        return this;
    }

    @Step("Установить чек-бокс \"Сохранить в формате\" (установить значение {format})")
    public SaveResumeModalWindow chooseFormat(String format) {
        getSelf().$x(".//label[./span[contains(text(),'" + format + "')]]").click();
        return this;
    }

    @Step("Открыть предпросмотр резюме")
    public void openResumePreview() {
        RegularButton.byText("Предпросмотр", getSelf()).checkVisible(true);
        RegularButton.byText("Предпросмотр", getSelf()).click();
        Selenide.sleep(1000);
        Selenide.switchTo().window("about:blank");
    }

    @Step("Нажать кнопку Сохранить")
    @SneakyThrows
    public File clickButtonSave() {
        return getSelf().$x(".//button[.//p[contains(text(),'Сохранить')]]").download();
    }

    @Override
    public SaveResumeModalWindow checkVisible(boolean expectedVisibleWindow) {
        super.checkVisible(expectedVisibleWindow);
        return this;
    }

    public static class ResumePreviewWindow extends BasePage {

        @Step("Проверить отображение верхнего колонтитула")
        public ResumePreviewWindow checkHeader(String value) {
            $x("//div[@class='header__text']").shouldHave(Condition.text(value));
            return this;
        }

        @Step("Проверить поле {field}")
        public ResumePreviewWindow checkField(String field, String value) {
            $x(".//*[@id='" + field + "']").shouldHave(Condition.text(value));
            return this;
        }

        @Step("Проверить отображение нижнего колонтитула")
        public void checkFooter(String value) {
            $x("//div[@class='footer']").shouldHave(Condition.text(value));
        }
    }
}
