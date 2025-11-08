package ru.t1.consulting.talentforce.tests.ui.roleModel;

import com.codeborne.selenide.Selenide;
import io.qameta.allure.AllureId;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Owner;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import ru.t1.consulting.talentforce.api.service.administration.Role;
import ru.t1.consulting.talentforce.db.model.CandidateModel;
import ru.t1.consulting.talentforce.db.model.UserModel;
import ru.t1.consulting.talentforce.db.model.VacancyModel;
import ru.t1.consulting.talentforce.pages.administrationPanel.Administration.RolePages.RoleDetailViewPage;
import ru.t1.consulting.talentforce.pages.candidates.CandidateViewPage;
import ru.t1.consulting.talentforce.pages.vacancies.VacancyViewPage;
import ru.t1.consulting.talentforce.tests.BaseTest;
import ru.t1.consulting.talentforce.utils.annotation.Priority;
import ru.t1.consulting.talentforce.utils.annotation.PriorityLevel;
import ru.t1.consulting.talentforce.utils.annotation.Ui;

import static ru.t1.consulting.talentforce.pages.administrationPanel.Administration.RolePages.RoleDetailViewPage.CustomSettingsActions.ACCESS;
import static ru.t1.consulting.talentforce.steps.LoginSteps.openPage;

@Ui
@Owner("atsurupa")
@Priority(PriorityLevel.MEDIUM)
@Epic("Ролевая модель")
@Feature("Доступы к модулю")
@DisplayName("Доступ к сабпанелям в Табгруппе")
public class AccessToSubpanelsTest extends BaseTest {

    private UserModel admin;
    private UserModel user;
    private String roleId;
    private CandidateModel candidate;
    private VacancyModel vacancy;

    @BeforeEach
    public void createTD() {
        admin = userManager.createAdmin();
        roleId = userManager.createRole("Check access to subpanel");
        new Role(admin).editRole(roleId);
        user = userManager.createUser(roleId);
        candidate = candidateManager.createCandidate();
        vacancy = vacancyManager.createVacancy();
        openPage(admin, RoleDetailViewPage.class, roleId)
                .selectValue("Документы", ACCESS, "Заблокирован")
                .selectValue("Комментарии", ACCESS, "Заблокирован")
                .selectValue("Событие", ACCESS, "Заблокирован")
                .save();
        Selenide.closeWindow();
    }

    @AfterEach
    public void deleteTD() {
        userManager.deleteRole(roleId);
        userManager.deleteUser(admin);
        userManager.deleteUser(user);
        candidateManager.deleteCandidate(candidate);
        vacancyManager.deleteVacancy(vacancy);
    }

    @Test
    @AllureId("1369")
    @DisplayName("ТК. Отображение вкладок (сабпанелей) в Табгруппе, если в роли нет доступа")
    public void accessToSubpanels() {
        openPage(user, VacancyViewPage.class, vacancy.getId())
                .checkNameVacancy(vacancy.getName())
                .checkTabVisible("Документы", false)
                .checkTabVisible("Комментарии", false);
        openPage(CandidateViewPage.class, candidate.getId())
                .checkSubPanelTabs("Вакансии", true)
                .checkSubPanelTabs("События", false)
                .checkSubPanelTabs("Документы", false)
                .checkSubPanelTabs("Комментарии", false);
    }
}
