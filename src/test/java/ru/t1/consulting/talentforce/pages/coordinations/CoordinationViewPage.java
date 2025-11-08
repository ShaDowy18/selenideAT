package ru.t1.consulting.talentforce.pages.coordinations;

import com.codeborne.selenide.*;
import io.qameta.allure.Step;
import lombok.Getter;
import lombok.SneakyThrows;
import org.openqa.selenium.By;
import ru.t1.consulting.talentforce.db.model.CoordinationModel;
import ru.t1.consulting.talentforce.db.model.UserModel;
import ru.t1.consulting.talentforce.pages.components.regular.RegularButton;
import ru.t1.consulting.talentforce.pages.elements.Element;
import ru.t1.consulting.talentforce.pages.elements.modalwindows.ModalWindow;
import ru.t1.consulting.talentforce.pages.elements.modalwindows.RequestActionModalWindow;
import ru.t1.consulting.talentforce.pages.elements.tabs.CommentTab;
import ru.t1.consulting.talentforce.pages.elements.tabs.CoordinationPlanTab;
import ru.t1.consulting.talentforce.pages.elements.tabs.DocumentTab;
import ru.t1.consulting.talentforce.pages.elements.tabs.OfferTab;
import ru.t1.consulting.talentforce.pages.elements.tabs.vacancy.HistoryTab;
import ru.t1.consulting.talentforce.pages.vacancies.VacancyViewPage;
import ru.t1.consulting.talentforce.utils.annotation.Page;
import ru.t1.consulting.talentforce.utils.annotation.Title;

import java.io.File;
import java.time.Duration;
import java.util.Arrays;

import static com.codeborne.selenide.Condition.*;
import static com.codeborne.selenide.Selenide.*;
import static io.qameta.allure.Allure.step;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;


/**
 * Класс для работы со страницей просмотра карточки согласования
 */

@Title(name = "Карточка Согласования")
@Page(url = "/coordination/{0}")
public class CoordinationViewPage extends VacancyViewPage {

    @Getter
    HistoryTab historyTab = new HistoryTab();
    @Getter
    DocumentTab documentTab = new DocumentTab();
    @Getter
    CommentTab commentTab = new CommentTab();
    @Getter
    OfferTab offerTab = new OfferTab();
    @Getter
    CoordinationPlanTab planTab = new CoordinationPlanTab();

    ElementsCollection listDocument = $$x("//div[@class='documents__list']/div[@class='document']");
    SelenideElement buttonAdditionalActions = $x("//div[@class='header']//child::div[contains(@class, 'actions-menu el-dropdown big')]");
    /**
     * Работа с вкладкой "История"
     **/
    ElementsCollection records = $$x("//div[@class='messages-items']");

    @Step("Проверить адрес страницы на соответствие")
    public CoordinationViewPage checkURL(String reqID) {
        sleep(500);
        assertTrue(webdriver().driver().url()
                .contains(this.getClass()
                        .getAnnotation(Page.class)
                        .url()
                        .replace("{0}", reqID)
                )
        );
        return this;
    }

    @Step("Проверить хедер страницы")
    public CoordinationViewPage checkHeader(CoordinationModel coordination) {
        $x("//div[@class='module-part']//img[contains(@src,'HRPAC_COORDINATION')]").shouldBe(visible);
        $x(".//div[@class='bread-crumbs']")
                .shouldHave(partialText("Согласование"))
                .shouldHave(partialText(coordination.getName()));
        if (coordination.getEntity_type().equals("HRPAC_COORDINATION_REQUESTS"))
            buttonAdditionalActions.shouldBe(visible);
        RegularButton.byText("План").checkVisible(true);
        switch (coordination.getEntity_type()) {
            case "HRPAC_COORDINATION_REQUESTS" -> checkTab("Вакансия");
            case "HRPAC_CANDIDATES_RESUME" -> checkTab("Резюме");
            case "HRPAC_OFFER" -> checkTab("Оффер");
        }
        checkTab(Tabs.HISTORY);
        checkTab(Tabs.DOCUMENTS);
        checkTab(Tabs.COMMENTS);
        return this;
    }

