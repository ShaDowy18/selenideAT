package ru.t1.consulting.talentforce.pages.elements.tabs;

import com.codeborne.selenide.*;
import io.qameta.allure.Step;
import ru.t1.consulting.talentforce.db.model.UserModel;
import ru.t1.consulting.talentforce.pages.components.regular.RegularButton;
import ru.t1.consulting.talentforce.pages.coordinations.RequestViewPage;
import ru.t1.consulting.talentforce.pages.elements.Element;

import java.util.List;
import java.util.Objects;

import static com.codeborne.selenide.Condition.*;
import static com.codeborne.selenide.Selenide.*;
import static org.assertj.core.api.Assertions.assertThat;

/**
 * Общий класс для работы с сайдбаром "План согласования" кандидата
 */
public class CoordinationPlanTab extends Element {

    private final ElementsCollection stagesList = $$x("//div[@class='stages-list']/div");

    public CoordinationPlanTab() {
        super($x("//div[@class='vacancies-tab']"));
    }

    public RequestViewPage getVacancyViewPage() {
        return new RequestViewPage();
    }

    @Step("Проверить видимость панели \"План согласования\", ожидается - {expected}")
    public CoordinationPlanTab checkPanelVisible(boolean expected) {
        getSelf().shouldBe(expected ? visible : not(visible));
        return this;
    }

    @Step("Проверить видимость панели \"План согласования\", ожидается - {expected}")
    public CoordinationPlanTab checkStages(List<String> stages) {
        assertThat(stagesList.asFixedIterable()
                .stream()
                .map(elem -> elem.$x("./p[@class='header']").text())
                .toList().equals(stages)).isEqualTo(true);
        return this;
    }

    @Step("Проверить активность этапа {stageName}")
    public CoordinationPlanTab checkStageActivity(String stageName) {
        stagesList.asFixedIterable()
                .stream()
                .filter(stage -> stage.text().equals(stageName))
                .forEach(stage -> stage.shouldHave(cssValue("border-radius", "16px")));
        return this;
    }

    @Step("Проверить активность этапа {stageName}")
    public CoordinationPlanTab checkStageActivity(String stageName, boolean expectedActivity) {
        WebElementCondition condition = Condition.attributeMatching("class", ".*is-active");
        stagesList.asFixedIterable()
                .stream()
                .filter(stage -> stage.text().equals(stageName))
                .forEach(stage -> stage.shouldHave(expectedActivity ? not(condition) : condition));
        return this;
    }

    @Step("Обратить внимание на информацию на этапе {stageName}")
    public CoordinationPlanTab checkStageInfo(String stageName, String period, String procedure) {
        SelenideElement stageElement = getStage(stageName).getSelf();
        stageElement.$x(".//p[@class = 'header']").shouldHave(text(stageName));
        stageElement.$x(".//div[@class = 'tags']").shouldHave(partialText(period));
        stageElement.$x(".//div[@class = 'tags']").shouldHave(partialText(procedure));
        stageElement.$x(".//div[@class = 'coordinator-list']").shouldBe(visible);
        return this;
    }

    @Step("Обратить внимание на согласующих {stageName}")
    public CoordinationPlanTab checkStageCoordinators(String stageName, UserModel coordinator) {
        ElementsCollection stageElement = getStage(stageName).getSelf().$$x("./child::div[@class = 'coordinator-list']/div");
        assertThat(stageElement.texts().get(0).contains(coordinator.getLast_name() + " " + coordinator.getFirst_name())).isEqualTo(true);
        stageElement.get(0).lastChild().shouldBe(visible);
        return this;
    }

    @Step("Навести курсор на пиктограмму решения согласующего")
    public CoordinationPlanTab checkCoordinationIcon(String stageName, String status) {
        ElementsCollection stageElement = getStage(stageName).getSelf().$$x("./child::div[@class = 'coordinator-list']/div");
        stageElement.get(0).lastChild().hover();
        $x("//div[@role='tooltip']").shouldBe(visible).shouldHave(text(status));
        return this;
    }

