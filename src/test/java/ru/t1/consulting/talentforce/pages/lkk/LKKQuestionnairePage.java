package ru.t1.consulting.talentforce.pages.lkk;

import com.codeborne.selenide.Condition;
import com.codeborne.selenide.SelenideElement;
import com.codeborne.selenide.WebElementCondition;
import io.qameta.allure.Step;
import lombok.Getter;
import org.openqa.selenium.Keys;
import ru.t1.consulting.talentforce.config.TestConfig;
import ru.t1.consulting.talentforce.db.model.CandidateModel;
import ru.t1.consulting.talentforce.pages.BasePage;
import ru.t1.consulting.talentforce.pages.candidatesVerification.BoardVerificationStagesPage;
import ru.t1.consulting.talentforce.utils.annotation.Page;
import ru.t1.consulting.talentforce.utils.annotation.Title;

import java.io.File;
import java.time.Duration;
import java.util.HashMap;

import static com.codeborne.selenide.Condition.empty;
import static com.codeborne.selenide.Condition.not;
import static com.codeborne.selenide.Selenide.*;
import static ru.t1.consulting.talentforce.pages.candidatesVerification.BoardVerificationStagesPage.BoardsPages.HR;

/**
 * Класс для работы со страницами заполнения анкеты в личном кабинете кандидата
 */

@Title(name = "Анкета личного кабинета кандидата")
@Page(url = "/questionnaire/")
public class LKKQuestionnairePage extends BasePage {

    //Поле ввода значения
    private final String fieldInputValue = "(//div[contains(@class,'label') and contains(.,'%s')])[1]/following::input[1]";
    private final String fieldInputText = "//label[contains(.,'%s')]/following::textarea[1]";
    //Поле ввода значения с номером
    private final String fieldInputValueWithNumber = "(//div[contains(@class,'label') and contains(.,'%s')])[%s]/following::input[1]";

    @Step("Проверить текущую страницы")
    public LKKQuestionnairePage checkCurrentPage(String titleExpected) {
        sleep(1000);
        $x("//div[normalize-space()='" + titleExpected + "']/preceding::span[1]").shouldBe(visible, Duration.ofSeconds(15))
                .shouldHave(Condition.attribute("style", "background-color: rgb(0, 117, 219);"));
        $x("//div[contains(@class,'form-wrapper')]").shouldBe(enabled, Duration.ofSeconds(15));
        return this;
    }


    @Step("Ввести значение в поле \"{nameField}\"")
    public LKKQuestionnairePage inputValue(final String nameField, final String value, int number) {
        //todo заменить через enum FieldType
        $x(String.format(fieldInputValueWithNumber, nameField, number)).setValue(value);
        return this;
    }

    @Step("Ввести значение в поле \"{nameField}\"")
    public LKKQuestionnairePage inputTextValue(final String nameField, final String value) {
        $x(String.format(fieldInputText, nameField)).setValue(value);
        return this;
    }

    /**
     * Ввести значение в поле \"{nameField}\"; value: {value}")
     * По умолчанию выбирается 1ый элемент на странице
     */
    public LKKQuestionnairePage inputValue(final String nameField, final String value) {
        return inputValue(nameField, value, 1);
    }

    @Step("Ввести значение в поле даты \"{nameField}\"; value: {value}")
    public LKKQuestionnairePage inputDate(final String nameField, final String value, int number) {
        $x(String.format(fieldInputValueWithNumber, nameField, number)).setValue(value);
        actions().sendKeys(Keys.ENTER).perform();
        return this;
    }

    @Step("Ввести значение в текстовое поле \"{nameField}\"; value: {value}")
    public LKKQuestionnairePage inputText(final String nameField, final String value, int number) {
        String fieldInputText = "(//div[contains(@class,'label') and contains(.,'%s')])[%s]/following::textarea[1]";
        $x(String.format(fieldInputText, nameField, number)).setValue(value);
        return this;
    }

    @Step("Кликнуть по кнопке \"Добавить\" для блока \"{blockName}\"")
    public LKKQuestionnairePage clickButtonAdd(final String blockName) {
        String buttonAdd = "//div[@class='block-title bold' and contains(.,'%s')]/following::button[text()='Добавить'][1]";
        $x(String.format(buttonAdd, blockName)).click();
        return this;
    }

