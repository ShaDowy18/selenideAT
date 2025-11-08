package ru.t1.consulting.talentforce.tests.ui.candidates.candidateCard;

import io.qameta.allure.*;
import org.junit.jupiter.api.*;
import ru.t1.consulting.talentforce.db.model.CandidateModel;
import ru.t1.consulting.talentforce.db.model.UserModel;
import ru.t1.consulting.talentforce.pages.candidates.CandidateViewPage;
import ru.t1.consulting.talentforce.testdata.faker.GeneratorTestData;
import ru.t1.consulting.talentforce.tests.BaseTest;
import ru.t1.consulting.talentforce.utils.annotation.Priority;
import ru.t1.consulting.talentforce.utils.annotation.PriorityLevel;
import ru.t1.consulting.talentforce.utils.annotation.Ui;
import ru.t1.consulting.talentforce.utils.extentions.UiTestExtension;

import static com.codeborne.selenide.Selenide.page;
import static ru.t1.consulting.talentforce.pages.candidates.CandidateViewPage.CandidateValues.COMMUNICATIONS;
import static ru.t1.consulting.talentforce.steps.LoginSteps.openPage;
import static ru.t1.consulting.talentforce.testdata.entitiesManager.CandidateManager.MeansOfCommunication.*;

@Ui
@Owner("atsurupa")
@TmsLink("HRCRM-2103")
@Priority(PriorityLevel.HIGH)
@Epic("Кандидаты")
@Feature("Карточка кандидата")
@DisplayName("Средства связи")
@Story("Редактирование средств связи из карточки кандидата")
public class EditingMeansOfCommunicationTest extends BaseTest {

    private UserModel user;
    private CandidateModel candidate;

    @BeforeEach
    public void preparedTD() {
        user = userManager.createUser(UiTestExtension.idRoleAutoRecruiter);
        candidate = candidateManager.createCandidateWithRequiredFields(user);
    }

    @AfterEach
    public void deleteTD() {
        userManager.deleteUser(user);
        candidateManager.deleteCandidate(candidate);
    }

    @Test
    @AllureId("635")
    @Tag("Smoke")
    @DisplayName("ТК1. Добавление средства связи")
    public void editCommunications() {
        String phoneNumberRnd = new GeneratorTestData().getFullPhoneNumber();
        openPage(user, CandidateViewPage.class, candidate.getId())
                .checkContactsCount(0)
                .addContact()
                .checkContactsWindow()
                .clickAddNewContact()
                .addNewContact(LINKED_IN, "https://linkedin.com/")
                .clickAddNewContact()
                .addNewContact(SKYPE, "testSkype")
                .clickAddNewContact()
                .addNewContact(PHONE_NUMBER, phoneNumberRnd)
                .clickAddNewContact()
                .addNewContact(EMAIL, "testEmail@nota.tech")
                .clickAddNewContact()
                .addNewContact(SITE, "https://www.website.com/")
                .clickAddNewContact()
                .addNewContact(HABR, "https://career.habr.com/")
                .clickAddNewContact()
                .addNewContact(TELEGRAM, "testTelegram")
                .clickAddNewContact()
                .addNewContact(FACEBOOK, "https://www.facebook.com/")
                .clickAddNewContact()
                .addNewContact(VK, "https://www.vk.com/")
                .clickAddNewContact()
                .addNewContact(INSTAGRAM, "https://www.instagram.com/")
                .clickAddNewContact()
                .addNewContact(FREELANCE, "https://www.freelance.ru/")
                .clickAddNewContact()
                .addNewContact(ICQ, "https://www.icq.com/")
                .clickAddNewContact()
                .addNewContact(LIVE_JOURNAL, "https://www.livejournal.com/")
                .clickAddNewContact()
                .addNewContact(MY_CIRCLE, "https://career.habr.com/")
                .clickButtonReady()
                .checkVisible(false);
        page(CandidateViewPage.class)
                .checkContactsCount(14)
                .checkContact(PHONE_NUMBER, phoneNumberRnd);

    }

    @Test
    @AllureId("1404")
    @Tag("Smoke")
    @DisplayName("ТК2. Удаление средств связи")
    public void deleteCommunications() {
        candidateManager.addMeanOfCommunication(candidate, PHONE_NUMBER);
        String phoneNumber = sql.getSQLCandidates().getValueCommunication(candidate.getId(), PHONE_NUMBER);
        openPage(user, CandidateViewPage.class, candidate.getId())
                .checkContactsCount(1)
                .addContact()
                .deleteCommunication(phoneNumber)
                .clickButtonReady();
        page(CandidateViewPage.class)
                .checkContactsCount(0)
                .checkDataAbsenceInField(COMMUNICATIONS);
    }
}