    @Step("Скрыть панель")
    public void closePanel() {
        RegularButton.byText("План", getSelf()).click();
        getSelf().shouldNotBe(visible);
        new RequestViewPage();
    }

    public Stage getStage(String stageName) {
        sleep(1000);
        return new Stage(stageName);
    }

    public Stage getStage(int number) {
        return new Stage(number);
    }

    public static class Stage extends Element {

        private static final ElementsCollection stagesList = $$x("//div[@class='stages-list']//div[contains(@class,'stage')]");

        public Stage(int number) {
            super(stagesList.get(number));
        }

        public Stage(String stageName) {
            super(stagesList.asFixedIterable()
                    .stream()
                    .filter(stage -> Objects.equals(stage.$x("./p[@class='header']").text(), stageName))
                    .findFirst()
                    .orElseThrow());
        }

        @Step("Проверить Наименование этапа")
        public Stage checkStageName(String stageName) {
            getSelf().$x(".//div[@class='header']").shouldHave(text(stageName));
            return this;
        }

        @Step("Проверить количество согласующих на этапе")
        public Stage checkCoordinators(int coordinatorAmount) {
            getSelf().$$x(".//div[contains(@class,'coordinator-list')]/div").shouldHave(CollectionCondition.size(coordinatorAmount));
            return this;
        }

        @Step("Проверить имена согласующих на этапе")
        public Stage checkCoordinators(String... coordinatorNames) {
            getSelf().$$x(".//div[contains(@class,'coordinator-list')]/div").shouldHave(CollectionCondition.textsInAnyOrder(coordinatorNames));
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


        public Stage.Coordinator getCoordinator(int number) {
            return new Stage.Coordinator(number, getSelf());
        }

        @Step("Обратить внимание на согласующего {coordinator.last_name} {coordinator.first_name}")
        public Stage.Coordinator getCoordinator(UserModel coordinator) {
            return new Stage.Coordinator(coordinator.getLast_name() + " " + coordinator.getFirst_name(), getSelf());
        }

        public static class Coordinator extends Element {
            private final SelenideElement parent;
            SelenideElement tooltip = $x("//div[@role='tooltip']");

            public Coordinator(int number, SelenideElement parent) {
                super(parent.$$x(".//div[contains(@class,'coordinator-list')]").get(number));
                this.parent = parent;
            }

            public Coordinator(String coordinatorName, SelenideElement parent) {
                super(parent.$x(".//div[./*[normalize-space(text())='" + coordinatorName + "']]"));
                this.parent = parent;
            }

            public Stage getStage(int number) {
                return new Stage(number);
            }

            public Stage getStage(String stageName) {
                return new Stage(stageName);
            }

            public Stage.Coordinator getCoordinator(int number) {
                return new Stage.Coordinator(number, parent);
            }

            @Step("Проверить активность согласующего (активные согласующие отображаются синим цветом)")
            public Stage.Coordinator checkCoordinatorsActivity(boolean expectedActivity) {
                WebElementCondition condition = Condition.cssValue("color", "rgba(0, 117, 219, 1)");
                getSelf().$x(".//child::span").shouldBe(expectedActivity ? condition : not(condition));
                return this;
            }

            @Step("Проверить, что ФИО согласующего, перенаправившего заявку перечеркнуто")
            public Stage.Coordinator checkStrikethroughCoordinators() {
                getSelf().$x("./span").shouldHave(Condition.attribute("class", "strikethrough"));
                return this;
            }

            @Step("Проверить отображение пиктограммы \"{icon.iconMessage}\"")
            public Stage.Coordinator checkIconVisibility(Stage.Coordinator.Icons icon) {
                getSelf().$x("./*[contains(class, el-tooltip) and ./*[@fill='" + icon.iconFill + "']]").shouldBe(visible);
                return this;
            }

            @Step("Проверить отображение подсказки \"{icon.iconMessage}\" при наведении на пиктограмму решения согласующего")
            public Stage.Coordinator checkTooltipMessage(Stage.Coordinator.Icons icon) {
                getSelf().$x("./*[contains(class, el-tooltip) and ./*[@fill='" + icon.iconFill + "']]").hover();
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
