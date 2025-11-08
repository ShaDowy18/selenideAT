package ru.t1.consulting.talentforce.pages.elements.modalwindows.candidates;


import com.codeborne.selenide.CollectionCondition;
import com.codeborne.selenide.Condition;
import com.codeborne.selenide.Selenide;
import com.codeborne.selenide.SelenideElement;
import io.qameta.allure.Step;
import lombok.Getter;
import org.assertj.core.api.SoftAssertions;
import org.openqa.selenium.By;
import org.openqa.selenium.Keys;
import ru.t1.consulting.talentforce.db.model.CandidateModel;
import ru.t1.consulting.talentforce.pages.candidates.CandidateViewPage;
import ru.t1.consulting.talentforce.pages.components.regular.RegularButton;
import ru.t1.consulting.talentforce.pages.elements.Alert;
import ru.t1.consulting.talentforce.pages.elements.fields.DropDownListField;
import ru.t1.consulting.talentforce.pages.elements.fields.Field;
import ru.t1.consulting.talentforce.pages.elements.fields.InputField;
import ru.t1.consulting.talentforce.pages.elements.modalwindows.ModalWindow;

import java.io.File;
import java.util.Objects;

import static com.codeborne.selenide.Condition.cssValue;
import static com.codeborne.selenide.Condition.text;
import static com.codeborne.selenide.Selectors.byText;
import static com.codeborne.selenide.Selenide.$$x;
import static com.codeborne.selenide.Selenide.$x;
import static io.qameta.allure.Allure.step;
import static ru.t1.consulting.talentforce.pages.elements.fields.Field.FieldType.DROPDOWN_SINGLE;


/**
 * Класс для работы с модальным окном "Новое письмо"
 */
public class NewEmailSendModalWindow extends ModalWindow {

    public NewEmailSendModalWindow() {
        super("Отправить E-mail", SearchStrategy.INNER_ELEMENT);
    }

    public NewEmailSendModalWindow(String windowName) {
        super(windowName, SearchStrategy.INNER_ELEMENT);
    }

    public NewEmailSendModalWindow(Boolean successConfiguredEmail) {
        super("Почта", SearchStrategy.INNER_ELEMENT);
    }

    @Step("Проверить информационное сообщение \"Для отправки письма необходимо завершить настройку почты\"")
    public void checkErrorMessage() {
        getSelf().$(By.className("item_wrap")).shouldHave(Condition.text("Для отправки письма необходимо завершить настройку почты"));
    }

    @Step("Установить значение поля \"{fieldName}\"; value = {fieldValue}")
    public NewEmailSendModalWindow setFieldValue(final String fieldName, final String fieldValue) {
        SelenideElement field = new InputField(getSelf(), fieldName).getSelf();
        field.sendKeys(Keys.CONTROL + "a");
        field.sendKeys(Keys.BACK_SPACE);
        field.sendKeys(fieldValue);
        return this;
    }

    @Step("Ввести текст сообщения")
    public NewEmailSendModalWindow inputMessageText(String text) {
        SelenideElement textArea = getSelf().$x(".//div[@role='textbox']");
        textArea.sendKeys(text);
        getSelf().$(byText("Отправить E-mail")).click();
        Selenide.sleep(1000);  //вынужденная пауза, текст подгружается в поле
        return this;
    }

    @Step("Проверить значение поля текстового сообщения")
    public NewEmailSendModalWindow checkMessageText(String text) {
        getSelf().$x(".//div[@role='textbox']").shouldHave(Condition.text(text));
        return this;
    }

    @Step("Проверить значения текстового сообщения")
    public NewEmailSendModalWindow checkMessageText(String... texts) {
        Selenide.sleep(2000); //для подгрузки шаблона письма
        String textEl = getSelf().$x("(.//div[@role='textbox'])[last()]").getText();
        SoftAssertions softAssertions = new SoftAssertions();
        for (String text : texts) {
            softAssertions.assertThat(textEl).contains(text);
        }
        softAssertions.assertAll();
        return this;
    }


    @Step("Проверить значения поля \"От\"")
    public NewEmailSendModalWindow checkFieldValueFrom(String email) {
        getSelf().$x(".//input[@name='from_addr_name']").shouldHave(Condition.value(email));
        return this;
    }

    @Step("Проверить значения поля \"Кому\"")
    public NewEmailSendModalWindow checkFieldValueTo(String email) {
        getSelf().$x(".//input[@name='to_addrs_names']").shouldHave(Condition.value(email));
        return this;
    }

    @Step("Проверить значения поля \"Тема\"")
    public NewEmailSendModalWindow checkFieldValueTheme(String text) {
        getSelf().$x("(.//input[@name='name'])[last()]").shouldHave(Condition.value(text));
        return this;
    }

    @Step("Кликнуть по кнопке \"Отправить\"")
    public NewEmailSendModalWindow clickSend(boolean expectedSending) {
        RegularButton.byText("Отправить", getSelf()).click();
        if (expectedSending) {
            getSelf().shouldNotBe(visible);
            new Alert().checkStatus(true).checkText("Письмо отправлено");
        } else getSelf().shouldBe(visible);
        return this;
    }