    @Step("Проверить видимость кнопки \"{buttonName}\", ожидается: {expectedVisible}")
    public CoordinationViewPage checkButtonVisible(String buttonName, boolean expectedVisible) {
        RegularButton.byText(buttonName).checkVisible(expectedVisible);
        return this;
    }

    @Step("Проверить отображение блока с кнопками")
    public CoordinationViewPage checkButtons(String... buttons) {
        Arrays.stream(buttons)
                .forEach(button -> RegularButton.byText(button).checkVisible(true));
        return this;
    }

    @Step("Открыть панель \"План\"")
    public CoordinationPlanTab openPlanPanel() {
        if (!new CoordinationPlanTab().getSelf().is(visible, Duration.ofSeconds(5)))
            clickButton("План");
        return new CoordinationPlanTab();
    }

    @Step("Проверить, что значение текущего статуса согласования = {statusRequest}")
    public CoordinationViewPage checkStatusCoordination(String statusRequest) {
        $(By.className("secondary-label__tag")).shouldHave(text(statusRequest));
        return this;
    }

    @Step("Проверить наименование согласования")
    public CoordinationViewPage checkCoordinationName(String name) {
        $x("//p[@class='vacancy-name']").shouldBe(visible, Duration.ofSeconds(20))
                .shouldHave(text(name));
        return this;
    }

    @Step("Проверить, что значение уровня сложности вакансии: {value}")
    public CoordinationViewPage checkDifLevelVisibility(String value) {
        $x("//p[@class='header-center__tag']").shouldBe(visible).shouldHave(text(value));
        return this;
    }

    @Step("Проверить отображение локации")
    public CoordinationViewPage checkLocation(String loc) {
        $x("//div[@class='header-bottom__item flex-row'][1]/p").shouldBe(visible).shouldHave(text(loc));
        return this;
    }

    @Step("Проверить количество открытых позиций")
    public CoordinationViewPage checkNumberOfPosition(int value) {
        $x("(//div[@class='header-bottom__item flex-row']/p)[2]").shouldHave(Condition.text(String.valueOf(value)));
        return this;
    }

    @Step("Проверить отображение причины открытия позиции")
    public CoordinationViewPage checkReasonOpening(String reason, String project) {
        $x("(//div[@class='header-bottom__item flex-row']/p)[3]").shouldBe(visible).shouldHave(text(reason + " (" + project + ")"));
        return this;
    }

    @Step("Проверить отображение блока с кнопками")
    public CoordinationViewPage checkButtonRow() {
        $(By.className("buttons-row")).shouldBe(visible);
        return this;
    }

    @Step("Нажать на кнопку \"Отменить\"")
    public RequestActionModalWindow clickCancel() {
        clickButton("Отменить");
        return new RequestActionModalWindow("Отменить");
    }

    @Step("Нажать на кнопку \"На доработку\"")
    public RequestActionModalWindow clickForRevision() {
        clickButton("На доработку");
        return new RequestActionModalWindow("на доработку?");
    }

    @Step("Нажать на кнопку \"Перенаправить\"")
    public RequestActionModalWindow clickRedirect() {
        getFrame();
        clickButton("Перенаправить");
        return new RequestActionModalWindow("Перенаправить");
    }

    @Step("Нажать на кнопку \"Отклонить\"")
    public RequestActionModalWindow clickReject() {
        clickButton("Отклонить");
        return new RequestActionModalWindow("Отклонить");
    }

    @Step("Нажать на кнопку \"Согласовать\"")
    public RequestActionModalWindow clickApprove() {
        clickButton("Согласовать");
        return new RequestActionModalWindow("Согласовать");
    }

    @Step("Нажать на кнопку \"Перенаправить\"")
    public RequestActionModalWindow clickRedirectFromAnotherUser() {
        clickButton("Перенаправить от другого лица");
        return new RequestActionModalWindow("Перенаправить согласование от другого лица?");
    }

