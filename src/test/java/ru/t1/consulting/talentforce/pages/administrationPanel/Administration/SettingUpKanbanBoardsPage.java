package ru.t1.consulting.talentforce.pages.administrationPanel.Administration;

import io.qameta.allure.Step;
import ru.t1.consulting.talentforce.pages.administrationPanel.PanelAdministrationPage;
import ru.t1.consulting.talentforce.utils.annotation.BackPage;
import ru.t1.consulting.talentforce.utils.annotation.Page;
import ru.t1.consulting.talentforce.utils.annotation.Title;

import static com.codeborne.selenide.Selenide.$x;

/**
 * Класс для работы со страницей настройки канбан досок
 */

@BackPage
@Title(name = "Настройки формирования статусов kanban")
@Page(url = "/index.php?module=LKK_CANDIDATE_QUESTIONNAIRE&action=SettingKanban")
public class SettingUpKanbanBoardsPage extends PanelAdministrationPage {

    @Step("Выбор типа \"{type}\" для канбан-доски \"{board}\"")
    public SettingUpKanbanBoardsPage selectBoardTypeValue(String boardName, String boardType) {
        $x("//ul[@class='nav nav-tabs']//a[.='" + boardName + "']").click();
        $x("//label[.='" + boardName + ":']/following::select[@name='value']")
                .as(boardName)
                .selectOptionContainingText(boardType);
        $x("//div[contains(@class,'active')]//input[@value='Сохранить']").click();
        return this;
    }

}
