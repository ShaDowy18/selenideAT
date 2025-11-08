package ru.t1.consulting.talentforce.pages;

import com.codeborne.selenide.CollectionCondition;
import com.codeborne.selenide.Condition;
import com.codeborne.selenide.Selenide;
import com.codeborne.selenide.SelenideElement;
import io.qameta.allure.Step;
import lombok.Getter;
import ru.t1.consulting.talentforce.pages.components.regular.RegularButton;
import ru.t1.consulting.talentforce.pages.dashboard.SlaWidget;
import ru.t1.consulting.talentforce.pages.dashboard.WidgetEditViewPage;
import ru.t1.consulting.talentforce.utils.annotation.Page;
import ru.t1.consulting.talentforce.utils.annotation.Title;

import java.time.LocalDateTime;

import static com.codeborne.selenide.Condition.not;
import static com.codeborne.selenide.Condition.text;
import static com.codeborne.selenide.Selenide.*;

/**
 * Главная страница
 */

@Title(name = "Главная страница")
@Page(url = "")
public class HomePage extends BasePage {

    /**
     * Получить элемент таблицы виджета "Время на этапах"
     */
    public SlaWidget getSlaWidget(boolean access) {
        if (access) return new SlaWidget();
        else return new SlaWidget(false);
    }

    @Step("Проверить \"Навигационную цепочку\" Главной страницы")
    public HomePage checkBreadCrumbs(String... breadCrumb) {
        $x("//div[@class='module-part']//img[contains(@src,'widget')]").shouldBe(visible);
        for (String header : breadCrumb) {
            $x("//*[@class='bread-crumbs']")
                    .shouldHave(text(header));
        }
        return this;
    }

    @Step("Проверить видимость виджета \"{widgetName}\"")
    public HomePage checkVisibleWidget(String widgetName) {
        Selenide.sleep(1500);//без ожидалки скролл отрабатывает раньше полной загрузки страницы
        $x("//h4[normalize-space(text())='" + widgetName + "']/ancestor::div[@class = 'widget__header']")
                .scrollIntoView("{block: \"center\"}").shouldBe(Condition.visible.because(widgetName));
        return this;
    }

    @Step("Проверить видимость виджета \"{widgetName}\"")
    public HomePage checkVisibleWidget(String widgetName, boolean expectedVisibility) {
        SelenideElement widget = $x("//h4[normalize-space(text())='" + widgetName + "']/ancestor::div[@class = 'widget__header']");
        if (expectedVisibility) widget.scrollIntoView("{block: \"center\"}").shouldBe(visible);
        else widget.shouldBe(not(visible));
        return this;
    }

    @Step("Проверить блок \"Быстрые действия\"")
    public HomePage checkNewActionsBlocks(String blockName, boolean expectedVisible) {
        SelenideElement block = $x("//p[normalize-space(text())='" + blockName + "']/ancestor::div[@class='widget-block__row']");
        block.shouldBe(expectedVisible ? Condition.visible.because(blockName) : not(Condition.visible));
        block.$x(".//preceding-sibling::*[name()='svg']")
                .shouldBe(expectedVisible ? Condition.visible : not(Condition.visible));
        $x("//p[text() = '" + blockName + "']/following::button[1]")
                .shouldBe(expectedVisible ? Condition.visible : not(Condition.visible));
        return this;
    }

    @Step("Перейти на этап создания \"{blockName}\"")
    public void goToCreate(String blockName) {
        RegularButton.byText("Создать", $x("//div[@class='widget-block__row' and .//*[text()='" + blockName + "']]"))
                .getSelf().scrollIntoView("{block: \"center\"}").click();
        switchTo().window(1);
    }

    @Step("Перейти к редактированию виджета \"Веб-страница\"")
    public WidgetEditViewPage gotoEditWebPage() {
        $x("//h4/ancestor::div[@class = 'widget__header']//div[contains(@class,'dropdown-el')]").click();
        $x("//p[normalize-space(text()) = 'Редактировать']/ancestor::ul").click();
        return new WidgetEditViewPage();
    }

    @Step("Проверить отображение установленных элементов виджета \"Веб-страница\"")
    public void checkWebPageFrame(String widgetName, String webAddress) {
        checkVisibleWidget(widgetName);
        $x("//iframe").shouldHave(Condition.attribute("src", webAddress));
    }

    @Step("Проверить пустоту виджета \"Последние действия\"")
    public HomePage checkEmptyLastActionsWidget() {
        $x("//p[normalize-space(text())='Список действий пуст']").shouldBe(visible);
        return this;
    }

    @Step("Проверить пустоту виджета \"Сохраненные шаблоны фильтров\"")
    public HomePage checkEmptySavedFiltersWidget() {
        $x("//p[normalize-space(text())='Нет сохраненных шаблонов']").shouldBe(visible);
        return this;
    }

    @Step("Проверить пустоту виджета \"Веб-страница\"")
    public void checkEmptyWebPageWidget() {
        $x("//p[normalize-space(text())='Веб-страница не указана']").shouldBe(visible);
        RegularButton.byText("Указать адрес").checkClickable(true);
    }

    @Step("Проверить виджет \"Последние действия\"")
    public HomePage checkTableLastActionsWidget() {
        checkVisibleWidget("Последние действия");
        $x("//div[normalize-space(text())='Страница']").shouldBe(Condition.visible.because("Столбец \"Страница\""));
        $x("//div[normalize-space(text())='Дата']").shouldBe(Condition.visible.because("Столбец \"Дата\""));
        return this;
    }

