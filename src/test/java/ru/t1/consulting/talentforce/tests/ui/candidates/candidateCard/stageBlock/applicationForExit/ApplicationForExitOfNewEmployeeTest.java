package ru.t1.consulting.talentforce.tests.ui.candidates.candidateCard.stageBlock.applicationForExit;

import io.qameta.allure.*;
import org.junit.jupiter.api.*;
import ru.t1.consulting.talentforce.api.service.administration.Recovery;
import ru.t1.consulting.talentforce.api.service.candidate.CandidateVacancyApi;
import ru.t1.consulting.talentforce.db.model.CandidateModel;
import ru.t1.consulting.talentforce.db.model.UserModel;
import ru.t1.consulting.talentforce.db.model.VacancyModel;
import ru.t1.consulting.talentforce.pages.candidates.CandidateViewPage;
import ru.t1.consulting.talentforce.pages.elements.modalwindows.candidates.WorkPreparationModalWindow;
import ru.t1.consulting.talentforce.pages.elements.tabs.candidates.SelectionStageCandidateTab;
import ru.t1.consulting.talentforce.testdata.SQL.SQL;
import ru.t1.consulting.talentforce.tests.BaseTest;
import ru.t1.consulting.talentforce.utils.annotation.Priority;
import ru.t1.consulting.talentforce.utils.annotation.PriorityLevel;
import ru.t1.consulting.talentforce.utils.annotation.Ui;
import ru.t1.consulting.talentforce.utils.extentions.UiTestExtension;

import java.nio.file.Files;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

import static io.qameta.allure.Allure.step;
import static ru.t1.consulting.talentforce.steps.LoginSteps.openPage;
import static ru.t1.consulting.talentforce.testdata.entitiesManager.CandidateManager.SelectionStage.*;

@Ui
@TmsLink("HRCRM-1894")
@Priority(PriorityLevel.VERY_HIGH)
@Epic("Кандидаты")
@Feature("Карточка кандидата")
@DisplayName("Этапы подбора")
@Story("Заявка на выход нового сотрудника")
public class ApplicationForExitOfNewEmployeeTest extends BaseTest {

    private static final String date = LocalDate.now().plusDays(1).format(DateTimeFormatter.ofPattern("dd.MM.yyyy"));
    private static final String endDate = LocalDate.now().plusMonths(3).format(DateTimeFormatter.ofPattern("dd.MM.yyyy"));
    private static final SQL.NameId businessUnitName = sql.getRandomBusinessUnit();
    private static final String createWorkflowName = "Выход нового сотрудника " + businessUnitName.getName() + " (Создание заявки)";
    private static String templateId;
    private final String mailTemplate = "Заявка на выход нового сотрудника";
    private final String subject = "Заявка на выход нового сотрудника $hrpac_candidates^last_name $hrpac_candidates^first_name $hrpac_new_eployee_exit^date_exit";
    private UserModel admin;
    private UserModel user;
    private CandidateModel candidate;
    private VacancyModel vacancy;
    private String projectCity;
    private String mailSubject;
    private String department;

    @BeforeEach
    public void prepareTestData() {
        step("Подготовка ТД", () -> {
            admin = userManager.createAdmin();
            user = userManager.createUser(UiTestExtension.idRoleAutoRecruiter);
            sql.getSQLVacancies().setDefaultActionAtPrepareToExit();
            String body = Files.readString(Paths.get("src/test/resources/file/mailTemplates/recruiter_notification/createApplicationForExitNewEmployee.txt"));
            templateId = sql.createEmailTemplate(mailTemplate, subject, body, "email");
            workflowManager.createWorkFlowExitOfNewEmployee(createWorkflowName, user.getId(), templateId, businessUnitName.getId());

            candidate = candidateManager.createCandidate();
            vacancy = vacancyManager.createVacancy();
            vacancyManager.setBusinessUnit(vacancy, businessUnitName.getName());
            projectCity = sql.getCities(vacancy.getHrpac_cities_id_c());

        new CandidateVacancyApi(user).addCandidateToVacancy(candidate.getId(), vacancy.getId());
            candidateManager.setStage(candidate, vacancy, SECURITY_SERVICE);
            mailSubject = "Заявка на выход нового сотрудника "
                    + candidate.getLast_name() + " " + candidate.getFirst_name() + " " + date;
            department = sql.getSQLVacancies().getDepartment(vacancy.getId());
            new Recovery(admin).clearRedisCache();
        });
    }

    @AfterEach
    public void deleteWorkflow() {
        workflowManager.deleteWorkFlow(createWorkflowName);
        vacancyManager.deleteVacancy(vacancy);
        candidateManager.deleteCandidate(candidate);
        userManager.deleteUser(user);
        userManager.deleteUser(admin);
    }

    @Test
    @AllureId("626")
    @Tag("Smoke")
    @DisplayName("ТК1. Заявка на выход нового сотрудника")
    public void newEmployeeExit() {
        openPage(user, CandidateViewPage.class, candidate.getId())
                .openSelectionStagesPanel()
                .openStagesOnVacancy(vacancy)
                //Перевести кандидата на этап "Подготовка к выходу"
                .goToStage(EXIT_PREPARATION, WorkPreparationModalWindow.class)
                .checkEditOrder(vacancy, candidate, "Стажёр")
                .fillEditOrder(projectCity, "Грейд 1")
                .setFormRegistration("Договор ГПХ")
                .setContractEndDate(endDate)
                .setDateStart(date)
                .clickTransfer()
                //Перевести кандидата на этап "Принят"
                .checkCurrentStage(EXIT_PREPARATION)
                .goToStage(APPROVED, SelectionStageCandidateTab.StageBlock.class)
                //Проверить, что текущий этап "Принят"
                .checkCurrentStage(APPROVED);
    }

    @Test
    @AllureId("939")
    @DisplayName("ТК2. Уведомление рекрута при создании заявки на выход")
    public void notifyRecruiterWhenCreatingExitRequest() {
        openPage(user, CandidateViewPage.class, candidate.getId())
                .openSelectionStagesPanel()
                .openStagesOnVacancy(vacancy)
                .goToStage(EXIT_PREPARATION, WorkPreparationModalWindow.class)
                .checkEditOrder(vacancy, candidate, "Стажёр")
                .fillEditOrder(projectCity, "Грейд 1")
                .setDateStart(date)
                .clickTransfer()
                .checkCurrentStage(EXIT_PREPARATION);
        step("Проверить содержание письма", () ->
                getMailHogHelper().openMessage(mailSubject)
                        .containsText("Коллеги, добрый день")
                        .containsText(date + "  в " + department + " выходит ")
                        .containsText(candidate.getLast_name() + " " + candidate.getFirst_name() + "  (" + vacancy.getName() + ")."));

        //todo реализовать проверку вложенного документа в письме :
//        step("Проверить содержание excel-файл из вложения письма", () -> {
//            step("Открыть excel-файл из вложения", () -> step("файл открыт"));
//            step("Обратить внимание на значения:", () ->
//                    step("Отображены те же значения, что были заполнены в попапе: "));
//        });
    }


}