    @Step("Установить радио-кнопку \"{nameCheckbox}\" в выбранное положение: {value}")
    public LKKQuestionnairePage setRadioButton(final String nameRadiobutton, final String value, int number) {
        String checkBoxWithNumber = "//div[@class='subtitle' and contains(.,'%s')]/following::div[@class='radio-buttons'][%s]/div[@class='radio-button' and normalize-space()='%s']";
        $x(String.format(checkBoxWithNumber, nameRadiobutton, number, value)).scrollIntoView(false).click();
        return this;
    }

    /**
     * По умолчанию выбирается 1ый элемент на странице
     */
    @Step("Установить радио-кнопку \"{nameRadioButton}\" в выбранное положение: {value}")
    public LKKQuestionnairePage setRadioButton(final String nameRadioButton, final String value) {
        return setRadioButton(nameRadioButton, value, 1);
    }

    @Step("Выбрать чек-бокс \"{checkboxName}\"")
    public LKKQuestionnairePage selectCheckbox(String checkboxName) {
        $x(String.format("//label[@class='field-label' and contains(.,'%s')]", checkboxName)).scrollIntoView(false).click();
        return this;
    }

    @Step("Проверить заполненности поля \"{nameField}\"")
    public LKKQuestionnairePage checkValueField(final String nameField, final String valueExpected) {
        $x(String.format(fieldInputValue, nameField)).shouldHave(Condition.value(valueExpected));
        return this;
    }

    @Step("Проверить заполненность поля \"{nameField}\"")
    public LKKQuestionnairePage checkFieldComplete(final String nameField) {
        $x(String.format(fieldInputValue, nameField)).shouldNotHave(empty);
        return this;
    }

    @Step("Проверить видимости поля \"{nameField}\"")
    public LKKQuestionnairePage checkFieldVisible(final String nameField, boolean expectedVisible) {
        $x(String.format(fieldInputValue, nameField)).shouldBe(expectedVisible ? visible : not(visible));
        return this;
    }

    @Step("Кликнуть по кнопке \"Далее\"")
    public LKKQuestionnairePage clickNext() {
        $x("//button[contains(.,'Далее')]").shouldBe(clickable, Duration.ofSeconds(10)).scrollIntoView(false).click();
        $x("//img[@class='loading__rotator']").shouldNotBe(visible, Duration.ofSeconds(40));
        return this;
    }

    @Step("Кликнуть по кнопке \"Назад\"")
    public LKKQuestionnairePage clickPrevious() {
        $x("//button[text()='Назад']").shouldBe(clickable, Duration.ofSeconds(10)).scrollIntoView(false).click();
        $x("//img[@class='loading__rotator']").shouldBe(not(visible), Duration.ofSeconds(40));
        return this;
    }

    @Step("Кликнуть по кнопке \"Отправить анкету\"")
    public LKKQuestionnairePage clickSendQuestionnaire() {
        $x("//button[normalize-space()='Завершить']").click();
        return this;
    }

    @Step("Загрузить документ")
    public LKKQuestionnairePage uploadDocument(final String filePath) {
        String absolutePath = new File(filePath).getAbsolutePath();
        $x("//input[@type='file']").sendKeys(absolutePath);
        return this;
    }

    @Step("Загрузить \"{questionName}\"")
    public LKKQuestionnairePage uploadDocument(String questionName, final String filePath) {
        String absolutePath = new File(filePath).getAbsolutePath();
        $x(String.format("//span[@class='document__type-name' and contains(.,'%s')]/following::input[1]", questionName))
                .sendKeys(absolutePath);
        return this;
    }

    @Step("Удалить прикрепленный документ: \"{fileName}\"")
    public LKKQuestionnairePage deleteDocument(final String fileName) {
        $x(String.format("//div[@title='%s']/button[@class='preview__remove']", fileName)).click();
        return this;
    }

    @Step("Проверить загрузку документа \"{fileName}\"")
    public LKKQuestionnairePage checkDocumentVisible(final String fileName, boolean expectedVisible) {
        $x(String.format("//div[@title='%s']", fileName)).shouldBe(expectedVisible ? visible : not(visible));
        return this;
    }

    @Step("Проверить активность вкладки анкеты \"{questionnaireName}\"")
    public LKKQuestionnairePage checkActiveQuestionnaireTab(String questionnaireName, boolean expectedActivity) {
        WebElementCondition condition = Condition.attribute("class", "active");
        $x("//a[text()=' " + questionnaireName + " ']/parent::li").shouldBe(expectedActivity ? condition : not(condition));
        return this;
    }

