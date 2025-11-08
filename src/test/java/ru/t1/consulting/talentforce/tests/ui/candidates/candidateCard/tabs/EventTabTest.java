package ru.t1.consulting.talentforce.tests.ui.candidates.candidateCard.tabs;

import io.qameta.allure.*;
import org.junit.jupiter.api.*;
import ru.t1.consulting.talentforce.db.model.CandidateModel;
import ru.t1.consulting.talentforce.db.model.UserModel;
import ru.t1.consulting.talentforce.pages.candidates.CandidateViewPage;
import ru.t1.consulting.talentforce.pages.elements.modalwindows.ModalWindow;
import ru.t1.consulting.talentforce.pages.elements.modalwindows.candidates.EventEditModalWindow;
import ru.t1.consulting.talentforce.pages.elements.table.EventTable;
import ru.t1.consulting.talentforce.pages.elements.tabs.candidates.EventsTab;
import ru.t1.consulting.talentforce.tests.BaseTest;
import ru.t1.consulting.talentforce.utils.MoscowDateAndTimeConverter;
import ru.t1.consulting.talentforce.utils.annotation.Priority;
import ru.t1.consulting.talentforce.utils.annotation.PriorityLevel;
import ru.t1.consulting.talentforce.utils.annotation.Ui;
import ru.t1.consulting.talentforce.utils.extentions.UiTestExtension;

import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.List;

import static com.codeborne.selenide.Selenide.page;
import static io.qameta.allure.Allure.step;
import static ru.t1.consulting.talentforce.pages.BasePage.convertStringToLocalDateTime;
import static ru.t1.consulting.talentforce.pages.elements.modalwindows.candidates.EventEditModalWindow.NewEventField.*;
import static ru.t1.consulting.talentforce.pages.elements.table.EventTable.Headers.NAME;
import static ru.t1.consulting.talentforce.steps.LoginSteps.openPage;

@Ui
@Owner("atsurupa")
@Priority(PriorityLevel.MEDIUM)
@Epic("Кандидаты")
@Feature("Карточка кандидата")
@DisplayName("Вкладки")
@Story("Вкладка \"События\"")
public class EventTabTest extends BaseTest {

    private final String eventName = "test event";
    private final String date = MoscowDateAndTimeConverter.formatDDMMYYYY();
    private UserModel user;
    private CandidateModel candidate;
    private String time;

    @BeforeEach
    public void preparedTD() {
        user = userManager.createUser(UiTestExtension.idRoleAutoRecruiter);
        candidate = candidateManager.createCandidate(user);
    }

    @AfterEach
    public void deleteTD() {
        userManager.deleteUser(user);
        candidateManager.deleteCandidate(candidate);
    }

    @Test
    @AllureId("1403")
    @DisplayName("ТК1. У кандидата нет событий")
    public void candidateHasNoEvents() {
        openPage(user, CandidateViewPage.class, candidate.getId())
                .goToTab(CandidateViewPage.Tabs.EVENTS, EventsTab.class)
                .checkPresenceEvents(false);
    }

    @Test
    @AllureId("1361")
    @Tag("Smoke")
    @DisplayName("ТК2. У кандидата есть события")
    public void candidateHasEvents() {
        step("Подготовка ТД", () -> {
            candidateManager.addEvent(candidate, user, eventName);
            time = sql.getSQLCandidates().getEventTimeByCandidateAndEventName(eventName, candidate);
        });
        openPage(user, CandidateViewPage.class, candidate.getId())
                .goToTab(CandidateViewPage.Tabs.EVENTS, EventsTab.class)
                .getEventTable()
                .checkTableVisibility()
                .checkCountEvents(1)
                .checkEventVisible(eventName, true)
                .checkEventField(EventTable.Headers.DATE, eventName, date)
                .checkEventField(EventTable.Headers.TIME, eventName, time)
                .checkEventField(EventTable.Headers.CALENDAR, eventName, "НОТА ЮНИОН")
                .checkDeleteEventButton(eventName);
    }

