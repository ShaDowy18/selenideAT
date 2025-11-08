package ru.t1.consulting.talentforce.tests.ui.candidates.candidateCard.events;

import io.qameta.allure.*;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import ru.t1.consulting.talentforce.db.model.CandidateModel;
import ru.t1.consulting.talentforce.db.model.UserModel;
import ru.t1.consulting.talentforce.pages.candidates.CandidateViewPage;
import ru.t1.consulting.talentforce.pages.elements.Alert;
import ru.t1.consulting.talentforce.tests.BaseTest;
import ru.t1.consulting.talentforce.utils.annotation.Priority;
import ru.t1.consulting.talentforce.utils.annotation.PriorityLevel;
import ru.t1.consulting.talentforce.utils.annotation.Ui;
import ru.t1.consulting.talentforce.utils.extentions.UiTestExtension;

import java.time.LocalDateTime;

import static com.codeborne.selenide.Selenide.page;
import static ru.t1.consulting.talentforce.pages.elements.modalwindows.candidates.EventEditModalWindow.EventSwitchers.SENT_EMAIL;
import static ru.t1.consulting.talentforce.pages.elements.modalwindows.candidates.EventEditModalWindow.NewEventField.*;
import static ru.t1.consulting.talentforce.steps.LoginSteps.openPage;

@Ui
@TmsLink("HRCRM-10900")
@Owner("atsurupa")
@Priority(PriorityLevel.MEDIUM)
@Epic("Кандидаты")
@Feature("Карточка кандидата")
@DisplayName("События")
@Story("Негативные проверки")
public class NegativeChecksOfEventTest extends BaseTest {

    private UserModel user;
    private CandidateModel candidate;

    @BeforeEach
    void createTD() {
        user = userManager.createUser(UiTestExtension.idRoleAutoRecruiter);
        userManager.configureOutboundEmail(user);
        candidate = candidateManager.createCandidate();
        sql.getSQLUsers().setClosingHoursOfWork("00");
        openPage(user, CandidateViewPage.class, candidate.getId());
    }

    @AfterEach
    void deleteTD() {
        sql.getSQLUsers().setClosingHoursOfWork("17");
        userManager.deleteUser(user);
        candidateManager.deleteCandidate(candidate);
    }

    @Test
    @AllureId("689")
    @DisplayName("ТК1. Сохранения встречи без заполнения обязательных полей")
    public void emptyEventWindow() {
        page(CandidateViewPage.class)
                .clickCreateMeeting()
                .clickSaveMeeting(false)
                .checkValidationField(MEETING_THEME);
    }

    @Test
    @AllureId("27752")
    @DisplayName("ТК2. Выбор прошедшей даты")
    public void pastDate() {
        page(CandidateViewPage.class)
                .clickCreateMeeting()
                .checkDisablePastDate();
    }

    @Test
    @AllureId("27753")
    @DisplayName("ТК3. Валидация времени окончания")
    public void validateTime() {
        String timeEnd = LocalDateTime.now().withSecond(0).withNano(0).minusMinutes(60).toLocalTime().toString();
        page(CandidateViewPage.class)
                .clickCreateMeeting()
                .fillField(TIME_TO, timeEnd)
                .clickSaveMeeting(false)
                .checkValidationField(TIME_FROM)
                .checkValidationField(TIME_TO);
    }

    @Test
    @AllureId("27754")
    @DisplayName("ТК4. Отправка письма при создании встречи без настроенной почты")
    public void sendingEmailWithoutMailSettings() {
        page(CandidateViewPage.class)
                .clickCreateMeeting()
                .fillField(MEETING_THEME, "АТ 27754")
                .setSwitch(SENT_EMAIL, true)
                .clickSaveMeeting(true);
        new Alert()
                .checkAlert("Ошибка отправки почты. Обратитесь к администратору за помощью", false);
        new Alert("Встреча запланирована")
                .checkAlert("Ответы от участников будут направлены на вашу почту", true);
    }

}
