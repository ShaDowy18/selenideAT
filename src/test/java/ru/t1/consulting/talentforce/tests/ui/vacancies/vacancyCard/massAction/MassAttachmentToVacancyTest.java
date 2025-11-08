package ru.t1.consulting.talentforce.tests.ui.vacancies.vacancyCard.massAction;

import io.qameta.allure.*;
import org.junit.jupiter.api.*;
import ru.t1.consulting.talentforce.api.service.candidate.CandidateVacancyApi;
import ru.t1.consulting.talentforce.db.model.CandidateModel;
import ru.t1.consulting.talentforce.db.model.UserModel;
import ru.t1.consulting.talentforce.db.model.VacancyModel;
import ru.t1.consulting.talentforce.pages.candidates.CandidateAttachmentPage;
import ru.t1.consulting.talentforce.pages.elements.Alert;
import ru.t1.consulting.talentforce.pages.elements.table.CandidateTable;
import ru.t1.consulting.talentforce.pages.elements.table.VacancyTable;
import ru.t1.consulting.talentforce.pages.elements.tabs.vacancy.CandidatesListTab;
import ru.t1.consulting.talentforce.pages.vacancies.VacancyViewPage;
import ru.t1.consulting.talentforce.tests.BaseTest;
import ru.t1.consulting.talentforce.utils.annotation.Priority;
import ru.t1.consulting.talentforce.utils.annotation.PriorityLevel;
import ru.t1.consulting.talentforce.utils.annotation.Ui;

import java.util.List;

import static com.codeborne.selenide.Selenide.*;
import static io.qameta.allure.Allure.step;
import static ru.t1.consulting.talentforce.pages.candidates.CandidatePage.CandidateListButton.MASS_ACTION;
import static ru.t1.consulting.talentforce.pages.elements.modalwindows.FilterModalWindow.VacancyFiller.VACANCY_NUMBER;
import static ru.t1.consulting.talentforce.pages.elements.table.Table.TableAlert.VACANCY_FILTERS;
import static ru.t1.consulting.talentforce.steps.LoginSteps.openPage;
import static ru.t1.consulting.talentforce.testdata.entitiesManager.CandidateManager.SelectionStage.*;
import static ru.t1.consulting.talentforce.testdata.entitiesManager.VacancyManager.VacancyStatus.CLOSED;
import static ru.t1.consulting.talentforce.utils.extentions.UiTestExtension.idRoleAutoRecruiter;

@Ui
@Owner("slavrentev")
@TmsLink("HRCRM-8946")
@Priority(PriorityLevel.HIGH)
@Epic("Вакансии")
@Feature("Карточка вакансии")
@DisplayName("Массовые действия")
@Story("Прикрепление")
public class MassAttachmentToVacancyTest extends BaseTest {

    private VacancyModel currentVacancy;
    private VacancyModel newVacancy;
    private CandidateModel candidate1;
    private CandidateModel candidate2;
    private UserModel user;

    @BeforeEach
    @Step("Подготовка тестовых данных")
    public void setUp() {
        user = userManager.createUser(idRoleAutoRecruiter);
        currentVacancy = vacancyManager.createVacancy();
        newVacancy = vacancyManager.createVacancy();
        candidate1 = candidateManager.createCandidate();
        candidate2 = candidateManager.createCandidate();
        new CandidateVacancyApi(user).addCandidateToVacancy(candidate1.getId(), currentVacancy.getId());
        new CandidateVacancyApi(user).addCandidateToVacancy(candidate2.getId(), currentVacancy.getId());
    }

    @AfterEach
    @Step("Удаление тестовых данных")
    public void afterEach() {
        userManager.deleteUser(user);
        candidateManager.deleteCandidate(candidate1);
        candidateManager.deleteCandidate(candidate2);
        vacancyManager.deleteVacancy(currentVacancy);
        vacancyManager.deleteVacancy(newVacancy);
        sql.setCheckboxAllowToAttachToVacancy(ADDED.getName(), 1);
    }


