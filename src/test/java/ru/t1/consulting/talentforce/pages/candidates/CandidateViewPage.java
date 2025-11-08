package ru.t1.consulting.talentforce.pages.candidates;

import com.codeborne.selenide.*;
import io.qameta.allure.Step;
import lombok.Getter;
import lombok.SneakyThrows;
import org.assertj.core.api.Fail;
import ru.t1.consulting.talentforce.db.model.CandidateModel;
import ru.t1.consulting.talentforce.pages.BasePage;
import ru.t1.consulting.talentforce.pages.components.regular.RegularButton;
import ru.t1.consulting.talentforce.pages.elements.blocks.CommunicationBlock;
import ru.t1.consulting.talentforce.pages.elements.modalwindows.candidates.AddContactModalWindow;
import ru.t1.consulting.talentforce.pages.elements.modalwindows.candidates.EventEditModalWindow;
import ru.t1.consulting.talentforce.pages.elements.modalwindows.candidates.NewEmailSendModalWindow;
import ru.t1.consulting.talentforce.pages.elements.table.DocumentTable;
import ru.t1.consulting.talentforce.pages.elements.tabs.CommentTab;
import ru.t1.consulting.talentforce.pages.elements.tabs.DocumentTab;
import ru.t1.consulting.talentforce.pages.elements.tabs.candidates.*;
import ru.t1.consulting.talentforce.testdata.entitiesManager.CandidateManager.MeansOfCommunication;
import ru.t1.consulting.talentforce.utils.annotation.Page;
import ru.t1.consulting.talentforce.utils.annotation.Title;

import java.time.Duration;
import java.util.List;

import static com.codeborne.selenide.Condition.*;
import static com.codeborne.selenide.Selenide.*;
import static io.qameta.allure.Allure.step;
import static java.time.Duration.ofSeconds;
import static ru.t1.consulting.talentforce.pages.candidates.CandidateViewPage.CandidateValues.GENDER;
import static ru.t1.consulting.talentforce.pages.candidates.CandidateViewPage.TagType.GLOBAL_TAG;
import static ru.t1.consulting.talentforce.testdata.entitiesManager.CandidateManager.MeansOfCommunication.*;


/**
 * Класс для работы со страницей карточки Кандидата
 */

@Title(name = "Карточка кандидата")
@Page(url = "candidates/{0}")
public class CandidateViewPage extends BasePage {

    SelenideElement iconAdditionalActions = $x("//div[@class='candidate-card__top']//div[contains(@class,'actions-menu')]"); //Кнопка раскрытия списка дополнительный действий
    SelenideElement closeButton = $x("//div[@class='candidate-card__top-close']//button"); //Кнопка закрытия карточки кандидата
    SelenideElement sendEmailButton = $x("//button[.//*[contains(@src,'EmailOutgoing')]]"); //Кнопка отправки сообщения
    SelenideElement contactsBlock = $x("//div[@class='contact-frame']"); //Блок с контактами
    //----------------------------------------------------------------------------------------------------------------------
    SelenideElement loadingMask = $x("//div[@class='el-loading-mask']"); //иконка загрузки

    @Getter
    CommunicationBlock communicationBlock = new CommunicationBlock();
    @Getter
    DocumentTable documentTable = new DocumentTable();
    @Getter
    ResumeTab resumeTab = new ResumeTab();
    @Getter
    CheckListTab checkListTab = new CheckListTab();
    @Getter
    DuplicatesTab duplicatesTab = new DuplicatesTab();
    @Getter
    CommentTab commentTab = new CommentTab();
    @Getter
    CommunicationsTab communicationsTab = new CommunicationsTab();
    @Getter
    HistoryTab historyTab = new HistoryTab();
    @Getter
    DocumentTab documentTab = new DocumentTab();

    //----------------------------------------------- НОВЫЙ ИНТЕРФЕЙС --------------------------------------------------
    @Step("Получить ID текущего кандидата")
    public String getIdCandidateFromUrl() {
        $x("//div[@class='row-name']").shouldBe(visible, ofSeconds(10));
        String idPages = WebDriverRunner.url();
        if (idPages.contains("/compare/"))
            return idPages.substring(idPages.indexOf("/compare/") + 9);
        else
            return idPages.substring(idPages.indexOf("candidates/") + 11);
    }

