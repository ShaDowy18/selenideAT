package ru.t1.consulting.talentforce.pages.candidates;

import com.codeborne.selenide.CollectionCondition;
import com.codeborne.selenide.SelenideElement;
import io.qameta.allure.Step;
import lombok.Getter;
import org.openqa.selenium.Keys;
import ru.t1.consulting.talentforce.pages.BasePage;
import ru.t1.consulting.talentforce.pages.elements.modalwindows.FilterModalWindow;
import ru.t1.consulting.talentforce.pages.elements.modalwindows.SortingModalWindow;
import ru.t1.consulting.talentforce.pages.elements.modalwindows.candidates.ExportResumeModalWindow;
import ru.t1.consulting.talentforce.pages.elements.modalwindows.candidates.ImportingCandidateModalWindow;
import ru.t1.consulting.talentforce.pages.elements.modalwindows.candidates.SavingResumeModalWindow;
import ru.t1.consulting.talentforce.pages.elements.table.CandidateTable;
import ru.t1.consulting.talentforce.utils.annotation.Id;
import ru.t1.consulting.talentforce.utils.annotation.Page;
import ru.t1.consulting.talentforce.utils.annotation.Title;

import static com.codeborne.selenide.Condition.*;
import static com.codeborne.selenide.Selenide.*;
import static io.qameta.allure.Allure.step;


/**
 * Класс для работы со страницей общего списка кандидатов
 */
@Getter
@Page(url = "candidates")
@Id(value = "HRPAC_CANDIDATES")
@Title(name = "Кандидаты")
public class CandidatePage extends BasePage {


    CandidateTable candidateTable = new CandidateTable($x("//div[@class='table']"));
    SelenideElement searchInput = $x("//input[@name='search' and @placeholder='ФИО']");
    SelenideElement massSelectButton = $x("//img[contains(@src,'ListCheck')]/ancestor::button");
    SelenideElement sortButton = $x("//img[contains(@src,'Descending')]/ancestor::button");
    SelenideElement filterButton = $x("//img[contains(@src,'Filter')]/ancestor::button");
    SelenideElement addCandidateButton = $x("//span[normalize-space()='Добавить кандидата']");
    SelenideElement duplicatesButton = $x("//span//img[contains(@src,'Duplicate')]");
    SelenideElement header = $x("//div[@class='header']");
    SelenideElement massAction = $x("//span[@role='button' and normalize-space()='Действия']");

    @Step("Найти кандидата по ФИО")
    public CandidatePage searchCandidateByFio(String name) {
        searchInput.sendKeys(Keys.chord(Keys.CONTROL, "a", Keys.DELETE));
        searchInput.sendKeys(name);
        return this;
    }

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

    @Step("Кликнуть по кнопке \"Добавить кандидата\"")
    public CandidatePage clickAddCandidateButton() {
        addCandidateButton.shouldBe(clickable).click();
        return this;
    }

    @Step("Перейти к созданию кандитата")
    public CandidateEditPage addCandidateManual() {
        clickAddCandidateButton();
        $x("//div[@class='dropdown-el__item']/p[normalize-space()='Создать вручную']")
                .shouldBe(clickable).click();
        return page(CandidateEditPage.class);
    }

    @Step("Перейти к импорту кандидата(-ов)")
    public ImportingCandidateModalWindow addCandidateImport() {
        clickAddCandidateButton();
        $x("//div[@class='dropdown-el__item']/p[normalize-space()='Импортировать']")
                .shouldBe(clickable).click();
        return page(ImportingCandidateModalWindow.class);
    }

    @Step("Проверить выпадающий список")
    public void checkDropDownListCreation() {
        $$x("//ul[contains(@style,'position')]//li[@class='el-dropdown-menu__item']")
                .shouldHave(CollectionCondition.texts("Создать вручную", "Импортировать"));
    }

    @Step("Кликнуть по кнопке \"Массовый выбор\"")
    public CandidateTable clickMassSelectButton() {
        massSelectButton.shouldBe(clickable).click();
        return candidateTable;
    }

    @Step("Проверить отображение кнопки \"Массовый выбор\"")
    public void checkMassActionButton(boolean expectedVisibility) {
        massSelectButton.shouldBe(expectedVisibility ? visible : not(visible));
    }

    @Step("Кликнуть по кнопке \"Действия\"")
    public CandidatePage clickMassActionButton() {
        massAction.shouldBe(clickable).click();
        return this;
    }

    @Step("Проверить видимость массового действия")
    public void checkVisibilityMassAction(String action, boolean expectedVisibility) {
        $x("//p[@class='dropdown-el__item-text' and normalize-space()='" + action + "']").shouldBe(expectedVisibility ? visible : not(visible));
    }

    @Step("Кликнуть по кнопке \"Экспорт резюме в XLS\"")
    public ExportResumeModalWindow massExportResume() {
        clickMassActionButton();
        $x("//p[@class='dropdown-el__item-text' and normalize-space()='Экспорт резюме в XLS']")
                .shouldBe(clickable).click();
        return new ExportResumeModalWindow();
    }

