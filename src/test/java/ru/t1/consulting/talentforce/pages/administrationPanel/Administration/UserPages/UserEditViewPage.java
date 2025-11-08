package ru.t1.consulting.talentforce.pages.administrationPanel.Administration.UserPages;

import com.codeborne.selenide.Condition;
import com.codeborne.selenide.Selenide;
import com.codeborne.selenide.SelenideElement;
import io.qameta.allure.Step;
import org.openqa.selenium.By;
import ru.t1.consulting.talentforce.pages.administrationPanel.PanelAdministrationPage;
import ru.t1.consulting.talentforce.pages.elements.fields.InputField;
import ru.t1.consulting.talentforce.utils.annotation.Page;
import ru.t1.consulting.talentforce.utils.annotation.ProxyPage;
import ru.t1.consulting.talentforce.utils.annotation.Title;

import static com.codeborne.selenide.Selenide.*;
import static io.qameta.allure.Allure.step;
import static org.assertj.core.api.Assertions.assertThat;

/**
 * Класс для работы со страницей редактирования/создания пользователя
 *
 * @Deprecated use {@link ru.t1.consulting.talentforce.pages.users.UsersEditPage}
 */

@ProxyPage
@Title(name = "Создание/редактирование пользователя")
@Page(url = "/index.php?module=Users&action=EditView&record={0}")
public class UserEditViewPage extends PanelAdministrationPage {

    SelenideElement emailField = $(By.id("Users0emailAddress0")); // Поле ввода "Email"
    SelenideElement fieldUserType = $x("//select[@name='UserType']"); //Поле выбора "Тип пользователя"

    //------------------------------------------------------------------------------------------------------------------
    @Step("Перейти на вкладку \"{tabName}\"")
    public UserEditViewPage goToTab(String tabName) {
        getFrame();
        $x("//div[@id='EditView_tabs']//ul[@class='yui-nav']//em[normalize-space()='" + tabName + "']").click();
        $x("//div[@id='EditView_tabs']//ul[@class='yui-nav']/li[.//em[normalize-space()='" + tabName + "']]")
                .shouldHave(Condition.attribute("class", "selected"));
        return this;
    }

    public <T> T goToTab(Class<T> pageClass) {
        step("Перейти на вкладку \"" + pageClass.getAnnotation(Title.class).name() + "\"", () -> {
            SelenideElement tabElem = $x("//div[@id='EditView_tabs']/ul//a/em[text()='" + pageClass.getAnnotation(Title.class).name() + "']")
                    .shouldBe(clickable);
            tabElem.scrollIntoView(false)
                    .click();
            tabElem.shouldHave(Condition.attribute("title", "active"));
        });
        return page(pageClass);
    }

    @Step("Клик по кнопке \"Сохранить\"")
    public UserEditViewPage clickSave() {
        $(By.id("SAVE_FOOTER")).shouldBe(Condition.enabled).hover().click();
        return this;
    }

    @Step("Клик по кнопке \"{nameButton}\"")
    public UserEditViewPage clickButton(String nameButton) {
        $x("(//input[@type='button' and @value='" + nameButton + "'])[1] ").click();
        return this;
    }

    /**
     * Профиль пользователя
     */

    @Step("Заполнение поле \"Фамилия\"")
    public UserEditViewPage inputLastName(String lastName) {
        new InputField($(By.name("last_name"))).clearAndInput(lastName);
        return this;
    }

    @Step("Заполнение поле \"Имя\"")
    public UserEditViewPage inputFirstName(String firstName) {
        new InputField($(By.name("first_name"))).clearAndInput(firstName);
        return this;
    }

    @Step("Заполнение поле \"Должность\"")
    public UserEditViewPage inputPositionTitle(String position) {
        new InputField($(By.name("title"))).clearAndInput(position);
        return this;
    }

    @Step("Заполнение поле \"Логин\"")
    public UserEditViewPage inputUserName(String userName) {
        new InputField($(By.name("user_name"))).clearAndInput(userName);
        return this;
    }

    @Step("Заполнение поля \"E-mai\"")
    public UserEditViewPage inputEmail(String email) {
        new InputField(emailField).clearAndInput(email);
        return this;
    }

    @Step("Выбор значения \"Тип пользователя\"")
    public UserEditViewPage chooseUserType(final String userType) {
        // Локатор списка типов пользователя
        String listUserType = "//select[@name='UserType']/option[text()='%s']";
        SelenideElement option = $(By.xpath(String.format(listUserType, userType)));
        fieldUserType.click();
        option.click();
        return this;
    }

    @Step("Заполнение поля \"Новый пароль\"")
    public UserEditViewPage inputNewPassword(final String pass) {
        new InputField($(By.name("new_password"))).clearAndInput(pass);
        return this;
    }

    @Step("Заполнение поля \"Подтверждение пароля\"")
    public UserEditViewPage inputConfirmPassword(final String pass) {
        new InputField($(By.name("confirm_new_password"))).clearAndInput(pass);
        return this;
    }

    /**
     * Настройка E-mail
     */

    @Step("Заполнение поля  \"{name.fieldName}\"")
    public UserEditViewPage fillField(EmailField name, String value) {
        new InputField($(By.id(name.fieldId))).clearAndInput(value);
        return this;
    }

    @Step("Заполнение поля  \"{name.fieldName}\"")
    public UserEditViewPage setYandex() {
        $x("//input[@title='Yandex']").click();
        return this;
    }

    @Step("Проверка значения поля \"{name.fieldName}\"; Ожидается: {value}")
    public UserEditViewPage checkField(EmailField name, String value) {
        $(By.id(name.fieldId)).shouldHave(Condition.value(value));
        return this;
    }

