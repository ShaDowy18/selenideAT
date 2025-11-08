package ru.t1.consulting.talentforce.pages.administrationPanel.Administration.RolePages;

import io.qameta.allure.Step;
import ru.t1.consulting.talentforce.pages.administrationPanel.PanelAdministrationPage;
import ru.t1.consulting.talentforce.utils.annotation.Page;
import ru.t1.consulting.talentforce.utils.annotation.Title;

import static com.codeborne.selenide.Selenide.$x;

/**
 * Класс для работы со страницей редактирование роли (редактируется только наименование и описание)
 */
@Title(name = "Редактирование роли")
@Page(url = "/index.php")
public class RoleEditViewPage extends PanelAdministrationPage {

    @Step("Заполнить поле \"Проектная задача\"")
    public RoleEditViewPage inputNameRole(final String name) {
        getFrame();
        editText($x("//input[@name='name']"), name);
        return this;
    }

    @Step("Сохранить роль")
    public RoleDetailViewPage save() {
        $x("//input[@title='Сохранить']").click();
        return new RoleDetailViewPage();
    }
}
