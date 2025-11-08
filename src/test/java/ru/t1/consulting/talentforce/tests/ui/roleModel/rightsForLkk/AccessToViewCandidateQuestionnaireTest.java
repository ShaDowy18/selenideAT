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
import ru.t1.consulting.talentforce.pages.candidatesVerification.BoardVerificationStagesPage;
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
@DisplayName("Доступ к просмотру анкеты кандидата")
public class AccessToViewCandidateQuestionnaireTest extends BaseTest {

    private static UserModel admin;
    private static UserModel user;
    private static String roleId;
    private static EditRoleRequestModel securityAccess;
    private static EditRoleRequestModel hrAccess;

    @BeforeAll
    @Step("Подготовка тестовых данных")
    static void setUp() {
        admin = userManager.createAdmin();
        roleId = userManager.createRole("лкк_просмотр");
        user = userManager.createUser(roleId);
        securityAccess = EditRoleRequestModel.builder()
                .record(roleId)
                .returnRecord(roleId)
                .lkkCandidateQuestionnairePermission(GlobalRolePermissions.AVAILABLE.getValue())
                .lkkCandidateQuestionnaireDetail(List.of(LKK_CANDIDATE_QUESTIONNAIRE.getValue()))
                .lkkCandidateQuestionnaireEdit(NOT_SELECTED.getValue())
                .lkkCandidateQuestionnaireAccessEdit(NOT_SELECTED.getValue())
                .build();
        hrAccess = EditRoleRequestModel.builder()
                .record(roleId)
                .returnRecord(roleId)
                .lkkCandidateQuestionnairePermission(GlobalRolePermissions.AVAILABLE.getValue())
                .lkkCandidateQuestionnaireDetail(List.of(LKK_CANDIDATE_QUESTIONNAIRE_HR.getValue()))
                .lkkCandidateQuestionnaireEdit(NOT_SELECTED.getValue())
                .lkkCandidateQuestionnaireAccessEdit(NOT_SELECTED.getValue())
                .build();
    }

    @AfterAll
    @Step("Удаление тестовых данных")
    static void cleanUp() {
        userManager.deleteRole(roleId);
        userManager.deleteUser(admin);
    }

    @Test
    @AllureId("1104")
    @DisplayName("ТК1. Доступ к просмотру \"Анкета СБ\"")
    public void accessToViewQuestionnaireSecurityService() {
        new Role(admin).editRole(roleId, securityAccess);
        openPage(user, HomePage.class)
                .openNavigationSidebar()
                .goToModule(BoardVerificationStagesPage.class)
                .clickSetting()
                .settingUpSecurity()
                .checkBoardVisible()
                .checkBoardName("Проверка кандидата СБ");
        openPage(BoardVerificationStagesSelectionPage.class)
                .checkTab("Проверка кандидата СБ", true)
                .checkTab("Проверка кандидата HR", false);
    }

    @Test
    @AllureId("1107")
    @DisplayName("ТК2. Доступ к просмотру \"Анкета HR\"")
    public void accessToViewQuestionnaireHR() {
        new Role(admin).editRole(roleId, hrAccess);
        openPage(user, HomePage.class)
                .openNavigationSidebar()
                .goToModule(BoardVerificationStagesSettingsPage.class)
                .settingUpHR()
                .checkBoardVisible()
                .checkBoardName("Проверка кандидата HR");
        openPage(BoardVerificationStagesSelectionPage.class)
                .checkTab("Проверка кандидата HR", true)
                .checkTab("Проверка кандидата СБ", false);
    }
}
