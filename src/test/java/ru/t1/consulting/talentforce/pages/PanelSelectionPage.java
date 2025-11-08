package ru.t1.consulting.talentforce.pages;

import com.codeborne.selenide.CollectionCondition;
import com.codeborne.selenide.Condition;
import com.codeborne.selenide.Selenide;
import com.codeborne.selenide.SelenideElement;
import io.qameta.allure.Step;
import lombok.Getter;
import org.openqa.selenium.By;
import ru.t1.consulting.talentforce.db.model.CandidateModel;
import ru.t1.consulting.talentforce.db.model.VacancyModel;
import ru.t1.consulting.talentforce.pages.candidates.CandidateViewPage;
import ru.t1.consulting.talentforce.pages.elements.Element;
import ru.t1.consulting.talentforce.pages.elements.blocks.CommunicationBlock;
import ru.t1.consulting.talentforce.pages.vacancies.VacancyViewPage;
import ru.t1.consulting.talentforce.utils.annotation.Page;
import ru.t1.consulting.talentforce.utils.annotation.Title;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import static com.codeborne.selenide.Selenide.*;
import static io.qameta.allure.Allure.step;
import static org.assertj.core.api.Assertions.assertThat;
import static ru.t1.consulting.talentforce.testdata.entitiesManager.CandidateManager.MeansOfCommunication.*;


/**
 * Класс для работы со страницей "Панель подбора"
 *
 * @deprecated
 */

@Title(name = "Панель подбора")
@Page(url = "/index.php?module=panel_Selection")
@Deprecated
public class PanelSelectionPage extends BasePage {


    //Локатор списка карточек кандидатов
    private final String candidateList = "//div[@class='selection-page__candidate']";
    //Локатор наименования вакансии по ее ID
    private final String vacancyNameLocator = "//a[@class='vacancy-name' and contains(@href,'%s')]";
    //Локатор для элемента этапа подбора(по наименованию)
    private final String stageBoxLocator = "//p[text()='%s']/ancestor::div[contains(@class,'right-panel-card')][1]";
    SelenideElement totalCountVacancies = $x("//p[@class='content-top__work-text']"); //Общее количество открытых вакансий
    SelenideElement nameCurrentVacancy = $x("//a[@class='vacancy-name']"); //Наименование текущей открытой вакансии
    SelenideElement checkBoxSelectAll = $x("//label[contains(@class,'message__area-checkbox')]"); //Чек-бокс "Выбрать все"
    SelenideElement countCandidatesOnCurrentVacancy = $x("//span[@class='dialog-panel__selection-label']"); //Количество кандидатов на текущей открытой вакансии
    SelenideElement searchVacancyInput = $x("//div[@class='left-panel__search']//div[contains(@class, 'el-input--prefix')]/input"); //Поле поиска вакансии
    SelenideElement sortVacancyField = $x("//div[@class='left-panel__search']//div[contains(@class, 'el-input--suffix')]/input"); //Поле сортировки поиска
    @Getter
    CommunicationBlock communicationBlock = new CommunicationBlock();

    public CandidateBlock getCandidateBlock(final String idCandidate) {
        return new CandidateBlock(idCandidate);
    }

    @Step("Поиск вакансии")
    public PanelSelectionPage searchVacancy(final String idVacancy) {
        totalCountVacancies.shouldBe(Condition.visible, Duration.ofSeconds(90));
        //локатор раскрытия вакансии по ее ID
        String vacancyLocator = "//a[contains(@href,'%s') and @class='vacancy-name']/following::button[@class='button-info'][1]/*[name()='svg']";
        $x(String.format(vacancyLocator, idVacancy)).click();
        $$x("//div[@class='stage-box']").asFixedIterable().forEach(el -> el.shouldBe(Condition.visible));
        return this;
    }

