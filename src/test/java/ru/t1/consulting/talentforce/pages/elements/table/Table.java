package ru.t1.consulting.talentforce.pages.elements.table;

import com.codeborne.selenide.CollectionCondition;
import com.codeborne.selenide.Condition;
import com.codeborne.selenide.ElementsCollection;
import com.codeborne.selenide.SelenideElement;
import io.qameta.allure.Step;
import lombok.Getter;
import org.openqa.selenium.StaleElementReferenceException;
import ru.t1.consulting.talentforce.pages.elements.Element;
import ru.t1.consulting.talentforce.pages.elements.modalwindows.ColumnSettingModalWindow;

import java.time.Duration;
import java.util.*;
import java.util.stream.Collectors;

import static com.codeborne.selenide.CollectionCondition.containExactTextsCaseSensitive;
import static com.codeborne.selenide.CollectionCondition.size;
import static com.codeborne.selenide.Condition.*;
import static com.codeborne.selenide.Selenide.*;
import static io.qameta.allure.Allure.addAttachment;
import static io.qameta.allure.Allure.step;

/**
 * Родительский класс для всех таблиц
 */

public class Table extends Element {

    SelenideElement selectAllCheckBox = $x("//thead[@class='has-gutter']//label/span[contains(@class,'el-checkbox__input')]");
    String row = ".//div[contains(@class,'el-table__body-wrapper')]//tr";

    public Table(SelenideElement self) {
        super(self);
    }

    @Step("Проверить видимости таблицы")
    public Table checkTableVisible(boolean expectedVisible) {
        getSelf().shouldBe(expectedVisible ? visible : not(visible));
        return this;
    }

    /**
     * Получить коллекцию строк
     */
    protected ElementsCollection getRows() {
        return getSelf().$$x(row).as("Строчки таблицы").shouldBe(CollectionCondition.sizeGreaterThan(0),Duration.ofSeconds(15));
    }

    /**
     * Получить коллекцию элементов заголовков
     */
    protected ElementsCollection getHeadingElements(boolean avatar) {
        String xpath = String.format(".//div[@class='el-table__header-wrapper']//th[@colspan %s]/div[@class='cell']",
                avatar ? "" : "and not(contains(@class,'avatar')) ");
        sleep(1000);
        return getSelf().$$x(xpath).as("Заголовки таблицы").shouldHave(CollectionCondition.sizeGreaterThan(1), Duration.ofSeconds(5));
    }

    /**
     * Получить список наименований заголовков
     */
    private List<String> getAllHeadings() {
        try {
            return getHeadingElements(true)
                    .asFixedIterable()
                    .stream()
                    .map(header -> Objects.requireNonNull(header.shouldBe(or("visible or hidden", visible, hidden)).getAttribute("innerText")).trim())
                    .collect(Collectors.toList());
        } catch (StaleElementReferenceException ex) {
            return getHeadingElements(true)
                    .asFixedIterable()
                    .stream()
                    .map(header -> Objects.requireNonNull(header.shouldBe(or("visible or hidden", visible, hidden)).getAttribute("innerText")).trim())
                    .collect(Collectors.toList());
        }
    }

    /**
     * Получить коллекцию ячеек для каждого столбца
     */
    protected Map<String, ElementsCollection> getMapColumnsAndListValues() {
        Map<String, ElementsCollection> valuesByHeadings = new HashMap<>();
        sleep(500);
        List<String> headings = getAllHeadings();
        for (int i = 0; i < headings.size(); i++) {
            valuesByHeadings.put(headings.get(i), getSelf().$$x(row + "/td[" + (i + 1) + "]"));
        }
        return valuesByHeadings;
    }

    /**
     * Получить связь наименование столбца и ячейки [столбец; ячейка]
     */
    private Map<String, SelenideElement> getMapColumnAndCell(String... values) {
        ElementsCollection row = getRow(values);
        Map<String, SelenideElement> rowAndColumnsByHeadings = new HashMap<>();
        List<String> headings = getAllHeadings();
        for (int i = 0; i < headings.size(); i++) {
            rowAndColumnsByHeadings.put(headings.get(i), row.get(i));
        }
        return rowAndColumnsByHeadings;
    }

    /**
     * Получить ячейку по наименованию столбца и значениям строки
     *
     * @param nameColumn - наименование столбца
     * @param values     - любые значения строки
     */
    protected SelenideElement getCell(String nameColumn, String... values) {
        return getMapColumnAndCell(values).get(nameColumn);
    }

