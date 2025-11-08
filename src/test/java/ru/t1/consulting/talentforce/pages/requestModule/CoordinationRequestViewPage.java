package ru.t1.consulting.talentforce.pages.requestModule;

import com.codeborne.selenide.*;
import io.qameta.allure.Step;
import lombok.Getter;
import lombok.SneakyThrows;
import org.openqa.selenium.By;
import ru.t1.consulting.talentforce.db.model.UserModel;
import ru.t1.consulting.talentforce.pages.elements.Element;
import ru.t1.consulting.talentforce.pages.elements.modalwindows.ModalWindow;
import ru.t1.consulting.talentforce.pages.elements.modalwindows.RequestActionModalWindow;
import ru.t1.consulting.talentforce.pages.vacancies.VacancyViewPage;
import ru.t1.consulting.talentforce.utils.annotation.Page;
import ru.t1.consulting.talentforce.utils.annotation.Title;

import java.io.File;
import java.time.Duration;

import static com.codeborne.selenide.Condition.*;
import static com.codeborne.selenide.Selenide.*;
import static io.qameta.allure.Allure.step;
import static org.junit.jupiter.api.Assertions.fail;


/**
 * Класс для работы со страницей просмотра заявки на вакансию
 */

@Deprecated
@Title(name = "Карточка заявки")
@Page(url = "/oldpage/%2Findex.php%3Fmodule=HRPAC_COORDINATION_REQUESTS&action=DetailView&record={0}")
public class CoordinationRequestViewPage extends VacancyViewPage {

    ElementsCollection listDocument = $$x("//div[@class='documents__list']/div[@class='document']");
    SelenideElement fieldDifficultyLevel = $x("//div[@class='header-tags']/span[@class='el-tag el-tag--middle el-tag--light']"); //Поле Уровень сложности вакансии
    SelenideElement buttonAdditionalActions = $x("//ul[contains(@class,'actions-btn')]/li/div[@class='el-submenu__title']");
    SelenideElement location = $x("//div[@class='area-middle-item'][1]/p");  //Локатор для обращения к полю Локация в карточке Вакансии
    SelenideElement countOpenPositions = $x("(//div[@class='area-middle-item']/p)[2]"); // Поле "Количество открытых позиций"
    SelenideElement reasonOpening = $x("(//div[@class='area-middle-item']/p)[3]"); // Поле "Причина открытия вакансии"
    SelenideElement lastActivity = $x("//div[@class='activity']/p"); //Поле "Последняя актвность"
    /**
     * Работа с вкладкой "История"
     **/
    ElementsCollection records = $$x("//div[@class='messages-items']");

    @Step("Проверить, что значение текущего статуса заявки на вакансию = {statusRequest}")
    public CoordinationRequestViewPage checkStatusRequest(String statusRequest) {
        $(By.className("application-status")).shouldHave(text(statusRequest));
        return this;
    }

    @Step("Проверить наименование заявки на вакансию")
    public CoordinationRequestViewPage checkRequestName(String name) {
        $x("//*[@class='name-big primary']").shouldBe(visible, Duration.ofSeconds(20)).shouldHave(text(name));
        return this;
    }

    @Step("Проверить, что значение уровня сложности вакансии: {value}")
    public CoordinationRequestViewPage checkDifLevelVisibility(String value) {
        fieldDifficultyLevel.shouldBe(visible).shouldHave(text(value));
        return this;
    }

    @Step("Проверить отображение локации")
    public CoordinationRequestViewPage checkLocation(String loc) {
        location.shouldBe(visible).shouldHave(text(loc));
        return this;
    }

    @Step("Проверить количество открытых позиций")
    public CoordinationRequestViewPage checkNumberOfPosition(int value) {
        countOpenPositions.shouldHave(Condition.text(String.valueOf(value)));
        return this;
    }

    @Step("Проверить отображение причины открытия позиции")
    public CoordinationRequestViewPage checkReasonOpening(String reason, String project) {
        reasonOpening.shouldBe(visible).shouldHave(text(reason + " (" + project + ")"));
        return this;
    }

    @Step("Проверить отображение блока с кнопками")
    public CoordinationRequestViewPage checkButtonRow() {
        $(By.className("buttons-row")).shouldBe(visible);
        return this;
    }

    @Step("Нажать на кнопку \"Отменить\" заявку")
    public RequestActionModalWindow clickCancel() {
        clickButton("Отменить");
        return new RequestActionModalWindow("Отменить заявку?");
    }

    @Step("Нажать на кнопку \"На доработку\"")
    public RequestActionModalWindow clickForRevision() {
        clickButton("На доработку");
        return new RequestActionModalWindow("Отправить заявку на доработку?");
    }

    @Step("Нажать на кнопку \"Перенаправить\"")
    public RequestActionModalWindow clickRedirect() {
        getFrame();
        clickButton("Перенаправить");
        return new RequestActionModalWindow("Перенаправить заявку?");
    }

    @Step("Нажать на кнопку \"Отклонить\"")
    public RequestActionModalWindow clickReject() {
        clickButton("Отклонить");
        return new RequestActionModalWindow("Отклонить заявку?");
    }

    @Step("Нажать на кнопку \"Согласовать\"")
    public RequestActionModalWindow clickApprove() {
        clickButton("Согласовать");
        return new RequestActionModalWindow("Согласовать заявку?");
    }

    @Step("Нажать на кнопку \"Перейти в вакансию\"")
    public VacancyViewPage clickOpenVacancy() {
        clickButton("Перейти в вакансию");
        Selenide.switchTo().window(1);
        return page(VacancyViewPage.class);
    }

    @Step("Проверить отображение меню \"Действия\"")
    public CoordinationRequestViewPage checkButtonAction() {
        buttonAdditionalActions.shouldBe(visible.because("Меню \"Действия\""));
        return this;
    }

