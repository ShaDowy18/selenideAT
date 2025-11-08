package ru.t1.consulting.talentforce.tests.ui.candidates.candidateCard;

import io.qameta.allure.*;
import org.junit.jupiter.api.*;
import ru.t1.consulting.talentforce.api.service.candidate.CandidateVacancyApi;
import ru.t1.consulting.talentforce.db.model.CandidateModel;
import ru.t1.consulting.talentforce.db.model.UserModel;
import ru.t1.consulting.talentforce.db.model.VacancyModel;
import ru.t1.consulting.talentforce.pages.candidates.CandidateViewPage;
import ru.t1.consulting.talentforce.pages.elements.tabs.candidates.SelectionStageCandidateTab;
import ru.t1.consulting.talentforce.tests.BaseTest;
import ru.t1.consulting.talentforce.utils.annotation.Priority;
import ru.t1.consulting.talentforce.utils.annotation.PriorityLevel;
import ru.t1.consulting.talentforce.utils.annotation.Ui;

import java.time.LocalDate;
import java.time.Period;
import java.time.ZoneId;

import static com.codeborne.selenide.Selenide.page;
import static io.qameta.allure.Allure.step;
import static ru.t1.consulting.talentforce.pages.BasePage.convertDate;
import static ru.t1.consulting.talentforce.pages.BasePage.convertStringToLocalDateTime;
import static ru.t1.consulting.talentforce.pages.candidates.CandidateViewPage.CandidateValues.*;
import static ru.t1.consulting.talentforce.steps.LoginSteps.openPage;
import static ru.t1.consulting.talentforce.testdata.entitiesManager.CandidateManager.SelectionStage.ADDED;
import static ru.t1.consulting.talentforce.testdata.entitiesManager.CandidateManager.SelectionStage.PHONE_INTERVIEW;
import static ru.t1.consulting.talentforce.utils.extentions.UiTestExtension.idRoleAutoRecruiter;

@Ui
@Owner("atsurupa")
@TmsLink("HRCRM-1805")
@Priority(PriorityLevel.HIGH)
@Epic("Кандидаты")
@Feature("Карточка кандидата")
@DisplayName("Отображение информации")
public class DisplayingInformationTest extends BaseTest {

    private static VacancyModel vacancy2;
    private UserModel user;
    private CandidateModel candidate;
    private String dateModified;
    private String dateCreated;
    private String birthDate;
    private int age;
    private VacancyModel vacancy1;

    @BeforeAll
    public static void createVacancy() {
        vacancy2 = vacancyManager.createVacancy();
    }

    @AfterAll
    public static void deleteVacancy() {
        vacancyManager.deleteVacancy(vacancy2);
    }

    @BeforeEach
    @Step("Подготовка тестовых данных")
    public void prepareTD() {
        user = userManager.createUser(idRoleAutoRecruiter);
        vacancy1 = vacancyManager.createVacancy();
    }

    @AfterEach
    public void clearTD() {
        userManager.deleteUser(user);
        candidateManager.deleteCandidate(candidate);
        vacancyManager.deleteVacancy(vacancy1);
    }

    @Test
    @AllureId("1399")
    @Tag("Smoke")
    @DisplayName("ТК1. Отображение информации в карточке кандидата")
    public void viewCandidateCard() {
        step("Подготовка тестовых данных: создание кандидата со всеми заполненными полями", () -> {
            candidate = candidateManager.createCandidate(user);
            dateModified = convertStringToLocalDateTime(String.valueOf(candidate.getDate_modified()),
                    "yyyy-MM-dd HH:mm:ss.SSSSSS", "dd.MM.yyyy HH:mm", 3);
            dateCreated = convertStringToLocalDateTime(String.valueOf(candidate.getDate_entered()),
                    "yyyy-MM-dd HH:mm:ss.SSSSSS", "dd.MM.yyyy HH:mm", 3);
            birthDate = convertDate(String.valueOf(candidate.getBirth_date()), "yyyy-MM-dd", "dd.MM.yyyy");
            age = Period.between(candidate.getBirth_date().toLocalDate(), LocalDate.now(ZoneId.of("Europe/Moscow")))
                    .getYears();
        });
        CandidateViewPage candidatePage = openPage(user, CandidateViewPage.class, candidate.getId())
                .checkBreadCrumbs("Кандидаты", candidate.getName())
                .checkMessageBelowBreadCrumbs("Посл. изменение", dateModified)
                .checkEditCandidateButton(true)
                .checkButtonActivity("Этапы подбора", true);
        step("Проверить отображение кнопок", () ->
                candidatePage
                        .checkButtonActivity("Прикрепить к вакансии", true)
                        .checkButtonActivity("Почта", true)
                        .checkButtonActivity("Событие", true)
                        .checkButtonActivity("Тег", true)
                        .checkMenuItem()
                        .checkCloseButton());
        step("Проверить выпадающее меню", () -> {
            candidatePage
                    .clickMenuItem()
                    .checkListAction("Добавить контакт", "Сохранить резюме", "Отправить согласие ПнД", "Удалить кандидата")
                    .clickMenuItem();
        });
        step("Проверить отображение блока \"Основная информация\"", () ->
                candidatePage
                        .checkCandidatePhoto()
                        .checkCandidateFio(candidate)
                        .checkField(LOCATION, candidate.getCity())
                        .checkField(AGE, String.valueOf(age))
                        .checkContactsCount(8));
        step("Проверить отображение блока \"Общая информация\"", () ->
                candidatePage
                        .checkField(CONSENT_PD, "Не отправлено")
                        .checkField(CITIZENSHIP, "РОССИЯ")
                        .checkField(DATE_ENTERED, dateCreated)
                        .checkField(BIRTH_DATE, birthDate)
                        .checkGender(candidate.getGender()));
        step("Проверить блок с вкладками", () -> {
            candidatePage
                    .checkSubPanelTabs("Резюме", true)
                    .checkSubPanelTabs("События", true)
                    .checkSubPanelTabs("Дубли", true)
                    .checkSubPanelTabs("Комментарии", true)
                    .checkSubPanelTabs("Коммуникации", true)
                    .checkSubPanelTabs("Документы", true)
                    .checkSubPanelTabs("Анкеты", true)
                    .checkSubPanelTabs("История", true);
        });
    }

