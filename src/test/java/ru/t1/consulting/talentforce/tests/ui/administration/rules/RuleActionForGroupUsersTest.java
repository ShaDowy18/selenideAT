package ru.t1.consulting.talentforce.tests.ui.administration.rules;

import io.qameta.allure.*;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import ru.t1.consulting.talentforce.api.service.administration.Recovery;
import ru.t1.consulting.talentforce.db.model.CandidateModel;
import ru.t1.consulting.talentforce.db.model.UserModel;
import ru.t1.consulting.talentforce.db.model.VacancyModel;
import ru.t1.consulting.talentforce.pages.candidates.CandidateViewPage;
import ru.t1.consulting.talentforce.pages.vacancies.VacancyViewPage;
import ru.t1.consulting.talentforce.tests.BaseTest;
import ru.t1.consulting.talentforce.utils.annotation.Priority;
import ru.t1.consulting.talentforce.utils.annotation.PriorityLevel;
import ru.t1.consulting.talentforce.utils.annotation.Ui;
import ru.t1.consulting.talentforce.utils.extentions.UiTestExtension;

import java.util.List;

import static com.codeborne.selenide.Selenide.page;
import static io.qameta.allure.Allure.step;
import static ru.t1.consulting.talentforce.steps.LoginSteps.openPage;

@Ui
@Owner("atsurupa")
@TmsLink("HRCRM-11948")
@Priority(PriorityLevel.LOW)
@Epic("Администрирование")
@Feature("Правила")
@DisplayName("Работа с модулем Правила")
public class RuleActionForGroupUsersTest extends BaseTest {

    private CandidateModel candidate;
    private VacancyModel vacancy;
    private UserModel admin;
    private UserModel user;
    private String ruleId;

    @BeforeEach
    public void createTD() {
        admin = userManager.createAdmin();
        user = userManager.createUser(UiTestExtension.idRoleAutoRecruiter);
        userManager.addUserToUserGroup(user.getId());
        ruleId = ruleManager.createRule("правило для АТ 25485", admin.getId());
        ruleManager.addFieldActions(ruleId, admin.getId(), "user", user.getId());
        for (String subpanel : List.of("vacancies", "resumes_list", "events", "checklist", "comments", "communications", "documents",
                "candidate_questionnaire", "calls", "audit", "duplicates", "found_duplicates")) {
            ruleManager.addRuleCondition(subpanel, admin.getId(), "HRPAC_CANDIDATES", "detail",
                    "subpanel", ruleId);
        }
        for (String subpanel : List.of("candidates", "responds", "description", "audit", "documents", "comments",
                "publicator")) {
            ruleManager.addRuleCondition(subpanel, admin.getId(), "HRPAC_VACANCY", "detail",
                    "subpanel", ruleId);
        }
        new Recovery(admin).clearRedisCache();
        candidate = candidateManager.createCandidate();
        vacancy = vacancyManager.createVacancy(user);
        openPage(user, CandidateViewPage.class, candidate.getId());
    }

    @AfterEach
    public void deleteTD() {
        candidateManager.deleteCandidate(candidate);
        vacancyManager.deleteVacancy(vacancy);
        ruleManager.deleteRule("правило для АТ 25485");
        userManager.deleteUser(admin);
        userManager.deleteUser(user);
    }

    @Test
    @AllureId("25485")
    @DisplayName("ТК4. Проверка скрытия информации в вакансии и кандидате для группы пользователей")
    public void checkHideInfoForUser() {
        page(CandidateViewPage.class)
                .checkCandidateFio(candidate.getName())
                .checkSubPanelTabsDisplayed();
        step("Вернуть отображение вкладки \"Резюме\"", () -> {
            ruleManager.deleteRuleCondition(ruleId, "resumes_list");
            new Recovery(admin).clearRedisCache();
            new Recovery(admin).quickRecovery();
            refreshPage();
        });
        page(CandidateViewPage.class)
                .checkSubPanelTabs("Резюме", true);
        openPage(VacancyViewPage.class, vacancy.getId())
                .checkNameVacancy(vacancy.getName())
                .checkSubPanelTabsDisplayed();
        step("Вернуть отображение вкладки \"Описание\"", () -> {
            ruleManager.deleteRuleCondition(ruleId, "description");
            new Recovery(admin).clearRedisCache();
            refreshPage();
        });
        page(VacancyViewPage.class)
                .checkTabs(List.of("Описание"));

    }
}
