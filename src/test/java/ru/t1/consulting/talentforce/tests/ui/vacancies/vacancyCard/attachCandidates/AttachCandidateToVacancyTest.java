package ru.t1.consulting.talentforce.tests.ui.vacancies.vacancyCard.attachCandidates;

import io.qameta.allure.*;
import org.junit.jupiter.api.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import ru.t1.consulting.talentforce.db.model.CandidateModel;
import ru.t1.consulting.talentforce.db.model.UserModel;
import ru.t1.consulting.talentforce.db.model.VacancyModel;
import ru.t1.consulting.talentforce.pages.elements.Alert;
import ru.t1.consulting.talentforce.pages.elements.modalwindows.ModalWindow;
import ru.t1.consulting.talentforce.pages.elements.tabs.vacancy.CandidatesListTab;
import ru.t1.consulting.talentforce.pages.vacancies.VacancyAttachmentPage;
import ru.t1.consulting.talentforce.pages.vacancies.VacancyViewPage;
import ru.t1.consulting.talentforce.tests.BaseTest;
import ru.t1.consulting.talentforce.utils.annotation.Priority;
import ru.t1.consulting.talentforce.utils.annotation.PriorityLevel;
import ru.t1.consulting.talentforce.utils.annotation.Ui;

import java.util.List;

import static com.codeborne.selenide.Selenide.page;
import static io.qameta.allure.Allure.parameter;
import static ru.t1.consulting.talentforce.pages.elements.table.CandidateTable.CandidateTableColumns.FULL_NAME;
import static ru.t1.consulting.talentforce.pages.elements.table.CandidateTable.CandidateTableColumns.STAGE;
import static ru.t1.consulting.talentforce.pages.vacancies.VacancyAttachmentPage.AttachmentButton.ATTACH_BUTTON;
import static ru.t1.consulting.talentforce.pages.vacancies.VacancyViewPage.VacancyButton.ATTACH_CANDIDATE_BUTTON;
import static ru.t1.consulting.talentforce.steps.LoginSteps.openPage;
import static ru.t1.consulting.talentforce.utils.extentions.UiTestExtension.idRoleAutoRecruiter;

@Ui
@Owner("slavrentev")
@TmsLink("HRCRM-1221")
@Priority(PriorityLevel.VERY_HIGH)
@Epic("Вакансии")
@Feature("Карточка вакансии")
@DisplayName("Прикрепление кандидатов")
@Story("Проверка прикрепления")
public class AttachCandidateToVacancyTest extends BaseTest {

    private CandidateModel candidate;
    private UserModel user;
    private VacancyModel vacancy;
    private VacancyModel vacancy2;
    private String vacancyStatusInactive;

    @BeforeEach
    @Step("Подготовка тестовых данных")
    public void setUp() {
        user = userManager.createUser(idRoleAutoRecruiter);
        candidate = candidateManager.createCandidate();
        vacancy = vacancyManager.createVacancy();
        vacancy2 = vacancyManager.createVacancy();
        vacancyStatusInactive = sql.getSQLVacancies().getInactiveStatus();
    }

    @AfterEach
    @Step("Удаление тестовых данных")
    public void cleanUp() {
        userManager.deleteUser(user);
        candidateManager.deleteCandidate(candidate);
        vacancyManager.deleteVacancy(vacancy);
        vacancyManager.deleteVacancy(vacancy2);
    }

    @Test
    @AllureId("594")
    @Tag("Smoke")
    @DisplayName("ТК1. Кандидат не привязан к вакансии")
    public void candidateIsNotLinkedVacancy() {
        openPage(user, VacancyViewPage.class, vacancy.getId())
                .clickButton(ATTACH_CANDIDATE_BUTTON, VacancyAttachmentPage.class)
                .inputSearch(candidate.getName())
                .getCandidateTable()
                .selectRow(candidate.getName());
        page(VacancyAttachmentPage.class)
                .clickButton(ATTACH_BUTTON);
        page(CandidatesListTab.class)
                .checkTabVisible()
                .checkCandidates(List.of(candidate.getName()));
    }

    @Test
    @AllureId("555")
    @DisplayName("ТК2. Кандидат привязан к вакансии НЕ на этапах \"Оффер\", \"Подготовка к выходу\", \"Служба безопасности\", \"Принят\"")
    public void candidateNotLocationInRequiredBottomStage() {
        candidateManager.addCandidateToVacancy(candidate, vacancy2);
        openPage(user, VacancyViewPage.class, vacancy.getId())
                .clickButton(ATTACH_CANDIDATE_BUTTON, VacancyAttachmentPage.class)
                .inputSearch(candidate.getName())
                .getCandidateTable()
                .selectRow(candidate.getName());
        page(VacancyAttachmentPage.class)
                .clickButton(ATTACH_BUTTON);
        new ModalWindow("Прикрепить кандидата?").clickButton("Прикрепить");
        new Alert().checkText("Прикрепление успешно!")
                .checkStatus(true);
        page(CandidatesListTab.class)
                .getCandidateTable()
                .checkListValues(FULL_NAME, List.of(candidate.getName()))
                .checkListValues(STAGE, List.of("Добавлен"));
        page(VacancyViewPage.class)
                .checkTabText(VacancyViewPage.Tabs.CANDIDATES, "Кандидаты (1)");
    }

    @ParameterizedTest(name = "на этапе \"{0}\"")
    @AllureId("667")
    @ValueSource(strings = {"Подготовка к выходу", "Служба безопасности", "Принят"})
    @DisplayName("ТК3. Кандидат прикреплен к вакансии ")
    public void candidateLocationInRequiredBottomStage(String stage) {
        parameter("Этап", stage);
        candidateManager.addCandidateToVacancyOnStage(candidate, vacancy2, stage);
        openPage(user, VacancyViewPage.class, vacancy.getId())
                .clickButton(ATTACH_CANDIDATE_BUTTON, VacancyAttachmentPage.class)
                .inputSearch(candidate.getName())
                .getCandidateTable()
                .selectRow(candidate.getName());
        page(VacancyAttachmentPage.class)
                .clickButtonAttach()
                .checkText(candidate.getName() + " рассматривается на вакансию " + vacancy2.getName() + ", этап " + stage)
                .clickButton("Прикрепить");
    }

    @Test
    @AllureId("554")
    @Tag("Smoke")
    @DisplayName("ТК4. Вакансия в неактивном статусе (не открыта)")
    //todo убрать из названия статус "открыта", когда выполнится задача HRCRM-10027
    public void vacancyIsNotOpen() {
        vacancyManager.updateVacancyStatusById(vacancyStatusInactive, vacancy.getId());
        openPage(user, VacancyViewPage.class, vacancy.getId())
                .checkButtonClickable(ATTACH_CANDIDATE_BUTTON, false);
    }
}