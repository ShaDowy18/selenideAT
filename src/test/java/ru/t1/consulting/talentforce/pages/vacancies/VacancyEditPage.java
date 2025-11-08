package ru.t1.consulting.talentforce.pages.vacancies;

import com.codeborne.selenide.*;
import io.qameta.allure.Step;
import lombok.Getter;
import org.assertj.core.api.Fail;
import org.assertj.core.api.SoftAssertions;
import org.openqa.selenium.Keys;
import ru.t1.consulting.talentforce.db.model.VacancyModel;
import ru.t1.consulting.talentforce.pages.BasePage;
import ru.t1.consulting.talentforce.pages.components.regular.RegularButton;
import ru.t1.consulting.talentforce.pages.components.regular.RegularSwitcher;
import ru.t1.consulting.talentforce.pages.coordinations.CoordinationPlanViewPage;
import ru.t1.consulting.talentforce.pages.elements.fields.DropDownListField;
import ru.t1.consulting.talentforce.pages.elements.fields.Field;
import ru.t1.consulting.talentforce.pages.elements.fields.InputField;
import ru.t1.consulting.talentforce.utils.annotation.Page;
import ru.t1.consulting.talentforce.utils.annotation.Title;

import java.time.Duration;
import java.util.Objects;
import java.util.concurrent.atomic.AtomicReference;
import java.util.stream.Collectors;

import static com.codeborne.selenide.Condition.*;
import static com.codeborne.selenide.Selenide.*;
import static ru.t1.consulting.talentforce.pages.elements.fields.Field.FieldType.*;
import static ru.t1.consulting.talentforce.pages.vacancies.VacancyEditPage.VacancyFormField.*;


/**
 * Класс для работы с Созданием и Редактированием Вакансии
 */
@Title(name = "Создание/редактирование вакансии")
@Page(url = "/vacancies/edit/{0}")
public class VacancyEditPage extends BasePage {

    //Локатор для поля ввода значения по его наименованию (для текстбокса)
    private final String fieldValueInputTextBox = "//span[contains(@class,'el-form-item__label') and normalize-space(text())='%s']/following::div[@role='textbox'][1]";
    SelenideElement office = $x("//div[@role='switch' and ./input[@name='office_job']]");

    @Step("Проверить \"Навигационную цепочку\" модуля Вакансии")
    public VacancyEditPage checkBreadCrumbs(String... breadCrumb) {
        $x("//div[@class='module-part']//img[contains(@src,'Duitcase')]").shouldBe(visible);
        for (String header : breadCrumb) {
            $x("//*[@class='bread-crumbs']")
                    .shouldHave(text(header));
        }
        return this;
    }

    @Step("Проверить наименование формы редактирования вакансии")
    public void checkVacancyFormName(String name) {
        $x("//*[@class='bread-crumbs']//p[contains(@class,'bread-crumbs__label--')]").shouldHave(text(name));
    }

    @Step("Нажать кнопку {buttonName}")
    public VacancyEditPage clickButton(String buttonName) {
        RegularButton.byText(buttonName).getSelf().scrollIntoView(false).click();
        return this;
    }

    @Step("Нажать кнопку \"Сохранить\"")
    public VacancyViewPage clickSave() {
        RegularButton.byText("Сохранить").getSelf().scrollIntoView(false).click();
        return page(VacancyViewPage.class);
    }

    public void clickSaveNegativeTest() {
        RegularButton.byText("Сохранить").getSelf().scrollIntoView(false).click();
    }

    //Для формы создания заявки на вакансию
    @Step("Нажать на кнопку \"Далее\"")
    public CoordinationPlanViewPage clickFurther() {
        RegularButton.byText("Далее").click();
        $x("//h4[text()='План согласования']").shouldBe(visible, Duration.ofSeconds(30));
        return page(CoordinationPlanViewPage.class);
    }

    @Step("Перейти в модуль вакансии через навигацию страницы")
    public VacancyPage goToVacancyList() {
        $x("//*[@class='bread-crumbs']//span[./p[normalize-space(text())='Вакансии']]").click();
        Selenide.switchTo().alert().accept();
        return page(VacancyPage.class);
    }

    @Step("Перейти к карточке вакансии через навигацию страницы")
    public VacancyViewPage goToVacancyCard(String vacancyName) {
        $x("//*[@class='bread-crumbs']//span[./p[contains(text(),'" + vacancyName + "')]]").click();
        Selenide.switchTo().alert().accept();
        return page(VacancyViewPage.class);
    }