    @Step("Открыть анкету {questionnaire.name}")
    public LKKQuestionnairePage goToQuestionnaireTab(BoardVerificationStagesPage.BoardsPages questionnaire) {
        $x("//ul[@class='main-menu']//a[text() = ' " + questionnaire.getName() + " ']").click();
        return this;
    }

    @Step("Проверить сообщение при отсутствии анкет")
    public void checkMessageEmpty() {
        $x("//span[.='Нет доступных анкет для заполнения!']").shouldBe(visible);
    }

    @Step("Проверить выделение обязательных полей цветом")
    public LKKQuestionnairePage checkRequiredFieldHighLighting(HashMap<String, FieldType> fields) {
        fields.forEach(
                (key, value) -> {
                    SelenideElement field = $x(String.format(value.getXpath(), key)).shouldBe(clickable);
                    switch (value) {
                        case TEXT_VALUE -> field.shouldHave(Condition.attribute("required", "true"))
                                .shouldHave(Condition.cssValue("border", "1px solid rgb(204, 14, 14)"));
                        case DATE -> {
                            field.shouldHave(Condition.attribute("required", "true"));
                            field.$x("./input").shouldHave(Condition.cssValue("border", "1px solid rgb(204, 14, 14)"));
                        }
                        case TEXTAREA -> {
                            field.$x("./textarea").shouldHave(Condition.attribute("required", "true"));
                            field.shouldHave(Condition.cssValue("border", "1px solid rgb(241, 102, 106)"));
                        }
                        case DOCUMENT -> {
                            field.$x(".//span[contains(@class,'error-msg')]")
                                    .shouldHave(Condition.text("Нужно загрузить документ"));
                            field.$x("./div[@class='document__type error']")
                                    .shouldHave(Condition.cssValue("border", "1px solid rgb(204, 14, 14)"));

                        }
                    }
                });
        return this;
    }

    /**
     * Метод заполнения анкеты HR (временный, до метода по api)
     */
    public void fillingQuestionnaireHR(CandidateModel candidate) {
        open(TestConfig.config.urlLkk());
        page(LKKLoginPage.class)
                .inputLogin(candidate.getLogin())
                .inputPassword("1")
                .clickLogIn();
        String document = "src/test/resources/file/test_document.docx";
        page(LKKQuestionnairePage.class)
                .goToQuestionnaireTab(HR)
                .checkCurrentPage("Личные документы")
                .uploadDocument("Паспорт (все заполненные листы)", document)
                .uploadDocument("СНИЛС", document)
                .uploadDocument("ИНН", document)
                .clickNext()
                .checkCurrentPage("Семья")
                .clickSendQuestionnaire()
                .checkCurrentPage("Анкета отправлена");
    }

    @Getter
    public enum FieldType {

        TEXT_VALUE("(//div[contains(@class,'label') and contains(.,'%s')])[1]/following::input[1]"),
        DATE("(//div[contains(@class,'label') and contains(.,'%s')])[1]/following::div[contains(@class,'el-date-editor')][1]"),
        TEXTAREA("(//div[contains(@class,'label') and contains(.,'%s')])[1]/following::div[contains(@class,'textarea')][1]"),
        DOCUMENT("//span[.='%s']/ancestor::div[@class='document']");

        private final String xpath;

        FieldType(String xpath) {
            this.xpath = xpath;
        }

    }

    @Getter
    public enum QuestionnairePages {
        //Анкета для отдела кадров (СБ)
        ABOUT_YOURSELF("Расскажите о себе"),
        ABOUT_EDUCATION("Расскажите о Вашем образовании"),
        ABOUT_YOUR_RELATIVES("Расскажите о Ваших родственниках"),
        ABOUT_WORK_EXPERIENCE("Расскажите о Вашем опыте работы"),
        UPLOAD_PHOTO_DOCUMENTS("Загрузите, пожалуйста, сканы / фото документов"),
        QUESTIONNAIRE_SENT_SECURITY("Анкета отправлена на рассмотрение"),
        //Документы для трудоустройства (HR)
        GENERAL_QUESTIONS("Общие вопросы"),
        UPLOAD_DOCUMENTS("Загрузка документов"),
        NEW_EMPLOYEE_QUESTIONNAIRE("Анкета нового сотрудника"),
        QUESTIONNAIRE_SENT_HR("Анкета отправлена");

        final String name;

        QuestionnairePages(String name) {
            this.name = name;
        }
    }
}