    @Test
    @AllureId("25078")
    @DisplayName("ТК3. Детальный просмотр встречи (текущий пользователь - организатор)")
    public void openEvents() {
        step("Подготовка ТД", () -> {
            candidateManager.addEvent(candidate, user, eventName);
            time = sql.getSQLCandidates().getEventTimeByCandidateAndEventName(eventName, candidate);
        });
        openPage(user, CandidateViewPage.class, candidate.getId())
                .goToTab(CandidateViewPage.Tabs.EVENTS, EventsTab.class)
                .getEventTable()
                .checkTableVisibility()
                .checkEventVisible(eventName, true)
                .openEventForDetailView(eventName)
                .checkEvent(eventName, date, candidate, user)
                .checkButtons(true);
    }

    @Test
    @AllureId("686")
    @DisplayName("ТК4. Удаление встречи")
    public void deleteEvents() {
        step("Подготовка ТД", () -> {
            candidateManager.addEvent(candidate, user, eventName);
            time = sql.getSQLCandidates().getEventTimeByCandidateAndEventName(eventName, candidate);
        });
        openPage(user, CandidateViewPage.class, candidate.getId())
                .goToTab(CandidateViewPage.Tabs.EVENTS, EventsTab.class)
                .getEventTable()
                .checkTableVisibility()
                .checkEventVisible(eventName, true)
                .deleteEvent(eventName);
        new ModalWindow("Удалить встречу?").clickButton("Удалить");
        page(EventsTab.class)
                .checkPresenceEvents(false);
    }

    @Test
    @AllureId("687")
    @DisplayName("ТК5. Изменение встречи")
    public void editEvent() {
        String editedName = "Измененная встреча";
        String newDate = Timestamp.valueOf(LocalDateTime.now().plusMinutes(30)).toString().substring(0, 16);
        String newTime = convertStringToLocalDateTime(newDate, "yyyy-MM-dd HH:mm", "HH:mm", 0);
        String newTimeEnd = convertStringToLocalDateTime(newDate, "yyyy-MM-dd HH:mm", "HH:mm", 1);
        step("Подготовка ТД", () -> {
            candidateManager.addEvent(candidate, user, eventName);
            time = sql.getSQLCandidates().getEventTimeByCandidateAndEventName(eventName, candidate);
        });
        openPage(user, CandidateViewPage.class, candidate.getId())
                .goToTab(CandidateViewPage.Tabs.EVENTS, EventsTab.class)
                .getEventTable()
                .checkTableVisibility()
                .openEventForDetailView(eventName)
                .clickEditButton();
        step("Внести изменения во встречу", () ->
                new EventEditModalWindow("Изменить встречу")
                        .fillField(DESCRIPTION, " Описание для отредактированной встречи")
                        .fillField(TIME_FROM, newTime)
                        .fillField(MEETING_THEME, editedName)
                        .checkField(TIME_TO, newTimeEnd)
                        .clickSaveMeeting(true));
        step("Проверить сохранение изменений во встрече", () ->
                page(CandidateViewPage.class)
                        .goToTab(CandidateViewPage.Tabs.EVENTS, EventsTab.class)
                        .getEventTable()
                        .checkTableVisibility()
                        .openEventForDetailView(editedName)
                        .checkEvent(editedName, newTime, candidate, user)
                        .checkField("Дата события", newTimeEnd)
                        .checkField("Описание", "Описание для отредактированной встречи")
        );
    }

    @Test
    @AllureId("735")
    @DisplayName("ТК6. Проверка сортировки назначенных встреч")
    public void sortingOfEvents() {
        step("Подготовка ТД", () -> {
            candidateManager.addEvent(candidate, user, eventName);
            candidateManager.addEvent(candidate, user, eventName + " 30 min", 30);
            candidateManager.addEvent(candidate, user, eventName + " 1 day", 1440);
            time = sql.getSQLCandidates().getEventTimeByCandidateAndEventName(eventName, candidate);
        });
        openPage(user, CandidateViewPage.class, candidate.getId())
                .goToTab(CandidateViewPage.Tabs.EVENTS, EventsTab.class)
                .getEventTable()
                .checkTableVisibility()
                .checkCountEvents(3)
                .checkListValues(NAME, List.of(eventName, eventName + " 30 min", eventName + " 1 day"));
    }
}
