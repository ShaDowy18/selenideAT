package ru.t1.consulting.talentforce.pages.candidateQuestionnaire;

import com.codeborne.selenide.Condition;
import com.codeborne.selenide.SelenideElement;
import io.qameta.allure.Step;
import lombok.Getter;
import lombok.SneakyThrows;
import ru.t1.consulting.talentforce.pages.ActionConfirmPage;
import ru.t1.consulting.talentforce.pages.BasePage;
import ru.t1.consulting.talentforce.pages.candidates.CandidateViewPage;
import ru.t1.consulting.talentforce.testdata.entitiesManager.CandidateManager.VerificationStage;
import ru.t1.consulting.talentforce.utils.annotation.BackPage;
import ru.t1.consulting.talentforce.utils.annotation.Page;
import ru.t1.consulting.talentforce.utils.annotation.Title;

import java.io.File;
import java.time.Duration;

import static com.codeborne.selenide.Condition.not;
import static com.codeborne.selenide.Condition.text;
import static com.codeborne.selenide.Selenide.*;
import static io.qameta.allure.Allure.step;
import static org.assertj.core.api.Assertions.assertThat;


/**
 * Класс для работы со страницей просмотра Анкеты кандидата
 */

@BackPage
@Title(name = "Карточка анкеты кандидата")
@Page(url = "/index.php?module=LKK_CANDIDATE_QUESTIONNAIRE&action=DetailView&record={0}")
public class CandidateQuestionnaireDetailViewPage extends BasePage {

    final String lastCommentWithText = "//a[@id='subpanel_title_lkk_cq_hrpac_comments']/following::tr[@class='oddListRowS1' and contains(.,'%s')][1]";
    SelenideElement lastComment = $x("//a[@id='subpanel_title_lkk_cq_hrpac_comments']/following::tr[@class='oddListRowS1'][1]");

    @Step("Проверить возможность редактирования ответов анкеты")
    public void checkEditableQuestionnaireAnswers(boolean expectedEditable) {
        $x("//div[@onclick='editor.edit(this)']")
                .shouldBe(expectedEditable ? visible : not(visible));
    }

    @Step("Проверить видимость анкеты")
    public CandidateQuestionnaireDetailViewPage checkQuestionnaireVisible() {
        $x("//div[@data-id='LBL_LKK_CANDIDATE_QUESTIONNAIRE_SUBPANEL_TITLE']").shouldBe(visible);
        return this;
    }

    @Step("Проверить статус")
    public CandidateQuestionnaireDetailViewPage checkStageSecurity(VerificationStage stage) {
        $x("//div[@field='verification_stage']").shouldHave(text(stage.getName()));
        return this;
    }

    @Step("Проверка статус")
    public CandidateQuestionnaireDetailViewPage checkStageHr(VerificationStage stage) {
        $x("//div[@field='status_hr']").shouldHave(text(stage.getName()));
        return this;
    }

    @Step("Проверить значения поля \"{nameField}\"")
    public CandidateQuestionnaireDetailViewPage checkValueFieldQuestionnaire(final String nameField, final String expectedValue, BlockName block) {
        $x(String.format(block.locatorField, nameField)).shouldHave(text(expectedValue));
        return this;
    }

    @Step("Проверить выделение цветом поля \"{nameField}\"")
    public CandidateQuestionnaireDetailViewPage checkFieldHighlighting(final String nameField) {
        String attribute = $x(String.format("//td[@data-question_name='%s']/..", nameField))
                .getAttribute("style");
        assertThat(attribute).contains("background-color: rgb(255, 204, 204)");
        return this;
    }

    @Step("Проверить поля \"E-mail\" для ответственного HR")
    public CandidateQuestionnaireDetailViewPage checkEmailForResponsibleHR(String expectedEmail) {
        $("div[field='responsible_hr_email']")
                .shouldHave(Condition.exactText(expectedEmail));
        return this;
    }

    @Step("Проверить поле \"E-mail\" для проверяющего")
    public CandidateQuestionnaireDetailViewPage checkEmailForInspector(String inspectorName, String expectedEmail) {
        $("div[field='inspector_email']")
                .shouldHave(Condition.exactText(expectedEmail));
        $("div[field='inspector_name']")
                .shouldHave(Condition.exactText(inspectorName));
        return this;
    }

    @Step("Раскрыть сабпанель \"{namePanel}\"")
    public CandidateQuestionnaireDetailViewPage openSubPanel(final String namePanel) {
        SelenideElement panel = $x("//div[contains(@class,'panel-heading') and normalize-space()='" + namePanel + "']/parent::div[contains(@class,'panel-default')]");
        SelenideElement body = panel.$x("./div[contains(@class,'panel-body')]");
        SelenideElement heading = panel.$x("./div[contains(@class,'panel-heading')]");
        if (!body.isDisplayed())
            heading.click();
        return this;
    }

