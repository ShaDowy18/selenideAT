package ru.t1.consulting.talentforce.tests.ui.globalSearch;

import io.qameta.allure.*;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.*;
import ru.t1.consulting.talentforce.api.schema.role.request.EditRoleRequestModel;
import ru.t1.consulting.talentforce.api.schema.rolesPermissions.AccessToStagesPermission;
import ru.t1.consulting.talentforce.api.schema.rolesPermissions.GlobalRolePermissions;
import ru.t1.consulting.talentforce.api.service.administration.Role;
import ru.t1.consulting.talentforce.api.service.candidate.CandidateVacancyApi;
import ru.t1.consulting.talentforce.db.model.CandidateModel;
import ru.t1.consulting.talentforce.db.model.UserModel;
import ru.t1.consulting.talentforce.db.model.VacancyModel;
import ru.t1.consulting.talentforce.pages.GlobalSearchPage;
import ru.t1.consulting.talentforce.pages.HomePage;
import ru.t1.consulting.talentforce.pages.elements.modalwindows.ColumnSettingModalWindow;
import ru.t1.consulting.talentforce.pages.elements.table.GlobalSearchTable;
import ru.t1.consulting.talentforce.testdata.entitiesManager.CandidateManager;
import ru.t1.consulting.talentforce.tests.BaseTest;
import ru.t1.consulting.talentforce.utils.annotation.Ui;

import java.util.List;

import static com.codeborne.selenide.Selenide.page;
import static io.qameta.allure.Allure.step;
import static ru.t1.consulting.talentforce.steps.LoginSteps.openPage;
import static ru.t1.consulting.talentforce.utils.extentions.UiTestExtension.idRoleAutoRecruiter;

@Ui
@Owner("svfedorov")
@Epic("Глобальный поиск")
@Feature("Отображение информации")
@DisplayName("Отображение информации")
public class DisplayingInformationTest extends BaseTest {

    private static String roleId;
    private static UserModel user;
    private static UserModel admin;
    private static CandidateModel candidate;
    private static VacancyModel vacancy1;
    private static VacancyModel vacancy2;
    private static String ruleId;
    private HomePage homePage;

    @BeforeAll
    public static void createRole() {
        roleId = userManager.createRole("check global search Role");
        admin = userManager.createAdmin();
        user = userManager.createUser(roleId);
        candidate = candidateManager.createCandidate();
        vacancy1 = vacancyManager.createVacancy();
        vacancy2 = vacancyManager.createVacancy();
        new CandidateVacancyApi(admin).addCandidateToVacancy(candidate.getId(), vacancy1.getId());
        candidateManager.setStage(candidate, vacancy1, CandidateManager.SelectionStage.ADDED);
        new CandidateVacancyApi(admin).addCandidateToVacancy(candidate.getId(), vacancy2.getId());
        candidateManager.setStage(candidate, vacancy2, CandidateManager.SelectionStage.PHONE_INTERVIEW);

        ruleId = ruleManager.createRule("AT Search check", admin.getId());
        ruleManager.addFieldActions(ruleId, admin.getId(), "user", user.getId());
        ruleManager.addRuleCondition("created_by_name", admin.getId(), "HRPAC_CANDIDATES", "detail", ruleId);
//        ruleId = new Rule(admin).createRule(user, "AT Search check",
//                Rule.ParentModule.HRPAC_CANDIDATES, Rule.Form.DETAIL, Rule.ConditionType.FIELD, "created_by_name",
//                Rule.ActionType.ROLE, Rule.ActionOperatorType.EQ, idRoleAutoRecruiter);
    }

    @AfterAll
    public static void deleteRole() {
        ruleManager.deleteRule("AT Search check");
//        new Rule(user).deleteRule(ruleId);
        userManager.deleteRole(roleId);
        userManager.deleteRole(roleId);
        candidateManager.deleteCandidate(candidate);
        vacancyManager.deleteVacancy(vacancy1);
        vacancyManager.deleteVacancy(vacancy2);
        userManager.deleteUser(admin);
        userManager.deleteUser(user);
    }

    @BeforeEach
    @Step("Предусловия теста")
    public void setUp() {
        new Role(admin).commonRole(roleId);

        homePage = openPage(user, HomePage.class);
    }

