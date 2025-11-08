package ru.t1.consulting.talentforce.pages.users;

import com.codeborne.selenide.Condition;
import com.codeborne.selenide.Selenide;
import ru.t1.consulting.talentforce.pages.components.regular.RegularButton;
import ru.t1.consulting.talentforce.utils.annotation.Page;
import ru.t1.consulting.talentforce.utils.annotation.Title;

import java.time.Duration;

import static com.codeborne.selenide.Selenide.$x;

@Title(name = "Дополнительные настройки")
@Page(url = "/users/{0}/edit/additionally")
public class UserAddSettingsPage {

    public UserEditPage clickSave() {
        RegularButton.byText("Сохранить").click();
        Selenide.sleep(1000);
        $x("//*[@class='rotating']").shouldNotBe(Condition.visible, Duration.ofSeconds(30));
        return new UserEditPage();
    }
}