    @Step("Кликнуть по кнопке \"Сохранить резюме\"")
    public SavingResumeModalWindow massSavingResume() {
        clickMassActionButton();
        $x("//p[@class='dropdown-el__item-text' and normalize-space()='Сохранить резюме']")
                .shouldBe(clickable).click();
        return new SavingResumeModalWindow();
    }

    @Step("Проверить отображение списка кандидатов")
    public CandidatePage checkCandidateTable(boolean expectedVisible) {
        getCandidateTable().checkTableVisible(expectedVisible);
        return this;
    }

    @Step("Проверить доступность поля поиска по ФИО")
    public CandidatePage checkFieldSearchByFIO() {
        searchInput.shouldBe(clickable);
        return this;
    }

    @Step("Проверить кликабельность кнопки \"Массовые действия\"")
    public CandidatePage checkButtonMassAction(boolean expectedClickable) {
        massSelectButton.shouldBe(expectedClickable ? clickable : not(clickable));
        return this;
    }

    @Step("Проверить кликабельность кнопки \"Сортировка\"")
    public CandidatePage checkButtonSort(boolean expectedClickable) {
        sortButton.shouldBe(expectedClickable ? clickable : not(clickable));
        return this;
    }

    @Step("Проверить кликабельность кнопки \"Фильтр\"")
    public CandidatePage checkButtonFilter(boolean expectedClickable) {
        filterButton.shouldBe(expectedClickable ? clickable : not(clickable));
        return this;
    }

    @Step("Проверить кликабельность кнопки \"Добавить кандидата\"")
    public CandidatePage checkButtonAddCandidate(boolean expectedClickable) {
        addCandidateButton.shouldBe(expectedClickable ? visible : not(visible));
        return this;
    }

    @Step("Проверить заголовок страницы")
    public CandidatePage checkHeader() {
        step("Навигационная цепочка \"Кандидаты\"", () ->
                header.$x(".//div[@class='bread-crumbs']").shouldHave(exactText("Кандидаты")));
        step("Иконка людей", () ->
                header.$x(".//img[contains(@src,'Users')]").shouldBe(visible));
        return this;
    }

    @Step("Проверить информации об общем количестве кандидатов")
    public CandidatePage checkCandidatesCountInformation(int totalCount) {
        if (totalCount > 25) {
            header.$x(".//div[@class='secondary-label']")
                    .shouldHave(text("Показано 25 из " + totalCount));
        } else {
            header.$x(".//div[@class='secondary-label']")
                    .shouldHave(text("Всего " + totalCount));
        }
        return this;
    }

    @Step("Проверить отображение иконки активной сортировки")
    public CandidatePage checkActiveSortingIcon(boolean expectedVisible) {
        sortButton.$x("./ancestor::div[@class='button-wrapper']/div[@class='red-circle']")
                .shouldBe(expectedVisible ? visible : not(visible));
        return this;
    }

    @Step("Проверить отображение иконки активного фильтра")
    public CandidatePage checkActiveFilterIcon(boolean expectedVisible) {
        filterButton.$x("./ancestor::div[@class='button-wrapper']/div[@class='red-circle']")
                .shouldBe(expectedVisible ? visible : not(visible).because("Активность фильтра"));
        return this;
    }

    @Step("Проверить отображение кнопки дублей")
    public CandidatePage checkDuplicatesButton(boolean expectedVisible) {
        duplicatesButton.shouldBe(expectedVisible ? visible : not(visible));
        return this;
    }

    @Step("Перейти к найденным дублям")
    public CandidateDuplicatePage openDuplicatesOfCandidates() {
        duplicatesButton.shouldBe(clickable).click();
        return page(CandidateDuplicatePage.class);
    }

    //----------------------------------------------- СТАРЫЙ ИНТЕРФЕЙС -------------------------------------------------

    @Step("Проверить отображение подсчета кол-ва обработанных резюме.")
    public void checkTextSavingResume() {
        $x("//div[@class='load__status']").shouldBe(visible);
        $x("//div[@class='el-progress-bar']").shouldBe(visible);
    }

    @Step("Свернуть поп-ап Сохранить резюме кандидатов")
    public CandidatePage collapseSavingResumePopup() {
        $x("//button[@class='el-tooltip colapse-btn']").click();
        $x("//div[@aria-label='dialog']").shouldNotBe(visible);
        $x("//div[@class='progress-parent']").shouldBe(visible);
        return page(CandidatePage.class);
    }

    @Step("Развернуть поп-ап Сохранить резюме кандидатов")
    public CandidatePage expandSavingResumePopup() {
        $x("//button[@class='colapse-btn']").shouldBe(visible).click();
        return this;
    }

    public enum CandidateListButton {
        FILTER("Фильтр", $x("//img[contains(@src,'Filter')]/ancestor::button")),
        SORTING("Сортировка", $x("//img[contains(@src,'Descending')]/ancestor::button")),
        ADD_CANDIDATE("Добавить кандидата", $x("//span[normalize-space()='Добавить кандидата']")),
        MASS_ACTION("Массовые действия", $x("//img[contains(@src,'ListCheck')]/ancestor::button"));

        public final String name;
        public final SelenideElement element;

        CandidateListButton(String name, SelenideElement element) {
            this.name = name;
            this.element = element;
        }
    }
}
