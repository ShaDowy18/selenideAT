package ru.t1.consulting.talentforce.tests.ui.administration.systemMail.variablesInSystemMails;

import io.qameta.allure.*;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import ru.t1.consulting.talentforce.api.service.administration.Recovery;
import ru.t1.consulting.talentforce.db.model.CandidateModel;
import ru.t1.consulting.talentforce.db.model.UserModel;
import ru.t1.consulting.talentforce.db.model.VacancyModel;
import ru.t1.consulting.talentforce.pages.candidates.CandidateViewPage;
import ru.t1.consulting.talentforce.pages.elements.modalwindows.candidates.OfferModalWindow;
import ru.t1.consulting.talentforce.pages.elements.tabs.candidates.SelectionStageCandidateTab;
import ru.t1.consulting.talentforce.tests.BaseTest;
import ru.t1.consulting.talentforce.utils.MoscowDateAndTimeConverter;
import ru.t1.consulting.talentforce.utils.annotation.Priority;
import ru.t1.consulting.talentforce.utils.annotation.PriorityLevel;
import ru.t1.consulting.talentforce.utils.annotation.Ui;
import ru.t1.consulting.talentforce.utils.extentions.UiTestExtension;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;

import static com.codeborne.selenide.Selenide.page;
import static io.qameta.allure.Allure.step;
import static ru.t1.consulting.talentforce.steps.LoginSteps.openPage;
import static ru.t1.consulting.talentforce.testdata.entitiesManager.CandidateManager.SelectionStage.OFFER;

@Ui
@Owner("atsurupa")
@TmsLink("HRCRM-5166")
@Priority(PriorityLevel.HIGH)
@Epic("Администрирование")
@Feature("Системная почта")
@DisplayName("Переменные в системных письмах")
@Story("Переменные оффера")
public class NewVariablesOfOfferTest extends BaseTest {

    private static final String subject = "Тест подстановки новых переменных оффера";
    private final String mailTemplate = "Автотестовое письмо оффера (new)";
    private final String workflowName = "Автотест отправки письма с оффером (new)";
    private UserModel user;
    private UserModel admin;
    private CandidateModel candidate;
    private VacancyModel vacancy;
    private UserModel lineManager;
    private String date;
    private String project;
    private String workingHours;
    private String bonuses;
    private String trialPeriod;
    private String mainTasks;
    private String salary;

    @BeforeEach
    public void preparedTD() throws IOException {
        admin = userManager.createAdmin();
        user = userManager.createUser(UiTestExtension.idRoleAutoRecruiter);
        candidate = candidateManager.createCandidate();
        vacancy = vacancyManager.createVacancy(user);
        candidateManager.addCandidateToVacancy(candidate, vacancy);
        lineManager = sql.getSQLUsers().getUserById(vacancy.getLine_manager_id());
        date = MoscowDateAndTimeConverter.formatDDMMYYYY();
        project = sql.getSQLVacancies().getProject(vacancy.getProject_id_c());
        workingHours = "Гибкий график с продолжительностью 40 часов в неделю";
        bonuses = "Годовая премия";
        trialPeriod = "3 месяца";
        mainTasks = "Автотестить";
        salary = "60 000";

        String body = Files.readString(Paths.get("src/test/resources/file/mailTemplates/systemEmailTemplates/OfferNewVariables.txt"));
        String templateId = sql.createEmailTemplate(mailTemplate, subject, body, "email");
        workflowManager.createWorkFlowSendingOffer(workflowName, user.getId(), templateId);
    }

    @AfterEach
    public void deleteTD() {
        candidateManager.deleteCandidate(candidate);
        vacancyManager.deleteVacancy(vacancy);
        userManager.deleteUser(user);
        userManager.deleteUser(admin);
        workflowManager.deleteWorkFlow(workflowName);
        sql.deleteEmailTemplate(mailTemplate);
    }

    @Test
    @AllureId("25185")
    @DisplayName("ТК1. Переменные оффера новый тип")
    public void newTypeInOffer() {
        new Recovery(admin).clearRedisCache();
        openPage(user, CandidateViewPage.class, candidate.getId())
                .openSelectionStagesPanel()
                .openStagesOnVacancy(vacancy)
                .goToStage(OFFER, OfferModalWindow.class)
                .checkValueOfField("Дата оффера", date)
                .checkValueOfField("Имя", candidate.getFirst_name())
                .checkValueOfField("Фамилия", candidate.getLast_name())
                .checkValueOfField("Отчество", candidate.getMiddle_name())
                .checkValueOfField("Проект", project)
                .checkValueOfField("Линейный руководитель", lineManager.getLast_name())
                .checkValueOfField("Должность кандидата", vacancy.getName())
                .checkValueOfField("Способ оформления", "Штат (основное место работы)")
                .fillField(OfferModalWindow.OfferFormField.SALARY, salary)
                .fillField(OfferModalWindow.OfferFormField.SALARY_FOR_TRIAL_PERIOD, "50 000")
                .fillField(OfferModalWindow.OfferFormField.BONUSES, bonuses)
                .fillField(OfferModalWindow.OfferFormField.TRIAL_PERIOD, trialPeriod)
                .fillField(OfferModalWindow.OfferFormField.WORKING_HOURS, workingHours)
                .fillField(OfferModalWindow.OfferFormField.MAIN_TASKS, mainTasks)
                .fillField(OfferModalWindow.OfferFormField.BUSINESS_TRIPS, "На данной позиции предусмотрены командировки, согласно производственной необходимости.")
                .clickSave();
        page(SelectionStageCandidateTab.StageBlock.class)
                .checkCurrentStage(OFFER);

        step("Проверить содержание отправленного по процессу письма ", () ->
                getMailHogHelper().openMessage(subject)
                        .containsText("Оффер кандидата " + candidate.getLast_name() + " " + candidate.getFirst_name())
                        .containsText("Вакансия: " + vacancy.getName())
                        .containsText("Должность: " + vacancy.getName())
                        .containsText("Задачи: " + mainTasks)
                        .containsText("Линейный руководитель: " + lineManager.getLast_name())
                        .containsText("Проект: " + project)
                        .containsText("ЗП исп срок: " + "50 000")
                        .containsText("ЗП: " + salary)
                        .containsText("Бонусы: " + bonuses)
                        .containsText("Испытательный срок: " + trialPeriod)
                        .containsText("Режим работы: " + workingHours)
                        .containsText("Способ оформления: Штат (Основное место работы)"));
    }
}

