    @Step("Переход на страницу вакансии")
    public VacancyViewPage goToVacancy(final String idVacancy) {
        totalCountVacancies.shouldBe(Condition.visible, Duration.ofSeconds(30));
        $x(String.format(vacancyNameLocator, idVacancy)).shouldBe(Condition.visible, Condition.enabled).click();
        $x("//a[@class='name-big primary']").shouldBe(Condition.visible);
        return page(VacancyViewPage.class);
    }

    @Step("Проверить, что отображается текст \"Открыто вакансий - {countVacanciesCards}\"")
    public void checkNumberOfVacancyCards(int countVacanciesCards) {
        String text = "Открыто вакансий - " + countVacanciesCards;
        totalCountVacancies.shouldHave(Condition.exactText(text), Duration.ofSeconds(60));
    }

    @Step("Получить количество отображаемых карточек вакансии")
    public int getCountVacancyCard() {
        //Локатор списка карточек вакансий
        String vacancyList = "//div[@class='box']";
        return $$(By.xpath(vacancyList)).size();
    }

    @Step("Получить количество отображаемых карточек кандидатов")
    public int getCountCandidateCard() {
        return $$(By.xpath(candidateList)).size();
    }

    @Step("Отображение кнопки \"Выбрать все\"")
    public void checkButtonBoxSelectAll() {
        checkBoxSelectAll.shouldBe(Condition.visible);
    }

    @Step("Проверка отображения информации о вакансии")
    public void checkInformationAboutVacancy(VacancyModel vacancy) {
        $x(String.format(vacancyNameLocator, vacancy.getId())).shouldHave(Condition.text(vacancy.getName()), Duration.ofSeconds(30));
        String vacancyBox = String.format("//div[@class='box' and .//a[contains(@href,'%s')]]", vacancy.getId());
        $x(vacancyBox + "//span").shouldHave(Condition.text(vacancy.getHrpac_vacancy_user_name()));
        $x(vacancyBox + "//button").shouldBe(Condition.visible);
        $x(vacancyBox + "//div[@class='el-progress-bar__outer']").shouldBe(Condition.visible);
        $x(vacancyBox + "//p[@class='text__candidate']").shouldBe(Condition.visible);
        $x(vacancyBox + "//p[@class='text__about text__about-grey']").shouldHave(Condition.text(sql.getSQLVacancies().getLocationVacancy(vacancy.getId())));
    }

    @Step("Проверка отображениея информации на панели подбора")
    public PanelSelectionPage checkAllFieldsPanelSelection(int countVacancyCards) {
        checkNumberOfVacancyCards(countVacancyCards);
        assertThat(getCountVacancyCard()).as("Проверка количества отображаемых карточек вакансии").isEqualTo(countVacancyCards);
        checkButtonBoxSelectAll();
        countCandidatesOnCurrentVacancy.shouldHave(Condition.text("Показано 0 из 0"));
        searchVacancyInput.shouldBe(Condition.visible);
        sortVacancyField.shouldBe(Condition.visible);
        $x("//h3").shouldHave(Condition.text("Список пуст"));
        $x("//div[@class='empty-list content-center__list']//span").shouldHave(Condition.text("Чтобы увидеть кандидатов, выберите нужную вакансию"));
        return this;
    }


    @Step("Клик по кнопке \"Выбрать все\"")
    public void clickSelectAll() {
        checkBoxSelectAll.hover().click();
        Selenide.sleep(2000);
    }


    @Step("Проверка количества прикрепленных кандидатов к вакансии; expected: {expected}")
    public PanelSelectionPage checkCurrentCountCandidateOnVacancy(final String idVacancy, int expected) {
        String count = $x(String.format("//a[@class='vacancy-name' and contains(@href,'%s')]/following::p[@class='text__candidate'][1]", idVacancy))
                .shouldBe(Condition.visible, Duration.ofSeconds(60))
                .getText();
        count = count.substring(0, count.indexOf(" "));
        assertThat(count).as("Проверка совпадения количества кандидатов на вакансии").isEqualTo(String.valueOf(expected));
        return this;
    }