    /**
     * Получить значение из полей
     */
    @Step("Получить значение поля {vacancyFormField.name}")
    public String getValue(VacancyFormField vacancyFormField) {
        AtomicReference<String> value = new AtomicReference<>("");
        switch (vacancyFormField.type) {
            case INPUT, DROPDOWN_SINGLE, DROPDOWN_WITHOUT_INPUT ->
                    value.set($x("//span[contains(@class,'el-form-item__label') and normalize-space(text())='" + vacancyFormField.name + "']/following::input[1]").getAttribute("value"));
            case TEXT_AREA -> value.set($x(String.format(fieldValueInputTextBox, vacancyFormField.name)).getText());
            case DROPDOWN_MULTI ->
                    value.set($$x("//*[normalize-space(text())='" + vacancyFormField.name + "']//following::div[@class='el-select__tags'][1]//span[contains(@class, 'el-tag')]").asFixedIterable().stream().map(SelenideElement::getText).collect(Collectors.joining(", ")));
            default ->
                    Fail.fail("Неизвестный тип элемента " + vacancyFormField.type + " для получения значения поля " + vacancyFormField.name);
        }
        return value.get();
    }

    @Step("Получение значения чекбокса \"{checkboxName.title}\"")
    public boolean getCheckbox(CheckBoxes checkboxName) {
        return Objects.requireNonNull($x("//div[@role='switch' and ./input[@name='" + checkboxName.name + "']]")
                .getAttribute("class")).contains("is-checked");
    }

    /**
     * Установить значения в полях
     */
    @Step("Заполнить поле \"Наименование\" значением, отсутствующим в справочнике")
    public VacancyEditPage inputNewVacancyName(String name) {
        SelenideElement input = new InputField("Наименование").getSelf();
        input.sendKeys(name + " ");
        Selenide.sleep(1000);
        $x("//div[@x-placement]//li[normalize-space(.)='Нет данных']").shouldNotBe(visible);
        input.sendKeys(Keys.BACK_SPACE);
        return this;
    }

    @Step("Проверить отображение наименования вакансии из справочника при вводе значения в поле \"Наименование\"")
    public VacancyEditPage checkVisibilityOfVacancyName(String value, boolean expectedVisible) {
        $x("//div[@x-placement]//li[normalize-space(.)='" + value + "']").shouldBe(expectedVisible ? visible : not(visible));
        return this;
    }

    @Step("Проверить отображение действия \"Добавить\"")
    public VacancyEditPage checkAddAction(boolean expectedVisible) {
        $x("(//div[@x-placement]//span[normalize-space(.)='Добавить'])[last()]").shouldBe(expectedVisible ? visible : not(visible));
        return this;
    }

    @Step("Нажать на действие \"Добавить\"")
    public VacancyEditPage clickAddAction() {
        $x("(//div[@x-placement]//span[normalize-space(.)='Добавить'])[last()]").click();
        return this;
    }


    @Step("Выбор \"Шаблон вакансии\"")
    public VacancyEditPage choiceVacancyTemplate(String nameTemplate) {
        new DropDownListField("Шаблон").selectWithInput(nameTemplate);
        return this;
    }

    public VacancyEditPage fillField(VacancyFormField vacancyFormField, String... values) {
        new Field(vacancyFormField.name, vacancyFormField.type).fillField(values);
        return this;
    }

    @Step("Проставить значение чекбокса \"{checkboxName.title}\" - {expectedActivity}")
    public VacancyEditPage setCheckbox(CheckBoxes checkboxName, boolean expectedActivity) {
        RegularSwitcher.byName(checkboxName.name).setState(expectedActivity);
//        SelenideElement checkbox = $x("//div[@role='switch' and ./input[@name='" + checkboxName.name + "']]");
//        if (expectedActivity) {
//            if (!Objects.requireNonNull(checkbox.getAttribute("class")).contains("is-checked"))
//                checkbox.scrollIntoView("{block: \"center\"}").click();
//        } else {
//            if (Objects.requireNonNull(checkbox.getAttribute("class")).contains("is-checked"))
//                checkbox.scrollIntoView("{block: \"center\"}").click();
//        }
        return this;
    }

    @Step("Удалить выбранное значение выпадающего списка")
    public VacancyEditPage deleteCurrentValueOfDropdown(String fieldName) {
        SelenideElement iconDeleting = $x(".//*[normalize-space(text())='" + fieldName + "']//following::i[contains(@class, 'el-icon-close')][1]");
        iconDeleting.shouldBe(clickable).click();
        return this;
    }

    //----------------------------СТАРЫЙ ДИЗАЙН (актуален для заявок)---------------------------------------------------