    /**
     * Получить строку по параметрам
     *
     * @param values - любые параметры
     */
    protected ElementsCollection getRow(String... values) {
        getSelf().shouldBe(visible);
        sleep(500);
        List<String> valuesList = List.of(values);
        ElementsCollection rows = getRows();
        ElementsCollection result = null;
        for (SelenideElement row : rows) {
            ElementsCollection cells = row.$$x("./td");
            int flag = 0;
            for (String value : valuesList) {
                for (SelenideElement cell : cells) {
                    String cellValue = cell.getAttribute("innerText");
                    if (Objects.requireNonNull(cellValue).contains(value)) {
                        flag = flag + 1;
                        break;
                    }
                }
            }
            if (flag == valuesList.size()) {
                result = cells;
            }
        }
        return result;
    }

    /**
     * Проверить наличие значения в столбце с наименованием {columnName}
     */
    @Step("Проверить наличие значения в столбце с наименованием {columnName}")
    public Table checkVisibleByColumnName(String columnName, String value, boolean expectedVisible) {
        List<String> headers = getAllHeadings();
        int indexColumn = headers.indexOf(columnName);
        getSelf().$$x(row + "/td[" + (indexColumn + 1) + "]")
                .find(text(value))
                .shouldBe(expectedVisible ? visible : not(visible));
        return this;
    }

    @Step("Установить чек-бокс для строки в положение: {state}")
    public void setCheckboxRow(boolean state, String... values) {
        SelenideElement checkbox = getRow(values).get(0).$x(".//label/span[contains(@class,'el-checkbox__input')]");
        if (state) {
            if (!Objects.requireNonNull(checkbox.getAttribute("class")).contains("is-checked"))
                checkbox.click();
        } else {
            if (Objects.requireNonNull(checkbox.getAttribute("class")).contains("is-checked"))
                checkbox.click();
        }
    }

    @Step("Установить чек-бокс \"Выбрать все\" в положение: {state}")
    public Table setCheckboxSelectAll(boolean state) {
        selectAllCheckBox.shouldBe(Condition.visible, Condition.enabled);
        if (state) {
            if (!Objects.requireNonNull(selectAllCheckBox.getAttribute("class")).contains("is-checked"))
                selectAllCheckBox.click();
        } else {
            if (Objects.requireNonNull(selectAllCheckBox.getAttribute("class")).contains("is-checked"))
                selectAllCheckBox.click();
        }
        return this;
    }

    @Step("Проверить состояние чекбокса \"Выбрать все\"")
    public Table checkSelectAllCheckbox(SelectAllCheckbox expectedState) {
        selectAllCheckBox.shouldHave(attributeMatching("class", expectedState.getLocator()));
        return this;
    }

    @Step("Проверить доступность кнопки \"Настройка столбцов\"")
    public Table checkClickableSettingColumnsButton(boolean expectedClickable) {
        getSelf().$x(".//div[@class='table-settings__button']/button").shouldBe(expectedClickable ? clickable : not(clickable));
        return this;
    }

    @Step("Кликнуть по кнопке \"Настройка столбцов\"")
    public ColumnSettingModalWindow clickSettingColumnsButton() {
        getSelf().$x(".//div[@class='table-settings__button']/button").shouldBe(clickable).click();
        return page(ColumnSettingModalWindow.class);
    }

    @Step("Проверить активность чек-бока строки")
    public Table checkRowSelected(boolean expectedActive, String... values) {
        getRow(values).get(0).$x(".//label/span[contains(@class,'el-checkbox__input')]")
                .shouldHave(attributeMatching("class",
                        expectedActive ? "el-checkbox__input is-checked.*" : "el-checkbox__input"));
        return this;
    }

    @Step("Установить чек-бокс для записи(-ей)")
    public Table selectRow(String... values) {
        Arrays.stream(values).forEach(el -> $x("//tr[.//*[contains(text(),'" + el + "')]]" +
                "//span[contains(@class,'el-checkbox__input')]").shouldBe(clickable).click());
        return this;
    }

    @Step("Установить все чек-боксы")
    public void selectAll() {
        $x("//th[contains(@class,'table-header')]//span[contains(@class,'el-checkbox__input')]")
                .shouldBe(clickable).click();
    }

    @Step("Проверить активность чек-боксов всех строк")
    public void checkSelectionAllRows(boolean expectedActive) {
        getRows().asFixedIterable()
                .forEach(checkbox -> checkbox.$x(".//label/span[contains(@class,'el-checkbox__input')]")
                        .shouldHave(attributeMatching("class",
                                expectedActive ? "el-checkbox__input is-checked.*" : "el-checkbox__input")));
    }

