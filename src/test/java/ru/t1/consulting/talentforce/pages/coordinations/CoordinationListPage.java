package ru.t1.consulting.talentforce.pages.coordinations;

import com.codeborne.selenide.Condition;
import com.codeborne.selenide.SelenideElement;
import com.codeborne.selenide.WebElementCondition;
import io.qameta.allure.Step;
import lombok.Getter;
import org.openqa.selenium.Keys;
import ru.t1.consulting.talentforce.pages.BasePage;
import ru.t1.consulting.talentforce.pages.elements.table.CoordinationTable;
import ru.t1.consulting.talentforce.utils.annotation.Page;
import ru.t1.consulting.talentforce.utils.annotation.Title;

import java.util.Objects;

import static com.codeborne.selenide.Condition.*;
import static com.codeborne.selenide.Selenide.$x;

@Title(name = "Согласование")
@Page(url = "/coordination")
public class CoordinationListPage extends BasePage {

    @Getter
    CoordinationTable coordinationTable = new CoordinationTable($x(".//div[contains(@class,'table')]"));
    SelenideElement header = $x("//div[@class='header']");
    SelenideElement searchInput = $x("//input[@name='search' and @placeholder='Наименование']");
    SelenideElement filterButton = $x("//img[contains(@src,'Filter')]/ancestor::button");
    SelenideElement sortButton = $x("//img[contains(@src,'Descending')]/ancestor::button");
    SelenideElement switcher = $x(".//div[@class='header-bottom']//div[@role='switch']");

    @Step("Проверить отображение страницы Согласований")
    public CoordinationListPage checkVisiblePage() {
        header.$x(".//div[@class='bread-crumbs']").shouldHave(exactText(this.getClass().getAnnotation(Title.class).name()));
        searchInput.shouldBe(clickable);
        filterButton.shouldBe(clickable);
        sortButton.shouldBe(clickable);
        return this;
    }

    @Step("Проверить информацию о количестве пользователей")
    public CoordinationListPage checkUserCountInfo(int count) {
        SelenideElement countInfo = header.$x(".//div[@class='secondary-label']");
        countInfo.shouldHave((count > 25) ? text("Показано 25 из " + count) : text("Всего " + count));
        return this;
    }

    @Step("Проверить положение свитчера \"Показать требующие действия\"")
    public CoordinationListPage checkSwitcher(boolean expectedPosition) {
        WebElementCondition condition = Condition.attributeMatching("class", ".*is-checked.*");
        switcher.shouldHave(expectedPosition ? condition : not(condition));
        return this;
    }

    @Step("Перевести свитчер \"Ограничение времени на этапе\" в положение {position}")
    public CoordinationListPage setSwitcher(boolean position) {
        if (position && !Objects.requireNonNull(switcher.getAttribute("class")).contains("is-checked"))
            this.switcher.click();
        if (!position && Objects.requireNonNull(switcher.getAttribute("class")).contains("is-checked"))
            this.switcher.click();
        return this;
    }

    @Step("Выполнить быстрый поиск по наименованию {searchValue}")
    public CoordinationListPage searchCoordination(String searchValue) {
        searchInput.sendKeys(Keys.chord(Keys.CONTROL, "a", Keys.DELETE));
        searchInput.sendKeys(searchValue);
        return this;
    }
}
