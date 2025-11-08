package ru.t1.consulting.talentforce.pages.candidatesVerification;


import com.codeborne.selenide.CollectionCondition;
import com.codeborne.selenide.Condition;
import com.codeborne.selenide.Selenide;
import com.codeborne.selenide.SelenideElement;
import io.qameta.allure.Step;
import lombok.Getter;
import ru.t1.consulting.talentforce.pages.administrationPanel.PanelAdministrationPage;
import ru.t1.consulting.talentforce.pages.candidateQuestionnaire.CandidateQuestionnaireDetailViewPage;
import ru.t1.consulting.talentforce.testdata.entitiesManager.CandidateManager.VerificationStage;
import ru.t1.consulting.talentforce.utils.annotation.BackPage;
import ru.t1.consulting.talentforce.utils.annotation.Page;
import ru.t1.consulting.talentforce.utils.annotation.Title;

import java.time.Duration;
import java.util.List;
import java.util.stream.Collectors;

import static com.codeborne.selenide.Condition.not;
import static com.codeborne.selenide.Selenide.*;
import static org.assertj.core.api.Assertions.assertThat;

/**
 * Класс для работы с канбан-доской "Проверка кандидатов"
 */

@BackPage
@Title(name = "Проверка кандидатов")
@Page(url = "/index.php?module=BOARD_VERIFICATION_STAGES&action=index&return_module=BOARD_VERIFICATION_STAGES&return_action=DetailView&type_item={0}")
public class BoardVerificationStagesPage extends PanelAdministrationPage {

    //Локатор для карточки кандидата через этап
    private final String candidateItemWithStage = "//div[contains(@data-id,'%s')]/descendant::div[@class='kanban-item']//p[normalize-space()='%s']";
    //Локатор карточки анкеты по ID
    private final String questionnaireCard = "//div[@data-eid='%s']";


    @Step("Проверить видимость элементов на канбан-доске")
    public BoardVerificationStagesPage checkBoardVisible() {
        $x("//a[@title='Фильтр']").as("Видимость пиктограммы \"Фильтр\"").shouldBe(visible, Duration.ofSeconds(90));
        $x("//div[@class='kanban-container']").shouldBe(visible);
        $$x("//div[@class='kanban-container']/div[@class='kanban-board']").as("Видимость канбан-доски").shouldBe(CollectionCondition.sizeGreaterThan(0));
        $x("//a[@class='buttontoggle button-toggle-collapsed']").click();
        $x("//div[normalize-space()='Настройки']").as("Видимость кнопки \"Настройки\"").shouldBe(visible);
        $x("//div[normalize-space()='Выбор досок']").as("Видимость кнопки \"Выбор досок\"").shouldBe(visible);
        $x("//a[@class='buttontoggle button-toggle-expanded']").click();
        return this;
    }

    @Step("Проверить наименование анкеты")
    public BoardVerificationStagesPage checkBoardName(String boardName) {
        $x("//h1[text()='" + boardName + "']").shouldBe(visible);
        return this;
    }

    @Step("Открыть анкету анкеты кандидата")
    public CandidateQuestionnaireDetailViewPage openCandidateQuestionnaire(String idQuestionnaire) {
        $x(String.format(questionnaireCard, idQuestionnaire))
                .shouldBe(enabled, Duration.ofSeconds(90)).hover()
                .click();
        Selenide.switchTo().frame($x("//iframe[@id='iframemodal']"));
        return page(CandidateQuestionnaireDetailViewPage.class);
    }

    @Step("Закрыть анкету")
    public BoardVerificationStagesPage closeCandidateQuestionnaire() {
        Selenide.refresh(); //TODO костыль(нужен клик на крестик в iframe)
        return this;
    }

    @Step("Проверить статус анкеты")
    public BoardVerificationStagesPage checkVerificationStage(String idQuestionnaire, VerificationStage expectedStage) {
        $x(String.format(questionnaireCard, idQuestionnaire))
                .$x("./ancestor::div[@class='kanban-board']")
                .shouldHave(Condition.attribute("data-id", "_" + expectedStage.getValue()));
        return this;
    }

