package ru.t1.consulting.talentforce.pages.administrationPanel.Administration;

import com.codeborne.selenide.Condition;
import com.codeborne.selenide.WebElementCondition;
import io.qameta.allure.Step;
import org.openqa.selenium.By;
import ru.t1.consulting.talentforce.pages.administrationPanel.PanelAdministrationPage;
import ru.t1.consulting.talentforce.pages.elements.fields.InputField;
import ru.t1.consulting.talentforce.utils.annotation.Page;
import ru.t1.consulting.talentforce.utils.annotation.ProxyPage;
import ru.t1.consulting.talentforce.utils.annotation.Title;

import static com.codeborne.selenide.Condition.not;
import static com.codeborne.selenide.Selenide.$;
import static com.codeborne.selenide.Selenide.$x;

/**
 * Работа с разделом "Настройка E-mail"
 */

@ProxyPage
@Title(name = "Настройка E-mail")
@Page(url = "/index.php?module=EmailMan&action=config")
public class SettingUpEmailPage extends PanelAdministrationPage {

    @Step("Заполнить поле - {name.fieldName}")
    public SettingUpEmailPage fillField(EmailField name, String value) {
        new InputField($(By.id(name.fieldId))).clearAndInput(value);
        return this;
    }

    @Step("Проверить, что значение поля {name.fieldName} - {value}")
    public SettingUpEmailPage checkField(EmailField name, String value) {
        $(By.id(name.fieldId)).shouldHave(Condition.value(value));
        return this;
    }

    @Step("Изменить пароль")
    public SettingUpEmailPage changePassword(String pass) {
        $(By.id("mail_smtppass_link")).click();
        fillField(EmailField.SMTP_PASS, pass);
        return this;
    }

    @Step("Выбрать протокол из выпадающего списка поля - Включить SSL/TLS?")
    public SettingUpEmailPage selectProtocol(String option) {
        $(By.id("mail_smtpssl")).selectOption(option);
        return this;
    }

    @Step("Проверить, что значение поля Включить SSL/TLS? - {value}")
    public SettingUpEmailPage checkSelectProtocol(String value) {
        $(By.id("mail_smtpssl")).$x("./option[text()='" + value + "']").shouldHave(Condition.attribute("selected", "true"));
        return this;
    }

    @Step("Установить чекбокс - {name.checkboxName}")
    public SettingUpEmailPage setCheckbox(EmailCheckbox name, boolean expectedPosition) {
        if ($(By.id(name.checkboxId)).getDomProperty("checked").equals("false") || expectedPosition)
            $(By.id(name.checkboxId)).click();
        if (!$(By.id(name.checkboxId)).getDomProperty("checked").equals("false") || !expectedPosition)
            $(By.id(name.checkboxId)).click();
        return this;
    }

    @Step("Проверить, что проставлен чекбокс {name.checkboxName}")
    public SettingUpEmailPage checkCheckbox(EmailCheckbox name, boolean expectedActive) {
        WebElementCondition condition = Condition.attribute("checked");
        $(By.id(name.checkboxId)).shouldHave(expectedActive ? condition : not(condition));
        return this;
    }

    @Step("Тест настроек исходящей почты")
    public void clickSendingTestEmail() {
        $x("//input[@value='Отправка тестового письма']").click();
        $(By.id("testOutboundDialog_c")).shouldBe(Condition.visible);
        $(By.id("outboundtest_from_address")).clear();
        editText($(By.id("outboundtest_from_address")), "talent.force@yandex.ru");
        $x("//*[@id='testOutboundDialog_c']//input[contains(@value,'Отправить')]").click();
        $(By.id("sugarMsgWindow_c")).shouldBe(Condition.visible);
        $x("//*[@id='sugarMsgWindow_c']//div[@class='bd']")
                .shouldHave(Condition.text("Письмо было отправлено на указанный адрес " +
                        "с использованием настроек сервера исходящей почты. Убедитесь, что письмо было получено."));
    }

    public enum EmailField {
        FROM_NAME("Имя отправителя", "notify_fromname"),
        FROM_ADDRESS("E-mail отправителя", "notify_fromaddress"),
        SMTP_SERVER("SMTP-сервер: ", "mail_smtpserver"),
        SMTP_USER("SMTP-пользователь:", "mail_smtpuser"),
        SMTP_PORT("SMTP-порт", "mail_smtpport"),
        SMTP_PASS("SMTP-пароль", "mail_smtppass");

        final String fieldName;
        final String fieldId;

        EmailField(String fieldName, String fieldId) {
            this.fieldName = fieldName;
            this.fieldId = fieldId;
        }
    }

    public enum EmailCheckbox {
        USE_SMTP("Использовать SMTP", "mail_smtpauth_req"),
        SEND_AS_THIS_ACCOUNT("Users may send as this account's", "notify_allow_default_outbound"),
        SEND_AS_THEMSELVES("Users may send as themselves", "mail_allowusersend");

        final String checkboxName;
        final String checkboxId;

        EmailCheckbox(String checkboxName, String checkboxId) {
            this.checkboxName = checkboxName;
            this.checkboxId = checkboxId;
        }
    }

}