    @Step("Проверка отображения карточек кандидатов на открытой вакансии; expected: {expected}")
    public PanelSelectionPage checkCountCardCandidateOnVacancy(int expected) {
        $$x(candidateList).shouldBe(CollectionCondition.sizeGreaterThanOrEqual(expected), Duration.ofSeconds(20));
        return this;
    }

    @Step("Проверка количества кандидатов на всех этапах; expectedCount: {count}")
    public PanelSelectionPage checkCandidatesCountOnAllStages(int count) {
        List<Integer> counts = new ArrayList<>();
        $$x("//div[contains(@class,'right-panel-card')]//p[contains(.,'кандидат')]")
                .shouldBe(CollectionCondition.sizeGreaterThan(0), Duration.ofSeconds(20))
                .asFixedIterable()
                .forEach(el ->
                        counts.add(Integer.parseInt(el.getText().substring(0, el.getText().indexOf("канд") - 1))));
        int sum = counts.stream().reduce(Integer::sum).get();
        assertThat(sum).as("Проверка суммы количества кандидатов на всех этапах").isEqualTo(count);
        return this;
    }

    @Step("Проверка количества кандидатов на выбранном этапе; stage: {stage}, expectedCount: {count}")
    public PanelSelectionPage checkCandidatesCountOnStage(String stage, int count) {
        $x(String.format("//div[contains(@class,'right-panel-card')]//p[@class='items-title' and text()='%s']/following::p[contains(.,'кандидат')][1]", stage))
                .shouldBe(Condition.visible, Duration.ofSeconds(40))
                .scrollIntoView(false)
                .shouldHave(Condition.text(String.valueOf(count)));
        return this;
    }

    @Step("Проверка активности этапа; stage: {nameStage}, expectedActivity: {activity}")
    public PanelSelectionPage checkActivityStage(final String nameStage, boolean activity) {
        String classValue = "right-panel-card ";
        $x(String.format(stageBoxLocator, nameStage))
                .shouldHave(activity ? Condition.attribute("class", classValue + "selected") :
                        Condition.attribute("class", classValue + "disabled"));
        return this;
    }

    @Step("Проверка, что этап выбран; stage: {nameStage}, expectedActivity: {activity}")
    public PanelSelectionPage checkSelectedStage(final String nameStage, boolean selected) {
        String classValue = "right-panel-card";
        $x(String.format(stageBoxLocator, nameStage))
                .shouldHave(selected ? Condition.attribute("class", classValue + " selected") :
                        Condition.attribute("class", classValue));
        return this;
    }

    @Step("Проверка отображения и сортировки по дате изменения списка кандидатов на вакансии")
    public PanelSelectionPage checkListCandidatesOnVacancy(List<String> listFIOExpected) {
        List<String> listFIOActual = new ArrayList<>();
        $$x("//a[@class='candidate__name-big']")
                .shouldBe(CollectionCondition.sizeGreaterThan(0), Duration.ofSeconds(10))
                .asFixedIterable()
                .forEach(el -> listFIOActual.add(Objects.requireNonNull(el.getAttribute("outerText"))
                        .replace("\n", " ")));
        assertThat(listFIOActual).as("Проверяем совпадение списоков ФИО").isEqualTo(listFIOExpected);
        return this;
    }

    @Step("Клик по этапу подбора; stage {nameStage}")
    public PanelSelectionPage clickStageBox(final String nameStage) {
        $x(String.format(stageBoxLocator, nameStage)).click();
        $x(String.format(stageBoxLocator, nameStage)).shouldBe(Condition.visible, Duration.ofSeconds(30));
        return this;
    }

