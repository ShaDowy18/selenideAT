package ru.t1.consulting.talentforce.tests.ui.vacancies.vacancyCard.selectionStagePanel;

import io.qameta.allure.*;
import org.junit.jupiter.api.*;
import ru.t1.consulting.talentforce.api.service.candidate.CandidateVacancyApi;
import ru.t1.consulting.talentforce.db.model.CandidateModel;
import ru.t1.consulting.talentforce.db.model.UserModel;
import ru.t1.consulting.talentforce.db.model.VacancyModel;
import ru.t1.consulting.talentforce.pages.elements.table.CandidateTable;
import ru.t1.consulting.talentforce.pages.elements.tabs.candidates.SelectionStageCandidateTab;
import ru.t1.consulting.talentforce.pages.elements.tabs.vacancy.CandidatesListTab;
import ru.t1.consulting.talentforce.pages.elements.tabs.vacancy.SelectionStageVacancyTab;
import ru.t1.consulting.talentforce.pages.vacancies.VacancyViewPage;
import ru.t1.consulting.talentforce.tests.BaseTest;
import ru.t1.consulting.talentforce.utils.annotation.Priority;
import ru.t1.consulting.talentforce.utils.annotation.PriorityLevel;
import ru.t1.consulting.talentforce.utils.annotation.Ui;
import ru.t1.consulting.talentforce.utils.extentions.UiTestExtension;

import java.util.List;

import static com.codeborne.selenide.Selenide.page;
import static io.qameta.allure.Allure.step;
import static ru.t1.consulting.talentforce.pages.elements.table.Table.TableAlert.CANDIDATE_FILTERS;
import static ru.t1.consulting.talentforce.pages.elements.tabs.vacancy.SelectionStageVacancyTab.SelectionSidebarTabs.CANDIDATE;
import static ru.t1.consulting.talentforce.pages.elements.tabs.vacancy.SelectionStageVacancyTab.SelectionSidebarTabs.VACANCY;
import static ru.t1.consulting.talentforce.steps.LoginSteps.openPage;
import static ru.t1.consulting.talentforce.testdata.entitiesManager.CandidateManager.SelectionStage.ADDED;
import static ru.t1.consulting.talentforce.testdata.entitiesManager.CandidateManager.SelectionStage.PHONE_INTERVIEW;


@Ui
@Owner("slavrentev")
@Priority(PriorityLevel.MEDIUM)
@Epic("Вакансии")
@Feature("Карточка вакансии")
@DisplayName("Панель \"Этапы подбора\"")
public class SelectionStagePanelTest extends BaseTest {

    private CandidateModel candidateAdded;
    private CandidateModel candidatePhoneInterview;
    private List<String> listStages;
    private UserModel user;
    private VacancyModel vacancy;


    @BeforeEach
    @Step("Подготовка тестовых данных")
    public void setUp() {
        user = userManager.createUser(UiTestExtension.idRoleAutoRecruiter);
        vacancy = vacancyManager.createVacancy(user);
        candidateAdded = candidateManager.createCandidate();
        candidatePhoneInterview = candidateManager.createCandidate();
        new CandidateVacancyApi().addCandidateToVacancy(user, candidateAdded.getId(), vacancy.getId());
        new CandidateVacancyApi().addCandidateToVacancy(user, candidatePhoneInterview.getId(), vacancy.getId());
        candidateManager.setStage(candidateAdded, vacancy, ADDED);
        candidateManager.setStage(candidatePhoneInterview, vacancy, PHONE_INTERVIEW);
        listStages = sql.getSQLVacancies().getListOfStageNameOfTemplate(vacancy.getHrpac_vacancy_user_name());
        openPage(user, VacancyViewPage.class, vacancy.getId());
    }

    @AfterEach
    @Step("Удаление тестовых данных")
    public void cleanUp() {
        userManager.deleteUser(user);
        vacancyManager.deleteVacancy(vacancy);
        candidateManager.deleteCandidate(candidateAdded);
        candidateManager.deleteCandidate(candidatePhoneInterview);
    }

    @Test
    @AllureId("1340")
    @Tag("Smoke")
    @DisplayName("ТК1. Проверка работы вкладки")
    public void checkSelectionStageTab() {
        step("Проверить отображения элементов", () ->
                page(VacancyViewPage.class)
                        .openSelectionStagesPanel()
                        .checkElements(listStages)
                        .checkStage(ADDED, 1, true)
                        .checkStage(PHONE_INTERVIEW, 1, true)
        );
        step("Проверить кнопку \"Скрыть все\"", () -> {
                    page(SelectionStageVacancyTab.class)
                            .clickButton("Скрыть все")
                            .checkStages(false);
                    page(CandidatesListTab.class)
                            .getCandidateTable()
                            .checkTableAlert(CANDIDATE_FILTERS);
                }
        );
        step("Проверить кнопку \"Показать все\"", () -> {
                    page(VacancyViewPage.class)
                            .openSelectionStagesPanel()
                            .clickButton("Показать все")
                            .checkStages(true);
                    page(CandidatesListTab.class)
                            .getCandidateTable()
                            .checkListValues(CandidateTable.CandidateTableColumns.FULL_NAME, List.of(candidatePhoneInterview.getName(), candidateAdded.getName()));
                }
        );
        step("Проверить скрытие одного этапа", () -> {
                    page(VacancyViewPage.class)
                            .openSelectionStagesPanel()
                            .clickStage(ADDED)
                            .checkStage(ADDED, 1, false);
                    page(CandidatesListTab.class)
                            .getCandidateTable()
                            .checkListValues(CandidateTable.CandidateTableColumns.FULL_NAME, List.of(candidatePhoneInterview.getName()));
                }
        );
    }

    @Test
    @AllureId("1434")
    @DisplayName("ТК2. Проверка при выборе кандидате на вкладке \"Кандидаты\"")
    public void checkWhenSelectedCandidateOnCandidatesTab() {
        page(VacancyViewPage.class)
                .goToTab(CandidatesListTab.class)
                .getCandidateTable()
                .clickRow(candidateAdded.getName());
        page(VacancyViewPage.class)
                .openSelectionStagesPanel()
                .selectTab(VACANCY)
                .checkActiveTab(VACANCY)
                .selectTab(CANDIDATE)
                .checkActiveTab(CANDIDATE);
        page(SelectionStageCandidateTab.StageBlock.class)
                .checkStageNames(vacancy)
                .checkDetachFromVacancyButton(true)
                .checkCurrentStage(ADDED);
    }
}