    @Step("Кликнуть по строке")
    public <T> T clickRow(String rowName, Class<T> pageClass) {
        getRow(rowName).get(0).shouldBe(clickable, Duration.ofSeconds(10)).click();
        return page(pageClass);
    }

    @Step("Кликнуть по строке с индексом {0}")
    public <T> T clickRow(Integer rowIndex, Class<T> pageClass) {
        getRows().get(rowIndex).shouldBe(clickable).click();
        return page(pageClass);
    }

    public void clickRow(String rowName) {
        step("Кликнуть по строке \"" + rowName + "\"", () ->
                getRow(rowName).get(0).shouldBe(clickable).click());
    }

    @Step("Кликнуть по ссылке в ячейке {0} в строке с текстом {1}")
    public void clickLinkRow(String cell, String... values) {
        getMapColumnAndCell(values).get(cell).$x(".//a").click();
    }

    @Step("Кликнуть по ссылке в ячейке {0} в строке с текстом {2}")
    public <T> T clickLinkRow(String cell, Class<T> pageClass, String... values) {
        getMapColumnAndCell(values).get(cell).$x(".//a").click();
        return page(pageClass);
    }

    @Step("Прокрутить таблицу до нижней строки")
    public void scrollDown() {
        getRows().last().scrollIntoView(false);
    }

    @Step("Проверить заглушку \"{alert.name}\"")
    public void checkTableAlert(TableAlert alert) {
        addAttachment("текст заглушки", "text/plain", alert.getText());
        if (this.getClass().getName().contains("SlaWidget") || this.getClass().getName().contains("UserTable"))
            $(".alert.alert--info").$x(".//p").shouldHave(innerText(alert.getText()));
        else
            getSelf().$(".alert.alert--info").$x(".//p").shouldHave(text(alert.getText()));
    }

    //-----------------------------------------------------------------------------------------------------------------

    /**
     * Получить индекс столбца по его наименованию
     */
    private int getColumnIndex(String columnName) {
        try {
            return getSelf().$$x(".//table[@class='el-table__header']//th[@rowspan]/div")
                    .shouldHave(containExactTextsCaseSensitive(columnName))
                    .texts()
                    .indexOf(columnName);
        } catch (org.openqa.selenium.StaleElementReferenceException ex) {
            return getSelf().$$x(".//table[@class='el-table__header']//th[@rowspan]/div")
                    .shouldHave(containExactTextsCaseSensitive(columnName))
                    .texts()
                    .indexOf(columnName);
        }
    }

    /**
     * Получить индекс строки по одному из ее значений
     */
    protected int getRowIndex(String rowName) {
        ElementsCollection rows = getSelf().$$x(".//table[@class='el-table__body']//tr");
        int rowIndex = 0;
        for (int i = 0; i < rows.size(); i++) {
            ElementsCollection cells = rows.get(i).$$x("./td");
            for (SelenideElement cell : cells) {
                if (Objects.requireNonNull(cell.getAttribute("innerText")).trim().equals(rowName)) {
                    rowIndex = i;
                    break;
                }
            }
            if (rowIndex > 0)
                break;
        }
        return rowIndex;
    }

    /**
     * Получить значения поля в столбце
     *
     * @param columnName    - наименование столбца
     * @param rowName       - один из параметров строки
     * @param expectedValue - ожидаемое значение
     */
    public void checkValue(String columnName, String rowName, String expectedValue) {
        int rowIndex = getRowIndex(rowName);
        checkValue(columnName, rowIndex, expectedValue);
    }

    /**
     * Получить значения поля в столбце
     *
     * @param columnName    - наименование столбца
     * @param rowIndex      - индекс строки
     * @param expectedValue - ожидаемое значение
     */
    @Step("Проверить значение поля в столбце \"{columnName}\"")
    protected Table checkValue(String columnName, int rowIndex, String expectedValue) {
        getSelf().shouldBe(appear).scrollIntoView(false);
        int columnIndex = getColumnIndex(columnName);
        getSelf().$x(".//table[@class='el-table__body']")
                .$$x(".//tr").get(rowIndex)
                .$$x("./td").get(columnIndex)
                .shouldHave(expectedValue == null ? Condition.innerText("") : Condition.innerText(expectedValue));
        return this;
    }

