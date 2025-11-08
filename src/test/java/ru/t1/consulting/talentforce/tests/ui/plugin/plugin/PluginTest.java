package ru.t1.consulting.talentforce.tests.ui.plugin.plugin;

import com.codeborne.selenide.SelenideElement;
import com.codeborne.selenide.WebDriverRunner;
import io.qameta.allure.Step;
import org.openqa.selenium.WebDriver;
import ru.t1.consulting.talentforce.tests.BaseTest;

import static com.codeborne.selenide.Selenide.$;
import static com.codeborne.selenide.Selenide.open;


public class PluginTest extends BaseTest {

//    @FindBy(xpath = "//*[@id=\"devMode\"]")
//    private WebElement devMode;

//    @FindBy(css = "div text()='TechnoServ Consulting HR Assistant' cr-button #id='detailsButton'")
//    private WebElement nameExtension;

    SelenideElement idExtension = $("div #class='section-title' .section-content");

    @Step("Получить id расшиерения при запуске webDriver")
    void goToSettingsExtension(WebDriver webDriver) {
        WebDriverRunner.getWebDriver().switchTo().window(String.valueOf(WebDriverRunner.getWebDriver().getWindowHandles().toArray()[1]));
        open("chrome://extensions/");
//        WebElement devMode = web$(By.cssSelector("cr-toggle"));
//        devMode.click();
        SelenideElement nameExtension = $("div#name.clippable-flex-text");
        nameExtension.click();
        SelenideElement detailButton = $("cr-button#detailsButton");
        detailButton.click();
        SelenideElement idExtension = $("div.section-content");
        idExtension.click();
        String idPlugin = idExtension.getText();
        System.out.println(idPlugin);
    }

    @Step("Переход на страницу plugin Параметры")
    void goPluginOption() {
//        DriverManager.getNewDriver().get("chrome-extension://micebjnghdfomhimphklhlkjclckoljg/options.html");
        //switchTo(webDriver);
        open("chrome-extension://fhhjgfklcfhhghfibkpdkjkakbafolof/options.html");
    }

    @Step("Переход на страницу plugin Вход в систему")
    void goPluginAuth(WebDriver webDriver) {
//        DriverManager.getNewDriver().get("chrome-extension://micebjnghdfomhimphklhlkjclckoljg/login_form.html");
        WebDriverRunner.getWebDriver().switchTo().window(String.valueOf(WebDriverRunner.getWebDriver().getWindowHandles().toArray()[1]));
        open("chrome-extension://fhhjgfklcfhhghfibkpdkjkakbafolof/login_form.html");
    }

    @Step("Переход на рабочую страницу plugin")
    void goPlugin(WebDriver webDriver) {
//        DriverManager.getNewDriver().get("chrome-extension://micebjnghdfomhimphklhlkjclckoljg/_generated_background_page.html");
        WebDriverRunner.getWebDriver().switchTo().window(String.valueOf(WebDriverRunner.getWebDriver().getWindowHandles().toArray()[1]));
        open("chrome-extension://fhhjgfklcfhhghfibkpdkjkakbafolof/_generated_background_page.html");
    }

}