    @Step("Кликнуть по кнопке \"Отмена\" (отмена отправки сообщения)")
    public CandidateViewPage clickCancel() {
        RegularButton.byText("Отменить", getSelf()).click();
        new ModalWindow("Закрыть письмо?").getSelf().shouldBe(Condition.visible, Condition.enabled);
        new ModalWindow("Закрыть письмо?").clickButton("Закрыть");
        getSelf().shouldNotBe(Condition.visible);
        return new CandidateViewPage();
    }

    @Step("Установить свитчер \"От кого, копии\" в положение {activity}")
    public NewEmailSendModalWindow setSwitchFromWho(boolean activity) {
        SelenideElement switcher = getSelf().$x(".//div[@role='switch']");
        if (activity)
            if (switcher.getAttribute("aria-checked") == null)
                switcher.click();
            else if (Objects.requireNonNull(switcher.getAttribute("aria-checked")).contains("true"))
                switcher.click();
        return this;
    }

    @Step("Прикрепить файл")
    public NewEmailSendModalWindow attachFile(String filePath, boolean correctSize) {
        File file = new File(filePath);
        getSelf().$x(".//input[@type='file' and @class='el-upload__input']").uploadFile(file);
        SelenideElement errorMessage = $x("//p[@class='content__title red']");
        if (correctSize)
            errorMessage.shouldNotBe(Condition.visible);
        else
            errorMessage.shouldBe(Condition.visible).shouldBe(text("Размер вложений не более 20 Мб"));
        return this;
    }

    @Step("Проверить загруженный файл")
    public NewEmailSendModalWindow checkAttachedFile(String fileName) {
        $$x("//a[@class='el-upload-list__item-name']").find(text(fileName)).shouldBe(visible);
        return this;
    }

    @Step("Удалить загруженный файл")
    public NewEmailSendModalWindow deleteAttachedFile(String fileName) {
        $$x("//a[@class='el-upload-list__item-name']").find(text(fileName)).shouldBe(visible).hover();
        $x("//li[./*[normalize-space(text())='" + fileName + "']]/*[@class='el-icon-close']").click();
        return this;
    }

    @Step("Проверить количество загруженных файлов")
    public NewEmailSendModalWindow checkCountOfAttachedFile(int count) {
        $$x("//a[@class='el-upload-list__item-name']").shouldHave(CollectionCondition.size(count));
        return this;
    }

    @Step("Выбрать шаблон сообщения")
    public NewEmailSendModalWindow selectTemplateEmail(String nameTemplate) {
        new DropDownListField(getSelf().$x(".//div[contains(@data-name,'templates')]//input"))
                .selectWithInput(nameTemplate);
        return this;
    }

    @Step("Проверить негативное выделение поля \"{filedName}\"")
    public NewEmailSendModalWindow checkNegativeFieldHigHighlighting(final String fieldName) {
        $x("//*[normalize-space(text())='Отправить E-mail']").click(); //убрать рамку активности поля (после удаления значения)
        new InputField(getSelf(), fieldName).getSelf()
                .shouldHave(cssValue("background-color", "rgba(255, 225, 222, 1)"))
                .shouldHave(cssValue("border-top-color", "rgba(252, 49, 30, 1)"));
        return this;
    }

    public NewEmailSendModalWindow checkToField(String emailTo, CandidateModel candidate) {
        step("Проверить поле \"Кому\"", () -> getSelf().$x(".//input[@name='to_addrs_names']")
                .shouldHave(Condition.value(candidate.getLast_name()))
                .shouldHave(Condition.value(candidate.getFirst_name()))
                .shouldHave(Condition.value(emailTo)));
        return this;
    }

    @Step("Проверить заполнение полей")
    public NewEmailSendModalWindow checkValueFieldsDefault(String emailTo, CandidateModel candidate, String emailFrom) {
        checkToField(emailTo, candidate);
        getSelf().$x(".//input[@name='name']").shouldHave(Condition.value("(без темы)"));
        getSelf().$x(".//input[@name='from_addr_name']").shouldHave(Condition.value(emailFrom + " <" + emailFrom + ">"));
        getSelf().$x(".//input[@name='cc_addrs_names']").shouldHave(Condition.value(""));
        getSelf().$x(".//input[@name='bcc_addrs_names']").shouldHave(Condition.value(""));
        return this;
    }

    @Step("Проверить отображение placeholder в поле {newEmailSendField.name})")
    public NewEmailSendModalWindow checkPlaceholder(NewEmailSendField newEmailSendField, String expectedPlaceholder) {
        Field fieldElement = new Field(newEmailSendField.name, newEmailSendField.type);
        fieldElement.getSelf().shouldHave(Condition.attribute("placeholder"));
        if (expectedPlaceholder != null) {
            fieldElement.getSelf().shouldHave(Condition.attribute("placeholder", expectedPlaceholder));
        }
        return this;
    }

    @Getter
    public enum NewEmailSendField {

        EMAIL_TEMPLATE("Шаблон письма", DROPDOWN_SINGLE);

        public final String name;
        private final Field.FieldType type;

        NewEmailSendField(String name, Field.FieldType type) {
            this.name = name;
            this.type = type;
        }
    }
}
