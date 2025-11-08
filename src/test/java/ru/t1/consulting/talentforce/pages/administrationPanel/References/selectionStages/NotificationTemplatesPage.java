package ru.t1.consulting.talentforce.pages.administrationPanel.References.selectionStages;

import com.codeborne.selenide.Condition;
import io.qameta.allure.Step;
import org.openqa.selenium.By;
import ru.t1.consulting.talentforce.pages.BasePage;
import ru.t1.consulting.talentforce.utils.annotation.BackPage;
import ru.t1.consulting.talentforce.utils.annotation.Page;
import ru.t1.consulting.talentforce.utils.annotation.Title;

import java.time.Duration;

import static com.codeborne.selenide.Selenide.$;

@BackPage
@Title(name = "Карточка шаблона уведомления")
@Page(url = "/index.php?module=HRPAC_NOTIFICATIONS_TEMPLATES&action=EditView&record={0}")
public class NotificationTemplatesPage extends BasePage {

    @Step("Нажать сохранить")
    public void clickSave() {
        $(By.id("SAVE")).shouldBe(Condition.enabled).scrollIntoView("{block: \"center\"}").click();
        if ($(By.linkText("Использовать ваши")).is(enabled, Duration.ofSeconds(5)))
            $(By.linkText("Использовать ваши")).click();
    }
}
