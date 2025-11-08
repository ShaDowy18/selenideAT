package ru.t1.consulting.talentforce.pages.elements.tabs.vacancy;

import com.codeborne.selenide.Condition;
import com.codeborne.selenide.Selenide;
import com.codeborne.selenide.SelenideElement;
import io.qameta.allure.Step;
import lombok.Getter;
import org.openqa.selenium.Keys;
import ru.t1.consulting.talentforce.pages.candidates.CandidateAttachmentPage;
import ru.t1.consulting.talentforce.pages.candidates.CandidatePage;
import ru.t1.consulting.talentforce.pages.components.regular.RegularButton;
import ru.t1.consulting.talentforce.pages.elements.Alert;
import ru.t1.consulting.talentforce.pages.elements.Element;
import ru.t1.consulting.talentforce.pages.elements.fields.DropDownListField;
import ru.t1.consulting.talentforce.pages.elements.fields.TextAreaField;
import ru.t1.consulting.talentforce.pages.elements.modalwindows.FilterModalWindow;
import ru.t1.consulting.talentforce.pages.elements.modalwindows.ModalWindow;
import ru.t1.consulting.talentforce.pages.elements.modalwindows.SortingModalWindow;
import ru.t1.consulting.talentforce.pages.elements.table.CandidateTable;
import ru.t1.consulting.talentforce.utils.annotation.Id;
import ru.t1.consulting.talentforce.utils.annotation.Title;

import java.util.List;

import static com.codeborne.selenide.Condition.not;
import static com.codeborne.selenide.Condition.text;
import static com.codeborne.selenide.Selenide.*;
import static ru.t1.consulting.talentforce.pages.candidates.CandidatePage.CandidateListButton.MASS_ACTION;

@Getter
@Id(value = "pane-candidates")
@Title(name = "Кандидаты")
public class CandidatesListTab extends Element {

    private final String vacancyStep = "//div[./div[@class='vacancy-step__wrapper'] and .//p[@class='step-name primary' and text()='%s']]";
    CandidateTable candidateTable = new CandidateTable($x("//div[@class='table__wrapper table-panel__list shadow-level-1']"));
    SelenideElement actionButton = $x("//li[contains(@class,'submenu-1 el-submenu')]");
    SelenideElement sortButton = $x("//img[contains(@src,'Descending')]/ancestor::button");
    SelenideElement filterButton = $x("//img[contains(@src,'Filter')]/ancestor::button");
    SelenideElement searchInput = $x("//input[@name='HRPAC_CANDIDATES_QUICK_SEARCH']");
    RegularButton saveAsTemplateButton = RegularButton.byText("Сохранить как шаблон");
    SelenideElement nameOfTemplate = $x("//div[@class='template-label']//input");
    RegularButton cancelTemplateButton = RegularButton.byText("Отменить");
    RegularButton saveTemplateButton = RegularButton.byText("Сохранить");

    public CandidatesListTab() {
        super($x("//div[@id='pane-candidates']"));
    }

    @Step("Проверить отображение вкладки \"Кандидаты\"")
    public CandidatesListTab checkTabVisible() {
        getCandidateTable().checkTableVisible(true);
        return this;
    }

