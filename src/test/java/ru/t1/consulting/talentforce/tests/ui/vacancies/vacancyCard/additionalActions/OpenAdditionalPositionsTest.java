package ru.t1.consulting.talentforce.tests.ui.vacancies.vacancyCard.additionalActions;

import io.qameta.allure.*;
import org.junit.jupiter.api.*;
import ru.t1.consulting.talentforce.db.model.UserModel;
import ru.t1.consulting.talentforce.db.model.VacancyModel;
import ru.t1.consulting.talentforce.pages.elements.modalwindows.vacancy.EditPositionModalWindow;
import ru.t1.consulting.talentforce.pages.elements.tabs.vacancy.DescriptionTab;
import ru.t1.consulting.talentforce.pages.vacancies.VacancyViewPage;
import ru.t1.consulting.talentforce.testdata.entitiesManager.VacancyManager.VacancyStatus;
import ru.t1.consulting.talentforce.tests.BaseTest;
import ru.t1.consulting.talentforce.utils.annotation.Priority;
import ru.t1.consulting.talentforce.utils.annotation.PriorityLevel;
import ru.t1.consulting.talentforce.utils.annotation.Ui;
import ru.t1.consulting.talentforce.utils.extentions.UiTestExtension;

import static com.codeborne.selenide.Selenide.page;
import static ru.t1.consulting.talentforce.pages.vacancies.VacancyViewPage.AdditionalAction.OPEN_POSITION;
import static ru.t1.consulting.talentforce.pages.vacancies.VacancyViewPage.VacancyButton.ADDITIONAL_ACTION_BUTTON;
import static ru.t1.consulting.talentforce.steps.LoginSteps.openPage;

@Ui
@TmsLink("HRCRM-1674")
@Priority(PriorityLevel.HIGH)
@Epic("Вакансии")
@Feature("Карточка вакансии")
@DisplayName("Дополнительные действия")
@Story("Открытие позиций")
public class OpenAdditionalPositionsTest extends BaseTest {

    private final int addPositionNumber = gtd.getValueX();
    private VacancyModel vacancy;
    private UserModel user;
    private String vacancyStatusInactive;

    @BeforeEach
    @Step("Подготовка тестовых данных")
    public void setUp() {
        user = userManager.createUser(UiTestExtension.idRoleAutoRecruiter);
        vacancyStatusInactive = sql.getSQLVacancies().getInactiveStatus();
    }

    @AfterEach
    @Step("Удаление тестовых данных")
    public void cleanUp() {
        vacancyManager.deleteVacancy(vacancy);
        userManager.deleteUser(user);
    }

    @Test
    @AllureId("610")
    @Tag("Smoke")
    @DisplayName("ТК1. Вакансия в активном статусе (открыта)")
    public void vacancyStatusOpen() {
        vacancy = vacancyManager.createVacancy();
        openPage(user, VacancyViewPage.class, vacancy.getId())
                .checkStatus(VacancyStatus.OPEN, true)
                .clickButton(ADDITIONAL_ACTION_BUTTON, VacancyViewPage.class)
                .checkActionClickable(OPEN_POSITION, true)
                .goToTab(DescriptionTab.class)
                .checkValue(DescriptionTab.DescriptionFields.COUNT_POSITION, vacancy.getAmount());
        page(VacancyViewPage.class)
                .selectAction(OPEN_POSITION, EditPositionModalWindow.class)
                .inputCount(addPositionNumber)
                .clickButton("Ок");
        page(VacancyViewPage.class)
                .goToTab(DescriptionTab.class)
                .checkValue(DescriptionTab.DescriptionFields.COUNT_POSITION, vacancy.getAmount() + addPositionNumber);
    }

    @Test
    @AllureId("524")
    @DisplayName("ТК2. Вакансия в неактивном статусе (не открыта)")
    public void vacancyStatusInactive() {
        vacancy = vacancyManager.createVacancy(vacancyStatusInactive, user.getId(), 1);
        openPage(user, VacancyViewPage.class, vacancy.getId())
                .clickButton(ADDITIONAL_ACTION_BUTTON, VacancyViewPage.class)
                .checkActionVisible(OPEN_POSITION, false);
    }
}
