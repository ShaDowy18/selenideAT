package ru.t1.consulting.talentforce.tests.ui.candidates.candidateCard.events;

import io.qameta.allure.*;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import ru.t1.consulting.talentforce.config.TestConfig;
import ru.t1.consulting.talentforce.db.model.CandidateModel;
import ru.t1.consulting.talentforce.db.model.UserModel;
import ru.t1.consulting.talentforce.db.model.VacancyModel;
import ru.t1.consulting.talentforce.helper.mail.MailHelper;
import ru.t1.consulting.talentforce.pages.candidates.CandidateViewPage;
import ru.t1.consulting.talentforce.pages.elements.modalwindows.candidates.NewEmailSendModalWindow;
import ru.t1.consulting.talentforce.pages.users.MailSettingsPage;
import ru.t1.consulting.talentforce.tests.BaseTest;
import ru.t1.consulting.talentforce.utils.annotation.Priority;
import ru.t1.consulting.talentforce.utils.annotation.PriorityLevel;
import ru.t1.consulting.talentforce.utils.annotation.Ui;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.sql.Timestamp;
import java.time.LocalDateTime;

import static com.codeborne.selenide.Selenide.page;
import static io.qameta.allure.Allure.step;
import static ru.t1.consulting.talentforce.pages.BasePage.convertStringToLocalDateTime;
import static ru.t1.consulting.talentforce.pages.elements.modalwindows.candidates.EventEditModalWindow.EventSwitchers.SENT_EMAIL;
import static ru.t1.consulting.talentforce.pages.elements.modalwindows.candidates.EventEditModalWindow.NewEventField.*;
import static ru.t1.consulting.talentforce.steps.LoginSteps.openPage;
import static ru.t1.consulting.talentforce.testdata.entitiesManager.CandidateManager.MeansOfCommunication.EMAIL;
import static ru.t1.consulting.talentforce.utils.extentions.UiTestExtension.adminAT;

@Ui
@TmsLink("HRCRM-10900")
@Owner("atsurupa")
@Priority(PriorityLevel.HIGH)
@Epic("Кандидаты")
@Feature("Карточка кандидата")
@DisplayName("События")
@Story("Создание встречи (календарь TF)")
public class VariablesOfEventInEmailTemplateTest extends BaseTest {

    private final String mailTemplate = "Автотест подстановки переменных встречи";
    private final String subject = "Назначение встречи кандидату ";
    private UserModel user;
    private VacancyModel vacancy1;
    private VacancyModel vacancy2;
    private CandidateModel candidate;
    private MailHelper mailHelper;
    private String date;
    private String time;
    private String timeEnd;
    private String email;

    @BeforeEach
    public void createTD() throws IOException {
        String body = Files.readString(Paths.get("src/test/resources/file/mailTemplates/Email_template_with_event_variables.txt"));
        sql.createEmailTemplate(mailTemplate, subject + "$hrpac_candidates^name", body, "event");
        user = userManager.createAdmin();
        userManager.configureOutboundEmail(user);
        candidate = candidateManager.createCandidate();
        vacancy1 = vacancyManager.createVacancy();
        vacancy2 = vacancyManager.createVacancy();
        candidateManager.addCandidateToVacancy(candidate, vacancy1);
        candidateManager.addCandidateToVacancy(candidate, vacancy2);
        sql.getSQLUsers().setClosingHoursOfWork("00");
        email = sql.getSQLCandidates().getValueCommunication(candidate.getId(), EMAIL);
        time = LocalDateTime.now().withSecond(0).withNano(0).plusMinutes(30).toLocalTime().toString();
        timeEnd = LocalDateTime.now().withSecond(0).withNano(0).plusMinutes(90).toLocalTime().toString();
        date = convertStringToLocalDateTime(Timestamp.valueOf(LocalDateTime.now()).toString().substring(0, 16),
                "yyyy-MM-dd HH:mm", "dd.MM.yyyy", 0);
        step("Настройка почты", () ->
                openPage(adminAT, MailSettingsPage.class, user.getId())
                        .inputSelectField("Почтовая служба", "Yandex")
                        .inputField("Имя пользователя", TestConfig.config.mailLogin())
                        .inputField("Почта", TestConfig.config.mailLogin())
                        .inputField("Пароль для приложений", TestConfig.config.mailPassword())
                        .clickSave()
                        .openNavigationSidebar()
                        .logOut());
        openPage(user, CandidateViewPage.class, candidate.getId());
    }

    @AfterEach
    public void deleteTD() {
        sql.getSQLUsers().setClosingHoursOfWork("17");
        sql.deleteEmailTemplate(mailTemplate);
        userManager.deleteUser(user);
        candidateManager.deleteCandidate(candidate);
        vacancyManager.deleteVacancy(vacancy1);
        vacancyManager.deleteVacancy(vacancy2);
    }

    @Test
    @AllureId("25120")
    @DisplayName("ТК3. Проверка переменных шаблона письма в попапе назначения встречи из событий карточки кандидата")
    public void variablesOfEventInEmailTemplate() {
        String nameEvent = "Событие АТ 25120";
        String point = "DION";
        String description = "Описание События АТ 25120";
//        mailHelper = new MailHelper("talent.force@yandex.ru").startListening();
        page(CandidateViewPage.class)
                .clickCreateMeeting()
                .fillField(MEETING_THEME, nameEvent)
                .fillField(MEETING_POINT, point)
                .fillField(DESCRIPTION, description)
                .fillField(TIME_FROM, time)
                .checkField(TIME_TO, timeEnd)
                .fillField(VACANCY, vacancy1.getName())
                .setSwitch(SENT_EMAIL, true);
        NewEmailSendModalWindow emailArea = new NewEmailSendModalWindow("Новая встреча")
                .checkToField(email, candidate)
                .selectTemplateEmail(mailTemplate)
                .checkFieldValueTheme(subject + candidate.getName())
                .checkMessageText(candidate.getName() + ", привет!",
                        "тебе назначена встреча по вакансии " + vacancy1.getName() + "/" + vacancy2.getName(),
                        "Подробные данные по встрече (переменные event) :",
                        "Тема " + nameEvent,
                        "Место " + point,
                        "Описание \n" + description,
                        "Дата встречи " + date,
                        "Время с " + time + " до " + timeEnd);
//        eventWindow
//                .fillField(VACANCY, vacancy2.getName())
//                .setSwitch(SENT_EMAIL, true);
//        emailArea
//                .selectTemplateEmail(mailTemplate)
//                .checkMessageText(candidate.getName() + ", привет!",
//                        "тебе назначена встреча по вакансии " + vacancy2.getName());
//        eventWindow
//                .clickSaveMeeting(true);
//        step("Проверить содержание отправленного письма", () -> assertThat(mailHelper.getMessageBody(MessageFilter.builder()
//                .subject(subject + candidate.getName()).build()))
//                .contains(candidate.getName() + ", привет!")
//                .contains("тебе назначена встреча по вакансии " + vacancy2.getName())
//                .contains("Подробные данные по встрече (переменные event) :")
//                .contains("Тема " + nameEvent)
//                .contains("Место " + point)
//                .contains("Описание " + description)
//                .contains("Дата встречи " + date)
//                .contains("Время с " + time + " до " + timeEnd));
    }
}
