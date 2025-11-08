package ru.t1.consulting.talentforce.tests.ui.notifications.notificationSettings;

import com.codeborne.selenide.Selenide;
import io.qameta.allure.AllureId;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Owner;
import org.junit.jupiter.api.*;
import ru.t1.consulting.talentforce.api.service.candidate.CandidateVacancyApi;
import ru.t1.consulting.talentforce.db.model.CandidateModel;
import ru.t1.consulting.talentforce.db.model.UserModel;
import ru.t1.consulting.talentforce.db.model.VacancyModel;
import ru.t1.consulting.talentforce.pages.BasePage;
import ru.t1.consulting.talentforce.pages.administrationPanel.References.selectionStages.NotificationTemplatesPage;
import ru.t1.consulting.talentforce.pages.candidates.CandidateViewPage;
import ru.t1.consulting.talentforce.pages.elements.tabs.candidates.SelectionStageCandidateTab;
import ru.t1.consulting.talentforce.pages.notifications.NotificationSettingsPage;
import ru.t1.consulting.talentforce.pages.vacancies.VacancyViewPage;
import ru.t1.consulting.talentforce.tests.BaseTest;
import ru.t1.consulting.talentforce.utils.annotation.Priority;
import ru.t1.consulting.talentforce.utils.annotation.PriorityLevel;
import ru.t1.consulting.talentforce.utils.annotation.Ui;
import ru.t1.consulting.talentforce.utils.extentions.UiTestExtension;

import static com.codeborne.selenide.Selenide.page;
import static com.codeborne.selenide.Selenide.refresh;
import static io.qameta.allure.Allure.step;
import static org.junit.jupiter.api.TestInstance.Lifecycle.PER_CLASS;
import static ru.t1.consulting.talentforce.pages.notifications.NotificationSettingsPage.CategoryBlock.SwitcherName.MAIL;
import static ru.t1.consulting.talentforce.pages.notifications.NotificationSettingsPage.CategoryBlock.SwitcherName.SYSTEM;
import static ru.t1.consulting.talentforce.steps.LoginSteps.openPage;
import static ru.t1.consulting.talentforce.testdata.entitiesManager.CandidateManager.SelectionStage.OFFER;
import static ru.t1.consulting.talentforce.testdata.entitiesManager.CandidateManager.SelectionStage.SECURITY_SERVICE;
import static ru.t1.consulting.talentforce.testdata.entitiesManager.VacancyManager.VacancyStatus.CANCELED;
import static ru.t1.consulting.talentforce.testdata.entitiesManager.VacancyManager.VacancyStatus.ON_PAUSE;

@Ui
@Owner("atsurupa")
@Priority(PriorityLevel.HIGH)
@Epic("Уведомления")
@Feature("Настройка")
@DisplayName("Настройка уведомлений")
@TestInstance(PER_CLASS)
public class NotificationsSettingsPageTest extends BaseTest {

    private final String stageWorkflow = "АТ_Перевод кандидата на этап СБ";
    private final String vacancyOnPauseWorkflow = "АТ_Вакансия на паузе";
    private final String vacancyCanceledWorkflow = "АТ_Вакансия отменена";
    private final String ssStageTemplate = "АТ_Кандидат на этапе СБ";
    private final String vacancyCanceledTemplate = "АТ_Вакансия отменена";
    private final String vacancyOnPauseTemplate = "АТ_Вакансия на паузе";
    private final String vacancyCategory = "Вакансии";
    private final String candidateCategory = "Кандидаты";
    private UserModel admin;
    private UserModel user;
    private CandidateModel candidate;
    private VacancyModel vacancy;
    private VacancyModel vacancy2;

    @BeforeAll
    public void CreateWorkflow() {
        admin = userManager.createAdmin();
        String candidateCategoryId = sql.getNotificationCategoryID(candidateCategory);
        String vacancyCategoryId = sql.getNotificationCategoryID(vacancyCategory);
        String stageTemplateId = sql.createNotificationTemplate(ssStageTemplate, "transferToSsStageTemplate.txt");
        String vacancyOnPauseTemplateId = sql.createNotificationTemplate(vacancyOnPauseTemplate, "vacancyOnPauseTemplate.txt");
        String vacancyCanceledTemplateId = sql.createNotificationTemplate(vacancyCanceledTemplate, "vacancyCanceledTemplate.txt");
        openPage(admin, NotificationTemplatesPage.class, stageTemplateId).clickSave();
        openPage(NotificationTemplatesPage.class, vacancyOnPauseTemplateId).clickSave();
        openPage(NotificationTemplatesPage.class, vacancyCanceledTemplateId).clickSave();
        Selenide.closeWebDriver();
        workflowManager.createWorkFlowTransferToSsStage(stageWorkflow, candidateCategoryId, admin.getId(), stageTemplateId);
        workflowManager.createWorkFlowChangeVacancyStatus(vacancyOnPauseWorkflow, "На паузе", vacancyCategoryId,
                admin.getId(), vacancyOnPauseTemplateId);
        workflowManager.createWorkFlowChangeVacancyStatus(vacancyCanceledWorkflow, "Отменена", vacancyCategoryId,
                admin.getId(), vacancyCanceledTemplateId);
    }

