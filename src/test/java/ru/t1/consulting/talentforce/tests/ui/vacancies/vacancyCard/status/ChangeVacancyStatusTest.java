package ru.t1.consulting.talentforce.tests.ui.vacancies.vacancyCard.status;

import io.qameta.allure.*;
import org.junit.jupiter.api.*;
import ru.t1.consulting.talentforce.db.model.UserModel;
import ru.t1.consulting.talentforce.db.model.VacancyModel;
import ru.t1.consulting.talentforce.pages.administrationPanel.Administration.VacancySettingsPage;
import ru.t1.consulting.talentforce.pages.elements.tabs.vacancy.DescriptionTab;
import ru.t1.consulting.talentforce.pages.vacancies.VacancyViewPage;
import ru.t1.consulting.talentforce.tests.BaseTest;
import ru.t1.consulting.talentforce.utils.annotation.Priority;
import ru.t1.consulting.talentforce.utils.annotation.PriorityLevel;
import ru.t1.consulting.talentforce.utils.annotation.Ui;

import static ru.t1.consulting.talentforce.pages.elements.tabs.vacancy.DescriptionTab.DescriptionFields.COUNT_POSITION;
import static ru.t1.consulting.talentforce.pages.vacancies.VacancyViewPage.AdditionalAction.DELETE;
import static ru.t1.consulting.talentforce.pages.vacancies.VacancyViewPage.VacancyButton.ADDITIONAL_ACTION_BUTTON;
import static ru.t1.consulting.talentforce.steps.LoginSteps.openPage;
import static ru.t1.consulting.talentforce.testdata.entitiesManager.VacancyManager.VacancyStatus.*;
import static ru.t1.consulting.talentforce.utils.extentions.UiTestExtension.idRoleAutoRecruiter;

@Ui
@TmsLink("HRCRM-1275")
@Owner("slavrentev")
@Priority(PriorityLevel.VERY_HIGH)
@Epic("Вакансии")
@Feature("Карточка вакансии")
@DisplayName("Статус вакансии")
@Story("Изменение статуса вакансии")
public class ChangeVacancyStatusTest extends BaseTest {

    private VacancyModel vacancy;
    private UserModel user;
    private UserModel admin;
    private String vacancyStatusInactive;


    @BeforeEach
    @Step("Подготовка тестовых данных")
    public void setUp() {
        user = userManager.createUser(idRoleAutoRecruiter);
        admin = userManager.createAdmin();
        vacancyStatusInactive = sql.getSQLVacancies().getInactiveStatus();
    }

    @AfterEach
    @Step("Удаление тестовых данных")
    public void cleanUp() {
        userManager.deleteUser(user);
        userManager.deleteUser(admin);
        vacancyManager.deleteVacancy(vacancy);
    }

    @Test
    @AllureId("600")
    @Tag("Smoke")
    @DisplayName("ТК1. Вакансия в статусе \"Новая\"")
    public void vacancyStatusNew() {
        vacancy = vacancyManager.createVacancy(NEW, user, 0);
        openPage(user, VacancyViewPage.class, vacancy.getId())
                .clickButton(ADDITIONAL_ACTION_BUTTON, VacancyViewPage.class)
                .checkActionClickable(DELETE, true)
                .changeStatus(OPEN)
                .checkStatus(OPEN, true)
                .clickButton(ADDITIONAL_ACTION_BUTTON, VacancyViewPage.class)
                .checkActionVisible(DELETE, false);
    }

    @Test
    @AllureId("526")
    @Tag("Smoke")
    @DisplayName("ТК2. Вакансия в статусе \"Подбор окончен\"")
    public void vacancyStatusRecruitingOver() {
        vacancy = vacancyManager.createVacancy(RECRUITING_OVER, user, 0);
        openPage(user, VacancyViewPage.class, vacancy.getId())
                .checkStatus(RECRUITING_OVER, true)
                .changeStatus(OPEN)
                .checkStatus(OPEN, true)
                .goToTab(DescriptionTab.class)
                .checkValue(COUNT_POSITION, 1);
    }

    @Test
    @AllureId("527")
    @Tag("Smoke")
    @DisplayName("ТК3. Вакансия в статусе заблокированном для изменения")
    public void vacancyStatusBlockedForChanged() {
        String statusBlockedForChanged = openPage(admin, VacancySettingsPage.class).getSelectionCancelStatus().get(0);
        vacancy = vacancyManager.createVacancy(statusBlockedForChanged, user.getId(), 0);
        openPage(VacancyViewPage.class, vacancy.getId())
                .checkStatus(statusBlockedForChanged, false);
    }
}
