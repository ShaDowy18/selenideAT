package ru.t1.consulting.talentforce.tests.ui.candidatesVerification.workWithKanbanBoard;

import io.qameta.allure.*;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import ru.t1.consulting.talentforce.db.model.UserModel;
import ru.t1.consulting.talentforce.pages.candidatesVerification.BoardVerificationStagesSelectionPage;
import ru.t1.consulting.talentforce.pages.candidatesVerification.BoardVerificationStagesSettingsPage;
import ru.t1.consulting.talentforce.tests.BaseTest;
import ru.t1.consulting.talentforce.utils.annotation.Priority;
import ru.t1.consulting.talentforce.utils.annotation.PriorityLevel;
import ru.t1.consulting.talentforce.utils.annotation.Ui;

import static ru.t1.consulting.talentforce.pages.candidatesVerification.BoardVerificationStagesPage.BoardsPages.HR;
import static ru.t1.consulting.talentforce.pages.candidatesVerification.BoardVerificationStagesPage.BoardsPages.SECURITY;
import static ru.t1.consulting.talentforce.steps.LoginSteps.openPage;

@Ui
@Owner("slavrentev")
@TmsLink("HRCRM-9230")
@Priority(PriorityLevel.MEDIUM)
@Epic("Проверка кандидатов")
@Feature("Работа с канбан-досками")
@DisplayName("Переключение между канбан-досками")
public class SwitchingKanbanBoardsTest extends BaseTest {

    private UserModel user;

    @BeforeEach
    @Step("Подготовка тестовых данных")
    public void setUp() {
        user = userManager.createAdmin();
        openPage(user, BoardVerificationStagesSettingsPage.class, SECURITY.getValue())
                .settingUpSecurity();
        openPage(BoardVerificationStagesSettingsPage.class, HR.getValue())
                .settingUpHR();

    }

    @AfterEach
    @Step("Удаление тестовых данных")
    public void cleanUp() {
        userManager.deleteUser(user);
    }

    @Test
    @AllureId("1228")
    @DisplayName("ТК. Проверка переключения между канбан-досками")
    public void switchingKanbanBoards() {
        openPage(BoardVerificationStagesSelectionPage.class)
                .goToKanbanBoard("Проверка кандидата СБ")
                .checkBoardVisible()
                .checkBoardName("Проверка кандидата СБ");
        openPage(BoardVerificationStagesSelectionPage.class)
                .goToKanbanBoard("Проверка кандидата HR")
                .checkBoardVisible()
                .checkBoardName("Проверка кандидата HR");
    }
}
