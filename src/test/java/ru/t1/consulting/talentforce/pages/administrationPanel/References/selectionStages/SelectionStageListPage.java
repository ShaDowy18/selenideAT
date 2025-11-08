package ru.t1.consulting.talentforce.pages.administrationPanel.References.selectionStages;

import com.codeborne.selenide.Condition;
import com.codeborne.selenide.SelenideElement;
import ru.t1.consulting.talentforce.pages.BasePage;
import ru.t1.consulting.talentforce.utils.annotation.BackPage;
import ru.t1.consulting.talentforce.utils.annotation.Page;
import ru.t1.consulting.talentforce.utils.annotation.ProxyPage;
import ru.t1.consulting.talentforce.utils.annotation.Title;

import static com.codeborne.selenide.Selenide.$x;

/**
 * Класс для работы со списком этапов подбора
 */

@BackPage
@Title(name = "Этапы подбора")
@Page(url = "/index.php?module=HRPAC_SELECTION_STAGE")
public class SelectionStageListPage extends BasePage {

    SelenideElement createButton = $x("//a[normalize-space(text())='Создать' and @class='btn btn-default']");

    public SelectionStageListPage checkCreateButton() {
        createButton.shouldBe(visible, Condition.enabled);
        return this;
    }

    public SelectionStageEditViewPage goToCreate() {
        createButton.click();
        return new SelectionStageEditViewPage();
    }
}
