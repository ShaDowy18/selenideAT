package ru.t1.consulting.talentforce.pages.elements.modalwindows;

import com.codeborne.selenide.*;
import io.qameta.allure.Step;
import ru.t1.consulting.talentforce.pages.components.regular.RegularButton;
import ru.t1.consulting.talentforce.pages.coordinations.CoordinationPlanEditPage;
import ru.t1.consulting.talentforce.pages.elements.Element;
import ru.t1.consulting.talentforce.pages.elements.fields.InputField;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import static com.codeborne.selenide.Condition.exactValue;
import static com.codeborne.selenide.Condition.text;
import static com.codeborne.selenide.Selenide.*;

public class OfferCoordinationPlanModalWindow extends ModalWindow {

    private final SelenideElement switcher = $x("(//div[@role='switch' and contains(@class, 'el-switch body')])[last()]");

    public OfferCoordinationPlanModalWindow() {
        super("План согласования");
    }

    @Override
    @Step("Кликнуть по кнопке {buttonName}")
    public <F> F clickButton(String buttonName, Class<F> pageClass) {
        RegularButton.byText(buttonName, getSelf()).click();
        return page(pageClass);
    }

    @Step("Проверить наличие кнопки {buttonName}")
    public OfferCoordinationPlanModalWindow checkButton(String buttonName) {
        RegularButton.byText(buttonName, getSelf()).getSelf().shouldBe(Condition.visible);
        return this;
    }

    @Override
    @Step("Проверить хедер внутри модального окна")
    public OfferCoordinationPlanModalWindow checkHeader(String header) {
        getSelf().$x(".//div[@class='el-dialog__body']//h3").shouldHave(text(header));
        return this;
    }

    @Step("Проверить наличие свитчера {switcherName}")
    public OfferCoordinationPlanModalWindow checkSwitcher(String switcherName) {
        switcher.shouldBe(Condition.visible).$x("./span")
                .shouldHave(text(switcherName));
        return this;
    }

    @Step("Нажать на переключатель \"Указание срока у этапов\"")
    public OfferCoordinationPlanModalWindow switchDeadlineForStage(boolean expectedActivity) {
        SelenideElement switcherCore = switcher.$x(".//span[@class='el-switch__core']");
        boolean isChecked = Objects.requireNonNull(switcher.getAttribute("class")).contains("is-checked");
        if (!isChecked && expectedActivity) {
            if (!Objects.requireNonNull(switcher.getAttribute("class")).contains("is-checked")) {
                switcherCore.click();
            }
        } else if (Objects.requireNonNull(switcher.getAttribute("class")).contains("is-checked")) {
            switcherCore.click();
        }
        return this;
    }

    public Stage getStage(int number) {
        return new Stage(number, getSelf());
    }

    public Stage getStage(String stageName) {
        return new Stage(stageName, getSelf());
    }

    public static class Stage extends Element {

        private static final ElementsCollection stagesList = $$x(".//div[contains(class, 'request-stage')][2]/div");
        private final SelenideElement parent;

        /**
         * Использовать только для модульного окна редактирования плана
         *
         * @param number - номер этапа
         * @param parent - родительский элемент(модальное окна)
         */
        public Stage(int number, SelenideElement parent) {
            super(parent.$$x(".//div[contains(@class, 'el-dialog__body')]//div[contains(@class, 'stage')]").get(number));
            this.parent = parent;
        }

        public Stage(String stageName, SelenideElement parent) {
            super(parent.$x(".//span[./*[normalize-space(text())='" + stageName + "']]//ancestor::div[@class = 'request-edit__main-container']"));
//            super(stagesList.asFixedIterable()
//                    .stream()
//                    .filter(stage -> Objects.equals(stage.$x(".//input[@placeholder='Этап']").getValue(), stageName))
//                    .findFirst()
//                    .orElse(null));
            this.parent = parent;
        }

        @Step("Проверить видимость {fieldName}")
        public Stage checkFieldsVisible() {
            checkFieldVisible("Название");
            checkFieldVisible("Срок в раб. дн.");
            checkFieldVisible("Порядок согласования");
            return this;
        }

        @Step("Проверить видимость поля {fieldName}")
        public Stage checkFieldVisible(String fieldName) {
            new InputField(getSelf(), fieldName).getSelf().shouldBe(visible);
            return this;
        }

        @Step("Проверить наименование этапа согласования")
        public Stage checkStageName(String stageName) {
            new InputField(getSelf(), "Название").getSelf().shouldHave(exactValue(stageName));
            return this;
        }

        @Step("Проверить отображение ФИО согласующего")
        public Stage checkCoordinator(String... coordinatorNames) {
            $$x(".//p[text()='Согласующий:']/following::p[1]").shouldHave(CollectionCondition.texts(coordinatorNames));
            return this;
        }

        @Step("Проверить отсутствие согласующего {relatedEntry}")
        public Stage checkAbsenceOfCoordinator(String relatedEntry) {
            getSelf().$x(".//div[./*[@class='el-tooltip title-icon']]")
                    .$x(".//p[text()='Согласующий:']/following::p[1]").shouldHave(text(relatedEntry));

            $x("//*[@class='el-tooltip title-icon']").hover();
            $x("//div[@role='tooltip']").shouldBe(Condition.visible)
                    .shouldHave(text("Отсутствует выбранный пользователь"));
            return this;
        }

        @Step("Проверить срок согласования этапа")
        public Stage checkTerm(String term) {
            WebElementCondition condition;
            if (Objects.equals(term, "")) {
                condition = Condition.attribute("innerText", term);
            } else {
                condition = text(term + " раб. дн.");
            }
            getSelf().$x(".//p[text()='Срок:']/following::p[1]").shouldHave(condition);
            return this;
        }

        @Step("Проверить значение поля")
        public Stage checkTermField(String value) {
            getSelf().$x(".//div[contains(@class,'coordination-term')]//input[@class='el-input__inner']").shouldHave(exactValue(value));
            return this;
        }

        @Step("Проверить Порядок согласования")
        public Stage checkOperator(String operator) {
            getSelf().$x(".//p[text()='Порядок согласования:']/following::p[1]").shouldHave(text(operator));
            return this;
        }

        @Step("Получить номер отсутствующего согласующего")
        public int getNumber(String coordinatorName) {
            List<String> coordinators = new ArrayList<>();
            getSelf().$$x(".//p[text()='Согласующий:']/following::p[1]")
                    .asFixedIterable()
                    .forEach(el -> coordinators.add(el.getAttribute("innerText")));
            return coordinators.indexOf(coordinatorName);
        }

        public CoordinationPlanEditPage.Stage.Coordinator getCoordinator(int number) {
            return new CoordinationPlanEditPage.Stage.Coordinator(number);
        }

        public OfferCoordinationPlanModalWindow getPlan() {
            return page(OfferCoordinationPlanModalWindow.class);
        }

    }
}
