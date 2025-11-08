package ru.t1.consulting.talentforce.tests.ui.vacancies.vacancyCard.massAction;

import io.qameta.allure.*;
import org.junit.jupiter.api.*;
import ru.t1.consulting.talentforce.api.service.candidate.CandidateVacancyApi;
import ru.t1.consulting.talentforce.db.model.CandidateModel;
import ru.t1.consulting.talentforce.db.model.UserModel;
import ru.t1.consulting.talentforce.db.model.VacancyModel;
import ru.t1.consulting.talentforce.pages.elements.table.CandidateTable;
import ru.t1.consulting.talentforce.pages.elements.tabs.vacancy.CandidatesListTab;
import ru.t1.consulting.talentforce.pages.vacancies.VacancyViewPage;
import ru.t1.consulting.talentforce.tests.BaseTest;
import ru.t1.consulting.talentforce.utils.annotation.*;

import java.util.List;
import java.util.Random;

import static com.codeborne.selenide.Selenide.page;
import static io.qameta.allure.Allure.step;
import static ru.t1.consulting.talentforce.pages.candidates.CandidatePage.CandidateListButton.MASS_ACTION;
import static ru.t1.consulting.talentforce.pages.elements.tabs.vacancy.CandidatesListTab.MassActionAlerts.*;
import static ru.t1.consulting.talentforce.steps.LoginSteps.openPage;
import static ru.t1.consulting.talentforce.testdata.entitiesManager.CandidateManager.SelectionStage.ADDED;
import static ru.t1.consulting.talentforce.testdata.entitiesManager.CandidateManager.SelectionStage.REJECTION;
import static ru.t1.consulting.talentforce.testdata.entitiesManager.VacancyManager.massStages;
import static ru.t1.consulting.talentforce.utils.extentions.UiTestExtension.idRoleAutoRecruiter;

@Ui
@Owner("slavtentev")
@Assignee("atsurupa")
@Author("slavrentev")
@TmsLink("HRCRM-8461")
@Priority(PriorityLevel.HIGH)
@Epic("Вакансии")
@Feature("Карточка вакансии")
@DisplayName("Массовые действия")
@Story("Смена этапа подбора")
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
public class MassChangeOfSelectionStageTest extends BaseTest {

    private VacancyModel currentVacancy;
    private CandidateModel candidate1;
    private CandidateModel candidate2;
    private String transferToStage;
    private List<String> disabledStageList;
    private UserModel user;

    @BeforeEach
    @Step("Подготовка тестовых данных")
    public void setUp() {
        user = userManager.createUser(idRoleAutoRecruiter);
        currentVacancy = vacancyManager.createVacancy();
        candidate1 = candidateManager.createCandidate();
        candidate2 = candidateManager.createCandidate();
        new CandidateVacancyApi(user).addCandidateToVacancy(candidate1.getId(), currentVacancy.getId());
        new CandidateVacancyApi(user).addCandidateToVacancy(candidate2.getId(), currentVacancy.getId());
//        transferToStage = sql.getRandomStageForMassActions(currentVacancy.getId()).getName();
        transferToStage = massStages.get(new Random().nextInt(massStages.size()));
        disabledStageList = sql.getListOfDisabledStageForMassActions(currentVacancy.getId());
    }

    @AfterEach
    @Step("Удаление тестовых данных")
    public void cleanUp() {
        userManager.deleteUser(user);
        candidateManager.deleteCandidate(candidate1);
        candidateManager.deleteCandidate(candidate2);
        vacancyManager.deleteVacancy(currentVacancy);
    }


    @Test
    @AllureId("969")
    @Tag("Smoke")
    @DisplayName("ТК1. Перевод кандидатов на этап")
    public void massTransferOfCandidatesToStage() {
        VacancyViewPage vacancyPage = openPage(user, VacancyViewPage.class, currentVacancy.getId());
        vacancyPage.goToTab(CandidatesListTab.class)
                .clickButton(MASS_ACTION)
                .getCandidateTable()
                .selectRow(candidate1.getName())
                .selectRow(candidate2.getName());
        page(CandidatesListTab.class)
                .changeSelectionStage(transferToStage)
                .checkAlertMessage(CHANGE_STAGE, 2, transferToStage)
                .getCandidateTable()
                .checkListValues(CandidateTable.CandidateTableColumns.STAGE, List.of(transferToStage, transferToStage));
    }