    @Step("Проверить \"Хлебные крошки\" модуля Кандидаты")
    public CandidateViewPage checkBreadCrumbs(String... breadCrumb) {
        $x("//div[@class='module-part']//img[contains(@src,'Users')]").shouldBe(visible);
        for (String header : breadCrumb) {
            $x("//*[@class='bread-crumbs']")
                    .shouldHave(text(header));
        }
        return this;
    }

    @Step("Проверить текст под \"хлебными крошками\"")
    public CandidateViewPage checkMessageBelowBreadCrumbs(String... message) {
        for (String mes : message) {
            $$x("//div[@class='secondary-label']//p").find(text(mes)).shouldBe(visible);
        }
        return this;
    }

    public CandidateViewPage checkButtonActivity(String buttonName, boolean expectedActivity) {
        RegularButton.byText(buttonName).checkClickable(expectedActivity);
        return this;
    }

    public CandidateViewPage checkButtonVisibility(String buttonName, boolean expectedVisibility) {
        RegularButton.byText(buttonName).checkVisible(expectedVisibility);
        return this;
    }

    public CandidateViewPage clickButton(String buttonName) {
        RegularButton.byText(buttonName).click();
        return this;
    }

    @Step("Проверить отображение кнопки редактирования кандидата (пиктограмма \"Ручка\"")
    public CandidateViewPage checkEditCandidateButton(boolean expectedVisibility) {
        $x("//button[.//img[contains(@src,'Edit')]]").shouldBe(expectedVisibility ? visible : not(visible));
        return this;
    }

    @Step("Перейти к редактированию кандидата (клик на пиктограмму \"Ручка\")")
    public CandidateEditPage goToEditCandidate() {
        $x("//button[.//img[contains(@src,'Edit')]]").click();
        return page(CandidateEditPage.class);
    }

    @Step("Открыть панель \"Этапы подбора\"")
    public SelectionStageCandidateTab openSelectionStagesPanel() {
        if (!new SelectionStageCandidateTab().getSelf().is(visible, Duration.ofSeconds(10)))
            clickButton("Этапы подбора");
        return new SelectionStageCandidateTab();
    }

    @Step("Проверить отображение кнопки закрытия карточки кандидата (\"х\")")
    public void checkCloseButton() {
        closeButton.shouldBe(visible, enabled);
    }

    @Step("Закрыть карточку кандидата (нажать \"х\")")
    public CandidatePage clickCloseButton() {
        closeButton.shouldBe(visible, enabled).click();
        return page(CandidatePage.class);
    }

    public CandidateAttachmentPage clickOnButtonTakeOn() {
        clickButton("Прикрепить к вакансии");
        return new CandidateAttachmentPage();
    }

    public CandidateViewPage checkSendEmail(boolean expectedVisible) {
        sendEmailButton.shouldBe(expectedVisible ? visible : not(visible));
        return this;
    }

    public NewEmailSendModalWindow clickSendEmail() {
        sendEmailButton.click();
        $x("//div[@class='el-dialog__header']/*").shouldBe(visible, enabled);
        return new NewEmailSendModalWindow();
    }

    public NewEmailSendModalWindow clickSendEmail(Boolean successConfiguredEmail) {
        sendEmailButton.click();
        $x("//div[@class='el-dialog__header']/*").shouldBe(visible, enabled);
        return new NewEmailSendModalWindow(successConfiguredEmail);
    }

    @Step("Нажать \"Событие\" в карточке кандидата")
    public EventEditModalWindow clickCreateMeeting() {
        clickButton("Событие");
        step("Открылся попап назначения встречи", () ->
                $x("//div[@class='el-dialog']").shouldBe(visible, enabled));
        return new EventEditModalWindow();
    }

    /**
     * выпадающее меню "Дополнительные действия" (3 точки)
     **/

    @Step("Проверить отображения кнопки \"Дополнительные действия\" (3 точки)")
    public CandidateViewPage checkMenuItem() {
        iconAdditionalActions.shouldBe(Condition.visible.because("Кнопка выпадающего меню"));
        return this;
    }

