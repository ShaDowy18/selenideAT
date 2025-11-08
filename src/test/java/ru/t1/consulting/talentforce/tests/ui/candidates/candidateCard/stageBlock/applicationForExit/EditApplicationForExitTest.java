package ru.t1.consulting.talentforce.tests.ui.candidates.candidateCard.stageBlock.applicationForExit;

import io.qameta.allure.*;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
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

import static com.codeborne.selenide.Selenide.page;
import static io.qameta.allure.Allure.step;
import static ru.t1.consulting.talentforce.steps.LoginSteps.openPage;
import static ru.t1.consulting.talentforce.testdata.entitiesManager.CandidateManager.SelectionStage.EXIT_PREPARATION;

@Ui
@TmsLink("HRCRM-1894")
@Priority(PriorityLevel.VERY_HIGH)
@Epic("Кандидаты")
@Feature("Карточка кандидата")
@DisplayName("Этапы подбора")
@Story("Заявка на выход нового сотрудника")
public class EditApplicationForExitTest extends BaseTest {

    private final String newDate = LocalDate.now().plusDays(14).format(DateTimeFormatter.ofPattern("dd.MM.yyyy"));
    private final SQL.NameId businessUnitName = sql.getRandomBusinessUnit();
    private final String mailTemplate = "Внесены изменения в Заявка на выход нового сотрудника";
    private final String subject = "Были внесены изменения в Заявка на выход нового сотрудника $hrpac_candidates^last_name $hrpac_candidates^first_name $hrpac_new_eployee_exit^date_exit";
    private final String editWorkflowName = "Выход нового сотрудника " + businessUnitName.getName() + " (Редактирование заявки)";
    private UserModel admin;
    private UserModel user;
    private CandidateModel candidate;
    private VacancyModel vacancy;
    private String mailSubject;
    private String newInfoText;
    private String templateId;

    @BeforeEach
    public void prepareTestData() {
        step("Подготовка ТД", () -> {
            user = userManager.createUser(UiTestExtension.idRoleAutoRecruiter);
            admin = userManager.createAdmin();
            sql.getSQLVacancies().setDefaultActionAtPrepareToExit();
            String body = Files.readString(Paths.get("src/test/resources/file/mailTemplates/recruiter_notification/editApplicationForExitNewEmployee.txt"));
            templateId = sql.createEmailTemplate(mailTemplate, subject, body, "email");
            workflowManager.createWorkFlowEditeExitOfNewEmployee(editWorkflowName, user.getId(), templateId, businessUnitName.getId());

            candidate = candidateManager.createCandidate();
            vacancy = vacancyManager.createVacancy();
            vacancyManager.setBusinessUnit(vacancy, businessUnitName.getName());
            new CandidateVacancyApi(user).addCandidateToVacancy(candidate.getId(), vacancy.getId());
            candidateManager.setStage(candidate, vacancy, EXIT_PREPARATION);
            new Recovery(admin).clearRedisCache();

            mailSubject = "Были внесены изменения в Заявка на выход нового сотрудника " +
                    candidate.getLast_name() + " " + candidate.getFirst_name() + " " + newDate;
            newInfoText = "Установлена новая дата выхода - " + newDate;
        });
    }

    @AfterEach
    public void deleteWorkflow() {
        userManager.deleteUser(user);
        workflowManager.deleteWorkFlow(editWorkflowName);
        sql.deleteEmailTemplate(mailTemplate);
        vacancyManager.deleteVacancy(vacancy);
        candidateManager.deleteCandidate(candidate);
        userManager.deleteUser(admin);
    }

    @Test
    @AllureId("940")
    @DisplayName("ТК3. Уведомление рекрутера при редактировании заявки на выход")
    public void notifyRecruiterWhenEditingExitRequest() {
        openPage(user, CandidateViewPage.class, candidate.getId())
                .openSelectionStagesPanel()
                .openStagesOnVacancy(vacancy)
                .clickLinkAtStage(EXIT_PREPARATION);
        new WorkPreparationModalWindow("Заявка на выход: вывод формы")
                .fillAdditionalInfo(newInfoText)
                .setDateStart(newDate)
                .clickSave();
        page(SelectionStageCandidateTab.StageBlock.class)
                .checkCurrentStage(EXIT_PREPARATION);
        step("Проверить содержание письма", () ->
                getMailHogHelper().openMessage(mailSubject)
                        .containsText("Коллеги, добрый день")
                        .containsText("Сформированная Заявка на выход нового сотрудника для " + candidate.getLast_name() + " " + candidate.getFirst_name() + " была изменена.")
                        .containsText("Обновленные данные во вложении.")
                        .containsText("Установлена новая дата выхода - " + newDate)
                        .containsText(newInfoText));

        //todo реализовать проверку вложенного документа в письме :
//        step("Проверить содержание excel-файл из вложения письма", () -> {
//            step("Открыть excel-файл из вложения", () -> step("файл открыт"));
//            step("Обратить внимание на значения");
//            step("Значения, которые были изменены в попапе, изменены и в файле: " +
//                    "- новая дата выхода " +
//                    "- новая информация в поле дополнительно(с сохранением форматирования) " +
//                    "остальные значения без изменений");
//            step("");
//        });
    }

}
