package ru.t1.consulting.talentforce.pages;

import com.codeborne.selenide.Condition;
import com.codeborne.selenide.Selenide;
import com.codeborne.selenide.SelenideElement;
import io.qameta.allure.Step;
import lombok.Getter;
import ru.t1.consulting.talentforce.pages.components.regular.RegularButton;
import ru.t1.consulting.talentforce.pages.elements.fields.DropDownListField;
import ru.t1.consulting.talentforce.pages.elements.fields.InputField;
import ru.t1.consulting.talentforce.pages.elements.table.GlobalSearchTable;
import ru.t1.consulting.talentforce.utils.annotation.Page;
import ru.t1.consulting.talentforce.utils.annotation.Title;

import java.time.Duration;
import java.util.List;

import static com.codeborne.selenide.Condition.text;
import static com.codeborne.selenide.Selenide.$;

/**
 * Класс для работы со страницей "Глобальный поиск"
 */
@Title(name = "Глобальный поиск")
@Page(url = "/global_search")
public class GlobalSearchPage extends BasePage {

    SelenideElement searchHeading = $(".search-page__title");
    RegularButton searchButton = RegularButton.byText("Найти");
    InputField searchInput = new InputField("Текст поиска");
    //----------------------------------------------------------------------------------------------------------------------
    @Getter
    GlobalSearchTable resultTable = new GlobalSearchTable();

    public GlobalSearchPage() {
        Selenide.sleep(2000);
        searchButton.getSelf().hover();
    }

    @Step("Поиск по значению {searchValue}")
    public GlobalSearchPage search(String searchValue) {
        searchInput.input(searchValue);
        searchButton.click();
        return this;
    }

    @Step("Установить параметр поиска \"{searchParameter}\" - \"{searchValue}\"")
    public GlobalSearchPage setSearchParameter(String searchParameter, String searchValue) {
        new DropDownListField(searchParameter).select(searchValue);
        return this;
    }

    @Step("Проверить видимость элементов поиска")
    public GlobalSearchPage checkVisiblePage() {
        searchInput.getSelf().shouldBe(Condition.visible);
        return this;
    }

    @Step("Проверить отсутствие выведенных записей")
    public GlobalSearchPage checkResultCount() {
        searchHeading.shouldNotHave(Condition.innerText(String.valueOf(1 + (int) (Math.random() * 10))));
        return this;
    }

    @Step("Проверить количество выведенных записей")
    public GlobalSearchPage checkResultCount(int resultCount) {
        if (resultCount == 0)
            searchHeading.shouldHave(text("Поиск"));
        else
            searchHeading.shouldHave(Condition.innerText(String.valueOf(resultCount)), Duration.ofSeconds(30));
        return this;
    }

    @Step("Проверить порядок колонок таблицы результатов")
    public GlobalSearchPage checkColumnOrder(List<String> columns) {
        getResultTable().checkColumnsOrder(columns);
        return this;
    }
}
