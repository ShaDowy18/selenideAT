package ru.t1.consulting.talentforce.pages.vacancies;

import com.codeborne.selenide.Condition;
import com.codeborne.selenide.Selenide;
import com.codeborne.selenide.SelenideElement;
import io.qameta.allure.Step;
import ru.t1.consulting.talentforce.pages.BasePage;
import ru.t1.consulting.talentforce.utils.annotation.Page;

import java.io.File;

import static com.codeborne.selenide.Condition.attributeMatching;
import static com.codeborne.selenide.Condition.text;
import static com.codeborne.selenide.Selenide.$x;

@Page(url = "/index.php?entryPoint=VacancyEntrypoint&vacancyId={0}")
public class CareerPage extends BasePage {

    @Step("Проверить заголовок карьерной страницы")
    public CareerPage checkHeader() {
        $x("//div[@field='tn_text_1470209944682']").shouldBe(visible)
                .shouldHave(Condition.text("Работа в нашей компании"));
        return this;
    }

    @Step("Проверить наименование вакансии")
    public CareerPage checkVacancyName(String vacancyName) {
        $x("//div[@class='t795__title t-title t-title_xs t-margin_auto']").shouldBe(visible).shouldHave(Condition.text(vacancyName));
        return this;
    }

    @Step("Проверить, что текст отображается как жирный")
    public CareerPage checkBoldText(String text) {
        $x("//div[@id='requirement']//*[text()='" + text + "']").shouldBe(visible).shouldHave(Condition.cssValue("font-weight", "700"));
        return this;
    }

    @Step("Клик по кнопке \"Отправить\"")
    public CareerPage clickSend() {
        $x("//button[@class='t-submit']").click();
        return this;
    }

    @Step("Проверить отображение сообщения об ошибке поля \"{fieldName}\"; Ожидается: {expectedVisibility}")
    public CareerPage checkFormErrorMessage(String fieldName, Boolean expectedVisibility) {
        SelenideElement field = $x("//div[./div[contains(text(),'" + fieldName + "')]]//div[@class='t-input-error']");
        if (expectedVisibility) field.shouldBe(visible).shouldHave(text("Поле обязательно для заполнения"));
        else field.shouldNotBe(visible);
        return this;
    }

    @Step("Заполнить поле \"{fieldName}\"; Значение: {value}")
    public CareerPage fillField(String fieldName, String value) {
        SelenideElement elem = $x("//div[./div[contains(text(),'" + fieldName + "')]]//input")
                .shouldBe(clickable).scrollIntoView("{block: \"center\"}");
        elem.click();
        if (fieldName.equals("Ваш телефон"))
            Selenide.sleep(500);
        elem.sendKeys(value);
        return this;
    }

    @Step("Прикрепить файл резюме")
    public CareerPage addResume(String filePath) {
        File file = new File(filePath);
        String absolutePath = file.getAbsolutePath();
        SelenideElement inputFile = $x("//input[@class='input-type-file']");
        inputFile.sendKeys(absolutePath);
        inputFile.shouldHave(attributeMatching("value", ".*" + file.getName()));
        return this;
    }


}