    @Test
    @AllureId("994")
    @Tag("Smoke")
    @DisplayName("ТК1. Прикрепление выбранных кандидатов к вакансии")
    public void attachingCandidatesToVacancyWithoutLimits() {
        VacancyViewPage vacancyPage = openPage(user, VacancyViewPage.class, currentVacancy.getId());
        vacancyPage.goToTab(CandidatesListTab.class)
                .clickButton(MASS_ACTION)
                .getCandidateTable()
                .selectRow(candidate1.getName())
                .selectRow(candidate2.getName());
        page(CandidatesListTab.class)
                .attachToVacancy()
                .inputVacancyName(newVacancy.getName())
                .getVacancyTable()
                .clickRow(0, CandidateAttachmentPage.class)
                .clickAttachButton();
        sleep(500);
        refresh();
        openPage(VacancyViewPage.class, newVacancy.getId())
                .goToTab(CandidatesListTab.class)
                .getCandidateTable()
                .checkListValues(CandidateTable.CandidateTableColumns.FULL_NAME, List.of(candidate2.getName(), candidate1.getName()))
                .checkListValues(CandidateTable.CandidateTableColumns.STAGE, List.of("Добавлен", "Добавлен"));
    }

    @Test
    @AllureId("995")
    @DisplayName("ТК2. Кандидат на этапе \"Служба безопасности\" или \"Подготовка к выходу\"")
    public void attachingCandidateAtPreparingForExitStageForAnotherVacancy() {
        step("Подготовка ТД", () -> {
            //todo вынести проверки в разные ТК (проверка1: кандидата на этапе СБ, проверка2: кандидат прикреплен к другой вакансии)
            VacancyModel otherVacancy = vacancyManager.createVacancy();
            candidateManager.setStage(candidate1, currentVacancy, SECURITY_SERVICE);
            candidateManager.addCandidateToVacancy(candidate2, otherVacancy);
        });
        VacancyViewPage vacancyPage = openPage(user, VacancyViewPage.class, currentVacancy.getId());
        vacancyPage.goToTab(CandidatesListTab.class)
                .clickButton(MASS_ACTION)
                .getCandidateTable()
                .selectRow(candidate1.getName())
                .selectRow(candidate2.getName());
        page(CandidatesListTab.class)
                .attachToVacancy()
                .inputVacancyName(newVacancy.getName())
                .getVacancyTable()
                .checkListValues(VacancyTable.VacancyTableColumns.TITLE, List.of(newVacancy.getName()))
                .clickRow(newVacancy.getHrpac_vacancy_user_name(), CandidateAttachmentPage.class)
                .clickAttachButton();
        sleep(500);
        new Alert("Действие выполнено успешно")
                .checkText("1 чел. прикреплены к вакансии")
                .checkStatus(true);
        new Alert("Кандидаты не прикреплены к вакансии")
                .checkText("1 чел. не могут быть прикреплены к вакансии, потому что находятся на этапе Служба безопасности")
                .checkStatus(false);
        refresh();
        openPage(VacancyViewPage.class, newVacancy.getId())
                .goToTab(CandidatesListTab.class)
                .getCandidateTable()
                .checkListValues(CandidateTable.CandidateTableColumns.FULL_NAME, List.of(candidate2.getName()))
                .checkListValues(CandidateTable.CandidateTableColumns.STAGE, List.of("Добавлен"));
    }

    @Test
    @AllureId("997")
    @DisplayName("ТК3. Вакансия в статусе \"Закрыта\" или \"Отменена\"")
    public void attachingCandidatesToClosedVacancy() {
        step("Подготовка ТД", () -> {
            vacancyManager.updateVacancyStatusById(CLOSED.getName(), newVacancy.getId());
        });
        VacancyViewPage vacancyPage = openPage(user, VacancyViewPage.class, currentVacancy.getId());
        vacancyPage.goToTab(CandidatesListTab.class)
                .clickButton(MASS_ACTION)
                .getCandidateTable()
                .selectRow(candidate1.getName())
                .selectRow(candidate2.getName());
        page(CandidatesListTab.class)
                .attachToVacancy()
                .inputVacancyName(newVacancy.getHrpac_vacancy_user_name())
                .getVacancyTable()
                .checkTableAlert(VACANCY_FILTERS);
    }

