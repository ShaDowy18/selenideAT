package ru.t1.consulting.talentforce.pages.elements.modalwindows.candidates;

import com.codeborne.selenide.Condition;
import io.qameta.allure.Step;
import ru.t1.consulting.talentforce.db.model.CandidateModel;
import ru.t1.consulting.talentforce.db.model.UserModel;
import ru.t1.consulting.talentforce.pages.components.regular.RegularButton;
import ru.t1.consulting.talentforce.pages.elements.modalwindows.ModalWindow;

import static com.codeborne.selenide.Selenide.$x;

public class EventDetailViewModalWindow extends ModalWindow {

    String fields = "//div[normalize-space(text())='%s']//following::div[1]";

    public EventDetailViewModalWindow() {
        super("Встреча");
    }

    @Step("Проверить, что значение поля {fieldName} - {value}")
    public EventDetailViewModalWindow checkField(String fieldName, String value) {
        $x(String.format(fields, fieldName)).shouldHave(Condition.text(value));
        return this;
    }

    @Step("Проверить детальную информацию события {eventName}")
    public EventDetailViewModalWindow checkEvent(String eventName, String dateEvent, CandidateModel candidate, UserModel owner) {
        getSelf().$x(".//h3").shouldHave(Condition.text(eventName));
        checkField("Кандидат", candidate.getName());
        checkField("Дата события", dateEvent);
        checkField("Организатор", owner.getFirst_name());
        return this;
    }

    @Step("Проверить отображение кнопок \"Отменить встречу\" и \"Редактировать встречу\"")
    public void checkButtons(boolean expectedVisibility) {
        RegularButton.byText("Отменить встречу").checkVisible(expectedVisibility);
        RegularButton.byText("Редактировать").checkVisible(expectedVisibility);
    }

    @Step("Нажать на кнопку \"Редактировать встречу\"")
    public void clickEditButton() {
        RegularButton.byText("Редактировать").click();
    }
}
