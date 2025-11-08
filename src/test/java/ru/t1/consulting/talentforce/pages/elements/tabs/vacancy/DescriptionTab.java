package ru.t1.consulting.talentforce.pages.elements.tabs.vacancy;

import com.codeborne.selenide.Selenide;
import com.codeborne.selenide.SelenideElement;
import io.qameta.allure.Step;
import lombok.Getter;
import org.assertj.core.api.SoftAssertions;
import ru.t1.consulting.talentforce.db.model.VacancyModel;
import ru.t1.consulting.talentforce.pages.components.regular.RegularButton;
import ru.t1.consulting.talentforce.pages.elements.Element;
import ru.t1.consulting.talentforce.utils.annotation.Id;
import ru.t1.consulting.talentforce.utils.annotation.Title;

import java.util.Arrays;
import java.util.List;

import static com.codeborne.selenide.Condition.*;
import static com.codeborne.selenide.Selenide.$x;
import static ru.t1.consulting.talentforce.pages.elements.tabs.vacancy.DescriptionTab.DescriptionFields.*;

@Id(value = "pane-description")
@Title(name = "Описание")
public class DescriptionTab extends Element {

    public DescriptionTab() {
        super($x("//div[@id='pane-description']"));
    }

    @Step("Ввести пользовательское наименование")
    public DescriptionTab inputCustomName(String userName) {
        $x(CUSTOM_NAME.xpath).click();
        $x(CUSTOM_NAME.xpath).clear();
        $x(CUSTOM_NAME.xpath).click();
        $x(CUSTOM_NAME.xpath).sendKeys(userName);
        $x("//div[@class='description-tab__header']//*[local-name()='svg' and @class='header-center__icon']").click();
        return this;
    }

    /**
     * Получить значение поля \"{field}\"
     */
    public String getValue(DescriptionFields field) {
        return $x(field.xpath).getText().trim();
    }

    @Step("Проверить видимость значения поля \"{field.name}\"")
    public DescriptionTab checkValueVisible(DescriptionFields field, boolean expectedVisible) {
        $x(field.xpath).shouldBe(expectedVisible ? visible : not(visible));
        return this;
    }

    @Step("Поверить значение поля \"{field.name}\"")
    public DescriptionTab checkValue(DescriptionFields field, List<String> values) {
        SelenideElement elem = $x(field.xpath).scrollIntoView(false);
        values.forEach(value -> elem.shouldHave(text(value)));
        return this;
    }

    /**
     * Поверить значение поля "{field.name}"
     */
    public DescriptionTab checkValue(DescriptionFields field, String... values) {
        checkValue(field, List.of(values));
        return this;
    }

    /**
     * Поверить значение поля "{field.name}"
     */
    public DescriptionTab checkValue(DescriptionFields field, String value) {
        checkValue(field, List.of(value));
        return this;
    }

    /**
     * Поверить значение поля "{field.name}"
     */
    public DescriptionTab checkValue(DescriptionFields field, int value) {
        checkValue(field, String.valueOf(value));
        return this;
    }

    /**
     * Поверить что значение поля "{field.name}" пустое
     */
    public DescriptionTab checkEmpty(DescriptionFields field) {
        SelenideElement elem = $x(field.xpath).scrollIntoView(false);
        elem.shouldBe(empty);
        return this;
    }

    /**
     * Поверить что значение поля "{field.name}" имеет текст "нет данных"
     */
    public DescriptionTab checkNonData(DescriptionFields field) {
        SelenideElement elem = $x(field.xpath).scrollIntoView(false);
        elem.shouldHave(text("нет данных"));
        return this;
    }

    /**
     * Поверить что значение поля "{field.name}" выравнено по левому краю
     */
    public DescriptionTab checkTextAlignment(DescriptionFields field) {
        SelenideElement elem = $x(field.xpath).scrollIntoView(false);
        elem.shouldHave(cssValue("text-align", "left"));
        return this;
    }

