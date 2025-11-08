package ru.t1.consulting.talentforce.pages.elements.modalwindows.vacancy;

import io.qameta.allure.Step;
import ru.t1.consulting.talentforce.pages.elements.modalwindows.ModalWindow;

import static com.codeborne.selenide.Selenide.$x;

public class EditPositionModalWindow extends ModalWindow {

    EditPositionModalWindow() {
        super($x("//div[@role='dialog' and (@aria-label='Открыть позиции' or @aria-label='Отменить позиции')]"));
    }

    @Step("Ввести количество позиций")
    public EditPositionModalWindow inputCount(int count) {
        getSelf().$("input[name=addition_amount]").clear();
        getSelf().$("input[name=addition_amount]").sendKeys(String.valueOf(count));
        return this;
    }
}
