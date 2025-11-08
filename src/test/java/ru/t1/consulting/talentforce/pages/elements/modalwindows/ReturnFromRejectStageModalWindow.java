package ru.t1.consulting.talentforce.pages.elements.modalwindows;

import io.qameta.allure.Step;
import ru.t1.consulting.talentforce.pages.elements.fields.TextAreaField;

import java.time.Duration;

import static com.codeborne.selenide.Selenide.$x;

public class ReturnFromRejectStageModalWindow extends ModalWindow {

    @Step("Заполнить поле \"Причина возврата\" и перевести на этап")
    public void fillingReturnReason(String textReason) {
        new TextAreaField("Комментарий").inputText(textReason);
        clickButton("Перевести");
        $x("//div[@class='el-dialog']").shouldNotBe(visible, Duration.ofSeconds(10));
    }

    @Step("Выбор подменю")
    public ReturnFromRejectStageModalWindow chooseSubMenu(String name) {
        $x(".//*[@class='item-content']/p[normalize-space(text())='" + name + "']").click();
        return this;
    }
}
