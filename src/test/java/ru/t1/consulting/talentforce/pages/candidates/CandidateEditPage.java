package ru.t1.consulting.talentforce.pages.candidates;

import com.codeborne.selenide.*;
import io.qameta.allure.Step;
import lombok.Getter;
import org.openqa.selenium.Keys;
import ru.t1.consulting.talentforce.pages.BasePage;
import ru.t1.consulting.talentforce.pages.candidates.duplication.ComparingDuplicatesPage;
import ru.t1.consulting.talentforce.pages.components.regular.RegularButton;
import ru.t1.consulting.talentforce.pages.elements.fields.DropDownListField;
import ru.t1.consulting.talentforce.pages.elements.fields.Field;
import ru.t1.consulting.talentforce.pages.elements.fields.InputField;
import ru.t1.consulting.talentforce.pages.elements.modalwindows.ModalWindow;
import ru.t1.consulting.talentforce.utils.annotation.Page;
import ru.t1.consulting.talentforce.utils.annotation.Title;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

import static com.codeborne.selenide.Condition.not;
import static com.codeborne.selenide.Condition.text;
import static com.codeborne.selenide.Selenide.*;
import static io.qameta.allure.Allure.step;
import static org.assertj.core.api.Assertions.assertThat;


/**
 * Класс для работы со страницей редактирования Кандидата
 */

@Title(name = "Создание/редактирование кандидата")
@Page(url = "candidates/edit/{0}")
public class CandidateEditPage extends BasePage {

    /* Загрузка резюме */
    SelenideElement resumeUploadBlock = $x("//div[contains(@class,'resume-upload candidate-form')]");
    /* Загрузка фото */
    SelenideElement photoUploadBlock = $x("//div[@class='photo-upload']");
    /* Средства связи */
    SelenideElement lastInputFieldValueContact = $x("(//div[contains(@class,'communication')]//div[@class='el-form-item__content']//input)[last()]");
    SelenideElement lastSelectFieldTypeContact = $x("(//div[contains(@class,'contact-type')]//input)[last()]");
    /* О себе */
    SelenideElement aboutOneself = $x("//div[@name='about_oneself']");
    /* Ключевые навыки */
    SelenideElement skillsField = $x("//div[@data-name='skills_ids']//input[@class='el-select__input is-big']");
    /* Кнопка добавления нового резюме */
    SelenideElement addNewResumeButton = $x("//span[@class='el-tabs__new-tab']");
    /* Список вкладок резюме */
    ElementsCollection tabList = $$x("//div[@role='tab']");
    //---------------------------------------------------------------------------------------------------------

    @Step("Проверить \"Навигационную цепочку\" модуля Кандидаты")
    public CandidateEditPage checkBreadCrumbs(String... breadCrumb) {
        $x("//div[@class='module-part']//img[contains(@src,'Users')]").shouldBe(visible);
        for (String header : breadCrumb) {
            $x("//*[@class='bread-crumbs']")
                    .shouldHave(text(header));
        }
        return this;
    }

    @Step("Проверить текст под \"Навигационной цепочкой\"")
    public CandidateEditPage checkMessageBelowBreadCrumbs(String message) {
        $x("//div[@class='secondary-label']").shouldHave(text(message));
        return this;
    }

    @Step("Проверить отображение кнопки \"{buttonName}\"")
    public CandidateEditPage checkButton(String buttonName) {
        RegularButton.byText(buttonName).checkClickable(true);
        return this;
    }

    @Step("Клик по кнопке \"Сохранить\"")
    public CandidateViewPage clickSave(boolean success) {
        sleep(1000);
        RegularButton.byText("Сохранить").click();
        if (success) {
            if (new ComparingDuplicatesPage().getHeader().isDisplayed()) {
                new ComparingDuplicatesPage().getCompareLaterButton().click();
            }
            $x("//*[@class='bread-crumbs']").shouldNotHave(text("Создание"));
        }
        return success ? new CandidateViewPage() : null;
    }

    @Step("Проверить блок для загрузки резюме")
    public CandidateEditPage checkResumeUploadBlock() {
        resumeUploadBlock.shouldBe(visible, enabled);
        resumeUploadBlock.$x(".//div[@class='multiple']/button").shouldBe(visible).shouldHave(text("Выберите файл с резюме"));
        resumeUploadBlock.$x(".//div[@class='multiple']/span").shouldBe(visible).shouldHave(text("Или перетащите сюда"));
        resumeUploadBlock.$x(".//p[@class='content__help secondary']").shouldBe(visible)
                .shouldHave(text("Размер одного файла не более 20 Мб в DOC, DOCX, RTF, PDF формате"));
        return this;
    }

