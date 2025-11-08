package ru.t1.consulting.talentforce.tests.ui.omnichannel.email;

import io.qameta.allure.AllureId;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.TmsLink;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import ru.t1.consulting.talentforce.db.model.CandidateModel;
import ru.t1.consulting.talentforce.db.model.UserModel;
import ru.t1.consulting.talentforce.pages.candidates.CandidateViewPage;
import ru.t1.consulting.talentforce.pages.candidates.CandidateViewPage.Tabs;
import ru.t1.consulting.talentforce.pages.elements.modalwindows.candidates.NewEmailSendModalWindow;
import ru.t1.consulting.talentforce.tests.BaseTest;
import ru.t1.consulting.talentforce.utils.annotation.Priority;
import ru.t1.consulting.talentforce.utils.annotation.PriorityLevel;
import ru.t1.consulting.talentforce.utils.annotation.Ui;
import ru.t1.consulting.talentforce.utils.extentions.UiTestExtension;

import java.time.LocalDateTime;

import static com.codeborne.selenide.Selenide.page;
import static io.qameta.allure.Allure.step;
import static ru.t1.consulting.talentforce.steps.LoginSteps.openPage;
import static ru.t1.consulting.talentforce.testdata.entitiesManager.CandidateManager.MeansOfCommunication.EMAIL;

@Ui
@TmsLink("HRCRM-4766")
@Priority(PriorityLevel.MEDIUM)
@Epic("Омниканальность")
@Feature("E-mail")
@DisplayName("Отправка e-mail через \"Коммуникации\"")
public class SendingEmailFromCommunicationsTest extends BaseTest {

    private final LocalDateTime dateSendEmail = LocalDateTime.now();
    private UserModel user;
    private CandidateModel candidate;
    private String email;
    private String nameCandidate;
    private String mainEmail;
    private String senderName;
    private String senderAddress;
    private String lastNameUser;

    @BeforeEach
    public void setUp() {
        user = userManager.createUser(UiTestExtension.idRoleAutoRecruiter);
        step("Подготовка ТД: создание кандидата", () -> {
            candidate = candidateManager.createCandidate();
            // userManager.enableOutboundEmail(getRecruiter().getLogin(),true);
            email = sql.getSQLCandidates().getValueCommunication(candidate.getId(), EMAIL);
            nameCandidate = sql.getSQLCandidates().getCandidateByID(candidate.getId()).getLast_name() + " " + sql.getSQLCandidates().getCandidateByID(candidate.getId()).getFirst_name();
            mainEmail = sql.getSQLCandidates().getCandidateMainEmail(candidate.getId());
            senderAddress = sql.getSendersAddressOutboundEmail("rrecruter");
            senderName = sql.getSendersNameOutboundEmail("rrecruter");
            lastNameUser = sql.getUserByUserName("rrecruter").getLast_name(); //фамилия рекрутера
        });

    }

    @Test
    @AllureId("661")
    @Disabled
    @DisplayName("ТК1. У кандидата не заполнен e-mail")
    public void candidateWithoutEmail() {
        step("Подготовка ТД: удаление E-mail", () -> sql.getSQLCandidates().deleteMeansOfCommunication(email, candidate.getId()));
        openPage(user, CandidateViewPage.class, candidate.getId())
                .checkButtonActivity("Отправить E-mail", false);
    }

    @Test
    @AllureId("546")
    @Disabled
    @DisplayName("ТК2. У кандидата заполнен e-mail")
    public void candidateWithEmail() {
        String messageText = "HRCRM-4766 Тестовое сообщение";
        openPage(user, CandidateViewPage.class, candidate.getId())
                .clickSendEmail();
        page(NewEmailSendModalWindow.class)
                .checkFieldValueTo(nameCandidate)
                .checkFieldValueTo(mainEmail)
                .checkFieldValueTheme("без темы")
                .setSwitchFromWho(true)
                .checkFieldValueFrom(senderName)
                .checkFieldValueFrom(senderAddress)
                .inputMessageText(messageText)
                .clickSend(true);
        page(CandidateViewPage.class)
                .goToTab(Tabs.COMMUNICATIONS)
                .getCommunicationBlock()
                .getMessageItem()
                .checkText(messageText)
                .checkEmailSender(senderAddress)
                .checkEmailRecipient(mainEmail)
                .checkEmailSubject("без темы")
                .checkAuthor(lastNameUser)
                .checkSendFrom("Email")
                .checkDate(dateSendEmail);
    }
}