    @Step("Проверить позиции блока в виджете \"Последние действия\"")
    public HomePage checkPositionBlockOnLastActionsWidget(int position, String blockName) {
        $x("(//h4[.=' Последние действия ']/following::div[@class='expanded-row'])[" + position + "]//p[normalize-space(text())='" + blockName + "']")
                .scrollIntoView("{block: \"center\"}").shouldBe(Condition.visible.because("Блок \"{blockName}\""));
        return this;
    }

    @Step("Проверить отображение блока в виджете \"Последние действия\"")
    public HomePage checkVisibleBlockOnLastActionsWidget(String blockName, boolean expectedVisible) {
        String lastActionBlock = "//h4[.=' Последние действия ']/following::div[@class='expanded-row']//p[normalize-space(text())='%s']";
        $x(String.format(lastActionBlock, blockName)).shouldBe(expectedVisible ? Condition.visible : not(Condition.visible));
        return this;
    }

    @Step("Проверить записи в блоках виджета \"Последние действия\"")
    public void checkRecordsBlockOnLastActionsWidget(BlockNames blockName, String recordName, LocalDateTime date, int position) {
        String checkDate = BasePage.convertDate(date.toString().substring(0, 10), "yyyy-MM-dd", "dd.MM.yyyy");//date.format(DateTimeFormatter.ofPattern("dd.MM.yyyy"));
        recordName = recordName.isEmpty() ? "нет полного имени" : recordName;
        $$x(blockName.getXpath()).get(position).$x("./a[@class='short-name']").scrollIntoView("{block: \"center\"}").shouldHave(Condition.text(recordName));
        $$x(blockName.getXpath()).get(position).$x("./p[@class='short-date']").scrollIntoView("{block: \"center\"}").shouldHave(Condition.text(checkDate));
    }

    @Step("Проверить количество записей в блоках виджета \"Последние действия\"")
    public HomePage checkCountRecordsBlockOnLastActionsWidget(BlockNames blockName, int expectedCount) { // ПРОВЕРКА КОЛ-ВА ЗАПИСЕЙ
        $$x(blockName.getXpath()).shouldBe(CollectionCondition.size(expectedCount));
        return this;
    }

    @Step("Перейти к определенной записи из списка последних просмотренных")
    public <T> T clickSomeoneRecordOnLastActionsWidget(BlockNames blockName, int position, Class<T> pageClass) {
        $$x(blockName.getXpath()).get(position).$x("./a[@class='short-name']").scrollIntoView("{block: \"center\"}").shouldBe(Condition.enabled).click();
        switchTo().window(1);
        return page(pageClass);
    }

    @Step("Проверить отображение блоков в виджете \"Сохраненные шаблоны фильтров\"")
    public HomePage checkSavedSearchBlocks(String blockName, boolean expectedVisible) {
        String saveSearchBlock = "//p[text() = '%s']/ancestor::div[@class='widget-block__row']";
        $x(String.format(saveSearchBlock, blockName)).shouldBe(expectedVisible ? Condition.visible.because(blockName) : not(Condition.visible).because(blockName));
        return this;
    }

    @Step("Перейти к сохраненному шаблону фильтров")
    public <T> T clickSavedSearchTemplate(String templateName, Class<T> pageClass) {
        $x("//div[@class='widget-block__row']//a[normalize-space(text()) = '" + templateName + "']")
                .shouldBe(Condition.visible).click();
        return page(pageClass);
    }

    @Step("Проверить записи в блоках виджета \"Сохраненные шаблоны фильтров\"")
    public HomePage checkRecordsBlockOnSavedSearchWidget(BlockNames blockName, String recordName) {
        $$x(blockName.getXpath()).find(Condition.text(recordName)).$x(".//a").scrollIntoView("{block: \"center\"}")
                .shouldHave(Condition.text(recordName));
        return this;
    }


    @Step("Проверить отсутствие записи в блоках виджета \"Сохраненные шаблоны фильтров\"")
    public HomePage checkAbsenceRecord(String recordName) {
        $x("//div[@class='expanded-row--secondary' and .//*[normalize-space(text())='" + recordName + "']]")
                .shouldNotBe(visible);
        return this;
    }

    @Getter
    public enum BlockNames {
        LAST_ACTION_CANDIDATES("//h4[.=' Последние действия ']/following::div[@class='widget-block']//p[.='Кандидаты']/ancestor::div[@class='expanded-row']//div[@class='expanded-row--secondary']"),
        LAST_ACTION_VACANCY("//h4[.=' Последние действия ']/following::div[@class='widget-block']//p[.='Вакансии']/ancestor::div[@class='expanded-row']//div[@class='expanded-row--secondary']"),
        LAST_ACTION_REPORTS("//h4[.=' Последние действия ']/following::div[@class='widget-block']//p[.='Отчёты']/ancestor::div[@class='expanded-row']//div[@class='expanded-row--secondary']"),
        SAVED_FILTERS_CANDIDATES("//h4[.=' Сохраненные шаблоны фильтров ']/following::div[@class='widget-block']//p[.='Кандидаты']/ancestor::div[@class='expanded-row']//div[@class='expanded-row--secondary']"),
        SAVED_FILTERS_VACANCY("//h4[.=' Сохраненные шаблоны фильтров ']/following::div[@class='widget-block']//p[.='Вакансии']/ancestor::div[@class='expanded-row']//div[@class='expanded-row--secondary']");

        private final String xpath;

        BlockNames(String xpath) {
            this.xpath = xpath;
        }
    }
}
