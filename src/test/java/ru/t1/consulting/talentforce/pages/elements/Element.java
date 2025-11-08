package ru.t1.consulting.talentforce.pages.elements;

import com.codeborne.selenide.SelenideElement;
import lombok.Getter;
import ru.t1.consulting.talentforce.pages.BasePage;


/**
 * Класс родитель для всех элементов
 */
public class Element extends BasePage {
    @Getter
    private final SelenideElement self;
    protected String name;

    public Element(SelenideElement self) {
        this.self = self;
    }
}
