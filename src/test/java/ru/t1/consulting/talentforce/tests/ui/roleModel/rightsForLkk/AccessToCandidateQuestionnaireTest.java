package ru.t1.consulting.talentforce.tests.ui.roleModel.rightsForLkk;

import io.qameta.allure.*;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import ru.t1.consulting.talentforce.api.schema.role.request.EditRoleRequestModel;
import ru.t1.consulting.talentforce.api.schema.rolesPermissions.GlobalRolePermissions;
import ru.t1.consulting.talentforce.api.service.administration.Role;
import ru.t1.consulting.talentforce.db.model.UserModel;
import ru.t1.consulting.talentforce.pages.HomePage;
import ru.t1.consulting.talentforce.pages.candidatesVerification.BoardVerificationStagesSelectionPage;
import ru.t1.consulting.talentforce.pages.candidatesVerification.BoardVerificationStagesSettingsPage;
import ru.t1.consulting.talentforce.tests.BaseTest;
import ru.t1.consulting.talentforce.utils.annotation.Priority;
import ru.t1.consulting.talentforce.utils.annotation.PriorityLevel;
import ru.t1.consulting.talentforce.utils.annotation.Ui;

import java.util.List;

import static ru.t1.consulting.talentforce.api.schema.rolesPermissions.LKKEditAccessPermission.*;
import static ru.t1.consulting.talentforce.steps.LoginSteps.openPage;

@Ui
@Owner("slavrentev")
@Priority(PriorityLevel.HIGH)
@Epic("Ролевая модель")
@Feature("Права для ЛКК")
@DisplayName("Доступ к модулю")
public class AccessToCandidateQuestionnaireTest extends BaseTest {

    private static UserModel admin;
    private static UserModel user;
    private static String roleId;
    private static EditRoleRequestModel access;
    private static EditRoleRequestModel notAccess;


    @BeforeAll
    @Step("Подготовка тестовых данных")
    static void setUp() {
        admin = userManager.createAdmin();
        roleId = userManager.createRole("лкк_доступ");
        user = userManager.createUser(roleId);
        access = EditRoleRequestModel.builder()
                .record(roleId)
                .returnRecord(roleId)
                .lkkCandidateQuestionnaireDetail(List.of(LKK_CANDIDATE_QUESTIONNAIRE.getValue(), LKK_CANDIDATE_QUESTIONNAIRE_HR.getValue()))
                .lkkCandidateQuestionnairePermission(GlobalRolePermissions.AVAILABLE.getValue())
                .build();
        notAccess = EditRoleRequestModel.builder()
                .record(roleId)
                .returnRecord(roleId)
                .lkkCandidateQuestionnaireDetail(List.of(NOT_SELECTED.getValue()))
                .lkkCandidateQuestionnairePermission(GlobalRolePermissions.BLOCKED.getValue())
                .build();
    }

    @AfterAll
    @Step("Удаление тестовых данных")
    static void cleanUp() {
        userManager.deleteRole(roleId);
        userManager.deleteUser(admin);
        userManager.deleteUser(user);
    }

    @Test
    @AllureId("1103")
    @DisplayName("ТК1. Модуль \"Проверка кандидатов\" доступен")
    public void availableCandidateQuestionnaire() {
        new Role(admin).editRole(roleId, access);
        openPage(user, HomePage.class)
                .openNavigationSidebar()
                .goToModule(BoardVerificationStagesSettingsPage.class)
                .openSideMenu()
                .clickSelectBoard()
                .checkTab("Проверка кандидата СБ", true)
                .checkTab("Проверка кандидата HR", true);
    }

    @Test
    @AllureId("1108")
    @DisplayName("ТК2. Модуль \"Проверка кандидатов\" не доступен")
    public void notAvailableCandidateQuestionnaire() {
        new Role(admin).editRole(roleId, notAccess);
        openPage(user, HomePage.class)
                .openNavigationSidebar()
                .goToModule(BoardVerificationStagesSelectionPage.class)
                .checkTab("Проверка кандидата СБ", false)
                .checkTab("Проверка кандидата HR", false)
                .checkErrorAccess(true);
    }
}