    @Step("Проставление чекбокса \"Работа в офисе\"")
    public VacancyEditPage setCheckboxWorkInOffice(boolean checkbox) {
        if (checkbox) {
            if (!Objects.requireNonNull(office.getAttribute("class")).contains("is-checked"))
                office.scrollIntoView("{block: \"center\"}").click();
            new InputField("Адрес").checkVisible(true);
        } else {
            if (Objects.requireNonNull(office.getAttribute("class")).contains("is-checked"))
                office.scrollIntoView("{block: \"center\"}").click();
            new InputField("Адрес").checkVisible(true);
        }
        return this;
    }
//----------------------------------------------------------------------------------------------------------------------

    /**
     * Получить значения в полях
     */
    public SelenideElement getField(VacancyFormField vacancyFormField) {
        if (vacancyFormField.type.equals(INPUT) || vacancyFormField.type.equals(DROPDOWN_MULTI) ||
                vacancyFormField.type.equals(DROPDOWN_SINGLE) ||
                vacancyFormField.type.equals(DROPDOWN_WITHOUT_INPUT)) {
            //Локатор для поля ввода значение по его наименованию (для текста)
            String fieldValueInputText = "//span[contains(@class,'el-form-item__label') and normalize-space(text())='%s']/following::input[1]";
            return $x(String.format(fieldValueInputText, vacancyFormField.name));
        } else return $x(String.format(fieldValueInputTextBox, vacancyFormField.name));
    }

    @Step("Проверить значение поля \"{vacancyFormField.name}\"")
    public VacancyEditPage checkField(VacancyFormField vacancyFormField, String value, boolean expectedActivity) {
        value = value == null ? "" : value;
        if (vacancyFormField.type.equals(DROPDOWN_MULTI) && !value.isEmpty()) {
            ElementsCollection values = getField(vacancyFormField).$$x("./parent::div//span[@class='el-select__tags-text']");
            values.shouldHave(CollectionCondition.texts(value));
        } else if (vacancyFormField.type.equals(TEXT_AREA))
            getField(vacancyFormField).shouldHave(exactText(value)).shouldBe(expectedActivity ? enabled : disabled);
        else
            getField(vacancyFormField).shouldHave(Condition.value(value)).shouldBe(expectedActivity ? enabled : disabled);
        return this;
    }

    @Step("Проверить значение поля \"{vacancyFormField.name}\"")
    public VacancyEditPage checkField(VacancyFormField vacancyFormField, String value) {
        checkField(vacancyFormField, value, true);
        return this;
    }

    @Step("Проверить значение чекбокса \"{checkboxName.title}\" - {expectedActivity}")
    public void checkCheckbox(CheckBoxes checkboxName, boolean expectedActivity) {
        RegularSwitcher.byName(checkboxName.name).checkState(expectedActivity);
    }

    @Step("Проверить обязательность поля")
    public VacancyEditPage checkRequiredField(VacancyFormField vacancyFormField, boolean expectedRequired) {
        WebElementCondition requiredFields = Condition.attributeMatching("class", ".*is-required.*");
        getField(vacancyFormField).$x("./ancestor::div[@disabled='disabled']").shouldHave(expectedRequired ? requiredFields : not(requiredFields));
        return this;
    }

    @Step("Проверить обязательность поля")
    public VacancyEditPage checkRequiredRequirementField(VacancyEditPage.VacancyFormField field) {
        getField(field).$x("./parent::div/preceding-sibling::span/p[@class='required-star']")
                .shouldBe(visible);
        return this;
    }

    @Step("Проверить доступность поля \"{vacancyFormField.name}\"")
    public VacancyEditPage checkFieldActivity(VacancyFormField vacancyFormField, boolean expectedActivity) {
        getField(vacancyFormField).shouldBe(expectedActivity ? enabled : disabled);
        return this;
    }

    @Step("Проверить видимость поля \"{vacancyFormField.name}\"")
    public VacancyEditPage checkFieldVisible(VacancyFormField vacancyFormField, boolean expectedVisible) {
        getField(vacancyFormField).shouldBe(expectedVisible ? visible : not(visible));
        return this;
    }