    @Step("Перейти в раздел \"Дополнительные действия\"")
    public CandidateViewPage clickMenuItem() {
        iconAdditionalActions.click();
        $x("//ul[contains(@x-placement,'bottom-end')]").shouldBe(visible);
        return this;
    }

    @Step("Проверить отображения списка выпадающего меню \"Дополнительные действия\"")
    public CandidateViewPage checkListAction(String... action) {
        $$x("//ul[contains(@x-placement,'bottom-end')]/li").shouldHave(CollectionCondition.textsInAnyOrder(action));
        return this;
    }

    @Step("Проверить видимость действия {action} в списке дополнительных действий - {expectedClickable}")
    public CandidateViewPage checkActionVisibility(String action, boolean expectedVisibility) {
        $x("//ul[contains(@x-placement,'bottom-end')]/li[.//p[contains(text(),'" + action + "')]]")
                .shouldBe(expectedVisibility ? visible : not(visible));
        return this;
    }

    @Step("Выбрать значения в меню \"Дополнительные действия\"")
    public CandidateViewPage selectActionInMenu(String action) {
        $x("//li[.//*[contains(text(), '" + action + "')]]").click();
        return this;
    }

    @Step("Добавить новый контакт")
    public AddContactModalWindow addContact() {
        clickMenuItem();
        selectActionInMenu("Добавить контакт");
        return page(AddContactModalWindow.class);
    }

    /**
     * Основной информации на странице кандидата
     **/

    @Step("Проверить отображение фотографии кандидата")
    public CandidateViewPage checkCandidatePhoto() {
        $x("//span[contains(@class,'el-avatar--square')]//img").shouldBe(visible);
        return this;
    }

    @Step("Проверить отсутствие фотографии кандидата, аватар сгенерирован из первых букв Имени и Фамилии")
    public CandidateViewPage checkCandidateWithoutPhoto(CandidateModel candidate) {
        String FI = (candidate.getLast_name() == null ? "" : String.valueOf(candidate.getLast_name().charAt(0)))
                + candidate.getFirst_name().charAt(0);
        $x("//div[@class='avatar row-photo']").shouldBe(visible).shouldHave(text(FI));
        return this;
    }

    @Step("Проверить отсутствие фотографии кандидата, аватар сгенерирован из первых букв Имени и Фамилии")
    public CandidateViewPage checkCandidateWithoutPhoto(String lastName, String firstName) {
        $x("//div[@class='avatar row-photo']").shouldBe(visible)
                .shouldHave(text(String.valueOf(lastName.charAt(0)) + firstName.charAt(0)));
        return this;
    }

    public CandidateViewPage checkCandidateFio(CandidateModel candidate) {
        checkCandidateFio(candidate.getLast_name() + " " + candidate.getFirst_name() + " " + candidate.getMiddle_name());
        return this;
    }

    @Step("Проверить отображение \"ФИО кандидата\" - {fio}")
    public CandidateViewPage checkCandidateFio(String fio) {
        $x("//p[@class='bread-crumbs__label--black bread-crumbs__label']").shouldBe(Condition.visible, Condition.enabled)
                .shouldHave(Condition.partialText(fio));
        return this;
    }

    @Step("Проверка отображения \"ФИО кандидата\" - {fio}")
    public CandidateViewPage checkExactCandidateFio(String fio) {
        $x("//div[@class='row-name']").shouldBe(Condition.visible, Condition.enabled)
                .shouldHave(Condition.exactText(fio));
        return this;
    }

    @Step("Проверка поле пол")
    public void checkGender(String gender) {
        String genderValue;
        if (gender.equals("FEMALE")) genderValue = "Женский";
        else genderValue = "Мужской";
        checkField(GENDER, genderValue);
    }

    @Step("Проверить что значение поля {candidateValues.valueName} - {value}")
    public CandidateViewPage checkField(CandidateValues candidateValues, String value) {
        switch (candidateValues.valueType) {
            case "string" -> $x("//div[normalize-space(text())='" + candidateValues.valueName + "']/following::p[1]")
                    .scrollIntoView("{block: \"center\"}")
                    .shouldBe(visible).shouldHave(text(value));
            case "tag" ->
                    $$x("//div[h3[text()='" + candidateValues.valueName + "']]//span[contains(@class, 'tags-item')]")
                            .shouldHave(CollectionCondition.containExactTextsCaseSensitive(value));
            case "strings" ->
                    $x("//h3[text()='" + candidateValues.valueName + "']/following::div[@class='group-field-item'][1]")
                            .scrollIntoView("{block: \"center\"}")
                            .shouldBe(visible).shouldHave(text(value));
            default -> Fail.fail("Неизвестный тип элемента " + candidateValues.valueType);
        }
        return this;
    }

