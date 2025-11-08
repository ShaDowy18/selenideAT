package ru.t1.consulting.talentforce.pages;

import com.codeborne.selenide.Condition;
import com.codeborne.selenide.SelenideElement;
import com.codeborne.selenide.WebDriverRunner;
import io.qameta.allure.Step;
import org.junit.jupiter.api.Assertions;
import org.openqa.selenium.Alert;
import org.openqa.selenium.By;
import ru.t1.consulting.talentforce.pages.components.regular.RegularButton;

import java.util.Objects;

import static com.codeborne.selenide.Selenide.$;
import static com.codeborne.selenide.Selenide.page;
import static org.assertj.core.api.Fail.fail;

/**
 * Класс для всех диалоговых окон и алертов
 */

//todo раздербанить на мелкие классы
public class ActionConfirmPage extends BasePage {

    SelenideElement main = $(By.xpath("(//div[@role='dialog' and @aria-modal='true'])[last()]"));

    SelenideElement alert = $(By.xpath("//div[@role='alert']//p"));

    SelenideElement alertClose = $(By.xpath("//div[@role='alert']/i[contains(@class,'close')]"));

    SelenideElement textMainWindow = $(By.xpath("//div[@class='el-dialog__wrapper dialog' and @visible='visible']/div//div[@class='el-dialog__body']//p/span")); // Локатор для текста в информационном всплывающем окне

    SelenideElement textMainWindowLinkName = $(By.xpath("//div[@role='dialog' and @aria-modal='true']//a[contains(@href, 'HRPAC_VACANCY')]")); // Локатор для Названия вакансии в информационном всплывающем окне

    SelenideElement buttonCancel = $(By.xpath("//div[@role='dialog']//button[contains(@class,'button-cancel')]"));

    SelenideElement buttonClose = $(By.xpath("//div[@class='el-dialog__header']//button[@aria-label='Close']"));

    SelenideElement buttonYes = $(By.xpath("//button//span[contains(text(), 'Да')]"));

    SelenideElement buttonNo = $(By.xpath("//button//span[contains(text(), 'Нет')]"));

    SelenideElement fieldCategoryRejection = $(By.xpath("//div[@aria-label='Причина отказа']//input[@placeholder='Категория отказа']")); //Поле "Категория отказа"

    SelenideElement fieldRejectionReason = $(By.xpath("//div[@aria-label='Причина отказа']//input[@placeholder='Причина отказа']")); //Поле "Причина отказа"

    //------------------------------------------------------------------------------------------------------------------

    @Step("Нажать \"ОК\"")
    public ActionConfirmPage clickOk() {
        $(By.xpath("//p[normalize-space(text())='ОК' or normalize-space(text())='Ok' or normalize-space(text())='ok']/ancestor::div[1] ")).click();
        return this;
    }

    @Step("Нажать \"Отмена\"")
    public void clickCancel() {
        buttonCancel.click();
    }


    @Step("Нажать \"Закрыть\"")
    public void clickClose() {
        buttonClose.click();
    }

    @Step("Действие с диалоговым окном Chrome")
    public void actionChromeAlert(boolean action) {
        String alertText = "отсутсвует диалоговое окно";
        try {
            Alert alertChrome = WebDriverRunner.getWebDriver().switchTo().alert();
            alertText = alertChrome.getText();
            if (action)
                alertChrome.accept();
            else
                alertChrome.dismiss();
        } catch (Exception e) {
            fail("Ошибка подтверждения диалогового окна: " + alertText);
        }
    }

    @Step("Подтверждение диалогового окна Chrome")
    public void acceptAlert() {
        String alertText = "отсутсвует диалоговое окно";
        try {
            Alert alertChrome = WebDriverRunner.getWebDriver().switchTo().alert();
            alertText = alertChrome.getText();
            alertChrome.accept();
        } catch (Exception e) {
            fail("Ошибка подтверждения диалогового окна: " + alertText);
        }
    }

    @Step("Отклонение диалогового окна Chrome")
    public void cancelAlert() {
        String alertText = "отсутсвует диалоговое окно";
        try {
            Alert alertChrome = WebDriverRunner.getWebDriver().switchTo().alert();
            alertText = alertChrome.getText();
            alertChrome.dismiss();
        } catch (Exception e) {
            fail("Ошибка отклонения диалогового окна: " + alertText);
        }
    }

    @Step("Нажать Сохранить")
    public void clickSave() {
        RegularButton.byText("Сохранить");
    }

    @Step("Забрать названия окна подтверждения")
    public String getTitle() {
        checkConfirm(true);
        return main.getAttribute("aria-label");
    }

    @Step("Забрать названия окна подтверждения")
    public String getTextWindow() {
        checkConfirm(true);
        return textMainWindow.getText();
    }

    @Step("Забрать название вакансии окна подтверждения")
    public String getTextWindowLinkName() {
        checkConfirm(true);
        return textMainWindowLinkName.getText();
    }

    @Step("Проверить название окна подтверждения")
    public void checkPopUpText(String text) {
        checkPopUp(true);
        alert.shouldHave(Condition.exactText(text));
    }

    @Step("Закрыть pop-ap окно")
    public void closePopUp() {
        checkPopUp(true);
        alertClose.click();
    }

    @Step("Нажать Да")
    public void clickYes() {
        buttonYes.click();
    }

    @Step("Нажать Нет")
    public void clickNo() {
        buttonNo.click();
    }

    /**
     * Проверяем существование окна подтверждения действия.
     *
     * @param shouldBeVisible - должно ли быть окно
     * @return this
     */
    @Step("Проверить отображение окна подтверждения. Ожидается: {expected}")
    public ActionConfirmPage checkConfirm(boolean shouldBeVisible) {
        main.shouldBe(shouldBeVisible ? Condition.visible : Condition.not(Condition.visible));
        return this;
    }


    /**
     * Проверяем существование всплывающего окна.
     *
     * @param expected - должно ли быть окно
     * @return this
     */
    @Step("Проверить отображение окна подтверждения. Ожидается: {expected}")
    public ActionConfirmPage checkPopUp(final boolean expected) {
        if (expected)
            alert.shouldBe(Condition.visible);
        return this;
    }

    /**
     * Проверяем наличие окна подтверждения действия.
     *
     * @param expected - должно ли быть окно
     * @return наличе всплывающего окна
     */
    @Step("Проверить наличие окна подтверждения содержащее текст {textExpected}. Ожидается: {expected}")
    public ActionConfirmPage isPresentWindow(final boolean expected, final String textExpected) {
        if (expected) {
            if (!Objects.requireNonNull(main.getAttribute("aria-label")).equals(textExpected)) {
                Assertions.assertTrue(main.isDisplayed(), "Окно подтверждения не отображается");
            } else {
                return page(ActionConfirmPage.class);
            }
        }
        return this;
    }

    @Step("Получить текст \"Категория отказа\"")
    public String getFailureCategory() {
        return fieldCategoryRejection.getAttribute("value");
    }

    @Step("Получить текст \"Причина отказа\"")
    public String getFailureReason() {
        return fieldRejectionReason.getAttribute("value");
    }

    public ActionConfirmPage fillingReturnReason(String textReason) {
        SelenideElement fieldReason = $(By.name("reason_for_return"));
        fieldReason.click();
        fieldReason.sendKeys(textReason);
        clickSave();
        return this;
    }
}
