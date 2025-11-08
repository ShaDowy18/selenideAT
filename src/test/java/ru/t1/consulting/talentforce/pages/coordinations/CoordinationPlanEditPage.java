package ru.t1.consulting.talentforce.pages.coordinations;

import com.codeborne.selenide.*;
import io.qameta.allure.Step;
import ru.t1.consulting.talentforce.pages.BasePage;
import ru.t1.consulting.talentforce.pages.components.regular.RegularButton;
import ru.t1.consulting.talentforce.pages.components.regular.RegularSwitcher;
import ru.t1.consulting.talentforce.pages.elements.Element;
import ru.t1.consulting.talentforce.pages.elements.fields.DropDownListField;
import ru.t1.consulting.talentforce.pages.elements.fields.InputField;
import ru.t1.consulting.talentforce.utils.annotation.Page;
import ru.t1.consulting.talentforce.utils.annotation.Title;

import java.util.Objects;

import static com.codeborne.selenide.Condition.*;
import static com.codeborne.selenide.Selenide.*;
import static org.assertj.core.api.Assertions.assertThat;

@Title(name = "Страница редактирования плана согласования")
@Page(url = "/coordination_plan/{0}/edit")
public class CoordinationPlanEditPage extends BasePage {

    private static final ElementsCollection stagesList = $$x("//div[@class='plan-edit__body']/div/child::div[contains(class, application-stage)][2]/div");
//    private final SelenideElement switcher = $x("//div[@role='switch' and contains(@class, 'el-switch body')]");
    private final RegularSwitcher switcherDeadline = RegularSwitcher.byText("Указание срока у этапов");

    public CoordinationPlanEditPage checkButton(String button) {
        RegularButton.byText(button).checkClickable(true);
        return this;
    }

    @Step("Проверить хедер страницы создания")
    public CoordinationPlanEditPage checkBreadCrumbs() {
        $x("//div[@class='module-part']//img[contains(@src,'HRPAC_COORDINATION_PLANS')]").shouldBe(visible);
        $x(".//div[@class='bread-crumbs']")
                .shouldHave(partialText("Заявки"))
                .shouldHave(partialText("Редактирование плана"));
        return this;
    }

    @Step("Нажать на кнопку \"Отменить\"")
    public CoordinationPlanViewPage clickCancel() {
        clickButton("Отменить", null);
        assertThat(Selenide.switchTo().alert().getText()).isEqualTo("Закрыть без сохранения изменений?");
        Selenide.switchTo().alert().accept();
        return page(CoordinationPlanViewPage.class);
    }

    @Step("Нажать на кнопку \"{nameButton}\"")
    public <F> F clickButton(String nameButton, Class<F> pageClass) {
        RegularButton.byText(nameButton).click();
        return page(pageClass);
    }

    @Step("Проверить, что свитчер \"Указание срока у этапов\" - {expectedActivity}")
    public CoordinationPlanEditPage checkDeadlineForStage(boolean expectedActivity) {
        switcherDeadline.checkState(expectedActivity);
//        SelenideElement deadlineField = $x("//div[contains(@class,'coordination-term')]//input[@class='el-input__inner']");
//        if (expectedActivity) {
//            switcher.shouldHave(Condition.attributeMatching("class", ".*is-checked.*"));
//            deadlineField.shouldNotHave(Condition.attribute("disabled"));
//        } else {
//            switcher.shouldNotHave(Condition.attributeMatching("class", ".*is-checked.*"));
//            deadlineField.shouldHave(attribute("disabled", "true"));
//        }
        return this;
    }

    @Step("Нажать на переключатель \"Указание срока у этапов\"")
    public CoordinationPlanEditPage switchDeadlineForStage(boolean expectedActivity) {
        switcherDeadline.setState(expectedActivity);
//        SelenideElement switcherCore = switcher.$x(".//span[@class='el-switch__core']");
//        if (expectedActivity) {
//            if (!Objects.requireNonNull(switcher.getAttribute("class")).contains("is-checked")) switcherCore.click();
//        } else if (Objects.requireNonNull(switcher.getAttribute("class")).contains("is-checked")) switcherCore.click();
        return this;
    }

    @Step("Проверить количество этапов")
    public CoordinationPlanEditPage checkCountRequestStages(int count) {
        $$x("//div[@class='application-stage' and not(@style='display: none;')]").shouldHave(CollectionCondition.size(count));
        return this;
    }

    @Step("Проверить возможность пролистывания страницы")
    public CoordinationPlanEditPage checkScrolling() {
        $$x("//div[@class='application-stage' and not(@style='display: none;')]").last().scrollIntoView(true);
        $$x("//div[@class='application-stage' and not(@style='display: none;')]").last().shouldBe(visible);
        return this;
    }

    public Stage getStage(int number) {
        return new Stage(number);
    }

    public Stage getStage(String stageName) {
        return new Stage(stageName);
    }

    public static class Stage extends Element {

        public Stage(int number) {
            super($$x("//div[contains(class, application-stage)]").get(number));
        }

