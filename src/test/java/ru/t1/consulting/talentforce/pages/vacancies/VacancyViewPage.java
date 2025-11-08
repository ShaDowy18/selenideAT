package ru.t1.consulting.talentforce.pages.vacancies;

import com.codeborne.selenide.CollectionCondition;
import com.codeborne.selenide.Condition;
import com.codeborne.selenide.SelenideElement;
import io.qameta.allure.Step;
import lombok.Getter;
import ru.t1.consulting.talentforce.pages.BasePage;
import ru.t1.consulting.talentforce.pages.components.regular.RegularButton;
import ru.t1.consulting.talentforce.pages.elements.fields.DropDownListField;
import ru.t1.consulting.talentforce.pages.elements.table.DocumentTable;
import ru.t1.consulting.talentforce.pages.elements.tabs.vacancy.SelectionStageVacancyTab;
import ru.t1.consulting.talentforce.testdata.entitiesManager.VacancyManager;
import ru.t1.consulting.talentforce.utils.annotation.Id;
import ru.t1.consulting.talentforce.utils.annotation.Page;
import ru.t1.consulting.talentforce.utils.annotation.Title;

import java.time.Duration;
import java.util.List;

import static com.codeborne.selenide.Condition.not;
import static com.codeborne.selenide.Condition.text;
import static com.codeborne.selenide.Selenide.*;
import static io.qameta.allure.Allure.step;

/**
 * Класс для работы со страницей просмотра Вакансии
 */
@Getter
@Title(name = "Карточка вакансии")
@Page(url = "vacancies/{0}")
public class VacancyViewPage extends BasePage {


    //======================================== НОВЫЙ ИНТЕРФЕЙС ========================================================


    private final String listActions = "//ul[@x-placement]//p[normalize-space()='%s']/ancestor::li";
    DocumentTable documentTable = new DocumentTable();
    SelenideElement statusInput = $x("//div[@class='header']//div[@class='secondary-label']//input");

    @Step("Проверить \"Навигационную цепочку\"")
    public VacancyViewPage checkBreadCrumbs(String... breadCrumb) {
        $x("//div[@class='module-part']//img[contains(@src,'Duitcase')]").shouldBe(visible);
        for (String header : breadCrumb) {
            $x("//*[@class='bread-crumbs']")
                    .shouldHave(text(header));
        }
        return this;
    }

    @Step("Проверить наименование вакансии")
    public VacancyViewPage checkNameVacancy(String name) {
        $x("//p[@class='bread-crumbs__label--black bread-crumbs__label']").shouldBe(visible, Duration.ofSeconds(20)).shouldHave(text(name));
        return this;
    }

    /**
     * Перейти на вкладку
     */
    public <T> T goToTab(Class<T> pageClass) {
        step("Перейти на вкладку \"" + pageClass.getAnnotation(Title.class).name() + "\"", () -> {
            sleep(5000);
//            new CandidatesListTab().getCandidateTable().getSelf().shouldBe(visible, Duration.ofSeconds(20));
            SelenideElement tabElem = $x("//div[@role='tab' and contains(.,'" + pageClass.getAnnotation(Title.class).name() + "')]").shouldBe(enabled, Duration.ofSeconds(30)).hover();
            sleep(5000);
//            tabElem.scrollIntoView("{ behavior: \"smooth\", block: \"end\", inline: \"end\" }").shouldBe(enabled);
            tabElem.click();
            sleep(1000);
            tabElem.shouldHave(Condition.attribute("aria-selected", "true"), Duration.ofSeconds(10));
            $x("//div[@class='el-loading-mask']").shouldNotBe(visible, Duration.ofSeconds(10));
            $x("//div[@id='" + pageClass.getAnnotation(Id.class).value() + "']").shouldBe(clickable, Duration.ofSeconds(60));
        });
        return page(pageClass);
    }

    @Step("Проверить текст вкладки \"{tab.name}\", ожидается \"{expectedText}\"")
    public VacancyViewPage checkTabText(Tabs tab, String expectedText) {
        $x("//div[@role='tab' and contains(.,'" + tab.getName() + "')]").shouldBe(clickable, Duration.ofSeconds(30)).shouldHave(text(expectedText));
        return this;
    }

    @Step("Проверить кликабельность раздела \"{action.name}\"")
    public VacancyViewPage checkActionClickable(AdditionalAction action, boolean shouldBeClickable) {
        $x(String.format(listActions, action.getName()))
                .shouldBe(shouldBeClickable ? clickable : not(clickable));
        return this;
    }

    @Step("Проверить видимость раздела \"{action.name}\"")
    public VacancyViewPage checkActionVisible(AdditionalAction action, boolean shouldBeVisible) {
        $x(String.format(listActions, action.getName()))
                .shouldBe(shouldBeVisible ? visible : not(visible));
        return this;
    }

    @Step("Переход в раздел \"Дополнительные действия\" и выбор значения \"{action.name}\"")
    public VacancyEditPage actionVacancy(AdditionalAction action) {
        clickButton(VacancyButton.ADDITIONAL_ACTION_BUTTON, VacancyViewPage.class);
        clickActionVacancy(action);
        return page(VacancyEditPage.class);
    }

    public void clickActionVacancy(AdditionalAction action) {
        step("Кликнуть на пункт меню \"" + action.getName() + "\"", () ->
                $x(String.format(listActions, action.getName())).click());
    }

    @Step("Кликнуть по кнопке \"{button.name}\"")
    public <T> T clickButton(VacancyButton button, Class<T> pageClass) {
        button.getElement().shouldBe(clickable).click();
        return page(pageClass);
    }

