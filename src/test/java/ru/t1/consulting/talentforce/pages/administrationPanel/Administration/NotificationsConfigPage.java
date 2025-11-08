package ru.t1.consulting.talentforce.pages.administrationPanel.Administration;

import org.openqa.selenium.By;
import ru.t1.consulting.talentforce.pages.BasePage;
import ru.t1.consulting.talentforce.utils.annotation.BackPage;
import ru.t1.consulting.talentforce.utils.annotation.Page;
import ru.t1.consulting.talentforce.utils.annotation.Title;

import java.util.Objects;

import static com.codeborne.selenide.Selenide.$;

@BackPage
@Page(url = "/index.php?module=ConfiguratorCustom&action=EditView&parentModule=HRPAC_NOTIFICATIONS")
@Title(name = "Настройка страницы уведомлений")
public class NotificationsConfigPage extends BasePage {

    public int getStorageTimeOfNotification() {
        return Integer.parseInt(Objects.requireNonNull($(By.name("quantity_of_days")).getValue()));
    }
}