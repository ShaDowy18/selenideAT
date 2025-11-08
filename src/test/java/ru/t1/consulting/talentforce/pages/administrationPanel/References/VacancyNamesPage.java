package ru.t1.consulting.talentforce.pages.administrationPanel.References;

import com.codeborne.selenide.Condition;
import io.qameta.allure.Step;
import org.openqa.selenium.By;
import ru.t1.consulting.talentforce.pages.administrationPanel.PanelAdministrationPage;
import ru.t1.consulting.talentforce.utils.annotation.BackPage;
import ru.t1.consulting.talentforce.utils.annotation.Page;
import ru.t1.consulting.talentforce.utils.annotation.Title;

import static com.codeborne.selenide.Selenide.$;
import static com.codeborne.selenide.Selenide.$x;

/**
 * Класс для работы со страницей "Наименования вакансий"
 */

@BackPage
@Title(name = "Наименования вакансий")
@Page(url = "/index.php?module=HRPAC_VACANCY_NAMES")
public class VacancyNamesPage extends PanelAdministrationPage {

    @Step("Создать наименование вакансии")
    public void createVacancyName(String vacancyName) {
        $x("//a[normalize-space(text())='Создать' and @class='btn btn-default']").click();
        editText($(By.name("name")), vacancyName);
        clickSave();
    }

    @Step("Проверить наличие значения в справочнике")
    public void checkVacancyName(String vacancyName) {
        $x("//*[@type='name' and .//*[contains(text(),'" + vacancyName + "')]]").shouldBe(Condition.visible);
    }
}
