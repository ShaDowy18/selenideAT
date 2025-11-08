package ru.t1.consulting.talentforce.pages.notifications;

import com.codeborne.selenide.CollectionCondition;
import com.codeborne.selenide.Condition;
import com.codeborne.selenide.SelenideElement;
import com.codeborne.selenide.WebElementCondition;
import io.qameta.allure.Step;
import ru.t1.consulting.talentforce.db.model.UserModel;
import ru.t1.consulting.talentforce.pages.BasePage;
import ru.t1.consulting.talentforce.pages.components.regular.RegularButton;
import ru.t1.consulting.talentforce.pages.elements.Element;
import ru.t1.consulting.talentforce.utils.annotation.Page;
import ru.t1.consulting.talentforce.utils.annotation.Title;

import java.util.Objects;

import static com.codeborne.selenide.Condition.not;
import static com.codeborne.selenide.Selenide.$x;
import static com.codeborne.selenide.Selenide.page;
import static io.qameta.allure.Allure.step;

@Title(name = "Уведомления / Настройки уведомлений")
@Page(url = "/notificationsSetting")
public class NotificationSettingsPage extends BasePage {

    String notification = ".//tr[@class='el-table__row' and .//div[@class='notifications-settings-table__title' and normalize-space(text())='%s']]";
    String settingSwitcher = "./td[contains(@class,'%s')]//div[@role='switch']";

    public NotificationSettingsPage checkButton(String buttonName, boolean expectedActivity) {
        RegularButton.byText(buttonName).checkClickable(expectedActivity);
        return this;
    }

    @Step("Нажать на текст Уведомления в навигационной цепочке (для возвращения на страницу уведомлений)")
    public NotificationsPage goToNotificationPage() {
        $x("//p[@class='bread-crumbs__label' and normalize-space(text())='Уведомления']").click();
        return page(NotificationsPage.class);
    }

    @Step("Проверить текст отсутствия настроек")
    public NotificationSettingsPage checkNoNotificationSettings(UserModel user) {
        $x("//div[@class='notifications-list__empty']")
                .shouldHave(Condition.text("Нет настроек уведомлений для пользователя " + user.getLast_name() + " " +
                        user.getFirst_name()));
        return this;
    }

    public void setAllSwitchers(boolean position) {
        step((position ? "Включить" : "Отключить") + " все настройки уведомлений", () ->
                $x("//div[@class='buttons-panel']//button[.//p[normalize-space(text())='" +
                        (position ? "Включить все" : "Отключить все") + "']]").click());
    }

    public CategoryBlock getCategoryBlock(String category) {
        return new CategoryBlock(category);
    }

    public NotificationSettingsPage checkNotificationSettingsCount(String notificationName, boolean expectedVisibility) {
        step("Проверить, что настройка уведомления \"" + notificationName + "\" " + (expectedVisibility ? "отображается" : "не отображается"), () ->
                $x("//tr[@class='el-table__row' and .//div[@class='notifications-settings-table__title' and " +
                        "normalize-space(text())='" + notificationName + "']]")
                        .shouldBe(expectedVisibility ? visible : not(visible)));
        return this;
    }

    public class CategoryBlock extends Element {

        private final String category;

        public CategoryBlock(String category) {
            super($x("//div[@class='notifications-settings-item' and .//div[@class='notifications-settings-item__title' and normalize-space(text())='" + category + "']]"));
            this.category = category;
        }

        @Step("Проверить блок настроек уведомлений категории {this.category}")
        public CategoryBlock checkCategoryArea() {
            getSelf().shouldBe(Condition.visible);
            RegularButton.byText("Включить все", getSelf()).checkClickable(true);
            RegularButton.byText("Отключить все", getSelf()).checkClickable(true);
            getSelf().$$x(".//thead//div[@class='cell']")
                    .shouldHave(CollectionCondition.texts("Уведомление", "Внутри системы", "Уведомление на почту"));
            return this;
        }

        @Step("Проверить настройку уведомлений \"{notificationName}\"")
        public CategoryBlock checkNotificationSettings(String notificationName) {
            SelenideElement notificationSetting = getNotification(notificationName);
            step("Описание процесса", () -> notificationSetting.$x(".//div[@class='notifications-settings-table__subtitle']")
                    .shouldHave(Condition.text("Описание процесса " + notificationName)));
            step("Свитчер системных уведомлений активен", () -> notificationSetting.$x(String.format(settingSwitcher, getSwitcherColumn(SwitcherName.SYSTEM.name)))
                    .shouldBe(Condition.visible, Condition.enabled));
            step("Свитчер уведомлений на почту заблокирован", () -> notificationSetting.$x(String.format(settingSwitcher, getSwitcherColumn(SwitcherName.MAIL.name)))
                    .shouldBe(Condition.visible).$x(".//input").shouldNotBe(Condition.enabled));//для процессов, где в экшенах отсутствует отправка email
            return this;
        }

        public void setAllSwitchers(boolean position) {
            step((position ? "Включить" : "Отключить") + "все настройки уведомлений в категории", () ->
                    RegularButton.byText(position ? "Включить все" : "Отключить все", getSelf())
                            .click());
        }

        public CategoryBlock setSwitcher(String notificationName, SwitcherName switcherName, boolean position) {
            step("Перевести свитчер \"" + switcherName.name + "\" в положение " + position, () -> {
                SelenideElement switcher = getSwitcher(notificationName, switcherName);
                if (position && !Objects.requireNonNull(switcher.getAttribute("class")).contains("is-checked"))
                    switcher.click();
                if (!position && Objects.requireNonNull(switcher.getAttribute("class")).contains("is-checked"))
                    switcher.click();
            });
            return this;
        }

        public CategoryBlock checkSwitcher(String notificationName, SwitcherName switcherName, boolean position) {
            step("Проверить, что положение свитчера \"" + switcherName.name + "\" - " + position, () -> {
                WebElementCondition checked = Condition.attributeMatching("class", ".+is-checked.+");
                getSwitcher(notificationName, switcherName).shouldHave(position ? checked : not(checked));
            });
            return this;
        }

        public SelenideElement getNotification(String notificationName) {
            return getSelf().$x(String.format(notification, notificationName));
        }

        public SelenideElement getSwitcher(String notificationName, SwitcherName switcherName) {
            return getSelf().$x(String.format(notification, notificationName))
                    .$x(String.format(settingSwitcher, getSwitcherColumn(switcherName.name)));
        }

        private String getSwitcherColumn(String switcherName) {
            String[] switcherClass = Objects.requireNonNull(getSelf().$x(".//th[./div[text()='" + switcherName + "']]")
                    .getAttribute("class")).split(" ");
            return switcherClass[0];
        }

        public enum SwitcherName {
            SYSTEM("Внутри системы"),
            MAIL("Уведомление на почту");

            final String name;

            SwitcherName(String name) {
                this.name = name;
            }
        }
    }
}
