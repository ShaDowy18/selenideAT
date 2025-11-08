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
import ru.t1.consulting.talentforce.pages.elements.tabs.CoordinationPlanTab;
import ru.t1.consulting.talentforce.utils.annotation.Page;
import ru.t1.consulting.talentforce.utils.annotation.Title;

import java.io.File;
import java.time.Duration;
import java.util.Arrays;

import static com.codeborne.selenide.CollectionCondition.sizeGreaterThan;
import static com.codeborne.selenide.Condition.*;
import static com.codeborne.selenide.Selenide.*;
import static io.qameta.allure.Allure.step;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;


/**
 * Класс для работы со страницей просмотра заявки на вакансию
 */

@Title(name = "Карточка Заявки")
@Page(url = "/coordination_request/{0}")
public class RequestViewPage extends CoordinationViewPage {

    ElementsCollection listDocument = $$x("//div[@class='documents__list']/div[@class='document']");
    SelenideElement buttonAdditionalActions = $x("//div[@class='header']//div[contains(@class,'el-dropdown')]");
    /**
     * Работа с вкладкой "История"
     **/
    ElementsCollection records = $$x("//div[@class='messages-items']");

    @Step("Проверить адрес страницы на соответствие")
    public RequestViewPage checkURL(String reqID) {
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
    public RequestViewPage checkHeader(CoordinationModel coordination) {
        $x("//div[@class='module-part']//img[contains(@src,'HRPAC_COORDINATION')]").shouldBe(visible);
        $x(".//div[@class='bread-crumbs']")
                .shouldHave(partialText("Заявки"))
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

    @Step("Проверить видимость панели \"План\"")
    public RequestViewPage checkPanelVisible(boolean expected) {
        new CoordinationPlanTab().getSelf().shouldBe(expected ? visible : not(visible));
        return this;
    }

    @Step("Нажать на кнопку \"План\"")
    public CoordinationPlanTab openPlanPanel() {
        clickReqButton("План");
        new CoordinationPlanTab().getSelf().shouldBe(visible, Duration.ofSeconds(5));
        return new CoordinationPlanTab();
    }

    @Step("Проверить, что значение текущего статуса заявки на вакансию = {statusRequest}")
    public RequestViewPage checkStatusCoordination(String statusRequest) {
        $(By.className("secondary-label__tag")).shouldHave(text(statusRequest), Duration.ofSeconds(20));
        return this;
    }

    @Step("Проверить наименование заявки на вакансию")
    public RequestViewPage checkCoordinationName(String name) {
        $x("//p[@class='vacancy-name']").shouldBe(visible, Duration.ofSeconds(20))
                .shouldHave(text(name));
        return this;
    }

    @Step("Проверить, что значение уровня сложности вакансии: {value}")
    public RequestViewPage checkDifLevelVisibility(String value) {
        $x("//p[@class='header-center__tag']").shouldBe(visible).shouldHave(text(value));
        return this;
    }

    @Step("Проверить отображение локации")
    public RequestViewPage checkLocation(String loc) {
        $x("//div[@class='header-bottom__item flex-row'][2]/p").shouldBe(visible).shouldHave(text(loc));
        return this;
    }

    @Step("Проверить количество открытых позиций")
    public RequestViewPage checkNumberOfPosition(int value) {
        $x("(//div[@class='header-bottom__item flex-row']/p)[3]").shouldHave(Condition.text(String.valueOf(value)));
        return this;
    }

    @Step("Проверить отображение причины открытия позиции")
    public RequestViewPage checkReasonOpening(String reason) {
        $x("(//div[@class='header-bottom__item flex-row']/p)[4]").shouldBe(visible).shouldHave(text(reason));
        return this;
    }

    @Step("Проверить отображение блока с кнопками")
    public RequestViewPage checkButtonRow() {
        $(By.className("header-bottom")).shouldBe(visible).$$x("./div").shouldHave(sizeGreaterThan(0));
        return this;
    }

    @Step("Проверить отображение блока с кнопками")
    public RequestViewPage checkButtons(String... buttons) {
        Arrays.stream(buttons)
                .forEach(button -> RegularButton.byText(button).getSelf().shouldBe(visible));
        return this;
    }

    private void clickReqButton(String buttonName) {
        RegularButton.byText(buttonName).getSelf().scrollIntoView(false).click();
    }

    @Step("Нажать на кнопку \"nameButton\"")
    public <F> F clickButton(String nameButton, Class<F> pageClass) {
        clickReqButton(nameButton);
        return page(pageClass);
    }

    @Step("Нажать на кнопку \"Удалить\"")
    public RequestActionModalWindow clickDelete() {
        clickReqButton("Удалить");
        return new RequestActionModalWindow("Удалить согласование?");
    }

    @Step("Проверить отображение меню \"Действия\"")
    public RequestViewPage checkButtonAction() {
        buttonAdditionalActions.shouldBe(visible);
        return this;
    }

    @Step("Клик по кнопке \"Действия\"")
    public RequestViewPage clickButtonAction() {
        buttonAdditionalActions.hover();
        buttonAdditionalActions.click();
        return this;
    }

    @Step("Проверка отображения вкладки \"{nameTab}\"")
    public void checkSubPanelTabs(String nameTab) {
        $x("//div[@role='tab' and contains(.,'" + nameTab + "')]")
                .shouldBe(visible.because("Вкладка " + nameTab));
    }

    @Step("Проверить отображение даты последней активности")
    public RequestViewPage checkLastActivity() {
        $(".header-top.flex-row").$x(".//p[contains(@class,'description-text')]").shouldBe(visible);
        return this;
    }

    @Step("Проверить отображение поля {field}")
    public RequestViewPage checkFieldVisibility(RequestValues requestValues) {
        switch (requestValues.valueType) {
            case "string" ->
                    $x("//div[normalize-space(text())='" + requestValues.valueName + "']/following::p[1]").shouldBe(visible);
            case "tag" ->
                    $$x("//div[h3[normalize-space(text())='" + requestValues.valueName + "']]//span[contains(@class, 'tags-item')]").asFixedIterable().forEach(el -> el.shouldBe(visible));
            case "strings" ->
                    $x("//h3[normalize-space(text())='" + requestValues.valueName + "']/following::div[@class='group-field-item detail-row'][1]").shouldBe(visible);
            default -> fail("Неизвестный тип элемента " + requestValues.valueType);
        }
        return this;
    }

    /**
     * Работа с вкладками
     **/

    @Step("Проверка отображения вкладки {tabName}")
    public RequestViewPage checkTab(Tabs tabName) {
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
    public RequestViewPage checkChangeStatusRecord(UserModel user, String timeAdding, String oldStatus, String newStatus) {
        SelenideElement record = records.find(text("Статус c " + oldStatus));
        checkRecord(record, user, timeAdding, "Обновлено значение поля Статус c " + oldStatus + " на " + newStatus);
        return this;
    }

    @Step("Проверить отображение записи о решении согласующего отправить на доработку")
    public RequestViewPage checkSendForRevisionRecord(UserModel user, String timeAdding, String commentText) {
        SelenideElement record = records.find(text("Отправлено на доработку"));
        checkRecord(record, user, timeAdding, "Отправлено на доработку" + "\n" + commentText);
        return this;
    }

    @Step("Проверить отображение записи о решении согласующего отклонить заявку")
    public RequestViewPage checkRejectRequestRecord(UserModel user, String timeAdding, String commentText) {
        SelenideElement record = records.find(text("Отклонено" + "\n" + commentText));
        checkRecord(record, user, timeAdding, "Отклонено" + "\n" + commentText);
        return this;
    }

    @Step("Проверить отображение записи о решении согласующего перенаправить согласование заявки")
    public RequestViewPage checkRedirectRequestRecord(UserModel user, String timeAdding, String recruiterName, String commentText) {
        SelenideElement record = records.find(text("Перенаправлено на"));
        checkRecord(record, user, timeAdding, "Перенаправлено на " + recruiterName + "\n" + commentText);
        return this;
    }

    @Step("Проверить отображение записи о решении согласующего Согласовать заявку")
    public RequestViewPage checkApproveRequestRecord(UserModel user, String timeAdding, String commentText) {
        SelenideElement record = records.find(text("Согласовано"));
        checkRecord(record, user, timeAdding, "Согласовано\n" + commentText);
        return this;
    }

    @Step("Загрузка документа")
    public RequestViewPage uploadDocument(final String filePath) {
        String absolutePath = new File(filePath).getAbsolutePath();
        $x("//input[@type='file' and @name='filename_file']").sendKeys(absolutePath);
        $x("//div[@class='el-loading-mask']").shouldNotBe(visible, Duration.ofSeconds(10));
        return this;
    }

    @Step("Проверить что вывелось сообщение \"Один из файлов превышает допустимый размер\"")
    public RequestViewPage checkErrorMessage() {
        $x("//div[@class='content__title red']").shouldBe(visible)
                .shouldHave(Condition.text("Один из файлов превышает допустимый размер"));
        return this;
    }

    public RequestViewPage checkCountDocuments(int countDocuments) {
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
    public RequestViewPage deleteDocument() {
        actions().moveToElement(listDocument.get(0)).perform();
        listDocument.get(0).$x(".//button[contains(@class,'document__row-delete')]").click();
        new ModalWindow("Удалить документ", ModalWindow.SearchStrategy.ROOT_ELEMENT).clickOk();
        return this;
    }

    /**
     * Работа с вкладкой "План"
     **/

    @Step("Проверить отсутствие плана согласования")
    public void checkNoPlan() {
        $x("//div[@class='no-plan']").shouldBe(visible).shouldHave(text("Нет плана согласования"));
    }

    @Step("Проверить активность этапа {stageNumber}")
    public RequestViewPage checkStageActivity(int stageNumber, boolean expectedActivity) {
        WebElementCondition condition = Condition.attributeMatching("class", ".*is-active");
        $$x("//div[@class='stages-list']//div[contains(@class,'stage')]").get(stageNumber - 1).shouldBe(visible)
                .shouldHave(expectedActivity ? not(condition) : condition);
        return this;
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
        OFFER("Оффер", null),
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
        PROJECT_DESCRIPTION("Описание проекта", "string"),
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
