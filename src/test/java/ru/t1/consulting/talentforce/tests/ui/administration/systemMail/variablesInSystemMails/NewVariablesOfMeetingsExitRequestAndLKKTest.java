package ru.t1.consulting.talentforce.tests.ui.administration.systemMail.variablesInSystemMails;

import io.qameta.allure.*;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import ru.t1.consulting.talentforce.api.service.candidate.CandidateVacancyApi;
import ru.t1.consulting.talentforce.db.model.CandidateModel;
import ru.t1.consulting.talentforce.db.model.UserModel;
import ru.t1.consulting.talentforce.db.model.VacancyModel;
import ru.t1.consulting.talentforce.pages.HomePage;
import ru.t1.consulting.talentforce.tests.BaseTest;
import ru.t1.consulting.talentforce.utils.MoscowDateAndTimeConverter;
import ru.t1.consulting.talentforce.utils.annotation.Priority;
import ru.t1.consulting.talentforce.utils.annotation.PriorityLevel;
import ru.t1.consulting.talentforce.utils.annotation.Ui;
import ru.t1.consulting.talentforce.utils.extentions.UiTestExtension;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

import static io.qameta.allure.Allure.step;
import static ru.t1.consulting.talentforce.pages.candidatesVerification.BoardVerificationStagesPage.BoardsPages.SECURITY;
import static ru.t1.consulting.talentforce.steps.LoginSteps.openPage;
import static ru.t1.consulting.talentforce.testdata.entitiesManager.CandidateManager.SelectionStage.EXIT_PREPARATION;

@Ui
@Owner("atsurupa")
@TmsLink("HRCRM-5166")
@Priority(PriorityLevel.MEDIUM)
@Epic("Администрирование")
@Feature("Системная почта")
@DisplayName("Переменные в системных письмах")
@Story("Переменные встречи, заявки на выход и ЛКК")
public class NewVariablesOfMeetingsExitRequestAndLKKTest extends BaseTest {

    private static final String CURRENT_DATE = MoscowDateAndTimeConverter.formatDDMMYYYY();
    private static final String date = MoscowDateAndTimeConverter.formatDDMMYYYY();
    private final String mailTemplate = "Автотестовое письмо c новыми переменными встречи, заявки на выход и ЛКК";
    private final String subject = "Тест подстановки новых переменных (встречи, заявки на выход и ЛКК) " + gtd.getValue1XX();
    private final String workflowName = "Автотест проверки новых переменных (встречи, заявки на выход и ЛКК)";
    private UserModel user;
    private CandidateModel candidate;
    private VacancyModel vacancy;
    private String businessUnit;
    private String department;
    private String timeStart;
    private String timeEnd;
    private String loginLKK;
    private String lkkId;

    @BeforeEach
    public void preparedTD() throws IOException {
        user = userManager.createUser(UiTestExtension.idRoleAutoRecruiter);
        candidate = candidateManager.createCandidate();
        vacancy = vacancyManager.createVacancy(user);
        new CandidateVacancyApi(user).addCandidateToVacancy(candidate.getId(), vacancy.getId());
        candidateManager.setStage(candidate, vacancy, EXIT_PREPARATION);
        timeStart = LocalDateTime.now().plusHours(3).format(DateTimeFormatter.ofPattern("HH:mm"));
        timeEnd = LocalDateTime.now().plusHours(4).format(DateTimeFormatter.ofPattern("HH:mm"));
        candidateManager.addEvent(candidate, vacancy, user);
        businessUnit = sql.getSQLVacancies().getBusinessUnitVacancy(vacancy.getId());
        department = sql.getSQLVacancies().getDepartment(vacancy.getId());
        lkkId = sql.getIdCandidateQuestionnaire(candidate.getId(), SECURITY);
        loginLKK = sql.getLoginLKK(candidate.getId());
        openPage(user, HomePage.class);
        String body = Files.readString(Paths.get("src/test/resources/file/mailTemplates/systemEmailTemplates/" +
                "MeetingExitRequestAndLKKNewVariables.txt"));
        String templateId = sql.createEmailTemplate(mailTemplate, subject, body, "email");
        workflowManager.createWorkFlowSendingEmailByCandidateName(workflowName, user.getId(), templateId, candidate.getName());
    }

    @AfterEach
    public void deleteTD() {
        candidateManager.deleteCandidate(candidate);
        vacancyManager.deleteVacancy(vacancy);
        userManager.deleteUser(user);
        workflowManager.deleteWorkFlow(workflowName);
        sql.deleteEmailTemplate(mailTemplate);
    }

    @Test
    @AllureId("25192")
    @DisplayName("ТК1. Переменные встречи, заявки на выход и ЛКК новый тип")
    public void newType() {
        loginLKK = sql.getLoginLKK(candidate.getId());
        step("Проверить содержание отправленного по процессу письма", () ->
                getMailHogHelper().openMessage(subject)
                        .containsText("Заявка на выход:")
                        .containsText(CURRENT_DATE + " в БЮ " + businessUnit + ", " + department + " выходит")
                        .containsText(candidate.getLast_name() + " " + candidate.getFirst_name() + " (" + vacancy.getName())
                        .containsText("Ответственный рекрутер: " + user.getLast_name() + " " + user.getFirst_name())
                        .containsText("Заявка создана автоматически")

                        .containsText("Встреча:")
                        .containsText(candidate.getName() + ", здравствуйте!")
                        .containsText("Тема встречи: " + "Автотестовая встреча")
                        .containsText("Вакансия: " + vacancy.getName())
                        .containsText("Дата: " + CURRENT_DATE)
                        .containsText("Время: с " + CURRENT_DATE + " " + timeStart + " до " + CURRENT_DATE + " " + timeEnd)
                        .containsText("Место проведения: " + "zoom")

                        .containsText("СБ/ЛКК:")
                        .containsText("Логин: " + loginLKK)
                        .containsText("ФИО кандидата: " + candidate.getName())
                        .containsText("Этап проверки анкеты: " + "Ожидаем заполнения анкеты")
                        .containsText("Ссылка с ID: " + lkkId));
    }
}