    @BeforeEach
    public void createTD() {
        user = userManager.createUser(UiTestExtension.idRoleAutoRecruiter);
        candidate = candidateManager.createCandidate(user);
        vacancy = vacancyManager.createVacancy(user);
        new CandidateVacancyApi(user).addCandidateToVacancy(candidate.getId(), vacancy.getId());
        candidateManager.setStage(candidate, vacancy, OFFER);
        vacancy2 = vacancyManager.createVacancy(user);
        openPage(user, CandidateViewPage.class, candidate.getId())
                .openSelectionStagesPanel()
                .openStagesOnVacancy(vacancy)
                .goToStage(SECURITY_SERVICE, SelectionStageCandidateTab.StageBlock.class)
                .checkCurrentStage(SECURITY_SERVICE);
        openPage(VacancyViewPage.class, vacancy.getId()).changeStatus(ON_PAUSE);
        openPage(VacancyViewPage.class, vacancy2.getId()).changeStatus(CANCELED);
    }

    @AfterEach
    public void deleteTD() {
        userManager.deleteUser(user);
        candidateManager.deleteCandidate(candidate);
        vacancyManager.deleteVacancy(vacancy);
        vacancyManager.deleteVacancy(vacancy2);
    }

    @AfterAll
    public void deleteWorkFlow() {
        sql.deleteNotificationTemplate(ssStageTemplate);
        sql.deleteNotificationTemplate(vacancyCanceledTemplate);
        sql.deleteNotificationTemplate(vacancyOnPauseTemplate);
        workflowManager.deleteWorkFlow(stageWorkflow);
        workflowManager.deleteWorkFlow(vacancyOnPauseWorkflow);
        workflowManager.deleteWorkFlow(vacancyCanceledWorkflow);
        userManager.deleteUser(admin);
    }

    @Test
    @AllureId("27851")
    @DisplayName("ТК2. Отображение элементов страницы Настройки уведомлений")
    public void checkNotificationSettings() {
        openPage(NotificationSettingsPage.class)
                .checkBreadCrumbs(BasePage.PageItems.NOTIFICATION, "Настройки уведомлений")
                .checkMessageBelowBreadCrumbs("События об изменениях статуса кандидатов, вакансий, новых комментариях");
        page(NotificationSettingsPage.class)
                .checkButton("Включить все", true)
                .checkButton("Отключить все", true);
        refresh();
        page(NotificationSettingsPage.class)
                .getCategoryBlock(vacancyCategory)
                .checkCategoryArea()
                .checkNotificationSettings(vacancyOnPauseWorkflow)
                .checkNotificationSettings(vacancyCanceledWorkflow);
        page(NotificationSettingsPage.class)
                .getCategoryBlock(candidateCategory)
                .checkCategoryArea()
                .checkNotificationSettings(stageWorkflow);
    }

    @Test
    @AllureId("27849")
    @DisplayName("ТК3. Изменение настроек уведомлений")
    public void checkSwitchers() {
        step("Деактивировать свитчер \"Внутри системы\" для одного типа уведомлений", () -> {
            openPage(NotificationSettingsPage.class)
                    .getCategoryBlock(candidateCategory)
                    .setSwitcher(stageWorkflow, SYSTEM, false);
            step("Свитчер \"Внутри системы\" для уведомления не активен. Для остальных уведомлений и " +
                    "типов уведомлений (\"Уведомление на почту\") свитчеры остались активными.", () -> {
                refresh();
                page(NotificationSettingsPage.class)
                        .getCategoryBlock(candidateCategory)
                        .checkSwitcher(stageWorkflow, SYSTEM, false)
                        .checkSwitcher(stageWorkflow, MAIL, true);
                refresh();
                page(NotificationSettingsPage.class).getCategoryBlock(vacancyCategory)
                        .checkSwitcher(vacancyCanceledWorkflow, SYSTEM, true)
                        .checkSwitcher(vacancyCanceledWorkflow, MAIL, true)
                        .checkSwitcher(vacancyOnPauseWorkflow, SYSTEM, true)
                        .checkSwitcher(vacancyOnPauseWorkflow, MAIL, true);
            });
        });
        step("Нажать кнопку \"Отключить все\" в категории, где больше одного типа уведомлений (Вакансии)", () -> {
            page(NotificationSettingsPage.class)
                    .getCategoryBlock(vacancyCategory)
                    .setAllSwitchers(false);
            step("Проверить, что все настройки уведомлений в этой категории стали не активными (в других не изменились)", () -> {
                page(NotificationSettingsPage.class)
                        .getCategoryBlock(vacancyCategory)
                        .checkSwitcher(vacancyCanceledWorkflow, SYSTEM, false)
                        .checkSwitcher(vacancyCanceledWorkflow, MAIL, false)
                        .checkSwitcher(vacancyOnPauseWorkflow, SYSTEM, false)
                        .checkSwitcher(vacancyOnPauseWorkflow, MAIL, false);
                page(NotificationSettingsPage.class)
                        .getCategoryBlock(candidateCategory)
                        .checkSwitcher(stageWorkflow, SYSTEM, false)
                        .checkSwitcher(stageWorkflow, MAIL, true);
            });
        });
        step("Нажать на кнопку Включить все для всех типов и категорий уведомлений (в шапке страницы)", () -> {
            page(NotificationSettingsPage.class)
                    .setAllSwitchers(true);
            step("Все свитчеры во всех категориях стали активными", () -> {
                page(NotificationSettingsPage.class)
                        .getCategoryBlock(vacancyCategory)
                        .checkSwitcher(vacancyCanceledWorkflow, SYSTEM, true)
                        .checkSwitcher(vacancyCanceledWorkflow, MAIL, true)
                        .checkSwitcher(vacancyOnPauseWorkflow, SYSTEM, true)
                        .checkSwitcher(vacancyOnPauseWorkflow, MAIL, true);
                page(NotificationSettingsPage.class)
                        .getCategoryBlock(candidateCategory)
                        .checkSwitcher(stageWorkflow, SYSTEM, true)
                        .checkSwitcher(stageWorkflow, MAIL, true);
            });
        });
    }
}