package ru.t1.consulting.talentforce.pages.users;


import com.codeborne.selenide.SelenideElement;
import io.qameta.allure.Step;
import lombok.Getter;
import org.openqa.selenium.By;
import ru.t1.consulting.talentforce.db.model.UserModel;
import ru.t1.consulting.talentforce.pages.BasePage;
import ru.t1.consulting.talentforce.pages.components.regular.RegularButton;
import ru.t1.consulting.talentforce.pages.elements.Alert;
import ru.t1.consulting.talentforce.pages.elements.fields.DropDownListField;
import ru.t1.consulting.talentforce.pages.elements.fields.InputField;
import ru.t1.consulting.talentforce.pages.elements.fields.TextAreaField;
import ru.t1.consulting.talentforce.pages.elements.modalwindows.ModalWindow;
import ru.t1.consulting.talentforce.utils.annotation.Page;
import ru.t1.consulting.talentforce.utils.annotation.Title;

import java.io.File;
import java.time.Duration;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static com.codeborne.selenide.Condition.*;
import static com.codeborne.selenide.Selenide.*;
import static io.qameta.allure.Allure.step;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;


/**
 * Класс для работы со страницей карточки Кандидата
 */

@Getter
@Page(url = "users/{0}/edit")
@Title(name = "Редактирование пользователя")
public class UsersEditPage extends BasePage {

    SelenideElement mainInfo = $x("//div[@class='user-page__main']");

    @Step("Проверить заголовок страницы")
    public <T> T checkHeader(String value, Class<T> pageClass) {
        $x(".//div[@class='header']//div[@class='bread-crumbs']")
                .shouldHave(text(value), Duration.ofSeconds(10));
        $x(".//div[@class='header']//img[contains(@src,'user-icon')]")
                .shouldBe(visible);
        return page(pageClass);
    }

    @Step("Проверить навигационную цепочку")
    public <T> T checkBreadCrumbs(Class<T> pageClass, String... breadCrumb) {
        $x("//div[@class='module-part']//img[contains(@src,'Users')]").shouldBe(visible);
        Arrays.stream(breadCrumb).toList().forEach(
                s -> $x("//*[@class='bread-crumbs']").shouldHave(text(s))
        );
        return page(pageClass);
    }

    @Step("Кликнуть по кнопке \"{button}\"")
    public void clickButton(String button) {
        RegularButton.byText(button).click();
    }

    @Step("Кликнуть по кнопке \"{button}\"")
    public <T> T clickButton(String button, Class<T> nameClass) {
        RegularButton.byText(button).click();
        return page(nameClass);
    }

    @Step("Перейти в раздел \"{section.name}\"")
    public <T> T goToSection(Sections section, Class<T> nameClass) {
        $x("//p[normalize-space(text())='" + section.getName() + "']").click();
        return page(nameClass);
    }

    @Step("Проверить отображение разделов")
    public UsersEditPage checkSections() {
        List<String> sections = new ArrayList<>();
        Arrays.stream(Sections.values()).toList().forEach(
                section -> sections.add(section.getName())
        );
        assertEquals(sections, $$x(".//div[@class='users-edit__row']//p[@class='flex-row__title']")
                .texts());
        return this;
    }

    @Step("Кликнуть \"Вернуться в профиль\"")
    public UsersViewPage backToProfile() {
        RegularButton.byText("Вернуться в профиль").click();
        return page(UsersViewPage.class);
    }

    @Step("Кликнуть \"Сохранить\"")
    public UsersEditPage clickSave() {
        RegularButton.byText("Сохранить").click();
        return this;
    }

    @Step("Заполнение поле \"{field}\"")
    public <T> T inputText(String field, String value, Class<T> pageClass) {
        new InputField(field).clearAndInput(value);
        return page(pageClass);
    }

    @Step("Проверить тост c текстом {alertText}")
    public void checkErrorAlert(String alertText) {
        checkAlert(alertText, false);
    }

    @Step("Проверить тост c текстом {alertText}")
    public UsersEditPage checkAlert(String alertText, Boolean isSuccess) {
        new Alert()
                .checkVisible()
                .checkStatus(isSuccess)
                .checkText(alertText);
        return this;
    }

    @Getter
    public enum Sections {
        GENERAL("Основные настройки", "В разделе можно изменить ФИО, контактные данные, должность и другие настройки"),
        EMAIL("Настройка почты", "Настройка входящих и исходящих почтовых сообщений"),
        COMMUNICATIONS("Коммуникации", "Подключение мессенджеров для переписки с кандидатами внутри вкладки Мессенджеры"),
        CALENDARS("Подключение календарей", "Подключение календарей для создания встреч из системы Talentforce"),
        AUTO_RESPONSES("Автоответы для работных сайтов", "Настройка автоответов по откликам на опубликованные вакансии"),
        ADDITIONAL("Дополнительно", "Дополнительные пользовательские настройки");

        private final String name;
        private final String description;

        Sections(String name, String description) {
            this.name = name;
            this.description = description;
        }
    }

    @Page(url = "users/edit/general")
    @Title(name = "Основная информация")
    public static class CreatingPage extends UsersEditPage {

    }

    @Page(url = "users/{0}/edit/general")
    @Title(name = "Основная информация")
    public static class GeneralSettings extends UsersEditPage {
        SelenideElement photoUploadBlock = $x("//div[@class='photo-upload']");
        List<String> fields = List.of("Фамилия", "Имя", "Отчество", "Логин", "Тип пользователя", "Должность",
                "Основная роль пользователя", "Телефон", "Почта");

