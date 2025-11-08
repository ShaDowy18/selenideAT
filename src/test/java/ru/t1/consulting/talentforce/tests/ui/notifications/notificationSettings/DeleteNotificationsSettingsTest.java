package ru.t1.consulting.talentforce.tests.ui.notifications.notificationSettings;

import io.qameta.allure.AllureId;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Owner;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import ru.t1.consulting.talentforce.db.model.UserModel;
import ru.t1.consulting.talentforce.db.model.VacancyModel;
import ru.t1.consulting.talentforce.pages.administrationPanel.Workflows.WorkflowDetailViewPage;
import ru.t1.consulting.talentforce.pages.notifications.NotificationSettingsPage;
import ru.t1.consulting.talentforce.pages.vacancies.VacancyViewPage;
import ru.t1.consulting.talentforce.tests.BaseTest;
import ru.t1.consulting.talentforce.utils.annotation.Priority;
import ru.t1.consulting.talentforce.utils.annotation.PriorityLevel;
import ru.t1.consulting.talentforce.utils.annotation.Ui;

import static ru.t1.consulting.talentforce.steps.LoginSteps.openPage;
import static ru.t1.consulting.talentforce.testdata.entitiesManager.VacancyManager.VacancyStatus.CANCELED;
import static ru.t1.consulting.talentforce.testdata.entitiesManager.VacancyManager.VacancyStatus.ON_PAUSE;

@Ui
@Owner("atsurupa")
@Priority(PriorityLevel.HIGH)
@Epic("Уведомления")
@Feature("Настройка")
@DisplayName("Настройка уведомлений")
public class DeleteNotificationsSettingsTest extends BaseTest {

    private final String vacancyOnPauseWorkflow = "АТ_Вакансия на паузе deleteTest";
    private final String vacancyCanceledWorkflow = "АТ_Вакансия отменена deleteTest";
    private final String vacancyCanceledTemplate = "АТ_Вакансия отменена deleteTest";
    private final String vacancyOnPauseTemplate = "АТ_Вакансия на паузе deleteTest";
    private UserModel admin;
    private UserModel user;
    private VacancyModel vacancy;
    private VacancyModel vacancy2;
    private String workflowId;

    @BeforeEach
    public void createTD() {
        admin = userManager.createAdmin();
        String vacancyCategory = "Вакансии";
        String vacancyCategoryId = sql.getNotificationCategoryID(vacancyCategory);
        String vacancyOnPauseTemplateId = sql.createNotificationTemplate(vacancyOnPauseTemplate, "vacancyOnPauseTemplate.txt");
        String vacancyCanceledTemplateId = sql.createNotificationTemplate(vacancyCanceledTemplate, "vacancyCanceledTemplate.txt");
        workflowId = workflowManager.createWorkFlowChangeVacancyStatus(vacancyOnPauseWorkflow, "На паузе", vacancyCategoryId,
                admin.getId(), vacancyOnPauseTemplateId);
        workflowManager.createWorkFlowChangeVacancyStatus(vacancyCanceledWorkflow, "Отменена", vacancyCategoryId,
                admin.getId(), vacancyCanceledTemplateId);
        user = userManager.createAdmin();
        vacancy = vacancyManager.createVacancy(user);
        vacancy2 = vacancyManager.createVacancy(user);
        openPage(user, VacancyViewPage.class, vacancy.getId()).changeStatus(ON_PAUSE);
        openPage(VacancyViewPage.class, vacancy2.getId()).changeStatus(CANCELED);
    }

    @AfterEach
    public void deleteTD() {
        userManager.deleteUser(user);
        vacancyManager.deleteVacancy(vacancy);
        vacancyManager.deleteVacancy(vacancy2);
        sql.deleteNotificationTemplate(vacancyCanceledTemplate);
        sql.deleteNotificationTemplate(vacancyOnPauseTemplate);
        workflowManager.deleteWorkFlow(vacancyOnPauseWorkflow);
        workflowManager.deleteWorkFlow(vacancyCanceledWorkflow);
        userManager.deleteUser(admin);
    }

    @Test
    @AllureId("27902")
    @DisplayName("ТК4. Удаление настройки при удалении процесса")
    public void deleteNotificationSetting() {
        openPage(NotificationSettingsPage.class)
                .checkNotificationSettingsCount(vacancyOnPauseWorkflow, true);
        openPage(WorkflowDetailViewPage.class, workflowId)
                .deleteWorkflow();
        openPage(NotificationSettingsPage.class)
                .checkNotificationSettingsCount(vacancyCanceledWorkflow, true)
                .checkNotificationSettingsCount(vacancyOnPauseWorkflow, false);
    }

}