    @Step("Проверить, что отсутствуют данные по полю, отображается текст \"нет данных\"")
    public CandidateViewPage checkDataAbsenceInField(CandidateValues candidateValues) {
        $x("//div[normalize-space(text())='" + candidateValues.valueName + "']/following::div[1]").shouldHave(text("нет данных"));
        return this;
    }

    public CandidateViewPage checkNoContact(String contact, boolean expectedVisibility) {
        step("Проверить, что контакт типа \"" + contact + "\" отображается: " + expectedVisibility, () ->
                $x("//div[@class='contact-frame-socials' and .//p[normalize-space(text())='" + contact + "']]")
                        .shouldBe(expectedVisibility ? visible : not(visible)));
        return this;
    }

    /**
     * Контакты
     **/

    @Step("Проверить количество отображаемых контактов")
    public CandidateViewPage checkContactsCount(int countContacts) {
        $$x("//div[@class='contact-frame']//*[@class='links']").shouldHave(CollectionCondition.size(countContacts));
        return this;
    }

    public CandidateViewPage checkContact(MeansOfCommunication contact, String... values) {
        return checkContact(contact, List.of(values));
    }

    @Step("Проверить, что контакт {contact.value} == {contacts}")
    public CandidateViewPage checkContact(MeansOfCommunication contact, List<String> contacts) {
        ElementsCollection contactsCollection = contactsBlock.$$x("./div[@class='contact-frame-socials' and ./*[text()='" + contact.getValue() + "']]//a");
        for (String value : contacts) {
            switch (contact.getValue()) {
                case "Телефон", "Telegram" ->
                        contactsCollection.find(Condition.attributeMatching("href", ".*" + value)).shouldBe(visible);
                case "Почта" -> {
                    contactsCollection.find(Condition.text(value)).shouldBe(visible).$x("./following::div[1]").shouldBe(visible, enabled);
                    step("Проверить, что кнопка копирования почты кликабельна",
                            () -> contactsCollection.find(Condition.text(value)).shouldBe(Condition.visible, Condition.enabled));
                }
                case "Хабр.Карьера", "LinkedIn", "Facebook", "Сайт" ->
                        contactsBlock.$$x("./div[@class='contact-frame-socials' and ./*[text()='Соц. сети']]//a[contains(text(),'" + contact.getValue() + "')]")
                                .find(Condition.attributeMatching("href", value)).shouldBe(visible);
                case "Skype" ->
                        contactsBlock.$$x("./div[@class='contact-frame-socials' and ./*[text()='Соц. сети']]//a[contains(text(),'" + contact.getValue() + "')]")
                                .find(Condition.attributeMatching("href", ".*" + value + ".*")).shouldBe(visible);
            }
        }
        return this;
    }

    @Step("Проверить, что контакт {contact.value} отсутствует в карточке кандидата")
    public CandidateViewPage checkAbsenceContact(MeansOfCommunication contact) {
        switch (contact.getValue()) {
            case "Телефон", "Telegram", "Почта" ->
                    contactsBlock.$$x("./div[@class='contact-frame-socials' and ./*[text()='" + contact.getValue() + "']]//a")
                            .asFixedIterable().forEach(el -> el.shouldNotBe(visible));
            case "Хабр.Карьера", "LinkedIn", "Facebook", "Сайт", "Skype" ->
                    contactsBlock.$$x("./div[@class='contact-frame-socials' and ./*[text()='Соц. сети']]//a[contains(text(),'" + contact.getValue() + "')]")
                            .asFixedIterable().forEach(el -> el.shouldNotBe(visible));
        }
        return this;
    }

