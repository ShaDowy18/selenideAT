package ru.t1.consulting.talentforce.pages.elements.tabs.vacancy;

import com.codeborne.selenide.CollectionCondition;
import com.codeborne.selenide.Condition;
import com.codeborne.selenide.ElementsCollection;
import com.codeborne.selenide.SelenideElement;
import io.qameta.allure.Step;
import lombok.Getter;
import ru.t1.consulting.talentforce.pages.components.regular.RegularButton;
import ru.t1.consulting.talentforce.pages.elements.Element;
import ru.t1.consulting.talentforce.pages.vacancies.VacancyViewPage;
import ru.t1.consulting.talentforce.testdata.entitiesManager.CandidateManager;

import java.util.List;

import static com.codeborne.selenide.Condition.*;
import static com.codeborne.selenide.Selenide.*;

/**
 * Класс панели "Этапы подбора"
 */
public class SelectionStageVacancyTab extends Element {

    ElementsCollection listStage = $$x("//div[@class='vacancy-stage']");

    public SelectionStageVacancyTab() {
        super($x("//div[contains(@class,'vacancies-tab')] "));
    }

    public VacancyViewPage getVacancyViewPage() {
        return new VacancyViewPage();
    }

    /**
     * Клик по кнопке
     */
    public SelectionStageVacancyTab clickButton(String name) {
        RegularButton.byText(name, getSelf()).click();
        return this;
    }

    @Step("Проверить доступность всех элементов панели")
    public SelectionStageVacancyTab checkElements(List<String> listStages) {
        RegularButton.byText("Показать все", getSelf()).checkClickable(true);
        RegularButton.byText("Скрыть все", getSelf()).checkClickable(true);
        RegularButton.byText("Этапы подбора", getSelf()).checkClickable(true);
        $$x("//div[@class='vacancy-stage']/div/p").shouldHave(CollectionCondition.texts(listStages));
        return this;
    }

    @Step("Кликнуть на этап подбора")
    public SelectionStageVacancyTab clickStage(CandidateManager.SelectionStage stage) {
        listStage.find(text(stage.getName())).shouldBe(clickable).click();
        return this;
    }

    @Step("Проверить этап подбора")
    public SelectionStageVacancyTab checkStage(CandidateManager.SelectionStage stageName, int count, boolean expectedDisplayed) {
        SelenideElement stage = listStage.find(text(stageName.getName())).shouldBe(visible);
        stage.$x("./p[@class='vacancy-stage__count']").shouldHave(text(String.valueOf(count)));
        stage.$x(".//img[@alt='icon']").shouldHave(expectedDisplayed ?
                attributeMatching("src", ".*EyeOpen.svg") :
                attributeMatching("src", ".*EyeCrossed.svg"));
        stage.$x(".//img[@alt='icon']").shouldHave(expectedDisplayed ?
                attribute("class", "vacancy-stage__picture") :
                attribute("class", "vacancy-stage__picture vacancy-stage__picture--disabled"));
        stage.$x(".//p[contains(@class,'vacancy-stage__name')]").shouldHave(expectedDisplayed ?
                attribute("class", "vacancy-stage__name") :
                attribute("class", "vacancy-stage__name vacancy-stage--disabled"));
        return this;
    }

    public void checkCandidatesCountOnStage(CandidateManager.SelectionStage stageName, int count) {
        checkCandidatesCountOnStage(stageName.getName(), count);
    }

    @Step("Проверить количество кандидатов на выбранном этапе")
    public void checkCandidatesCountOnStage(String stageName, int count) {
        listStage.find(text(stageName)).$x("./p").shouldBe(visible).shouldHave(text(String.valueOf(count)));
    }

    @Step("Проверка видимости всех этапов")
    public SelectionStageVacancyTab checkStages(boolean expectedDisplayed) {
        listStage.asFixedIterable().forEach(stage -> stage.$x(".//img[@alt='icon']").shouldHave(expectedDisplayed ?
                attributeMatching("src", ".*EyeOpen.svg") :
                attributeMatching("src", ".*EyeCrossed.svg")));
        return this;
    }

    @Step("Выбрать вкладку \"{tabName}\"")
    public SelectionStageVacancyTab selectTab(SelectionSidebarTabs tab) {
        actions().moveToElement($x(tab.xpath)).build().perform();
        getSelf().$x(tab.xpath).click();
        return this;
    }

    @Step("Проверить активную вкладку")
    public SelectionStageVacancyTab checkActiveTab(SelectionSidebarTabs tab) {
        getSelf().$x(tab.xpath).shouldHave(Condition.attributeMatching("class", ".*is-active.*"));
        return this;
    }

    @Step("Скрыть панель")
    public void closePanel() {
        RegularButton.byText("Этапы подбора", getSelf()).click();
        getSelf().shouldNotBe(visible);
        new VacancyViewPage();
    }

    @Getter
    public enum SelectionSidebarTabs {
        VACANCY(".//div[@id='tab-vacancy']"),
        CANDIDATE(".//div[@id='tab-candidate']");

        private final String xpath;

        SelectionSidebarTabs(String xpath) {
            this.xpath = xpath;
        }
    }

}

