package ru.t1.consulting.talentforce.pages;

import com.codeborne.selenide.Condition;
import com.codeborne.selenide.Selenide;
import com.codeborne.selenide.SelenideElement;
import com.codeborne.selenide.WebDriverRunner;
import io.qameta.allure.Step;
import ru.t1.consulting.talentforce.pages.components.regular.RegularButton;
import ru.t1.consulting.talentforce.utils.annotation.Id;
import ru.t1.consulting.talentforce.utils.annotation.Title;

import java.time.Duration;
import java.util.Set;

import static com.codeborne.selenide.Condition.text;
import static com.codeborne.selenide.Selenide.*;
import static io.qameta.allure.Allure.step;

/**
 * Класс для работы со страницей отклика кандидата на вакансии
 */

public class CandidateRespondsPage extends BasePage {

    SelenideElement parent = $x("//div[@class='respond-card shadow-level-1 table-panel__respond shadow-level-1']");
    SelenideElement candidateFio = $x("//div[normalize-space(text())='Полное имя']/following-sibling::p"); //ФИО
    SelenideElement sourceResume = $x("//div[@class='vacancy-link__source']"); // Источник резюме


    @Step("Проверить значение поля \"{field.}\"")
    public CandidateRespondsPage checkField(ResponseFields field, String value) {
        field.element.shouldHave(text(value));
        return this;
    }

    @Step("Проверить ФИО отклика")
    public CandidateRespondsPage checkName(String name) {
        candidateFio.shouldHave(text(name));
        return this;
    }

    /**
     * Проверить кликабельность кнопки
     */
    public CandidateRespondsPage checkButton(String buttonName, boolean expectedClickable) {
        RegularButton.byText(buttonName, parent).checkClickable(expectedClickable);
        return this;
    }

    /**
     * Перейти на вкладку
     */
    public <T> T goToTab(Class<T> pageClass) {
        step("Перейти на вкладку \"" + pageClass.getAnnotation(Title.class).name() + "\"", () -> {
            SelenideElement tabElem = parent.$x(".//div[@role='tab' and contains(.,'" + pageClass.getAnnotation(Title.class).name() + "')]");
            tabElem.scrollIntoView(false).click();
            tabElem.shouldHave(Condition.attribute("aria-selected", "true"));
            $x(".//div[@class='el-loading-mask']").shouldNotBe(visible, Duration.ofSeconds(10));
            parent.$x(".//div[@id='" + pageClass.getAnnotation(Id.class).value() + "']").shouldBe(visible, enabled);
        });
        return page(pageClass);
    }

    /**
     * Принятие решение по отклику (принять или отказать)
     */
    public <T> T responseSolution(SolutionButton solutionButton, Class<T> pageClass){
        Set<String> windowsBefore = WebDriverRunner.getWebDriver().getWindowHandles();
        if (solutionButton == SolutionButton.AGREE){
            RegularButton.byText(solutionButton.name).click();
            sleep(3000);
            Set<String> windowsAfter = WebDriverRunner.getWebDriver().getWindowHandles();
            if (windowsAfter.size() > windowsBefore.size()) {
                windowsAfter.removeAll(windowsBefore);
                String newWindow = windowsAfter.iterator().next();
                Selenide.switchTo().window(newWindow);
            }
        } else {
            RegularButton.byText(solutionButton.name).click();
        }
        return page(pageClass);
    }

    public enum ResponseFields {
        FULL_NAME("Полное имя", $x("//div[contains(@class,'column') and normalize-space()='Полное имя']/following::p[1]")),
        LOCATION("Город", $x("//div[contains(@class,'column') and normalize-space()='Город']/following::p[1]")),
        AGE("Возраст", $x("//div[contains(@class,'column') and normalize-space()='Возраст']/following::p[1]")),
        DESIRABLE_POSITION("Желаемая должность", $x("//div[contains(@class,'column') and normalize-space()='Желаемая должность']/following::p[1]")),
        PHONE("Телефон", $x("//div[@class='contact-frame-socials']/p[normalize-space()='Телефон']/following::a[1]")),
        EMAIL("Почта", $x("//div[@class='contact-frame-socials']/p[normalize-space()='Почта']/following::a[1]")),
        ADDED("Добавил", $x("//div[@class='column--left' and normalize-space()='Добавил']/following::div[@class='column--right']")),
        UPDATED("Обновлено", $x("//div[@class='column--left' and normalize-space()='Обновлено']/following::div[@class='column--right']")),
        SOURCE("Источник", $x("//div[@class='column--left' and normalize-space()='Источник']/following::div[@class='column--right']"));

        public final String name;
        public final SelenideElement element;

        ResponseFields(String name, SelenideElement elem) {
            this.name = name;
            this.element = elem;
        }
    }

    public enum SolutionButton {
        AGREE("Принять"),
        REJECT("Отказать");

        public final String name;

        SolutionButton(String name) {
            this.name = name;
        }
    }
}