    @Step("Проверить, что все поля в анкете Вакансии заполнены")
    public VacancyEditPage checkAllFieldVacancy(VacancyModel vacancy) {
        /* Проверка блока "Основная инфорация" */
        checkCheckbox(CheckBoxes.REMOTE_JOB, true);
        checkCheckbox(CheckBoxes.OFFICE_JOB, true);
        SoftAssertions softAssertions = new SoftAssertions();
        softAssertions.assertThat(getValue(TITLE)).isEqualTo(vacancy.getName());
        softAssertions.assertThat(getValue(BUSINESS_UNIT)).isEqualTo(sql.getSQLVacancies().getBusinessUnitVacancy(vacancy.getId()));
        softAssertions.assertThat(getValue(CUSTOM_NAME)).isEqualTo(vacancy.getHrpac_vacancy_user_name());
        softAssertions.assertThat(getValue(DEPARTMENT)).isEqualTo(sql.getSQLVacancies().getDepartment(vacancy.getId()));
        softAssertions.assertThat(getValue(REASON)).isEqualTo(sql.getSQLVacancies().getReasonForOpening(vacancy.getId()));
        softAssertions.assertThat(getValue(DIRECTION)).isEqualTo("Авто тестирование");
        softAssertions.assertThat(getValue(LOCATION)).isEqualTo(sql.getCities(vacancy.getHrpac_cities_id_c()));
        softAssertions.assertThat(getValue(PROJECT)).isEqualTo(sql.getSQLVacancies().getVacancyProject(vacancy.getId()));
        /* Проверка блока "Опыт и оплата" */
        softAssertions.assertThat(getValue(EXPERIENCE_FROM)).isNotEmpty();
        softAssertions.assertThat(getValue(EXPERIENCE_TO)).isNotEmpty();
        softAssertions.assertThat(getValue(SALARY_MAX)).isNotEmpty();
        softAssertions.assertThat(getValue(SALARY_MIN)).isNotEmpty();
        softAssertions.assertThat(getValue(SKILL)).isNotEmpty();
        softAssertions.assertThat(getValue(SKILL_DIS)).isNotEmpty();
        /* Проверка блока "Должностные требования" */
        softAssertions.assertThat(getValue(DEMANDS)).isNotEmpty();
        softAssertions.assertThat(getValue(RESPONSIBILITIES)).isNotEmpty();
        /* Проверка блока "Участники" */
        softAssertions.assertThat(getValue(DIRECTOR)).isNotEmpty();
        softAssertions.assertThat(getValue(PROJECT_DIRECTOR)).isNotEmpty();
        softAssertions.assertThat(getValue(LINE_MANAGER)).isNotEmpty();
        softAssertions.assertThat(getValue(TECHNICAL_EXP)).isNotEmpty();
        softAssertions.assertThat(getValue(MANAGER_ADD)).isNotEmpty();
        softAssertions.assertThat(getValue(WATCHERS)).isNotEmpty();
        softAssertions.assertThat(getValue(RECRUITER)).isNotEmpty();
        softAssertions.assertThat(getValue(RECRUITER_ADD)).isNotEmpty();
        /* Проверка блока "Процесс подбора" */
        softAssertions.assertThat(getValue(LEVEL_DIFF)).isNotEmpty();
        softAssertions.assertThat(getValue(STAGE_TEMPLATE)).isEqualTo(sql.getStageTemplateName(vacancy.getId()));
        softAssertions.assertAll();
        return this;
    }

    @Step("Проверить выделение обязательных полей")
    public VacancyEditPage checkHighlightingRequiredField() {
        clickSaveNegativeTest();
        getField(TITLE).shouldHave(cssValue("background-color", "rgba(255, 225, 222, 1)"))
                .shouldHave(cssValue("border-top-color", "rgba(252, 49, 30, 1)"));
        getField(REASON).shouldHave(cssValue("background-color", "rgba(255, 225, 222, 1)"))
                .shouldHave(cssValue("border-top-color", "rgba(252, 49, 30, 1)"));
        getField(DEMANDS).shouldHave(cssValue("background-color", "rgba(255, 225, 222, 1)"));
        return this;
    }

    @Step("Проверить валидацию полей при отрицательной разницы полей")
    public VacancyEditPage checkNegativeDifferenceFields(VacancyFormField fieldMin, VacancyFormField fieldMax) {
        SelenideElement salaryFrom = getField(fieldMin);
        SelenideElement salaryTo = getField(fieldMax);
        salaryFrom.click();
        salaryFrom.sendKeys("100");
        salaryTo.click();
        actions().sendKeys(salaryTo, "1").pause(100).sendKeys(Keys.ENTER).perform();
        salaryFrom.shouldHave(cssValue("background-color", "rgba(255, 225, 222, 1)"))
                .shouldHave(cssValue("border-top-color", "rgba(252, 49, 30, 1)"))
                .$x("./following::div[@class='el-form-item__error'][1]")
                .as("Оклад, от")
                .shouldHave(Condition.exactText("Введен неверный числовой диапазон"));
        salaryTo.shouldHave(cssValue("background-color", "rgba(255, 225, 222, 1)"))
                .shouldHave(cssValue("border-top-color", "rgba(0, 90, 170, 1)"))
                .$x("./following::div[@class='el-form-item__error'][1]")
                .as("Оклад, до")
                .shouldHave(Condition.exactText("Введен неверный числовой диапазон"));
        return this;
    }

