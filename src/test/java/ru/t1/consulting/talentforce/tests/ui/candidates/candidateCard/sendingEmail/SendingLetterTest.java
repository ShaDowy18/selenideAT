package ru.t1.consulting.talentforce.tests.ui.candidates.candidateCard.sendingEmail;

import io.qameta.allure.*;
import org.junit.jupiter.api.*;
import ru.t1.consulting.talentforce.config.TestConfig;
import ru.t1.consulting.talentforce.db.model.CandidateModel;
import ru.t1.consulting.talentforce.db.model.UserModel;
import ru.t1.consulting.talentforce.pages.candidates.CandidateViewPage;
import ru.t1.consulting.talentforce.pages.elements.tabs.MainNavigationSidebar;
import ru.t1.consulting.talentforce.pages.users.MailSettingsPage;
import ru.t1.consulting.talentforce.tests.BaseTest;
import ru.t1.consulting.talentforce.utils.annotation.Priority;
import ru.t1.consulting.talentforce.utils.annotation.PriorityLevel;
import ru.t1.consulting.talentforce.utils.annotation.Ui;

import static io.qameta.allure.Allure.step;
import static ru.t1.consulting.talentforce.steps.LoginSteps.openPage;
import static ru.t1.consulting.talentforce.testdata.entitiesManager.CandidateManager.MeansOfCommunication.EMAIL;
import static ru.t1.consulting.talentforce.utils.extentions.UiTestExtension.idRoleAutoRecruiter;


@Ui
@Owner("atsurupa")
@TmsLink("HRCRM-1667")
@Priority(PriorityLevel.HIGH)
@Epic("Кандидаты")
@Feature("Карточка кандидата")
@DisplayName("Отправка письма из карточки кандидата")
@Story("Отправка письма из карточки кандидата")
public class SendingLetterTest extends BaseTest {

    private static final String mailTemplate = "Анкета СБ - АТ";
    private static final String subject = "Анкета СБ заполнена. Кандидат ";
    private static final String candidateVariable = "$hrpac_candidates^name";
    private UserModel user;
    private CandidateModel candidate;
    private String email;

    @BeforeAll
    public static void createTemplate() {
        sql.createEmailTemplate(mailTemplate, subject + candidateVariable);
    }

    @AfterAll
    public static void deleteTemplate() {
        sql.deleteEmailTemplate(mailTemplate);
    }

    @BeforeEach
    public void prepareTD() {
        user = userManager.createUser(idRoleAutoRecruiter);
        userManager.configureOutboundEmail(user);
        candidate = candidateManager.createCandidate();
        email = sql.getSQLCandidates().getValueCommunication(candidate.getId(), EMAIL);

    }

    @AfterEach
    public void deleteTD() {
        candidateManager.deleteCandidate(candidate);
        userManager.deleteUser(user);
    }

    @Test
    @AllureId("605")
    @DisplayName("ТК1. Не заполнен e-mail")
    public void emptyEmail() {
        step("Подготовка ТД - У кандидата не заполнено средство связи \"E-mail\"", () ->
                sql.getSQLCandidates().deleteMeansOfCommunication(email, candidate.getId()));
        openPage(user, CandidateViewPage.class, candidate.getId())
                .checkSendEmail(false);
    }

    @Test
    @AllureId("538")
    @DisplayName("ТК2. Указано несколько e-mail")
    public void fewEmails() {
        step("Подготовка ТД - У кандидата заполнено несколько средств связи с типом \"E-mail\"", () -> {
            candidateManager.addMeanOfCommunication(candidate, EMAIL, "test@email.ru");
            openPage(user, MailSettingsPage.class, user.getId())
                    .inputSelectField("Почтовая служба", "Yandex")
                    .inputField("Имя пользователя", TestConfig.config.mailLogin())
                    .inputField("Почта", TestConfig.config.mailLogin())
                    .inputField("Пароль для приложений", TestConfig.config.mailPassword())
                    .clickSave();
            new MainNavigationSidebar().logOut();
        });
        openPage(user, CandidateViewPage.class, candidate.getId())
                .clickSendEmail()
                .setSwitchFromWho(true)
                .checkValueFieldsDefault(email, candidate, TestConfig.config.mailLogin())
                .inputMessageText("Тестовое сообщение")
                .clickSend(true);
    }

    @Test
    @AllureId("537")
    @DisplayName("ТК3. Указан один e-mail. Заполнение сообщения из шаблона")
    public void oneEmailAndTemplateMessage() {
        openPage(user, CandidateViewPage.class, candidate.getId())
                .clickSendEmail()
                .selectTemplateEmail(mailTemplate)
                .checkFieldValueTheme(subject + candidate.getName())
                .checkMessageText("Автоматическая рассылка команды TalentForce")
                .clickCancel();
    }

    @Test
    @AllureId("1231")
    @Tag("Smoke")
    @DisplayName("ТК4. Отправки письма с вложением")
    public void withAttachment() {
        step("Подготовка ТД ", () ->
                openPage(user, MailSettingsPage.class, user.getId())
                        .inputSelectField("Почтовая служба", "Yandex")
                        .inputField("Имя пользователя", TestConfig.config.mailLogin())
                        .inputField("Почта", TestConfig.config.mailLogin())
                        .inputField("Пароль для приложений", TestConfig.config.mailPassword())
                        .clickSave());
        openPage(CandidateViewPage.class, candidate.getId())
                .clickSendEmail()
                .attachFile("src/test/resources/file/test_document.docx", true)
                .checkAttachedFile("test_document.docx")
                .checkCountOfAttachedFile(1)
                .attachFile("src/test/resources/file/10mb-file.docx", true)
                .checkAttachedFile("10mb-file.docx")
                .checkCountOfAttachedFile(3)
                .deleteAttachedFile("10mb-file.docx")
                .checkCountOfAttachedFile(2)
                .inputMessageText("Тестовое сообщение")
                .clickSend(true);
    }
}
