package ru.t1.consulting.talentforce.tests.ui.candidatesVerification.workWithKanbanBoard;

import io.qameta.allure.*;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import ru.t1.consulting.talentforce.db.model.UserModel;
import ru.t1.consulting.talentforce.pages.candidatesVerification.BoardVerificationStagesPage;
import ru.t1.consulting.talentforce.pages.candidatesVerification.BoardVerificationStagesSettingsPage;
import ru.t1.consulting.talentforce.testdata.entitiesManager.CandidateManager.VerificationStage;
import ru.t1.consulting.talentforce.testdata.entitiesManager.UserManager;
import ru.t1.consulting.talentforce.tests.BaseTest;
import ru.t1.consulting.talentforce.utils.annotation.Priority;
import ru.t1.consulting.talentforce.utils.annotation.PriorityLevel;
import ru.t1.consulting.talentforce.utils.annotation.Ui;

import static ru.t1.consulting.talentforce.pages.candidatesVerification.BoardVerificationStagesPage.BoardsPages.HR;
import static ru.t1.consulting.talentforce.pages.candidatesVerification.BoardVerificationStagesPage.BoardsPages.SECURITY;
import static ru.t1.consulting.talentforce.steps.LoginSteps.openPage;


@Ui
@Owner("slavrentev")
@TmsLink("HRCRM-5228")
@Priority(PriorityLevel.MEDIUM)
@Epic("Проверка кандидатов")
@Feature("Работа с канбан-досками")
@DisplayName("Настройка отображения столбцов на канбан-доске")
public class SettingDisplayColumnTest extends BaseTest {

    private UserModel user;


    @BeforeEach
    @Step("Подготовка тестовых данных")
    public void setUp() {
        user = userManager.createUser(UserManager.Roles.SECURITY_EMPLOYEE);
        userManager.makeUserAnAdmin(user);
    }

    @AfterEach
    @Step("Удаление тестовых данных")
    public void cleanUp() {
        userManager.deleteUser(user);
    }


    @Test
    @AllureId("270")
    @DisplayName("ТК1. Настройка для канбан-доски СБ")
    public void setupForKanbanBoardSecurity() {
        openPage(user, BoardVerificationStagesSettingsPage.class, SECURITY.getValue())
                .checkSettingsBlocks()
                .columnSetting(VerificationStage.ON_VERIFYING, false, true)
                .columnSetting(VerificationStage.PENDING_VERIFICATION, true, false)
                .clickSave();
        openPage(BoardVerificationStagesPage.class, SECURITY.getValue())
                .checkColumnDisplay(VerificationStage.ON_VERIFYING, false)
                .checkQuestionnairesDisplay(VerificationStage.PENDING_VERIFICATION, false);
    }

    @Test
    @AllureId("1230")
    @DisplayName("ТК2. Настройка для канбан-доски HR")
    public void setupForKanbanBoardHR() {
        openPage(user, BoardVerificationStagesSettingsPage.class, HR.getValue())
                .checkSettingsBlocks()
                .columnSetting(VerificationStage.FILLING_IN, false, true)
                .columnSetting(VerificationStage.QUESTIONNAIRE_VERIFIED, true, false)
                .clickSave();
        openPage(BoardVerificationStagesPage.class, SECURITY.getValue())
                .checkColumnDisplay(VerificationStage.FILLING_IN, false)
                .checkQuestionnairesDisplay(VerificationStage.QUESTIONNAIRE_VERIFIED, false);
    }
}
