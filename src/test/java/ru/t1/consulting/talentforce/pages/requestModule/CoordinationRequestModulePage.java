package ru.t1.consulting.talentforce.pages.requestModule;

import com.codeborne.selenide.Condition;
import com.codeborne.selenide.Selenide;
import com.codeborne.selenide.SelenideElement;
import io.qameta.allure.Step;
import ru.t1.consulting.talentforce.pages.BasePage;
import ru.t1.consulting.talentforce.pages.components.regular.RegularButton;
import ru.t1.consulting.talentforce.utils.annotation.Page;
import ru.t1.consulting.talentforce.utils.annotation.Title;

import java.util.ArrayList;
import java.util.Objects;

import static com.codeborne.selenide.Selenide.*;
import static org.assertj.core.api.Assertions.assertThat;

/**
 * Класс для работы со страницей "Заявки"
 */

@Deprecated
@Title(name = "Заявки")
@Page(url = "/oldpage/%2Findex.php%3Fmodule=HRPAC_COORDINATION_REQUESTS&action=index")
public class CoordinationRequestModulePage extends BasePage {

    SelenideElement switchRequireAction = $x("//p[text()='Требуют действия']/following-sibling::div");

    public CoordinationRequestModulePage getRequestFrame() {
        Selenide.switchTo().frame("iframe");
        return this;
    }

    @Step("Проверить отображение кнопки {button}")
    public CoordinationRequestModulePage checkButton(String button) {
        RegularButton.byText(button).checkVisible(true);
        return this;
    }

    @Step("Нажать кнопку {button}")
    public CoordinationRequestModulePage clickButton(String button) {
        RegularButton.byText(button).click();
        return this;
    }

    @Step("Нажать на кнопку + Создать")
    public CoordinationRequestEditPage clickCreateButton() {
        getRequestFrame();
        clickButton("Создать");
        Selenide.switchTo().window(1);
        getFrame();
        return page(CoordinationRequestEditPage.class);
    }

    @Step("Отображать архивные вакансии -  {archive}")
    public CoordinationRequestModulePage setArchive(boolean archive) {
        SelenideElement iconArchive = $x("//button[contains(@class,'button-archive')]");
        if (archive) {
            if ((Objects.requireNonNull(iconArchive.$x(".//*[name()='path']").getAttribute("d"))).contains("M4"))
                iconArchive.click();
        } else if ((Objects.requireNonNull(iconArchive.$x(".//*[name()='path']").getAttribute("d"))).contains("M12")) {
            iconArchive.click();
        }
        return this;
    }

    @Step("Активировать свитчер \"Требуют действия\" - {expectedActivity}")
    public void setSwitchRequireAction(boolean expectedActivity) {
        if (expectedActivity) {
            if (!Objects.requireNonNull(switchRequireAction.getAttribute("class")).contains("is-checked"))
                switchRequireAction.scrollIntoView("{block: \"center\"}").click();
        } else {
            if (Objects.requireNonNull(switchRequireAction.getAttribute("class")).contains("is-checked"))
                switchRequireAction.scrollIntoView("{block: \"center\"}").click();
        }
    }

    @Step("Проверить отображение переключателя \"Требуют действия\"")
    public CoordinationRequestModulePage checkSwitchRequireAction() {
        switchRequireAction.shouldBe(Condition.visible);
        return this;
    }

    @Step("Проверить отображение блока с заявками")
    public void checkRequestList() {
        $x("//div[@class='application-list__items']").shouldBe(Condition.visible);
    }

    @Step("Проверить список значений столбца \"{field.name}\"")
    public void checkListRequestCard() {
        $x("//span[normalize-space(text())='Согласовано']").shouldBe(Condition.visible);
        ArrayList<String> statuses = new ArrayList<>();
        $$x("//div[@class='header__tags']/span[1]").asFixedIterable().forEach(el -> statuses.add(el.getText()));
        assertThat(statuses).contains("Согласовано", "Отклонено", "Отменено");
        assertThat(statuses).doesNotContain("На согласовании", "Черновик", "На доработке");
    }

    @Step("Проверить отображение блока \"Фильтры\"")
    public CoordinationRequestModulePage checkFilterBlock() {
        $x("//div[contains(@class,'filter-frame shadow-lvl-1')]").shouldBe(Condition.visible);
        return this;
    }

    @Step("Открыть карточку заявки")
    public CoordinationRequestViewPage openRequestCard(String requestName) {
        getFrame();
        $x("//div[@class='application']//a[./h3[normalize-space(text())='" + requestName + "']][1]").click();
        return new CoordinationRequestViewPage();
    }
}
