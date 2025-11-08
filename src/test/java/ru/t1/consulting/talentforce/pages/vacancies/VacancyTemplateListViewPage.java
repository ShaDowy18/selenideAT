package ru.t1.consulting.talentforce.pages.vacancies;

import com.codeborne.selenide.SelenideElement;
import io.qameta.allure.Step;
import org.openqa.selenium.By;
import ru.t1.consulting.talentforce.pages.BasePage;
import ru.t1.consulting.talentforce.pages.components.regular.RegularButton;
import ru.t1.consulting.talentforce.pages.elements.table.OldTable;
import ru.t1.consulting.talentforce.utils.annotation.Page;
import ru.t1.consulting.talentforce.utils.annotation.Title;

import static com.codeborne.selenide.Selenide.$;

/**
 * Класс для работы с Созданием и Редактированием "Шаблона вакансии"
 */

@Title(name = "Редактирование шаблона вакансии")
@Page(url = "/index.php?module=HRPAC_VACANCY_TEMPLATE&action=ListView")
public class VacancyTemplateListViewPage extends BasePage {

    SelenideElement nameTemplateLocator = $(By.xpath("//input[@name=\"name\"]"));

    public OldTable getTable() {
        getFrame();
        return new OldTable();
    }

    @Step("Клик по кнопке \"{buttonName}\"")
    public VacancyTemplateListViewPage clickButton(final String buttonName) {
        RegularButton.byText(buttonName).click();
        return this;
    }

    @Step("Ввести Наименование шаблона вакансии по названию вакансии {nameVacancy}")
    public VacancyTemplateListViewPage inputNameTemplate(String name) {
        nameTemplateLocator.clear();
        editText(nameTemplateLocator, name);
        return this;
    }
}
