package ru.t1.consulting.talentforce.pages.elements.modalwindows.candidates;

import com.codeborne.selenide.SelenideElement;
import io.qameta.allure.Step;
import ru.t1.consulting.talentforce.pages.components.regular.RegularButton;
import ru.t1.consulting.talentforce.pages.elements.Alert;
import ru.t1.consulting.talentforce.pages.elements.fields.DropDownListField;
import ru.t1.consulting.talentforce.pages.elements.modalwindows.ModalWindow;

import java.util.Objects;

import static com.codeborne.selenide.Condition.attribute;
import static com.codeborne.selenide.Selenide.$x;

public class SavingResumeModalWindow extends ModalWindow {
    SelenideElement backgroundProcessIconInNavigationMenu = $x("//div[@class='progress-parent']");

    public SavingResumeModalWindow() {
        super("Сохранить резюме");
    }

    public SavingResumeModalWindow checkActiveFormat(String format) {
        $x("//input[@value='" + format + "']").shouldHave(attribute("checked", "true"));
        return this;
    }

    public SavingResumeModalWindow setActiveFormat(String format) {
        SelenideElement formatEl = $x("//label[.//input[@value='" + format + "']]");
        if (!(Objects.requireNonNull(formatEl.getAttribute("class")).contains("is-checked"))) formatEl.click();
        return this;
    }

    public SavingResumeModalWindow setResumeTemplate(String templateName) {
        new DropDownListField(getSelf().$x(".//input[@class='el-input__inner']")).select(templateName);
        return this;
    }

    @Step("Нажать кнопку Отмена")
    public void clickButtonCancel() {
        RegularButton.byText("Отменить", getSelf()).click();
        getSelf().shouldNotBe(visible);
    }

    @Step("Нажать кнопку Сохранить")
    public SavingResumeModalWindow clickButtonSave() {
        RegularButton.byText("Сохранить", getSelf()).click();
        new ModalWindow("dialog").getSelf().shouldBe(visible);
        return this;
    }

    @Step("Нажать кнопку Отмена в окне с прогресс-баром скачивания резюме")
    public void clickButtonCanselSavingProcess() {
        new ModalWindow("dialog").getSelf().$x(".//button[.//p[contains(text(),'Отменить')]]").click();
        ModalWindow cancelSaving = new ModalWindow("Остановить процесс?");
        cancelSaving.clickButton("Подтвердить");
        cancelSaving.getSelf().shouldNotBe(visible);
        backgroundProcessIconInNavigationMenu.shouldNotBe(visible);
        new Alert().checkStatus(false).checkText("Сохранение резюме отменено пользователем");
    }
}
