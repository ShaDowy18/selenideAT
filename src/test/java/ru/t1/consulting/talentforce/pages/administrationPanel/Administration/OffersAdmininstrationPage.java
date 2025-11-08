package ru.t1.consulting.talentforce.pages.administrationPanel.Administration;

import com.codeborne.selenide.Selenide;
import io.qameta.allure.Step;
import org.openqa.selenium.By;
import ru.t1.consulting.talentforce.pages.administrationPanel.PanelAdministrationPage;
import ru.t1.consulting.talentforce.utils.annotation.Page;
import ru.t1.consulting.talentforce.utils.annotation.ProxyPage;
import ru.t1.consulting.talentforce.utils.annotation.Title;

import static com.codeborne.selenide.Selenide.$;
import static com.codeborne.selenide.Selenide.$x;

/**
 * Класс для работы с настройкой "Оффера"
 */

@ProxyPage
@Title(name = "Оффер")
@Page(url = "/index.php?module=HRPAC_OFFERS_TEMPLATES&action=EditView")
public class OffersAdmininstrationPage extends PanelAdministrationPage {

    @Step("Установить шаблон по умолчанию")
    public OffersAdmininstrationPage setDefaultTemplate(String offerName) {
        $(By.id("btn_templates_default_name")).click();
        Selenide.switchTo().window(1);
        $x("//a[text()='" + offerName + "']").click();
        Selenide.switchTo().window(0);
        $x("//input[contains(@value, 'Сохранить')]").click();
        Selenide.sleep(1000);
        return this;
    }
}