    @Step("Проверить список значений столбца \"{columnName}\"")
    public void checkListValues(String columnName, List<String> listValues) {
        getSelf().shouldBe(appear).scrollIntoView(false);
        int columnIndex = getColumnIndex(columnName) + 1;
        getSelf().$x(".//table[@class='el-table__body']")
                .$$x(String.format(".//td[%s]", columnIndex))
                .shouldHave(CollectionCondition.texts(listValues));
    }

    /**
     * Получить значение поля
     *
     * @param columnName - наименование столбца
     * @param rowIndex   - индекс строки
     */
    protected String getValue(int rowIndex, String columnName) {
        int columnIndex = getColumnIndex(columnName);
        return getSelf().$x(".//table[@class='el-table__body']")
                .$$x(".//tr").get(rowIndex)
                .$$x("./td").get(columnIndex)
                .getAttribute("innerText");
    }

    @Step("Проверить количество записей в таблице")
    public void checkCountRecords(int count) {
        getRows().shouldHave(size(count));
    }


    @Step("Проверить соответствие заголовков таблицы")
    public Table checkHeadings(List<String> headings) {
        getHeadingElements(false)
                .shouldHave(containExactTextsCaseSensitive(headings));
        return this;
    }

    @Step("Проверить наличие строки со значениями: {values}")
    public Table checkRowExists(String... values) {
        ElementsCollection row = getRow(values);
        if (row == null) {
            throw new AssertionError("Строка со значениями " + Arrays.toString(values) + " не найдена в таблице");
        }
        row.first().shouldBe(visible);
        return this;
    }

    @Step("Проверить отсутствие строки со значениями: {values}")
    public Table checkRowNotExists(String... values) {
        ElementsCollection row = getRow(values);
        if (row != null) {
            throw new AssertionError("Строка со значениями " + Arrays.toString(values) + " найдена в таблице");
        }
        return this;
    }

    @Getter
    public enum SelectAllCheckbox {
        EMPTY("el-checkbox__input"),
        SELECTED_ALL("el-checkbox__input is-checked"),
        SELECTED_SOME("el-checkbox__input is-indeterminate");

        private final String locator;

        SelectAllCheckbox(String locator) {
            this.locator = locator;
        }
    }

    @Getter
    public enum TableAlert {
        CANDIDATE_FILTERS("Отсутствие кандидатов по фильтру",
                "Не нашли кандидатов по выставленным параметрам. Попробуйте изменить параметры поиска"),
        CANDIDATE_NOT_ACCESS("Отсутствие доступа к списку кандидатов",
                "Доступ к списку кандидатов ограничен настройками вашей роли"),
        CANDIDATE_NOT_EXIST("Отсутствие добавленных кандидатов",
                "Кандидаты еще не были добавлены. Вы можете их добавить с помощью кнопки выше"),
        VACANCY_FILTERS("Отсутствие вакансий по фильтру",
                "Не нашли вакансии по выставленным параметрам. Попробуйте изменить параметры поиска"),
        VACANCY_NOT_ACCESS("Отсутствие доступа к списку вакансий",
                "Доступ к списку вакансий ограничен настройками вашей роли"),
        VACANCY_NOT_EXIST("Отсутствие добавленных вакансий",
                "Вакансии еще не были добавлены. Вы можете их добавить с помощью кнопки выше"),
        SLA_NOT_EXIST("Отсутствие у пользователя кандидатов с SLA",
                "Кандидаты отсутствуют"),
        DUPLICATE_NOT_EXIST("Отсутствие дублей",
                "Дублей не найдено"),
        USER_FILTERS("Отсутствие пользователей по фильтру",
                "Не нашли пользователей по выставленным параметрам. Попробуйте изменить параметры поиска"),
        COORDINATION_FILTERS("Отсутствие согласований по фильтру",
                "Не нашли согласований по выставленным параметрам. Попробуйте изменить параметры поиска"),
        COORDINATION_NOT_ACCESS("Отсутствие доступа к списку заявок",
                "Доступ к списку заявок ограничен настройками вашей роли."),
        REQUESTS_NOT_EXIST("Отсутствие заявок",
                "Для вас нет заявок"),
        REQUESTS_FILTERS("Отсутствие заявок по фильтру",
                "Не нашли заявок по выставленным параметрам. Попробуйте изменить параметры поиска");

        public final String name;
        private final String text;

        TableAlert(String name, String text) {
            this.name = name;
            this.text = text;
        }
    }


}