    @Step("Открыть панель \"Этапы подбора\"")
    public SelectionStageVacancyTab openSelectionStagesPanel() {
        if (!new SelectionStageVacancyTab().getSelf().is(visible, Duration.ofSeconds(10)))
            clickButton("Этапы подбора");
        return new SelectionStageVacancyTab();
    }

    @Step("Проверить кликабельности кнопки \"{button.name}\"")
    public VacancyViewPage checkButtonClickable(VacancyButton button, boolean expectedClickable) {
        button.getElement().shouldBe(expectedClickable ? clickable : not(clickable));
        return this;
    }

    @Step("Проверить видимость кнопки \"{button.name}\"")
    public VacancyViewPage checkButtonVisible(VacancyButton button, boolean expectedVisible) {
        button.getElement().shouldBe(expectedVisible ? visible : not(visible));
        return this;
    }

    @Step("Изменить статус вакансии")
    public VacancyViewPage changeStatus(VacancyManager.VacancyStatus status) {
        sleep(500);
        new DropDownListField(statusInput).select(status.getName());
        return this;
    }

    @Step("Проверить статус вакансии")
    public VacancyViewPage checkStatus(String status, boolean expectedClickable) {
        sleep(500);
        statusInput.shouldHave(Condition.attribute("value", status))
                .shouldBe(expectedClickable ? clickable : not(clickable));
        return this;
    }

    /**
     * Проверить статус вакансии
     */
    public VacancyViewPage checkStatus(VacancyManager.VacancyStatus status, boolean expectedClickable) {
        checkStatus(status.getName(), expectedClickable);
        return this;
    }

    @Step("Проверить отображение вкладок")
    public VacancyViewPage checkTabs(List<String> names) {
        names.forEach(name -> $x(String.format("//div[@role='tab' and contains(.,'%s')]", name)).shouldBe(visible));
        return this;
    }

    @Step("Проверить, отображение вкладки \"{tabName}\" ")
    public VacancyViewPage checkTabVisible(String tabName, Boolean expectedVisible) {
        $x("//div[@role='tab' and contains(.,'" + tabName + "')]")
                .shouldBe(expectedVisible ? visible : not(visible));
        return this;
    }

    @Step("Проверить, что ни одна вкладка не отображается")
    public void checkSubPanelTabsDisplayed() {
        $x("//div[@role='tab']").shouldNotBe(visible);
    }

    public <T> T selectAction(AdditionalAction action, Class<T> pageClass) {
        step("Выбрать доп. действие", () -> {
            clickButton(VacancyButton.ADDITIONAL_ACTION_BUTTON, VacancyViewPage.class);
            clickActionVacancy(action);
        });
        return page(pageClass);
    }

    @Step("Клик по кнопке \"{buttonName}\"")
    public VacancyViewPage clickButton(final String buttonName) {
        RegularButton.byText(buttonName).click();
        return this;
    }

    @Step("Проверить отображения кнопки {buttonName}")
    public VacancyViewPage checkButtonVisible(final String buttonName) {
        RegularButton.byText(buttonName).checkVisible(true);
        return this;
    }

    @Step("Проверить, что в блоке с кнопками не отображается ни одна кнопка")
    public void checkNoButton() {
        $x("//div[@class='buttons-row']/button").shouldNotBe(visible);
    }

    @Step("Проверить, что экран разделен")
    public void checkSplitScreen() {
        sleep(500);
        $$x("//div[@class='candidates-tab']/div").shouldHave(CollectionCondition.size(2));
        $x("//div[@class='candidates-tab']").$x("./div[contains(@class, 'candidates-tab')]").shouldBe(visible);
        $x("//div[@class='candidates-tab']").$x("./div[contains(@class, 'candidate-card')]").shouldBe(visible);
    }


    //======================================== СТАРЫЙ ИНТЕРФЕЙС =======================================================


    @Getter
    public enum VacancyButton {
        ADDITIONAL_ACTION_BUTTON("Дополнительные действия", $x("//img[contains(@src,'MoreVertical')]/ancestor::div[@class='buttons-panel']")),
        ATTACH_CANDIDATE_BUTTON("Прикрепить кандидата", $x("//img[contains(@src,'AddUser')]/ancestor::button")),
        EDIT_BUTTON("Редактирование", $x("//img[contains(@src,'Pen')]/ancestor::button")),
        SELECTION_STAGE_BUTTON("Этапы подбора", $x("//img[contains(@src,'MenuLeft')]/ancestor::button"));

        public final String name;
        private final SelenideElement element;

        VacancyButton(String name, SelenideElement element) {
            this.name = name;
            this.element = element;
        }
    }

    @Getter
    public enum AdditionalAction {
        OPEN_POSITION("Открыть позиции"),
        CANCEL_POSITION("Отменить позиции"),
        DUPLICATE("Дублировать"),
        SAVE_AS_TEMPLATE("Сохранить как шаблон"),
        DELETE("Удалить"),
        OPEN_RESPONSE("Открыть заявку");

        private final String name;

        AdditionalAction(String name) {
            this.name = name;
        }
    }

    @Getter
    public enum Tabs {
        CANDIDATES("Кандидаты", "pane-candidates"),
        RESPONSES("Отклики", "pane-responds"),
        DESCRIPTION("Описание", "pane-description"),
        HISTORY("История", "pane-audit"),
        DOCUMENTS("Документы", "pane-documents"),
        COMMENTS("Комментарии", "pane-comments"),
        PUBLICATION("Публикатор", "pane-publicator");

        private final String name;
        @Getter
        private final String id;

        Tabs(String name, String id) {
            this.name = name;
            this.id = id;
        }

    }

}