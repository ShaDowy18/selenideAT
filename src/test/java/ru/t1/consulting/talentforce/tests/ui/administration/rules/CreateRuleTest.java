package ru.t1.consulting.talentforce.tests.ui.administration.rules;

import io.qameta.allure.*;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import ru.t1.consulting.talentforce.db.model.UserModel;
import ru.t1.consulting.talentforce.pages.administrationPanel.Rules.RulePage;
import ru.t1.consulting.talentforce.tests.BaseTest;
import ru.t1.consulting.talentforce.utils.annotation.Priority;
import ru.t1.consulting.talentforce.utils.annotation.PriorityLevel;
import ru.t1.consulting.talentforce.utils.annotation.Ui;
import ru.t1.consulting.talentforce.utils.extentions.UiTestExtension;

import static ru.t1.consulting.talentforce.steps.LoginSteps.openPage;

@Ui
@Owner("atsurupa")
@TmsLink("HRCRM-11948")
@Priority(PriorityLevel.LOW)
@Epic("Администрирование")
@Feature("Правила")
@DisplayName("Работа с модулем Правила")
public class CreateRuleTest extends BaseTest {

    private final String ruleName = "АТ правило для ТК 264";
    private UserModel admin;
    private UserModel user;

    @BeforeEach
    public void createTD() {
        admin = userManager.createAdmin();
        user = userManager.createUser(UiTestExtension.idRoleAutoRecruiter);
        openPage(admin, RulePage.class);
    }

    @AfterEach
    public void deleteTD() {
        userManager.deleteUser(admin);
        ruleManager.deleteRule(ruleName);
    }

    @Test
    @AllureId("264")
    @DisplayName("ТК1. Создание правила")
    public void createRule() {
        new RulePage()
                .createRule()
                .checkButton()
                .checkForm()
                .setRuleName(ruleName)
                .addCondition()
                .setCondition(0, "Кандидаты", "Просмотр", "Поле", "Дата создания")
                .addConditionForUser()
                .setConditionForUser(0, "Пользователь", "=", user.getLast_name() + " " + user.getFirst_name())
                .clickSave()
                .checkRuleName(ruleName);
    }
}