    @Step("Загрузить резюме для распознавания")
    public CandidateEditPage uploadValidDocument(String filePath) {
        SelenideElement input = $x("//input[@name='resume_file' and @class='el-upload__input']");
        Selenide.executeJavaScript("arguments[0].value = '';", input); //для удаления path ранее загруженного файла
        input.uploadFile(new File(filePath));
        Selenide.sleep(1000);
        $x("//div[@class='el-loading-mask']").shouldNotBe(Condition.visible);
        return this;
    }

    @Step("Проверить блок для загрузки фоторграфии")
    public CandidateEditPage checkPhotoBlock(boolean displayingPhoto) {
        photoUploadBlock.shouldBe(visible, enabled);
        if (displayingPhoto)
            photoUploadBlock.$x(".//button[contains(@class,'delete-photo')]").shouldBe(visible, enabled);
        else photoUploadBlock.$x(".//button").shouldBe(visible, enabled).shouldHave(text("Загрузить фото"));
        return this;
    }

    @Step("Загрузить фото")
    public CandidateEditPage uploadPhoto() {
        File file = new File("src/test/resources/file/MichaelScott.png");
        photoUploadBlock.$x(".//input[@name='photo_file']").sendKeys(file.getAbsolutePath());
        return this;
    }

    @Step("Удалить фото")
    public CandidateEditPage deletePhoto() {
        photoUploadBlock.$x(".//button[contains(@class,'delete-photo')]").click();
        checkPhotoBlock(false);
        return this;
    }

    @Step("Проверить видимость поля \"{field}\"")
    public CandidateEditPage checkField(String field, boolean expectedVisibility) {
        new InputField(field).getSelf().shouldBe(expectedVisibility ? visible : not(visible));
        return this;
    }

    @Step("Заполнить поле \"{field}\"")
    public CandidateEditPage fillInputField(String field, String value) {
        new InputField(field).input(value);
        return this;
    }

    @Step("Поменять значение поля \"{field}\" значением {value}")
    public CandidateEditPage editInputField(String field, String value) {
        new InputField(field).clear();
        new InputField(field).input(value);
        return this;
    }

    @Step("Заполнить поле \"{field}\" значением {value}")
    public CandidateEditPage fillSelectField(String field, String value) {
        new DropDownListField(field).select(value);
        return this;
    }

    @Step("Очистить поле \"{field}\" (убрать ранее выбранные значения)")
    public CandidateEditPage clearSelectField(String field) {
        new DropDownListField(field).getSelf().$x("./parent::div//i[contains(@class,'el-icon-close')]").click();
        return this;
    }

    @Step("Заполнить поле \"{field}\"")
    public CandidateEditPage fillFieldWithSomeValue(String field, String... value) {
        new DropDownListField(field).selectWithInput(value);
        return this;
    }

    @Step("Очистить поле \"{field}\"")
    public CandidateEditPage clearInputField(String field) {
        new InputField(field).clear();
        return this;
    }

    @Step("Добавление \"Средства связи\"")
    public CandidateEditPage addCommunication(final String type, final String value) {
        RegularButton.byText("Добавить контакт").getSelf().scrollIntoView(false).click();
        new DropDownListField($x("(//div[contains(@class,'contact-type')]//input)[last()]")).select(type);
        editText(lastInputFieldValueContact, value);
        return this;
    }

    @Step("Проверить, что поле средства связи заполнено значением - {communicationValue} ")
    public CandidateEditPage checkCommunications(String communicationValue) {
        List<String> communications = new ArrayList<>();
        for (SelenideElement el : $$x("//div[@class='input-type el-input big' or @class='el-input']/input")) {
            communications.add(el.getAttribute("value"));
        }
        assertThat(communications).contains(communicationValue);
        return this;
    }

    public CandidateEditPage checkCommunicationsVisibility(boolean expectedVisibility) {
        step("Проверить отображение полей средств связи - " + expectedVisibility, () ->
                $x("//div[@class='input-type el-input big' or @class='el-input']/input")
                        .shouldBe(expectedVisibility ? visible : not(visible)));
        return this;
    }

    @Step("Проверить отсутствие резюме")
    public CandidateEditPage checkNoResume() {
        $x("//div[@class='el-tabs__header is-top']").shouldNotBe(visible);
        RegularButton.byText("Добавить").checkVisible(true);
        return this;
    }

    @Step("Добавить Резюме")
    public CandidateEditPage addResume() {
        sleep(500);
        RegularButton.byText("Добавить").getSelf().scrollIntoView(false).click();
        $x("//div[contains(@class,'el-tabs__header')]").shouldBe(visible);
        $x("//div[@role='tablist']").shouldHave(text("Новое резюме"));
        RegularButton.byText("Добавить").checkVisible(false);
        addNewResumeButton.shouldBe(visible);
        return this;
    }

