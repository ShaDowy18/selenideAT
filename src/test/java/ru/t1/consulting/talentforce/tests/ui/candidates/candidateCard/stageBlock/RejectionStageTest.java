package ru.t1.consulting.talentforce.tests.ui.candidates.candidateCard.stageBlock;

import io.qameta.allure.*;
import org.junit.jupiter.api.*;
import ru.t1.consulting.talentforce.api.schema.role.request.EditRoleRequestModel;
import ru.t1.consulting.talentforce.api.schema.rolesPermissions.CommonRolePermission;
import ru.t1.consulting.talentforce.api.service.administration.Role;
import ru.t1.consulting.talentforce.db.model.CandidateModel;
import ru.t1.consulting.talentforce.db.model.UserModel;
import ru.t1.consulting.talentforce.db.model.VacancyModel;
import ru.t1.consulting.talentforce.pages.candidates.CandidateViewPage;
import ru.t1.consulting.talentforce.pages.elements.Alert;
import ru.t1.consulting.talentforce.pages.elements.modalwindows.candidates.RefusalCandidateModalWindow;
import ru.t1.consulting.talentforce.pages.elements.tabs.candidates.SelectionStageCandidateTab;
import ru.t1.consulting.talentforce.tests.BaseTest;
import ru.t1.consulting.talentforce.utils.MoscowDateAndTimeConverter;
import ru.t1.consulting.talentforce.utils.annotation.Priority;
import ru.t1.consulting.talentforce.utils.annotation.PriorityLevel;
import ru.t1.consulting.talentforce.utils.annotation.Ui;
import ru.t1.consulting.talentforce.utils.extentions.UiTestExtension;

import static com.codeborne.selenide.Selenide.page;
import static io.qameta.allure.Allure.step;
import static ru.t1.consulting.talentforce.steps.LoginSteps.openPage;
import static ru.t1.consulting.talentforce.testdata.entitiesManager.CandidateManager.SelectionStage.ADDED;
import static ru.t1.consulting.talentforce.testdata.entitiesManager.CandidateManager.SelectionStage.REJECTION;

@Ui
@Owner("atsurupa")
@TmsLink("HRCRM-1898")
@Priority(PriorityLevel.MEDIUM)
@Epic("Кандидаты")
@Feature("Карточка кандидата")
@DisplayName("Этапы подбора")
@Story("Отказ")
public class RejectionStageTest extends BaseTest {

    private static String roleId;
    private static UserModel admin;
    private String failureCategory;
    private String failureReason;
    private CandidateModel candidate;
    private VacancyModel vacancy;
    private UserModel user;
    private String date;

    @BeforeAll
    public static void createRole() {
        admin = userManager.createAdmin();
        roleId = userManager.createRole("change stage");
    }

    @AfterAll
    public static void deleteRole() {
        userManager.deleteRole(roleId);
        userManager.deleteUser(admin);
    }

    @BeforeEach
    public void setUp() {
        step("Подготовка ТД", () -> {
            user = userManager.createUser();
            candidate = candidateManager.createCandidate(user);
            vacancy = vacancyManager.createVacancy(user);
            candidateManager.addCandidateToVacancyOnStage(candidate, vacancy, ADDED);
            date = MoscowDateAndTimeConverter.formatDDMMYYYY();
            failureCategory = sql.getSQLSelectionStage().getRandomRejectionCategory();
            failureReason = sql.getSQLSelectionStage().getRandomRejectionReasons(failureCategory);
        });
    }

    @AfterEach
    public void cleanTD() {
        userManager.deleteUser(user);
        candidateManager.deleteCandidate(candidate);
        vacancyManager.deleteVacancy(vacancy);
    }

    @Test
    @AllureId("627")
    @Tag("Smoke")
    @DisplayName("ТК1. Смена этапа подбора кандидата - Значение \"Все\"")
    public void withAccessToTransferToStage() {
        step("Подготовка тестовых данных", () ->
                userManager.setRole(user, UiTestExtension.idRoleAutoRecruiter));
        openPage(user, CandidateViewPage.class, candidate.getId())
                .openSelectionStagesPanel()
                .openStagesOnVacancy(vacancy)
                .goToStage(REJECTION, RefusalCandidateModalWindow.class)
                .fillingFailureReason(failureCategory, failureReason)
                .clickButton("Перевести");
        page(SelectionStageCandidateTab.StageBlock.class)
                .checkCurrentStage(REJECTION)
                .getCandidatesDetailViewPage();
//        refresh();
//        openPage(CandidateViewPage.class, candidate.getId())
//                .goToTab(Tabs.COMMENTS)
//                .getCommentTab()
//                .checkRejectionComment(user, vacancy, failureCategory, failureReason, date);
    }

    @Test
    @AllureId("548")
    @DisplayName("ТК2. Смена этапа подбора кандидата - Значение \"Нет\"")
    public void withoutAccessToTransferToStage() {
        step("Подготовка ТД", () -> {
            userManager.setRole(user, roleId);
            new Role(admin).editRole(roleId);
            EditRoleRequestModel recruiter = EditRoleRequestModel.builder()
                    .record(roleId)
                    .returnRecord(roleId)
                    .hrpacVacancyChangeSelectionStage(CommonRolePermission.NOT.getValue())
                    .build();
            new Role(admin).editRole(roleId, recruiter);
        });
        openPage(user, CandidateViewPage.class, candidate.getId())
                .openSelectionStagesPanel()
                .openStagesOnVacancy(vacancy)
                .goToStage(REJECTION, RefusalCandidateModalWindow.class)
                .fillingFailureReason(failureCategory, failureReason)
                .clickButton("Перевести");
        new Alert()
                .checkText("У Вас нет доступа к данному действию. Свяжитесь с вашим системным администратором для получения соответствующих прав.");
        page(SelectionStageCandidateTab.StageBlock.class)
                .checkCurrentStage(ADDED);
    }
}
