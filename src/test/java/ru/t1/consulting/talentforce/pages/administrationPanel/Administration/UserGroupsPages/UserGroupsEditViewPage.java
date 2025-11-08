package ru.t1.consulting.talentforce.pages.administrationPanel.Administration.UserGroupsPages;

import com.codeborne.selenide.SelenideElement;
import io.qameta.allure.Step;
import org.openqa.selenium.By;
import ru.t1.consulting.talentforce.pages.administrationPanel.PanelAdministrationPage;
import ru.t1.consulting.talentforce.utils.annotation.BackPage;
import ru.t1.consulting.talentforce.utils.annotation.Page;
import ru.t1.consulting.talentforce.utils.annotation.Title;

import static com.codeborne.selenide.Selenide.$;
import static com.codeborne.selenide.Selenide.$x;

@BackPage
@Title(name = "Редактирование группы пользователей")
@Page(url = "/index.php?module=SecurityGroups&action=EditView&record={0}")
public class UserGroupsEditViewPage extends PanelAdministrationPage {

    @Step("Заполнить поле \"Группа\"")
    public UserGroupsEditViewPage setGroupName(String groupName) {
        $(By.id("name")).clear();
        $(By.id("name")).sendKeys(groupName);
        return this;
    }

    @Step("Заполнить поле \"Описание\"")
    public UserGroupsEditViewPage inputDescription(String value) {
        $(By.id("description")).clear();
        $(By.id("description")).sendKeys(value);
        return this;
    }

    @Step("Заполнить поле \"Ответственный(ая)\"")
    public UserGroupsEditViewPage inputAssigner(String value) {
        $(By.id("assigned_user_name")).clear();
        $(By.id("assigned_user_name")).sendKeys(value);
        $x("//div[@id='EditView_assigned_user_name_results']//li[text()='" + value + "']").click();
        return this;
    }

    @Step("Установить чекбокс \"Не наследуемая\"")
    public UserGroupsEditViewPage setCheckbox(boolean checked) {
        SelenideElement checkbox = $(By.id("noninheritable"));
        if (checked) {
            if (checkbox.getAttribute("checked") == null) {
                checkbox.click();
            }
        } else if (checkbox.getAttribute("checked") != null) {
            checkbox.click();
        }
        return this;
    }
}
