package ru.t1.consulting.talentforce.tests.ui.candidates.candidateCard.attachingToVacancy;

import io.qameta.allure.*;
import org.junit.jupiter.api.*;
import ru.t1.consulting.talentforce.api.schema.role.request.EditRoleRequestModel;
import ru.t1.consulting.talentforce.api.schema.rolesPermissions.ParticipantVacancyPermission;
import ru.t1.consulting.talentforce.api.service.administration.Role;
import ru.t1.consulting.talentforce.api.service.candidate.CandidateVacancyApi;
import ru.t1.consulting.talentforce.db.model.CandidateModel;
import ru.t1.consulting.talentforce.db.model.UserModel;
import ru.t1.consulting.talentforce.db.model.VacancyModel;
import ru.t1.consulting.talentforce.pages.candidates.CandidateViewPage;
import ru.t1.consulting.talentforce.tests.BaseTest;
import ru.t1.consulting.talentforce.utils.annotation.Priority;
import ru.t1.consulting.talentforce.utils.annotation.PriorityLevel;
import ru.t1.consulting.talentforce.utils.annotation.Ui;

import static io.qameta.allure.Allure.step;
import static ru.t1.consulting.talentforce.pages.elements.table.Table.TableAlert.VACANCY_NOT_EXIST;
import static ru.t1.consulting.talentforce.steps.LoginSteps.openPage;
import static ru.t1.consulting.talentforce.testdata.entitiesManager.CandidateManager.SelectionStage.ADDED;
import static ru.t1.consulting.talentforce.utils.extentions.UiTestExtension.adminAT;

@Ui
@Owner("slavrentev")
@TmsLink("HRCRM-1237")
@Priority(PriorityLevel.VERY_HIGH)
@Epic("Кандидаты")
@Feature("Карточка кандидата")
@DisplayName("Прикрепление к вакансии")
@Story("Привязка кандидата к вакансии")
public class LinkingCandidateToVacancyTest extends BaseTest {

    private String roleId;
    private CandidateModel candidate;
    private VacancyModel vacancy;
    private UserModel user;

    @BeforeEach
    @Step("Подготовка тестовых данных")
    public void setUp() {
        roleId = userManager.createRole("test empty vacancy list");
        EditRoleRequestModel recruiter = EditRoleRequestModel.builder()
                .record(roleId)
                .returnRecord(roleId)
                .hrpacCandidatesApplyFor(ParticipantVacancyPermission.ASSIGNED_USER_NAME.getValue())
                .hrpacVacancyList(ParticipantVacancyPermission.ASSIGNED_USER_NAME.getValue())
                .build();
        new Role(adminAT).editRole(roleId, recruiter);
        user = userManager.createUser(roleId);
        candidate = candidateManager.createCandidate(user);
        vacancy = vacancyManager.createVacancy(user);
        vacancyManager.setAssignedUser(vacancy.getId(), user.getId());
    }

    @AfterEach
    @Step("Удаление тестовых данных")
    public void cleanUp() {
        userManager.deleteRole(roleId);
        userManager.deleteUser(user);
        candidateManager.deleteCandidate(candidate);
        vacancyManager.deleteVacancy(vacancy);
    }

    @Test
    @AllureId("596")
    @Tag("Smoke")
    @DisplayName("ТК1. Проверка успешного прикрепления кандидата")
    public void successfulLinkedCandidate() {
        openPage(user, CandidateViewPage.class, candidate.getId())
                .clickOnButtonTakeOn()
                .checkAttachButton(false)
//                .inputVacancyName(vacancy.getHrpac_vacancy_user_name()) //на ОМп не работает поиск по пользовательскому наименованию
                .getVacancyTable()
//                .checkListValues(VacancyTable.VacancyTableColumns.TITLE, List.of(vacancy.getName()))
                .checkVacancySelected(vacancy, false)
                .selectVacancy(vacancy)
                .checkVacancySelected(vacancy, true)
                .getCandidateAttachmentPage()
                .checkAttachButton(true)
                .clickAttachButton()
                .openSelectionStagesPanel()
                .openStagesOnVacancy(vacancy)
                .checkCurrentStage(ADDED);
    }

    @Test
    @AllureId("543")
    @DisplayName("ТК2. Кандидат привязан ко всем доступным пользователю вакансиям")
    public void userRecruiterInAllVacancy() {
        step("Подготовка ТД", () -> {
            userManager.setRole(user, roleId);
            new CandidateVacancyApi(user).addCandidateToVacancy(candidate.getId(), vacancy.getId());
        });
        openPage(user, CandidateViewPage.class, candidate.getId())
                .clickOnButtonTakeOn()
                .getVacancyTable()
                .checkTableAlert(VACANCY_NOT_EXIST);
    }

}