    public PanelSelectionPage closeVacancyInfo() {
        step("Клик по кнопке закрыть (крестик)", () ->
                $x("//button[@class='button-info']").shouldBe(Condition.visible, Duration.ofSeconds(30)).click());
        return this;
    }
    //TODO вынести блок отдельным классом(?), в конструкторе указать используемую страницу(для локатора)

    public enum TabsAdditionalInfo {
        CONTACTS("Контакты"),
        EXPERIENCE("Опыт работы"),
        COMMENTS("Комментарии"),
        COMMUNICATIONS("Коммуникации"),
        HISTORY("История"),
        CHECK_LIST("Чек-лист"),
        DOCUMENTS("Комментарии");

        @Getter
        private final String tabName;

        TabsAdditionalInfo(String tabName) {
            this.tabName = tabName;
        }
    }

    /**
     * Класс для работы с блоком карточки кандидата
     */
    public static class CandidateBlock extends Element {


        public CandidateBlock(final String idCandidate) {
            super($x("//div[@class='selection-page__candidate' and .//a[contains(@href,'" + idCandidate + "')]][1]"));
        }

        @Step("Переход на страницу кандидата")
        public CandidateViewPage goToCandidate() {
            String fioCandidate = ".//a[@class='candidate__name-big']";
            getSelf().$x(fioCandidate).hover().click();
            return page(CandidateViewPage.class);
        }

        @Step("Переход на вкладку \"{tabName}\"")
        public CandidateBlock goToTab(TabsAdditionalInfo tabName) {
            getSelf().$x(String.format(".//div[@role='tab' and text()='%s']", tabName.getTabName()))
                    .shouldBe(Condition.visible)
                    .click();
            return this;
        }

        @Step("Проверить, что контакт {contactName} == {value}")
        public CandidateBlock checkContact(String contactName, String value, boolean partialMatch) {
            if (partialMatch)
                getSelf().$x(".//div[@aria-labelledby='tab-contacts']//a[@title='" + contactName + "']")
                        .shouldHave(Condition.attributeMatching("href", value));
            else getSelf().$x(".//div[@aria-labelledby='tab-contacts']//a[@title='" + contactName + "']")
                    .shouldHave(Condition.attribute("href", value));
            return this;
        }

        @Step("Проверить весь список контактов")
        public CandidateBlock checkContacts(String candidateId) {
            //todo не юзать проверки в классах страниц
            checkContact("E-Mail", "mailto:" + sql.getSQLCandidates().getValueCommunication(candidateId, EMAIL), false);
            step("Проверить, что кнопка копирования почты кликабельна",
                    () -> getSelf().$x(".//button[@class='copy-button']").shouldBe(Condition.visible, Condition.enabled));
            checkContact("Telegram", ".*" + sql.getSQLCandidates().getValueCommunication(candidateId, TELEGRAM), true);
            checkContact("Facebook", sql.getSQLCandidates().getValueCommunication(candidateId, FACEBOOK), false);
            checkContact("Хабр.Карьера", sql.getSQLCandidates().getValueCommunication(candidateId, HABR), false);
            checkContact("LinkedIn", sql.getSQLCandidates().getValueCommunication(candidateId, LINKED_IN), false);
            checkContact("Сайт", sql.getSQLCandidates().getValueCommunication(candidateId, SITE), false);
            checkContact("Skype", ".*" + sql.getSQLCandidates().getValueCommunication(candidateId, SKYPE) + ".*", true);
            return this;
        }

        @Step("Включить/выключить переключатель \"Раскрыть весь опыт работы\"")
        public CandidateBlock openWholeExperience(boolean enableSwitch) {
            SelenideElement switchElem = getSelf().$x(".//div[contains(@class, 'el-switch')]");
            switchElem.shouldBe(Condition.visible, Condition.enabled);
            if (enableSwitch) {
                if (!Objects.requireNonNull(switchElem.getAttribute("class")).contains("is-checked"))
                    switchElem.click();
            } else {
                if (Objects.requireNonNull(switchElem.getAttribute("class")).contains("is-checked"))
                    switchElem.click();
            }
            return this;
        }

