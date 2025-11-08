package ru.t1.consulting.talentforce.pages.users;

import com.codeborne.selenide.Condition;
import com.codeborne.selenide.Selenide;
import com.codeborne.selenide.SelenideElement;
import io.qameta.allure.Step;
import org.assertj.core.api.Fail;
import ru.t1.consulting.talentforce.pages.BasePage;
import ru.t1.consulting.talentforce.pages.components.regular.RegularButton;
import ru.t1.consulting.talentforce.pages.elements.Alert;
import ru.t1.consulting.talentforce.pages.elements.fields.DropDownListField;
import ru.t1.consulting.talentforce.pages.elements.fields.Field;
import ru.t1.consulting.talentforce.pages.elements.fields.InputField;
import ru.t1.consulting.talentforce.pages.elements.fields.TextAreaField;
import ru.t1.consulting.talentforce.utils.annotation.Page;
import ru.t1.consulting.talentforce.utils.annotation.Title;

import java.time.Duration;
import java.util.List;
import java.util.Objects;

import static com.codeborne.selenide.Selenide.$x;
import static io.qameta.allure.Allure.step;
import static ru.t1.consulting.talentforce.pages.elements.fields.Field.FieldType.*;

@Title(name = "Настройка почты")
@Page(url = "/users/{0}/edit/mail")
public class MailSettingsPage extends BasePage {

    public MailSettingsPage inputSelectField(String fieldName, String value) {
        new DropDownListField(fieldName).select(value);
        return this;
    }

    public MailSettingsPage fillField(EmailField field, String... values) {
        switch (field.type) {
            case INPUT -> new InputField(field.fieldName).clearAndInput(List.of(values).get(0));
            case TEXT_AREA -> new TextAreaField(field.fieldName).inputText(List.of(values).get(0));
            case DROPDOWN_SINGLE -> new DropDownListField(field.fieldName).clearAndSelect(List.of(values).get(0));
            case DROPDOWN_WITHOUT_INPUT -> new DropDownListField(field.fieldName).selectWithInput(values);
            default ->
                    Fail.fail("Неизвестный тип элемента " + field.type + " для получения значения поля " + field.fieldName);
        }
        return this;
    }

    @Step("Проставить значение чекбокса \"{checkboxName.title}\" - {expectedActivity}")
    public MailSettingsPage setCheckbox(EmailCheckbox checkboxName, boolean expectedActivity) {
        SelenideElement checkbox = $x("//div[@role='switch' and ./input[@name='" + checkboxName.name + "']]");
        if (expectedActivity) {
            if (!Objects.requireNonNull(checkbox.getAttribute("class")).contains("is-checked"))
                checkbox.scrollIntoView("{block: \"center\"}").click();
        } else {
            if (Objects.requireNonNull(checkbox.getAttribute("class")).contains("is-checked"))
                checkbox.scrollIntoView("{block: \"center\"}").click();
        }
        return this;
    }

    public MailSettingsPage inputField(String fieldName, String value) {
        new InputField(fieldName).clearAndInput(value);
        return this;
    }

    public MailSettingsPage setSMTP() {
        $x("//label[.//span[normalize-space(text())='Использовать SMTP']]")
                .scrollIntoView("{block: \"center\"}").click();
        return this;
    }

    public void clickTestSettings(boolean expectedSuccess) {
        step("Проверить, что входящая почта настроена " + (expectedSuccess ? "успешно" : "не корректно"), () -> {
            RegularButton.byText("Тест настроек");
            if (expectedSuccess)
                new Alert().checkAlert("Проверка настроек успешна", true);
            else new Alert().checkAlert("Authentication failed for user", false);
            Selenide.switchTo().alert().accept();
        });
    }

    public UserEditPage clickSave() {
        RegularButton.byText("Сохранить").click();
        Selenide.sleep(1000); //долгая загрузка, даже лоадер не сразу появляется
        $x("//*[@class='rotating']").shouldNotBe(Condition.visible, Duration.ofSeconds(20));
        return new UserEditPage();
    }

    public enum EmailField {
        PROTOCOL("Протокол", DROPDOWN_SINGLE),
        MAIL_SERVICE("Почтовая служба", DROPDOWN_SINGLE),
        OUTBOUND_SERVER_URL("Сервер исходящей почты", INPUT),
        INBOUND_SERVER_URL("Сервер входящей почты", INPUT),
        USER_NAME("Имя пользователя", INPUT),
        EMAIL("Почта", INPUT),
        EMAIL_PASSWORD("Пароль для приложений", INPUT),
        SSL("Включить SSL/TLS", DROPDOWN_SINGLE),
        OUTBOUND_PORT("Порт исходящей почты", INPUT),
        INBOUND_PORT("Порт входящей почты", INPUT),
        MAILBOX_OUTBOUND("Проверяемые папки(исходящие)", DROPDOWN_MULTI),
        MAILBOX_INBOUND("Проверяемые папки(входящие)", DROPDOWN_MULTI),
        SIGNATURE("", TEXT_AREA);

        final String fieldName;
        final Field.FieldType type;

        EmailField(String fieldName, Field.FieldType type) {
            this.fieldName = fieldName;
            this.type = type;
        }
    }

    public enum EmailCheckbox {
        SAVE_SENT("Сохранять Отправленные"),
        USE_SMTP("Использовать SMTP");

        final String name;

        EmailCheckbox(String name) {
            this.name = name;
        }
    }
}
