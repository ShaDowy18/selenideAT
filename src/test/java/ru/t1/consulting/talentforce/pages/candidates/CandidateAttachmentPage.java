package ru.t1.consulting.talentforce.pages.candidates;

import com.codeborne.selenide.Selenide;
import com.codeborne.selenide.SelenideElement;
import io.qameta.allure.Step;
import ru.t1.consulting.talentforce.pages.BasePage;
import ru.t1.consulting.talentforce.pages.components.regular.RegularButton;
import ru.t1.consulting.talentforce.pages.elements.modalwindows.FilterModalWindow;
import ru.t1.consulting.talentforce.pages.elements.modalwindows.SortingModalWindow;
import ru.t1.consulting.talentforce.pages.elements.table.VacancyTable;
import ru.t1.consulting.talentforce.utils.annotation.Page;
import ru.t1.consulting.talentforce.utils.annotation.Title;

import java.time.Duration;

import static com.codeborne.selenide.Condition.*;
import static com.codeborne.selenide.Selenide.$x;
import static com.codeborne.selenide.Selenide.page;

@Title(name = "Прикрепление к вакансии")
@Page(url = "candidates/AttachmentPage/{0}")
public class CandidateAttachmentPage extends BasePage {

    RegularButton attachButton = RegularButton.byText("Прикрепить");
    SelenideElement sortButton = $x("//img[contains(@src,'Descending')]/ancestor::button");
    SelenideElement filterButton = $x("//img[contains(@src,'Filter')]/ancestor::button");
    SelenideElement searchInput = $x("//div[@class='attachment']//input[@name='search']");

    public VacancyTable getVacancyTable() {
        return new VacancyTable($x("//div[contains(@class,'table__wrapper attachment__table')]").as("Таблица вакансий").shouldBe(visible, Duration.ofSeconds(15)));
    }

    @Step("Проверить навигационную цепочку")
    public CandidateAttachmentPage checkBreadCrumbs(String... breadCrumb) {
        $x("//div[@class='module-part']//img[contains(@src,'Users')]").shouldBe(visible);
        for (String header : breadCrumb) {
            $x("//*[@class='bread-crumbs']")
                    .shouldHave(text(header));
        }
        return this;
    }

    @Step("Проверить доступность кнопки \"Прикрепить\"")
    public CandidateAttachmentPage checkAttachButton(boolean expectedClickable) {
        attachButton.checkClickable(expectedClickable);
        return this;
    }

    @Step("Проверить доступность кнопки \"Отменить\"")
    public CandidateAttachmentPage checkCancelButton(boolean expectedClickable) {
        RegularButton.byText("Отменить").checkClickable(expectedClickable);
        return this;
    }

    @Step("Проверить доступность поля поиска по Наименованию")
    public CandidateAttachmentPage checkFieldSearchByName() {
        searchInput.shouldBe(clickable).shouldHave(attribute("placeholder", "Наименование"));
        return this;
    }

    @Step("Проверить доступность кнопки \"Фильтр\"")
    public CandidateAttachmentPage checkFilterButton(boolean expectedClickable) {
        filterButton.shouldBe(expectedClickable ? clickable : not(clickable));
        return this;
    }

    @Step("Проверить доступность кнопки \"Сортировка\"")
    public CandidateAttachmentPage checkSortButton(boolean expectedClickable) {
        sortButton.shouldBe(expectedClickable ? clickable : not(clickable));
        return this;
    }

    @Step("Проверить отображение иконки активного фильтра")
    public CandidateAttachmentPage checkActiveFilterIcon(boolean expectedVisible) {
        filterButton.$x("./ancestor::div[@class='button-wrapper']/div[@class='red-circle']")
                .shouldBe(expectedVisible ? visible : not(visible).because("Активность фильтра"));
        return this;
    }

    @Step("Проверить отображение иконки активной сортировки")
    public CandidateAttachmentPage checkActiveSortingIcon(boolean expectedVisible) {
        sortButton.$x("./ancestor::div[@class='button-wrapper']/div[@class='red-circle']")
                .shouldBe(expectedVisible ? visible : not(visible));
        return this;
    }

    @Step("Кликнуть по кнопке \"Фильтр\"")
    public FilterModalWindow clickButtonFilter() {
        filterButton.shouldBe(clickable).click();
        return page(FilterModalWindow.class);
    }

    @Step("Кликнуть по кнопке \"Сортировка\"")
    public SortingModalWindow clickButtonSorting() {
        sortButton.shouldBe(clickable).click();
        return new SortingModalWindow();
    }

    @Step("Проверить отображение таблицы с вакансиями")
    public CandidateAttachmentPage checkVacancyTable() {
        getVacancyTable().getSelf().shouldBe(visible);
        return this;
    }

    @Step("Кликнуть по кнопке \"Прикрепить\"")
    public CandidateViewPage clickAttachButton() {
        attachButton.click();
        return page(CandidateViewPage.class);
    }

    @Step("Кликнуть по кнопке \"Отменить\"")
    public CandidateViewPage clickCancelButton() {
        RegularButton.byText("Отменить").click();
        return page(CandidateViewPage.class);
    }

    @Step("Поиск вакансии по наименованию")
    public CandidateAttachmentPage inputVacancyName(String name) {
        searchInput.sendKeys(name);
        Selenide.sleep(2000);
        return this;
    }

}
