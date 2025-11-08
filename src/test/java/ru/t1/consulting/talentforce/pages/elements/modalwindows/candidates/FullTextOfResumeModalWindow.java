package ru.t1.consulting.talentforce.pages.elements.modalwindows.candidates;

import com.codeborne.selenide.Condition;
import com.codeborne.selenide.SelenideElement;
import io.qameta.allure.Step;
import ru.t1.consulting.talentforce.pages.elements.modalwindows.ModalWindow;

/**
 * Класс для работы с модальным окном "Полный текст резюме" в карточке кандидата
 */
public class FullTextOfResumeModalWindow extends ModalWindow {
    private final SelenideElement fullTextResume = getSelf().$x(".//div[@class='full-resume']");

    public FullTextOfResumeModalWindow() {
        super("Полный текст резюме");
    }

    @Step("Проверить имя кандидата")
    public FullTextOfResumeModalWindow checkCandidateName(String value, boolean expectedVisibility) {
        if (expectedVisibility) fullTextResume.shouldBe(Condition.visible).shouldHave(Condition.text(value));
        else fullTextResume.shouldNotBe(Condition.visible);
        return this;
    }

    @Step("Проверить ожидаемый оклад кандидата")
    public FullTextOfResumeModalWindow checkSalary(String value, boolean expectedVisibility) {
        if (expectedVisibility) fullTextResume.shouldBe(Condition.visible).shouldHave(Condition.text(value));
        else fullTextResume.shouldNotBe(Condition.visible);
        return this;
    }

    @Step("Проверить контакт кандидата")
    public FullTextOfResumeModalWindow checkCommunicationFromFile(String type, String value, boolean expectedVisibility, String format) {
        if (expectedVisibility)
            fullTextResume.shouldBe(Condition.visible).shouldHave(Condition.text(value));
        else
            fullTextResume.shouldNotBe(Condition.visible);

        return this;
    }


    @Step("Закрыть полный текст резюме")
    public void closeViewFullTextResume() {
        getSelf().$x(".//button[@aria-label='Close']").click();
    }


}
