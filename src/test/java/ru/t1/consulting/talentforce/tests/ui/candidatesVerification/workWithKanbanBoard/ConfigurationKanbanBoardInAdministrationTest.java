package ru.t1.consulting.talentforce.tests.ui.candidatesVerification.workWithKanbanBoard;


import io.qameta.allure.*;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import ru.t1.consulting.talentforce.db.model.UserModel;
import ru.t1.consulting.talentforce.pages.administrationPanel.Administration.SettingUpKanbanBoardsPage;
import ru.t1.consulting.talentforce.pages.candidatesVerification.BoardVerificationStagesSettingsPage;
import ru.t1.consulting.talentforce.testdata.entitiesManager.UserManager;
import ru.t1.consulting.talentforce.tests.BaseTest;
import ru.t1.consulting.talentforce.utils.annotation.Priority;
import ru.t1.consulting.talentforce.utils.annotation.PriorityLevel;
import ru.t1.consulting.talentforce.utils.annotation.Ui;

import java.util.List;

import static ru.t1.consulting.talentforce.pages.candidatesVerification.BoardVerificationStagesPage.BoardsPages.HR;
import static ru.t1.consulting.talentforce.pages.candidatesVerification.BoardVerificationStagesPage.BoardsPages.SECURITY;
import static ru.t1.consulting.talentforce.steps.LoginSteps.openPage;


@Ui
@Owner("slavrentev")
@TmsLink("HRCRM-9359")
@Priority(PriorityLevel.MEDIUM)
@Epic("Проверка кандидатов")
@Feature("Работа с канбан-досками")
@DisplayName("Настройка отображения канбан-досок в администрировании")
public class ConfigurationKanbanBoardInAdministrationTest extends BaseTest {

    private final List<String> securityServiceStages = List.of("Ожидаем заполнения анкеты", "Ожидает проверки",
            "На уточнении", "На проверке", "Полиграф", "Предварительно согласован", "На финальной проверке", "Согласовано", "Отказ", "Отменено");
    private final List<String> hrStages = List.of("Ожидаем заполнения анкеты", "Анкета отправлена", "Анкета проверена");
    private UserModel user;

    @BeforeEach
    @Step("Подготовка тестовых данных")
    public void setUp() {
        user = userManager.createUser(UserManager.Roles.SECURITY_EMPLOYEE);
    }

    @AfterEach
    @Step("Удаление тестовых данных")
    public void cleanUp() {
        userManager.deleteUser(user);
    }

    @Test
    @AllureId("861")
    @DisplayName("ТК. Настройка отображения канбан-досок")
    public void configurationKanbanBoard() {
        openPage(user, SettingUpKanbanBoardsPage.class)
                .selectBoardTypeValue("Анкета СБ", "Этап проверки СБ")
                .selectBoardTypeValue("Анкета Кадры", "Статус кадры");
        openPage(BoardVerificationStagesSettingsPage.class, SECURITY.getValue())
                .settingUpSecurity()
                .checkListOfStages(securityServiceStages);
        openPage(BoardVerificationStagesSettingsPage.class, HR.getValue())
                .settingUpHR()
                .checkListOfStages(hrStages);

    }


}