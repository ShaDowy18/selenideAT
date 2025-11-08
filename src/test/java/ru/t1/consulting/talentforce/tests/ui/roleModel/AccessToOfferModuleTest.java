package ru.t1.consulting.talentforce.tests.ui.roleModel;

import io.qameta.allure.AllureId;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.TmsLink;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import ru.t1.consulting.talentforce.api.schema.role.request.EditRoleRequestModel;
import ru.t1.consulting.talentforce.api.schema.rolesPermissions.GlobalRolePermissions;
import ru.t1.consulting.talentforce.api.service.administration.Role;
import ru.t1.consulting.talentforce.api.service.candidate.CandidateVacancyApi;
import ru.t1.consulting.talentforce.db.model.CandidateModel;
import ru.t1.consulting.talentforce.db.model.UserModel;
import ru.t1.consulting.talentforce.db.model.VacancyModel;
import ru.t1.consulting.talentforce.pages.candidates.CandidateViewPage;
import ru.t1.consulting.talentforce.pages.elements.modalwindows.candidates.OfferModalWindow;
import ru.t1.consulting.talentforce.pages.elements.tabs.candidates.SelectionStageCandidateTab;
import ru.t1.consulting.talentforce.tests.BaseTest;
import ru.t1.consulting.talentforce.utils.annotation.Ui;

import static com.codeborne.selenide.Selenide.page;
import static io.qameta.allure.Allure.step;
import static ru.t1.consulting.talentforce.pages.elements.modalwindows.candidates.OfferModalWindow.OfferFormField.*;
import static ru.t1.consulting.talentforce.steps.LoginSteps.openPage;
import static ru.t1.consulting.talentforce.testdata.entitiesManager.CandidateManager.SelectionStage.OFFER;

@Ui
@TmsLink("HRCRM-13765")
@Epic("Ролевая модель")
@Feature("Доступы к модулю")
@DisplayName("Доступ к модулю Оффер")
public class AccessToOfferModuleTest extends BaseTest {

    private static UserModel admin;
    private static UserModel user;
    private static VacancyModel vacancy;
    private static CandidateModel candidate;
    private static String roleId;
    private static String salary;
    private static String workingHours;

    @BeforeAll
    public static void createTD() {
        admin = userManager.createAdmin();
        roleId = new Role(admin).saveRole("Access to offers");
        new Role(admin).editRole(roleId);
        user = userManager.createUser(roleId);
        candidate = candidateManager.createCandidate(user);
        vacancy = vacancyManager.createVacancy(user);
        new CandidateVacancyApi(user).addCandidateToVacancy(candidate.getId(), vacancy.getId());
        salary = "700 000";
        workingHours = "Гибкий график с продолжительностью 40 часов в неделю";
    }

    @AfterAll
    public static void cleanUp() {
        new Role(admin).deleteRole(roleId);
        userManager.deleteUser(admin);
        userManager.deleteUser(user);
        candidateManager.deleteCandidate(candidate.getId());
        vacancyManager.deleteVacancy(vacancy.getId());
    }

    @Test
    @AllureId("28674")
    @DisplayName("Доступ к модулю = Не установлено")
    public void notInstalled() {
        step("Изменение роли", () -> {
            EditRoleRequestModel recruiter = EditRoleRequestModel.builder()
                    .record(roleId)
                    .returnRecord(roleId)
                    .hrpacOffersPermission(GlobalRolePermissions.NOT_INSTALLED.getValue())
                    .build();
            new Role(admin).editRole(roleId, recruiter);
        });
        OfferModalWindow offerModalWindow = openPage(user, CandidateViewPage.class, candidate.getId())
                .openSelectionStagesPanel()
                .openStagesOnVacancy(vacancy)
                .goToStage(OFFER, OfferModalWindow.class);
        offerModalWindow.checkHeader("Перевод на этап оффер");
        offerModalWindow.checkLeftBlockText("Оффер: вывод формы");
        offerModalWindow
                .checkAlertMessageNoAccess();
    }

    @Test
    @AllureId("28675")
    @DisplayName("Доступ к модулю = Доступен")
    public void access() {
        new Role(admin).editRole(roleId);
        OfferModalWindow offerModalWindow = openPage(user, CandidateViewPage.class, candidate.getId())
                .openSelectionStagesPanel()
                .openStagesOnVacancy(vacancy)
                .goToStage(OFFER, OfferModalWindow.class);
        offerModalWindow.checkHeader("Перевод на этап оффер");
        offerModalWindow.checkLeftBlockText("Оффер: вывод формы");
        offerModalWindow
                .fillField(SALARY, salary)
                .fillField(WORKING_HOURS, workingHours)
                .clickSave();

        page(SelectionStageCandidateTab.StageBlock.class)
                .clickLinkAtStage(OFFER);

        new OfferModalWindow("Оффер: вывод формы")
                .checkValueOfField(SALARY, salary)
                .checkValueOfField(WORKING_HOURS, workingHours)
                .fillField(MIDDLE_NAME, "Автотестович")
                .fillField(LOCATION, "Гавайи")
                .clickButton("Сохранить");

        page(SelectionStageCandidateTab.StageBlock.class)
                .clickLinkAtStage(OFFER);

        new OfferModalWindow("Оффер: вывод формы")
                .checkValueOfField(SALARY, salary)
                .checkValueOfField(WORKING_HOURS, workingHours)
                .checkValueOfField(MIDDLE_NAME, "Автотестович")
                .checkValueOfField(LOCATION, "Гавайи");
    }

    @Test
    @AllureId("28676")
    @DisplayName("Доступ к модулю = Заблокирован")
    public void blocked() {
        step("Изменение роли", () -> {
            EditRoleRequestModel recruiter = EditRoleRequestModel.builder()
                    .record(roleId)
                    .returnRecord(roleId)
                    .hrpacOffersPermission(GlobalRolePermissions.BLOCKED.getValue())
                    .build();
            new Role(admin).editRole(roleId, recruiter);
        });
        OfferModalWindow offerModalWindow = openPage(user, CandidateViewPage.class, candidate.getId())
                .openSelectionStagesPanel()
                .openStagesOnVacancy(vacancy)
                .goToStage(OFFER, OfferModalWindow.class);
        offerModalWindow.checkHeader("Перевод на этап оффер");
        offerModalWindow.checkLeftBlockText("Оффер: вывод формы");
        offerModalWindow
                .checkAlertMessageNoAccess();
    }
}
