package ru.t1.consulting.talentforce.pages.administrationPanel.Administration;

import com.codeborne.selenide.Condition;
import com.codeborne.selenide.Selenide;
import com.codeborne.selenide.SelenideElement;
import io.qameta.allure.Step;
import org.openqa.selenium.By;
import ru.t1.consulting.talentforce.pages.administrationPanel.PanelAdministrationPage;
import ru.t1.consulting.talentforce.utils.annotation.BackPage;
import ru.t1.consulting.talentforce.utils.annotation.Page;
import ru.t1.consulting.talentforce.utils.annotation.Title;

import java.util.Objects;

import static com.codeborne.selenide.Selenide.$;
import static com.codeborne.selenide.Selenide.$x;

/**
 * Класс для работы со страницей "Настройка конфигурации"
 */

@Title(name = "Настройка конфигурации")
@BackPage
@Page(url = "/index.php?module=Configurator&action=EditView")
public class ConfigurationSettingsPage extends PanelAdministrationPage {

    SelenideElement maxEntries = $x("//input[@name='list_max_entries_per_page']");
    SelenideElement buttonSave = $x("(//input[@name='save'])[1]"); //Кнопка "Сохранить"
    SelenideElement companyNameField = $(By.name("system_company_name"));

    @Step("Получить значение \"Максимальное количество одновременно отображаемых записей в Форме списка:\"")
    public int getMaxEntries() {
        return Integer.parseInt(Objects.requireNonNull(maxEntries.getValue()));
    }

    @Step("Изменить название компании на {name}")
    public ConfigurationSettingsPage editeCompanyName(String name) {
        companyNameField.clear();
        companyNameField.sendKeys(name);
        return this;
    }

    @Step("Клик по кнопке \"Сохранить\"")
    public ConfigurationSettingsPage clickSave() {
        buttonSave.shouldBe(Condition.enabled).hover().click();
        Selenide.sleep(1000);
        return this;
    }


}