    /**
     * Поверить что нет лишних отступов у значения поля "{field.name}"
     */
    public DescriptionTab checkFieldPadding(DescriptionFields field) {
        SelenideElement element = $x(field.xpath).scrollIntoView(false);
        element.shouldHave(cssValue("padding-left", "0px"));
        element.shouldHave(cssValue("margin-left", "0px"));
        return this;
    }

    @Step("Раскрыть полное описание проекта")
    public DescriptionTab openFullProjectDescription() {
        $x("//p[normalize-space()='Раскрыть']/parent::div").click();
        return this;
    }

    @Step("Закрыть полное описание проекта")
    public DescriptionTab closeFullProjectDescription() {
        $x("//p[normalize-space()='Закрыть']/parent::div").click();
        return this;
    }

    /**
     * Кликнуть по кнопке \"Редактировать\"
     */
    public DescriptionTab clickEditDescriptionButton() {
        RegularButton.byText("Редактировать").click();
        return this;
    }

    @Step("Ввести тест описания проекта")
    public DescriptionTab inputDescriptionText(String text) {
        SelenideElement description = $x("//div[@class='description-editor']/div/p");
        description.clear();
        description.sendKeys(text);
        Selenide.sleep(1000);
        return this;
    }

    /**
     * Кликнуть по кнопке \"Сохранить\"
     */
    public DescriptionTab clickSaveDescriptionButton() {
        RegularButton.byText("Сохранить", getSelf()).click();
        return this;
    }


    @Step("Проверить отображения всех полей")
    public void checkAllFieldVacancy(VacancyModel vacancy) {
        SoftAssertions softAssertions = new SoftAssertions();
        //основной блок
        softAssertions.assertThat(getValue(NAME)).as("Наименование вакансии").isEqualTo(vacancy.getName());
        softAssertions.assertThat(getValue(CUSTOM_NAME)).as("Пользовательское наименование вакансии").isEqualTo(vacancy.getHrpac_vacancy_user_name());
        softAssertions.assertThat(getValue(LAST_ACTION)).as("Последняя активность").isNotEmpty();
        softAssertions.assertThat(getValue(DIFFICULTY_LEVEL)).as("Уровень сложности вакансии").isNotEmpty();
        softAssertions.assertThat(getValue(LOCATION)).as("Локация").isNotEmpty();
        softAssertions.assertThat(getValue(COUNT_POSITION)).as("Количество открытых позиций").isEqualTo(vacancy.getAmount().toString());
        softAssertions.assertThat(getValue(REASON_FOR_OPENING)).as("Причина открытия вакансии").isNotEmpty();
        softAssertions.assertThat(getValue(REMOTE)).as("Формат работы").isEqualTo("Работа в офисе/Удаленная работа");
        //Ключевые навыки
        String skills = "//h3[normalize-space(.)='%s']/following::div[@class='group-field-item__row'][1]";
        List<String> listKeySkills = Arrays.stream($x(String.format(skills, "Ключевые навыки"))
                .getText().trim().split(",")).toList();
        softAssertions.assertThat(listKeySkills).as("Ключевые навыки").hasSizeGreaterThan(0);
        //Основные условия
        softAssertions.assertThat(getValue(SALARY)).as("Оклад").isNotEmpty();
        softAssertions.assertThat(getValue(BONUS_VALUE)).as("Бонусы").isEqualTo(vacancy.getFrequency());
        softAssertions.assertThat(getValue(EXPERIENCE)).as("Опыт работы").isNotEmpty();
        softAssertions.assertThat(getValue(GRADE)).as("Грейд").isNotEmpty();
        //Информация о месте выхода
        softAssertions.assertThat(getValue(BUSINESS_UNIT)).as("Бизнес Юнит").isNotEmpty();
        softAssertions.assertThat(getValue(DEPARTMENT)).as("Отдел").isNotEmpty();
        softAssertions.assertThat(getValue(ADDRESS)).as("Адрес").isEqualTo(vacancy.getOffice_adress());
        //О проекте
        softAssertions.assertThat(getValue(PROJECT)).as("Проект").isNotEmpty();
        softAssertions.assertThat(getValue(DESCRIPTION)).as("Описание проекта").isNotEmpty();
        //Команда
        softAssertions.assertThat(getValue(DIRECTOR)).as("Директор БЮ/Зам. директора БЮ").isNotEmpty();
        softAssertions.assertThat(getValue(PROJECT_DIRECTOR)).as("Директор проекта/Руководитель проекта").isNotEmpty();
        softAssertions.assertThat(getValue(LINE_MANAGER)).as("Линейный руководитель").isNotEmpty();
        softAssertions.assertThat(getValue(EXTERNAL_CUSTOMER)).as("Внешний Заказчик").isEqualTo(vacancy.getExternal_customer_contact());
        softAssertions.assertThat(getValue(RECRUITER)).as("Рекрутер").isNotEmpty();
        softAssertions.assertThat(getValue(RECRUITER_ADD)).as("Дополнительные рекрутеры").isNotEmpty();
        softAssertions.assertThat(getValue(MANAGER_ADD)).as("Дополнительные менеджеры").isNotEmpty();
        softAssertions.assertThat(getValue(SPECTATORS)).as("Наблюдатели").isNotEmpty();
        softAssertions.assertThat(getValue(TECHNICAL_EXP)).as("Технические эксперты").isNotEmpty();
        softAssertions.assertThat(getValue(HR_BP)).as("HR_BP").isNotEmpty();
        softAssertions.assertThat(getValue(EMPLOYEE_CB)).as("Сотрудник C&B").isNotEmpty();
        softAssertions.assertThat(getValue(AUTHOR)).as("Автор").isNotEmpty();
        //Желательные навыки
        List<String> listDesirableSkills = Arrays.stream($x(String.format(skills, "Желательные навыки"))
                .getText().trim().split(",")).toList();
        softAssertions.assertThat(listDesirableSkills).as("Желательные навыки").hasSizeGreaterThan(0);
        //Требования и обязанности
        softAssertions.assertThat(getValue(DEMANDS)).as("Требования и обязанности").isEqualTo(vacancy.getDemands());
        //Обязанности и задачи
        softAssertions.assertThat(getValue(RESPONSIBILITIES)).as("Обязанности и задачи").isEqualTo(vacancy.getDescription());
        softAssertions.assertAll();
    }

