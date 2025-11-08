package ru.t1.consulting.talentforce.pages.elements.modalwindows;

import io.qameta.allure.Step;
import lombok.Getter;
import ru.t1.consulting.talentforce.pages.components.regular.RegularButton;
import ru.t1.consulting.talentforce.pages.elements.fields.DropDownListField;

import java.util.List;

import static ru.t1.consulting.talentforce.pages.elements.fields.Field.FieldType.DROPDOWN_SINGLE;
import static ru.t1.consulting.talentforce.pages.elements.modalwindows.SortingModalWindow.FieldSortName.SORTING;
import static ru.t1.consulting.talentforce.pages.elements.modalwindows.SortingModalWindow.FieldSortName.VALUE;

/**
 * Диалоговое окно "Сортировка" на странице списка
 */
public class SortingModalWindow extends ModalWindow {

    public SortingModalWindow() {
        super("Сортировка");
    }

    /**
     * Клик по кнопке
     */
    @Override
    public SortingModalWindow clickButton(String buttonName) {
        RegularButton.byText(buttonName, getSelf()).click();
        return this;
    }

    /**
     * Проверка значений выпадающего списка
     */
    public SortingModalWindow checkListValues(FieldSortName fieldName, List<String> typeNames) {
        getSelf().$x(String.format(DROPDOWN_SINGLE.getXPath(), fieldName.getName()))
                .scrollIntoView("{block: \"center\"}").shouldBe(clickable);
        new DropDownListField(getSelf(), fieldName.getName()).checkValues(typeNames);
        return this;
    }

    @Step("Установить значения сортировки")
    public SortingModalWindow setSorting(SortField sortField, SortType sortType) {
        new DropDownListField(getSelf(), SORTING.getName()).select(sortField.getName());
        new DropDownListField(getSelf(), VALUE.getName()).select(sortType.getValue());
        return this;
    }

    @Step("Проверка установленных значений")
    public SortingModalWindow checkCurrentValues(SortField sortField, SortType sortType) {
        new DropDownListField(getSelf(), SORTING.getName()).checkCurrentValue(sortField.getName());
        new DropDownListField(getSelf(), VALUE.getName()).checkCurrentValue(sortType.getValue());
        return this;
    }

    /**
     * Проверка кликабельности кнопки
     */
    public SortingModalWindow checkButton(String buttonName, boolean expectedClickable) {
        checkButtonClickable(buttonName, expectedClickable);
        return this;
    }

    @Getter
    public enum FieldSortName {
        SORTING("Сортировка"),
        VALUE("Значение");

        private final String name;

        FieldSortName(String name) {
            this.name = name;
        }
    }

    @Getter
    public enum SortType {
        DESCENDING("По убыванию", "DESC"),
        ASCENDING("По возрастанию", "ASC");

        private final String value;
        private final String dbValue;

        SortType(String value, String dbValue) {
            this.value = value;
            this.dbValue = dbValue;
        }
    }

    @Getter
    public enum SortField {
        DATE_CREATED("Дата создания", "date_entered"),
        //Кандидаты
        LOCATION("Локация", "city"),
        DATE_MODIFIED("Дата изменения", "date_modified"),
        LAST_NAME("Фамилия", "last_name"),
        FIRST_NAME("Имя", "first_name"),
        //Вакансии
        TITLE("Наименование", "name"),
        DATE_CHANGE_VACANCY_STATUS("Дата смены статуса вакансии", "date_status_modified"),
        //Пользователи
        USER("Пользователь", "last_name, ' ', first_name"),
        LOGIN("Логин", "user_name"),
        STATUS("Статус", "status"),
        USER_TYPE("Тип пользователя", "is_admin"),
        //Заявки
        FINAL_DATE("Финальная дата согласования", "coordination_term"),
        AUTHOR("Автор", "created_by"),
        ;


        private final String name;
        private final String dbName;

        SortField(String name, String dbName) {
            this.name = name;
            this.dbName = dbName;
        }
    }


}