    @Step("Нажать на кнопку \"Перейти в вакансию\"")
    public VacancyViewPage clickOpenVacancy() {
        clickButton("Перейти в вакансию");
        Selenide.switchTo().window(1);
        return page(VacancyViewPage.class);
    }

    @Step("Проверить отображение меню \"Действия\"")
    public CoordinationViewPage checkButtonAction() {
        buttonAdditionalActions.shouldBe(visible.because("Меню \"Действия\""));
        return this;
    }

    @Step("Клик по кнопке \"Действия\"")
    public CoordinationViewPage clickButtonAction() {
        buttonAdditionalActions.hover();
        buttonAdditionalActions.click();
        return this;
    }

    @Step("Проверить кликабельность раздела \"{action}\"")
    public CoordinationViewPage checkActionClickable(AdditionalAction action, boolean shouldBeClickable) {
        String listActions = "//p[normalize-space()='%s']/ancestor::li[@class='el-dropdown-menu__item']";
        $x(String.format(listActions, action.getName()))
                .shouldBe(shouldBeClickable ? clickable : not(clickable));
        return this;
    }

    @Step("Проверить отображение даты последней активности")
    public CoordinationViewPage checkLastActivity() {
        $(".header-top.flex-row").$x("//p[contains(@class,'description-text')]").shouldBe(visible);
        return this;
    }

    @Step("Проверить отображение поля {field}")
    public CoordinationViewPage checkFieldVisibility(RequestValues requestValues) {
        switch (requestValues.valueType) {
            case "string" ->
                    $x("//p[normalize-space(text())='" + requestValues.valueName + ":']/following::p[1]").shouldBe(visible);
            case "tag" ->
                    $$x("//div[h3[text()='" + requestValues.valueName + "']]//span[contains(@class, 'tags-item')]").asFixedIterable().forEach(el -> el.shouldBe(visible));
            case "strings" ->
                    $x("//h3[text()='" + requestValues.valueName + "']/following::div[@class='group-field-item'][1]").shouldBe(visible);
            default -> fail("Неизвестный тип элемента " + requestValues.valueType);
        }
        return this;
    }

    /**
     * Работа с вкладками
     **/
    @Step("Переход на вкладку {tabs.name}")
    public CoordinationViewPage goToTab(Tabs tabs) {
        SelenideElement tabElem = $x("//div[@role='tab' and contains(.,'" + tabs.name + "')]").shouldBe(enabled, Duration.ofSeconds(30)).hover();
        sleep(5000);
        tabElem.click();
        sleep(1000);
        tabElem.shouldHave(Condition.attribute("aria-selected", "true"), Duration.ofSeconds(10));
        $x("//div[@class='el-loading-mask']").shouldNotBe(visible, Duration.ofSeconds(10));
        $x("//div[@id='" + tabs.id + "']").shouldBe(visible, enabled);
        return this;
    }

    @Step("Проверка отображения вкладки \"{nameTab}\"")
    public void checkTab(String nameTab) {
        $x("//div[@role='tab' and contains(.,'" + nameTab + "')]")
                .shouldBe(visible);
    }

    @Step("Проверка отображения вкладки {tabName}")
    public CoordinationViewPage checkTab(Tabs tabName) {
        String tabLocator = "//div[@role='tab' and contains(.,'%s')]";
        $x(String.format(tabLocator, tabName.getName())).shouldBe(visible);
        return this;
    }

    public void checkRecord(SelenideElement record, UserModel user, String timeAdding, String textRecord) {
        step("- пользователь, совершивший действие", () ->
                record.$x("./a[contains(@class,'messages-items-author')]//p").shouldHave(Condition.text(user.getFirst_name() + " " + user.getLast_name())));
        step("- время действия", () ->
                record.$x(".//p[@class='text-margin-right secondary']").shouldHave(exactText(timeAdding)));
        step("- текст: " + textRecord, () ->
                record.$x(".//p[@class='s-history__value']").shouldHave(text(textRecord)));
    }