    @Step("Выбрать папку для входящих сообщений")
    public UserEditViewPage selectEmailMailbox(EmailField name, String value) {
        $x("//*[./*[@id='" + name.fieldId + "']]/input[@type='button']").click();
        $(By.id("selectFoldersDiv_c")).shouldBe(Condition.visible);
        $x("//option[@value='" + value + "']").click();
        $x("//input[@value='Готово']").click();
        $(By.id("selectFoldersDiv_c")).shouldNotBe(Condition.visible);
        return this;
    }


    @Step("Выбрать значение из выпадающего списка поля - {name.selectName}")
    public UserEditViewPage selectValue(EmailDropDownList name, String option) {
        $(By.id(name.selectId)).selectOption(option);
        return this;
    }

    @Step("Проверка значения поля \"{name.fieldName}\"; Ожидается: {value}")
    public UserEditViewPage checkSelectValue(EmailDropDownList name, String value) {
        $(By.id(name.selectId)).$x("./option[@label='" + value + "']").shouldHave(Condition.attribute("selected", "true"));
        return this;
    }

    @Step("Установить чекбокс \"{name.checkboxName}\"; Состояние: true")
    public UserEditViewPage setCheckbox(EmailCheckbox name) {
        if ($(By.id(name.checkboxId)).getDomProperty("checked").equals("false"))
            $(By.id(name.checkboxId)).click();
        return this;
    }

    @Step("Проверка чек-бокса \"{name.checkboxName}\"; Ожидается: true")
    public UserEditViewPage checkCheckbox(EmailCheckbox name) {
        $(By.id(name.checkboxId)).shouldHave(Condition.attribute("checked"));
        return this;
    }

    public void clickTestSettings(boolean expectedSuccess) {
        step("Проверить, что входящая почта настроена " + (expectedSuccess ? "успешно" : "не корректно"), () -> {
            clickButton("Тест Настроек");
            if (expectedSuccess)
                assertThat(Selenide.switchTo().alert().getText()).isEqualTo("Подключено!");
            else assertThat(Selenide.switchTo().alert().getText()).contains("Ошибка подключения! [E_WARNING] " +
                    "Authentication failed for user \"talent.force@nota.tech\": imap_open(): Couldn't open stream");
            Selenide.switchTo().alert().accept();
        });
    }

    public void clickSendingTestEmail(boolean expectedSuccess) {
        step("Проверить, что исходящая почта настроена " + (expectedSuccess ? "успешно" : "не корректно"), () -> {
            clickButton("Отправка тестового письма");
            $(By.id("testOutboundDialogA_c")).shouldBe(Condition.visible);
            editText($(By.id("outboundtest_to_address")), "talent.force@yandex.ru");
            $x("//*[@id='testOutboundDialogA_c']//input[contains(@value,'Отправить')]").click();
            $(By.id("sugarMsgWindow_c")).shouldBe(Condition.visible);
            $x("//*[@id='sugarMsgWindow_c']//div[@class='bd']")
                    .shouldHave(Condition.text(expectedSuccess ? "Письмо было отправлено на указанный адрес " +
                            "с использованием настроек сервера исходящей почты. Убедитесь, что письмо было получено."
                            : "Произошла ошибка электронной почты:SMTP Error: Could not authenticate."));
            $x("//*[@id='sugarMsgWindow_c']//button[text()='Готово']").click();
            $(By.id("sugarMsgWindow_c")).shouldNotBe(Condition.visible);
        });
    }

    public enum EmailCheckbox {
        SAVE_SENT("Сохранять Отправленные", "inbound_email_save_sent"),
        USE_SMTP("Использовать SMTP", "outbound_email_mail_smtpauth_req");

        final String checkboxName;
        final String checkboxId;

        EmailCheckbox(String checkboxName, String checkboxId) {
            this.checkboxName = checkboxName;
            this.checkboxId = checkboxId;
        }
    }

    public enum EmailDropDownList {
        INBOUND_SSL("SSL", "inbound_email_ssl_enabled"),
        OUTBOUND_SSL("Включить SSL/TLS", "outbound_email_mail_smtpssl");

        final String selectName;
        final String selectId;

        EmailDropDownList(String selectName, String selectId) {
            this.selectName = selectName;
            this.selectId = selectId;
        }
    }

    public enum EmailField {
        LOGIN("Логин", "inbound_email_email_user"),
        SERVER_URL("Сервер входящей почты", "inbound_email_server_url"),
        PORT("Порт", "inbound_email_port"),
        EMAIL_PASSWORD("Пароль", "inbound_email_email_password"),
        MAILBOX_INBOUND("Проверяемые папки(входящие)", "inbound_email_mailbox"),
        MAILBOX_OUTBOUND("Проверяемые папки(исходящие)", "inbound_email_mailbox_outbound"),
        OUTBOUND_EMAIL_LOGIN("Учётная запись для исходящей почты", "outbound_email_name"),
        OUTBOUND_EMAIL_NAME("Имя отправителя", "outbound_email_smtp_from_name"),
        SMTP_SERVER("SMTP-сервер", "outbound_email_mail_smtpserver"),
        SMTP_USER("SMTP пользователь", "outbound_email_mail_smtpuser"),
        SMTP_PASS("SMTP пароль", "outbound_email_mail_smtppass"),
        SMTP_FROM_ADDRESS("Адрес отправителя", "outbound_email_smtp_from_addr"),
        SMTP_PORT("SMTP-порт", "outbound_email_mail_smtpport");

        final String fieldName;
        final String fieldId;

        EmailField(String fieldName, String fieldId) {
            this.fieldName = fieldName;
            this.fieldId = fieldId;
        }
    }


}
