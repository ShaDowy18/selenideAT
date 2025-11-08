package ru.t1.consulting.talentforce.pages.elements.modalwindows;

import com.codeborne.selenide.CollectionCondition;
import com.codeborne.selenide.ElementsCollection;
import com.codeborne.selenide.SelenideElement;
import io.qameta.allure.Step;
import ru.t1.consulting.talentforce.pages.components.regular.RegularButton;
import ru.t1.consulting.talentforce.pages.elements.table.CandidateTable;
import ru.t1.consulting.talentforce.pages.elements.table.GlobalSearchTable;
import ru.t1.consulting.talentforce.pages.elements.table.UserTable;
import ru.t1.consulting.talentforce.pages.elements.table.VacancyTable;

import java.util.List;
import java.util.Objects;

import static com.codeborne.selenide.Condition.attributeMatching;
import static com.codeborne.selenide.Condition.not;
import static com.codeborne.selenide.DragAndDropOptions.to;
import static com.codeborne.selenide.Selenide.page;

public class ColumnSettingModalWindow extends ModalWindow {

    final String columnFiled = ".//p[normalize-space()='%s']/ancestor::div[@class='search-column']";
    final String columnVisibleSvg = ".//*[local-name()='svg' and not(@class='icon-handle')]";
    final String columnDraggableSvg = ".//*[local-name()='svg' and @class='icon-handle']";
    final String columnText = ".//p[contains(@class,'search-column__text')]";

    public ColumnSettingModalWindow() {
        super("Настройка столбцов");
    }

    @Step("Проверить последовательности столбцов")
    public ColumnSettingModalWindow checkColumns(List<String> fields) {
        getSelf().$$x(".//div[@class='search-column']").shouldHave(CollectionCondition.exactTexts(fields));
        return this;
    }

    @Step("Проверить столбец \"{nameColumn}\"")
    public ColumnSettingModalWindow checkColumn(String nameColumn, boolean isDraggable, boolean isVisible) {
        SelenideElement column = getSelf().$x(String.format(columnFiled, nameColumn));
        if (nameColumn.equals("Полное имя") || nameColumn.equals("Наименование") || nameColumn.equals("Пользователь")) {
            column.$x(columnDraggableSvg)
                    .shouldNotBe(visible);
            column.$x(columnText)
                    .shouldNotHave(attributeMatching("class", ".*disabled.*"))
                    .shouldHave(attributeMatching("class", ".*static.*"));
        } else {
            column.$x(columnDraggableSvg)
                    .shouldBe(isDraggable ? clickable : not(clickable));
            column.$x(".//*[local-name()='svg' and not(@class='icon-handle')]//*[name()='path' and @fill='#99A5B3']")
                    .shouldBe(isVisible ? not(visible) : visible);
            column.$x(columnText)
                    .shouldHave(isVisible ? not(attributeMatching("class", ".*disabled.*"))
                            : attributeMatching("class", ".*disabled.*"));
        }
        return this;
    }

    public ColumnSettingModalWindow checkColumn(VacancyTable.VacancyTableColumns column, boolean isDraggable, boolean isVisible) {
        return checkColumn(column.getName(), isDraggable, isVisible);
    }

    public ColumnSettingModalWindow checkColumn(CandidateTable.CandidateTableColumns column, boolean isDraggable, boolean isVisible) {
        return checkColumn(column.getName(), isDraggable, isVisible);
    }

    public ColumnSettingModalWindow checkColumn(UserTable.UserTableColumn column, boolean isDraggable, boolean isVisible) {
        return checkColumn(column.getName(), isDraggable, isVisible);
    }

    public ColumnSettingModalWindow checkColumn(GlobalSearchTable.SearchTableColumns column, boolean isDraggable, boolean isVisible) {
        return checkColumn(column.getName(), isDraggable, isVisible);
    }


    @Step("Изменить видимость столбца \"{nameColumn}\"")
    public ColumnSettingModalWindow setColumnVisible(String nameColumn, boolean isVisible) {
        SelenideElement column = getSelf().$x(String.format(columnFiled, nameColumn));
        SelenideElement columnVisible = column.$x(columnVisibleSvg);
        boolean checkElement = Objects.requireNonNull(column
                .$x(columnText)
                .getAttribute("class")).contains("disabled");
        if ((isVisible && checkElement) || (!isVisible && !checkElement)) {
            columnVisible.shouldBe(clickable).click();
        }
        return this;
    }

    public ColumnSettingModalWindow setColumnVisible(VacancyTable.VacancyTableColumns column, boolean isVisible) {
        return setColumnVisible(column.getName(), isVisible);
    }

    public ColumnSettingModalWindow setColumnVisible(CandidateTable.CandidateTableColumns column, boolean isVisible) {
        return setColumnVisible(column.getName(), isVisible);
    }

    public ColumnSettingModalWindow setColumnVisible(UserTable.UserTableColumn column, boolean isVisible) {
        return setColumnVisible(column.getName(), isVisible);
    }

    public ColumnSettingModalWindow setColumnVisible(GlobalSearchTable.SearchTableColumns column, boolean isVisible) {
        return setColumnVisible(column.getName(), isVisible);
    }

    @Step("Перемещение столбца \"{nameColumn}\"")
    public ColumnSettingModalWindow moveColumnTo(String nameColumn, int position) {
        SelenideElement column = getSelf()
                .$x(".//p[normalize-space()='" + nameColumn + "']/ancestor::div[@class='search-column']")
                .$x(".//*[local-name()='svg' and @class='icon-handle']");
        ElementsCollection columns = getSelf().$$x(".//div[@class='search-column']");
        column.dragAndDrop(to(columns.get(position)));
        return this;
    }

    public List<String> getVisibleColumns() {
        return getSelf().$$x(".//div[@class='search-column']").texts();
    }

    public <T> T clickApply(Class<T> pageClass) {
        RegularButton.byText("Применить").click();
        return page(pageClass);
    }
}
