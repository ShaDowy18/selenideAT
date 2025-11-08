package ru.t1.consulting.talentforce.tests.ui.vacancies.vacancyCard;

import io.qameta.allure.*;
import org.junit.jupiter.api.*;
import ru.t1.consulting.talentforce.db.model.UserModel;
import ru.t1.consulting.talentforce.db.model.VacancyModel;
import ru.t1.consulting.talentforce.pages.vacancies.VacancyViewPage;
import ru.t1.consulting.talentforce.tests.BaseTest;
import ru.t1.consulting.talentforce.utils.annotation.Priority;
import ru.t1.consulting.talentforce.utils.annotation.PriorityLevel;
import ru.t1.consulting.talentforce.utils.annotation.Ui;

import java.util.List;

import static ru.t1.consulting.talentforce.pages.vacancies.VacancyViewPage.AdditionalAction.*;
import static ru.t1.consulting.talentforce.pages.vacancies.VacancyViewPage.VacancyButton.*;
import static ru.t1.consulting.talentforce.steps.LoginSteps.openPage;
import static ru.t1.consulting.talentforce.testdata.entitiesManager.VacancyManager.VacancyStatus.NEW;
import static ru.t1.consulting.talentforce.testdata.entitiesManager.VacancyManager.VacancyStatus.OPEN;

@Ui
@TmsLink("HRCRM-2136")
@Priority(PriorityLevel.VERY_HIGH)
@Epic("Вакансии")
@Feature("Карточка вакансии")
@DisplayName("Отображение информации ")
public class CheckElementsTest extends BaseTest {

    private final List<String> listTabs = List.of("Кандидаты", "Отклики", "Описание", "История", "Документы", "Комментарии", "Публикатор");
    private VacancyModel vacancy;
    private UserModel user;

    @BeforeEach
    @Step("Подготовка тестовых данных")
    void setUp() {
        user = userManager.createAdmin();
        vacancy = vacancyManager.createVacancy(user);
        vacancyManager.createPublication(vacancy, user.getId());
    }

    @AfterEach
    @Step("Удаление тестовых данных")
    void cleanUp() {
        userManager.deleteUser(user);
        vacancyManager.deleteVacancy(vacancy);
    }


    @Test
    @AllureId("637")
    @Tag("Smoke")
    @DisplayName("ТК. Отображение элементов в карточке вакансии")
    public void displayingElementsVacancyView() {
        openPage(user, VacancyViewPage.class, vacancy.getId())
//                .checkBreadCrumbs("Вакансии", vacancy.getName())
                .checkStatus(OPEN, true)
                .checkButtonClickable(ADDITIONAL_ACTION_BUTTON, true)
                .checkButtonClickable(ATTACH_CANDIDATE_BUTTON, true)
                .checkButtonClickable(EDIT_BUTTON, true)
                .checkButtonClickable(SELECTION_STAGE_BUTTON, true)
                .checkTabs(listTabs)
                .clickButton(ADDITIONAL_ACTION_BUTTON, VacancyViewPage.class)
                .checkActionClickable(OPEN_POSITION, true)
                .checkActionClickable(CANCEL_POSITION, true)
                .checkActionClickable(DUPLICATE, true)
                .checkActionClickable(SAVE_AS_TEMPLATE, true)
                .changeStatus(NEW)
                .clickButton(ADDITIONAL_ACTION_BUTTON, VacancyViewPage.class)
                .checkActionClickable(DELETE, true);
    }
}
