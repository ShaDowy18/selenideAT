package ru.t1.consulting.talentforce.pages.administrationPanel.References;

import com.codeborne.selenide.Condition;
import com.codeborne.selenide.ElementsCollection;
import com.codeborne.selenide.Selenide;
import com.codeborne.selenide.SelenideElement;
import io.qameta.allure.Step;
import lombok.Getter;
import ru.t1.consulting.talentforce.pages.BasePage;
import ru.t1.consulting.talentforce.pages.components.regular.RegularButton;
import ru.t1.consulting.talentforce.pages.elements.modalwindows.SettingUpStageModalWindow;
import ru.t1.consulting.talentforce.testdata.entitiesManager.CandidateManager.SelectionStage;
import ru.t1.consulting.talentforce.utils.annotation.BackPage;
import ru.t1.consulting.talentforce.utils.annotation.Page;
import ru.t1.consulting.talentforce.utils.annotation.Title;

import java.time.Duration;
import java.util.Objects;
import java.util.Random;

import static com.codeborne.selenide.Condition.not;
import static com.codeborne.selenide.Condition.text;
import static com.codeborne.selenide.Selenide.$$x;
import static com.codeborne.selenide.Selenide.$x;
import static io.qameta.allure.Allure.step;

/**
 * Страница редактирования Шаблона этапов подбора
 */

@BackPage
@Title(name = "Редактирование шаблона этапов подбора")
@Page(url = "/index.php?module=STAGE_Templates&action=EditView&record={0}")
public class StageTemplatesEditViewPage extends BasePage {


    private static final SelenideElement unusedStages = $x("//div[@class='stage-form__dnd-left']");
    private static final SelenideElement usedStages = $x("//div[@class='stage-form__dnd-right']");
    private final String listStages = ".//div[contains(@class, 'stage-list__item')]";
    private final ElementsCollection unusedStagesElements = unusedStages.$$x(listStages);
    private final ElementsCollection usedStagesElements = usedStages.$$x(listStages);

    public StageTemplatesEditViewPage checkTimeOnStage(SelectionStage stage, int days, boolean expectedVisibility) {
        String expectedText = "Время на прохождение этапа " + days + " дн.";
        step("На этапе \"" + stage.getName() + "\"" + (expectedVisibility ? "" : " НЕ ") + "отображено значение \"Время на прохождение этапа " + days + " дн.\"", () ->
                $$x(listStages)
                        .find(text(stage.getName()))
                        .$x("./div[@class='sla-info']/p")
                        .should(expectedVisibility ? text(expectedText) : not(visible)));
        return this;
    }

    public StageTemplatesEditViewPage moveStageToColumn(String stageTemplateId, SelectionStage stage, SelectionStageTemplateColumn column) {
        step("Переместить этап \"" + stage.getName() + "\" в колонку \"" + column.getName() + "\"", () ->
                sql.getSQLSelectionStage().moveStageToColumnInStageTemplate(stageTemplateId, stage, column));
        Selenide.refresh();
        return this;
    }

    public StageTemplatesEditViewPage addRandomStage(String stagesTemplateId) {
        step("Добавить случайный этап в список \"Используемые этапы\"", () -> {
            Random rand = new Random();
            SelenideElement moveElem = unusedStagesElements.get(rand.nextInt(unusedStagesElements.size()));
            String moveElemName = moveElem.getAttribute("innerText");
            //Добавление этапа в шаблон (через БД)
            sql.getSQLSelectionStage().addStageToStagesTemplate(stagesTemplateId, moveElemName);
            Selenide.refresh();
        });
        return this;
    }

    public StageTemplatesEditViewPage deleteRandomStage(String stagesTemplateId) {
        step("Удалить случайный этап из списка \"Используемые этапы\"", () -> {
            Random rand = new Random();
            SelenideElement moveElem = usedStagesElements.get(rand.nextInt(usedStagesElements.size()));
            String moveElemName = moveElem.getAttribute("innerText");
            //Удаление этапа из шаблона (через БД)
            sql.getSQLSelectionStage().deleteStageInTemplate(stagesTemplateId, moveElemName);
            Selenide.refresh();
        });
        return this;
    }

    public StageTemplatesEditViewPage moveRandomStage(String stagesTemplateId) {
        step("Переместить случайный этап на другую позицию в списке \"Используемых этапов\"", () -> {
            Random rand = new Random();
            int numberMoveElem = rand.nextInt(usedStagesElements.size());
            SelenideElement moveElem = usedStagesElements.get(numberMoveElem);
            String moveElemName = Objects.requireNonNull(moveElem.getAttribute("innerText")).trim();
            if (numberMoveElem == (usedStagesElements.size() - 1)) {
                //Перемещение этапа вверх списка шаблона (через БД)
                sql.moveTopStagePosition(stagesTemplateId, moveElemName);
                Selenide.refresh();
            } else {
                //Перемещение этапа вниз списка шаблона (через БД)
                sql.getSQLSelectionStage().moveDownStagePositionInTemplate(stagesTemplateId, moveElemName);
                Selenide.refresh();
            }
        });
        return this;
    }

    public void clickSave() {
        step("Клик по кнопке сохранить", () -> {
            RegularButton.byText("Сохранить").click();
            step("Дождаться загрузки страницы ", () -> {
                $x("//div[@class='el-loading-mask']").shouldNotBe(Condition.visible, Duration.ofSeconds(20));
                $x("//a[contains(text(), 'Основной шаблон')]").shouldBe(Condition.visible, Duration.ofSeconds(20));
            });
        });
    }

    @Step("Кликнуть по иконке настройки этапа \"{stage.name}\"")
    public SettingUpStageModalWindow clickSettingUpStageSLA(SelectionStage stage) {
        usedStagesElements
                .find(text(stage.getName()))
                .$x("./div[@class='sla-info']/button")
                .shouldBe(clickable).click();
        return new SettingUpStageModalWindow().checkPopUp();
    }

    @Step("Проверить видимость иконки настройки этапа \"{stage.name}\"")
    public StageTemplatesEditViewPage checkSettingUpStageSLA(SelectionStage stage, boolean expectedVisibility) {
        $$x(listStages)
                .find(text(stage.getName()))
                .$x("./div[@class='sla-info']/p")
                .shouldBe(expectedVisibility ? visible : not(visible));
        return this;
    }

    @Getter
    public enum SelectionStageTemplateColumn {
        USED_STAGES("Используемые этапы", usedStages),
        UNUSED_STAGES("Неиспользуемые этапы", unusedStages);

        private final String name;
        private final SelenideElement element;

        SelectionStageTemplateColumn(String name, SelenideElement element) {
            this.name = name;
            this.element = element;
        }

    }
}