        public GeneralSettings checkURL(UserModel user) {
            sleep(500);
            assertTrue(webdriver().driver().url()
                    .contains(this.getClass()
                            .getAnnotation(Page.class)
                            .url()
                            .replace("{0}", user.getId())
                    )
            );
            return this;
        }

        public GeneralSettings uploadPhoto() {
            File file = new File("src/test/resources/file/MichaelScott.png");
            photoUploadBlock.$x(".//input[@name='photo_file']").sendKeys(file.getAbsolutePath());
            return this;
        }

        @Step("Проверить заголовок страницы создания")
        public GeneralSettings checkHeaderCreatePage() {
            checkBreadCrumbs(GeneralSettings.class, "Пользователи", "Создание", "Основные настройки");
            return this;
        }

        @Step("Проверить отображение полей")
        public GeneralSettings checkFieldsDisplaying() {
            fields.forEach(field -> new InputField(field).getSelf().shouldBe(visible));
            new InputField("Статус пользователя").getSelf().shouldHave(not(visible));
            return this;
        }

        @Step("Заполнение поле \"{field}\"")
        public GeneralSettings inputText(String field, String value) {
            new InputField(field).clearAndInput(value);
            return this;
        }

        @Step("Выбор значения {option} у выпадающего списка {dropDown}")
        public GeneralSettings chooseOption(String dropDown, String option) {
            new DropDownListField(dropDown).selectWithInput(option);
            return this;
        }

        @Step("Проверить ошибку поля \"{field}\"")
        public GeneralSettings checkErrorField(String field, String errorText) {
            new InputField("Фамилия").getSelf().click();
            new InputField(field).getSelf().shouldHave(cssValue("border-color", "rgb(252, 49, 30)"));
            new InputField(field).getSelf().$x(".//following::div[@class='el-form-item__error']")
                    .shouldHave(text(errorText));
            return this;
        }
    }

    @Page(url = "users/{0}/edit/mail")
    @Title(name = "Настройка почты")
    public static class Mail extends UsersEditPage {


        @Step("Заполнение поля  \"{name}\"")
        public Mail inputText(String name, String value) {
            new InputField(name).clearAndInput(value);
            return this;
        }

        @Step("Выбрать значение {option} из выпадающего списка поля - {name}")
        public Mail selectValue(String name, String option) {
            new DropDownListField(name).select(option);
            return this;
        }

        @Step("Установить чекбокс \"{name.checkboxName}\"; Состояние: true")
        public Mail setCheckbox(EmailCheckbox name) {
            if ($(By.name(name.checkboxName)).getDomProperty("checked").equals("false"))
                $(By.name(name.checkboxName)).preceding(0).click();
            return this;
        }

        public void clickTestSettings(boolean expectedSuccess) {
            step("Проверить, что входящая почта настроена " + (expectedSuccess ? "успешно" : "не корректно"), () -> {
                clickButton("Тест настроек");
                if (expectedSuccess)
                    checkAlert("Проверка настроек успешна", true);
                else checkErrorAlert("[E_WARNING] " +
                        "Authentication failed for user \"talent.force@yandex.ru\": imap_open(): Couldn't open stream");
            });
        }

        @Step("Проверить, что исходящая почта настроена, ожидается {expectedSuccess}")
        public void clickSendingTestEmail(boolean expectedSuccess) {
            clickButton("Отправка тестового письма");
            ModalWindow testEmail = new ModalWindow("Отправить тестовое письмо").checkVisible(true)
                    .inputText("Адрес E-mail", "talent.force@nota.tech")
                    .clickButton("Отправить");
            if (expectedSuccess)
                checkAlert("Проверка настроек успешна", true);
            else
                checkAlert("Произошла ошибка, проверьте параметры и попробуйте снова", false);
            testEmail.checkVisible(false);

        }

        @Getter
        public enum EmailCheckbox {
            SAVE_SENT("Сохранять отправленные", "inbound_email_save_sent"),
            USE_SMTP("Использовать SMTP", "outbound_email_mail_smtpauth_req");

            private final String name;
            private final String checkboxName;

            EmailCheckbox(String name, String checkboxName) {
                this.name = name;
                this.checkboxName = checkboxName;
            }
        }
    }

    @Page(url = "users/{0}/edit/calendar")
    @Title(name = "Календари")
    public static class Calendars extends UsersEditPage {
    }

    @Page(url = "users/{0}/edit/response")
    @Title(name = "Автоответы для HH.ru")
    public static class AutoResponses extends UsersEditPage {
        @Step("Заполнить поле \"{field}\" значением")
        public AutoResponses inputText(String field, String value) {
            new TextAreaField(field).inputText(value);
            return this;
        }
    }

    @Page(url = "users/{0}/edit/additionally")
    @Title(name = "Дополнительно")
    public static class Additional extends UsersEditPage {

        @Step("Проверить предзаполненность полей")
        public Additional checkPrefillingField() {
            new InputField("Символ разделителя при экспорте данных").checkCurrentValue(",");
            new DropDownListField("Кодировка импорта/экспорта").checkCurrentValue("UTF-8");
            new DropDownListField("Формат даты").checkCurrentValue("23.12.2010");
            new DropDownListField("Формат времени").checkCurrentValue("23:00");
            new DropDownListField("Часовой пояс").checkCurrentValue("Европа/Москва");
            $x("//span[normalize-space(text())='Отображать полные имена пользователей']//preceding-sibling::span")
                    .shouldHave(attributeMatching("class", ".*is-checked"));
            return this;
        }


        @Step("Проверить {field} пользователя, ожидается - \"{value}\"")
        public void checkField(String field, String value) {
            new InputField(field).getSelf().shouldHave(attribute("value", value));
        }
    }
}
