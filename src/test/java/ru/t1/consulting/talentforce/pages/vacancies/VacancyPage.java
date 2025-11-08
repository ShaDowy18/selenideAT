package ru.t1.consulting.talentforce.pages.vacancies;

import com.codeborne.selenide.SelenideElement;
import io.qameta.allure.Step;
import lombok.Getter;
import org.openqa.selenium.Keys;
import ru.t1.consulting.talentforce.pages.BasePage;
import ru.t1.consulting.talentforce.pages.components.regular.RegularButton;
import ru.t1.consulting.talentforce.pages.elements.modalwindows.FilterModalWindow;
import ru.t1.consulting.talentforce.pages.elements.modalwindows.SortingModalWindow;
import ru.t1.consulting.talentforce.pages.elements.table.VacancyTable;
import ru.t1.consulting.talentforce.utils.annotation.Id;
import ru.t1.consulting.talentforce.utils.annotation.Page;
import ru.t1.consulting.talentforce.utils.annotation.Title;

import static com.codeborne.selenide.Condition.not;
import static com.codeborne.selenide.Condition.text;
import static com.codeborne.selenide.Selenide.$x;
import static com.codeborne.selenide.Selenide.page;

/**
 * Класс для работы со страницей общего списка вакансий
 */

@Getter
@Page(url = "vacancies")
@Title(name = "Вакансии")
@Id(value = "HRPAC_VACANCY")
public class VacancyPage extends BasePage {


    VacancyTable vacancyTable = new VacancyTable($x("//div[@class='table__wrapper vacancy-table shadow-level-1']"));
    SelenideElement header = $x("//div[@class='header']");
    SelenideElement filterButton = $x("//img[contains(@src,'Filter')]/ancestor::button");
    SelenideElement sortingButton = $x("//img[contains(@src,'Descending')]/ancestor::button");
    SelenideElement massSelectButton = $x("//img[contains(@src,'ListCheck')]/ancestor::button");
    SelenideElement massAction = $x("//div[normalize-space()='Действия']/ancestor::button");
    SelenideElement searchInput = $x("//input[@name='search' and @placeholder='Наименование']");


    @Step("Проверка заголовка страницы")
    public VacancyPage checkHeader() {
        header.$x(".//div[@class='bread-crumbs']")
                .shouldHave(text("Вакансии"));
        header.$x(".//img[contains(@src,'Dulitcase')]")
                .shouldBe(visible);
        return this;
    }

    @Step("Проверить запись о количестве вакансий")
    public VacancyPage checkRecordCountVacancies(int count) {
        if (count > 25) {
            header.$x(".//div[@class='secondary-label']").shouldHave(text("Показано 25 из " + count));
            // число 25 берется из Администрирование-Настройка конфигурации
        } else {
            header.$x(".//div[@class='secondary-label']").shouldHave(text("Всего " + count));
        }
        return this;
    }

    @Step("Проверить доступность кнопки \"Фильтр\"")
    public VacancyPage checkButtonFilter(boolean expectedClickable) {
        filterButton.shouldBe(expectedClickable ? clickable : not(clickable));
        return this;
    }

    @Step("Проверить доступность кнопки \"Сортировка\"")
    public VacancyPage checkButtonSorting(boolean expectedClickable) {
        sortingButton.shouldBe(expectedClickable ? clickable : not(clickable));
        return this;
    }

    @Step("Проверить отображение иконки активной сортировки")
    public VacancyPage checkActiveSortingIcon(boolean expectedVisible) {
        sortingButton.$x("./ancestor::div[@class='button-wrapper']/div[@class='red-circle']")
                .shouldBe(expectedVisible ? visible : not(visible));
        return this;
    }

    /**
     * Проверить кликабельность кнопки "Создать вакансию"
     */
    public VacancyPage checkButtonCreateVacancy(boolean expectedClickable) {
        RegularButton.byText("Создать вакансию").checkClickable(expectedClickable);
        return this;
    }

    /**
     * Проверить видимость кнопки "Создать вакансию"
     */
    public VacancyPage checkCreateButtonVisibility(boolean expectedVisibility) {
        RegularButton.byText("Создать вакансию").checkVisible(expectedVisibility);
        return this;
    }

    @Step("Проверить отображение списка вакансий")
    public VacancyPage checkVacancyTable(boolean expectedVisible) {
        getVacancyTable().checkTableVisible(expectedVisible);
        return this;
    }

    @Step("Проверить доступность поля поиска вакансий по имени")
    public VacancyPage checkFieldSearchByVacancyName() {
        searchInput.shouldBe(clickable);
        return this;
    }

    @Step("Проверить отображение иконки активного фильтра")
    public VacancyPage checkActiveFilterIcon(boolean expectedVisible) {
        filterButton.$x("./ancestor::div[@class='button-wrapper']/div[@class='red-circle']")
                .shouldBe(expectedVisible ? visible : not(visible).because("Активность фильтра"));
        return this;
    }

    @Step("Кликнуть по кнопке \"Фильтр\"")
    public FilterModalWindow clickButtonFilter() {
        filterButton.shouldBe(clickable).click();
        return page(FilterModalWindow.class);
    }

    @Step("Кликнуть по кнопке \"Сортировка\"")
    public SortingModalWindow clickButtonSorting() {
        sortingButton.shouldBe(clickable).click();
        return page(SortingModalWindow.class);
    }

    /**
     * Клик по кнопке "Создать вакансию"
     */
    public VacancyEditPage clickButtonCreateVacancy() {
        RegularButton.byText("Создать вакансию").click();
        return page(VacancyEditPage.class);
    }

    @Step("Кликнуть на кнопку массового выбора")
    public VacancyPage clickButtonMassSelect() {
        massSelectButton.shouldBe(clickable).click();
        return this;
    }

    @Step("Проверить видимость кнопки массового выбора")
    public VacancyPage checkButtonMassSelect(boolean expectedVisible) {
        massSelectButton.shouldBe(expectedVisible ? visible : not(visible));
        return this;
    }

    @Step("Кликнуть на кнопку \"Действия\"")
    public VacancyPage clickMassAction() {
        massAction.shouldBe(clickable).click();
        return this;
    }

    @Step("Кликнуть на действие \"{action}\"")
    public <T> T clickAction(String action, Class <T> pageClass) {
        $x("//p[@class='dropdown-el__item-text' and normalize-space()='" + action + "']").click();
        return page(pageClass);
    }

    @Step("Найти вакансию по наименованию")
    public VacancyPage searchVacancyByName(String name) {
        searchInput.sendKeys(Keys.chord(Keys.CONTROL, "a", Keys.DELETE));
        searchInput.sendKeys(name);
        return this;
    }
}