    @Step("Клик по кнопке \"Действия\"")
    public CoordinationRequestViewPage clickButtonAction() {
        buttonAdditionalActions.hover();
        buttonAdditionalActions.click();
        return this;
    }

    @Step("Проверить кликабельность раздела \"{action}\"")
    public CoordinationRequestViewPage checkActionClickable(AdditionalAction action, boolean shouldBeClickable) {
        String listActions = "//ul//span[normalize-space()='%s']/ancestor::li[@class='el-menu-item-group']";
        $x(String.format(listActions, action.getName()))
                .shouldBe(shouldBeClickable ? clickable : not(clickable));
        return this;
    }

    @Step("Проверить отображение даты последней активности")
    public CoordinationRequestViewPage checkLastActivity() {
        lastActivity.shouldBe(visible);
        return this;
    }

    @Step("Проверить отображение поля {field}")
    public CoordinationRequestViewPage checkFieldVisibility(RequestValues requestValues) {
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
    public CoordinationRequestViewPage goToTab(Tabs tabs) {
        step("Переход на вкладку " + tabs.name, () -> {
            SelenideElement tabElem = $x("//div[@role='tab' and contains(.,'" + tabs.name + "')]");
            tabElem.click();
            tabElem.shouldHave(Condition.attribute("aria-selected", "true"));
            $x("//div[@class='el-loading-mask']").shouldNotBe(visible, Duration.ofSeconds(10));
            $x("//div[@id='" + tabs.id + "']").shouldBe(visible, enabled);
        });
        return this;
    }

    @Step("Проверка отображения вкладки \"{nameTab}\"")
    public void checkSubPanelTabs(String nameTab) {
        $x("//div[@role='tab' and contains(.,'" + nameTab + "')]")
                .shouldBe(visible.because("Вкладка " + nameTab));
    }

    @Step("Проверка отображения вкладки {tabName}")
    public CoordinationRequestViewPage checkTab(String tabName) {
        String tabLocator = "//div[@role='tab' and contains(.,'%s')]";
        $x(String.format(tabLocator, tabName)).shouldBe(visible.because("Вкладка " + tabName));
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
    public CoordinationRequestViewPage checkChangeStatusRecord(UserModel user, String timeAdding, String oldStatus, String newStatus) {
        SelenideElement record = records.find(text("Статус c " + oldStatus));
        checkRecord(record, user, timeAdding, "Обновлено значение поля Статус c " + oldStatus + " на " + newStatus);
        return this;
    }

    @Step("Проверить отображение записи о решении согласующего отправить на доработку")
    public CoordinationRequestViewPage checkSendForRevisionRecord(UserModel user, String timeAdding, String commentText) {
        SelenideElement record = records.find(text("Отправлено на доработку"));
        checkRecord(record, user, timeAdding, "Отправлено на доработку" + "\n" + commentText);
        return this;
    }

    @Step("Проверить отображение записи о решении согласующего отклонить заявку")
    public CoordinationRequestViewPage checkRejectRequestRecord(UserModel user, String timeAdding, String commentText) {
        SelenideElement record = records.find(text("Отклонено" + "\n" + commentText));
        checkRecord(record, user, timeAdding, "Отклонено" + "\n" + commentText);
        return this;
    }

    @Step("Проверить отображение записи о решении согласующего перенаправить согласование заявки")
    public CoordinationRequestViewPage checkRedirectRequestRecord(UserModel user, String timeAdding, String recruiterName, String commentText) {
        SelenideElement record = records.find(text("Перенаправлено на"));
        checkRecord(record, user, timeAdding, "Перенаправлено на " + recruiterName + "\n" + commentText);
        return this;
    }

    @Step("Проверить отображение записи о решении согласующего Согласовать заявку")
    public CoordinationRequestViewPage checkApproveRequestRecord(UserModel user, String timeAdding, String commentText) {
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
    public CoordinationRequestViewPage uploadDocument(final String filePath) {
        String absolutePath = new File(filePath).getAbsolutePath();
        $x("//input[@type='file' and @name='filename_file']").sendKeys(absolutePath);
        $x("//div[@class='el-loading-mask']").shouldNotBe(visible, Duration.ofSeconds(10));
        return this;
    }

    @Step("Проверить что вывелось сообщение \"Один из файлов превышает допустимый размер\"")
    public CoordinationRequestViewPage checkErrorMessage() {
        $x("//div[@class='content__title red']").shouldBe(visible)
                .shouldHave(Condition.text("Один из файлов превышает допустимый размер"));
        return this;
    }

    public CoordinationRequestViewPage checkCountDocuments(int countDocuments) {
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
    public CoordinationRequestViewPage deleteDocument() {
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

    public Stage getStage(int number) {
        return new Stage(number);
    }

    @Step("Проверить активность этапа {stageNumber}")
    public CoordinationRequestViewPage checkStageActivity(int stageNumber, boolean expectedActivity) {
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
        lastComment.$x(".//div[@class='info__data']/a").shouldHave(Condition.text(name));
        lastComment.$x(".//div[@class='info__tag']").shouldHave(Condition.text(status));
        lastComment.$x(".//div[@class='message-text']//p[1]").shouldHave(Condition.text(comment));
        lastComment.$x(".//div[@class='info__data']//p[1]").shouldBe(Condition.visible).shouldNotBe(Condition.empty);
    }

    public enum Tabs {
        HISTORY("История", "pane-audit"),
        DOCUMENTS("Документы", "pane-documents"),
        PLAN("План", "tab-plan"),
        COMMENTS("Комментарии", "pane-comments");

        @Getter
        private final String name;
        @Getter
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
