package ru.t1.consulting.talentforce.pages.requestModule;

import com.codeborne.selenide.CollectionCondition;
import com.codeborne.selenide.Condition;
import com.codeborne.selenide.Selenide;
import com.codeborne.selenide.SelenideElement;
import io.qameta.allure.Step;
import ru.t1.consulting.talentforce.pages.BasePage;
import ru.t1.consulting.talentforce.pages.components.regular.RegularButton;
import ru.t1.consulting.talentforce.pages.elements.Element;
import ru.t1.consulting.talentforce.pages.elements.fields.DropDownListField;
import ru.t1.consulting.talentforce.pages.elements.fields.InputField;
import ru.t1.consulting.talentforce.utils.annotation.Page;
import ru.t1.consulting.talentforce.utils.annotation.ProxyPage;
import ru.t1.consulting.talentforce.utils.annotation.Title;

import static com.codeborne.selenide.Condition.*;
import static com.codeborne.selenide.Selenide.*;
import static org.assertj.core.api.Assertions.assertThat;


/**
 * Класс для работы со страницей редактирования плана согласования заявки
 */

@ProxyPage
@Title(name = "Редактирование плана согласования заявки")
@Page(url = "/index.php?module=HRPAC_COORDINATION_PLANS&action=EditView&record={0}")
public class CoordinationPlanEditViewPage extends BasePage {

    SelenideElement switcher = $x("//div[@role='switch' and contains(@class, 'el-switch body')]");
    SelenideElement deadlineField = $x("//div[contains(@class,'coordination-term')]//input[@class='el-input__inner']");

    @Step("Нажать на кнопку {value}")
    public CoordinationPlanEditViewPage clickButton(String value) {
        RegularButton.byText(value).click();
        return this;
    }

    @Step("Нажать на кнопку \"Сохранить\"")
    public CoordinationPlanDetailViewPage clickSave() {
        clickButton("Сохранить");
        return page(CoordinationPlanDetailViewPage.class);
    }

    @Step("Нажать на кнопку \"Отменить\"")
    public CoordinationPlanDetailViewPage clickCancel() {
        clickButton("Отменить");
        assertThat(Selenide.switchTo().alert().getText()).isEqualTo("Закрыть без сохранения изменений?");
        Selenide.switchTo().alert().accept();
        return page(CoordinationPlanDetailViewPage.class);
    }

    @Step("Проверить, выделение обязательных полей красным: \"Наименование\", \"Причина открытия вакансии\", \"Должностные Требования\"")
    public CoordinationPlanEditViewPage checkHighlightingRequiredFields() {
        getStage(0).getCoordinator(0).getSelf().$x(".//div[@data-name='user_name']//input")
                .shouldHave(Condition.cssValue("border", "1px solid rgb(204, 14, 14)"));
        //deadlineField.shouldHave(Condition.cssValue("border", "1px solid rgb(204, 14, 14)"));
        return this;
    }

    @Step("Проверить, что свитчер \"Указание срока у этапов\" - {expectedActivity}")
    public CoordinationPlanEditViewPage checkDeadlineForStage(boolean expectedActivity) {
        if (expectedActivity) {
            switcher.shouldHave(Condition.attributeMatching("class", ".*is-checked.*"));
            deadlineField.shouldNotHave(Condition.attribute("disabled"));
        } else {
            switcher.shouldNotHave(Condition.attributeMatching("class", ".*is-checked.*"));
            deadlineField.shouldHave(attribute("disabled", "true"));
        }
        return this;
    }

    @Step("Нажать на переключатель \"Указание срока у этапов\"")
    public CoordinationPlanEditViewPage switchDeadlineForStage(boolean expectedActivity) {
        SelenideElement switcherCore = switcher.$x(".//span[@class='el-switch__core']");
        if (expectedActivity) {
            if (!switcher.getAttribute("class").contains("is-checked")) switcherCore.click();
        } else if (switcher.getAttribute("class").contains("is-checked")) switcherCore.click();
        return this;
    }

    @Step("Проверить количество этапов")
    public CoordinationPlanEditViewPage checkCountRequestStages(int count) {
        $$x("//div[@class='application-stage' and not(@style='display: none;')]").shouldHave(CollectionCondition.size(count));
        return this;
    }

    public Stage getStage(int number) {
        return new Stage(number);
    }


    public static class Stage extends Element {
        public Stage(int number) {
            super($$x("//div[@class='application-stage']").get(number));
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

        @Step("Заполнить поле = {fieldName}")
        public Stage fillField(String fieldName, String value) {
            new InputField(getSelf(), fieldName).input(value);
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

        @Step("Удалить этап")
        public CoordinationPlanEditViewPage deleteStage() {
            RegularButton.byText("Удалить этап", getSelf()).click();
            return page(CoordinationPlanEditViewPage.class);
        }

        public Coordinator getCoordinator(int number) {
            return new Coordinator(number);
        }

        public Coordinator getCoordinator(int number, Stage parent) {
            return new Coordinator(number, parent);
        }

        public CoordinationPlanEditViewPage getPlan() {
            return page(CoordinationPlanEditViewPage.class);
        }

        public class Coordinator extends Element {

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
                RegularButton.byText("Удалить согласующего", getSelf()).click();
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

            public CoordinationPlanEditViewPage getPlan() {
                return page(CoordinationPlanEditViewPage.class);
            }

            public Stage getStage(int number) {
                return new Stage(number);
            }
        }
    }
}
