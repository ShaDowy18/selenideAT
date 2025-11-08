package ru.t1.consulting.talentforce.tests.ui.vacancies.vacancyCard.tabs;

import com.codeborne.selenide.Selenide;
import io.qameta.allure.*;
import org.junit.jupiter.api.*;
import ru.t1.consulting.talentforce.api.service.candidate.CandidateApiManager;
import ru.t1.consulting.talentforce.api.service.candidate.CandidateVacancyApi;
import ru.t1.consulting.talentforce.db.model.CandidateModel;
import ru.t1.consulting.talentforce.db.model.UserModel;
import ru.t1.consulting.talentforce.db.model.VacancyModel;
import ru.t1.consulting.talentforce.pages.candidates.CandidateViewPage;
import ru.t1.consulting.talentforce.pages.elements.tabs.vacancy.HistoryTab;
import ru.t1.consulting.talentforce.pages.users.UsersViewPage;
import ru.t1.consulting.talentforce.pages.vacancies.VacancyAttachmentPage;
import ru.t1.consulting.talentforce.pages.vacancies.VacancyEditPage;
import ru.t1.consulting.talentforce.pages.vacancies.VacancyViewPage;
import ru.t1.consulting.talentforce.tests.BaseTest;
import ru.t1.consulting.talentforce.utils.MoscowDateAndTimeConverter;
import ru.t1.consulting.talentforce.utils.annotation.Priority;
import ru.t1.consulting.talentforce.utils.annotation.PriorityLevel;
import ru.t1.consulting.talentforce.utils.annotation.Ui;
import ru.t1.consulting.talentforce.utils.extentions.UiTestExtension;

import java.time.LocalDateTime;

import static com.codeborne.selenide.Selenide.page;
import static com.codeborne.selenide.Selenide.sleep;
import static io.qameta.allure.Allure.step;
import static ru.t1.consulting.talentforce.pages.vacancies.VacancyEditPage.VacancyFormField.LINE_MANAGER;
import static ru.t1.consulting.talentforce.pages.vacancies.VacancyEditPage.VacancyFormField.LOCATION;
import static ru.t1.consulting.talentforce.pages.vacancies.VacancyViewPage.VacancyButton.ATTACH_CANDIDATE_BUTTON;
import static ru.t1.consulting.talentforce.pages.vacancies.VacancyViewPage.VacancyButton.EDIT_BUTTON;
import static ru.t1.consulting.talentforce.steps.LoginSteps.openPage;
import static ru.t1.consulting.talentforce.testdata.entitiesManager.VacancyManager.VacancyStatus.ON_PAUSE;
import static ru.t1.consulting.talentforce.testdata.entitiesManager.VacancyManager.VacancyStatus.OPEN;

@Ui
@Owner("slavrentev")
@TmsLink("HRCRM-2665")
@Priority(PriorityLevel.MEDIUM)
@Epic("Вакансии")
@Feature("Карточка вакансии")
@DisplayName("Вкладки")
@Story("Вкладка \"История\"")
public class HistoryTabTest extends BaseTest {

    private VacancyModel vacancy;
    private UserModel user;
    private UserModel lineManager;
    private CandidateModel candidate;
    private LocalDateTime recordDateTime;
    private String city;
    private VacancyViewPage vacancyPage;
    private String lineManagerName;
    private String userName;


    @BeforeEach
    @Step("Подготовка тестовых данных")
    public void setUp() {
        lineManager = sql.getNameUserTest();
        lineManagerName = lineManager.getFirst_name() + " " + lineManager.getLast_name();
        candidate = candidateManager.createCandidate();
        vacancy = vacancyManager.createVacancy();
        user = userManager.createUser(UiTestExtension.idRoleAutoRecruiter);
        userName = user.getFirst_name() + " " + user.getLast_name();
        city = sql.getRandomCities().getName();
        openPage(user, UsersViewPage.class, user.getId());
        vacancyPage = openPage(VacancyViewPage.class, vacancy.getId());
    }

    @AfterEach
    @Step("Удаление тестовых данных")
    public void cleanUp() {
        new CandidateApiManager().deleteCandidate(user, candidate.getId());
        userManager.deleteUser(user);
        vacancyManager.deleteVacancy(vacancy);
    }

    @Test
    @AllureId("650")
    @Tag("Smoke")
    @DisplayName("ТК1. Запись прикрепления кандидата")
    public void checkRecordAttach() {
        step("Прикрепление кандидата", () -> {
            vacancyPage
                    .clickButton(ATTACH_CANDIDATE_BUTTON, VacancyAttachmentPage.class)
                    .inputSearch(candidate.getName())
                    .getCandidateTable()
                    .selectRow(candidate.getName());
            page(VacancyAttachmentPage.class)
                    .clickButton(VacancyAttachmentPage.AttachmentButton.ATTACH_BUTTON);
            recordDateTime = MoscowDateAndTimeConverter.getCurrentMoscowTime().toLocalDateTime();
        });
        vacancyPage.goToTab(HistoryTab.class)
                .checkRecord(HistoryTab.RecordType.ATTACH_RECORD, recordDateTime, user, candidate.getName());
    }