    @Test
    @AllureId("1001")
    @DisplayName("ТК4. Кандидат на этап \"Отказ\"")
    public void attachingCandidateAtRefusalStageForAnotherVacancy() {
        step("Подготовка ТД", () -> {
            VacancyModel vacancyModel = vacancyManager.createVacancy();
            new CandidateVacancyApi(user).addCandidateToVacancy(candidate1.getId(), vacancyModel.getId());
            candidateManager.setStage(candidate1, vacancyModel, REJECTION);
        });
        VacancyViewPage vacancyPage = openPage(user, VacancyViewPage.class, currentVacancy.getId());
        vacancyPage.goToTab(CandidatesListTab.class)
                .clickButton(MASS_ACTION)
                .getCandidateTable()
                .selectRow(candidate1.getName())
                .selectRow(candidate2.getName());
        page(CandidatesListTab.class)
                .attachToVacancy()
                .clickButtonFilter()
                .setValue(VACANCY_NUMBER, String.valueOf(newVacancy.getVacancy_number()))
                .clickButton("Применить", CandidateAttachmentPage.class)
                .getVacancyTable()
                .clickRow(newVacancy.getName(), CandidateAttachmentPage.class)
                .clickAttachButton();
        sleep(500);
        openPage(VacancyViewPage.class, newVacancy.getId())
                .goToTab(CandidatesListTab.class)
                .getCandidateTable()
                .checkListValues(CandidateTable.CandidateTableColumns.FULL_NAME, List.of(candidate2.getName(), candidate1.getName()))
                .checkListValues(CandidateTable.CandidateTableColumns.STAGE, List.of("Добавлен", "Добавлен"));
    }

    @Test
    @AllureId("1002")
    @DisplayName("ТК5. Проверка чек-бокса разрешено прикрепить к вакансии (allow_attach_to_vacancy) ")
    public void checkingCheckboxAllowedAttachToVacancy() {
        step("Подготовка ТД", () -> {
            sql.setCheckboxAllowToAttachToVacancy(ADDED.getName(), 0);
        });
        VacancyViewPage vacancyPage = openPage(user, VacancyViewPage.class, currentVacancy.getId());
        vacancyPage.goToTab(CandidatesListTab.class)
                .clickButton(MASS_ACTION)
                .getCandidateTable()
                .selectRow(candidate1.getName())
                .selectRow(candidate2.getName());
        page(CandidatesListTab.class)
                .attachToVacancy()
                .inputVacancyName(newVacancy.getName())
                .getVacancyTable()
                .checkListValues(VacancyTable.VacancyTableColumns.TITLE, List.of(newVacancy.getName()))
                .clickRow(newVacancy.getHrpac_vacancy_user_name(), CandidateAttachmentPage.class)
                .clickAttachButton();
        new Alert("Кандидаты не прикреплены к вакансии")
                .checkText("2 чел. не могут быть прикреплены к вакансии, потому что находятся на этапе Добавлен")
                .checkStatus(false);
    }


    @Test
    @AllureId("1193")
    @DisplayName("ТК6. Кандидат прикреплен к текущей вакансии")
    public void attachmentToVacancyWhenCandidateIsAlreadyAttachedToVacancy() {
        step("Подготовка ТД", () -> {
            new CandidateVacancyApi(user).addCandidateToVacancy(candidate1.getId(), newVacancy.getId());
        });
        VacancyViewPage vacancyPage = openPage(user, VacancyViewPage.class, currentVacancy.getId());
        vacancyPage.goToTab(CandidatesListTab.class)
                .clickButton(MASS_ACTION)
                .getCandidateTable()
                .selectRow(candidate1.getName())
                .selectRow(candidate2.getName());
        page(CandidatesListTab.class)
                .attachToVacancy()
                .clickButtonFilter()
                .setValue(VACANCY_NUMBER, String.valueOf(newVacancy.getVacancy_number()))
                .clickButton("Применить", CandidateAttachmentPage.class)
                .getVacancyTable()
                .clickRow(newVacancy.getName(), CandidateAttachmentPage.class)
                .clickAttachButton();
        new Alert("Кандидаты не прикреплены к вакансии")
                .checkText("1 чел. не могут быть прикреплены к вакансии, потому что уже были ранее прикреплены к ней")
                .checkStatus(false);
        new Alert("Действие выполнено успешно")
                .checkText("1 чел. прикреплены к вакансии")
                .checkStatus(true);
        openPage(VacancyViewPage.class, newVacancy.getId())
                .goToTab(CandidatesListTab.class)
                .getCandidateTable()
                .checkListValues(CandidateTable.CandidateTableColumns.FULL_NAME, List.of(candidate2.getName(), candidate1.getName()))
                .checkListValues(CandidateTable.CandidateTableColumns.STAGE, List.of("Добавлен", "Добавлен"));
    }
}