package ru.t1.consulting.talentforce.pages.elements.modalwindows;

import com.codeborne.selenide.Condition;
import com.codeborne.selenide.SelenideElement;
import com.codeborne.selenide.WebElementCondition;
import io.qameta.allure.Allure;
import io.qameta.allure.Step;
import lombok.Getter;
import ru.t1.consulting.talentforce.pages.components.regular.RegularButton;
import ru.t1.consulting.talentforce.pages.elements.fields.DateField;
import ru.t1.consulting.talentforce.pages.elements.fields.DropDownListField;
import ru.t1.consulting.talentforce.pages.elements.fields.Field;
import ru.t1.consulting.talentforce.pages.elements.fields.InputField;

import java.time.Duration;
import java.util.List;
import java.util.Objects;

import static com.codeborne.selenide.Condition.not;
import static com.codeborne.selenide.Selenide.$x;
import static com.codeborne.selenide.Selenide.screenshot;
import static org.junit.jupiter.api.Assertions.fail;
import static ru.t1.consulting.talentforce.pages.elements.fields.Field.FieldType;
import static ru.t1.consulting.talentforce.pages.elements.fields.Field.FieldType.*;


/**
 * Модальное окно Фильтры
 */
public class FilterModalWindow extends ModalWindow {

    public FilterModalWindow() {
        super("Фильтры");
    }

    @Step("Проверить доступности полей")
    public FilterModalWindow checkFieldsClickable(List<String> fieldNames, boolean expectedClickable) {
        fieldNames.forEach(name -> new Field(getSelf(), name, INPUT).checkClickable(expectedClickable));
        return this;
    }

    public FilterModalWindow checkListDropDownValues(VacancyFiller field, List<String> typeNames) {
        return checkListDropDownValues(field.getName(), field.getType(), typeNames);
    }

    public FilterModalWindow checkListDropDownValues(CandidateFiller field, List<String> typeNames) {
        return checkListDropDownValues(field.getName(), field.getType(), typeNames);
    }

    public FilterModalWindow checkListDropDownValues(CoordinationFilter field, List<String> typeNames) {
        return checkListDropDownValues(field.getName(), field.getType(), typeNames);
    }

    /**
     * Проверить значения выпадающего списка
     */
    private FilterModalWindow checkListDropDownValues(String fieldName, FieldType type, List<String> typeNames) {
        getSelf().$x(String.format(type.getXPath(), fieldName))
                .scrollIntoView("{block: \"center\"}").shouldBe(clickable);
        new DropDownListField(getSelf(), fieldName, type)
                .checkValues(typeNames);
        return this;
    }

    public FilterModalWindow selectListDropDownValues(CandidateFiller field, String value) {
        return selectListDropDownValues(field.getName(), field.getType(), value);
    }

    /**
     * Выбрать значения выпадающего списка
     */
    private FilterModalWindow selectListDropDownValues(String fieldName, FieldType type, String value) {
        getSelf().$x(String.format(type.getXPath(), fieldName))
                .scrollIntoView("{block: \"center\"}").shouldBe(clickable);
        new DropDownListField(getSelf(), fieldName, type)
                .selectWithInput(value);
        return this;
    }

    public FilterModalWindow setValue(VacancyFiller field, List<String> values) {
        return setValue(field.getName(), field.getType(), values);
    }

    public FilterModalWindow setValue(VacancyFiller field, String... values) {
        return setValue(field.getName(), field.getType(), List.of(values));
    }

    public FilterModalWindow setValue(UserFilter field, List<String> values) {
        return setValue(field.getName(), field.getType(), values);
    }

    public FilterModalWindow setValue(UserFilter field, String... values) {
        return setValue(field.getName(), field.getType(), List.of(values));
    }

    public FilterModalWindow setValue(CandidateFiller field, List<String> values) {
        return setValue(field.getName(), field.getType(), values);
    }

    public FilterModalWindow setValue(CandidateFiller field, String... values) {
        return setValue(field.getName(), field.getType(), List.of(values));
    }

    public FilterModalWindow setValue(CoordinationFilter field, String... values) {
        return setValue(field.getName(), field.getType(), List.of(values));
    }

