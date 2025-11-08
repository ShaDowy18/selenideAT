package ru.t1.consulting.talentforce.utils.annotation;

import io.qameta.allure.LabelAnnotation;

import java.lang.annotation.*;

@Documented
@Inherited
@Retention(RetentionPolicy.RUNTIME)
@Target({ElementType.METHOD, ElementType.TYPE})
@LabelAnnotation(name = "Priority")
public @interface Priority {
    PriorityLevel value();
}
