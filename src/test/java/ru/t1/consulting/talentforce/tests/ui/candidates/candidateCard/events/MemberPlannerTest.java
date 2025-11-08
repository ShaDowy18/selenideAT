package ru.t1.consulting.talentforce.tests.ui.candidates.candidateCard.events;

import io.qameta.allure.*;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import ru.t1.consulting.talentforce.db.model.CandidateModel;
import ru.t1.consulting.talentforce.db.model.UserModel;
import ru.t1.consulting.talentforce.pages.candidates.CandidateViewPage;
import ru.t1.consulting.talentforce.pages.users.UsersEditPage;
import ru.t1.consulting.talentforce.tests.BaseTest;
import ru.t1.consulting.talentforce.utils.annotation.Priority;
import ru.t1.consulting.talentforce.utils.annotation.PriorityLevel;
import ru.t1.consulting.talentforce.utils.annotation.Ui;
import ru.t1.consulting.talentforce.utils.extentions.UiTestExtension;

import java.io.IOException;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.time.LocalTime;

import static com.codeborne.selenide.Selenide.page;
import static ru.t1.consulting.talentforce.pages.users.UsersEditPage.Sections.GENERAL;
import static ru.t1.consulting.talentforce.steps.LoginSteps.openPage;

@Ui
@TmsLink("HRCRM-10900")
@Owner("atsurupa")
@Priority(PriorityLevel.HIGH)
@Epic("Кандидаты")
@Feature("Карточка кандидата")
@DisplayName("События")
@Story("Создание встречи (календарь TF)")
public class MemberPlannerTest extends BaseTest {

    private UserModel user;
    private CandidateModel candidate;
    private String eventName;
    private LocalTime timeFrom;
    private LocalTime timeTo;
    private LocalTime timeOpen;


    @BeforeEach
    public void createTD() throws IOException {
        user = userManager.createUser(UiTestExtension.idRoleAutoRecruiter);
        candidate = candidateManager.createCandidate();

        eventName = "Занятое время для АТ 690";
        LocalDateTime time = LocalDateTime.now();
        time = time.withSecond(0).withNano(0).plusMinutes((90 - time.getMinute()) % 30).plusDays(1);
        timeFrom = time.minusHours(3).toLocalTime();
        timeTo = timeFrom.plusHours(1);
        timeOpen = timeFrom.minusHours(1);

        Timestamp localTimeFrom = Timestamp.valueOf(time.minusHours(6));
        Timestamp localTimeTo = Timestamp.valueOf(time.minusHours(5));
        candidateManager.addEvent(candidate, user, eventName, localTimeFrom, localTimeTo);


        openPage(user, UsersEditPage.class, user.getId())
                .goToSection(GENERAL, UsersEditPage.GeneralSettings.class)
                .inputText("Почта", "talent.force690@nota.tech")
                .clickSave();
        openPage(CandidateViewPage.class, candidate.getId());
    }

    @AfterEach
    public void deleteTD() {
        userManager.deleteUser(user);
        candidateManager.deleteCandidate(candidate);
        candidateManager.deleteEvent(eventName);
    }

    @Test
    @AllureId("690")
    @DisplayName("ТК5. Проверка отображения графика свободного времени")
    public void memberPlanner() {
        page(CandidateViewPage.class)
                .clickCreateMeeting()
                .selectDate(1)
                .checkMemberPlanner(user, timeFrom, timeTo, true)
                .checkMemberPlanner(user, timeOpen, timeFrom, false);
    }

}
