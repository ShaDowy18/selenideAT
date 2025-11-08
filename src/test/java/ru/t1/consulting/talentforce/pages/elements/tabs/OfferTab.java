package ru.t1.consulting.talentforce.pages.elements.tabs;

import io.qameta.allure.Step;
import lombok.Getter;
import ru.t1.consulting.talentforce.pages.components.regular.RegularButton;
import ru.t1.consulting.talentforce.pages.elements.Element;
import ru.t1.consulting.talentforce.utils.annotation.Id;
import ru.t1.consulting.talentforce.utils.annotation.Title;

import java.io.File;
import java.util.Arrays;

import static com.codeborne.selenide.Condition.not;
import static com.codeborne.selenide.Condition.text;
import static com.codeborne.selenide.Selenide.$x;

@Id(value = "pane-dynamic_coordination_subpanel")
@Title(name = "Оффер")
public class OfferTab extends Element {

    public OfferTab() {
        super($x("//div[@id='pane-dynamic_coordination_subpanel']"));
    }

    @Step("Проверка кнопки \"Просмотреть оффер\"")
    public OfferTab checkButton() {
        RegularButton.byText("Просмотреть оффер").getSelf().shouldBe(clickable);
        return this;
    }

    @Step("Проверка видимости полей вкладки \"Оффер\"")
    public OfferTab checkPageFields() {
        Arrays.stream(OfferFields.values())
                .toList()
                .forEach(field -> checkFieldVisible(field, true));
        return this;
    }


    @Step("Нажать на кнопку \"Просмотреть оффер\"")
    public File clickButton() {
        return RegularButton.byText("Просмотреть оффер").getSelf().download();
    }

    public String getValue(OfferFields field) {
        return $x(field.xpath).getText().trim();
    }

    @Step("Проверить видимость значения поля \"{field.name}\"")
    public OfferTab checkFieldVisible(OfferFields field, boolean expectedVisible) {
        $x(field.xpath).shouldBe(expectedVisible ? visible : not(visible));
        return this;
    }

    @Step("Поверить значение поля \"{field.name}\"")
    public OfferTab checkValue(OfferFields field, String value) {
        $x(field.xpath).shouldHave(text(value));
        return this;
    }


    @Getter
    public enum OfferFields {
        //Основные данные
        OFFER_DATE("Дата оффера"),
        LAST_NAME("Фамилия"),
        FIRST_NAME("Имя"),
        MIDDLE_NAME("Отчество"),
        CONVERSION("Обращение"),
        LOCATION("Локация"),
        POSITION("Должность кандидата"),
        //Информация о проекте
        PROJECT("Проект"),
        LINE_MANAGER("Линейный руководитель"),
        //Информация об оплате
        SALARY("Заработная плата (Gross)"),
        PROBATION_SALARY("Заработная плата (Gross) на исп. срок"),
        BONUSES("Бонусы"),
        //Оформление
        PROBATION("Испытательный срок"),
        WORKING_HOURS("Режим работы"),
        REGISTRATION_METHOD("Способ оформления"),
        BUSINESS_TRIPS("Командировки"),
        MAIN_TASKS("Основные задачи");

        private final String name;
        private final String xpath;

        OfferFields(String name) {
            this.name = name;
            this.xpath = "//div[normalize-space()='" + name + "']/following::p[@class='column column--right'][1]";
        }
    }

}