    @Step("Добавить новое Резюме")
    public CandidateEditPage addNewResume() {
        addNewResumeButton.click();
        return this;
    }

    @Step("Проверить, что вкладки резюме - {tabNames}")
    public CandidateEditPage checkResumeTabs(String... tabNames) {
        checkResumeTabs(List.of(tabNames));
        return this;
    }

    @Step("Проверить, что вкладки резюме - {tabNames}")
    public CandidateEditPage checkResumeTabs(List<String> tabNames) {
        sleep(500);
        tabList.shouldHave(CollectionCondition.texts(tabNames));
        return this;
    }

    @Step("Переключиться на вкладку резюме {tabName}")
    public CandidateEditPage switchToResumeTab(String tabName) {
        tabList.find(text(tabName)).shouldBe(enabled).click();
        return this;
    }

    @Step("Переключиться на самое старое резюме (самая правая вкладка резюме)")
    public CandidateEditPage switchToOldestResume() {
        sleep(500);
        SelenideElement oldestResume = tabList.get(tabList.size() - 1);
        oldestResume.hover().click();
        return this;
    }

    @Step("Нажать кнопку \"Удалить\" резюме")
    public ModalWindow clickDeleteActiveResumeTab() {
        $x("//span[@class='el-icon-close']").shouldBe(enabled).click();
        return new ModalWindow("Удалить резюме?");
    }

    @Step("Удалить резюме {tabName}")
    public CandidateEditPage deleteActiveResumeTab(String tabName) {
        clickDeleteActiveResumeTab()
                .checkText("Подтвердите удаление резюме " + tabName)
                .checkText(" из карточки кандидата ")
                .checkButtonVisible("Отменить")
                .clickButton("Удалить");
        return this;
    }

    @Step("Проверить отображение блока {blockName}")
    public CandidateEditPage checkBlock(ResumeBlocks block) {
        SelenideElement blockEl = $x("//div[contains(@class,'candidate-form__section') and ./h4[text()='" + block.name + "']]")
                .scrollIntoView(false)
                .shouldBe(visible);
        if (block.button != null)
            blockEl.$x(".//button").shouldBe(visible).shouldHave(text("Добавить " + block.button));
        return this;
    }

    @Step("Заполнение поля \"Дата обновления\"")
    public void editResumeDateUpd() {
        new DropDownListField("Дата обновления").getSelf().click();
        $x("//div[contains(@class,'has-time')]//button[ ./span[contains(text(),'Сейчас')]]").shouldBe(Condition.enabled, Condition.visible).click();
    }

    @Step("Добавление \"Детальный опыт работы\"")
    public CandidateEditPage addDetailedExperience(String company, String post, String periodBegin) {
        RegularButton.byText("Добавить опыт работы").getSelf().scrollIntoView(false).click();
        $x("//input[contains(@name,'company_name')]").sendKeys(company);
        $x("//input[contains(@name,'period_begin')]").sendKeys(periodBegin);
        $x("//input[contains(@name,'post')]").sendKeys(post);
        return this;
    }

    @Step("Добавление \"Образование\"")
    public CandidateEditPage addEducation(String yearOfGraduation) {
        RegularButton.byText("Добавить образование").getSelf().scrollIntoView(false).click();
        new DropDownListField("Уровень образования").selectWithInput("Высшее");
        new InputField("Год окончания").input(yearOfGraduation);
        actions().sendKeys(Keys.ENTER).perform();
        new InputField("Учебное заведение").input("МГУ");
        new InputField("Специализация").input("Тесты");
        return this;
    }

    @Step("Добавление \"Владение языками\"")
    public CandidateEditPage addLang(String lang, String lvl) {
        RegularButton.byText("Добавить язык").getSelf().scrollIntoView(false).click();
        new DropDownListField("Владение языком").selectWithInput(lang);
        new DropDownListField("Уровень владения").selectWithInput(lvl);
        return this;
    }

    @Step("Добавление \"Повышение квалификации\"")
    public CandidateEditPage addSkillsTraining(int blockNumber, String organization, String yearOfGraduation, String course) {
        SelenideElement skillsTrainingBlock = $x("(//div[contains(@class, 'panel_skills_training')]//div[@class='detail-item'])[" + blockNumber + "]");
        RegularButton.byText("Добавить квалификацию").getSelf().scrollIntoView(false).click();
        new InputField(skillsTrainingBlock, "Организация").input(organization);
        new InputField(skillsTrainingBlock, "Год окончания").input(yearOfGraduation);
        actions().sendKeys(Keys.ENTER);
        new InputField(skillsTrainingBlock, "Наименование курса").input(course);
        return this;
    }

