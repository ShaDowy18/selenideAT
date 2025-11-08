package ru.t1.consulting.talentforce.pages.notifications;

import com.codeborne.selenide.CollectionCondition;
import io.qameta.allure.Step;
import ru.t1.consulting.talentforce.pages.BasePage;
import ru.t1.consulting.talentforce.pages.components.regular.RegularButton;
import ru.t1.consulting.talentforce.pages.elements.Element;
import ru.t1.consulting.talentforce.utils.annotation.Page;
import ru.t1.consulting.talentforce.utils.annotation.Title;

import static com.codeborne.selenide.Condition.not;
import static com.codeborne.selenide.Condition.text;
import static com.codeborne.selenide.Selenide.*;
import static io.qameta.allure.Allure.step;

@Title(name = "Уведомления")
@Page(url = "notifications")
public class NotificationsPage extends BasePage {

    @Step("Проверить отображение кнопки настройки уведомлений")
    public NotificationsPage checkSettingsButton() {
        $x("//button[contains(@class,'without-text') and .//img]").shouldBe(visible, enabled);
        return this;
    }

    @Step("Нажать на кнопку настройки уведомлений")
    public NotificationSettingsPage clickSettingsButton() {
        $x("//button[contains(@class,'without-text') and .//img]").click();
        return page(NotificationSettingsPage.class);
    }

    public NotificationsPage checkReadAllButton(boolean expectedActive, int count) {
        RegularButton.byText("Прочитать все" + (count != 0 ? " (" + count + ")" : "")).checkClickable(expectedActive);
        return this;
    }

    public NotificationsPage clickReadAllButton(int count) {
        RegularButton.byText("Прочитать все (" + count + ")").checkClickable(true).click();
        return this;
    }

    @Step("Проверить текст о периоде хранения уведомлений в истории")
    public NotificationsPage checkMessageAboutStorageTime(int quantityOfDays) {
        $x("//div[@class='notifications-item-empty']")
                .shouldHave(text("Вы просмотрели все уведомления за последние " + quantityOfDays + " дней"));
        return this;
    }

    @Step("Проверить количество уведомлений в списке")
    public NotificationsPage checkNumberOfAllNotifications(int count) {
        $$x("//div[@class='notifications-item-row']").shouldHave(CollectionCondition.size(count));
        return this;
    }

    public NotificationItem getNotification(int number) {
        return new NotificationItem(number);
    }

    public NotificationItem getNotification(String partName, int number) {
        return new NotificationItem(partName, number);
    }

    public static class NotificationItem extends Element {

        public NotificationItem(int number) {
            super($x("(//div[@class='notifications-item-row'])[" + number + "]"));
        }


        public NotificationItem(String partName, int number) {
            super($x("(//div[@class='notifications-item-row' and .//*[contains(text(),'" + partName + "')]])" +
                    "[" + number + "]"));
        }

        @Step("Проверить тултип на кнопке прочтения уведомления")
        public void checkTooltip() {
            getSelf().$x(".//button").hover();
            $x("//div[@role='tooltip' and @x-placement='top']").shouldBe(visible)
                    .shouldHave(text("Отметить прочитанным"));
        }

        public void checkReadOfNotification(boolean read) {
            step("Проверить, что уведомление помечено как " + (read ? "прочитанное" : "непрочитанное"), () ->
                    getSelf().shouldBe(visible).$x(".//button").shouldBe(read ? not(visible) : visible));
        }

        @Step("Проверить уведомление")
        public NotificationItem checkNotification(String text, String time) {
            getSelf().$x(".//div[@class='notifications-item-text']").shouldHave(text(text));
            getSelf().$x(".//div[@class='notifications-item-time']").shouldHave(text(time));
            return this;
        }

        @Step("Перейти по ссылке {linkText} в уведомлении")
        public void goToLink(String linkText) {
            getSelf().$x(".//a[text()='" + linkText + "']").shouldBe(visible).click();
        }
    }
}
