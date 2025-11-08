package ru.t1.consulting.talentforce.tests.ui.roleModel.rightsForCandidates;

import io.qameta.allure.AllureId;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.TmsLink;
import org.junit.jupiter.api.*;
import ru.t1.consulting.talentforce.api.schema.role.request.EditRoleRequestModel;
import ru.t1.consulting.talentforce.api.schema.rolesPermissions.CommonRolePermission;
import ru.t1.consulting.talentforce.api.service.administration.Role;
import ru.t1.consulting.talentforce.db.model.UserModel;
import ru.t1.consulting.talentforce.pages.candidates.CandidateEditPage;
import ru.t1.consulting.talentforce.pages.candidates.CandidatePage;
import ru.t1.consulting.talentforce.pages.elements.modalwindows.candidates.ImportingCandidateModalWindow;
import ru.t1.consulting.talentforce.tests.BaseTest;
import ru.t1.consulting.talentforce.utils.annotation.Priority;
import ru.t1.consulting.talentforce.utils.annotation.PriorityLevel;
import ru.t1.consulting.talentforce.utils.annotation.Ui;

import static com.codeborne.selenide.Selenide.page;
import static io.qameta.allure.Allure.step;
import static ru.t1.consulting.talentforce.steps.LoginSteps.openPage;

@Ui
@TmsLink("HRCRM-9476")
@Priority(PriorityLevel.VERY_HIGH)
@Epic("Ролевая модель")
@Feature("Права для кандидатов")
@DisplayName("Создание кандидата")
public class CandidateCreationTest extends BaseTest {

    private static UserModel admin;
    private static UserModel user;
    private static String roleId;

    @BeforeAll
    public static void preparedTD() {
        admin = userManager.createAdmin();
        roleId = userManager.createRole("Creating candidate");
        user = userManager.createUser(roleId);
    }

    @AfterAll
    public static void deleteTD() {
        userManager.deleteRole(roleId);
        userManager.deleteUser(admin);
        userManager.deleteUser(user);
    }

    @BeforeEach
    public void initRole() {
        new Role(admin).commonRole(roleId);
    }

    @Test
    @AllureId("1077")
    @DisplayName("ТК1. Проверка доступа к созданию кандидата (создание вручную)")
    public void accessToCandidateCreation() {
        EditRoleRequestModel recruiter = EditRoleRequestModel.builder()
                .record(roleId)
                .returnRecord(roleId)
                .hrpacCandidatesImportCandidates(CommonRolePermission.NOT.getValue())
                .build();
        new Role(admin).editRole(roleId, recruiter);
        openPage(user, CandidatePage.class)
                .checkButtonAddCandidate(true)
                .clickAddCandidateButton();
        page(CandidateEditPage.class)
                .checkBreadCrumbs("Кандидаты", "Создание");
    }

    @Test
    @AllureId("1252")
    @DisplayName("ТК2. Проверка отсутствия доступа к созданию кандидата")
    public void absenceOfAccessToCandidateCreation() {
        step("Заблокировать доступ к созданию кандидата", () -> {
            EditRoleRequestModel recruiter = EditRoleRequestModel.builder()
                    .record(roleId)
                    .returnRecord(roleId)
                    .hrpacCandidatesCreate(CommonRolePermission.NOT.getValue())
                    .hrpacCandidatesImportCandidates(CommonRolePermission.NOT.getValue())
                    .build();
            new Role(admin).editRole(roleId, recruiter);
        });
        openPage(user, CandidatePage.class)
                .checkButtonAddCandidate(false);
    }

    @Test
    @AllureId("1380")
    @DisplayName("ТК3. Проверка доступа к созданию кандидата: создание вручную + импорт")
    public void checkingAccessToCandidateImport() {
        new Role(admin).editRole(roleId);
        openPage(user, CandidatePage.class)
                .checkButtonAddCandidate(true)
                .clickAddCandidateButton()
                .checkDropDownListCreation();
    }

    @Test
    @AllureId("1381")
    @DisplayName("ТК4. Проверка доступа к созданию кандидата (импорт)")
    public void checkingNonAccessToCandidateImport() {
        EditRoleRequestModel recruiter = EditRoleRequestModel.builder()
                .record(roleId)
                .returnRecord(roleId)
                .hrpacCandidatesCreate(CommonRolePermission.NOT.getValue())
                .build();
        new Role(admin).editRole(roleId, recruiter);
        openPage(user, CandidatePage.class)
                .checkButtonAddCandidate(true)
                .clickAddCandidateButton();
        new ImportingCandidateModalWindow()
                .checkVisible(true);
    }
}
