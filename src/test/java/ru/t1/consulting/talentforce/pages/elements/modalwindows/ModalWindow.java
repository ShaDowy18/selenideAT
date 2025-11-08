package ru.t1.consulting.talentforce.pages.elements.modalwindows;

import com.codeborne.selenide.Condition;
import com.codeborne.selenide.SelenideElement;
import com.codeborne.selenide.WebElementCondition;
import io.qameta.allure.Step;
import lombok.Getter;
import ru.t1.consulting.talentforce.pages.components.regular.RegularButton;
import ru.t1.consulting.talentforce.pages.elements.Element;
import ru.t1.consulting.talentforce.pages.elements.fields.InputField;

import java.time.Duration;

import static com.codeborne.selenide.Condition.*;
import static com.codeborne.selenide.Selenide.$x;
import static com.codeborne.selenide.Selenide.page;
import static io.qameta.allure.Allure.step;
import static ru.t1.consulting.talentforce.pages.elements.modalwindows.ModalWindow.SearchStrategy.ROOT_ELEMENT;


/**
 * Класс родитель для всех модальных окон
 */
public class ModalWindow extends Element {

    public ModalWindow(String name) {
        this(name, ROOT_ELEMENT);
    }

    public ModalWindow() {
        super($x("//div[@role='dialog']"));
    }

    public ModalWindow(SelenideElement element) {
        super(element);
    }

    public ModalWindow(String name, SearchStrategy searchStrategy) {
        super($x(String.format(searchStrategy.getXpath(), name)).shouldBe(visible, Duration.ofSeconds(10)));
        this.name = name;
    }

    /**
     * Проверка видимости кнопки
     */
    @Step("Проверить видимость кнопки {buttonName}")
    public ModalWindow checkButtonVisible(String buttonName) {
        RegularButton.byText(buttonName, getSelf()).checkVisible(true);
        return this;
    }

    /**
     * Проверка доступности кнопки
     */
    public ModalWindow checkButtonClickable(String buttonName, boolean expectedClickable) {
        RegularButton.byText(buttonName, getSelf()).checkClickable(expectedClickable);
        return this;
    }

    /**
     * Клик по кнопке
     */
    @Step("Клик по кнопке {buttonName}")
    public ModalWindow clickButton(String buttonName) {
        RegularButton.byText(buttonName, getSelf()).click();
        return this;
    }

    /**
     * Клик по кнопке
     */
    @Step("Клик по кнопке {buttonName}")
    public <F> F clickButton(String buttonName, Class<F> pageClass) {
        RegularButton.byText(buttonName, getSelf()).click();
        return page(pageClass);
    }

    @Step("Проверить заголовок модального окна")
    public ModalWindow checkHeader(String header) {
        getSelf().$x(".//div[@class='el-dialog__header']").shouldHave(text(header));
        return this;
    }

    @Step("Проверить текст модального окна")
    public ModalWindow checkText(String textWindow) {
        getSelf().$(".el-dialog__body").shouldHave(text(textWindow));
        return this;
    }

    @Step("Проверить текст в левом блоке")
    public ModalWindow checkLeftBlockText(String text) {
        getSelf().$("div[class='item active']").shouldHave(text(text));
        return this;
    }

    @Step("Проверить положение свитчера \"{switcherName}\"")
    public ModalWindow checkSwitcher(String switcherName, boolean expectedPosition) {
        WebElementCondition condition = Condition.attributeMatching("class", ".*is-checked.*");
        $x("//*[normalize-space(text()) = '" + switcherName + "']//ancestor::*[@role='switch']").shouldHave(expectedPosition ? condition : not(condition));
        return this;
    }

    @Step("Проверить текст модального окна")
    public ModalWindow inputText(String field, String value) {
        new InputField(getSelf(), field).input(value);
        return this;
    }

    public ModalWindow checkVisible(boolean expectedVisible) {
        step("Проверить"+ (expectedVisible ? "отображается" : "не отображается") + " модальное окно " + this.name, () ->
                getSelf().shouldBe(expectedVisible ? visible : not(visible), Duration.ofSeconds(10)));
        return this;
    }

    public ModalWindow clickOk(boolean expectedNewWindow) {
        if (RegularButton.byText("Ok").isDisplayed())
            RegularButton.byText("Ok", getSelf()).click();
        else
            RegularButton.byText("Ок", getSelf()).click();
        getSelf().shouldNotBe(expectedNewWindow ? focused : visible, Duration.ofSeconds(20));
        return this;
    }

    public ModalWindow clickOk() {
        clickOk(false);
        return this;
    }

    @Step("Закрыть модальное окно")
    public ModalWindow closeWindow() {
        getSelf().$x(".//button[@aria-label='Close']").click();
        getSelf().shouldNotBe(visible);
        return this;
    }

    @Getter
    public enum SearchStrategy {
        INNER_ELEMENT("//div[@role='dialog' and .//*[contains(@class, 'dialog__title') and normalize-space(text())='%s']]"),
        ROOT_ELEMENT("(//div[@role='dialog' and contains(@aria-label, '%s')])[last()]");

        private final String xpath;

        SearchStrategy(String xpath) {
            this.xpath = xpath;
        }
    }
}