    /**
     * Ввести значение в поле
     */
    private FilterModalWindow setValue(String fieldName, Field.FieldType type, List<String> values) {
        if (!values.isEmpty()) {
            switch (type) {
                case INPUT -> new InputField(getSelf(), fieldName).input(values.get(0));
                case DROPDOWN_MULTI ->
                        new DropDownListField(getSelf(), fieldName, DROPDOWN_MULTI).selectWithInput(values);
                case DROPDOWN_WITHOUT_INPUT ->
                        new DropDownListField(getSelf(), fieldName, DROPDOWN_SINGLE).select(values.get(0));
                case DROPDOWN_SINGLE -> {
                    if (fieldName.equals("Шаблон")) {
                        new DropDownListField(getSelf(), fieldName, DROPDOWN_SINGLE).select(values.get(0));
                    } else
                        new DropDownListField(getSelf(), fieldName, DROPDOWN_SINGLE).selectWithInput(values.get(0));
                }
                case DATE -> new DateField(getSelf(), fieldName);
                default -> fail("Неизвестный тип элемента для выбора значения фильтра " + type);
            }
            getSelf().$x(".//span[@class='el-dialog__title']").click();
        }
        return this;
    }

    public FilterModalWindow checkCurrentFieldValue(VacancyFiller field, String value) {
        checkCurrentFieldValue(field.getName(), field.getType(), List.of(value));
        return this;
    }

    public FilterModalWindow checkCurrentFieldValue(VacancyFiller field, List<String> values) {
        checkCurrentFieldValue(field.getName(), field.getType(), values);
        return this;
    }

    public FilterModalWindow checkCurrentFieldValue(UserFilter field, String value) {
        checkCurrentFieldValue(field.getName(), field.getType(), List.of(value));
        return this;
    }

    public FilterModalWindow checkCurrentFieldValue(UserFilter field, List<String> values) {
        checkCurrentFieldValue(field.getName(), field.getType(), values);
        return this;
    }

    public FilterModalWindow checkCurrentFieldValue(CandidateFiller field, String value) {
        checkCurrentFieldValue(field.getName(), field.getType(), List.of(value));
        return this;
    }

    public FilterModalWindow checkCurrentFieldValue(CandidateFiller field, List<String> values) {
        checkCurrentFieldValue(field.getName(), field.getType(), values);
        return this;
    }

    public FilterModalWindow checkCurrentFieldValue(CoordinationFilter field, String value) {
        checkCurrentFieldValue(field.getName(), field.getType(), List.of(value));
        return this;
    }

    @Step("Проверить, что поле не пустое - ожидается {expected}")
    public FilterModalWindow checkFieldEmpty(CoordinationFilter field, Boolean expected) {
        Allure.addAttachment("Проверка поля", Objects.requireNonNull(screenshot("Проверка поля " + field.getName())));
        new DropDownListField(getSelf(), field.getName(), field.getType()).getSelf().$x("./parent::div//i[contains(@class,'el-icon-close')]")
                .shouldBe(expected ? visible : not(visible));
        return this;
    }

    /**
     * Проверить текущее значение поля
     */
    private void checkCurrentFieldValue(String fieldName, FieldType type, List<String> values) {
        switch (type) {
            case INPUT -> new InputField(getSelf(), fieldName).checkCurrentValue(values);
            case DROPDOWN_MULTI ->
                    new DropDownListField(getSelf(), fieldName, DROPDOWN_MULTI).checkCurrentValue(values);
            case DROPDOWN_SINGLE ->
                    new DropDownListField(getSelf(), fieldName, DROPDOWN_SINGLE).checkCurrentValue(values);
            case DATE -> new DateField(getSelf(), fieldName);
            default -> fail("Неизвестный тип поля " + fieldName);
        }
    }

    @Step("Переключить свитчер \"{switcher.name}\"")
    public FilterModalWindow setSwitch(Switcher switcher, boolean position) {
        SelenideElement elem = $x("(//div[normalize-space()='" + switcher.name + "']/div[@role='switch'])[last()]")
                .shouldBe(clickable);
        boolean isChecked = Objects.requireNonNull(elem.getAttribute("class")).contains("is-checked");
        if (!isChecked && position)
            elem.click();
        if (isChecked && !position)
            elem.click();
        return this;
    }

    @Step("Проверить положение свитчера \"{switcher.name}\"")
    public FilterModalWindow checkSwitch(Switcher switcher, boolean expectedPosition) {
        WebElementCondition condition = Condition.attributeMatching("class", ".*is-checked.*");
        $x("//div[contains(@class,'switcher') and  normalize-space()='" + switcher.name + "']/div[@role='switch']")
                .shouldHave(expectedPosition ? condition : not(condition));
        return this;
    }

    @Step("Проверить видимость radiobutton \"{nameRadio}\", ожидается {expected}")
    public FilterModalWindow checkRadioButton(String nameRadio, boolean expected) {
        $x("//label[normalize-space()='" + nameRadio + "']").shouldHave(expected ? visible : not(visible));
        return this;
    }

