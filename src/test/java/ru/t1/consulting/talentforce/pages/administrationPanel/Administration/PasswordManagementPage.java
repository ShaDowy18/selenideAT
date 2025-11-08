package ru.t1.consulting.talentforce.pages.administrationPanel.Administration;

import com.codeborne.selenide.SelenideElement;
import io.qameta.allure.Step;
import ru.t1.consulting.talentforce.pages.administrationPanel.PanelAdministrationPage;
import ru.t1.consulting.talentforce.utils.annotation.BackPage;
import ru.t1.consulting.talentforce.utils.annotation.Page;

import static com.codeborne.selenide.Selenide.$x;

@BackPage
@Page(url = "/index.php?module=Administration&action=PasswordManager")
public class PasswordManagementPage extends PanelAdministrationPage {

    SelenideElement LDAPCheckbox = $x("//input[@id='system_ldap_enabled']");

    @Step("Установка чекбокса в положение {expectedValue}")
    public PasswordManagementPage setLDAPAuth(Boolean expectedValue) {
        boolean currentValue = Boolean.parseBoolean(LDAPCheckbox.getDomProperty("checked"));
        if (currentValue != expectedValue) {
            LDAPCheckbox.click();
        }
        return this;
    }
}