    @Getter
    public enum DescriptionFields {
        //Основная информация
        NAME("Наименование", "//p[@class='vacancy-name']"),
        CUSTOM_NAME("Пользовательское наименование", "//span[@class='vacancy-label description-text description-text--grey']"),
        VACANCY_NUMBER("Номер вакансии", "(//div[@class='header-bottom__item flex-row']/p)[1]"),
        LOCATION("Локация", "(//div[@class='header-bottom__item flex-row']/p)[2]"),
        COUNT_POSITION("Количество открытых позиций", "(//div[@class='header-bottom__item flex-row']/p)[3]"),
        REASON_FOR_OPENING("Причина открытия вакансии", "(//div[@class='header-bottom__item flex-row']/p)[4]"),
        REMOTE("Формат работы", "(//div[@class='header-bottom__item flex-row']/p)[5]"),
        LAST_ACTION("Последняя активность", "//p[@class='description-text description-text--grey']"),
        DIFFICULTY_LEVEL("Уровень сложности вакансии", "//p[@class='header-center__tag']"),
        //Ключевые навыки
        KEY_SKILLS("Ключевые навыки", "//h3[normalize-space()='Ключевые навыки']/following::p[@class='column'][1]"),
        //Основные условия
        SALARY("Оклад", "//div[normalize-space()='Оклад']/following::div[@class='column column--right'][1]"),
        SALARY_MIN("Оклад, от", "//span[contains(@class,'el-form-item__label') and normalize-space(text())='Оклад, от']/following::input[1]"),
        SALARY_MAX("Оклад, до", "//span[contains(@class,'el-form-item__label') and normalize-space(text())='Оклад, до']/following::input[1]"),
        BONUS_VALUE("Бонусы", "//div[normalize-space()='Бонусы']/following::div[@class='column column--right'][1]"),
        EXPERIENCE("Опыт работы", "//div[normalize-space()='Опыт работы']/following::div[@class='column column--right'][1]"),
        GRADE("Грейд", "//div[normalize-space()='Грейд']/following::div[@class='column column--right'][1]"),
        //Информация о месте выхода
        BUSINESS_UNIT("Бизнес Юнит", "//div[normalize-space()='Бизнес Юнит']/following::div[@class='column column--right'][1]"),
        DEPARTMENT("Отдел", "//div[normalize-space()='Отдел']/following::div[@class='column column--right'][1]"),
        ADDRESS("Адрес", "//div[normalize-space()='Адрес']/following::div[@class='column column--right'][1]"),
        //О проекте
        PROJECT("Проект", "//div[normalize-space()='Проект']/ancestor::div[contains(@class, 'group-field-item__row')]//*[contains(@class, 'column--right')]"),
        DESCRIPTION("Описание проекта", "//div[normalize-space()='Описание проекта']/following::div[@class='decription-text primary'][1]"),
        //Команда
        DIRECTOR("Директор БЮ/Зам. директора БЮ", "//div[normalize-space()='Директор БЮ/Зам. директора БЮ']/following::div[@class='column column--right'][1]"),
        PROJECT_DIRECTOR("Директор проекта/Руководитель проекта", "//div[normalize-space()='Директор проекта/Руководитель проекта']/following::div[@class='column column--right'][1]"),
        LINE_MANAGER("Линейный руководитель", "//div[normalize-space()='Линейный руководитель']/following::div[@class='column column--right'][1]"),
        EXTERNAL_CUSTOMER("Внешний Заказчик", "//div[normalize-space()='Внешний Заказчик']/following::div[@class='column column--right'][1]"),
        RECRUITER("Рекрутер", "//div[normalize-space()='Рекрутер']/following::div[@class='column column--right'][1]"),
        RECRUITER_ADD("Дополнительные рекрутеры", "//div[normalize-space()='Дополнительные рекрутеры']/following::div[@class='column column--right'][1]"),
        MANAGER_ADD("Дополнительные менеджеры", "//div[normalize-space()='Дополнительные менеджеры']/following::div[@class='column column--right'][1]"),
        SPECTATORS("Наблюдатели", "//div[normalize-space()='Наблюдатели']/following::div[@class='column column--right'][1]"),
        TECHNICAL_EXP("Технические эксперты", "//div[normalize-space()='Технические эксперты']/following::div[@class='column column--right'][1]"),
        HR_BP("HR BP", "//div[normalize-space()='HR BP']/following::div[@class='column column--right'][1]"),
        EMPLOYEE_CB("Сотрудник C&B", "//div[normalize-space()='Сотрудник C&B']/following::div[@class='column column--right'][1]"),
        AUTHOR("Автор", "//div[normalize-space()='Автор']/following::div[@class='column column--right'][1]"),
        //Желательные навыки
        DESIRABLE_SKILLS("Желательные навыки", "//h3[normalize-space()='Желательные навыки']/following::p[@class='column'][1]"),
        // Требования и обязанности
        DEMANDS("Требования и Обязанности", "//h3[normalize-space()='Требования и Обязанности']/following::div[@class='group-field-item__row'][1]"),
        //Обязанности и задачи
        RESPONSIBILITIES("Обязанности и задачи", "//h3[normalize-space()='Обязанности и задачи']/following::div[@class='group-field-item__row'][1]"),
        CONDITIONS("Условия", "//h3[normalize-space()='Условия']/following::div[@class='group-field-item__row'][1]");

        private final String name;
        private final String xpath;

        DescriptionFields(String name, String xpath) {
            this.name = name;
            this.xpath = xpath;
        }
    }

}