    @Step("Выбрать radiobutton \"{nameRadio}\"")
    public FilterModalWindow setRadioButton(String nameRadio) {
        $x("//label[normalize-space()='" + nameRadio + "']").click();
        return this;
    }

    @Step("Очистить поле название шаблона")
    public FilterModalWindow clearFieldTemplate() {
        getSelf().$x(".//*[normalize-space(text())='Шаблон']//following::i[contains(@class,'el-icon-close')][1]").click();
        return this;
    }

    @Step("Удалить шаблона")
    public FilterModalWindow deleteTemplate(String name) {
        getSelf().$x(".//*[normalize-space(text())='Шаблон']//following::input[contains(@class,'el-input__inner')][1]")
                .click();
        $x("//div[@x-placement]//li[normalize-space(.)='" + name + "']//*[local-name()='svg']")
                .shouldBe(visible)
                .scrollIntoView(false)
                .click();
        return this;
    }

    @Step("Сохранить шаблон")
    public FilterModalWindow saveTemplate(String name, boolean asNew) {
        String nameRadio = asNew ? "Сохранить как новый" : "Перезаписать";
        RegularButton.byText("Сохранить как шаблон", getSelf()).click();
        $x("//label[normalize-space()='" + nameRadio + "']").click();
        if (asNew) {
            checkButtonClickable("Сохранить", false);
            new InputField(getSelf(), "Название шаблона").input(name);
            checkButtonClickable("Сохранить", true);
            RegularButton.byText("Сохранить", getSelf()).checkClickable(true);
        } else
            new InputField(getSelf(), "Название шаблона").checkCurrentValue(name)
                    .checkClickable(false);
        RegularButton.byText("Сохранить", getSelf()).click();
        $x("//div[@class='el-loading-mask']").shouldNotBe(visible, Duration.ofSeconds(10));
        return this;
    }

    @Getter
    public enum Switcher {
        ARCHIVE("Архивные вакансии"),
        MY_VACANCY("Только мои вакансии"),
        REQUIRED_ACTION("Показать требующие действия");

        private final String name;

        Switcher(String name) {
            this.name = name;
        }
    }


    @Getter
    public enum UserFilter {
        TEMPLATE("Шаблон", null, DROPDOWN_SINGLE),
        NAME_TEMPLATE("Название шаблона", null, INPUT),
        USER("Пользователь", "last_name, ' ', first_name", INPUT),
        USER_FIRST_NAME("Имя", "first_name", INPUT),
        USER_LAST_NAME("Фамилия", "last_name", INPUT),
        USER_MIDDLE_NAME("Отчество", "middle_name", INPUT),
        POSITION("Должность", "title", INPUT),
        LOGIN("Логин", "user_name", INPUT),
        MAIN_ROLE("Основная роль", "role_user_id", DROPDOWN_MULTI),
        USER_STATUS("Статус", "status", DROPDOWN_WITHOUT_INPUT),
        USER_EMAIL("Почта", "", INPUT),
        USER_PHONE("Телефон", "phone", INPUT),
        USER_TYPE("Тип пользователя", "is_admin", DROPDOWN_WITHOUT_INPUT);

        public final String name;
        private final String dbName;
        private final Field.FieldType type;

        UserFilter(String name, String dbName, FieldType type) {
            this.name = name;
            this.dbName = dbName;
            this.type = type;
        }
    }


    @Getter
    public enum CoordinationFilter {
        TEMPLATE("Шаблон", null, DROPDOWN_WITHOUT_INPUT),
        NAME_TEMPLATE("Название шаблона", null, INPUT),
        TITLE("Наименование", "name", INPUT),
        TYPE("Тип согласования", null, DROPDOWN_MULTI),
        STATUS("Статус согласования", "status", DROPDOWN_SINGLE),
        AUTHOR("Автор", "created_by", DROPDOWN_MULTI),
        LAUNCH_DATE("Дата запуска согласования", null, DATE),
        FINAL_DATE("Финальная дата согласования", null, DATE),
        REQUEST_NUMBER("Номер заявки", "coordination_requests_number", INPUT);

        public final String name;
        private final String dbName;
        private final Field.FieldType type;

        CoordinationFilter(String name, String dbName, FieldType type) {
            this.name = name;
            this.dbName = dbName;
            this.type = type;
        }
    }

