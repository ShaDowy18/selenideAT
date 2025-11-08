package ru.t1.consulting.talentforce.pages.candidatesVerification;


import com.codeborne.selenide.SelenideElement;
import io.qameta.allure.Step;
import ru.t1.consulting.talentforce.pages.administrationPanel.PanelAdministrationPage;
import ru.t1.consulting.talentforce.testdata.entitiesManager.CandidateManager.VerificationStage;
import ru.t1.consulting.talentforce.utils.annotation.BackPage;
import ru.t1.consulting.talentforce.utils.annotation.Page;
import ru.t1.consulting.talentforce.utils.annotation.Title;

import static com.codeborne.selenide.Selenide.*;

/**
 * Класс для работы со страницей настройки отображения колонок на канбан досоках
 */

@BackPage
@Title(name = "Проверка кандидатов")
@Page(url = "index.php?module=BOARD_VERIFICATION_STAGES&action=boardSettings&type_item={0}")
public class BoardVerificationStagesSettingsPage extends PanelAdministrationPage {

    @Step("Настроить полное отображение доски HR")
    public BoardVerificationStagesPage settingUpHR() {
        columnSetting(VerificationStage.FILLING_IN, true, true);
        columnSetting(VerificationStage.FILLING_OUT, true, true);
        columnSetting(VerificationStage.QUESTIONNAIRE_VERIFIED, true, true);
        clickSave();
        clickReturnToBoard();
        return page(BoardVerificationStagesPage.class);
    }

    @Step("Настроить полное отображение доски СБ")
    public BoardVerificationStagesPage settingUpSecurity() {
        columnSetting(VerificationStage.FILLING_IN, true, true);
        columnSetting(VerificationStage.PENDING_VERIFICATION, true, true);
        columnSetting(VerificationStage.ON_CLARIFYING, true, true);
        columnSetting(VerificationStage.ON_VERIFYING, true, true);
        columnSetting(VerificationStage.PRE_APPROVED, true, true);
        columnSetting(VerificationStage.FINAL_INSPECTION, true, true);
        columnSetting(VerificationStage.AGREED, true, true);
        columnSetting(VerificationStage.REJECTION, true, true);
        columnSetting(VerificationStage.CANCELLED, true, true);
        clickSave();
        clickReturnToBoard();
        return page(BoardVerificationStagesPage.class);
    }

    @Step("Для столбца \"{nameColumn}\" установить отображение столбцов: {columnDisplay}; отображение анкет: {questionnaireDisplay}")
    public BoardVerificationStagesSettingsPage columnSetting(VerificationStage verificationStage, boolean columnDisplay, boolean questionnaireDisplay) {
        SelenideElement column = $x("//b[.='" + verificationStage.getName() + "']/following::span[.='отображать столбец'][1]/input");
        SelenideElement questionnaire = $x("//b[.='" + verificationStage.getName() + "']/following::span[.='отображать анкеты'][1]/input");
        if (columnDisplay) {
            if (!column.isSelected())
                column.click();
        } else {
            if (column.isSelected())
                column.click();
        }

        if (questionnaireDisplay) {
            if (!questionnaire.isSelected())
                questionnaire.click();
        } else {
            if (questionnaire.isSelected())
                questionnaire.click();
        }
        return this;
    }

    @Step("Проверить отображение всех элементов настройки")
    public BoardVerificationStagesSettingsPage checkSettingsBlocks() {
        $x("//h3[.='Настройка столбцов']/following::ul[@id='sortable']").shouldBe(visible);
        $x("//h3[.='Настройка полей заголовков']/following::ul[@id='sortable-field']").shouldBe(visible);
        $x("//div[contains(.,'Высота столбца')]/following::input[@name='kanbandragHeight']").shouldBe(visible);
        $x("//div[contains(.,'Высота столбца')]/following::input[@name='kanbandragWidth']").shouldBe(visible);
        return this;
    }

    @Step("Сохранить изменения настроек")
    public BoardVerificationStagesSettingsPage clickSave() {
        $x("//button[.='Сохранить']").scrollIntoView(false).click();
        return this;
    }

    @Step("Клик по кнопке \"Выбор досок\"")
    public BoardVerificationStagesSelectionPage clickSelectBoard() {
        $(".buttontoggle").click();
        $x("//a[normalize-space()='Выбор досок']").click();
        return page(BoardVerificationStagesSelectionPage.class);
    }

    @Step("Клик по кнопке \"Выбор досок\"")
    public BoardVerificationStagesPage openSideMenu() {
        $(".buttontoggle").click();
        return page(BoardVerificationStagesPage.class);
    }

    @Step("Клик по кнопке \"Вернуться на доску\"")
    public BoardVerificationStagesPage clickReturnToBoard() {
        $x("//a[normalize-space()='Вернуться на доску' and @style]").click();
        return page(BoardVerificationStagesPage.class);
    }
}