    @Step("Заполнить поле \"О себе\"")
    public CandidateEditPage inputAboutField(String aboutMe) {
        aboutOneself.sendKeys(Keys.chord(Keys.CONTROL, "a", Keys.DELETE), "");
        aboutOneself.sendKeys(aboutMe);
        return this;
    }

    @Step("Проверить значение поля \"О себе\"")
    public CandidateEditPage checkAboutField(String aboutMe) {
        aboutOneself.shouldHave(text(aboutMe));
        return this;
    }

    @Step("Заполнить поле \"Ключевые навыки\"")
    public CandidateEditPage inputSkillField(String... skills) {
        new DropDownListField(skillsField, Field.FieldType.DROPDOWN_MULTI).selectWithInput(List.of(skills));
        return this;
    }

    @Step("Проверить значение поля \"Ключевые навыки\"")
    public void checkSkillsField(String... skills) {
        $$x("//div[@data-name='skills_ids']//span[contains(@class,'el-tag--info')]").shouldHave(CollectionCondition.texts(skills));
    }

    @Step("Проверить что значение поля {field} - {value}")
    public CandidateEditPage checkField(String field, String value) {
        new DropDownListField(field).getSelf().shouldHave(Condition.value(value));
        return this;
    }

    @Step("Проверить, что поле {fieldName} выделено красной рамкой")
    public CandidateEditPage checkHighlightingRequiredField(String fieldName) {
        new InputField(fieldName).getSelf()
                .shouldHave(Condition.cssValue("border", "1px solid rgb(252, 49, 30)"));
        return this;
    }

    @Step("Проверить выделение обязательных полей \"Имя\" и \"Источник резюме\"")
    public CandidateEditPage checkHighlightingAllRequiredField() {
        clickSave(false);
        checkHighlightingRequiredField("Имя");
        checkHighlightingRequiredField("Источник резюме");
        return this;
    }

    @Step("Проверить, что при некорректном значении под полем ввода отображается текст: {text}")
    public void checkInvalidContactMassage(String text) {
        lastInputFieldValueContact.$x("./following::div[1]").shouldHave(text(text));
    }

    @Step("Проверить некорректных значений и информационные сообщения при валидации")
    public void checkInvalidValue() {
        RegularButton.byText("Добавить контакт").click();
        step("Ввод меньше 7 цифр номера телефона", () -> {
            new DropDownListField(lastSelectFieldTypeContact).select("Телефон");
            lastInputFieldValueContact.click();
            lastInputFieldValueContact.sendKeys("123");
            clickSave(false);
            checkInvalidContactMassage("Номер должен содержать как минимум 7 цифр");
        });
        step("Ввод некорректной Почты", () -> {
            new DropDownListField(lastSelectFieldTypeContact).select("Почта");
            lastInputFieldValueContact.click();
            lastInputFieldValueContact.sendKeys("123");
            clickSave(false);
            checkInvalidContactMassage("Введенный email указан некорректно");
        });
        step("Ввод некорректного URL LinkedIn", () -> {
            new DropDownListField(lastSelectFieldTypeContact).select("LinkedIn");
            lastInputFieldValueContact.click();
            lastInputFieldValueContact.sendKeys("123");
            clickSave(false);
            checkInvalidContactMassage("Введен некорректный URL адрес");
        });
        step("Ввод некорректной \"Ссылки на резюме\" ", () -> {
            fillInputField("Ссылка на резюме", "123");
            clickSave(false);
            String textMassage = "Введен некорректный URL адрес";
            step("Проверить, что при некорректном значении под полем ввода отображается текст: " + textMassage, () ->
                    new DropDownListField("Ссылка на резюме").getSelf().$x("./following::div[1]")
                            .shouldHave(text(textMassage)));
        });
    }

    @Getter
    public enum ResumeBlocks {
        SALARY_AND_EXP("Желаемая зарплата и опыт", null),
        DETAIL_EXPERIENCE("Детальный опыт работы", "опыт работы"),
        EDUCATION("Образование", "образование"),
        LANGUAGE("Знание языков", "язык"),
        TRAINING("Повышение квалификации", "квалификацию"),
        ABOUT_ME("Обо мне", null),
        SKILLS("Ключевые навыки", null);

        private final String name;
        private final String button;

        ResumeBlocks(String name, String button) {
            this.name = name;
            this.button = button;
        }

    }

    public enum Currency {
        EURO("€"),
        DOLLAR("$"),
        RUBLE("₽");

        @Getter
        private final String sign;

        Currency(String sign) {
            this.sign = sign;
        }
    }
}