    @Step("Проверить отображение документа")
    public CandidateQuestionnaireDetailViewPage checkDocument(final String nameFile) {
        $x("(//div[@id='list_subpanel_lkk_candidate_questionnaire_documents']//a[contains(.,'" + nameFile + "')])[1]").shouldBe(visible);
        return this;
    }

    @Step("Клик по кнопке \"Править\"")
    public CandidateQuestionnaireEditViewPage clickEdit() {
        $x("//input[@title='Править']").shouldBe(enabled, Duration.ofSeconds(7)).hover().click();
        return page(CandidateQuestionnaireEditViewPage.class);
    }

    @Step("Кликнуть по кнопке \"Создать\" комментарий")
    public CandidateQuestionnaireDetailViewPage clickCreateComment() {
        $x("//a[@id='lkk_cq_hrpac_comments_создать_button']").shouldBe(Condition.enabled).click();
        return this;
    }

    @Step("Кликнуть по кнопке \"Создать\" документ")
    public CandidateQuestionnaireDetailViewPage clickCreateDocument() {
        $x("//input[@id='lkk_candidate_questionnaire_documents_создать_button']").shouldBe(Condition.enabled).click();
        return this;
    }

    @Step("Добавить новый документ")
    public CandidateQuestionnaireDetailViewPage addDocument(String filePath) {
        $x("//input[@id='filename_file']").uploadFile(new File(filePath));
        $x("(//input[@id='Documents_subpanel_save_button'])[1]").click();
        return this;
    }

    @Step("Ввести комментарий")
    public CandidateQuestionnaireDetailViewPage inputComment(String text) {
        $x("//a[@id='subpanel_title_lkk_cq_hrpac_comments']/following::textarea[1]").clear();
        $x("//a[@id='subpanel_title_lkk_cq_hrpac_comments']/following::textarea[1]").sendKeys(text);
        return this;
    }

    /**
     * Открыть форму редактирования для поля
     */
    public CandidateQuestionnaireDetailViewPage clickEditFormForField(BlockName blockName, String fieldName) {
        step("Клик по иконке редактирования поля " + fieldName, () ->
                $x(String.format(blockName.getLocatorField(), fieldName) + "//div[contains(@class,'edit')]")
                        .shouldBe(Condition.enabled).click()
        );
        return this;
    }

    @Step("Внести изменение в поле \"{fieldName}\"")
    public CandidateQuestionnaireDetailViewPage editValueForField(BlockName blockName, String fieldName, String newValue, boolean toSave) {
        String action = toSave ? "Сохранить" : "Отмена";
        SelenideElement fieldInput = $x(String.format(blockName.getLocatorField(), fieldName) + "//input[@class='questionnaire__edit-input']");
        step("Ввести новое значение", () -> {
            if (newValue != null)
                executeJavaScript("arguments[0].value='" + newValue + "'", fieldInput);
        });
        step(toSave ? "Сохранить" : "Отменить" + "внесенные изменения", () ->
                $x(String.format(blockName.getLocatorField(), fieldName) + "//button[text()='" + action + "']")
                        .shouldBe(Condition.enabled).click());
        return this;
    }

    @Step("Проставить чек-бокс \"Только для СБ\"")
    public CandidateQuestionnaireDetailViewPage checkboxOnlyForSB() {
        $x("//input[@id='to_security_service']").shouldBe(Condition.enabled).click();
        return this;
    }

    @Step("Кликнуть по кнопке \"Сохранить\" для комментария")
    public CandidateQuestionnaireDetailViewPage clickSaveComment() {
        $x("//a[@id='subpanel_title_lkk_cq_hrpac_comments']/following::input[@title='Сохранить'][1]")
                .shouldBe(enabled)
                .hover()
                .doubleClick();
        return this;
    }

    @Step("Кликнуть по кнопке \"Править\" для последнего комментария")
    public CandidateQuestionnaireEditViewPage clickEditLastComment() {
        lastComment.$x(".//a[text()='Править']").shouldBe(enabled).click();
        return new CandidateQuestionnaireEditViewPage();
    }

    @Step("Проверить, что список комментариев пуст")
    public CandidateQuestionnaireDetailViewPage checkListCommentsIsEmpty() {
        $x("//a[contains(.,'Комментарии')]/following::table[1]//td[contains(.,'Ничего не обнаружено')]").shouldBe(Condition.visible);
        return this;
    }

