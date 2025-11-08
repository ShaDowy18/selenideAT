package ru.t1.consulting.talentforce.pages.administrationPanel.Administration.RolePages;

import ru.t1.consulting.talentforce.pages.administrationPanel.PanelAdministrationPage;
import ru.t1.consulting.talentforce.pages.elements.table.OldTable;
import ru.t1.consulting.talentforce.utils.annotation.BackPage;
import ru.t1.consulting.talentforce.utils.annotation.Page;
import ru.t1.consulting.talentforce.utils.annotation.Title;

import static com.codeborne.selenide.Selenide.$x;

/**
 * Класс для работы со страницей "Управлениями ролями"
 */

@BackPage
@Title(name = "Управление ролями")
@Page(url = "/index.php?module=ACLRoles&action=index")
public class RoleManagmentPage extends PanelAdministrationPage {

    public OldTable getTable() {
        getFrame();
        return new OldTable();
    }

    public RoleEditViewPage createRole() {
        getFrame();
        $x("//a[normalize-space(text())='Создать' and @class='btn btn-default']").click();
        return new RoleEditViewPage();
    }
}
