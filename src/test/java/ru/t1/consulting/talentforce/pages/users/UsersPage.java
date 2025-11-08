package ru.t1.consulting.talentforce.pages.users;

import com.codeborne.selenide.SelenideElement;
import io.qameta.allure.Step;
import lombok.Getter;
import ru.t1.consulting.talentforce.pages.BasePage;
import ru.t1.consulting.talentforce.pages.elements.table.UserTable;
import ru.t1.consulting.talentforce.utils.annotation.Id;
import ru.t1.consulting.talentforce.utils.annotation.Page;
import ru.t1.consulting.talentforce.utils.annotation.Title;

import static com.codeborne.selenide.Condition.not;
import static com.codeborne.selenide.Condition.text;
import static com.codeborne.selenide.Selenide.$x;
import static com.codeborne.selenide.Selenide.page;
import static io.qameta.allure.Allure.step;
import static ru.t1.consulting.talentforce.pages.users.UsersPage.UserListButton.USERS_FILTER;
import static ru.t1.consulting.talentforce.pages.users.UsersPage.UserListButton.USERS_SORTING;

/**
 * Класс для работы со страницей списка пользователей
 */

@Getter
@Page(url = "users")
@Title(name = "Пользователи")
@Id(value = "Users")
public class UsersPage extends BasePage {

    static SelenideElement filterButton = $x("//img[contains(@src,'Filter')]/ancestor::button");
    SelenideElement header = $x("//div[@class='header']");
    SelenideElement sortingButton = $x("//img[contains(@src,'Descending')]/ancestor::button");
    SelenideElement createButton = $x("//img[contains(@src,'Plus')]/ancestor::button");
    UserTable userTable = new UserTable($x("//div[@class='table__wrapper table-wrapper shadow-level-1']"));

    @Step("Проверить заголовок страницы")
    public UsersPage checkHeader() {
        header.$x(".//div[@class='bread-crumbs']")
                .shouldHave(text("Пользователи"));
        header.$x(".//img[contains(@src,'user-icon')]")
                .shouldBe(visible);
        return this;
    }

    @Step("Проверить информацию о количестве пользователей")
    public UsersPage checkUserCountInfo(int count) {
        SelenideElement countInfo = header.$x(".//div[@class='secondary-label']");
        if (count > 25) {
            countInfo.shouldHave(text("Показано 25 из " + count));
            // число 25 берется из Администрирование-Настройка конфигурации
        } else {
            countInfo.shouldHave(text("Всего " + count));
        }
        return this;
    }

    /**
     * Проверить кликабельность кнопки
     */
    public UsersPage checkClickableButton(UserListButton button, boolean expectedClickable) {
        step("кнопка \"" + button.getName() + "\"" + (expectedClickable ? "" : "НЕ") + " кликабельна", () ->
                button.getElement().shouldBe(expectedClickable ? clickable : not(clickable)));
        return this;
    }

    @Step("Проверка видимости кнопки {button.name}")
    public UsersPage checkVisibleButton(UserListButton button, boolean expected) {
        button.getElement().shouldBe(expected ? visible : not(visible));
        return this;
    }

    public <T> T clickButton(UserListButton button, Class<T> pageClass) {
        step("Кликнуть по кнопке \"" + button.getName() + "\"", () ->
                button.getElement().shouldBe(clickable).click());
        return page(pageClass);
    }

    @Step("Проверить отображение иконки активной сортировки")
    public UsersPage checkSortingActivityIcon(boolean expectedVisible) {
        USERS_SORTING.getElement().$x("./ancestor::div[@class='button-wrapper']/div[@class='red-circle']")
                .shouldBe(expectedVisible ? visible : not(visible));
        return this;
    }

    @Step("Проверить отображение иконки активного фильтра")
    public UsersPage checkFilterActivityIcon(boolean expectedVisible) {
        USERS_FILTER.getElement().$x("./ancestor::div[@class='button-wrapper']/div[@class='red-circle']")
                .shouldBe(expectedVisible ? visible : not(visible).because("Активность фильтра"));
        return this;
    }


    @Getter
    public enum UserListButton {
        USERS_FILTER("Фильтры", $x("//img[contains(@src,'Filter')]/ancestor::button")),
        USERS_SORTING("Сортировка", $x("//img[contains(@src,'Descending')]/ancestor::button")),
        USER_CREATE("Создать", $x("//img[contains(@src,'Plus')]/ancestor::button"));

        private final String name;
        private final SelenideElement element;

        UserListButton(String name, SelenideElement element) {
            this.name = name;
            this.element = element;
        }
    }

}
