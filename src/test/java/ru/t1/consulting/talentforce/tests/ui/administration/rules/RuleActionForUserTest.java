package ru.t1.consulting.talentforce.tests.ui.administration.rules;

import io.qameta.allure.*;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import ru.t1.consulting.talentforce.api.service.administration.Recovery;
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
import ru.t1.consulting.talentforce.utils.extentions.UiTestExtension;

import static com.codeborne.selenide.Selenide.page;
import static io.qameta.allure.Allure.step;
import static ru.t1.consulting.talentforce.pages.elements.tabs.vacancy.DescriptionTab.DescriptionFields.KEY_SKILLS;
import static ru.t1.consulting.talentforce.steps.LoginSteps.openPage;

@Ui
@Owner("atsurupa")
@TmsLink("HRCRM-11948")
@Priority(PriorityLevel.LOW)
@Epic("Администрирование")
@Feature("Правила")
@DisplayName("Работа с модулем Правила")
public class RuleActionForUserTest extends BaseTest {

    private CandidateModel candidate;
    private VacancyModel vacancy;
    private UserModel admin;
    private UserModel user;
    private String ruleId;

    @BeforeEach
    public void createTD() {
        admin = userManager.createAdmin();
        user = userManager.createUser(UiTestExtension.idRoleAutoRecruiter);
        ruleId = ruleManager.createRule("правило для АТ 25487", admin.getId());
        ruleManager.addFieldActions(ruleId, admin.getId(), "user", user.getId());
        ruleManager.addRuleCondition("last_name", admin.getId(), "HRPAC_CANDIDATES", "detail", ruleId);
        ruleManager.addRuleCondition("last_name", admin.getId(), "HRPAC_CANDIDATES", "edit", ruleId);
        ruleManager.addRuleCondition("communications", admin.getId(), "HRPAC_CANDIDATES", "detail", "subpanel", ruleId);
        ruleManager.addRuleCondition("stack_skills_ids", admin.getId(), "HRPAC_VACANCY", "detail", ruleId);
        ruleManager.addRuleCondition("stack_skills_ids", admin.getId(), "HRPAC_VACANCY", "edit", ruleId);
        ruleManager.addRuleCondition("candidates", admin.getId(), "HRPAC_VACANCY", "detail", "subpanel", ruleId);
        new Recovery(admin).clearRedisCache();
        candidate = candidateManager.createCandidate();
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
    @AllureId("25487")
    @DisplayName("ТК6. Проверка скрытия информации в вакансии и кандидате для пользователя")
    public void checkHideInfoInVacancyAndCandidate() {
        step("Проверить скрытие полей в карточке кандидата", () ->
                page(CandidateViewPage.class)
                        .checkCandidateFio(candidate.getLast_name().charAt(0) + "." + candidate.getFirst_name() + " " +
                                candidate.getMiddle_name())
                        .checkSubPanelTabs("Коммуникации", false));
        step("Проверить скрытие полей в форме редактирования кандидата", () ->
                page(CandidateViewPage.class)
                        .goToEditCandidate()
                        .checkField("Фамилия", false));
        step("Проверить скрытие полей в карточке вакансии", () ->
                openPage(VacancyViewPage.class, vacancy.getId())
                        .checkTabVisible("Кандидаты", false)
                        .goToTab(DescriptionTab.class)
                        .checkValueVisible(KEY_SKILLS, false));
        step("Проверить скрытие полей в форме редактирования вакансии", () ->
                page(VacancyViewPage.class)
                        .clickButton(VacancyViewPage.VacancyButton.EDIT_BUTTON, VacancyEditPage.class)
                        .checkFieldVisible(VacancyEditPage.VacancyFormField.SKILL, false));
    }
}