    @Step("Проверить выделения обязательного поля: \"Стартовое число позиций\"")
    public VacancyEditPage checkHighlightingStartingNumberField(String confirmButtonName) {
        getField(COUNT_START).sendKeys(Keys.chord(Keys.CONTROL, "a", Keys.DELETE), "");
        clickButton(confirmButtonName);
        getField(COUNT_START)
                .shouldHave(cssValue("background-color", "rgba(255, 225, 222, 1)"))
                .shouldHave(cssValue("border-top-color", "rgba(252, 49, 30, 1)"));
        return this;
    }

    @Getter
    public enum CheckBoxes {
        OFFICE_JOB("Работа в офисе", "office_job"),
        REMOTE_JOB("Удаленная работа", "remote_job"),
        EXTERNAL_CUSTOMER("Внешний Заказчик", "external_customer");

        private final String title;
        private final String name;

        CheckBoxes(String title, String name) {
            this.title = title;
            this.name = name;
        }
    }

    @Getter
    public enum VacancyFormField {
        //Основная информация
        VACANCY_TYPE("Уровень вакансии", DROPDOWN_SINGLE),
        TEMPLATE("Шаблон", DROPDOWN_SINGLE),
        TITLE("Наименование", DROPDOWN_SINGLE),
        BUSINESS_UNIT("Бизнес Юнит", DROPDOWN_SINGLE),
        CUSTOM_NAME("Пользовательское наименование", INPUT),
        DEPARTMENT("Отдел", DROPDOWN_SINGLE),
        COUNT_START("Cтартовое число позиций", INPUT),
        REASON("Причина открытия вакансии", DROPDOWN_SINGLE),
        DIRECTION("Направление/блок", DROPDOWN_WITHOUT_INPUT),
        DIVISION("Подразделение", DROPDOWN_SINGLE),
        LOCATION("Локация", DROPDOWN_SINGLE),
        PROJECT("Проект", DROPDOWN_SINGLE),
        //Опыт и оплата
        GRADE("Грейд", DROPDOWN_MULTI),
        SALARY_MIN("Оклад, от", INPUT),
        SALARY_MAX("Оклад, до", INPUT),
        CURRENCY("Валюта", DROPDOWN_WITHOUT_INPUT),
        EXPERIENCE_FROM("Опыт работы от", INPUT),
        EXPERIENCE_TO("Опыт работы до", INPUT),
        BONUS_VALUE("Размер бонусов", INPUT),
        SKILL("Ключевые навыки", DROPDOWN_MULTI),
        SKILL_DIS("Желательные навыки", DROPDOWN_MULTI),
        //Должностные требования
        DEMANDS("Должностные Требования", TEXT_AREA),
        RESPONSIBILITIES("Обязанности и задачи", TEXT_AREA),
        CONDITIONS("Условия", TEXT_AREA),
        //Участники
        DIRECTOR("Директор БЮ/Зам. директора БЮ", DROPDOWN_SINGLE),
        WATCHERS("Наблюдатели", DROPDOWN_MULTI),
        PROJECT_DIRECTOR("Директор проекта/Руководитель проекта", DROPDOWN_SINGLE),
        RECRUITER("Рекрутер", DROPDOWN_SINGLE),
        LINE_MANAGER("Линейный руководитель", DROPDOWN_SINGLE),
        TECHNICAL_EXP("Технические эксперты", DROPDOWN_MULTI),
        MANAGER_ADD("Дополнительные менеджеры", DROPDOWN_MULTI),
        HR_BP("HR BP", DROPDOWN_MULTI),
        RECRUITER_ADD("Дополнительные рекрутеры", DROPDOWN_MULTI),
        //Процесс подбора
        LEVEL_DIFF("Уровень сложности вакансии", DROPDOWN_WITHOUT_INPUT),
        STAGE_TEMPLATE("Шаблоны этапов подбора", DROPDOWN_SINGLE),
        AUTHOR("Автор", DROPDOWN_SINGLE),
        TEMPLATE_TITLE("Шаблон", INPUT);

        public final String name;
        private final Field.FieldType type;

        VacancyFormField(String name, Field.FieldType type) {
            this.name = name;
            this.type = type;
        }
    }

}
