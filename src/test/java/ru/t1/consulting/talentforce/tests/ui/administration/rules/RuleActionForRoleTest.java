package ru.t1.consulting.talentforce.tests.ui.administration.rules;

import io.qameta.allure.*;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import ru.t1.consulting.talentforce.api.service.administration.Recovery;
import ru.t1.consulting.talentforce.api.service.administration.Role;
import ru.t1.consulting.talentforce.api.service.administration.Rule;
import ru.t1.consulting.talentforce.db.model.CandidateModel;
import ru.t1.consulting.talentforce.db.model.UserModel;
import ru.t1.consulting.talentforce.db.model.VacancyModel;
import ru.t1.consulting.talentforce.pages.candidates.CandidateViewPage;
import ru.t1.consulting.talentforce.pages.elements.tabs.vacancy.DescriptionTab;
import ru.t1.consulting.talentforce.pages.vacancies.VacancyEditPage;
import ru.t1.consulting.talentforce.pages.vacancies.VacancyViewPage;
import ru.t1.consulting.talentforce.tests.BaseTest;
import ru.t1.consulting.talentforce.utils.annotation.Priority;
import ru.t1.consulting.talentforce.utils.annotation.PriorityLevel;
import ru.t1.consulting.talentforce.utils.annotation.Ui;

import static com.codeborne.selenide.Selenide.page;
import static io.qameta.allure.Allure.step;
import static ru.t1.consulting.talentforce.pages.elements.tabs.vacancy.DescriptionTab.DescriptionFields.*;
import static ru.t1.consulting.talentforce.steps.LoginSteps.openPage;

@Ui
@Owner("atsurupa")
@TmsLink("HRCRM-11948")
@Priority(PriorityLevel.LOW)
@Epic("Администрирование")
@Feature("Правила")
@DisplayName("Работа с модулем Правила")
public class RuleActionForRoleTest extends BaseTest {

    private CandidateModel candidate;
    private VacancyModel vacancy;
    private UserModel admin;
    private UserModel user;
    private String ruleId;
    private String roleId;

    @BeforeEach
    public void createTD() {
        admin = userManager.createAdmin();
        roleId = userManager.createRole("role for 25484");
        new Role(admin).editRole(roleId);
        user = userManager.createUser(roleId);
        ruleId = ruleManager.createRule("правило для АТ 25484", admin.getId());
        ruleManager.addFieldActions(ruleId, admin.getId(), "role", roleId);
        ruleManager.addRuleCondition("communications", admin.getId(), "HRPAC_CANDIDATES", "detail", ruleId);
        ruleManager.addRuleCondition("communications", admin.getId(), "HRPAC_CANDIDATES", "edit", ruleId);
        ruleManager.addRuleCondition("salary", admin.getId(), "HRPAC_CANDIDATES", "detail", ruleId);
        ruleManager.addRuleCondition("salary", admin.getId(), "HRPAC_CANDIDATES", "edit", ruleId);
        ruleManager.addRuleCondition("resume_url", admin.getId(), "HRPAC_CANDIDATES", "edit", ruleId);
        ruleManager.addRuleCondition("resume_url", admin.getId(), "HRPAC_CANDIDATES", "edit", ruleId);
        //todo поправить условия для скрытия резюме после реализации HRCRM-12571
        ruleManager.addRuleCondition("salary_min", admin.getId(), "HRPAC_VACANCY", "detail", ruleId);
        ruleManager.addRuleCondition("salary_min", admin.getId(), "HRPAC_VACANCY", "edit", ruleId);
        ruleManager.addRuleCondition("salary_max", admin.getId(), "HRPAC_VACANCY", "detail", ruleId);
        ruleManager.addRuleCondition("salary_max", admin.getId(), "HRPAC_VACANCY", "edit", ruleId);
        ruleManager.addRuleCondition("currency_id", admin.getId(), "HRPAC_VACANCY", "detail", ruleId);
        ruleManager.addRuleCondition("currency_id", admin.getId(), "HRPAC_VACANCY", "edit", ruleId);
        ruleManager.addRuleCondition("frequency", admin.getId(), "HRPAC_VACANCY", "detail", ruleId);
        ruleManager.addRuleCondition("frequency", admin.getId(), "HRPAC_VACANCY", "edit", ruleId);
        new Recovery(admin).clearRedisCache();
        candidate = candidateManager.createCandidate();
        vacancy = vacancyManager.createVacancy(user);
        openPage(user, CandidateViewPage.class, candidate.getId());
    }

    @AfterEach
    public void deleteTD() {
        candidateManager.deleteCandidate(candidate);
        vacancyManager.deleteVacancy(vacancy);
        userManager.deleteRole(roleId);
        new Rule(admin).deleteRule(ruleId);
        userManager.deleteUser(admin);
        userManager.deleteUser(user);
    }

    @Test
    @AllureId("25484")
    @DisplayName("ТК3. Проверка скрытия информации в вакансии и кандидате для роли пользователя")
    public void ruleActionForRole() {
        step("Проверить скрытие полей в карточке кандидата", () ->
                        page(CandidateViewPage.class)
                                .checkNoContact("Телефон", false)
                                .checkNoContact("Почта", false)
                                .checkNoContact("Telegram", false)
                                .checkNoContact("Соц. сети", false)
//                .goToTab(CandidateViewPage.Tabs.RESUME)
//                .getResumeTab()
//                .checkAbsenceOfSalary()
//                .checkAbsenceOfResumeLink()
                //todo раскоментить после реализации HRCRM-12571
        );
        step("Проверить скрытие полей в форме редактирования кандидата", () ->
                page(CandidateViewPage.class)
                        .goToEditCandidate()
                        .checkCommunicationsVisibility(false));
//                        .checkFieldVisible("Желаемая зарплата", false)
//                        .checkFieldVisible("Ссылка на резюме", false);
        step("Проверить скрытие полей в карточке вакансии", () ->
                openPage(VacancyViewPage.class, vacancy.getId())
                        .goToTab(DescriptionTab.class)
                        .checkValueVisible(NAME, true)
                        .checkValueVisible(SALARY, false)
                        .checkValueVisible(BONUS_VALUE, false));
        step("Проверить скрытие полей в форме редактирования вакансии", () ->
                page(VacancyViewPage.class)
                        .clickButton(VacancyViewPage.VacancyButton.EDIT_BUTTON, VacancyEditPage.class)
                        .checkFieldVisible(VacancyEditPage.VacancyFormField.TITLE, true)
                        .checkFieldVisible(VacancyEditPage.VacancyFormField.SALARY_MIN, false)
                        .checkFieldVisible(VacancyEditPage.VacancyFormField.SALARY_MAX, false)
                        .checkFieldVisible(VacancyEditPage.VacancyFormField.CURRENCY, false)
                        .checkFieldVisible(VacancyEditPage.VacancyFormField.BONUS_VALUE, false));

    }

}