    @Step("Проверить отображение записи об изменении статуса")
    public CoordinationViewPage checkChangeStatusRecord(UserModel user, String timeAdding, String oldStatus, String newStatus) {
        SelenideElement record = records.find(text("Статус c " + oldStatus));
        checkRecord(record, user, timeAdding, "Обновлено значение поля Статус c " + oldStatus + " на " + newStatus);
        return this;
    }

    @Step("Проверить отображение записи о решении согласующего отправить на доработку")
    public CoordinationViewPage checkSendForRevisionRecord(UserModel user, String timeAdding, String commentText) {
        SelenideElement record = records.find(text("Отправлено на доработку"));
        checkRecord(record, user, timeAdding, "Отправлено на доработку" + "\n" + commentText);
        return this;
    }

    @Step("Проверить отображение записи о решении согласующего отклонить заявку")
    public CoordinationViewPage checkRejectRequestRecord(UserModel user, String timeAdding, String commentText) {
        SelenideElement record = records.find(text("Отклонено" + "\n" + commentText));
        checkRecord(record, user, timeAdding, "Отклонено" + "\n" + commentText);
        return this;
    }

    @Step("Проверить отображение записи о решении согласующего перенаправить согласование заявки")
    public CoordinationViewPage checkRedirectRequestRecord(UserModel user, String timeAdding, String recruiterName, String commentText) {
        SelenideElement record = records.find(text("Перенаправлено на"));
        checkRecord(record, user, timeAdding, "Перенаправлено на " + recruiterName + "\n" + commentText);
        return this;
    }

    @Step("Проверить отображение записи о решении согласующего Согласовать заявку")
    public CoordinationViewPage checkApproveRequestRecord(UserModel user, String timeAdding, String commentText) {
        SelenideElement record = records.find(text("Согласовано"));
        checkRecord(record, user, timeAdding, "Согласовано\n" + commentText);
        return this;
    }

    /**
     * Работа с вкладкой "Документы"
     **/
    @Step("Получить количество прикрепленных документов")
    public int getCountDocuments() {
        return $$x("//div[@class='documents__list']//a").size();
    }

    @Step("Загрузка документа")
    public CoordinationViewPage uploadDocument(final String filePath) {
        String absolutePath = new File(filePath).getAbsolutePath();
        $x("//input[@type='file' and @name='filename_file']").sendKeys(absolutePath);
        $x("//div[@class='el-loading-mask']").shouldNotBe(visible, Duration.ofSeconds(10));
        return this;
    }

    @Step("Проверить что вывелось сообщение \"Один из файлов превышает допустимый размер\"")
    public CoordinationViewPage checkErrorMessage() {
        $x("//div[@class='content__title red']").shouldBe(visible)
                .shouldHave(Condition.text("Один из файлов превышает допустимый размер"));
        return this;
    }

    public CoordinationViewPage checkCountDocuments(int countDocuments) {
        step("Проверить, что количество прикрепленных документов = " + countDocuments, () ->
                listDocument.shouldHave(CollectionCondition.size(countDocuments)));
        return this;
    }

    @Step("Проверить атрибуты последнего загруженного документа")
    public void checkDocument(String fileName, UserModel user, String date) {
        SelenideElement document = listDocument.get(0);
        document.$x(".//p[contains(@class,'content__title')]").shouldBe(clickable).shouldHave(text(fileName));
        document.$x(".//p[contains(@class,'content__text')]")
                .shouldHave(text(user.getLast_name()))
                .shouldHave(text(user.getFirst_name()))
                .shouldHave(text(date));
    }

    @Step("Скачать последний прикрепленный документ")
    @SneakyThrows
    public File downloadVacancyDocument() {
        return listDocument.get(0).$x(".//p[contains(@class,'content__title')]").download(new DownloadFilter());
    }

    @Step("Удалить последний прикрепленный документ")
    public CoordinationViewPage deleteDocument() {
        actions().moveToElement(listDocument.get(0)).perform();
        listDocument.get(0).$x(".//button[contains(@class,'document__row-delete')]").click();
        new ModalWindow("Удалить документ", ModalWindow.SearchStrategy.ROOT_ELEMENT).clickOk();
        return this;
    }

