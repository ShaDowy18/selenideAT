package ru.t1.consulting.talentforce.utils;

import org.sql2o.converters.Converter;

public class BooleanSmallintConverter implements Converter<Boolean> {
    public static Boolean mapSmallintToBoolean(Short smallint) {
        return smallint != null && smallint != 0;
    }

    public static Short mapBooleanToSmallint(Boolean bool) {
        return (short) (bool != null && bool ? 1 : 0);
    }

    @Override
    public Boolean convert(Object val) {
        if (val == null) {
            return null;
        }
        if (val instanceof Short) {
            return ((Short) val) != 0;
        } else if (val instanceof Integer) {
            return ((Integer) val) != 0;
        } else {
            throw new IllegalArgumentException("Невозможно преобразовать значение в Boolean: " + val.getClass());
        }
    }

    @Override
    public Object toDatabaseParam(Boolean val) {
        return val ? (short) 1 : 0;
    }
}
