package ru.t1.consulting.talentforce.pages.elements.tabs.candidates;

import com.codeborne.selenide.CollectionCondition;
import com.codeborne.selenide.Condition;
import com.codeborne.selenide.Selenide;
import com.codeborne.selenide.SelenideElement;
import io.qameta.allure.Step;
import ru.t1.consulting.talentforce.pages.candidates.CandidateViewPage;
import ru.t1.consulting.talentforce.pages.components.regular.RegularButton;
import ru.t1.consulting.talentforce.pages.elements.Element;
import ru.t1.consulting.talentforce.pages.elements.fields.DropDownListField;
import ru.t1.consulting.talentforce.pages.elements.fields.InputField;

import java.util.List;

import static com.codeborne.selenide.ClickOptions.usingJavaScript;
import static com.codeborne.selenide.Selenide.*;
import static ru.t1.consulting.talentforce.pages.elements.fields.Field.FieldType.DROPDOWN_MULTI;

public class CheckListTab extends Element {

    public CheckListTab() {
        super($x("//div[@id='pane-checklist']"));
    }

    @Step("Проверить отсутствие прикрепленных вакансий")
    public void checkAbsenceOfCheckLists() {
        $x("//div[@id='pane-checklist']//div[contains(@class,'alert alert--info')]").shouldBe(Condition.visible)
                .shouldHave(Condition.text("Прикрепленных вакансий еще нет"));
    }

    @Step("Нажать на раскрывающийся список с наименование вакансии")
    public CheckListTab openVacancyInCheckList(String vacancyName) {
        $x("//div[@role='button' and text()='" + vacancyName + "']").click();
        return this;
    }

    @Step("Проверить список с названиями < Наименование вакансии >")
    public CheckListTab checkVacanciesList(String... vacancies) {
        $$x("//div[@class='el-collapse-item']").shouldHave(CollectionCondition.texts(vacancies));
        return this;
    }

    @Step("Проверить, что отображается блок {blockName}")
    public CheckListTab checkQuestionBlockInCheckList(String blockName) {
        $x("//div[@class='assessment-form__section' and ./h3[text()='" + blockName + "']]").shouldBe(visible, enabled);
        return this;
    }

    public QuestionBlock getQuestionBlock(String blockName) {
        QuestionBlock questionBlock = new QuestionBlock(blockName);
        questionBlock.getSelf().scrollIntoView(true);
        return questionBlock;
    }

    @Step("Сохранить изменения Чек-листа")
    public CandidateViewPage saveCheckList() {
        RegularButton.byText("Сохранить изменения").click();
        Selenide.sleep(1000);
        return page(CandidateViewPage.class);
    }

    public static class QuestionBlock extends Element {
        public QuestionBlock(String blockName) {
            super($x("//div[@class='assessment-form__section' and ./h3[text()='" + blockName + "']]"));
        }

        @Step("Выбрать вариант ответа на вопрос - {name}")
        public QuestionBlock chooseAnswerOption(String name, String answer) {
            $x("//*[normalize-space(text()='" + name + "')]//following::label[./*[contains(text(),'" + answer + "')]][1]/span[@class='el-radio__input']").click();
            return this;
        }

        @Step("Заполнить поле многострочного ответа на вопрос - {name}")
        public QuestionBlock fillTextAnswer(String name, String answer) {
            SelenideElement textarea = $x("//*[normalize-space(text())='" + name + "']//following::textarea[@class='el-textarea__inner'][1]");
            textarea.click();
            textarea.sendKeys(answer);
            return this;
        }

        @Step("Заполнить поле однострочного ответа на вопрос - {name}")
        public QuestionBlock fillInputAnswer(String name, String answer) {
            new InputField(name).input(answer);
            return this;
        }

        @Step("Заполнить поле выбора даты и времени на вопрос - {name}")
        public void fillDateTimeAnswer(String name) {
            new DropDownListField(name).getSelf().scrollIntoView(true).click();
            $x("//div[@x-placement='bottom-start']//following::button[contains(@class,'text el-button--mini')]")
                    .scrollIntoView(true).click();
        }

        @Step("Заполнить поле выбора даты на вопрос - {name}")
        public QuestionBlock fillDateAnswer(String name, String date) {
            new InputField(name).input(date);
            return this;
        }

        @Step("Заполнить поле выбора множественного ответа на вопрос - {name}")
        public QuestionBlock fillMultiEnumAnswer(String name, String... answers) {
            new DropDownListField(name, DROPDOWN_MULTI).selectWithInput(List.of(answers));
            //new DropDownListField(name,DROPDOWN_MULTI).getSelf().click();
            return this;
        }


        @Step("Проставить чекбокс ответа на вопрос - {name}")
        public QuestionBlock fillBoolAnswer(String name) {
            $x("//*[normalize-space(text()='" + name + "')]//following::span[@class='el-checkbox__input']").scrollIntoView("{block: \"center\"}").click();
            return this;
        }

        @Step("Выбрать значение на цифровой шкале - {name}")
        public QuestionBlock chooseScaleAnswer(String name, String scaleAnswer) {
            $x("//*[normalize-space(text()='" + name + "')]//div[contains(@class,'scale-col')][" + scaleAnswer + "]").scrollIntoView("{block: \"center\"}").click();
            return this;
        }

        @Step("Поставить рейтинг кандидата")
        public QuestionBlock chooseRatingAnswer(String name, String rating) {
            $x("//div[@class='interview-results__top' and ./*[contains(text(), '" + name + "')]]//span[@class='el-rate__item'][" + rating + "]").scrollIntoView(true).click(usingJavaScript());
            return this;
        }

        @Step("Проверить рейтинг кандидата")
        public QuestionBlock checkRatingAnswer(String name, int rating) {
            $$x("//div[@class='interview-results__top' and ./*[contains(text(), '" + name + "')]]//span/i[contains(@class, 'star-on')]").shouldHave(CollectionCondition.size(rating));
            return this;
        }
    }
}
