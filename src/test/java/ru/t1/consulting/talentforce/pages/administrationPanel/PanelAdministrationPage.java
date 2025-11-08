package ru.t1.consulting.talentforce.pages.administrationPanel;

import com.codeborne.selenide.*;
import io.qameta.allure.Step;
import org.openqa.selenium.By;
import ru.t1.consulting.talentforce.config.TestConfig;
import ru.t1.consulting.talentforce.pages.BasePage;
import ru.t1.consulting.talentforce.utils.annotation.BackPage;
import ru.t1.consulting.talentforce.utils.annotation.Page;
import ru.t1.consulting.talentforce.utils.annotation.Title;

import java.util.List;

import static com.codeborne.selenide.Selenide.*;
import static io.qameta.allure.Allure.step;

/**
 * Класс для работы со страницей "Панель администрирования"
 */
@Title(name = "Панель администратора")
@Page(url = "/index.php?module=Home&action=instruments&page=catalogs")
@BackPage
public class PanelAdministrationPage extends BasePage {

    SelenideElement globalLinks = $x("//div[contains(@class,'profile-dropdown')]");
    SelenideElement logOutLink = $x("//ul[contains(@class, 'control-menu')]//a[text()='Выход']");

    @Step("Выйти из профиля")
    public void logOut() {
        globalLinks.hover();
        logOutLink.click();
    }

    @Step("Сохранить изменения")
    public PanelAdministrationPage clickSave() {
        $x("(//input[contains(@value, 'Сохранить')])[1]").hover().click();
        Selenide.sleep(1000);
        return this;
    }

    public void checkAdminPageOpened(List<AdminTab> availableAdminTabs) {
        step("Страница \"Панель администратора\" открыта", () -> {
            step("разделы Панели администратора присутствуют на странице", () -> {
                for (AdminTab adminTab : availableAdminTabs) checkModule(adminTab, true);
            });
            step("отображается контент текущего раздела", () -> $(By.id("pagecontent")).shouldBe(visible));
            step("в новой вкладке адрес бэк-стенда", () ->
                    WebDriverRunner.getWebDriver().getCurrentUrl().startsWith(TestConfig.config.urlBack()));
        });

    }

    public PanelAdministrationPage checkModule(AdminTab adminTab, boolean expectedVisibility) {
        step("Проверить, что модуль Панели администратора \"" + adminTab.name + "\" " +
                (expectedVisibility ? "отображается" : "не отображается"), () -> {
            if (expectedVisibility) {
                $$(".main-menu>li").shouldHave(CollectionCondition
                        .containExactTextsCaseSensitive(adminTab.name));
            }
        });
        return this;
    }

    @Step("Проверить отображение информационного сообщение об отсутствии доступа к странице администрирования")
    public void checkNoAccessToAdminPage() {
        $x("//p[@class='error']").shouldHave(Condition.text("У Вас нет доступа к данной странице. " +
                "Свяжитесь с вашим системным администратором для получения соответствующих прав."));
    }


    public enum AdminTab {
        ADMINISTRATION("Администрирование"),
        REFERENCE("Справочники"),
        PROCESSES("Процессы"),
        COLLECT_DATA("Модуль сбора данных"),
        RULES("Правила"),
        CANDIDATES_VERIFICATION_ADMIN("Проверка кандидатов");

        public final String name;

        AdminTab(String name) {
            this.name = name;
        }
    }


}
