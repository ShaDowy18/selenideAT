package ru.t1.consulting.talentforce.pages.administrationPanel.Administration;


import com.codeborne.selenide.Condition;
import io.qameta.allure.Step;
import ru.t1.consulting.talentforce.pages.administrationPanel.PanelAdministrationPage;
import ru.t1.consulting.talentforce.utils.annotation.BackPage;
import ru.t1.consulting.talentforce.utils.annotation.Page;
import ru.t1.consulting.talentforce.utils.annotation.Title;

import static com.codeborne.selenide.Selenide.$;
import static com.codeborne.selenide.Selenide.$x;

/**
 * Класс для работы со страницей "Администрирование"
 */

@BackPage
@Title(name = "Администрирование")
@Page(url = "index.php?module=Administration&action=DuplicatesSettings")
public class DuplicateSettingPage extends PanelAdministrationPage {

    @Step("Проверить, что открыта страница Администрирования")
    public DuplicateSettingPage checkAdministrationPageIsOpen() {
        $x("//div[@class='moduleTitle']").shouldHave(Condition.text("Настройки для осуществления процесса поиска дублей кандидатов."));
        return this;
    }

    @Step("Кликнуть чекбокс \"Автоматическое слияние\"")
    public DuplicateSettingPage clickAutoMerge() {
        $("#HRPAC_CANDIDATES_DUPLICATES_AUTOMERGE_ENABLE").click();
        return this;
    }
}
