package ru.t1.consulting.talentforce.pages.elements.tabs.vacancy;

import com.codeborne.selenide.SelenideElement;
import io.qameta.allure.Step;
import lombok.Getter;
import ru.t1.consulting.talentforce.pages.CandidateRespondsPage;
import ru.t1.consulting.talentforce.pages.elements.Element;
import ru.t1.consulting.talentforce.pages.elements.modalwindows.FilterModalWindow;
import ru.t1.consulting.talentforce.pages.elements.modalwindows.SortingModalWindow;
import ru.t1.consulting.talentforce.pages.elements.table.CandidateTable;
import ru.t1.consulting.talentforce.pages.elements.table.ResponseTable;
import ru.t1.consulting.talentforce.utils.annotation.Id;
import ru.t1.consulting.talentforce.utils.annotation.Title;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import static com.codeborne.selenide.Condition.not;
import static com.codeborne.selenide.Selenide.$x;
import static com.codeborne.selenide.Selenide.page;

@Id(value = "pane-responds")
@Title(name = "Отклики")
public class ResponsesTab extends Element {

    @Getter
    ResponseTable responseTable = new ResponseTable(getSelf());

    SelenideElement sortButton = $x("//img[contains(@src,'sort')]/ancestor::button ");
    SelenideElement filterButton = $x("//img[contains(@src,'filter')]/ancestor::button ");
    SelenideElement tabResponse = $x("//div[contains(@class,'tab-label')]//p[contains(text(),'Отклики')]");
    SelenideElement quickSearField = $x("//input[contains(@name,'QUICK_SEARCH')]");
    SelenideElement responseList = $x("//div[contains(@class,'table-panel__list')]");
    SelenideElement showNewResponseSwitcher = $x("//div[@class='buttons-panel__switcher']/div[@class='el-switch small']"); // УКАЗАТЬ КОРРЕКТНЫЙ XPATH
    SelenideElement tableSettingsButton = $x("//div[contains(@class,'table-settings__button')]/button");

    public ResponsesTab() {
        super($x("//div[@id='pane-responds']"));
    }

    public CandidateRespondsPage openResponse(String name) {
        return new CandidateTable($x("//div[@class='table__wrapper table-panel__list shadow-level-1']"))
                .clickRow("Отклик " + name, CandidateRespondsPage.class);
    }

    @Step("Кликнуть по кнопке \"Сортировка\"")
    public SortingModalWindow clickButtonSorting() {
        sortButton.click();
        return page(SortingModalWindow.class);
    }

    @Step("Кликнуть по кнопке \"Фильтр\"")
    public FilterModalWindow clickButtonFilter() {
        filterButton.click();
        return page(FilterModalWindow.class);
    }

    @Step("Кликнуть по свитчеру \"Показать новые\"")
    public ResponsesTab clickNewResponseSwitcher() {
        showNewResponseSwitcher.click();
        return this;
    }

    @Step("Проверка отображения иконки активной сортировки")
    public ResponsesTab checkActiveSortingIcon(boolean expectedVisible) {
        sortButton.$x("./ancestor::div[@class='button-wrapper']/div[@class='red-circle']")
                .shouldBe(expectedVisible ? visible : not(visible));
        return this;
    }

    @Step("Проверка отображения иконки активного фильтра")
    public ResponsesTab checkActiveFilterIcon(boolean expectedVisible) {
        filterButton.$x("./ancestor::div[@class='button-wrapper']/div[@class='red-circle']")
                .shouldBe(expectedVisible ? visible : not(visible));
        return this;
    }

    @Step("Проверка отображения иконки сортировки")
    public ResponsesTab checkSortingIcon(boolean expectedVisible) {
        sortButton.shouldBe(expectedVisible ? visible : not(visible));
        return this;
    }

    @Step("Проверка отображения иконки фильтра")
    public ResponsesTab checkFilterIcon(boolean expectedVisible) {
        filterButton.shouldBe(expectedVisible ? visible : not(visible));
        return this;
    }

    @Step("Проверка отображения кол-ва новых откликов на вакансию в табе")
    public ResponsesTab checkNewResponseCount(String countResponse) {
        String countNewResponse = tabResponse.getText();
        String actualCount = "0";
        Pattern pattern = Pattern.compile("\\((\\+?)(\\d+)\\)");
        Matcher matcher = pattern.matcher(countNewResponse);
        if (matcher.find()) {
            actualCount = matcher.group(2);
        }
        if (!actualCount.equals(countResponse)) {
            throw new AssertionError("Количество откликов не совпадает. Ожидалось: " + countResponse +
                    ", Фактическое: " + actualCount +
                    ", Полный текст: " + countNewResponse);
        }
        return this;
    }

    @Step("Проверка отображения поля быстрого поиска")
    public ResponsesTab checkQuickSearchField(boolean expectedVisible) {
        quickSearField.shouldBe(expectedVisible ? visible : not(visible));
        return this;
    }

    @Step("Проверка отображения свитчера \"Показать новые\"")
    public ResponsesTab checkShowNewResponseSwitcher(boolean expectedVisible) {
        showNewResponseSwitcher.shouldBe(expectedVisible ? visible : not(visible));
        return this;
    }

    @Step("Проверка отображения активного свитчера \"Показать новые\"")
    public ResponsesTab checkShowActiveNewResponseSwitcher(boolean expectedVisible) {
        $x("//div[@class='buttons-panel__switcher']/div[@class='el-switch is-checked small']")
                .shouldBe(expectedVisible ? visible : not(visible));
        return this;
    }

    @Step("Проверка отображения списка откликов")
    public ResponsesTab checkResponseTable(boolean expectedVisible) {
        responseList.shouldBe(expectedVisible ? visible : not(visible));
        return this;
    }

    @Step("Проверка отображения иконки настройки таблицы откликов")
    public ResponsesTab checkTableSettingsButton(boolean expectedVisible) {
        tableSettingsButton.shouldBe(expectedVisible ? visible : not(visible));
        return this;
    }


}
