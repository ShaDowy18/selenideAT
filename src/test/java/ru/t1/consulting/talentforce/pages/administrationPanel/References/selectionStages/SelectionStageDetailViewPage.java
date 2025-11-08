package ru.t1.consulting.talentforce.pages.administrationPanel.References.selectionStages;

import com.codeborne.selenide.Selenide;
import io.qameta.allure.Step;
import org.openqa.selenium.By;
import ru.t1.consulting.talentforce.pages.BasePage;
import ru.t1.consulting.talentforce.utils.annotation.BackPage;
import ru.t1.consulting.talentforce.utils.annotation.Page;
import ru.t1.consulting.talentforce.utils.annotation.Title;

import static com.codeborne.selenide.Condition.text;
import static com.codeborne.selenide.Selenide.$;
import static com.codeborne.selenide.Selenide.$x;

/**
 * Класс для работы со страницей просмотра "Этапа подбора"
 */

@BackPage
@Title(name = "Карточка этапа подбора")
@Page(url = "/index.php?module=HRPAC_SELECTION_STAGE&action=DetailView&record={0}")
public class SelectionStageDetailViewPage extends BasePage {

    @Step("Перейти в редактирование этапа")
    public SelectionStageEditViewPage goToEditStage() {
        $(By.id("edit_button")).click();
        return new SelectionStageEditViewPage();
    }

    @Step("Удалить этап подбора")
    public SelectionStageListPage deleteStage() {
        $(By.id("delete_button")).click();
        Selenide.switchTo().alert().accept();
        return new SelectionStageListPage();
    }

    @Step("Проверить что значение поля {vacancyFormField.fieldName} - {value}")
    public SelectionStageDetailViewPage checkField(SelectionStageEditViewPage.StageFormField field, String... values) {
        for (String value : values) {
            $x("//div[./*[contains(text(),'" + field.getName() + "')]]/div[@field]")
                    .shouldHave(text(value));
        }
        return this;
    }
}
