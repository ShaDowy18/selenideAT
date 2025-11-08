package ru.t1.consulting.talentforce.tests.ui.candidates.candidateCard.events;

import io.qameta.allure.*;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import ru.t1.consulting.talentforce.api.service.candidate.CandidateVacancyApi;
import ru.t1.consulting.talentforce.db.model.CandidateModel;
import ru.t1.consulting.talentforce.db.model.UserModel;
import ru.t1.consulting.talentforce.db.model.VacancyModel;
import ru.t1.consulting.talentforce.pages.CalendarPage;
import ru.t1.consulting.talentforce.pages.candidates.CandidateViewPage;
import ru.t1.consulting.talentforce.pages.elements.Alert;
import ru.t1.consulting.talentforce.pages.elements.modalwindows.candidates.EventEditModalWindow;
import ru.t1.consulting.talentforce.pages.elements.tabs.candidates.EventsTab;
import ru.t1.consulting.talentforce.tests.BaseTest;
import ru.t1.consulting.talentforce.utils.annotation.Priority;
import ru.t1.consulting.talentforce.utils.annotation.PriorityLevel;
import ru.t1.consulting.talentforce.utils.annotation.Ui;

import java.io.IOException;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.time.LocalTime;

import static com.codeborne.selenide.Selenide.page;
import static ru.t1.consulting.talentforce.pages.BasePage.convertStringToLocalDateTime;
import static ru.t1.consulting.talentforce.pages.elements.modalwindows.candidates.EventEditModalWindow.NewEventField.*;
import static ru.t1.consulting.talentforce.steps.LoginSteps.openPage;
import static ru.t1.consulting.talentforce.utils.extentions.UiTestExtension.idRoleAutoRecruiter;

@Ui
@TmsLink("HRCRM-10900")
@Owner("atsurupa")
@Priority(PriorityLevel.HIGH)
@Epic("Кандидаты")
@Feature("Карточка кандидата")
@DisplayName("События")
@Story("Создание встречи (календарь TF)")
public class CreateEventTest extends BaseTest {

    private UserModel user;
    private VacancyModel vacancy1;
    private VacancyModel vacancy2;
    private CandidateModel candidate;
    private String eventName;
    private String date;
    private String time;
    private String timeEnd;


    @BeforeEach
    public void createTD() throws IOException {
        user = userManager.createUser(idRoleAutoRecruiter);
        candidate = candidateManager.createCandidate();
        vacancy1 = vacancyManager.createVacancy();
        new CandidateVacancyApi(user).addCandidateToVacancy(candidate.getId(), vacancy1.getId());
        vacancy2 = vacancyManager.createVacancy();
        new CandidateVacancyApi(user).addCandidateToVacancy(candidate.getId(), vacancy2.getId());
        sql.getSQLUsers().setClosingHoursOfWork("00");
        openPage(user, CandidateViewPage.class, candidate.getId());
    }

    @AfterEach
    public void deleteTD() {
        sql.getSQLUsers().setClosingHoursOfWork("17");
        userManager.deleteUser(user);
        candidateManager.deleteCandidate(candidate);
        candidateManager.deleteEvent(eventName);
        vacancyManager.deleteVacancy(vacancy1);
        vacancyManager.deleteVacancy(vacancy2);
    }

    @Test
    @AllureId("693")
    @DisplayName("ТК1. Проверка поп-апа назначения встречи")
    public void checkEventWindow() {
        LocalDateTime dt = LocalDateTime.now();
        LocalTime timeNow = dt.withSecond(0).withNano(0).plusMinutes((90 - dt.getMinute()) % 30).toLocalTime();
        time = timeNow.toString();
        timeEnd = timeNow.plusHours(1).toString();
        page(CandidateViewPage.class)
                .clickCreateMeeting()
                .checkField(MEETING_THEME, true)
                .checkField(MEETING_POINT, true)
                .checkField(VACANCY, true)
                .checkField(CANDIDATE, true)
                .checkFieldActivity(CANDIDATE, false)
                .checkField(CANDIDATE, candidate.getName())
                .checkField(DESCRIPTION, true)
                .checkField(MEETING_DATE, true)
                .checkField(TIME_FROM, true)
                .checkField(TIME_FROM, time)
                .checkField(TIME_TO, true)
                .checkField(TIME_TO, timeEnd)
                .checkMembersBlock()
                .checkMember(user, true)
                .checkSwitcher(EventEditModalWindow.EventSwitchers.SENT_EMAIL)
                .checkSwitcher(EventEditModalWindow.EventSwitchers.ATTACH_DOCUMENT)
                .checkVacancyList(vacancy1, vacancy2);

    }

    @Test
    @AllureId("688")
    @DisplayName("ТК2. Создание встречи")
    public void createEvent() {
        time = LocalDateTime.now().withSecond(0).withNano(0).plusMinutes(30).toLocalTime().toString();
        timeEnd = LocalDateTime.now().withSecond(0).withNano(0).plusMinutes(90).toLocalTime().toString();
        date = convertStringToLocalDateTime(Timestamp.valueOf(LocalDateTime.now()).toString().substring(0, 16),
                "yyyy-MM-dd HH:mm", "dd.MM.yyyy", 0);
        eventName = "Событие АТ 688";
        String point = "DION";
        String description = "Описание События АТ 688";
        page(CandidateViewPage.class)
                .clickCreateMeeting()
                .fillField(VACANCY, vacancy1.getName())
                .fillField(MEETING_THEME, eventName)
                .fillField(MEETING_POINT, point)
                .fillField(DESCRIPTION, description)
                .fillField(TIME_FROM, time)
                .checkField(TIME_TO, timeEnd)
                .clickSaveMeeting(true);
        new Alert("Встреча запланирована")
                .checkStatus(true)
                .checkText("Ответы от участников будут направлены на вашу почту");
        page(CandidateViewPage.class)
                .goToTab(CandidateViewPage.Tabs.EVENTS, EventsTab.class)
                .getEventTable()
                .checkTableVisibility()
                .openEventForDetailView(eventName)
                .checkEvent(eventName, time, candidate, user)
                .checkField("Дата события", date)
                .checkField("Дата события", timeEnd)
                .checkField("Описание", description);
        openPage(CalendarPage.class)
                .checkEventVisibility(time, eventName);
    }
}
