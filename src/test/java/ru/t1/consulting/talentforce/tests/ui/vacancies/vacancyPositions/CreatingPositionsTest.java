package ru.t1.consulting.talentforce.tests.ui.vacancies.vacancyPositions;

import com.codeborne.selenide.Selenide;
import io.qameta.allure.*;
import org.assertj.core.api.SoftAssertions;
import org.junit.jupiter.api.*;
import ru.t1.consulting.talentforce.db.model.UserModel;
import ru.t1.consulting.talentforce.db.model.VacancyModel;
import ru.t1.consulting.talentforce.pages.elements.modalwindows.vacancy.EditPositionModalWindow;
import ru.t1.consulting.talentforce.pages.elements.tabs.vacancy.DescriptionTab;
import ru.t1.consulting.talentforce.pages.vacancies.VacancyEditPage;
import ru.t1.consulting.talentforce.pages.vacancies.VacancyViewPage;
import ru.t1.consulting.talentforce.tests.BaseTest;
import ru.t1.consulting.talentforce.utils.annotation.Priority;
import ru.t1.consulting.talentforce.utils.annotation.PriorityLevel;
import ru.t1.consulting.talentforce.utils.annotation.Ui;

import java.util.List;

import static com.codeborne.selenide.Selenide.page;
import static io.qameta.allure.Allure.step;
import static org.assertj.core.api.Assertions.assertThat;
import static ru.t1.consulting.talentforce.pages.elements.tabs.vacancy.DescriptionTab.DescriptionFields.COUNT_POSITION;
import static ru.t1.consulting.talentforce.pages.vacancies.VacancyViewPage.AdditionalAction.OPEN_POSITION;
import static ru.t1.consulting.talentforce.steps.LoginSteps.openPage;
import static ru.t1.consulting.talentforce.testdata.entitiesManager.VacancyManager.VacancyStatus.NEW;
import static ru.t1.consulting.talentforce.testdata.entitiesManager.VacancyManager.VacancyStatus.OPEN;
import static ru.t1.consulting.talentforce.utils.extentions.UiTestExtension.idRoleAutoRecruiter;

@Ui
@Owner("slavrentev")
@TmsLink("HRCRM-7023")
@Priority(PriorityLevel.HIGH)
@Epic("Вакансии")
@Feature("Позиции по вакансии")
@DisplayName("Проверка создания позиций")
public class CreatingPositionsTest extends BaseTest {

    private final int number = sql.getSQLVacancies().getTotalVacancyCount() + 1;
    private VacancyModel vacancy;
    private String title;
    private String stageTemplate;
    private String location;
    private String userFio;
    private UserModel user;


    @BeforeEach
    @Step("Подготовка тестовых данных")
    public void setUp() {
        user = userManager.createUser(idRoleAutoRecruiter);
    }

    @AfterEach
    @Step("Удаление тестовых данных")
    public void cleanUp() {
        userManager.deleteUser(user);
    }

    @Test
    @AllureId("725")
    @Tag("Smoke")
    @DisplayName("ТК1. Открытие новых позиций")
    public void creatingPositionWhenOpenPosition() {
        step("Подготовка ТД", () -> {
            vacancy = vacancyManager.createVacancy();
            List<String> vacancyPositions = sql.getSQLVacancies().getVacancyPositionStatus(vacancy.getId());
            assertThat(vacancyPositions.size()).isEqualTo(1);
            assertThat(vacancyPositions.get(0)).isEqualTo("opened");
        });
        openPage(user, VacancyViewPage.class, vacancy.getId())
                .selectAction(OPEN_POSITION, EditPositionModalWindow.class)
                .inputCount(2)
                .clickButton("Ок");
        page(VacancyViewPage.class)
                .goToTab(DescriptionTab.class)
                .checkValue(COUNT_POSITION, 3);
        Selenide.sleep(2000);
        List<String> vacancyPositions = sql.getSQLVacancies().getVacancyPositionStatus(vacancy.getId());
        SoftAssertions softAssertions = new SoftAssertions();
        softAssertions.assertThat(vacancyPositions.size()).isEqualTo(3);
        softAssertions.assertThat(vacancyPositions.get(0)).isEqualTo("opened");
        softAssertions.assertThat(vacancyPositions.get(1)).isEqualTo("opened");
        softAssertions.assertThat(vacancyPositions.get(2)).isEqualTo("opened");
        softAssertions.assertAll();
    }

    @Test
    @AllureId("714")
    @Tag("Smoke")
    @DisplayName("ТК2. Смена статуса вакансии по процессу")
    public void creatingPositionsWhenChangeVacancyStatusByProcess() {
        step("Подготовка ТД", () -> {
            userManager.addUserToUserGroup(user.getId());
            title = sql.getSQLVacancies().getRandomTitleVacancy().getName();
            location = sql.getRandomCities().getName();
            userFio = user.getLast_name() + " " + user.getFirst_name();
            stageTemplate = sql.getRandomStageTemplate();
            assertThat(workflowManager.getStatusWorkflow("Смена статуса вакансии на \"Открыта\""))
                    .isEqualTo("Active");
        });
        VacancyViewPage vacancyViewPage = openPage(user, VacancyEditPage.class)
                .fillField(VacancyEditPage.VacancyFormField.TITLE, title)
                .fillField(VacancyEditPage.VacancyFormField.CUSTOM_NAME, "Номер вакансии: " + number)
                .fillField(VacancyEditPage.VacancyFormField.REASON, "Замена")
                .fillField(VacancyEditPage.VacancyFormField.LOCATION, location)
                .fillField(VacancyEditPage.VacancyFormField.DEMANDS, "Отличный работник")
                .fillField(VacancyEditPage.VacancyFormField.RESPONSIBILITIES, "Автотестовая вакансия")
                .fillField(VacancyEditPage.VacancyFormField.RECRUITER, userFio)
                .fillField(VacancyEditPage.VacancyFormField.STAGE_TEMPLATE, stageTemplate)
                .clickSave()
                .checkStatus(OPEN, true);
        String idVacancy = vacancyViewPage.getIdFromUrl();
        Selenide.sleep(2000);
        List<String> vacancyPositions = sql.getSQLVacancies().getVacancyPositionStatus(idVacancy);
        assertThat(vacancyPositions.size()).isEqualTo(1);
        assertThat(vacancyPositions.get(0)).isEqualTo("opened");
    }

    @Test
    @AllureId("715")
    @Tag("Smoke")
    @DisplayName("ТК3. Смена статуса из карточки вакансии")
    public void creatingPositionsWhenChangeVacancyStatusFromNewToOpen() {
        step("Подготовка ТД", () -> {
            vacancy = vacancyManager.createVacancy(NEW, user, 2);
            List<String> vacancyPositions = sql.getSQLVacancies().getVacancyPositionStatus(vacancy.getId());
            assertThat(vacancyPositions.size()).isEqualTo(0);
        });
        openPage(user, VacancyViewPage.class, vacancy.getId())
                .checkStatus(NEW, true)
                .changeStatus(OPEN)
                .checkStatus(OPEN, true);
        Selenide.sleep(2000);
        List<String> vacancyPositions = sql.getSQLVacancies().getVacancyPositionStatus(vacancy.getId());
        SoftAssertions softAssertions = new SoftAssertions();
        softAssertions.assertThat(vacancyPositions.size()).isEqualTo(2);
        softAssertions.assertThat(vacancyPositions.get(0)).isEqualTo("opened");
        softAssertions.assertThat(vacancyPositions.get(1)).isEqualTo("opened");
        softAssertions.assertAll();
    }
}
