package ru.t1.consulting.talentforce.tests.ui.candidates.resumeRecognition;

import com.codeborne.selenide.Selenide;
import io.qameta.allure.*;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import ru.t1.consulting.talentforce.api.service.administration.Role;
import ru.t1.consulting.talentforce.api.service.administration.Rule;
import ru.t1.consulting.talentforce.db.model.UserModel;
import ru.t1.consulting.talentforce.pages.candidates.CandidateEditPage;
import ru.t1.consulting.talentforce.pages.candidates.CandidatePage;
import ru.t1.consulting.talentforce.pages.candidates.CandidateViewPage;
import ru.t1.consulting.talentforce.tests.BaseTest;
import ru.t1.consulting.talentforce.utils.annotation.Priority;
import ru.t1.consulting.talentforce.utils.annotation.PriorityLevel;
import ru.t1.consulting.talentforce.utils.annotation.Ui;
import ru.t1.consulting.talentforce.utils.extentions.UiTestExtension;

import java.time.LocalDate;

import static com.codeborne.selenide.Selenide.page;
import static io.qameta.allure.Allure.step;
import static ru.t1.consulting.talentforce.steps.LoginSteps.openPage;

@Ui
@Owner("atsurupa")
@TmsLink("HRCRM-9322")
@Priority(PriorityLevel.MEDIUM)
@Epic("Кандидаты")
@Feature("Распознавание резюме")
@DisplayName("Сохранение в \"Полный текст резюме\"")
public class ResumeRecognitionFromFileAndSavingToFullTextOfResumeTest extends BaseTest {

    private static final String lastName = "Селезнев";
    private static final String firstName = "Артем";
    private static final String salary = "230 000";
    private static final String phone = "+79517428748";
    private static final String mail = "selartyom@gmail.com";
    private static final String telegram = "artegoman";
    private static final String vk = "artegoman";
    private static final String site = "https://career.habr.com/artegoman";
    private UserModel admin;
    private UserModel recruiter;
    private UserModel user;
    private String blockRoleId;
    private String ruleId;

    @BeforeEach
    public void createTD() {
        admin = userManager.createAdmin();
        recruiter = userManager.createUser(UiTestExtension.idRoleAutoRecruiter);
        user = userManager.createUser();
        String ruleName = "Тест_Томита";
        blockRoleId = userManager.createRole(ruleName);
        new Role(admin).editRole(blockRoleId);
        userManager.setRole(user, blockRoleId);
        ruleId = ruleManager.createRule(ruleName, user.getId(), blockRoleId);
    }

    @AfterEach
    public void deleteTD() {
        new Rule(admin).deleteRule(ruleId);
        userManager.deleteRole(blockRoleId);
        candidateManager.deleteAllCandidatesOfUser(recruiter);
        userManager.deleteUser(admin);
        userManager.deleteUser(recruiter);
        userManager.deleteUser(user);
    }

    @ParameterizedTest(name = "{0} файла. Сохранение в Полный текст резюме")
    @ValueSource(strings = {"pdf", "doc", "docx", "rtf"})
    @AllureId("1004")
    @DisplayName("ТК1. Распознавание резюме из ")
    public void resumeRecognitionFromFileAndSavingToFullTextOfResume(String format) {
        openPage(recruiter, CandidatePage.class)
                .addCandidateManual()
                .uploadValidDocument("src/test/resources/file/different_resume_formats/artegoman." + format)
                .checkField("Фамилия", lastName)
                .checkField("Имя", firstName)
                .checkCommunications(phone)
                .checkCommunications(mail)
                .checkCommunications(vk)
                .checkCommunications(site)
                .checkField("Желаемая зарплата", salary)
                .checkField("Опыт работы (лет)", "9 лет")
                .checkField("Валюта", "₽")
                .fillSelectField("Источник резюме", "Архив")
                .clickSave(true)
                .checkCandidateFio(lastName + " " + firstName)
                .checkButtonActivity("Открыть полный текст", true)
                .getResumeTab()
                .clickViewFullTextResume()
                .checkCandidateName(firstName + " " + lastName, true)
                .checkSalary(salary, true)
                .checkCommunicationFromFile("Хабр Карьера", site, true, format)
                .checkCommunicationFromFile("Моб", "+7(951)742-87-48", true, format)
                .checkCommunicationFromFile("Telegram", telegram, true, format)
                .checkCommunicationFromFile("Вконтакте", vk, true, format)
                .checkCommunicationFromFile("Email", mail, true, format)
                .closeViewFullTextResume();
        String candidateId = page(CandidateEditPage.class).getIdFromUrl();
        Selenide.closeWebDriver();
        openPage(user, CandidateViewPage.class, candidateId)
                .checkCandidateFio("С.А.")
                .checkNoContact("Телефон", false)
                .checkNoContact("Почта", false)
                .checkNoContact("Telegram", false)
                .checkNoContact("Соц. сети", false)
                .getResumeTab()
                .checkHidingOfSalary()
                .checkFullResumeTextButton(false);// Реализовано скрытие кнопки Показать полный текст резюме правилами (HRCRM-13232)

    }

    @Test
    @AllureId("27837")
    @DisplayName("ТК2. Проверка скрытия полей в нескольких распознанных резюме")
    public void hidingFieldsInSeveralResumes() {
        step("Создать кандидата с загруженными несколькими резюме", () ->
                openPage(recruiter, CandidatePage.class)
                        .addCandidateManual()
                        .checkResumeUploadBlock()
                        .uploadValidDocument("src/test/resources/file/different_resume_formats/katerinakov.doc")
                        .checkField("Фамилия", lastName)
                        .checkField("Имя", firstName)
                        .checkResumeTabs("Новое резюме")
//                        .checkField("Желаемая зарплата", "230 000")
                        .uploadValidDocument("src/test/resources/file/standard_resume.doc")
                        .checkHighlightingRequiredField("Источник резюме")
                        .fillSelectField("Источник резюме", "Avito")
                        .uploadValidDocument("src/test/resources/file/standard_resume.doc")
                        .checkField("Фамилия", "Дасаев")
                        .checkField("Имя", "Михаил")
                        .checkResumeTabs("Новое резюме", "Avito")
                        .checkField("Желаемая зарплата", "30 000")
                        .fillSelectField("Источник резюме", "GitHub")
                        .clickSave(true)
                        .checkCandidateFio("Дасаев Михаил")
                        .checkButtonActivity("Открыть полный текст", true)
                        .getResumeTab()
                        .checkResumeTabs("GitHub", "Avito"));
        String candidateId = page(CandidateEditPage.class).getIdFromUrl();
        Selenide.closeWebDriver();
        step("Проверить скрытие полей резюме", () ->
                openPage(user, CandidateViewPage.class, candidateId)
                        .checkCandidateFio("Д.М.")
                        .getResumeTab()
                        .checkResumeTab("GitHub")
                        .checkHidingOfSalary()
                        .checkFullResumeTextButton(false)
                        .switchToResume("Avito " + LocalDate.now())
                        .checkResumeTab("Avito " + LocalDate.now())
                        .checkHidingOfSalary()
                        .checkFullResumeTextButton(false));
    }
}
