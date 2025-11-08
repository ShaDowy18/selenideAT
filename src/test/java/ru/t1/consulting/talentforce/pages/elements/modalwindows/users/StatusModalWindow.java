package ru.t1.consulting.talentforce.pages.elements.modalwindows.users;

import io.qameta.allure.Step;
import ru.t1.consulting.talentforce.pages.elements.fields.DropDownListField;
import ru.t1.consulting.talentforce.pages.elements.modalwindows.ModalWindow;

import java.util.List;

public class StatusModalWindow extends ModalWindow {
    public StatusModalWindow() {
        super("Изменить статус пользователя");
    }

    @Step("Проверить, что отобразился поп-ап \"{this.name}\"")
    public StatusModalWindow checkModalWindow() {
        checkVisible(true);
        new DropDownListField("Статус").checkVisible(true);
        checkButtonVisible("Отменить");
        checkButtonVisible("Изменить");
        return this;
    }

    @Step("Установить статус пользователя \"{status}\"")
    public StatusModalWindow setStatus(String status) {
        new DropDownListField("Статус").select(status);
        return this;
    }

    @Step("Проверить статусы выпадающего списка \"{status}\"")
    public StatusModalWindow checkStatus() {
        new DropDownListField("Статус").checkValues(List.of("Активен", "Неактивен"));
        return this;
    }
}
