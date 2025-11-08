package ru.t1.consulting.talentforce.pages.dashboard;

import com.codeborne.selenide.Condition;
import io.qameta.allure.Step;
import ru.t1.consulting.talentforce.pages.HomePage;
import ru.t1.consulting.talentforce.pages.components.regular.RegularButton;
import ru.t1.consulting.talentforce.pages.elements.fields.InputField;

import static com.codeborne.selenide.Selenide.$x;

/**
 * Класс для работы с виджетами на главной странице
 */

public class WidgetEditViewPage extends HomePage {

    InputField headerWidgetField = new InputField("Заголовок виджета");
    InputField webAddressField = new InputField("Адрес веб-сайта");

    @Step("Проверка отображения информации на странице редактирования виджета")
    public WidgetEditViewPage checkEditWebPage() {
        checkBreadCrumbs("Главная", "Добавление веб-страницы");
        RegularButton.byText("Сохранить").checkClickable(true);
        RegularButton.byText("Отменить").checkClickable(true);
        headerWidgetField.checkVisible(true);
        webAddressField.checkVisible(true);
        return this;
    }

    @Step("Очищение полей формы редактирования Веб-страницы")
    public WidgetEditViewPage clearValuesWebPage() {
        headerWidgetField.clear();
        new InputField("Адрес веб-сайта").clear();
        return this;
    }

    @Step("Установка значений в полях виджета")
    public WidgetEditViewPage setValuesWebPage(String widgetName, String widgetURL) {
        headerWidgetField.clearAndInput(widgetName);
        webAddressField.clearAndInput(widgetURL);
        return this;
    }

    @Step("Проверка плейсхолдеров")
    public WidgetEditViewPage checkPlaceholderByWebPageEditView() {
        headerWidgetField.checkPlaceholder("Введите");
        webAddressField.checkPlaceholder("https://");
        return this;
    }

    @Step("Клик по кнопке \"Сохранить\"")
    public HomePage clickSave() {
        RegularButton.byText("Сохранить").click();
        return new HomePage();
    }

    @Step("Клик по кнопке \"Отмена\"")
    public void clickCancelButton() {
        RegularButton.byText("Отменить").click();
        new HomePage();
    }

    @Step("Проверка валидации поля \"Адрес веб-сайта\"")
    public WidgetEditViewPage checkWebAddressRequiredField() {
        clickSave();
        webAddressField.getSelf().shouldHave(Condition.cssValue("border", "1px solid rgb(252, 49, 30)"));
        $x("//div[@class='el-form-item__error']")
                .shouldHave(Condition.text("Введен некорректный URL адрес или отсутствует https протокол"));
        return this;
    }


}