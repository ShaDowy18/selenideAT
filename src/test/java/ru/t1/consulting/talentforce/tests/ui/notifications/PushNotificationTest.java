package ru.t1.consulting.talentforce.tests.ui.notifications;

import io.qameta.allure.AllureId;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Owner;
import org.junit.jupiter.api.*;
import ru.t1.consulting.talentforce.db.model.UserModel;
import ru.t1.consulting.talentforce.db.model.VacancyModel;
import ru.t1.consulting.talentforce.pages.elements.Notification;
import ru.t1.consulting.talentforce.pages.notifications.NotificationsPage;
import ru.t1.consulting.talentforce.pages.vacancies.VacancyViewPage;
import ru.t1.consulting.talentforce.tests.BaseTest;
import ru.t1.consulting.talentforce.utils.annotation.Priority;
import ru.t1.consulting.talentforce.utils.annotation.PriorityLevel;
import ru.t1.consulting.talentforce.utils.annotation.Ui;
import ru.t1.consulting.talentforce.utils.extentions.UiTestExtension;

import static com.codeborne.selenide.Selenide.page;
import static ru.t1.consulting.talentforce.steps.LoginSteps.openPage;
import static ru.t1.consulting.talentforce.testdata.entitiesManager.VacancyManager.VacancyStatus.CANCELED;

@Ui
@Priority(PriorityLevel.HIGH)
@Owner("atsurupa")
@Epic("Уведомления")
@Feature("Получение уведомлений")
@DisplayName("Пуш уведомления")
public class PushNotificationTest extends BaseTest {

    private static final String vacancyCanceledWorkflow = "АТ_Вакансия отменена push";
    private static final String vacancyCanceledTemplate = "АТ_Вакансия отменена push";
    private static UserModel user;
    private static UserModel admin;
    private VacancyModel vacancy;

    @BeforeAll
    static void init() {
        user = userManager.createUser(UiTestExtension.idRoleAutoRecruiter);
        admin = userManager.createAdmin();
        String vacancyCategoryId = sql.getNotificationCategoryID("Вакансии");
//        String vacancyCanceledTemplateId = "b9787a3d-41e3-b1f1-9ab9-658d33fb4e5e";
        String vacancyCanceledTemplateId = sql.createNotificationTemplate(vacancyCanceledTemplate, "vacancyCanceledTemplate.txt", "-push");

        workflowManager.createWorkFlowChangeVacancyStatus(vacancyCanceledWorkflow, "Отменена", vacancyCategoryId,
                admin.getId(), vacancyCanceledTemplateId);
    }

    @AfterAll
    static void clean() {
        userManager.deleteUser(user);
        sql.deleteNotificationTemplate(vacancyCanceledTemplate);
        workflowManager.deleteWorkFlow(vacancyCanceledWorkflow);
        userManager.deleteUser(admin);
    }

    @BeforeEach
    public void createTD() {
        vacancy = vacancyManager.createVacancy(user);
        openPage(user, VacancyViewPage.class, vacancy.getId());
    }

    @AfterEach
    public void deleteTD() {
        vacancyManager.deleteVacancy(vacancy);
    }

    @Test
    @Tag("Smoke")
    @AllureId("27852")
    @DisplayName("ТК1. Проверка push-уведомления")
    public void checkPushNotification() {
        page(VacancyViewPage.class)
                .changeStatus(CANCELED);
        new Notification("АТ_Вакансия-push")
                .checkVisible(true)
                .checkNotification("АТ_Вакансия-push " + vacancy.getName() + " отменена")
                .closeNotification()
                .checkVisible(false);
        openPage(NotificationsPage.class)
                .getNotification(1)
                .checkReadOfNotification(false);
    }

    @Test
    @AllureId("27853")
    @DisplayName("ТК2. Отметить сообщение как прочитанное")
    public void markNotificationAsRead() {
        page(VacancyViewPage.class)
                .changeStatus(CANCELED);
        new Notification("АТ_Вакансия-push")
                .checkVisible(true)
                .checkNotification("АТ_Вакансия-push " + vacancy.getName() + " отменена")
                .readNotification()
                .checkVisible(false);
        openPage(NotificationsPage.class)
                .getNotification(1)
                .checkReadOfNotification(true);
    }

    @Test
    @AllureId("27855")
    @DisplayName("ТК3. Переход по гиперссылкам уведомлений")
    public void goToLinkFromNotification() {
        page(VacancyViewPage.class)
                .changeStatus(CANCELED);
        new Notification("АТ_Вакансия-push")
                .checkVisible(true)
                .checkNotification("АТ_Вакансия-push " + vacancy.getName() + " отменена")
                .goToLink(vacancy.getName());
        page(VacancyViewPage.class)
                .checkNameVacancy(vacancy.getName());


    }


}