    @Test
    @AllureId("1377")
    @DisplayName("ТК2. Отображение информации в карточке кандидата, если часть полей не заполнена при создании")
    public void viewCandidateCardOnlyWithRequiredFields() {
        step("Подготовка тестовых данных: создание кандидата только с обязательными полями", () ->
                candidate = candidateManager.createCandidateWithRequiredFields(user));
        CandidateViewPage candidatePage = openPage(user, CandidateViewPage.class, candidate.getId());
        step("Проверить отображение информации о кандидате", () -> {
            candidatePage
                    .checkCandidateWithoutPhoto(candidate)
                    .checkCandidateFio(candidate.getFirst_name())
                    .checkDataAbsenceInField(LOCATION)
                    .checkDataAbsenceInField(AGE)
                    .checkDataAbsenceInField(COMMUNICATIONS)
                    .checkDataAbsenceInField(CITIZENSHIP)
                    .checkDataAbsenceInField(BIRTH_DATE)
                    .checkDataAbsenceInField(GENDER);
        });
    }

    @Test
    @AllureId("620")
    @DisplayName("ТК3. Кандидат не привязан к вакансиям")
    public void candidateNotLinkedToVacancy() {
        step("Подготовка тестовых данных: создание кандидата со всеми заполненными полями", () ->
                candidate = candidateManager.createCandidate());
        openPage(user, CandidateViewPage.class, candidate.getId())
                .openSelectionStagesPanel()
                .checkAbsenceOfVacancy();

    }

    @Test
    @AllureId("530")
    @Tag("Smoke")
    @DisplayName("ТК4. Кандидат привязан к двум и более вакансиям")
    public void candidateLinkedTwoAndMoreVacancy() {
        step("Подготовка ТД", () -> {
            candidate = candidateManager.createCandidate();
            new CandidateVacancyApi(user).addCandidateToVacancy(candidate.getId(), vacancy1.getId());
            new CandidateVacancyApi(user).addCandidateToVacancy(candidate.getId(), vacancy2.getId());
        });
        openPage(user, CandidateViewPage.class, candidate.getId())
                .openSelectionStagesPanel()
                .checkListVacancy(vacancy1.getName(), vacancy2.getName())
                .checkVacancy(candidate, vacancy1, ADDED)
                .checkVacancy(candidate, vacancy2, ADDED)
                .checkHoverVacancy(vacancy1.getName());
        page(SelectionStageCandidateTab.class)
                .openStagesOnVacancy(vacancy1)
                .checkStageNames(vacancy1)
                .checkCurrentStage(ADDED, LocalDate.now())
                .checkDoneStage(PHONE_INTERVIEW, false)
                .checkDateStage(PHONE_INTERVIEW)
                .checkDetachFromVacancyButton(true)
                .closeStageBlock()
                .closeSelectionStagePanel();
    }

    @Test
    @AllureId("1436")
    @DisplayName("ТК5. Открытие вакансии из панели \"Вакансии на рассмотрении\" в карточке кандидата")
    public void openVacancyFromVacanciesPending() {
        step("Подготовка тестовых данных: создание кандидата со всеми заполненными полями", () -> {
            candidate = candidateManager.createCandidate();
            new CandidateVacancyApi(user).addCandidateToVacancy(candidate.getId(), vacancy1.getId());
        });
        openPage(user, CandidateViewPage.class, candidate.getId())
                .openSelectionStagesPanel()
                .goToVacancy(vacancy1)
                .checkBreadCrumbs(vacancy1.getName());
    }
}
