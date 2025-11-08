package ru.t1.consulting.talentforce.tests.ui.homePage;

import io.qameta.allure.*;
import org.junit.jupiter.api.*;
import ru.t1.consulting.talentforce.db.model.CandidateModel;
import ru.t1.consulting.talentforce.db.model.UserModel;
import ru.t1.consulting.talentforce.db.model.VacancyModel;
import ru.t1.consulting.talentforce.pages.HomePage;
import ru.t1.consulting.talentforce.pages.administrationPanel.References.StageTemplatesEditViewPage;
import ru.t1.consulting.talentforce.tests.BaseTest;
import ru.t1.consulting.talentforce.utils.annotation.Priority;
import ru.t1.consulting.talentforce.utils.annotation.PriorityLevel;
import ru.t1.consulting.talentforce.utils.annotation.Ui;
import ru.t1.consulting.talentforce.utils.extentions.UiTestExtension;

import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.List;

import static io.qameta.allure.Allure.step;
import static ru.t1.consulting.talentforce.pages.dashboard.SlaWidget.SlaTableColumns.*;
import static ru.t1.consulting.talentforce.pages.elements.modalwindows.SettingUpStageModalWindow.ResponsibleUser.AUTHOR;
import static ru.t1.consulting.talentforce.pages.elements.modalwindows.SettingUpStageModalWindow.ResponsibleUser.RECRUITER;
import static ru.t1.consulting.talentforce.steps.LoginSteps.openPage;
import static ru.t1.consulting.talentforce.testdata.entitiesManager.CandidateManager.SelectionStage.ADDED;

@Ui
@Tag("SLA")
@Owner("slavrentev")
@TmsLink("HRCRM-13416")
@Priority(PriorityLevel.HIGH)
@Epic("Главная страница")
@Feature("Виджет \"Время на этапах\"")
@DisplayName("Проверка работы виджета")
public class WidgetSlaTest extends BaseTest {

    private UserModel user;
    private UserModel newUser;
    private CandidateModel candidate;
    private VacancyModel vacancy;
    private String expirationDate;
    private String stageTemplateId;
    private List<String> listSlaRecords;
    private HomePage homePage;

    @BeforeEach
    public void setUp() {
        newUser = userManager.createUser();
        user = userManager.createUser(UiTestExtension.idRoleAutoRecruiter);
        candidate = candidateManager.createCandidate(user);
        vacancy = vacancyManager.createVacancy(user);
        vacancy.setAssigned_user_id(newUser.getId());
        vacancyManager.updateVacancy(vacancy);
        candidateManager.addCandidateToVacancy(candidate, vacancy, user);
        String emailTemplateId = sql.getEmailTemplateIdForSla();
        stageTemplateId = sql.getSQLVacancies().getStageTemplateIdOnVacancy(vacancy.getId());
        String slaResponsibleEmailTemplateId = sql.getSQLSelectionStage().setSLATimeOnStage(stageTemplateId, ADDED, AUTHOR, emailTemplateId, 1);
        expirationDate = Timestamp.valueOf(LocalDateTime.now().plusSeconds(86400 - 1).minusHours(3)).toString().substring(0, 19);
        String selectionStageCandidateId = candidateManager.setSLATime(candidate, vacancy, ADDED, 86400, 1, 0);
        candidateManager.addSlaResponsible(user, selectionStageCandidateId, slaResponsibleEmailTemplateId);
        listSlaRecords = sql.getSlaRecords();
        homePage = openPage(user, HomePage.class);
    }

    @AfterEach
    public void cleanUp() {
        userManager.deleteUser(user);
        candidateManager.deleteCandidate(candidate);
        vacancyManager.deleteVacancy(vacancy);
    }

    @Test
    @AllureId("26532")
    @DisplayName("ТК1. Проверка отображения полей записи SLA")
    public void checkDisplayingSLARecord() {
        openPage(HomePage.class)
                .getSlaWidget(true)
                .checkValue(FULL_NAME, candidate.getName(), candidate.getName())
                .checkValue(STATUS, candidate.getName(), "(1/1)")
                .checkValue(EXPIRATION_DATE, candidate.getName(), expirationDate)
                .checkValue(VACANCY, candidate.getName(), vacancy.getName())
                .checkValue(SELECTION_STAGE, candidate.getName(), ADDED.getName())
                .checkValue(RESPONSIBLE, candidate.getName(), user.getLast_name() + " " + user.getFirst_name());

    }

    @Test
    @AllureId("27751")
    @Issue("HRCRM-13505")
    @DisplayName("ТК2. Проверка изменения ответственного")
    public void checkChangeResponsible() {
        homePage.getSlaWidget(true);
        step("Изменить значение поля \"Ответственный\" для этапа", () ->
                openPage(StageTemplatesEditViewPage.class, stageTemplateId)
                        .clickSettingUpStageSLA(ADDED)
                        .selectResponsible(RECRUITER, 1)
                        .save()
                        .clickSave()
        );
        step("Проверить изменение ответственного для записи кандидата", () -> {
            openPage(HomePage.class)
                    .getSlaWidget(true)
                    .checkValue(RESPONSIBLE, candidate.getName(), newUser.getLast_name() + " " + newUser.getFirst_name());
        });
    }

    @Test
    @AllureId("27756")
    @DisplayName("ТК3. Проверка сортировки записей")
    public void checkSortingSlaRecord() {
        homePage.getSlaWidget(true)
                .checkValue(FULL_NAME, candidate.getName(), candidate.getName())
                .checkSorting(FULL_NAME, listSlaRecords);
    }
}
