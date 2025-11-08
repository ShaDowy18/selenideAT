package ru.t1.consulting.talentforce.pages.candidates;

import com.codeborne.selenide.SelenideElement;
import io.qameta.allure.Step;
import lombok.Getter;
import ru.t1.consulting.talentforce.pages.BasePage;
import ru.t1.consulting.talentforce.pages.elements.modalwindows.FilterModalWindow;
import ru.t1.consulting.talentforce.pages.elements.modalwindows.SortingModalWindow;
import ru.t1.consulting.talentforce.pages.elements.table.DuplicatesTable;
import ru.t1.consulting.talentforce.utils.annotation.Page;
import ru.t1.consulting.talentforce.utils.annotation.Title;

import static com.codeborne.selenide.Condition.exactText;
import static com.codeborne.selenide.Selenide.$x;


/**
 * Класс для работы со страницей найденных дублей
 */
@Getter
@Page(url = "duplicates")
@Title(name = "Найденные дубли")
public class CandidateDuplicatePage extends BasePage {


    DuplicatesTable duplicatesTable = new DuplicatesTable($x("//div[contains(@class, 'table')]"));
    SelenideElement sortButton = $x("//img[contains(@src,'Descending')]/ancestor::button");
    SelenideElement filterButton = $x("//img[contains(@src,'Filter')]/ancestor::button");
    SelenideElement header = $x("//div[@class='header']");

    @Step("Клик по кнопке \"Сортировка\"")
    public SortingModalWindow clickButtonSorting() {
        sortButton.shouldBe(clickable).click();
        return new SortingModalWindow();
    }

    @Step("Кликнуть по кнопке \"Фильтр\"")
    public FilterModalWindow clickButtonFilter() {
        filterButton.shouldBe(clickable).click();
        return new FilterModalWindow();
    }

    @Step("Проверить заголовок страницы")
    public CandidateDuplicatePage checkHeader() {
        header.$x(".//div[@class='bread-crumbs']").shouldHave(exactText("Найденные дубли"));
        return this;
    }

}
