package ru.t1.consulting.talentforce.tests.ui.roleModel.rightsForCandidates;

import io.qameta.allure.AllureId;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.TmsLink;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import ru.t1.consulting.talentforce.api.schema.role.request.EditRoleRequestModel;
import ru.t1.consulting.talentforce.api.schema.rolesPermissions.CommonRolePermission;
import ru.t1.consulting.talentforce.api.service.administration.Role;
import ru.t1.consulting.talentforce.db.model.CandidateModel;
import ru.t1.consulting.talentforce.db.model.UserModel;
import ru.t1.consulting.talentforce.pages.candidates.CandidatePage;
import ru.t1.consulting.talentforce.pages.candidates.CandidateViewPage;
import ru.t1.consulting.talentforce.pages.elements.Alert;
import ru.t1.consulting.talentforce.pages.elements.modalwindows.ModalWindow;
import ru.t1.consulting.talentforce.tests.BaseTest;
import ru.t1.consulting.talentforce.utils.annotation.Priority;
import ru.t1.consulting.talentforce.utils.annotation.PriorityLevel;
import ru.t1.consulting.talentforce.utils.annotation.Ui;

import static com.codeborne.selenide.Selenide.page;
import static io.qameta.allure.Allure.step;
import static ru.t1.consulting.talentforce.steps.LoginSteps.openPage;

@Ui
@TmsLink("HRCRM-9501")
@Priority(PriorityLevel.MEDIUM)
@Epic("Ролевая модель")
@Feature("Права для кандидатов")
@DisplayName("Удаление кандидата")
public class DeletionTest extends BaseTest {

    private UserModel user;
    private UserModel admin;
    private String roleId;
    private CandidateModel candidate;
    private CandidateModel candidateByAdmin;

    @BeforeEach
    public void initRole() {
        admin = userManager.createAdmin();
        roleId = userManager.createRole("Delete candidate");
        new Role(admin).editRole(roleId);
        user = userManager.createUser(roleId);
        candidate = candidateManager.createCandidate(user);
        candidateByAdmin = candidateManager.createCandidate(admin);
    }

    @AfterEach
    public void deleteTD() {
        userManager.deleteRole(roleId);
        userManager.deleteUser(user);
        userManager.deleteUser(admin);
        candidateManager.deleteCandidate(candidate);
        candidateManager.deleteCandidate(candidateByAdmin);
    }


    @Test
    @AllureId("1012")
    @DisplayName("ТК1. Удаление кандидата. Доступ Все")
    public void accessToDeleteAllCandidates() {
        openPage(user, CandidateViewPage.class, candidateByAdmin.getId())
                .clickMenuItem()
                .checkActionVisibility("Удалить", true)
                .selectActionInMenu("Удалить");
        new ModalWindow("Удалить кандидата").clickOk();
        openPage(CandidateViewPage.class, candidateByAdmin.getId());
        new Alert().checkAlert("Ошибка получения записи. Вероятно, эта запись не существует или удалена", false);
        page(CandidatePage.class)
                .checkHeader();
        ;
    }

    @Test
    @AllureId("1066")
    @DisplayName("ТК2. Удаление кандидата. Доступ \"Нет\"")
    public void accessToDeleteNonCandidate() {
        step("Подготовка ТД", () -> {
            EditRoleRequestModel recruiter = EditRoleRequestModel.builder()
                    .record(roleId)
                    .returnRecord(roleId)
                    .hrpacCandidatesDelete(CommonRolePermission.NOT.getValue())
                    .build();
            new Role(admin).editRole(roleId, recruiter);
        });
        openPage(user, CandidateViewPage.class, candidate.getId())
                .clickMenuItem()
                .checkActionVisibility("Удалить", false);
        openPage(CandidateViewPage.class, candidateByAdmin.getId())
                .clickMenuItem()
                .checkActionVisibility("Удалить", false);
    }

    @Test
    @AllureId("1065")
    @DisplayName("ТК3. Удаление кандидата. Доступ \"Создатель\"")
    public void accessToDeleteCreatedCandidate() {
        step("Подготовка ТД", () -> {
            EditRoleRequestModel recruiter = EditRoleRequestModel.builder()
                    .record(roleId)
                    .returnRecord(roleId)
                    .hrpacCandidatesDelete(CommonRolePermission.CREATOR.getValue())
                    .build();
            new Role(admin).editRole(roleId, recruiter);
        });
        openPage(user, CandidateViewPage.class, candidate.getId())
                .clickMenuItem()
                .checkActionVisibility("Удалить", true)
                .selectActionInMenu("Удалить");
        new ModalWindow("Удалить кандидата")
                .clickOk();
        openPage(CandidateViewPage.class, candidate.getId());
        new Alert().checkAlert("Ошибка получения записи. Вероятно, эта запись не существует или удалена", false);
        page(CandidatePage.class)
                .checkHeader();
        openPage(CandidateViewPage.class, candidateByAdmin.getId())
                .clickMenuItem()
                .checkActionVisibility("Удалить", false);
    }
}
