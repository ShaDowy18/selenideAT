package ru.t1.consulting.talentforce.tests.ui.roleModel.rightsForDuplication;

import io.qameta.allure.*;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import ru.t1.consulting.talentforce.api.schema.role.request.EditRoleRequestModel;
import ru.t1.consulting.talentforce.api.service.administration.Role;
import ru.t1.consulting.talentforce.db.model.UserModel;
import ru.t1.consulting.talentforce.pages.candidates.CandidatePage;
import ru.t1.consulting.talentforce.tests.BaseTest;
import ru.t1.consulting.talentforce.utils.annotation.Ui;

import static io.qameta.allure.Allure.step;
import static ru.t1.consulting.talentforce.api.schema.rolesPermissions.GlobalRolePermissions.AVAILABLE;
import static ru.t1.consulting.talentforce.api.schema.rolesPermissions.GlobalRolePermissions.BLOCKED;
import static ru.t1.consulting.talentforce.steps.LoginSteps.openPage;

@Ui
@Owner("svfedorov")
@TmsLink("HRCRM-13788")
@Epic("Ролевая модель")
@Feature("Доступы к модулю")
@DisplayName("Доступ к Дедубликации")
@Story("Отображение модуля")
public class DuplicationModuleTest extends BaseTest {

    private UserModel admin;
    private UserModel user;
    private String roleId;

    @BeforeEach
    public void createTD() {
        admin = userManager.createAdmin();
        user = userManager.createUser();
        roleId = new Role(admin).saveRole("Access to duplicates");
        new Role(admin).commonRole(roleId);
        userManager.setRole(user, roleId);
    }

    @AfterEach
    public void deleteUser() {
        userManager.deleteRole(roleId);
        userManager.deleteUser(user);
        userManager.deleteUser(admin);
    }

    @Test
    @AllureId("27779")
    @DisplayName("ТК1. Доступ к модулю Найденные дубли кандидатов.")
    public void accessToDuplicateModule() {
        step("Настройка Роли для видимости дублей", () ->
                new Role(admin).editRole(roleId,
                        EditRoleRequestModel.builder()
                                .record(roleId)
                                .returnRecord(roleId)
                                .hrpacCandidatesDuplicatesPermission(AVAILABLE.getValue())
                                .hrpacCandidatesPermission(AVAILABLE.getValue())
                                .build()));
        step("Проверка видимости дублей", () ->
                openPage(user, CandidatePage.class)
                        .checkDuplicatesButton(true)
                        .openDuplicatesOfCandidates()
                        .checkHeader());
    }

    @Test
    @AllureId("28110")
    @DisplayName("ТК2. Отсутствие доступа к модулю Найденные дубли кандидатов.")
    public void absenceOfAccessToDuplicateModule() {
        step("Настройка Роли для запрета видимости дублей", () ->
                new Role(admin).editRole(roleId,
                        EditRoleRequestModel.builder()
                                .record(roleId)
                                .returnRecord(roleId)
                                .hrpacCandidatesDuplicatesPermission(BLOCKED.getValue())
                                .hrpacCandidatesPermission(AVAILABLE.getValue())
                                .build()));
        step("Проверка видимости кнопки дублей", () ->
                openPage(user, CandidatePage.class)
                        .checkDuplicatesButton(false));
    }
}
