package ru.t1.consulting.talentforce.pages.vacancies;

import com.codeborne.selenide.SelenideElement;
import io.qameta.allure.Step;
import ru.t1.consulting.talentforce.pages.BasePage;
import ru.t1.consulting.talentforce.utils.annotation.Page;
import ru.t1.consulting.talentforce.utils.annotation.Title;

import static com.codeborne.selenide.Condition.text;
import static com.codeborne.selenide.Selenide.$x;

@Title(name = "Массовое редактирование")
@Page(url = "vacancies/mass_edit")
public class VacancyMassEditPage extends BasePage {

    SelenideElement massAction = $x("//div[normalize-space()='Действия']/ancestor::button");
    SelenideElement header = $x("//div[@class='header']");

    @Step("Проверка заголовка страницы")
    public VacancyMassEditPage checkHeader() {
        header.$x(".//div[@class='bread-crumbs']")
                .shouldHave(text("Вакансии")).shouldHave(text("Массовое редактирование"));
        header.$x(".//img[contains(@src,'Duitcase')]")
                .shouldBe(visible);
        return this;
    }
}