    @Getter
    public enum VacancyFiller {
        TEMPLATE("Шаблон", null, DROPDOWN_SINGLE),
        NAME_TEMPLATE("Название шаблона", null, INPUT),
        DATE_CREATED("Дата создания", "date_entered", DATE),
        NAME("Наименование", "name", DROPDOWN_MULTI),
        CUSTOM_NAME("Пользовательское наименование", "hrpac_vacancy_user_name", INPUT),
        STATUS("Статус", "hrpac_vacancy_statuses_id_c", DROPDOWN_MULTI),
        GRADE("Грейд", "grade", DROPDOWN_MULTI),
        SALARY_FROM("Оклад, от", "salary_min", INPUT),
        SALARY_TO("Оклад, до", "salary_max", INPUT),
        TAGS("Теги", null, DROPDOWN_MULTI),
        BUSINESS_UNIT("Бизнес Юнит", "hrpac_business_units_id_c", DROPDOWN_MULTI),
        PROJECT("Проект", "project_id_c", DROPDOWN_MULTI),
        DEPARTMENT("Отдел", "hrpac_departments_id_c", DROPDOWN_MULTI),
        LOCATION("Локация", "hrpac_cities_id_c", DROPDOWN_MULTI),
        DIRECTOR_BU("Директор БЮ/Зам. директора БЮ", "user_id1_c", DROPDOWN_MULTI),
        PROJECT_MANAGER("Директор проекта/Руководитель проекта", "user_id_c", DROPDOWN_MULTI),
        RECRUITER("Рекрутер", "assigned_user_id", DROPDOWN_MULTI),
        ADDITIONAL_RECRUITERS("Дополнительные рекрутеры", "additional_assigned_ids_val", DROPDOWN_MULTI),
        KEY_SKILLS("Ключевые навыки", null, DROPDOWN_MULTI),
        DESIRABLE_SKILLS("Желательные навыки", null, DROPDOWN_MULTI),
        DIFFICULTY_LEVEL("Уровень сложности вакансии", "hrpac_vacancy_difficulty_level_id", DROPDOWN_MULTI),
        ADDED("Добавил", "created_by", DROPDOWN_MULTI),
        DATE_CHANGE_STATUS("Дата смены статуса вакансии", "date_status_modified", DATE),
        VACANCY_NUMBER("Номер вакансии", "vacancy_number", INPUT);

        public final String name;
        private final String dbName;
        private final Field.FieldType type;

        VacancyFiller(String name, String dbName, FieldType type) {
            this.name = name;
            this.dbName = dbName;
            this.type = type;
        }
    }

    @Getter
    public enum CandidateFiller {
        TEMPLATE("Шаблон", null, DROPDOWN_SINGLE),
        NAME_TEMPLATE("Название шаблона", null, INPUT),
        DATE_CREATED("Дата создания", "date_entered", DATE),
        FULL_NAME("Полное имя", "name", INPUT),
        FIRST_NAME("Имя", "first_name", INPUT),
        LAST_NAME("Фамилия", "last_name", INPUT),
        MIDDLE_NAME("Отчество", "middle_name", INPUT),
        AGE_FROM("Возраст, от", null, INPUT),
        AGE_TO("Возраст, до", null, INPUT),
        LOCATION_CANDIDATE("Локация", "city", INPUT),
        ADDED("Добавил", "created_by", DROPDOWN_MULTI),
        TAGS("Теги", null, DROPDOWN_MULTI),
        VACANCY("Вакансия", null, DROPDOWN_MULTI),
        SELECTION_STAGE("Этап подбора", "hrpac_selection_stage_id_c", DROPDOWN_MULTI),
        SOURCE_RESUME("Источник резюме", "hrpac_sources_id_c", DROPDOWN_SINGLE),
        COMMUNICATION("Средства связи", null, INPUT),
        PHONE("Телефон", null, INPUT),
        EMAIL("Почта", "login", INPUT),
        SPECIALITY("Желаемая должность", "specialty", INPUT),
        DESIRED_SALARY_FROM("Желаемая зарплата, от", "salary", INPUT),
        DESIRED_SALARY_TO("Желаемая зарплата, до", "salary", INPUT),
        EXPERIENCE("Опыт работы, лет", "experience", INPUT),
        LAST_WORK("Последнее место работы", "last_work", INPUT),
        LAST_POST("Последняя должность", "last_post", INPUT),
        SKILLS("Навыки", null, DROPDOWN_MULTI),
        NATIONALITY("Гражданство", "nationality", DROPDOWN_MULTI),
        GENDER("Пол", "gender", DROPDOWN_MULTI);

        public final String name;
        private final String dbName;
        private final Field.FieldType type;

        CandidateFiller(String name, String dbName, FieldType type) {
            this.name = name;
            this.dbName = dbName;
            this.type = type;
        }
    }

}
