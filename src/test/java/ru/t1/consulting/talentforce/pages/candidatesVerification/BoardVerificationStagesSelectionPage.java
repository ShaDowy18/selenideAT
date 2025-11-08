package ru.t1.consulting.talentforce.pages.candidatesVerification;

import io.qameta.allure.Step;
import ru.t1.consulting.talentforce.pages.BasePage;
import ru.t1.consulting.talentforce.utils.annotation.BackPage;
import ru.t1.consulting.talentforce.utils.annotation.Page;
import ru.t1.consulting.talentforce.utils.annotation.Title;

import static com.codeborne.selenide.Condition.not;
import static com.codeborne.selenide.Selenide.$x;

/**
 * Класс для работы со страницей перехода на канбан доску "Проверка кандидатов"
 */

@BackPage
@Title(name = "Проверка кандидатов")
@Page(url = "/index.php?module=BOARD_VERIFICATION_STAGES&action=selectBoard")
public class BoardVerificationStagesSelectionPage extends BasePage {

    @Step("Перейти к канбан-доске \"{boardName}\"")
    public BoardVerificationStagesPage goToKanbanBoard(String boardName) {
        $x("//ul[@class='nav nav-tabs']//a[text() = '" + boardName + "']").click();
        return new BoardVerificationStagesPage();
    }

    @Step("Проверить видимость разделов")
    public BoardVerificationStagesSelectionPage checkTab(String tabName, boolean expectedVisible) {
        $x("//a[.='" + tabName + "']").shouldBe(expectedVisible ? visible : not(visible));
        return this;
    }

    @Step("Проверить ошибку прав доступа")
    public void checkErrorAccess(boolean expectedVisible) {
        $x("//p[@class='error' and text()='Нет ни одной доступной доски." +
                "  Свяжитесь с вашим системным администратором для получения соответствующих прав.']")
                .shouldBe(expectedVisible ? visible : not(visible));
    }
}
