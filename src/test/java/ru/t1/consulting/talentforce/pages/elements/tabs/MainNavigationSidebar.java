package ru.t1.consulting.talentforce.pages.elements.tabs;

import com.codeborne.selenide.Selenide;
import com.codeborne.selenide.SelenideElement;
import io.qameta.allure.Step;
import lombok.NonNull;
import lombok.SneakyThrows;
import org.openqa.selenium.Keys;
import org.openqa.selenium.Point;
import ru.t1.consulting.talentforce.db.model.UserModel;
import ru.t1.consulting.talentforce.pages.GlobalSearchPage;
import ru.t1.consulting.talentforce.pages.elements.Element;
import ru.t1.consulting.talentforce.utils.annotation.Title;

import java.time.Duration;
import java.util.List;
import java.util.Objects;

import static com.codeborne.selenide.Condition.*;
import static com.codeborne.selenide.Selenide.*;
import static io.qameta.allure.Allure.step;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.withinPercentage;

/**
 * Панель главного навигационного меню
 */
public class MainNavigationSidebar extends Element {

    private final String menuProfile = ".//ul[@x-placement]//p[normalize-space()='%s']";
    private final String menuItem = ".//li[(normalize-space(@class)='item') or (normalize-space(@class)='item active')]" +
            "//*[normalize-space()='%s']";
    private final String menuIcon = ".//li[span[normalize-space(text())='%s']]/img";
    private final String extraBlock = ".extraBlock";
    private final String plus = "img[src*='Plus']";
    private final String searchIcon = ".search__icon";
    private final String searchInput = ".//input[@name='search']";

    public MainNavigationSidebar() {
        super($x("//div[contains(@class,'navigation shadow-lvl-2')]"));
    }

    @Step("Скрыть навигационную панель")
    public MainNavigationSidebar hideNavigationSidebar() {
        closeIcon.click();
        sleep(1000);
        return this;
    }

    @Step("Раскрыть главное меню")
    public MainNavigationSidebar openNavigationSidebar() {
        if (Objects.requireNonNull($x("//div[contains(@class,'navigation shadow-lvl-2')]").getAttribute("class")).contains("isClose"))
            $x("//*[@class='company__logo']").hover().click();
        return this;
    }

    /**
     * Перейти к модулю
     */
    public <T> T goToModule(Class<T> pageClass) {
        openNavigationSidebar();
        String pageTitle = pageClass.getAnnotation(Title.class).name();
        step("Перейти к модулю \"" + pageTitle + "\"", () -> {
            SelenideElement menuElem = getSelf().$x(String.format(menuItem, pageTitle))
                    .shouldBe(clickable, Duration.ofSeconds(15)).scrollIntoView(false);
            menuElem.click();
            Selenide.refresh();
            getFrame();
            if (pageTitle.equals("Панель администратора")) {
                switchTo().window(1);
            }
        });
        return page(pageClass);
    }

    public void goToModule(MainModule module) {
        openNavigationSidebar();
        step("Перейти к модулю \"" + module.name + "\"", () ->
                $x(String.format(menuItem, module.name)).shouldBe(clickable).click());
    }

    @Step("Проверить видимость модуля \"{mainModule.name}\"")
    public void checkModuleVisible(MainModule mainModule, boolean expectedVisibility) {
        getSelf().$x(String.format(menuItem, mainModule.name)).as("Название модуля " + mainModule.name)
                .shouldBe(expectedVisibility ? visible : not(visible));
        getSelf().$x(String.format(menuIcon, mainModule.name)).as("Иконка модуля " + mainModule.name)
                .shouldBe(expectedVisibility ? visible : not(visible));
    }

    @Step("Проверить отображение модуля \"Уведомления\"")
    public void checkNotificationModule(int notificationCount) {
        getSelf().$x(".//li[(normalize-space(@class)='item') or (normalize-space(@class)='item active')]//*[contains(text(),'Уведомления')]")
                .shouldHave(exactText((notificationCount != 0) ? "Уведомления (" + notificationCount + ")" : "Уведомления"))
        ;
    }

    @Step("Проверить иконку новых уведомлений")
    public void checkNewNotificationIcon(boolean newNotification) {
        $x("//li//*[@fill='#0075DB']").shouldBe(newNotification ? visible : not(visible));
    }

    @Step("Проверить видимость модулей, ожидается : {expectedVisibility}")
    public MainNavigationSidebar checkModulesVisible(List<MainModule> mainModules, boolean expectedVisibility) {
        mainModules.forEach(mainModule -> checkModuleVisible(mainModule, expectedVisibility));
        return this;
    }

