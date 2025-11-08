package ru.t1.consulting.talentforce.pages.coordinations;

import com.codeborne.selenide.SelenideElement;
import io.qameta.allure.Step;
import lombok.Getter;
import ru.t1.consulting.talentforce.pages.components.regular.RegularButton;
import ru.t1.consulting.talentforce.pages.elements.modalwindows.FilterModalWindow;
import ru.t1.consulting.talentforce.pages.elements.modalwindows.SortingModalWindow;
import ru.t1.consulting.talentforce.pages.elements.table.RequestsTable;
import ru.t1.consulting.talentforce.utils.annotation.Page;
import ru.t1.consulting.talentforce.utils.annotation.Title;

import java.util.Objects;

import static com.codeborne.selenide.Condition.*;
import static com.codeborne.selenide.Selenide.$x;
import static com.codeborne.selenide.Selenide.page;

@Title(name = "Заявки")
@Page(url = "/coordination_request")
public class RequestsListPage extends CoordinationListPage {

    @Getter
    RequestsTable requestsTable = new RequestsTable($x(".//div[contains(@class,'table')]"));
    SelenideElement header = $x("//div[@class='header']");
    SelenideElement searchInput = $x("//input[@name='search' and @placeholder='Наименование']");
    SelenideElement filterButton = $x("//img[contains(@src,'Filter')]/ancestor::button");
    SelenideElement sortButton = $x("//img[contains(@src,'Descending')]/ancestor::button");
    RegularButton createButton = RegularButton.byText("Создать заявку");

    @Step("Проверить отображение страницы Согласований")
    public RequestsListPage checkVisiblePage() {
        header.$x(".//div[@class='bread-crumbs']").shouldHave(exactText(this.getClass().getAnnotation(Title.class).name()));
        checkVisiblePage(true);
        return this;
    }

    @Step("Проверить отображение страницы Согласований")
    public RequestsListPage checkVisiblePage(boolean expected) {
        header.$x(".//div[@class='bread-crumbs']").shouldHave(exactText(this.getClass().getAnnotation(Title.class).name()));
        createButton.checkClickable(expected);
        searchInput.shouldBe(expected ? clickable : not(visible));
        filterButton.shouldBe(expected ? clickable : not(visible));
        sortButton.shouldBe(expected ? clickable : not(visible));
        return this;
    }

    @Step("Нажать на кнопку + Создать")
    public RequestEditPage clickCreateButton() {
        createButton.click();
        return page(RequestEditPage.class);
    }

    @Step("Проверить видимость кнопки создания заявки")
    public RequestsListPage checkCreatingButtonVisible(boolean expectedVisible) {
        createButton.checkVisible(expectedVisible);
        return this;
    }

    @Step("Проверить информацию о количестве заявок")
    public RequestsListPage checkRequestCount(int count) {
        SelenideElement countInfo = header.$x(".//div[@class='secondary-label']");
        countInfo.shouldHave((count > 25) ? text("Показано 25 из " + count) : text("Всего " + count));
        return this;
    }

    @Step("Перевести свитчер \"Ограничение времени на этапе\" в положение {position}")
    public RequestsListPage setSwitcher(boolean position) {
        if (position && !Objects.requireNonNull(switcher.getAttribute("class")).contains("is-checked"))
            this.switcher.click();
        if (!position && Objects.requireNonNull(switcher.getAttribute("class")).contains("is-checked"))
            this.switcher.click();
        return this;
    }

    @Step("Клик по кнопке \"Сортировка\"")
    public SortingModalWindow clickButtonSorting() {
        sortButton.shouldBe(clickable).click();
        return new SortingModalWindow();
    }

    @Step("Проверить отображение иконки активной сортировки")
    public RequestsListPage checkActiveSortingIcon(boolean expectedVisible) {
        sortButton.$x("./ancestor::div[@class='button-wrapper']/div[@class='red-circle']")
                .shouldBe(expectedVisible ? visible : not(visible));
        return this;
    }

    @Step("Кликнуть по кнопке \"Фильтр\"")
    public FilterModalWindow clickButtonFilter() {
        filterButton.click();
        return page(FilterModalWindow.class);
    }

    @Step("Проверить отображение иконки активного фильтра")
    public RequestsListPage checkFilterActivityIcon(boolean expectedVisible) {
        filterButton.$x("./ancestor::div[@class='button-wrapper']/div[@class='red-circle']")
                .shouldBe(expectedVisible ? visible : not(visible).because("Активность фильтра"));
        return this;
    }

}
