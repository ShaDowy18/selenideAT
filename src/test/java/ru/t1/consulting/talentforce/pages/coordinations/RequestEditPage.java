package ru.t1.consulting.talentforce.pages.coordinations;

import com.codeborne.selenide.Condition;
import com.codeborne.selenide.ElementsCollection;
import com.codeborne.selenide.SelenideElement;
import io.qameta.allure.Step;
import org.openqa.selenium.Keys;
import ru.t1.consulting.talentforce.pages.components.regular.RegularButton;
import ru.t1.consulting.talentforce.pages.elements.fields.DropDownListField;
import ru.t1.consulting.talentforce.pages.elements.fields.Field;
import ru.t1.consulting.talentforce.pages.elements.fields.InputField;
import ru.t1.consulting.talentforce.pages.elements.fields.TextAreaField;
import ru.t1.consulting.talentforce.pages.vacancies.VacancyEditPage;
import ru.t1.consulting.talentforce.utils.annotation.Page;
import ru.t1.consulting.talentforce.utils.annotation.Title;

import java.time.Duration;
import java.util.Arrays;

import static com.codeborne.selenide.Condition.partialText;
import static com.codeborne.selenide.Selenide.*;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static ru.t1.consulting.talentforce.pages.vacancies.VacancyEditPage.VacancyFormField.*;


/**
 * Класс для создания и редактирования заявки на вакансию
 */

@Title(name = "Страница редактирования Заявки")
@Page(url = "/coordination_request/edit/{0}")
public class RequestEditPage extends VacancyEditPage {

    ElementsCollection listDocument = $$x("//div[@class='documents__list']/div[@class='document']");
    SelenideElement buttonAdditionalActions = $x("//div[@class='header']//ul[contains(@class,'el-dropdown-menu')]/li/div[@class='el-submenu__title']");

    @Step("Проверить адрес страницы на соответствие")
    public RequestEditPage checkURL(String reqID) {
        sleep(500);
        assertTrue(webdriver().driver().url()
                .contains(this.getClass()
                        .getAnnotation(Page.class)
                        .url()
                        .replace("{0}", reqID)
                )
        );
        return this;
    }

    @Step("Проверить хедер страницы заявки")
    public RequestEditPage checkBreadCrumbs(String actionType) {
        $x("//div[@class='module-part']//img[contains(@src,'HRPAC_COORDINATION_REQUESTS')]").shouldBe(visible);
        $x(".//div[@class='bread-crumbs']")
                .shouldHave(partialText("Заявки"))
                .shouldHave(partialText(actionType));
        return this;
    }

    @Step("Проверить видимость кнопок")
    public RequestEditPage checkButtonVisible() {
        RegularButton.byText("Отменить").checkVisible(true);
        RegularButton.byText("Очистить заполненные поля").checkVisible(true);
        RegularButton.byText("Далее").checkVisible(true);
        return this;
    }

    @Step("Нажать кнопку {buttonName}")
    @Override
    public RequestEditPage clickButton(String buttonName) {
        RegularButton.byText(buttonName).getSelf().scrollIntoView(false).click();
        return this;
    }

    @Step("Проверить видимость поля {field.name}")
    public RequestEditPage checkFieldVisible(VacancyEditPage.VacancyFormField field) {
        switch (field.getType()) {
            case INPUT -> new InputField(field.getName()).getSelf().shouldBe(visible);
            case DROPDOWN_SINGLE -> new DropDownListField(field.getName()).getSelf().shouldBe(visible);
            case DROPDOWN_MULTI ->
                    new DropDownListField(field.getName(), Field.FieldType.DROPDOWN_MULTI).getSelf().shouldBe(visible);
            case DROPDOWN_WITHOUT_INPUT ->
                    new DropDownListField(field.getName(), Field.FieldType.DROPDOWN_WITHOUT_INPUT).getSelf().shouldBe(visible);
            case TEXT_AREA -> new TextAreaField(field.getName()).getSelf().shouldBe(visible);
            default -> throw new IllegalArgumentException("Unexpected value: " + field.getType());
        }
        return this;
    }

    @Step("Проверить видимость полей")
    public RequestEditPage checkALLFieldVisible() {
        Arrays.stream(VacancyEditPage.VacancyFormField.values()).forEach(this::checkFieldVisible);
        return this;
    }

    @Step("Проверить, выделение обязательных полей: \"Наименование\", \"Причина открытия вакансии\", \"Должностные Требования\"")
    public RequestEditPage checkHighlightingRequiredFields() {

        getField(TITLE).shouldHave(Condition.cssValue("background-color", "rgba(255, 225, 222, 1)"));
        getField(REASON).shouldHave(Condition.cssValue("background-color", "rgba(255, 225, 222, 1)"));
        getField(DEMANDS).shouldHave(Condition.cssValue("background-color", "rgba(255, 225, 222, 1)"));
        return this;
    }

    @Step("Проверить выделения обязательного поля: \"Стартовое число позиций\"")
    @Override
    public RequestEditPage checkHighlightingStartingNumberField(String confirmButtonName) {
        getField(COUNT_START).sendKeys(Keys.chord(Keys.CONTROL, "a", Keys.DELETE), "");
        clickButton(confirmButtonName);
        getField(COUNT_START).shouldHave(Condition.cssValue("background-color", "rgba(255, 225, 222, 1)"));
        return this;
    }

    @Step("Проверить валидацию полей при отрицательной разницы полей")
    @Override
    public VacancyEditPage checkNegativeDifferenceFields(VacancyFormField fieldMin, VacancyFormField fieldMax) {
        SelenideElement salaryFrom = getField(fieldMin);
        SelenideElement salaryTo = getField(fieldMax);
        salaryFrom.click();
        salaryFrom.sendKeys("100");
        salaryTo.click();
        actions().sendKeys(salaryTo, "1").pause(100).sendKeys(Keys.ENTER).perform();
        salaryFrom.shouldHave(Condition.cssValue("background-color", "rgba(255, 255, 255, 1)"))
                .$x("./following::div[@class='el-form-item__error'][1]")
                .as("Оклад, от")
                .shouldHave(Condition.exactText("Введен неверный числовой диапазон"));
        salaryTo.shouldHave(Condition.cssValue("background-color", "rgba(255, 255, 255, 1)"))
                .$x("./following::div[@class='el-form-item__error'][1]")
                .as("Оклад, до")
                .shouldHave(Condition.exactText("Введен неверный числовой диапазон"));
        return this;
    }

    @Step("Нажать на кнопку \"Далее\"")
    @Override
    public CoordinationPlanViewPage clickFurther() {
        sleep(500);
        RegularButton.byText("Далее").getSelf().click();
        $x("//h4[text()='План согласования']").shouldBe(visible, Duration.ofSeconds(30));
        return page(CoordinationPlanViewPage.class);
    }
}
