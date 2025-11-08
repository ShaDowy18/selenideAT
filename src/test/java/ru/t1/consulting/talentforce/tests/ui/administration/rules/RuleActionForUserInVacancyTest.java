package ru.t1.consulting.talentforce.tests.ui.administration.rules;

import io.qameta.allure.*;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import ru.t1.consulting.talentforce.api.service.administration.Recovery;
import ru.t1.consulting.talentforce.api.service.administration.Rule;
import ru.t1.consulting.talentforce.db.model.UserModel;
import ru.t1.consulting.talentforce.db.model.VacancyModel;
import ru.t1.consulting.talentforce.pages.elements.tabs.vacancy.DescriptionTab;
import ru.t1.consulting.talentforce.pages.vacancies.VacancyEditPage;
import ru.t1.consulting.talentforce.pages.vacancies.VacancyViewPage;
import ru.t1.consulting.talentforce.tests.BaseTest;
import ru.t1.consulting.talentforce.utils.annotation.Priority;
import ru.t1.consulting.talentforce.utils.annotation.PriorityLevel;
import ru.t1.consulting.talentforce.utils.annotation.Ui;
import ru.t1.consulting.talentforce.utils.extentions.UiTestExtension;

import static com.codeborne.selenide.Selenide.page;
import static io.qameta.allure.Allure.step;
import static ru.t1.consulting.talentforce.pages.BasePage.convertSalary;
import static ru.t1.consulting.talentforce.pages.elements.tabs.vacancy.DescriptionTab.DescriptionFields.*;
import static ru.t1.consulting.talentforce.steps.LoginSteps.openPage;

@Ui
@Owner("atsurupa")
@TmsLink("HRCRM-11948")
@Priority(PriorityLevel.LOW)
@Epic("Администрирование")
@Feature("Правила")
@DisplayName("Работа с модулем Правила")
public class RuleActionForUserInVacancyTest extends BaseTest {

    private VacancyModel vacancy;
    private UserModel admin;
    private UserModel user;
    private String ruleId;

    @BeforeEach
    public void createTD() {
        admin = userManager.createAdmin();
        user = userManager.createUser(UiTestExtension.idRoleAutoRecruiter);
        ruleId = ruleManager.createRule("правило для АТ 25486", admin.getId());
        ruleManager.addFieldActions(ruleId, admin.getId(), "field", "additional_assigned_ids");
        ruleManager.addRuleCondition("salary_max", admin.getId(), "HRPAC_VACANCY", "detail", ruleId);
        ruleManager.addRuleCondition("salary_max", admin.getId(), "HRPAC_VACANCY", "edit", ruleId);
        ruleManager.addRuleCondition("currency_id", admin.getId(), "HRPAC_VACANCY", "detail", ruleId);
        ruleManager.addRuleCondition("currency_id", admin.getId(), "HRPAC_VACANCY", "edit", ruleId);
        ruleManager.addRuleCondition("frequency", admin.getId(), "HRPAC_VACANCY", "detail", ruleId);
        ruleManager.addRuleCondition("frequency", admin.getId(), "HRPAC_VACANCY", "edit", ruleId);

        new Recovery(admin).clearRedisCache();
        vacancy = vacancyManager.createVacancy(admin);
        vacancyManager.addAdditionalRecruiters(vacancy.getId(), user.getId());
        openPage(user, VacancyViewPage.class, vacancy.getId());
    }

    @AfterEach
    public void deleteTD() {
        vacancyManager.deleteVacancy(vacancy);
        new Rule(admin).deleteRule(ruleId);
        userManager.deleteUser(admin);
        userManager.deleteUser(user);
    }

    @Test
    @AllureId("25486")
    @DisplayName("ТК5. Проверка скрытия информации в вакансии для участника вакансии")
    public void checkHideInfoInVacancy() {
        step("Проверить скрытие полей в карточке вакансии", () ->
                page(VacancyViewPage.class)
                        .goToTab(DescriptionTab.class)
                        .checkValueVisible(NAME, true)
                        .checkValueVisible(SALARY, true)
                        .checkValue(SALARY, "От " + convertSalary(vacancy.getSalary_min()))
                        .checkValueVisible(BONUS_VALUE, false));
        step("Проверить скрытие полей в форме редактирования вакансии", () ->
                page(VacancyViewPage.class)
                        .clickButton(VacancyViewPage.VacancyButton.EDIT_BUTTON, VacancyEditPage.class)
                        .checkFieldVisible(VacancyEditPage.VacancyFormField.SALARY_MIN, true)
                        .checkFieldVisible(VacancyEditPage.VacancyFormField.SALARY_MAX, false)
                        .checkFieldVisible(VacancyEditPage.VacancyFormField.CURRENCY, false)
                        .checkFieldVisible(VacancyEditPage.VacancyFormField.BONUS_VALUE, false));

    }
}