    @Step("Проверить весь список контактов")
    public CandidateViewPage checkContacts(String candidateId) {
        checkContact(PHONE_NUMBER, sql.getSQLCandidates().getValuesCommunication(candidateId, PHONE_NUMBER));
        checkContact(EMAIL, sql.getSQLCandidates().getValuesCommunication(candidateId, EMAIL));
        checkContact(TELEGRAM, sql.getSQLCandidates().getValuesCommunication(candidateId, TELEGRAM));
        checkContact(FACEBOOK, sql.getSQLCandidates().getValuesCommunication(candidateId, FACEBOOK));
        checkContact(HABR, sql.getSQLCandidates().getValuesCommunication(candidateId, HABR));
        checkContact(LINKED_IN, sql.getSQLCandidates().getValuesCommunication(candidateId, LINKED_IN));
        checkContact(SITE, sql.getSQLCandidates().getValuesCommunication(candidateId, SITE));
        checkContact(SKYPE, sql.getSQLCandidates().getValuesCommunication(candidateId, SKYPE));
        return this;
    }


    /**
     * работа с тегами (добавление, проверка)
     **/

    @Step("Добавить тэг в карточке кандидата")
    public void addTag(String nameTag) {
        RegularButton.byText("Тег").click();
        $x("//span[contains(@class,'el-tag new-tag')]//div[@type='text']")
                .shouldBe(visible)
                .sendKeys(nameTag);
    }

    @Step("Добавить тэг в карточке кандидата")
    public CandidateViewPage addTag(String nameTag, TagType tagType, boolean newTag) {
        addTag(nameTag);
        if (newTag) {
            $x("//div[contains(@class, 'tags-popper')]").shouldBe(visible);
            $x("//label[@role='radio' and ./*[text()='" + tagType.tagType + "']]").click();
        } else {
            $x("//div[contains(@class, 'tags-popper')]//span[normalize-space(text())='" + nameTag + "']")
                    .shouldBe(visible, enabled).click();
        }
        return this;
    }

    @Step("Проверить, что в списке значений из справочника тегов отображается текст \"Не найдено...\"")
    public CandidateViewPage checkTagAbsence() {
        $x("//div[contains(@class, 'tags-popper')]")
                .shouldBe(visible)
                .shouldHave(text("Не найдено..."));
        return this;
    }

    @Step("Проверить отображение тэга в карточке кандидата")
    public CandidateViewPage checkAddingTag(String nameTag, TagType tagType) {
        $x("//div[@class='tag-box']/span[normalize-space(text())='" + nameTag + "']").shouldBe(Condition.visible)
                .shouldHave(cssValue("background-color",
                        tagType.equals(GLOBAL_TAG) ? "rgba(0, 136, 255, 1)" : "rgba(233, 237, 242, 1)"));
        return this;
    }

    @Step("Проверка отображения тэга в карточке кандидата")
    public CandidateViewPage checkAddingTag(String nameTag) {
        $x("//div[@class='tag-box']/span[normalize-space(text())='" + nameTag + "']").shouldBe(Condition.visible);
        return this;
    }

    @Step("Удалить тег с названием {nameTag}")
    public CandidateViewPage deleteTag(String nameTag) {
        SelenideElement tag = $x("//div[@class='tag-box']/span[normalize-space(text())='" + nameTag + "']");
        tag.$x(".//i").shouldBe(Condition.visible).click();
        tag.shouldNotBe(visible);
        return this;
    }

    /**
     * Работа со вкладками страницы кандидата
     **/
    @Step("Проверить отображение вкладки \"{nameTab}\", ожидается = {isDisplayed}")
    public CandidateViewPage checkSubPanelTabs(String nameTab, Boolean isDisplayed) {
        if (isDisplayed)
            $x("//div[@role='tab' and contains(.,'" + nameTab + "')]").hover()
                    .shouldBe(visible.because("Вкладка " + nameTab));
        else
            $x("//div[@role='tab' and contains(.,'" + nameTab + "')]")
                    .shouldNotBe(visible.because("Вкладка " + nameTab));
        return this;
    }

    public CandidateViewPage checkSubPanelTabDisplayed(String nameTab) {
        step("Проверить, что вкладка " + nameTab + " не отображается", () ->
                $x("//div[@role='tab' and contains(.,'" + nameTab + "')]")
                        .shouldNotBe(visible.because("Вкладка " + nameTab)));
        return this;
    }

