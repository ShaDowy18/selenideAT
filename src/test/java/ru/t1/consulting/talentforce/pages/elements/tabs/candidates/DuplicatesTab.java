package ru.t1.consulting.talentforce.pages.elements.tabs.candidates;

import io.qameta.allure.Step;
import lombok.Getter;
import ru.t1.consulting.talentforce.pages.elements.Element;

import static com.codeborne.selenide.Condition.text;
import static com.codeborne.selenide.Selenide.$x;

@Getter
public class DuplicatesTab extends Element {

    DuplicateTableInTab duplicateTable = new DuplicateTableInTab();

    public DuplicatesTab() {
        super($x("//div[@id='tab-found_duplicates']"));
    }

    @Step("Проверить заглушку дублей")
    public DuplicatesTab checkAlertDuplicates() {
        $x("//div[contains(@class, 'el-tabs__content')]//p").shouldBe(text("Дублей не найдено"));
        return this;
    }
}