    @Step("Проверить отображение последнего комментария")
    public CandidateQuestionnaireDetailViewPage checkLastComment(String textExpected, boolean checkBoxOnlySB) {
        lastComment.$x("./td[2]").shouldNotBe(Condition.empty);
        lastComment.$x("./td[3]").shouldNotBe(Condition.empty);
        lastComment.$x("./td[4]").shouldHave(Condition.exactText(textExpected));
        assertThat(lastComment.$x("./td[5]/input").getDomProperty("checked")).isEqualTo(String.valueOf(checkBoxOnlySB));
        return this;
    }

    @Step("Проверить отображение последнего комментария")
    public CandidateQuestionnaireDetailViewPage checkLastComment(String date, String created, String textComment, boolean checkBoxOnlySB, String fioUser) {
        lastComment.$x("./td[2]").shouldHave(text(date));
        lastComment.$x("./td[3]").shouldHave(Condition.exactText(created));
        lastComment.$x("./td[4]").shouldHave(Condition.exactText(textComment));
        assertThat(lastComment.$x("./td[5]/input").getDomProperty("checked")).isEqualTo(String.valueOf(checkBoxOnlySB));
        lastComment.$x("./td[6]").shouldHave(Condition.exactText(fioUser));
        return this;
    }

    @Step("Проверить комментарий с текстом")
    public CandidateQuestionnaireDetailViewPage checkCommentWithText(String textComment, String created, String fioUser, boolean checkBoxOnlySB) {
        String commentXpath = String.format(lastCommentWithText, textComment);
        $x(commentXpath + "/td[3]").shouldHave(Condition.exactText(created));
        $x(commentXpath + "/td[4]").shouldHave(Condition.exactText(textComment));
        assertThat($x(commentXpath + "/td[5]/input").getDomProperty("checked")).isEqualTo(String.valueOf(checkBoxOnlySB));
        $x(commentXpath + "/td[6]").shouldHave(Condition.exactText(fioUser));
        return this;
    }


    @Step("Кликнуть по кнопке \"Назначить на меня \"")
    public CandidateQuestionnaireDetailViewPage assignedToMe(boolean confirm) {
        $x("//input[@id='assign_me_button']").shouldBe(enabled).click();
        new ActionConfirmPage().actionChromeAlert(confirm);
        return this;
    }

    @Step("Открыть журнал изменений")
    public CandidateQuestionnaireChangeLogPage openChangeLog() {
        $x("//input[@title='Просмотр журнала изменений']").hover().click();
        switchTo().window(1);
        return new CandidateQuestionnaireChangeLogPage();
    }

    @Step("Кликнуть по кнопке \"Сохранить в PDF\"")
    @SneakyThrows
    public File clickSaveToPDF() {
        return $x("//input[@id='save_as_pdf']").download(new DownloadFilter());
    }

    @Step("Кликнуть по кнопке \"Скачать всё\"")
    @SneakyThrows
    public File clickSaveAllDocuments() {
        return $x("//input[@title='Скачать всё']").download(new DownloadFilter());
    }

    @Step("Перейти на страницу кандидата и проверка совпадения ФИО")
    public void clickCandidateFIO(String fio) {
        $x("//div[@field='candidate_name']/a").click();
        page(CandidateViewPage.class).checkCandidateFio(fio);
    }


    @Getter
    public enum BlockName {
        MAIN_INFORMATION("//div[contains(@class,'detail-view-row-item')]/div[normalize-space(text())='%s']/following::div[contains(@class,'detail-view-field')][1]"),
        PERSONAL_DATA("(//p[text()='Личные данные']/following::table[1]//td[@data-question_name='%s'])[1]"),
        EDUCATION("//p[text()='Образование']/following::table[1]//td[@data-question_name='%s']"),
        WORK_EXPERIENCE("//p[text()='Опыт работы']/following::table[1]//td[@data-question_name='%s']"),
        SCIENTIFIC_WORKS("//p[text()='Научные труды']/following::table[1]//td[@data-question_name='%s']"),
        KNOWLEDGE_SOFT_LANGUAGES("//p[text()='Знание программных продуктов, языков']/following::table[1]//td[@data-question_name='%s']"),
        YOURSELF("(//p[text()='Расскажите о себе']/following::table[1]//td[@data-question_name='%s'])[1]"),
        RELATIVES("//p[text()='Семья, место жительства']/following::table[1]//td[@data-question_name='%s']");

        final String locatorField;

        BlockName(String locatorField) {
            this.locatorField = locatorField;
        }
    }
}