    @Test
    @AllureId("26600")
    @DisplayName("ТК1. Переход на страницу поиска с пустым запросом")
    public void transitionWithEmptySearch() {
        homePage.openNavigationSidebar()
                .search("")
                .checkVisiblePage();
    }

    @Test
    @AllureId("26601")
    @Tag("Smoke")
    @DisplayName("ТК2. Переход на страницу поиска с конкретным запросом")
    public void transitionWithSearch() {
        homePage.openNavigationSidebar()
                .search(candidate.getLast_name() + " " + candidate.getFirst_name())
                .checkVisiblePage()
                .getResultTable()
                .checkFieldValue(GlobalSearchTable.SearchTableColumns.FULL_NAME, candidate, true);
    }

    @Test
    @AllureId("26602")
    @DisplayName("ТК3. Переход в форму выдачи результатов при отсутствии прав доступа")
    public void transitionWithoutGeneralAccess() {
        step("Подготовка ТД", () -> {
            EditRoleRequestModel recruiter = EditRoleRequestModel.builder()
                    .record(roleId)
                    .returnRecord(roleId)
                    .hrpacCandidatesPermission(GlobalRolePermissions.BLOCKED.getValue())
                    .build();
            new Role(admin).editRole(roleId, recruiter);
        });
        homePage.openNavigationSidebar()
                .search(candidate.getLast_name() + " " + candidate.getFirst_name())
                .checkVisiblePage()
                .checkResultCount(0);
//                .getResultTable()
//                .checkTableAlert(Table.TableAlert.CANDIDATE_NOT_ACCESS); //в планах доработка по заглушкам, пока не реализовано
    }

    @Test
    @AllureId("26605")
    @DisplayName("ТК4. Отображение кандидатов на странице поиска при наличии прав доступа пользователя")
    public void transitionWithStageAccess() {
        step("Подготовка ТД", () -> {
            EditRoleRequestModel recruiter = EditRoleRequestModel.builder()
                    .record(roleId)
                    .returnRecord(roleId)
                    .hrpacCandidatesAccessToStages(AccessToStagesPermission.ADDED.getIdStage())
                    .build();
            new Role(admin).editRole(roleId, recruiter, "custom_role[HRPAC_CANDIDATES][access_to_stages][]", AccessToStagesPermission.PHONE_INTERVIEW.getIdStage());
        });
        homePage.openNavigationSidebar()
                .search(candidate.getLast_name() + " " + candidate.getFirst_name())
                .checkVisiblePage()
                .checkResultCount(1)
                .getResultTable()
                .checkFieldValue(GlobalSearchTable.SearchTableColumns.FULL_NAME, candidate, true);
    }

    @Test
    @AllureId("26606")
    @DisplayName("ТК5. Отображение списка результатов после внесения изменений видимости в попапе \"Настройка колонок\"")
    public void displayResultCustomSettings() {
        List<String> columns = homePage.openNavigationSidebar()
                .search(candidate.getLast_name() + " " + candidate.getFirst_name())
                .checkVisiblePage()
                .getResultTable()
                .clickSettingColumnsButton()
                .setColumnVisible(GlobalSearchTable.SearchTableColumns.PHONE, false)
                .getVisibleColumns();
        columns.remove(GlobalSearchTable.SearchTableColumns.PHONE.getName());
        page(ColumnSettingModalWindow.class)
                .clickApply(GlobalSearchPage.class)
                .checkColumnOrder(columns)
                .getResultTable()
                .checkVisibleColumn(GlobalSearchTable.SearchTableColumns.PHONE, false);
    }

    @Test
    @AllureId("26609")
    @DisplayName("ТК6. Отображение значений в полях, которые скрыты от пользователя/роли пользователя/группы пользователя")
    public void displayResultHiddenSettings() {
        userManager.setRole(user, idRoleAutoRecruiter);
        List<String> columns = homePage
                .openNavigationSidebar()
                .search(candidate.getLast_name() + " " + candidate.getFirst_name())
                .checkVisiblePage()
                .getResultTable()
                .clickSettingColumnsButton()
                .getVisibleColumns();
        Assertions.assertThat(columns).doesNotContain("Добавил");
    }
}
