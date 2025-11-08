package ru.t1.consulting.talentforce.pages.requestModule;

import com.codeborne.selenide.CollectionCondition;
import com.codeborne.selenide.Condition;
import com.codeborne.selenide.SelenideElement;
import com.codeborne.selenide.WebElementCondition;
import io.qameta.allure.Step;
import ru.t1.consulting.talentforce.pages.BasePage;
import ru.t1.consulting.talentforce.pages.components.regular.RegularButton;
import ru.t1.consulting.talentforce.pages.elements.Element;
import ru.t1.consulting.talentforce.utils.annotation.Page;
import ru.t1.consulting.talentforce.utils.annotation.ProxyPage;
import ru.t1.consulting.talentforce.utils.annotation.Title;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import static com.codeborne.selenide.Selenide.*;
import static io.qameta.allure.Allure.step;
import static org.assertj.core.api.Assertions.assertThat;

/**
 * Класс для работы со страницей просмотра плана согласования заявки
 */

@ProxyPage
@Title(name = "Карточка плана согласования заявки")
@Page(url = "/index.php?module=HRPAC_COORDINATION_PLANS&action=DetailView&record={0}")
public class CoordinationPlanDetailViewPage extends BasePage {

    SelenideElement tooltipIcon = $x("//*[@class='el-tooltip title-icon']");

    /**
     * Проверить, что отображается кнопку {button}"
     */
    public CoordinationPlanDetailViewPage checkButton(String button) {
        RegularButton.byText(button).checkClickable(true);
        return this;
    }

    /**
     * Нажать кнопку {button}"
     */
    public CoordinationPlanDetailViewPage clickButton(String button) {
        RegularButton.byText(button).click();
        return this;
    }

    @Step("Проверить название страницы")
    public void checkModuleTitle() {
        $x("//h3").shouldHave(Condition.text("Создание заявки"));
    }

    @Step("Нажать на кнопку \"Назад к редактированию\"")
    public void clickBackToEdit() {
        clickButton("Назад к редактированию");
    }

    @Step("Нажать на кнопку \"Отправить на согласование\"")
    public CoordinationRequestViewPage clickSendForApproval() {
        clickButton("Отправить на согласование");
        return page(CoordinationRequestViewPage.class);
    }

    @Step("Нажать на кнопку \"Создать план согласования\"")
    public CoordinationPlanEditViewPage clickCreateCoordinationPlan() {
        clickButton("Создать план согласования");
        return page(CoordinationPlanEditViewPage.class);
    }

    @Step("Нажать на кнопку \"Редактировать\"")
    public CoordinationPlanEditViewPage clickEditCoordinationPlan() {
        clickButton("Редактировать");
        return page(CoordinationPlanEditViewPage.class);
    }

    @Step("Проверить наличие плана согласования")
    public CoordinationPlanDetailViewPage checkCoordinationPlan() {
        $x("//div[@class='request-stage is-first']").shouldBe(Condition.visible);
        return this;
    }

    @Step("Проверить количество этапов")
    public CoordinationPlanDetailViewPage checkCountRequestStages(int count) {
        $$x("//div[@class='request-stage is-first']").shouldHave(CollectionCondition.size(count));
        return this;
    }

    public RequestStage getRequestStage(int number) {
        return new RequestStage(number);
    }

    @Step("Проверить отсутствие плана согласования")
    public void checkAbsenceOfPlan() {
        step("Проверить отображение пиктограммы с восклицательным знаком возле заголовка План согласования", () ->
                tooltipIcon.shouldBe(Condition.visible));
        step("Проверить текст Отсутствует подходящий план, нажмите на кнопку “Создать план согласования” ниже и заполните необходимые поля", () ->
                $x("//*[@class='request-edit__main-container']/p").shouldBe(Condition.visible)
                        .shouldHave(Condition.text("Отсутствует подходящий план, нажмите на кнопку “Создать план согласования” ниже и заполните необходимые поля"))
        );
        step("Навести курсор на пиктограмму и проверить отображение подсказки \"Отсутствует план согласования\"", () -> {
            tooltipIcon.hover();
            $x("//div[@role='tooltip']").shouldBe(Condition.visible).shouldHave(Condition.text("Отсутствует план согласования"));
        });
    }

    public static class RequestStage extends Element {
        public RequestStage(int number) {
            super($$x("//div[@class='request-stage is-first']").get(number));
        }

        @Step("Проверить наименование этапа согласования")
        public RequestStage checkStageName(String stageName) {
            getSelf().$x(".//h5").shouldHave(Condition.text(stageName));
            return this;
        }

        @Step("Проверить отображение ФИО согласующего")
        public RequestStage checkCoordinator(String... coordinatorNames) {
            List<String> coordinatorName = getSelf().$$x(".//p[text()='Согласующий:']/following::p[1]").texts();
            assertThat(coordinatorName).contains(coordinatorNames);
            return this;
        }

        @Step("Проверить отсутствие согласующего")
        public void checkAbsenceOfCoordinator(String relatedEntry) {
            step("Проверить, что отображается Согласующий: " + relatedEntry + " и пиктограмма с восклицательным знаком", () ->
                    getSelf().$x(".//div[./*[@class='el-tooltip title-icon']]").$x(".//p[text()='Согласующий:']/following::p[1]").shouldHave(Condition.text(relatedEntry)));
            step("Навести курсор на пиктограмму и проверить отображение подсказки \"Отсутствует выбранный пользователь\"", () -> {
                $x("//*[@class='el-tooltip title-icon']").hover();
                $x("//div[@role='tooltip']").shouldBe(Condition.visible).shouldHave(Condition.text("Отсутствует выбранный пользователь"));
            });
        }

        @Step("Проверить срок согласования этапа")
        public RequestStage checkTerm(String term) {
            WebElementCondition condition;
            if (Objects.equals(term, "")) {
                condition = Condition.attribute("innerText", term);
            } else condition = Condition.text(term + " раб. дн.");
            getSelf().$x(".//p[text()='Срок:']/following::p[1]").shouldHave(condition);
            return this;
        }

        @Step("Проверить Порядок согласования")
        public RequestStage checkOperator(String operator) {
            getSelf().$x(".//p[text()='Порядок согласования:']/following::p[1]").shouldHave(Condition.text(operator));
            return this;
        }

        @Step("Получить номер отсутствующего согласующего")
        public int getNumber(String coordinatorName) {
            List<String> coordinators = new ArrayList<>();
            getSelf().$$x(".//p[text()='Согласующий:']/following::p[1]").asFixedIterable().forEach(el -> coordinators.add(el.getAttribute("innerText")));
            return coordinators.indexOf(coordinatorName);
        }

        public CoordinationPlanDetailViewPage getPlan() {
            return page(CoordinationPlanDetailViewPage.class);
        }

    }


}