    @Step("Проверить видимость строки поиска")
    public MainNavigationSidebar checkSearchInputVisible(boolean sidebarOpened) {
        getSelf().$(searchIcon).shouldBe(sidebarOpened ? not(visible) : visible);
        getSelf().$x(searchInput).shouldBe(sidebarOpened ? visible : not(visible));
        return this;
    }

    @Step("Иконка \"Плюс\", строка и знак поиска расположены в одном блоке")
    public MainNavigationSidebar checkExtraBlockItems() {
        getSelf().$(extraBlock).$(searchIcon).shouldBe(exist);
        getSelf().$(extraBlock).$x(searchInput).shouldBe(exist);
        getSelf().$(extraBlock).$(plus).shouldBe(exist);
        return this;
    }

    @Step("Проверить расположение иконок поиска и плюса с открытым главным меню")
    public MainNavigationSidebar checkExtraBlockIconsLocation(boolean sidebarOpened) {
        Point plusLocation = getSelf().$(extraBlock).$(plus).getLocation();
        Point searchIconLocation = getSelf().$(extraBlock).$(searchIcon).getLocation();
        Point searchFieldLocation = getSelf().$(extraBlock).$x(searchInput).getLocation();
        if (sidebarOpened) assertThat(plusLocation.y).isCloseTo(searchFieldLocation.y, withinPercentage(2));
        else assertThat(searchIconLocation.y - plusLocation.y).isCloseTo(40, withinPercentage(2));
        $(".avatar").scrollIntoView(true);
        assertThat(plusLocation).isEqualTo(getSelf().$(extraBlock).$(plus).getLocation());
        return this;
    }

    @Step("Проверить модуль \"{mainModule.name}\"")
    public void checkModuleOpened(MainModule mainModule) {
        openNavigationSidebar().goToModule(mainModule);
        checkModulePageOpened(mainModule);
    }

    @Step("Открыть меню пользователя")
    public MainNavigationSidebar openProfileMenu() {
        getSelf().hover()
                .$x(".//div[contains(@class, 'profile__menu')]")
                .shouldBe(clickable)
                .scrollIntoView(true)
                .click();
        return this;
    }

    @Step("Кликнуть на пункт меню пользователя \"{menuOption}\"")
    public void clickUserMenuOption(UserMenu menuOption) {
        $x(String.format(menuProfile, menuOption.name)).shouldBe(clickable).click();
    }

    @SneakyThrows
    public <T> T goToUserMenuOption(Class<T> profileMenuPages) {
        String pageTitle = profileMenuPages.getAnnotation(Title.class).name();
        step("Кликнуть на меню профиля \"" + pageTitle + "\"", () -> {
            $x(String.format(menuProfile, pageTitle)).shouldBe(clickable).click();
            hideNavigationSidebar();
        });
        return profileMenuPages.getConstructor().newInstance();
    }

    @Step("Выйти из системы")
    public void logOut() {
        openProfileMenu();
        clickUserMenuOption(UserMenu.LOG_OUT);
    }

    @Step("Осуществить поиск из бокового меню")
    public GlobalSearchPage search(String searchValue) {
        getSelf().$x(searchInput).setValue(searchValue).sendKeys(Keys.ENTER);
        return new GlobalSearchPage();
    }

    @Step("Проверить имя пользователя в боковом меню")
    public void checkUserFirstName(@NonNull UserModel user) {
        getSelf().$x(".//div[@class='profile__info--text']").shouldHave(text(user.getFirst_name()));
    }


    public enum MainModule {
        DASHBOARD("Дашборд"),
        COORDINATIONS("Согласования"),
        REQUESTS("Заявки"),
        VACANCIES("Вакансии"),
        CANDIDATES("Кандидаты"),
        CALENDAR("Календарь"),
        REPORTS("Отчеты"),
        //        CHAT_BOT("Чат-бот"),
        CANDIDATES_VERIFICATION("Проверка кандидатов"),
        USERS("Пользователи"),
        ADMINISTRATOR_PANEL("Панель администратора"),
        TECH_SUPPORT("Тех. поддержка"),
        NOTIFICATIONS("Уведомления");

        public final String name;

        MainModule(String name) {
            this.name = name;
        }
    }

    public enum UserMenu {
        PROFILE("Профиль"),
        SUPPORT("Тех. поддержка"),
        REFERENCE("Справка"),
        LOG_OUT("Выйти из системы");

        public final String name;

        UserMenu(String name) {
            this.name = name;
        }
    }
}
