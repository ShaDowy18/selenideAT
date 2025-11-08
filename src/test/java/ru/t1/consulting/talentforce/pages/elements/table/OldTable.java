package ru.t1.consulting.talentforce.pages.elements.table;

import com.codeborne.selenide.Selenide;
import com.codeborne.selenide.SelenideElement;
import org.openqa.selenium.Alert;

import static com.codeborne.pdftest.assertj.Assertions.assertThat;
import static com.codeborne.selenide.Condition.not;
import static com.codeborne.selenide.Condition.visible;
import static com.codeborne.selenide.Selenide.$x;
import static io.qameta.allure.Allure.step;
import static ru.t1.consulting.talentforce.pages.BasePage.clickable;

/**
 * Класс для работы со старыми таблицами
 */
public class OldTable {

    private final SelenideElement table = $x("//table[@class='list view table-responsive']");
    private final String recordLocator = ".//td[@field='name' and normalize-space()='%s']";

    /**
     * Проверить присутствие/отсутствие записи в таблице
     */
    public void checkRecord(String recordName, boolean isPresence) {
        step("Проверить " + (isPresence ? "присутствие" : "отсутствие") + " записи \"" + recordName + "\"", () ->
                table.$x(String.format(recordLocator, recordName))
                        .shouldBe(isPresence ? visible : not(visible)));
    }

    /**
     * Установить чек-бокс в выбранное положение для одной записи
     */
    public OldTable selectRecord(String recordName, boolean flag) {
        step("Установить чек-бокс для записи \"" + recordName + "\" в положение " + flag, () ->
                table.$x(String.format(recordLocator, recordName)).$x("./preceding::input[@type='checkbox'][1]").setSelected(flag));
        return this;
    }

    /**
     * Открыть список массовых действий
     */
    public OldTable massAction() {
        step("Открыть список массовых действий", () ->
                table.$x(".//ul[@id='actionLinkTop']//label[text()='Массовые действия']")
                        .shouldBe(clickable)
                        .click());
        return this;
    }

    public OldTable delete(boolean confirm) {
        step("Удалить выбранные записи " + (confirm ? "с подтверждением" : "без подтверждения"), () -> {
            String selectedRecords = $x("(//div[@class='selectedRecords value'])[1]").getText();
            table.$x(".//ul[@class='subnav ddopen']//a[normalize-space()='Удалить']")
                    .shouldBe(clickable)
                    .click();
            Alert alert = Selenide.switchTo().alert();
            assertThat(alert.getText()).contains("Вы действительно хотите удалить " + selectedRecords + " выбранных записей?");
            if (confirm)
                alert.accept();
            else
                alert.dismiss();
        });
        return this;
    }
}