    //todo убрать отсюда

    /**
     * Работа с вкладкой "План"
     **/

    @Step("Проверить отсутствие плана согласования")
    public void checkNoPlan() {
        $x("//div[@class='no-plan']").shouldBe(visible).shouldHave(text("Нет плана согласования"));
    }

    public Stage getStage(int number) {
        return new Stage(number);
    }

    @Step("Проверить активность этапа {stageNumber}")
    public CoordinationViewPage checkStageActivity(int stageNumber, boolean expectedActivity) {
        WebElementCondition condition = Condition.attributeMatching("class", ".*is-active");
        $$x("//div[@class='stages-list']//div[contains(@class,'stage')]").get(stageNumber - 1).shouldBe(visible)
                .shouldHave(expectedActivity ? not(condition) : condition);
        return this;
    }

    /**
     * Работа с вкладкой "Комментарии"
     **/
    @Step("Проверка отображения последнего добавленного комментария")
    public void checkAddingComment(String name, String status, String comment) {
        SelenideElement lastComment = $x("//div[@class='comment list__comment'][last()]");
        lastComment.$x(".//div[@class='message__info']").shouldHave(Condition.text(name));
        lastComment.$x(".//div[@class='info__tag']").shouldHave(Condition.text(status));
        lastComment.$x(".//div[@class='message-text']//p[1]").shouldHave(Condition.text(comment));
    }

    @Getter
    public enum Type {
        VACANCY("Вакансия", "HRPAC_COORDINATION_REQUESTS"),
        RESUME("Резюме", "HRPAC_CANDIDATES_RESUME"),
        OFFER("Оффер", "HRPAC_OFFER");

        private final String name;
        private final String dbName;

        Type(String name, String dbName) {
            this.name = name;
            this.dbName = dbName;
        }
    }

    @Getter
    public enum Tabs {
        VACANCY("Вакансия", null),
        RESUME("Резюме", null),
        OFFER("Оффер", "pane-dynamic_coordination_subpanel"),
        HISTORY("История", "pane-audit"),
        DOCUMENTS("Документы", "pane-documents"),
        PLAN("План", "tab-plan"),
        COMMENTS("Комментарии", "pane-comments");

        private final String name;
        private final String id;

        Tabs(String name, String id) {
            this.name = name;
            this.id = id;
        }
    }


    public enum RequestValues {
        //Ключевые навыки
        SKILL("Ключевые навыки", "tag"),
        //Основные условия
        SALARY("Оклад", "string"),
        BONUS_VALUE("Бонусы", "string"),
        EXPERIENCE("Опыт работы", "string"),
        GRADE("Грейд", "string"),
        //Информация о месте выхода
        BUSINESS_UNIT("Бизнес Юнит", "string"),
        DEPARTMENT("Отдел", "string"),
        DIRECTION("Направление/блок", "string"),
        ADDRESS("Адрес", "string"),
        //О проекте
        PROJECT("Проект", "string"),
        //Команда
        DIRECTOR_NAME("Директор БЮ/Зам. директора БЮ", "string"),
        PROJECT_DIRECTOR_NAME("Директор проекта/Руководитель проекта", "string"),
        LINE_MANAGER_NAME("Линейный руководитель", "string"),
        EXTERNAL_CUSTOMER_NAME("Внешний Заказчик", "string"),
        RECRUITER_NAME("Рекрутер", "string"),
        RECRUITER_ADD_NAME("Дополнительные рекрутеры", "string"),
        MANAGER_ADD_NAME("Дополнительные менеджеры", "string"),
        WATCHER_NAME("Наблюдатели", "string"),
        TECHNICAL_EXP_NAME("Технические эксперты", "string"),
        HR_BP("HR BP", "string"),
        EMPLOYEE_CB("Сотрудник C&B", "string"),
        AUTHOR("Автор", "string"),
        SKILL_DIS("Желательные навыки", "tag"),
        REQUIREMENT("Требования и Обязанности", "strings"),
        ROLE("Обязанности и задачи", "strings");

        private final String valueName;
        private final String valueType;