    @Step("Проверить, что ни одна вкладка не отображается")
    public void checkSubPanelTabsDisplayed() {
        $x("//div[@role='tab']").shouldNotBe(visible);
    }

    @Step("Проверить, что отображается счетчик дублей")
    public CandidateViewPage checkDuplicateCountDisplayed(Boolean expected, Integer countNum) {
        WebElementCondition condition = partialText(String.valueOf(countNum));
        $x("//div[@role='tab' and contains(.,'Дубли')]")
                .should(expected ? condition : not(condition));
        return this;
    }

    @Step("Переход на вкладку {tabs.name}")
    public CandidateViewPage goToTab(Tabs tabs) {
        SelenideElement tabGroup = $x("//div[@class='el-tabs__nav-wrap is-scrollable is-top']")
                .shouldBe(enabled, Duration.ofSeconds(30))
                .scrollIntoView(false)
                .hover();
        sleep(3000);
        SelenideElement tabElem = $x("//div[@role='tab' and contains(.,'" + tabs.name + "')]").shouldBe(enabled, Duration.ofSeconds(30));
        tabElem.scrollIntoView(false).shouldBe(enabled).hover();
//        actions().moveToElement(tabElem).click().build().perform();
        sleep(2000);
        tabElem.click();
        tabElem.shouldHave(Condition.attribute("aria-selected", "true"));
        loadingMask.shouldNotBe(visible, ofSeconds(10));
        $x("//div[@id='" + tabs.id + "']").shouldBe(visible, enabled);
        return this;
    }

    @SneakyThrows
    @Step("Переход на вкладку {tabs.name}")
    public <T> T goToTab(Tabs tabs, Class<T> expectedModalWindow) {
        SelenideElement tabGroup = $x("//div[@class='el-tabs__nav-wrap is-scrollable is-top']").shouldBe(enabled, Duration.ofSeconds(30));
        tabGroup.scrollIntoView(true).hover();
        SelenideElement tabElem = $x("//div[@role='tab' and contains(.,'" + tabs.name + "')]").shouldBe(enabled, Duration.ofSeconds(30));
        sleep(3000);
        tabElem.scrollIntoView(true).hover().shouldBe(enabled);
        sleep(2000);
        tabElem.click();
        tabElem.shouldHave(Condition.attribute("aria-selected", "true"));
        $x("//div[@id='" + tabs.id + "']").shouldBe(Condition.enabled, ofSeconds(20));
        return expectedModalWindow.getConstructor().newInstance();
    }

    @Getter
    public enum Tabs {
        RESUME("Резюме", "pane-resumes_list"),
        EVENTS("События", "pane-events"),
        HISTORY("История", "pane-audit"),
        CHECKLIST("Чек-лист", "pane-checklist"),
        DUPLICATES("Дубли", "tab-found_duplicates"),
        DOCUMENTS("Документы", "pane-documents"),
        COMMUNICATIONS("Коммуникации", "pane-communications"),
        SELECTION("Подбор", "tab-selection"),
        COMMENTS("Комментарии", "pane-comments"),
        QUESTIONNAIRE("Анкеты", "tab-candidate_questionnaire");

        private final String name;
        @Getter
        private final String id;

        Tabs(String name, String id) {
            this.name = name;
            this.id = id;
        }
    }

    public enum CandidateValues {
        //Основная информация
        LOCATION("Локация", "string"),
        AGE("Возраст", "string"),
        COMMUNICATIONS("Средства Связи", "string"), //только для проверки отсутствия записей
        //Общая информация
        CONSENT_PD("Согласие ПнД", "string"),
        CITIZENSHIP("Гражданство", "string"),
        DATE_ENTERED("Дата создания", "string"),
        RESUME_SOURCE("Источник резюме", "string"),
        BIRTH_DATE("Дата рождения", "string"),
        GENDER("Пол", "string");

        private final String valueName;
        private final String valueType;

        CandidateValues(String valueName, String valueType) {
            this.valueName = valueName;
            this.valueType = valueType;
        }
    }

    public enum TagType {
        GLOBAL_TAG("Общий тег"),
        PRIVATE_TAG("Личный тег");

        private final String tagType;

        TagType(String tagType) {
            this.tagType = tagType;
        }
    }
}
