package ru.t1.consulting.talentforce.tests.ui.administration.rules;

import io.qameta.allure.*;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import ru.t1.consulting.talentforce.api.service.administration.Recovery;
import ru.t1.consulting.talentforce.api.service.administration.Rule;
import ru.t1.consulting.talentforce.db.model.CandidateModel;
import ru.t1.consulting.talentforce.db.model.CandidateResumeModel;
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
import ru.t1.consulting.talentforce.utils.extentions.UiTestExtension;

import static com.codeborne.selenide.Selenide.page;
import static io.qameta.allure.Allure.step;
import static ru.t1.consulting.talentforce.pages.elements.tabs.vacancy.DescriptionTab.DescriptionFields.BONUS_VALUE;
import static ru.t1.consulting.talentforce.pages.elements.tabs.vacancy.DescriptionTab.DescriptionFields.SALARY;
import static ru.t1.consulting.talentforce.steps.LoginSteps.openPage;

@Ui
@Owner("atsurupa")
@TmsLink("HRCRM-11948")
@Priority(PriorityLevel.LOW)
@Epic("Администрирование")
@Feature("Правила")
@DisplayName("Работа с модулем Правила")
public class NegativeRuleCheckTest extends BaseTest {

    private CandidateModel candidate;
    private CandidateResumeModel resume;
    private VacancyModel vacancy;
    private UserModel admin;
    private UserModel user;
    private String ruleId;

    @BeforeEach
    public void createTD() {
        admin = userManager.createAdmin();
        user = userManager.createUser(UiTestExtension.idRoleAutoRecruiter);
        ruleId = ruleManager.createRule("правило для АТ 25490", admin.getId());
        ruleManager.addFieldActions(ruleId, admin.getId(), "user", user.getId());
        ruleManager.addRuleCondition("communications", admin.getId(), "HRPAC_CANDIDATES", "detail", ruleId);
        ruleManager.addRuleCondition("communications", admin.getId(), "HRPAC_CANDIDATES", "edit", ruleId);
        ruleManager.addRuleCondition("salary", admin.getId(), "HRPAC_CANDIDATES", "detail", ruleId);
        ruleManager.addRuleCondition("salary", admin.getId(), "HRPAC_CANDIDATES", "edit", ruleId);
        ruleManager.addRuleCondition("resume_url", admin.getId(), "HRPAC_CANDIDATES", "edit", ruleId);
        ruleManager.addRuleCondition("resume_url", admin.getId(), "HRPAC_CANDIDATES", "edit", ruleId);
        ruleManager.addRuleCondition("salary_min", admin.getId(), "HRPAC_VACANCY", "detail", ruleId);
        ruleManager.addRuleCondition("salary_min", admin.getId(), "HRPAC_VACANCY", "edit", ruleId);
        ruleManager.addRuleCondition("salary_max", admin.getId(), "HRPAC_VACANCY", "detail", ruleId);
        ruleManager.addRuleCondition("salary_max", admin.getId(), "HRPAC_VACANCY", "edit", ruleId);
        ruleManager.addRuleCondition("currency_id", admin.getId(), "HRPAC_VACANCY", "detail", ruleId);
        ruleManager.addRuleCondition("currency_id", admin.getId(), "HRPAC_VACANCY", "edit", ruleId);
        ruleManager.addRuleCondition("frequency", admin.getId(), "HRPAC_VACANCY", "detail", ruleId);
        ruleManager.addRuleCondition("frequency", admin.getId(), "HRPAC_VACANCY", "edit", ruleId);
        ruleManager.deactivateRule(ruleId);
        new Recovery(admin).clearRedisCache();
        candidate = candidateManager.createCandidate();
        resume = sql.getSQLCandidates().getCandidateResume(candidate.getId());
        vacancy = vacancyManager.createVacancy(user);
        openPage(user, CandidateViewPage.class, candidate.getId());
    }

    @AfterEach
    public void deleteTD() {
        candidateManager.deleteCandidate(candidate);
        vacancyManager.deleteVacancy(vacancy);
        new Rule(admin).deleteRule(ruleId);
        userManager.deleteUser(admin);
        userManager.deleteUser(user);
    }

    @Test
    @AllureId("25490")
    @DisplayName("ТК11. Негативные проверки. Проверка отображения скрытых полей и сабпанелей при неактивном правиле")
    public void ruleActionForUser() {
        step("Проверить отображение полей в карточке кандидата", () ->
                page(CandidateViewPage.class)
                        .checkContacts(candidate.getId())
                        .goToTab(CandidateViewPage.Tabs.RESUME)
                        .getResumeTab()
                        .checkDesiredSalary(candidate)
                        .checkSourceResumeLink(resume.getResume_url().toLowerCase()));
        step("Проверить отображение полей в форме редактирования кандидата", () ->
                page(CandidateViewPage.class)
                        .goToEditCandidate()
                        .checkCommunicationsVisibility(true)
                        .checkField("Желаемая зарплата", true)
                        .checkField("Ссылка на резюме", true)
                        .clickSave(true));
        step("Проверить отображение полей в карточке вакансии", () ->
                openPage(VacancyViewPage.class, vacancy.getId())
                        .goToTab(DescriptionTab.class)
                        .checkValueVisible(SALARY, true)
                        .checkValueVisible(BONUS_VALUE, true));
        step("Проверить отображение полей в форме редактирования вакансии", () ->
                page(VacancyViewPage.class)
                        .clickButton(VacancyViewPage.VacancyButton.EDIT_BUTTON, VacancyEditPage.class)
                        .checkFieldVisible(VacancyEditPage.VacancyFormField.SALARY_MIN, true)
                        .checkFieldVisible(VacancyEditPage.VacancyFormField.SALARY_MAX, true)
                        .checkFieldVisible(VacancyEditPage.VacancyFormField.CURRENCY, true)
                        .checkFieldVisible(VacancyEditPage.VacancyFormField.BONUS_VALUE, true));
    }
}
