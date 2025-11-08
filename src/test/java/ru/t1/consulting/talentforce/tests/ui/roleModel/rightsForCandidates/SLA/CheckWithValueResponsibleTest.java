package ru.t1.consulting.talentforce.tests.ui.roleModel.rightsForCandidates.SLA;

import io.qameta.allure.*;
import org.junit.jupiter.api.*;
import ru.t1.consulting.talentforce.api.schema.role.request.EditRoleRequestModel;
import ru.t1.consulting.talentforce.api.schema.rolesPermissions.CommonRolePermission;
import ru.t1.consulting.talentforce.api.service.administration.Role;
import ru.t1.consulting.talentforce.api.service.candidate.CandidateVacancyApi;
import ru.t1.consulting.talentforce.db.model.CandidateModel;
import ru.t1.consulting.talentforce.db.model.UserModel;
import ru.t1.consulting.talentforce.db.model.VacancyModel;
import ru.t1.consulting.talentforce.pages.HomePage;
import ru.t1.consulting.talentforce.pages.candidates.CandidateViewPage;
import ru.t1.consulting.talentforce.pages.elements.table.Table;
import ru.t1.consulting.talentforce.pages.elements.tabs.candidates.SelectionStageCandidateTab;
import ru.t1.consulting.talentforce.tests.BaseTest;
import ru.t1.consulting.talentforce.utils.annotation.Priority;
import ru.t1.consulting.talentforce.utils.annotation.PriorityLevel;
import ru.t1.consulting.talentforce.utils.annotation.Ui;

import java.util.List;

import static com.codeborne.selenide.Selenide.page;
import static io.qameta.allure.Allure.step;
import static ru.t1.consulting.talentforce.pages.dashboard.SlaWidget.SlaTableColumns.FULL_NAME;
import static ru.t1.consulting.talentforce.pages.elements.modalwindows.SettingUpStageModalWindow.ResponsibleUser.AUTHOR;
import static ru.t1.consulting.talentforce.pages.elements.modalwindows.SettingUpStageModalWindow.ResponsibleUser.DIRECTOR;
import static ru.t1.consulting.talentforce.steps.LoginSteps.openPage;
import static ru.t1.consulting.talentforce.testdata.entitiesManager.CandidateManager.SelectionStage.*;

@Ui
@Tag("SLA")
@TmsLink("HRCRM-13583")
@Priority(PriorityLevel.HIGH)
@Epic("Ролевая модель")
@Feature("Права для кандидатов")
@DisplayName("SLA на этапе подбора")
@Story("Значение \"Ответственный\"")
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
public class CheckWithValueResponsibleTest extends BaseTest {

    private final int daysOnStage = 3;
    private final int secondsOnStage = daysOnStage * 24 * 60 * 60;
    private UserModel user;
    private UserModel slaNotExistUser;
    private UserModel admin;
    private CandidateModel candidate;
    private VacancyModel vacancy;
    private String roleId;
    private String stageTemplateId;
    private List<String> listSlaRecords;

    @BeforeAll
    void beforeAll() {
        roleId = userManager.createRole("sla_responsible");
        admin = userManager.createAdmin();
        EditRoleRequestModel slaAll = EditRoleRequestModel.builder()
                .record(roleId)
                .returnRecord(roleId)
                .hrpacCandidatesSlaOnStage(CommonRolePermission.RESPONSIBLE.getValue())
                .build();
        new Role(admin).editRole(roleId, slaAll);
        slaNotExistUser = userManager.createUser(roleId);
    }

    @BeforeEach
    public void setUp() {
        user = userManager.createUser(roleId);
        candidate = candidateManager.createCandidate(user);
        vacancy = vacancyManager.createVacancy(user);
        vacancyManager.setVacancyBUDirector(vacancy.getId(), slaNotExistUser.getId());
        new CandidateVacancyApi(user).addCandidateToVacancy(candidate.getId(), vacancy.getId());
        step("Настройка SLA", () -> {
            String emailTemplateId = sql.getEmailTemplateIdForSla();
            stageTemplateId = sql.getSQLVacancies().getStageTemplateIdOnVacancy(vacancy.getId());
            String slaResponsibleEmailTemplateId = sql.getSQLSelectionStage().setSLATimeOnStage(stageTemplateId, ADDED, AUTHOR, emailTemplateId, 1);
            sql.getSQLSelectionStage().setSLATimeOnStage(stageTemplateId, PHONE_INTERVIEW, DIRECTOR, emailTemplateId, 1);
            String selectionStageCandidateId = candidateManager.setSLATime(candidate, vacancy, ADDED, 86400, 1, 0);
            candidateManager.addSlaResponsible(user, selectionStageCandidateId, slaResponsibleEmailTemplateId);
            listSlaRecords = sql.getSlaRecordsWithResponsible(user);
        });
    }

    @AfterAll
    void afterAll() {
        userManager.deleteRole(roleId);
        userManager.deleteUser(admin);
        userManager.deleteUser(slaNotExistUser);
    }

    @AfterEach
    public void cleanUp() {
        candidateManager.deleteCandidate(candidate);
        vacancyManager.deleteVacancy(vacancy);
        userManager.deleteUser(user);
    }

    @Test
    @AllureId("27838")
    @DisplayName("ТК1. Проверка в виджете \"Время на этапах\"")
    public void checkWidgetValueResponsible() {
        openPage(user, HomePage.class)
                .getSlaWidget(true)
                .checkValue(FULL_NAME, candidate.getName(), candidate.getName())
                .checkSorting(FULL_NAME, listSlaRecords);
    }

    @Test
    @AllureId("27839")
    @DisplayName("ТК2. Проверка в воронке подбора")
    public void checkSelectionStageValueResponsible() {
        step("Проверить статус SLA на текущем этапе", () ->
                openPage(user, CandidateViewPage.class, candidate.getId())
                        .openSelectionStagesPanel()
                        .openStagesOnVacancy(vacancy)
                        .checkTimeOnStage(ADDED, secondsOnStage, secondsOnStage - 1, true)
        );
        step("Перевести кандидата на следующий этап", () ->
                page(SelectionStageCandidateTab.StageBlock.class)
                        .goToStage(CUSTOMER_RESUME, SelectionStageCandidateTab.StageBlock.class)
                        .checkTimeOnStage(CUSTOMER_RESUME, 1, false)
        );
    }

    @Test
    @AllureId("27846")
    @DisplayName("ТК3. У пользователя нет кандидатов")
    public void userHasNoCandidates() {
        openPage(slaNotExistUser, HomePage.class)
                .getSlaWidget(true)
                .checkTableAlert(Table.TableAlert.SLA_NOT_EXIST);
    }
}
