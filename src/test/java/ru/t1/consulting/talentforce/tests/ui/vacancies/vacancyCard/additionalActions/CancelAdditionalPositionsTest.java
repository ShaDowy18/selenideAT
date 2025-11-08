package ru.t1.consulting.talentforce.tests.ui.vacancies.vacancyCard.additionalActions;

import io.qameta.allure.*;
import org.junit.jupiter.api.*;
import ru.t1.consulting.talentforce.db.model.UserModel;
import ru.t1.consulting.talentforce.db.model.VacancyModel;
import ru.t1.consulting.talentforce.pages.elements.modalwindows.vacancy.EditPositionModalWindow;
import ru.t1.consulting.talentforce.pages.elements.tabs.vacancy.DescriptionTab;
import ru.t1.consulting.talentforce.pages.vacancies.VacancyViewPage;
import ru.t1.consulting.talentforce.tests.BaseTest;
import ru.t1.consulting.talentforce.utils.annotation.Priority;
import ru.t1.consulting.talentforce.utils.annotation.PriorityLevel;
import ru.t1.consulting.talentforce.utils.annotation.Ui;
import ru.t1.consulting.talentforce.utils.extentions.UiTestExtension;

import static com.codeborne.selenide.Selenide.page;
import static ru.t1.consulting.talentforce.pages.vacancies.VacancyViewPage.AdditionalAction.CANCEL_POSITION;
import static ru.t1.consulting.talentforce.pages.vacancies.VacancyViewPage.VacancyButton.ADDITIONAL_ACTION_BUTTON;
import static ru.t1.consulting.talentforce.steps.LoginSteps.openPage;
import static ru.t1.consulting.talentforce.testdata.entitiesManager.VacancyManager.VacancyStatus.OPEN;

@Ui
@TmsLink("HRCRM-1675")
@Priority(PriorityLevel.HIGH)
@Epic("Вакансии")
@Feature("Карточка вакансии")
@DisplayName("Дополнительные действия")
@Story("Отмена позиций")
public class CancelAdditionalPositionsTest extends BaseTest {

    private final int cancelPositionNumber = gtd.getValueX();
    private VacancyModel vacancy;
    private UserModel user;
    private String vacancyStatusInactive;


    @BeforeEach
    @Step("Подготовка тестовых данных")
    public void prepareTD() {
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
    @AllureId("611")
    @Tag("Smoke")
    @DisplayName("ТК1. Вакансия в активном статусе (открыта)")
    public void vacancyStatusOpen() {
        vacancy = vacancyManager.createVacancy(OPEN, 10);
        openPage(user, VacancyViewPage.class, vacancy.getId())
                .checkStatus(OPEN, true)
                .clickButton(ADDITIONAL_ACTION_BUTTON, VacancyViewPage.class)
                .checkActionClickable(CANCEL_POSITION, true)
                .goToTab(DescriptionTab.class)
                .checkValue(DescriptionTab.DescriptionFields.COUNT_POSITION, vacancy.getAmount());
        page(VacancyViewPage.class)
                .selectAction(CANCEL_POSITION, EditPositionModalWindow.class)
                .inputCount(cancelPositionNumber)
                .clickButton("Ок");
        page(VacancyViewPage.class).goToTab(DescriptionTab.class)
                .checkValue(DescriptionTab.DescriptionFields.COUNT_POSITION, vacancy.getAmount() - cancelPositionNumber);
    }

    @Test
    @AllureId("541")
    @DisplayName("ТК2. Вакансия в неактивном статусе (не открыта)")
    public void vacancyStatusNotOpen() {
        vacancy = vacancyManager.createVacancy(vacancyStatusInactive, user.getId(), 1);
        openPage(user, VacancyViewPage.class, vacancy.getId())
                .clickButton(ADDITIONAL_ACTION_BUTTON, VacancyViewPage.class)
                .checkActionVisible(CANCEL_POSITION, false);
    }

}
