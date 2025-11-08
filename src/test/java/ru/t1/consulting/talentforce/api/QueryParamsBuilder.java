package ru.t1.consulting.talentforce.api;

import lombok.Getter;
import ru.t1.consulting.talentforce.api.endpoint.Path.Modules;

import java.util.HashMap;
import java.util.Map;

public class QueryParamsBuilder {
    private final Map<String, Object> map = new HashMap<>();

    /**
     * Терминирующий метод генерации query параметров
     */
    public Map<String, Object> generateParams() {
        return map;
    }

    /**
     * Метод добавляет количество записей на странице
     *
     * @param size количество выводимых страниц
     */
    public QueryParamsBuilder addPageSize(Integer size) {
        map.put("page[size]", size);
        return this;
    }

    /**
     * Метод добавляет номер страницы, который будет передан в ответе
     *
     * @param number номер страницы, который будет передан в ответе
     */
    public QueryParamsBuilder addPageNumber(Integer number) {
        map.put("page[number]", number);
        return this;
    }

    /**
     * Метод добавляет фильтрацию в запрос
     *
     * @param fieldName наименование поля запроса, по которому делаем фильтр
     * @param filter    оператор фильтра (забирать из {@link FilterConditionOperator})
     * @param value     значение поля
     */
    public QueryParamsBuilder addFilter(String fieldName, FilterConditionOperator filter, String value) {
        map.put("filter[" + fieldName + "][" + filter.getOperator() + "]", value);
        return this;
    }

    /**
     * Метод добавляет фильтрацию в запрос
     *
     * @param filter оператор фильтра (забирать из {@link FilterOperator})
     */
    public QueryParamsBuilder addFilter(FilterOperator filter) {
        map.put("filter[operator]", filter.getOperator());
        return this;
    }

    /**
     * Метод добавляет поля, которые необходимо вывести в ответе
     *
     * @param module      модуль сервиса
     * @param fieldValues перечисление полей необходимых в ответе в одну строку через запятую
     */
    public QueryParamsBuilder addFields(Modules module, String fieldValues) {
        map.put("fields[" + module.name() + "]", fieldValues);
        return this;
    }

    @Getter
    public enum FilterConditionOperator {
        EQUALS("EQ"),
        NOT_EQUALS("NEQ"),
        GREATER_THAN("GT"),
        GREATER_THAN_EQUALS("GTE"),
        LESS_THAN("LT"),
        LESS_THAN_EQUALS("LTE");

        private final String operator;

        FilterConditionOperator(String operator) {
            this.operator = operator;
        }
    }

    @Getter
    public enum FilterOperator {
        AND("AND"),
        OR("OR");

        private final String operator;

        FilterOperator(String operator) {
            this.operator = operator;
        }
    }
}
