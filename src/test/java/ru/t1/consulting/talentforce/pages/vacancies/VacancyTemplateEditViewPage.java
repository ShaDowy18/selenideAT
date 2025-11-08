package ru.t1.consulting.talentforce.pages.vacancies;

import com.codeborne.selenide.SelenideElement;
import io.qameta.allure.Step;
import org.openqa.selenium.By;
import ru.t1.consulting.talentforce.pages.components.regular.RegularButton;
import ru.t1.consulting.talentforce.utils.annotation.Page;
import ru.t1.consulting.talentforce.utils.annotation.Title;

import static com.codeborne.selenide.Condition.cssValue;
import static com.codeborne.selenide.Selenide.$;
import static ru.t1.consulting.talentforce.pages.vacancies.VacancyEditPage.VacancyFormField.TEMPLATE;

/**
 * Класс для работы с Созданием и Редактированием "Шаблона вакансии"
 */

@Title(name = "Редактирование шаблона вакансии")
@Page(url = "/index.php?module=HRPAC_VACANCY_TEMPLATE&action=EditView&record={0}")
public class VacancyTemplateEditViewPage extends VacancyEditPage {


    SelenideElement nameTemplateLocator = $(By.xpath("//input[@name=\"name\"]"));


    @Step("Клик по кнопке \"{buttonName}\"")
    public VacancyTemplateEditViewPage clickButton(final String buttonName) {
        RegularButton.byText(buttonName).click();
        return this;
    }

    @Step("Ввести Наименование шаблона вакансии по названию вакансии {nameVacancy}")
    public VacancyTemplateEditViewPage inputNameTemplate(String name) {
        nameTemplateLocator.clear();
        editText(nameTemplateLocator, name);
        return this;
    }

    @Step("Проверить обязательность заполнения поля \"Шаблон\"")
    public VacancyTemplateEditViewPage checkValidationOfTemplateNameField() {
        getField(TEMPLATE).shouldHave(cssValue("background-color", "rgba(255, 225, 222, 1)"));
        return this;
    }
}