        public Stage(String stageName) {
            super(stagesList.asFixedIterable()
                    .stream()
                    .filter(stage -> Objects.equals(stage.$x(".//input[@placeholder='Этап']").getValue(), stageName))
                    .findFirst()
                    .orElse(null));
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

        @Step("Проверить что значение поля \"Порядок согласования\" = {value}")
        public Stage checkAgreementOrder(String value) {
            new DropDownListField("Порядок согласования").getSelf().shouldHave(Condition.value(value));
            return this;
        }

        @Step("Добавить согласующего")
        public Stage addCoordinator() {
            RegularButton.byText("Добавить согласующего").click();
            return this;
        }

        @Step("Проверить, что количество согласующих = {0}")
        public Stage checkCoordinatorsCount(int count) {
            $$x("//div[@class='coordinator']").shouldHave(CollectionCondition.size(count));
            return this;
        }

        @Step("Очистить поле {fieldName}")
        public Stage clearField(String fieldName) {
            new InputField(getSelf(), fieldName).clear();
            return this;
        }

        @Step("Проверить доступность поля срока, ожидается : {expected}")
        public Stage checkTermAvailable(boolean expected) {
            getSelf().$x(".//div[contains(@class,'coordination-term')]//input[@class='el-input__inner']")
                    .shouldBe(expected ? editable : not(editable));
            return this;
        }

        @Step("Проверить значение поля")
        public Stage checkTerm(String value) {
            getSelf().$x(".//div[contains(@class,'coordination-term')]//input[@class='el-input__inner']").shouldHave(exactValue(value));
            return this;
        }

        @Step("Проверить количество согласующих")
        public Stage checkCountCoordinators(int count) {
            getSelf().$$x(".//div[@class='coordinator' and not(@style='display: none;')]").shouldHave(CollectionCondition.size(count));
            return this;
        }

        @Step("Проверить валидацию поля {fieldName}")
        public Stage checkFieldValidation(String fieldName) {
            new InputField($x(".//div[@class='application-stage validationErrorClass']"), fieldName)
                    .getSelf()
                    .shouldHave(Condition.cssValue("background-color", "rgba(255, 225, 222, 1)"))
                    .$x("./following::div[@class='el-form-item__error'][1]")
                    .as(fieldName)
                    .shouldHave(Condition.exactText("Необходимо заполнить поле"));
            return this;
        }

        @Step("Проверить валидацию поля координатора")
        public Stage checkFieldValidation() {
            SelenideElement element = new DropDownListField($$x(".//input[@placeholder='Выберите']").last())
                    .getSelf();
            element.shouldHave(Condition.cssValue("border-style", "solid"));
            element.shouldHave(Condition.cssValue("border-color", "rgb(204, 14, 14)"));
            return this;
        }

        @Step("Удалить этап")
        public CoordinationPlanEditPage deleteStage() {
            RegularButton.byText("Удалить этап", getSelf()).click();
            return page(CoordinationPlanEditPage.class);
        }

        public Coordinator getCoordinator(int number) {
            return new Coordinator(number);
        }

        public Coordinator getCoordinator(int number, Stage parent) {
            return new Coordinator(number, parent);
        }

        public CoordinationPlanEditPage getPlan() {
            return page(CoordinationPlanEditPage.class);
        }

        public static class Coordinator extends Element {

            public Coordinator(int number) {
                super($$x("//div[@class='coordinator' and not(@style='display: none;')]").get(number));
            }

            public Coordinator(int number, Stage parent) {
                super(parent.getSelf().$$x(".//div[@class='coordinator' and not(@style='display: none;')]").get(number));
            }

            @Step("Проверить, что значение поля \"Тип согласующего\" = {value}")
            public Coordinator checkTypeOfCoordinator(String value) {
                getSelf().$x(".//div[@data-name='coordinator_type']//input").shouldHave(value(value));
                return this;
            }

            @Step("Проверить, что значение поля \"Согласующий\" = {value}")
            public Coordinator checkCoordinator(String value) {
                getSelf().$x(".//div[@data-name='user_name']//input").shouldHave(Condition.exactValue(value)).shouldHave();
                return this;
            }

            @Step("Проверить видимость кнопки \"Удалить согласующего\" = {value}")
            public Coordinator checkCoordinatorDeleteButton(boolean expectedVisibility) {
                getSelf().$x(".//button[contains(@class,'coordinator__delete-button')]").shouldBe(visible, enabled);
                return this;
            }

            @Step("Удалить согласующего")
            public void deleteCoordinator() {
                RegularButton.byText("Удалить согласующего").click();
            }

            @Step("Установить значение поля \"Тип согласующего\" = {value}")
            public Coordinator selectTypeOfCoordinator(String value) {
                new DropDownListField(getSelf().$x(".//div[@data-name='coordinator_type']//input")).select(value);
                return this;
            }

            @Step("Установить значение поля \"Согласующий\" = {value}")
            public Coordinator selectCoordinator(String value) {
                new DropDownListField(getSelf().$x(".//div[@data-name='user_name']//input")).selectWithInput(value);
                return this;
            }

            public CoordinationPlanEditPage getPlan() {
                return page(CoordinationPlanEditPage.class);
            }

            public Stage getStage(int number) {
                return new Stage(number);
            }
        }
    }
}