    @Step("Кликнуть по кнопке \"{button.name}\"")
    public CandidatesListTab clickButton(CandidatePage.CandidateListButton button) {
        button.element.click();
        return this;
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

    @Step("Проверить видимость пункта меню \"Действия\"")
    public CandidatesListTab checkMassActionItemMenu(String nameAction, boolean expectedVisible) {
        $x("//li[@role='menuitem' and .//*[normalize-space(text())='" + nameAction + "']]").shouldBe(expectedVisible ? visible : not(visible));
        return this;
    }

    @Step("Проверить отображение кнопки Массовых действий")
    public void checkMassActionButton(boolean expectedVisibility) {
        actionButton.shouldBe(expectedVisibility ? visible : not(visible));
    }

    @Step("Нажать на кнопку \"Действия\"")
    public CandidatesListTab clickMassActionButton() {
        actionButton.click();
        return this;
    }

    @Step("Массовое прикрепление к вакансии")
    public CandidateAttachmentPage attachToVacancy() {
        clickMassActionButton();
        $x("//li[@role='menuitem' and .//text()=' Прикрепить к вакансии ']").click();
        return new CandidateAttachmentPage();
    }

    @Step("Кликнуть на пункт меню \"Сменить этап подбора\"")
    public CandidatesListTab clickChangeStageAction() {
        $x("//li[@role='menuitem' and .//text()=' Сменить этап подбора ']").click();
        return this;
    }

    @Step("Сменить этап подбора")
    public CandidatesListTab changeSelectionStage(String stage) {
        clickMassActionButton();
        clickChangeStageAction();
        $x("//li[contains(@class,'el-menu-item action') and .//*[text()='" + stage + "']]").click();
        return this;
    }

    @Step("Проверить активность этапа для массового перевода")
    public void checkStageMassTransfer(String stage, boolean expectedActivity) {
        $x("//li[contains(@class,'el-menu-item action') and .//*[text()='" + stage + "']]")
                .shouldBe(expectedActivity ? clickable : not(clickable));
    }

    /**
     * Проверить активность этапа для массового перевода
     */
    public CandidatesListTab checkStageMassTransfer(List<String> listStages, boolean expectedActivity) {
        for (String stage : listStages)
            checkStageMassTransfer(stage, expectedActivity);
        return this;
    }

    @Step("Проверить отображение подсказки о недоступности этапа для массового перевода")
    public void checkTooltipOfDisabledStageMassTransfer(String stage) {
        $x("//li[contains(@class,'el-menu-item action') and .//*[text()='" + stage + "']]")
                .shouldBe(visible).hover();
        $x("//div[@role='tooltip' and @x-placement]")
                .shouldBe(visible).shouldHave(text("На этот этап нельзя перевести кандидатов массово"));
    }

    /**
     * "Проверить отображение подсказки о недоступности этапа для массового перевода"
     */
    public void checkTooltipOfDisabledStageMassTransfer(List<String> listStages) {
        for (String stage : listStages)
            checkTooltipOfDisabledStageMassTransfer(stage);
    }

    @Step("Проверить алерт \"{alert.title}\"")
    public CandidatesListTab checkAlertMessage(MassActionAlerts alert, int countCandidates, String stage) {
        new Alert(alert.title).checkText(String.format(alert.text, countCandidates, stage))
                .checkStatus(alert.status);
        if (alert.equals(MassActionAlerts.CHANGE_STAGE) || alert.equals(MassActionAlerts.CHANGE_TO_CURRENT_STAGE))
            Selenide.refresh();
        return this;
    }

    //==================================================================================================================


    /**
     * Проверить список прикрепленных кандидатов
     */
    public CandidatesListTab checkCandidates(List<String> listCandidates) {
        getCandidateTable().checkListValues(CandidateTable.CandidateTableColumns.FULL_NAME, listCandidates);
        return this;
    }

    @Step("Выбрать причину отказа и перевести кандидатов на этап \"Отказ\"")
    public CandidatesListTab refuseCandidate(String category, String reason) {
        SelenideElement popUp = new ModalWindow("Отказать кандидатам?")
                .checkVisible(true)
                .getSelf();
        new DropDownListField(popUp, "Укажите категорию отказа").select(category);
        new DropDownListField(popUp, "Укажите причину отказа").select(reason);
        new ModalWindow("Отказать кандидатам?")
                .clickButton("Отказать")
                .checkVisible(false);
        return this;
    }

    @Step("Ввести комментарий причины возврата и вернуть кандидатов с этапа \"Отказ\"")
    public CandidatesListTab returnOfCandidate(String comment) {
        SelenideElement popUp = new ModalWindow("Возврат кандидатов")
                .checkVisible(true)
                .getSelf();
        new TextAreaField(popUp, "Причина возврата").inputText(comment);
        new ModalWindow("Возврат кандидатов")
                .clickButton("Подтвердить")
                .checkVisible(false);
        return this;
    }

    @Step("Проверка отображения иконки активной сортировки")
    public CandidatesListTab checkActiveSortingIcon(boolean expectedVisible) {
        sortButton.$x("./ancestor::div[@class='button-wrapper']/div[@class='red-circle']")
                .shouldBe(expectedVisible ? visible : not(visible));
        return this;
    }

    @Step("Проверка отображения иконки активного фильтра")
    public CandidatesListTab checkActiveFilterIcon(boolean expectedVisible) {
        filterButton.$x("./ancestor::div[@class='button-wrapper']/div[@class='red-circle']")
                .shouldBe(expectedVisible ? visible : not(visible));
        return this;
    }

    @Step("Поиск кандидата по ФИО")
    public CandidatesListTab searchByFIO(String name) {
        searchInput.sendKeys(name);
        actions().sendKeys(Keys.ENTER).perform();
        return this;
    }

    @Step("Отражена и доступна строка поиска кандидатов по ФИО")
    public CandidatesListTab checkSearchByFIO() {
        searchInput.shouldBe(Condition.visible, Condition.enabled);
        return this;
    }

    @Step("Отражена и доступна кнопка Фильтры кандидатов")
    public CandidatesListTab checkCandidateFilterBtn() {
        filterButton.shouldBe(Condition.visible, Condition.enabled);
        return this;
    }

    @Step("Отражена и доступна кнопка Сортировки")
    public CandidatesListTab checkCandidateSortingBtn() {
        sortButton.shouldBe(Condition.visible, Condition.enabled);
        return this;
    }

    @Step("Отражена и доступна кнопка Массовых действий с кандидатами")
    public CandidatesListTab checkMassActionsBtn() {
        MASS_ACTION.element.shouldBe(Condition.visible, Condition.enabled);
        return this;
    }

    public enum MassActionAlerts {
        ATTACH_CANDIDATE("Действие выполнено успешно", "%s чел. прикреплены к вакансии", true),
        NOT_ATTACH_CANDIDATE("Кандидаты не прикреплены к вакансии", "%s чел. не могут быть прикреплены к вакансии, потому что находятся на этапе %s", false),
        CHANGE_STAGE("Этап подбора изменен", "%s чел. переведен(ы) на этап %s", true),
        CHANGE_STAGE_WITHOUT_TITLE("", "%s чел. переведен(ы) на этап %s", true),
        CHANGE_TO_CURRENT_STAGE("Этап подбора не изменен", "%s чел. не переведен(ы) на этап", false);

        public final String title;
        public final String text;
        public final boolean status;

        MassActionAlerts(String title, String text, boolean status) {
            this.title = title;
            this.text = text;
            this.status = status;
        }

    }


}
