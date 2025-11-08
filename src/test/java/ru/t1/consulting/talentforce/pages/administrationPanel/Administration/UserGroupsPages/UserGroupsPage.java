package ru.t1.consulting.talentforce.pages.administrationPanel.Administration.UserGroupsPages;


import com.codeborne.selenide.Condition;
import com.codeborne.selenide.Selenide;
import io.qameta.allure.Step;
import ru.t1.consulting.talentforce.pages.administrationPanel.PanelAdministrationPage;
import ru.t1.consulting.talentforce.utils.annotation.BackPage;
import ru.t1.consulting.talentforce.utils.annotation.Page;
import ru.t1.consulting.talentforce.utils.annotation.Title;

import java.util.Arrays;

import static com.codeborne.selenide.Condition.not;
import static com.codeborne.selenide.Selenide.$x;
import static io.qameta.allure.Allure.step;
import static org.assertj.core.api.Assertions.assertThat;

@BackPage
@Title(name = "Управление группами пользователей")
@Page(url = "/index.php?module=SecurityGroups&action=index")
public class UserGroupsPage extends PanelAdministrationPage {

    @Step("Перейти к созданию группы пользователей")
    public UserGroupsEditViewPage createUserGroup() {
        $x("//a[normalize-space(text())='Создать' and @class='btn btn-default']").click();
        return new UserGroupsEditViewPage();
    }

    @Step("Перейти к редактированию группы пользователей")
    public void editUserGroup(String groupName) {
        $x("//tr[.//a[normalize-space(text())='" + groupName + "']]//a[@class='edit-link']").click();
        new UserGroupsEditViewPage();
    }

    public void checkActiveInheritedCheckbox(String groupName) {
        step("Проверить, что группа " + groupName + " не наследуемая", () ->
                $x("//tr[.//a[normalize-space(text())='" + groupName + "']]//input[@class='checkbox']")
                        .shouldHave(Condition.attribute("checked", "true")));
    }

    public UserGroupsPage checkUserGroupVisibility(String groupName, boolean expectedVisibility) {
        step("Проверить, что группа \"" + groupName + (expectedVisibility ? "\" отображается " : "\" не отображается ")
                + "в списке", () ->
                $x("//td[@field='name' and .//*[normalize-space(text())='" + groupName + "']]")
                        .shouldBe(expectedVisibility ? Condition.visible : not(visible)));
        return this;
    }

    @Step("Выбрать группы пользователей для массового действия")
    public UserGroupsPage selectGroups(String... groupNames) {
        Arrays.stream(groupNames).forEach(el ->
                $x("//tr[.//*[normalize-space(text())='" + el + "']]//input[@name='mass[]']")
                        .shouldBe(clickable).click());
        return this;
    }

    @Step("Массово удалить выбранные группы пользователей")
    public UserGroupsPage massDeleteGroups(int numberDeletedGroup) {
        step("Нажать на кнопку \"Массовые действия\" и выбрать \"Удалить\" из выпадающего списка", () -> {
            $x("//*[@class='sugar_action_button' and ./*[@id='delete_listview_top']]")
                    .shouldBe(clickable).click();
            $x("//*[@id='delete_listview_top' and text()='Удалить']").shouldBe(clickable).click();
        });
        step("Проверить текст уведомление и подтвердить действие", () -> {
            assertThat(Selenide.switchTo().alert().getText()).contains("Вы действительно хотите удалить " +
                    numberDeletedGroup + " выбранных записей?");
            Selenide.switchTo().alert().accept();
        });
        return this;
    }

}
