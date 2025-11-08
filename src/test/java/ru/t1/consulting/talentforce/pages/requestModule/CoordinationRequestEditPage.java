package ru.t1.consulting.talentforce.pages.requestModule;

import com.codeborne.selenide.Condition;
import com.codeborne.selenide.Selenide;
import com.codeborne.selenide.SelenideElement;
import io.qameta.allure.Step;
import lombok.Getter;
import org.openqa.selenium.Keys;
import ru.t1.consulting.talentforce.pages.components.regular.RegularButton;
import ru.t1.consulting.talentforce.pages.vacancies.VacancyEditPage;
import ru.t1.consulting.talentforce.utils.annotation.Page;
import ru.t1.consulting.talentforce.utils.annotation.ProxyPage;
import ru.t1.consulting.talentforce.utils.annotation.Title;

import java.time.Duration;
import java.util.Arrays;

import static com.codeborne.selenide.Condition.*;
import static com.codeborne.selenide.Selenide.$x;
import static com.codeborne.selenide.Selenide.actions;
import static io.qameta.allure.Allure.step;
import static ru.t1.consulting.talentforce.pages.vacancies.VacancyEditPage.VacancyFormField.*;


/**
 * Класс для работы со страницей редактирования заявки
 */


@ProxyPage
@Title(name = "Редактирование заявки")
@Page(url = "/index.php?module=HRPAC_COORDINATION_REQUESTS&action=EditView&record={0}")
public class CoordinationRequestEditPage extends VacancyEditPage {

    @Step("Нажать кнопку {buttonName}")
    public CoordinationRequestEditPage clickButton(String buttonName) {
        RegularButton.byText(buttonName).getSelf().scrollIntoView(false).click();
        return this;
    }

    @Step("Проверить наименование формы редактирования заявки")
    public CoordinationRequestEditPage checkRequestFormName(String name) {
        $x("//h3[contains(@class,'module-title')]").shouldHave(text(name));
        return this;
    }

    @Step("Проверка перехода в форму редактирования заявки")
    public void checkOpeningRequestEditViewForm() {
        $x("//span[text() = 'Создание заявки']").shouldHave(Condition.visible);
        $x("//p[text() = ' Очистить заполненные поля ']").shouldHave(Condition.enabled);
    }

    @Step("Проверить что поле {field} - недоступно для редактирования")
    public CoordinationRequestEditPage checkFieldDisable(VacancyEditPage.VacancyFormField vacancyFormField) {
        getField(vacancyFormField).shouldHave(attribute("placeholder", "Не доступно для редактирования")).shouldBe(disabled);
        return this;
    }

    public CoordinationRequestEditPage fillSomeValueField(VacancyFormSomeValueField vacancyFormField, String... values) {
        step("Заполнить поле " + vacancyFormField.fieldName + " значением " + Arrays.toString(values), () -> {
            SelenideElement field = $x("//*[normalize-space(text())='" + vacancyFormField.fieldName + "']//following::input[@class='el-select__input is-big'][1]");
            field.scrollIntoView("{block: \"center\"}").click();
            Arrays.stream(values).forEach(option -> {
                field.sendKeys(option);
                Selenide.sleep(1000);
                field.sendKeys(Keys.BACK_SPACE);
                $x("//div[@x-placement]//li[normalize-space(.)='" + option.trim() + "']").shouldBe(clickable, Duration.ofSeconds(30)).click();
            });
            actions().moveToElement(field).click().perform();
        });
        return this;
    }

    //Форма заявки на вакансию
    @Step("Проверить, выделение обязательных полей: \"Наименование\", \"Причина открытия вакансии\", \"Должностные Требования\"")
    public CoordinationRequestEditPage checkHighlightingRequiredFields() {
        getField(TITLE).shouldHave(Condition.cssValue("border", "1px solid rgb(204, 14, 14)"));
        getField(REASON).shouldHave(Condition.cssValue("border", "1px solid rgb(204, 14, 14)"));
        getField(DEMANDS).shouldHave(Condition.cssValue("border", "1px solid rgb(204, 14, 14)"));
        return this;
    }

    @Step("Проверить выделения обязательного поля: \"Стартовое число позиций\"")
    public CoordinationRequestEditPage checkHighlightingStartingNumberField(String confirmButtonName) {
        getField(COUNT_START).sendKeys(Keys.chord(Keys.CONTROL, "a", Keys.DELETE), "");
        clickButton(confirmButtonName);
        getField(COUNT_START).shouldHave(Condition.cssValue("border", "1px solid rgb(204, 14, 14)"));
        return this;
    }

    @Step("Проверить валидацию полей при отрицательной разницы полей")
    public VacancyEditPage checkNegativeDifferenceFields(VacancyFormField fieldMin, VacancyFormField fieldMax) {
        SelenideElement salaryFrom = getField(fieldMin);
        SelenideElement salaryTo = getField(fieldMax);
        salaryFrom.click();
        salaryFrom.sendKeys("100");
        salaryTo.click();
        actions().sendKeys(salaryTo, "1").pause(100).sendKeys(Keys.ENTER).perform();
        salaryFrom.shouldHave(Condition.cssValue("border", "1px solid rgb(204, 14, 14)"))
                .$x("./following::div[@class='el-form-item__error'][1]")
                .as("Оклад, от")
                .shouldHave(Condition.exactText("Введен неверный числовой диапазон"));
        salaryTo.shouldHave(Condition.cssValue("border", "1px solid rgb(204, 14, 14)"))
                .$x("./following::div[@class='el-form-item__error'][1]")
                .as("Оклад, до")
                .shouldHave(Condition.exactText("Введен неверный числовой диапазон"));
        return this;
    }

    @Getter
    public enum VacancyFormSomeValueField {
        GRADE("Грейд"),
        SKILL("Ключевые навыки"),
        SKILL_DIS("Желательные навыки"),
        TECHNICAL_EXP_NAME("Технические эксперты"),
        MANAGER_ADD_NAME("Дополнительные менеджеры"),
        HR_BP("HR BP"),
        WATCHER_NAME("Наблюдатели"),
        RECRUITER_ADD_NAME("Дополнительные рекрутеры");

        private final String fieldName;

        VacancyFormSomeValueField(String fieldName) {
            this.fieldName = fieldName;
        }
    }


}
