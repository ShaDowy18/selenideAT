package ru.t1.consulting.talentforce.utils.annotation;

import io.qameta.allure.junit5.AllureJunit5;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import ru.t1.consulting.talentforce.utils.extentions.ApiTestExtension;
import ru.t1.consulting.talentforce.utils.extentions.UiTestExtension;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Target({ElementType.METHOD, ElementType.TYPE})
@Retention(RetentionPolicy.RUNTIME)
@Test
@Layer("UI Tests")
@ExtendWith({ApiTestExtension.class, UiTestExtension.class, AllureJunit5.class})
public @interface Ui {
}