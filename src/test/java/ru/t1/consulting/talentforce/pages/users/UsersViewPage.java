package ru.t1.consulting.talentforce.pages.users;

import com.codeborne.selenide.Condition;
import com.codeborne.selenide.SelenideElement;
import io.qameta.allure.Step;
import lombok.Getter;
import ru.t1.consulting.talentforce.db.model.UserModel;
import ru.t1.consulting.talentforce.pages.BasePage;
import ru.t1.consulting.talentforce.pages.components.regular.RegularButton;
import ru.t1.consulting.talentforce.pages.elements.Alert;
import ru.t1.consulting.talentforce.pages.elements.modalwindows.users.PasswordModalWindow;
import ru.t1.consulting.talentforce.pages.elements.table.UserRoleTable;
import ru.t1.consulting.talentforce.pages.elements.tabs.candidates.HistoryTab;
import ru.t1.consulting.talentforce.utils.annotation.Page;
import ru.t1.consulting.talentforce.utils.annotation.Title;

import static com.codeborne.selenide.Condition.not;
import static com.codeborne.selenide.Condition.text;
import static com.codeborne.selenide.Selenide.*;
import static io.qameta.allure.Allure.step;


/**
 * Класс для работы со страницей карточки Кандидата
 */

@Getter
@Page(url = "users/{0}")
@Title(name = "Карточка пользователя")
public class UsersViewPage extends BasePage {

    SelenideElement mainInfo = $x("//div[@class='user-page__main']");
    @Getter
    UserRoleTable roleTable = new UserRoleTable($x("//div[@class='roles-tab']/div[contains(@class, 'table')]"));
    @Getter
    HistoryTab historyTab = new HistoryTab();


    @Step("Проверить \"ФИО\" пользователя")
    public UsersViewPage checkFIO(UserModel user) {
        $("div[class='row-name'] p").shouldBe(Condition.visible).shouldHave(Condition.text(user.getLast_name() + " " + user.getFirst_name()));
        return this;
    }

    @Step("Кликнуть по кнопке \"{nameButton}\"")
    public void clickButton(String nameButton) {
        RegularButton.byText(nameButton).click();
    }

    @Step("Кликнуть по кнопке \"{nameButton}\"")
    public <T> T clickButton(String nameButton, Class<T> nameClass) {
        RegularButton.byText(nameButton).click();
        return page(nameClass);
    }

    @Step("Проверить отображение кнопки \"{nameButton}\", ожидается -  \"{expected}\"")
    public UsersViewPage checkButtonVisible(String nameButton, Boolean expected) {
        RegularButton.byText(nameButton).checkVisible(expected);
        return this;
    }

    @Step("Проверить видимость поля {field} пользователя, ожидается - \"{expected}\"")
    public UsersViewPage checkVisibleField(String field, Boolean expected) {
        mainInfo.$x(".//div[normalize-space(text())='" + field + "']//following::p")
                .shouldHave(expected ? visible : not(visible));
        return this;
    }

    @Step("Проверить поле \"{fieldName}\" пользователя, ожидается = {value}")
    public UsersViewPage checkField(String fieldName, String value) {
        $x("//div[@class='column column--left' and normalize-space(text()) ='" + fieldName + "']/following-sibling::div")
                .shouldBe(Condition.visible).shouldHave(Condition.text(value.isBlank() ? "нет данных" : value));
        return this;
    }

    @Step("Изменить пароль пользователя")
    public void changePassword(String newPassword) {
        RegularButton.byText("Изменить пароль").click();
        new PasswordModalWindow()
                .checkModalWindow()
                .inputText("Новый пароль", newPassword)
                .inputText("Подтвердите пароль", newPassword);
        RegularButton.byText("Изменить").click();
    }

    @Step("Проверить отображение фото пользователя, ожидается - \"{expected}\"")
    public UsersViewPage checkPhoto(UserModel user, Boolean expected) {
        if (expected) $x("//div[@class='avatar row-photo']//span/img").shouldHave(visible);
        else {
            String FI = (user.getLast_name() == null ? "" : String.valueOf(user.getLast_name().charAt(0)))
                    + user.getFirst_name().charAt(0);
            $x("//div[@class='avatar row-photo']").shouldBe(visible).shouldHave(text(FI));
        }
        return this;
    }

    public UsersViewPage checkTab(Tabs tab, Boolean expected) {
        step("Проверить отображение вкладки " + tab.name + ", ожидается " + expected, () ->
                $x("//div[@role='tab' and contains(.,'" + tab.name + "')]").shouldHave(expected ? visible : not(visible))
        );
        return this;
    }

    public UsersViewPage goToTab(Tabs tab) {
        refresh();
        sleep(500);
        step("Перейти во вкладку " + tab.name, () ->
                $x("//div[@role='tab' and contains(.,'" + tab.name + "')]").click());
        return this;
    }

    @Step("Проверить тост c текстом {alertText}")
    public UsersViewPage checkAlert(String alertText) {
        new Alert()
                .checkVisible()
                .checkStatus(true)
                .checkText(alertText);
        return this;
    }

    @Getter
    public enum Tabs {
        ROLES("Роли", "tab-user_roles"),
        HISTORY("История", "tab-audit");

        private final String name;
        @Getter
        private final String id;

        Tabs(String name, String id) {
            this.name = name;
            this.id = id;
        }
    }
}
