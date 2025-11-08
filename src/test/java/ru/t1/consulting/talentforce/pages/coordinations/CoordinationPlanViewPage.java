package ru.t1.consulting.talentforce.pages.coordinations;

import com.codeborne.selenide.*;
import io.qameta.allure.Step;
import ru.t1.consulting.talentforce.pages.BasePage;
import ru.t1.consulting.talentforce.pages.components.regular.RegularButton;
import ru.t1.consulting.talentforce.pages.elements.Element;
import ru.t1.consulting.talentforce.utils.annotation.Page;
import ru.t1.consulting.talentforce.utils.annotation.Title;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import static com.codeborne.selenide.Condition.partialText;
import static com.codeborne.selenide.Selenide.*;
import static org.junit.jupiter.api.Assertions.assertTrue;


/**
 * Класс для работы со страницей просмотра плана согласования заявки
 */

@Title(name = "Карточка плана согласования заявки")
@Page(url = "/coordination_plan/{0}")
public class CoordinationPlanViewPage extends BasePage {

    ElementsCollection listDocument = $$x("//div[@class='documents__list']/div[@class='document']");
    SelenideElement buttonAdditionalActions = $x("//div[@class='header']//ul[contains(@class,'el-dropdown-menu')]/li/div[@class='el-submenu__title']");
    SelenideElement tooltipIcon = $x("//*[@class='el-tooltip title-icon']");

    public CoordinationPlanViewPage checkButton(String button) {
        RegularButton.byText(button).checkClickable(true);
        return this;
    }

    @Step("Проверить адрес страницы на соответствие")
    public CoordinationPlanViewPage checkURL(String reqID) {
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

    @Step("Проверить хедер страницы создания")
    public CoordinationPlanViewPage checkBreadCrumbs() {
        $x("//div[@class='module-part']//img[contains(@src,'HRPAC_COORDINATION_PLANS')]").shouldBe(visible);
        $x(".//div[@class='bread-crumbs']")
                .shouldHave(partialText("Заявки"))
                .shouldHave(partialText("Создание заявки"));
        return this;
    }

    @Step("Проверить видимость кнопок")
    public CoordinationPlanViewPage checkButtonVisible() {
        RegularButton.byText("Отменить").checkVisible(true);
        RegularButton.byText("Назад к редактированию").checkVisible(true);
        RegularButton.byText("Сохранить как черновик").checkVisible(true);
        RegularButton.byText("Отправить на согласование").checkVisible(true);
        RegularButton.byText("Редактировать план").checkVisible(true);
        return this;
    }

    @Step("Нажать на кнопку \"{nameButton}\"")
    public <F> F clickButton(String nameButton, Class<F> pageClass) {
        sleep(1000);
        RegularButton.byText(nameButton).click();
        return page(pageClass);
    }

    @Step("Проверить наличие плана согласования")
    public CoordinationPlanViewPage checkCoordinationPlan() {
        $x("//div[@class='request-stage is-first']").shouldBe(Condition.visible);
        return this;
    }

    @Step("Проверить количество этапов")
    public CoordinationPlanViewPage checkCountRequestStages(int count) {
        $$x("//div[@class='request-stage is-first']").shouldHave(CollectionCondition.size(count));
        return this;
    }

    @Step("Проверить количество этапов")
    public CoordinationPlanViewPage checkCountCoordinators(int count) {
        $$x("//div[contains(@class, 'request-stage__middle')]").shouldHave(CollectionCondition.size(count));
        return this;
    }

    @Step("Проверить возможность пролистывания страницы")
    public CoordinationPlanViewPage checkScrolling() {
        $$x("//div[contains(@class, 'request-stage__middle')]").last().scrollIntoView(true);
        return this;
    }

    public RequestStage getStage(int number) {
        return new RequestStage(number);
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
            $$x(".//p[text()='Согласующий:']/following::p[1]").shouldHave(CollectionCondition.texts(coordinatorNames));
            return this;
        }

        @Step("Проверить отсутствие согласующего {relatedEntry}")
        public RequestStage checkAbsenceOfCoordinator(String relatedEntry) {
            getSelf().$x(".//div[./*[@class='el-tooltip title-icon']]").$x(".//p[text()='Согласующий:']/following::p[1]").shouldHave(Condition.text(relatedEntry));

            $x("//*[@class='el-tooltip title-icon']").hover();
            $x("//div[@role='tooltip']").shouldBe(Condition.visible).shouldHave(Condition.text("Отсутствует выбранный пользователь"));
            return this;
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
            getSelf().$$x(".//p[text()='Согласующий:']/following::p[1]")
                    .asFixedIterable()
                    .forEach(el -> coordinators.add(el.getAttribute("innerText")));
            return coordinators.indexOf(coordinatorName);
        }

        public CoordinationPlanViewPage getPlan() {
            return page(CoordinationPlanViewPage.class);
        }

    }
}