    @Test
    @AllureId("2461")
    @DisplayName("ТК2. Запись открепления кандидата")
    public void checkRecordDetachment() {
        step("Открепление кандидата", () -> {
            new CandidateVacancyApi().addCandidateToVacancy(user, candidate.getId(), vacancy.getId());
            openPage(CandidateViewPage.class, candidate.getId())
                    .openSelectionStagesPanel()
                    .openStagesOnVacancy(vacancy)
                    .clickDetachFromVacancy(vacancy)
                    .clickButton("Ок");
            Selenide.sleep(1000);
            recordDateTime = sql.getSQLVacancies().getDateLastHistoryRecordVacancy(vacancy.getId());
        });
        refreshPage();
        openPage(VacancyViewPage.class, vacancy.getId())
                .goToTab(HistoryTab.class)
                .checkRecord(HistoryTab.RecordType.DETACH_RECORD, recordDateTime, user, candidate.getName());

    }

    @Test
    @AllureId("2462")
    @Tag("Smoke")
    @DisplayName("ТК3. Запись смены статуса вакансии")
    public void checkRecordChangeStatus() {
        vacancyPage.changeStatus(ON_PAUSE)
                .checkStatus(ON_PAUSE, true);
        refreshPage();
        sleep(5000);
        recordDateTime = sql.getSQLVacancies().getDateLastHistoryRecordVacancy(vacancy.getId());
        vacancyPage.goToTab(HistoryTab.class)
                .checkRecord(HistoryTab.RecordType.CHANGE_STATUS_RECORD, recordDateTime, user, OPEN.toString(), ON_PAUSE.toString());
    }

    @Test
    @AllureId("2463")
    @DisplayName("ТК4. Запись изменения полей вакансии")
    public void checkChangeValue() {
        vacancyPage.clickButton(EDIT_BUTTON, VacancyEditPage.class)
                .fillField(LOCATION, city)
                .clickSave();
        sleep(5000);
        recordDateTime = sql.getSQLVacancies().getDateLastHistoryRecordVacancy(vacancy.getId());

        vacancyPage.goToTab(HistoryTab.class)
                .checkRecord(HistoryTab.RecordType.CHANGE_VALUE_RECORD, recordDateTime, user, "Локация", vacancy.getOffice_adress(), city);
    }

    @Test
    @AllureId("40494")
    @DisplayName("ТК5. Запись смены/добавления линейного руководителя")
    public void checkChangeValueLineManager() {
        step("Подготовка ТД. Очистка поля line_manager_id", () -> {
            sql.deleteLineManagerInVacancy(vacancy.getId());
        });
        step("Установить случайного пользователя в поле \"Линейный руководитель\"", () -> {
            vacancyPage.clickButton(EDIT_BUTTON, VacancyEditPage.class)
                    .fillField(LINE_MANAGER, lineManager.getLast_name() + " " + lineManager.getFirst_name())
                    .clickSave();
        });
        step("Проверить запись о назначении линейного руководителя в истории вакансии", () -> {
            recordDateTime = MoscowDateAndTimeConverter.getCurrentMoscowTime().toLocalDateTime(); // ПРОВЕРИТЬ ЧТО ПРОВЕРЯЕТСЯ ИМЕННО ДАТА, А НЕ ВРЕМЯ
            vacancyPage.goToTab(HistoryTab.class)
                    .checkRecord(HistoryTab.RecordType.CHANGE_VALUE_RECORD, recordDateTime, user, "Линейный руководитель (связано с ID модуля )", "--", lineManagerName);
        });
        step("Установить текущего пользователя в поле \"Линейный руководитель\"", () -> {
            vacancyPage.clickButton(EDIT_BUTTON, VacancyEditPage.class)
                    .fillField(LINE_MANAGER, user.getLast_name() + " " + user.getFirst_name())
                    .clickSave();
        });
        step("Проверить запись о назначении линейного руководителя в истории вакансии", () -> {
            recordDateTime = MoscowDateAndTimeConverter.getCurrentMoscowTime().toLocalDateTime();
            vacancyPage.goToTab(HistoryTab.class)
                    .checkRecord(HistoryTab.RecordType.CHANGE_VALUE_RECORD, recordDateTime, user, "Линейный руководитель (связано с ID модуля )", lineManagerName, userName);
        });
    }
}