    @Test
    @AllureId("970")
    @DisplayName("ТК2. Перевод только выбранных кандидатов")
    public void massTransferCheckSelectAndSelectAll() {
        VacancyViewPage vacancyPage = openPage(user, VacancyViewPage.class, currentVacancy.getId());
        vacancyPage.goToTab(CandidatesListTab.class)
                .clickButton(MASS_ACTION)
                .getCandidateTable()
                .selectRow(candidate2.getName());
        page(CandidatesListTab.class)
                .changeSelectionStage(transferToStage)
                .checkAlertMessage(CHANGE_STAGE, 1, transferToStage)
                .getCandidateTable()
                .checkListValues(CandidateTable.CandidateTableColumns.STAGE, List.of(transferToStage, ADDED.getName()));
    }

    @Test
    @AllureId("973")
    @DisplayName("ТК3. Перевод кандидатов на этапы \"Оффер\", \"Служба безопасности\", \"Подготовка к выходу\", \"Принят\"")
    public void massTransferOfCandidatesToStageWithPopUp() {
        VacancyViewPage vacancyPage = openPage(user, VacancyViewPage.class, currentVacancy.getId());
        vacancyPage.goToTab(CandidatesListTab.class)
                .clickButton(MASS_ACTION)
                .getCandidateTable()
                .selectRow(candidate1.getName())
                .selectRow(candidate2.getName());
        page(CandidatesListTab.class)
                .clickMassActionButton()
                .clickChangeStageAction()
                .checkStageMassTransfer(disabledStageList, true)
                .checkTooltipOfDisabledStageMassTransfer(disabledStageList);
    }

    @Test
    @AllureId("974")
    @DisplayName("ТК4. Перевод на текущий этап")
    public void massTransferOfCandidatesToSameStage() {
        VacancyViewPage vacancyPage = openPage(user, VacancyViewPage.class, currentVacancy.getId());
        vacancyPage.goToTab(CandidatesListTab.class)
                .clickButton(MASS_ACTION)
                .getCandidateTable()
                .selectRow(candidate1.getName())
                .selectRow(candidate2.getName());
        page(CandidatesListTab.class)
                //todo уточнить реализацию. Зачем активен текущий этап для перевода?
                .changeSelectionStage(ADDED.getName())
                .checkAlertMessage(CHANGE_TO_CURRENT_STAGE, 2, ADDED.getName())
                .getCandidateTable()
                .checkListValues(CandidateTable.CandidateTableColumns.STAGE, List.of(ADDED.getName(), ADDED.getName()));
    }

    @Test
    @AllureId("972")
    @DisplayName("ТК5. Кандидаты находятся на этапе \"Отказ\"")
    public void massTransferOfCandidatesFromRefusalStage() {
        step("Подготовка ТД", () -> {
            candidateManager.setStage(candidate1, currentVacancy, REJECTION);
            candidateManager.setStage(candidate2, currentVacancy, REJECTION);
        });
        VacancyViewPage vacancyPage = openPage(user, VacancyViewPage.class, currentVacancy.getId());
        vacancyPage.goToTab(CandidatesListTab.class)
                .clickButton(MASS_ACTION)
                .getCandidateTable()
                .selectRow(candidate1.getName())
                .selectRow(candidate2.getName());
        page(CandidatesListTab.class)
                .changeSelectionStage(transferToStage)
                .returnOfCandidate("Тест")
                .checkAlertMessage(CHANGE_STAGE_WITHOUT_TITLE, 2, transferToStage);
        refreshPage();
        page(CandidatesListTab.class)
                .getCandidateTable()
                .checkListValues(CandidateTable.CandidateTableColumns.STAGE, List.of(transferToStage, transferToStage));
    }

    @Test
    @AllureId("971")
    @DisplayName("ТК6. Перевод кандидатов на этап \"Отказ\"")
    public void massTransferOfCandidatesToRefusalStage() {
        VacancyViewPage vacancyPage = openPage(user, VacancyViewPage.class, currentVacancy.getId());
        vacancyPage.goToTab(CandidatesListTab.class)
                .clickButton(MASS_ACTION)
                .getCandidateTable()
                .selectRow(candidate1.getName())
                .selectRow(candidate2.getName());
        page(CandidatesListTab.class)
                .changeSelectionStage(REJECTION.getName())
                .refuseCandidate("Отказ кандидата", "Не подходят условия работы")
                .checkAlertMessage(CHANGE_STAGE_WITHOUT_TITLE, 2, REJECTION.getName());
        refreshPage();
        page(CandidatesListTab.class)
                .getCandidateTable()
                .checkListValues(CandidateTable.CandidateTableColumns.STAGE, List.of(REJECTION.getName(), REJECTION.getName()));
    }
}
