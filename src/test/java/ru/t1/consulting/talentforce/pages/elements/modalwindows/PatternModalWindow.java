package ru.t1.consulting.talentforce.pages.elements.modalwindows;

import com.codeborne.selenide.Condition;
import com.codeborne.selenide.SelenideElement;
import io.qameta.allure.Step;
import org.openqa.selenium.By;

import java.time.Duration;

import static com.codeborne.selenide.Selenide.$;
import static com.codeborne.selenide.Selenide.$x;

public class PatternModalWindow extends ModalWindow {

    SelenideElement checkboxSaveAsNew = $x("//label//span[contains(text(),'Сохранить как новый')]/.."); //Чек-бокс "Сохранить как новый"
    SelenideElement checkboxRewrite = $(By.xpath("//label//span[contains(text(),'Перезаписать')]/..")); //Чек-бокс "Перезаписать"
    SelenideElement fieldInputNameFilter = $x("//span[@class='el-dialog__title' and text()='Сохранить фильтр']/following::input[@placeholder='Название']"); //Поле ввода "Наименование фильтра"

    public PatternModalWindow() {
        super("Сохранить фильтр");
    }

    @Step("Сохранить новый шаблон фильтра")
    public void saveNewPatternFilter(final String nameFilter) {
        if (checkboxSaveAsNew.exists())
            checkboxSaveAsNew.click();
        fieldInputNameFilter.clear();
        fieldInputNameFilter.sendKeys(nameFilter);
        clickButton("Сохранить");
        $x("//input[@placeholder='Шаблоны']").shouldHave(Condition.value(nameFilter), Duration.ofSeconds(30));
    }

    @Step("Перезаписать старый шаблон фильтра")
    public void rewriteOldFilterPattern() {
        checkboxRewrite.shouldBe(Condition.visible);
        checkboxRewrite.click();
        clickButton("Сохранить");
        $x("//div[@class='el-loading-mask']").shouldBe(Condition.visible).shouldNotBe(Condition.visible, Duration.ofSeconds(20));
    }
}