    @Step("Проверить карточку анкеты")
    public BoardVerificationStagesPage checkQuestionnaireCard(String idQuestionnaire, String fio, VerificationStage expectedStage, boolean forBank) {
        $x(String.format(questionnaireCard, idQuestionnaire))
                .$x("./ancestor::div[@class='kanban-board']")
                .shouldHave(Condition.attribute("data-id", "_" + expectedStage.getValue()));
        $x(String.format(questionnaireCard, idQuestionnaire))
                .$x(".//p[normalize-space()='Банк']")
                .shouldBe(forBank ? visible : not(visible));
        $x(String.format(questionnaireCard, idQuestionnaire))
                .$x(".//p[1]")
                .shouldHave(Condition.text(fio));
        return this;
    }


    @Step("Перемещение карточки на этап \"{nameStage.name}\"")
    public BoardVerificationStagesPage moveCandidateCardToStage(String idQuestionnaire, VerificationStage nameStage) {
        SelenideElement card = $x(String.format(questionnaireCard + "/child::div[@class='item_handle drag_handler']", idQuestionnaire))
                .shouldBe(enabled, Duration.ofSeconds(90)).hover();
        SelenideElement stage = $x(String.format("//div[contains(@data-id,'%s')]", nameStage.getValue()));
        actions().dragAndDrop(card, stage).perform();
        Selenide.sleep(1000);
        return this;
    }

    @Step("Клик по кнопке \"Настройки\"")
    public BoardVerificationStagesSettingsPage clickSetting() {
        $x("//a[normalize-space()='Настройки' and @style]").click();
        return page(BoardVerificationStagesSettingsPage.class);
    }

    @Step("Клик по кнопке \"Выбор досок\"")
    public BoardVerificationStagesSelectionPage clickSelectBoard() {
        $x("//a[normalize-space()='Выбор досок']").click();
        return page(BoardVerificationStagesSelectionPage.class);
    }

    @Step("Проверить отображение столбца \"{nameColumn}\"")
    public BoardVerificationStagesPage checkColumnDisplay(VerificationStage verificationStage, boolean display) {
        $x("//div[contains(@data-id,'" + verificationStage.getValue() + "')]").shouldBe(display ? visible : not(visible));
        return this;
    }

    @Step("Проверить отображение анкет на этапе \"{nameColumn}\"")
    public BoardVerificationStagesPage checkQuestionnairesDisplay(VerificationStage verificationStage, boolean display) {
        $x("//div[contains(@data-id,'" + verificationStage.getValue() + "')]//main/div").shouldBe(display ? visible : not(visible));
        return this;
    }

    @Step("Проверить сортировку анкет на этапе \"{stage.name}\"")
    public BoardVerificationStagesPage checkSortingOnStage(VerificationStage stage, List<String> listQuestionnaires) {
        List<String> result = $$x(String.format("//div[@data-id='_%s']//div[@class='kanban-item']", stage.getValue()))
                .asFixedIterable()
                .stream()
                .map(el -> el.getAttribute("data-eid"))
                .collect(Collectors.toList());
        System.out.println(result);
        assertThat(result).as("Список анкет на этапе " + stage.getName()).isEqualTo(listQuestionnaires);
        return this;
    }

    @Step("Проверить соответствия списка этапов")
    public void checkListOfStages(List<String> stages) {
        $$x("//div[@class='kanban-title-board']")
                .as("Список этапов")
                .shouldHave(CollectionCondition.containExactTextsCaseSensitive(stages));

    }

    @Getter
    public enum BoardsPages {
        HR("Анкета для трудоустройства", "lkk_candidate_questionnaire_hr"),
        SECURITY("", "lkk_candidate_questionnaire");

        final String value;
        final String name;

        BoardsPages(String name, String value) {
            this.name = name;
            this.value = value;
        }
    }
}
