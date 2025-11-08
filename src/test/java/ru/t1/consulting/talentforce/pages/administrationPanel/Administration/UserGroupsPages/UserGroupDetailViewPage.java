package ru.t1.consulting.talentforce.pages.administrationPanel.Administration.UserGroupsPages;

import com.codeborne.selenide.Condition;
import com.codeborne.selenide.Selenide;
import io.qameta.allure.Step;
import org.openqa.selenium.By;
import ru.t1.consulting.talentforce.db.model.UserModel;
import ru.t1.consulting.talentforce.pages.administrationPanel.PanelAdministrationPage;
import ru.t1.consulting.talentforce.utils.annotation.BackPage;
import ru.t1.consulting.talentforce.utils.annotation.Page;
import ru.t1.consulting.talentforce.utils.annotation.Title;

import java.util.Objects;

import static com.codeborne.selenide.Selenide.*;
import static io.qameta.allure.Allure.step;
import static org.assertj.core.api.Assertions.assertThat;

@BackPage
@Title(name = "Страница детального просмотра Группы пользователей")
@Page(url = "/index.php?module=SecurityGroups&action=DetailView&record={0}")
public class UserGroupDetailViewPage extends PanelAdministrationPage {

    public UserGroupDetailViewPage checkField(Fields field, String value) {
        step("Проверить, что значение поля " + field.name() + ": " + value, () ->
                $(By.id(field.name())).shouldHave(Condition.text(value)));
        return this;
    }

    @Step("Удалить группу пользователей")
    public UserGroupsPage deleteGroup() {
        step("Нажать кнопку \"Удалить\"", () -> $(By.id("delete_button")).click());
        step("Проверить текст уведомление и подтвердить действие", () -> {
            assertThat(Selenide.switchTo().alert().getText()).contains("Вы действительно хотите удалить эту запись?");
            Selenide.switchTo().alert().accept();
        });
        return page(UserGroupsPage.class);
    }

    @Step("Нажать на кнопку \"Выбрать\" для добавления пользователя в группу")
    public UserGroupDetailViewPage clickAddUserToGroup() {
        if (!Objects.requireNonNull($(By.id("subpanel_users")).getAttribute("class"))
                .contains("panel-body panel-collapse collapse in"))
            $(By.id("whole_subpanel_users")).click();
        step("Нажать кнопку \"Выбрать\"", () -> $(By.id("securitygroups_users_select_button"))
                .shouldBe(Condition.visible).click());
        Selenide.switchTo().window(1);
        return this;
    }

    @Step("Нажать на кнопку \"Выбрать\" (без выбора пользователей)") //в окне выбора пользователей
    public UserGroupDetailViewPage clickChoose() {
        step("Нажать кнопку \"Выбрать\"", () -> $(By.id("MassUpdate_select_button"))
                .shouldBe(Condition.visible).click());
        step("Проверить текст алерта и подтвердить действие", () -> {
            assertThat(Selenide.switchTo().alert().getText())
                    .contains("Пожалуйста, сделайте выбор перед тем, как продолжить.");
            Selenide.switchTo().alert().accept();
        });
        return this;
    }

    public UserGroupDetailViewPage addUserToGroup(UserModel user) {
        step("Выбрать пользователя из списка (при необходимости воспользовавшись поиском)", () -> {
            $(By.id("user_name_advanced")).sendKeys(user.getUser_name());
            $(By.id("search_form_submit")).click();
            $x("//*[text()='" + user.getUser_name() + "']").click();
        });
        Selenide.switchTo().window(0);
        return this;
    }

    @Step("Проверить отображение пользователя в форме просмотра Группы пользователей")
    public void checkVisibilityOfUserInGroup(UserModel user) {
        $x("//tr[ contains(@class,'oddListRow') and .//*[normalize-space(text())='" +
                user.getUser_name() + "']]").shouldBe(Condition.visible);
    }

    public enum Fields {
        name,
        assigned_user_id,
        description,
    }
}
