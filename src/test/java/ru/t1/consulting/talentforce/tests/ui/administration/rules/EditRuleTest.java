package ru.t1.consulting.talentforce.tests.ui.administration.rules;

import io.qameta.allure.*;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import ru.t1.consulting.talentforce.api.service.administration.Recovery;
import ru.t1.consulting.talentforce.api.service.administration.Rule;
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
public class EditRuleTest extends BaseTest {

    private final String roleName = "role for 25190";
    private final String ruleName = "правило для АТ 25190";
    private UserModel admin;
    private String roleId;
    private UserModel user;
    private String ruleId;

    @BeforeEach
    public void createTD() {
        admin = userManager.createAdmin();
        user = userManager.createUser(UiTestExtension.idRoleAutoRecruiter);
        roleId = userManager.createRole(roleName);
        ruleId = ruleManager.createRule(ruleName, admin.getId());
        ruleManager.addFieldActions(ruleId, admin.getId(), "user", user.getId());
        ruleManager.addRuleCondition("created_by_name", admin.getId(), "HRPAC_CANDIDATES", "detail", ruleId);
        new Recovery(admin).clearRedisCache();
        openPage(admin, RulePage.class);
    }

    @AfterEach
    public void deleteTD() {
        userManager.deleteRole(roleId);
        new Rule(admin).deleteRule(ruleId);
        userManager.deleteUser(admin);
        userManager.deleteUser(user);
    }

    @Test
    @AllureId("25190")
    @DisplayName("ТК2. Редактирование правила")
    public void editRule() {
        String newRuleName = "измененное правило для АТ 25190";
        new RulePage()
                .editRule(ruleName)
                .setRuleName(newRuleName)
                .setCondition(0, "Вакансии", "Форма редактирования", "Поле", "Создано")
                .setConditionForUser(0, "Роль", "=", roleName)
                .clickSave()
                .checkRuleName(newRuleName)
                .checkCondition(0, "Вакансии", "Форма редактирования", "Поле", "Создано")
                .checkConditionForUser(0, "Роль", "=", roleName);
    }
}
