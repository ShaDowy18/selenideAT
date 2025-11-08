package ru.t1.consulting.talentforce.tests.ui.vacancies.vacancyCard.additionalActions;

import io.qameta.allure.*;
import org.junit.jupiter.api.*;
import ru.t1.consulting.talentforce.api.service.candidate.CandidateVacancyApi;
import ru.t1.consulting.talentforce.db.model.UserModel;
import ru.t1.consulting.talentforce.db.model.VacancyModel;
import ru.t1.consulting.talentforce.pages.elements.modalwindows.ModalWindow;
import ru.t1.consulting.talentforce.pages.vacancies.VacancyPage;
import ru.t1.consulting.talentforce.pages.vacancies.VacancyViewPage;
import ru.t1.consulting.talentforce.tests.BaseTest;
import ru.t1.consulting.talentforce.utils.annotation.Priority;
import ru.t1.consulting.talentforce.utils.annotation.PriorityLevel;
import ru.t1.consulting.talentforce.utils.annotation.Ui;
import ru.t1.consulting.talentforce.utils.extentions.UiTestExtension;

import static com.codeborne.selenide.Selenide.page;
import static org.assertj.core.api.Assertions.assertThat;
import static ru.t1.consulting.talentforce.pages.vacancies.VacancyViewPage.AdditionalAction.DELETE;
import static ru.t1.consulting.talentforce.pages.vacancies.VacancyViewPage.VacancyButton.ADDITIONAL_ACTION_BUTTON;
import static ru.t1.consulting.talentforce.steps.LoginSteps.openPage;
import static ru.t1.consulting.talentforce.testdata.entitiesManager.VacancyManager.VacancyStatus.NEW;
import static ru.t1.consulting.talentforce.testdata.entitiesManager.VacancyManager.VacancyStatus.OPEN;

@Ui
@Owner("slavrentev")
@TmsLink("HRCRM-2138")
@Priority(PriorityLevel.MEDIUM)
@Epic("Вакансии")
@Feature("Карточка вакансии")
@DisplayName("Дополнительные действия")
@Story("Удаление вакансии")
public class DeleteVacancyTest extends BaseTest {

    private VacancyModel vacancyNew;
    private UserModel user;
    private VacancyModel vacancyNotNew;

    @BeforeEach
    @Step("Подготовка тестовых данных")
    public void setUp() {
        user = userManager.createUser(UiTestExtension.idRoleAutoRecruiter);
        vacancyNew = vacancyManager.createVacancy(NEW);
        vacancyNotNew = vacancyManager.createVacancy(OPEN);
    }

    @AfterEach
    @Step("Удаление тестовых данных")
    public void cleanUp() {
        userManager.deleteUser(user);
        vacancyManager.deleteVacancy(vacancyNew);
        vacancyManager.deleteVacancy(vacancyNotNew);
    }

    @Test
    @AllureId("639")
    @Tag("Smoke")
    @DisplayName("ТК1. Нет привязанных кандидатов, статус = \"Новая\"")
    public void vacancyStatusNewWithoutCandidates() {
        openPage(user, VacancyViewPage.class, vacancyNew.getId())
                .selectAction(DELETE, ModalWindow.class)
                .clickButton("Ок");
        page(VacancyPage.class).checkHeader();
        assertThat(sql.getSQLVacancies().getVacancyByID(vacancyNew.getId()).isDeleted())
                .as("Проверка удаления вакансии").isTrue();
    }

    @Test
    @AllureId("550")
    @DisplayName("ТК2. К вакансии привязан кандидат, статус = \"Новая\"")
    public void vacancyStatusNewWithCandidates() {
        new CandidateVacancyApi(user).addCandidateToVacancy(candidateManager.createCandidate().getId(), vacancyNew.getId());
        openPage(user, VacancyViewPage.class, vacancyNew.getId())
                .clickButton(ADDITIONAL_ACTION_BUTTON, VacancyViewPage.class)
                .checkActionVisible(DELETE, false);

    }

    @Test
    @AllureId("549")
    @DisplayName("ТК3. Нет привязанных кандидатов, статус != \"Новая\"")
    public void vacancyStatusNotNewWithoutCandidates() {
        openPage(user, VacancyViewPage.class, vacancyNotNew.getId())
                .clickButton(ADDITIONAL_ACTION_BUTTON, VacancyViewPage.class)
                .checkActionVisible(DELETE, false);
    }
}