        @Step("Проверка отображения комментария с текстом; textExpected: {textExpected}")
        public CandidateBlock checkComments(final String textExpected) {
            getSelf().$$x(".//div[@class='message-text']").shouldHave(CollectionCondition.containExactTextsCaseSensitive(textExpected));
            return this;
        }

        @Step("Проверка отображения сообщения в коммуникация с текстом; textExpected {textExpected}")
        public CandidateBlock checkCommunicationMessage(final String textExpected) {
            getSelf().$$x(".//div[@class='message-item__text']").shouldHave(CollectionCondition.containExactTextsCaseSensitive(textExpected));
            //TODO дописать локатор
            return this;
        }

        @Step("Проверка отображения опыта работы")
        public CandidateBlock checkWorkExperience() {
            setSwitchWorkExperience(true);
            //TODO дописать когда появится база на стейдже
            return this;
        }

        @Step("Перевести свитчер \"Раскрыть весь опыт работы\" в положение: {status}")
        public CandidateBlock setSwitchWorkExperience(boolean status) {
            SelenideElement switchElement = getSelf().$x(".//p[text()='Раскрыть весь опыт работы']/following::div[@role='switch']");
            if (status) {
                if (switchElement.getAttribute("aria-checked") == null)
                    switchElement.click();
            } else if (Objects.requireNonNull(switchElement.getAttribute("aria-checked")).contains("true"))
                switchElement.click();
            return this;
        }

        @Step("Добавить новый комментарий с типом \"Виден только рекрутерам\": {toRecruiter}")
        public CandidateBlock inputComment(final String textComment, boolean toRecruiter) {
            getSelf().$x(".//div[@aria-label='Rich Text Editor, main']/p").sendKeys(textComment);
            if (toRecruiter)
                getSelf().$x("//label[contains(@class,'checkbox') and contains(.,'Виден только рекрутерам')]").click();
            getSelf().$x(".//*[local-name()='svg' and @class='message__area-button']").click();
            return this;
        }

        @Step("Проверка заполненности полей в карточке кандидата")
        public CandidateBlock checkFieldsCardCandidate(CandidateModel candidate) {
            step("Проверка ФИО кандидата", () -> {
                getSelf().$x(".//a[@class='candidate__name-big']")
                        .shouldHave(Condition.text(candidate.getLast_name() + " " + candidate.getFirst_name() + " " + candidate.getMiddle_name()));
            });
            step("Проверка локации", () -> {
                getSelf().$x(".//div[@class='candidate__property-item'][1]//p").shouldHave(Condition.text(sql.getCities(candidate.getHrpac_cities_id_c())));
            });
            step("Проверка желаемой должности", () -> {
                getSelf().$x(".//div[@class='candidate__property-item'][2]//p").shouldHave(Condition.text(candidate.getSpecialty()));
            });
            step("Проверка рекрутера, добавившего кандидата", () -> {
                getSelf().$x(".//div[@class='candidate__property-item'][3]//p")
                        .shouldHave(Condition.text(sql.getSQLUsers().getUserById(candidate.getCreated_by()).getLast_name()))
                        .shouldHave(Condition.text(sql.getSQLUsers().getUserById(candidate.getCreated_by()).getFirst_name()));
            });
            step("Проверка этапа подбора", () ->
                    getSelf().$x(".//input[@class='el-input__inner']").shouldHave(Condition.value("Добавлен"))
                            .click());
            step("Проверка раскрытия списка всех этапов", () -> {
                getSelf().$$x(".//div[contains(@x-placement,'bottom-start')]//li")
                        .asDynamicIterable()
                        .forEach(el -> el.should(Condition.visible));
                getSelf().$x(".//input[@class='el-input__inner']").click(); //закрыть раскрывшийся список
            });
            return this;
        }

    }

}