        RequestValues(String valueName, String valueType) {
            this.valueName = valueName;
            this.valueType = valueType;
        }
    }

    public static class Stage extends Element {

        public Stage(int number) {
            super($$x("//div[@class='stages-list']//div[contains(@class,'stage')]").get(number));
        }

        @Step("Проверить Наименование этапа")
        public Stage checkStageName(String stageName) {
            getSelf().$x(".//div[@class='header']").shouldHave(text(stageName));
            return this;
        }

        @Step("Проверить имена согласующих на этапе")
        public Stage checkCoordinators(String... coordinatorNames) {
            getSelf().$$x(".//div[contains(@class,'candidats-list')]/span").shouldHave(CollectionCondition.textsInAnyOrder(coordinatorNames));
            return this;
        }

        @Step("Проверить срок согласования")
        public Stage checkTerm(String term) {
            getSelf().$x(".//div[@class='tag'][1]").shouldBe(visible).shouldHave(matchText(term));
            return this;
        }

        @Step("Проверить порядок согласования")
        public Stage checkOperator(String operator) {
            getSelf().$x(".//div[@class='tag'][2]").shouldBe(visible).shouldHave(matchText(operator));
            return this;
        }


        public Coordinator getCoordinator(int number) {
            return new Coordinator(number, getSelf());
        }

        @Step("Обратить внимание на согласующего {coordinatorName}")
        public Coordinator getCoordinator(String coordinatorName) {
            return new Coordinator(coordinatorName, getSelf());
        }

        public static class Coordinator extends Element {
            private final SelenideElement parent;
            SelenideElement tooltip = $x("//div[@role='tooltip']");

            public Coordinator(int number, SelenideElement parent) {
                super(parent.$$x(".//div[contains(@class,'candidats-list')]").get(number));
                this.parent = parent;
            }

            public Coordinator(String coordinatorName, SelenideElement parent) {
                super(parent.$x(".//div[./*[normalize-space(text())='" + coordinatorName + "']]"));
                this.parent = parent;
            }

            public Coordinator getCoordinator(int number) {
                return new Coordinator(number, parent);
            }

            @Step("Проверить активность согласующего (активные согласующие отображаются синим цветом)")
            public Coordinator checkCoordinatorsActivity(boolean expectedActivity) {
                WebElementCondition condition = Condition.cssValue("color", "rgba(0, 117, 219, 1)");
                getSelf().$x("./span").shouldBe(expectedActivity ? condition : not(condition));
                return this;
            }

            @Step("Проверить, что ФИО согласующего, перенаправившего заявку перечеркнуто")
            public Coordinator checkStrikethroughCoordinators() {
                getSelf().$x("./span").shouldHave(Condition.attribute("class", "strikethrough"));
                return this;
            }

            @Step("Проверить отображение пиктограммы \"{icon.iconMessage}\"")
            public Coordinator checkIconVisibility(Icons icon) {
                getSelf().$x("./*[@class='el-tooltip' and ./*[@fill='" + icon.iconFill + "']]").shouldBe(visible);
                return this;
            }

            @Step("Проверить отображение подсказки \"{icon.iconMessage}\" при наведении на пиктограмму решения согласующего")
            public Coordinator checkTooltipMessage(Icons icon) {
                getSelf().$x("./*[@class='el-tooltip' and ./*[@fill='" + icon.iconFill + "']]").hover();
                tooltip.shouldBe(visible).shouldHave(text(icon.iconMessage));
                return this;
            }

            public enum Icons {
                WAITING_FOR_APPROVAL("Ожидается согласование", "#788694"),
                REJECT("Отклонено", "#EE1C1C"),
                REDIRECT("Перенаправлено", "#FBA628"),
                SENT_FOR_REVISION("Отправлено на доработку", "#FBA628"),
                APPROVED("Согласовано", "#3DB449");

                private final String iconMessage;
                private final String iconFill;

                Icons(String iconMessage, String iconFill) {
                    this.iconMessage = iconMessage;
                    this.iconFill = iconFill;
                }
            }
        }
    }
}
