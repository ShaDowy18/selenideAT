package ru.t1.consulting.talentforce.tests.ui.roleModel.rightsForCandidates.SLA;

import io.qameta.allure.*;
import org.junit.jupiter.api.*;
import ru.t1.consulting.talentforce.api.schema.role.request.EditRoleRequestModel;
import ru.t1.consulting.talentforce.api.schema.rolesPermissions.CommonRolePermission;
import ru.t1.consulting.talentforce.api.service.administration.Role;
import ru.t1.consulting.talentforce.db.model.CandidateModel;
import ru.t1.consulting.talentforce.db.model.UserModel;
import ru.t1.consulting.talentforce.db.model.VacancyModel;
import ru.t1.consulting.talentforce.pages.HomePage;
import ru.t1.consulting.talentforce.pages.candidates.CandidateViewPage;
import ru.t1.consulting.talentforce.tests.BaseTest;
import ru.t1.consulting.talentforce.utils.annotation.Priority;
import ru.t1.consulting.talentforce.utils.annotation.PriorityLevel;
import ru.t1.consulting.talentforce.utils.annotation.Ui;

import static io.qameta.allure.Allure.step;
import static ru.t1.consulting.talentforce.pages.elements.modalwindows.SettingUpStageModalWindow.ResponsibleUser.AUTHOR;
import static ru.t1.consulting.talentforce.steps.LoginSteps.openPage;
import static ru.t1.consulting.talentforce.testdata.entitiesManager.CandidateManager.SelectionStage.ADDED;

@Ui
@Tag("SLA")
@TmsLink("HRCRM-13583")
@Priority(PriorityLevel.HIGH)
@Epic("Ролевая модель")
@Feature("Права для кандидатов")
@DisplayName("SLA на этапе подбора")
@Story("Значение \"Нет\"")
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
public class CheckWithValueNoTest extends BaseTest {

    private final int daysOnStage = 3;
    private final int secondsOnStage = daysOnStage * 24 * 60 * 60;
    private UserModel user;
    private UserModel admin;
    private CandidateModel candidate;
    private VacancyModel vacancy;
    private String roleId;
    private String stageTemplateId;

    @BeforeAll
    void beforeAll() {
        roleId = userManager.createRole("sla_no");
        admin = userManager.createAdmin();
        EditRoleRequestModel slaAll = EditRoleRequestModel.builder()
                .record(roleId)
                .returnRecord(roleId)
                .hrpacCandidatesSlaOnStage(CommonRolePermission.NOT.getValue())
                .build();
        new Role(admin).editRole(roleId, slaAll);
    }

    @BeforeEach
    public void setUp() {
        user = userManager.createUser(roleId);
        candidate = candidateManager.createCandidate(user);
        vacancy = vacancyManager.createVacancy(user);
        candidateManager.addCandidateToVacancy(candidate, vacancy, user);
        step("Настройка SLA", () -> {
            String emailTemplateId = sql.getEmailTemplateIdForSla();
            stageTemplateId = sql.getSQLVacancies().getStageTemplateIdOnVacancy(vacancy.getId());
            String slaResponsibleEmailTemplateId = sql.getSQLSelectionStage().setSLATimeOnStage(stageTemplateId, ADDED, AUTHOR, emailTemplateId, 1);
            String selectionStageCandidateId = candidateManager.setSLATime(candidate, vacancy, ADDED, 86400, 1, 0);
            candidateManager.addSlaResponsible(user, selectionStageCandidateId, slaResponsibleEmailTemplateId);
        });
    }

    @AfterAll
    void afterAll() {
        userManager.deleteRole(roleId);
        userManager.deleteUser(admin);
    }

    @AfterEach
    public void cleanUp() {
        candidateManager.deleteCandidate(candidate);
        vacancyManager.deleteVacancy(vacancy);
        userManager.deleteUser(user);
    }

    @Test
    @AllureId("26515")
    @DisplayName("ТК1. Проверка в виджете \"Время на этапах\"")
    public void checkWidgetValueNo() {
        openPage(user, HomePage.class)
                .checkVisibleWidget("Время на этапах", false);
    }

    @Test
    @AllureId("27844")
    @DisplayName("ТК2. Проверка в воронке подбора")
    public void checkSelectionStageValueNo() {
        step("Проверить отображение статуса в списке этапов", () ->
                openPage(user, CandidateViewPage.class, candidate.getId())
                        .openSelectionStagesPanel()
                        .openStagesOnVacancy(vacancy)
                        .checkTimeOnStage(ADDED, secondsOnStage, secondsOnStage - 1, false)
        );
    }
}
