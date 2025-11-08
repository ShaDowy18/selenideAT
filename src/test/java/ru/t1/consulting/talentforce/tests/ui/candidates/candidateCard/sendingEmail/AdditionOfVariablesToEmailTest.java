package ru.t1.consulting.talentforce.tests.ui.candidates.candidateCard.sendingEmail;

import io.qameta.allure.*;
import org.junit.jupiter.api.*;
import ru.t1.consulting.talentforce.config.TestConfig;
import ru.t1.consulting.talentforce.db.model.CandidateModel;
import ru.t1.consulting.talentforce.db.model.UserModel;
import ru.t1.consulting.talentforce.helper.mail.MailHelper;
import ru.t1.consulting.talentforce.helper.mail.MessageFilter;
import ru.t1.consulting.talentforce.pages.candidates.CandidateViewPage;
import ru.t1.consulting.talentforce.pages.users.MailSettingsPage;
import ru.t1.consulting.talentforce.tests.BaseTest;
import ru.t1.consulting.talentforce.utils.annotation.Priority;
import ru.t1.consulting.talentforce.utils.annotation.PriorityLevel;
import ru.t1.consulting.talentforce.utils.annotation.Ui;
import ru.t1.consulting.talentforce.utils.extentions.UiTestExtension;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;

import static io.qameta.allure.Allure.step;
import static org.assertj.core.api.Assertions.assertThat;
import static ru.t1.consulting.talentforce.steps.LoginSteps.openPage;

@Ui
@Owner("atsurupa")
@TmsLink("HRCRM-11905")
@Priority(PriorityLevel.MEDIUM)
@Epic("Кандидаты")
@Feature("Карточка кандидата")
@DisplayName("Отправка письма из карточки кандидата")
@Story("Проверка подстановки значений переменных из шаблона письма")
public class AdditionOfVariablesToEmailTest extends BaseTest {

    private static final String mailTemplate = "Автотест переменные пользователя";
    private static final String subject = "Приветствие кандидата";
    private UserModel user;
    private CandidateModel candidate;
    private String phone;
    private MailHelper mailHelper;

    @BeforeAll
    public static void createTemplate() throws IOException {
        String body = Files.readString(Paths.get("src/test/resources/file/mailTemplates/Email_template_with_user_variables.txt"));
        sql.createEmailTemplate(mailTemplate, subject, body, "email");
    }

    @AfterAll
    public static void deleteTemplate() {
        sql.deleteEmailTemplate(mailTemplate);
    }

    @BeforeEach
    public void prepareTD() {
        user = userManager.createUser(UiTestExtension.idRoleAutoRecruiter);
        userManager.configureOutboundEmail(user);
        candidate = candidateManager.createCandidate();
        openPage(user, MailSettingsPage.class, user.getId())
                .inputSelectField("Почтовая служба", "Yandex")
                .inputField("Имя пользователя", TestConfig.config.mailLogin())
                .inputField("Почта", TestConfig.config.mailLogin())
                .inputField("Пароль для приложений", TestConfig.config.mailPassword())
                .clickSave();
    }

    @AfterEach
    public void deleteTD() {
        candidateManager.deleteCandidate(candidate);
        userManager.deleteUser(user);
    }

    @Test
    @AllureId("25116")
    @DisplayName("ТК3. Проверка добавления переменной в письмо после подстановки значений переменных шаблона")
    public void checkVariablesFromTemplate() {
        phone = user.getPhone_mobile()
                .replace("(", "")
                .replace(")", "")
                .replace("-", "")
                .replace(" ", "");
        mailHelper = new MailHelper(TestConfig.config.mailLogin()).startListening();
        openPage(CandidateViewPage.class, candidate.getId())
                .clickSendEmail()
                .selectTemplateEmail(mailTemplate)
                .checkFieldValueTheme(subject)
                .checkMessageText("ФИО: " + user.getLast_name() + " " + user.getFirst_name(),
                        "Должность: " + user.getTitle(),
                        "Мобильный телефон: " + phone)
                .inputMessageText("$hrpac_candidates^name, здравствуйте!")
                .clickSend(true);
        step("Проверить содержание отправленного письма", () -> assertThat(
                mailHelper.getMessageBody(MessageFilter.builder()
                        .subject(subject).build()))
                .contains(candidate.getName() + ", здравствуйте!")
                .contains("ФИО: " + user.getLast_name() + " " + user.getFirst_name())
                .contains("Должность: " + user.getTitle())
                .contains("Мобильный телефон: " + phone));
    }

    @Test
    @AllureId("25118")
    @DisplayName("ТК4. Проверка удаления переменных без значений при выборе шаблона письма")
    public void deleteVariablesFromTemplate() {
        step("Подготовка ТД", () -> {
            userManager.deleteValue(user, "title");
            userManager.deleteValue(user, "phone_mobile");
        });
        mailHelper = new MailHelper(TestConfig.config.mailLogin()).startListening();
        openPage(CandidateViewPage.class, candidate.getId())
                .clickSendEmail()
                .selectTemplateEmail(mailTemplate)
                .checkFieldValueTheme(subject)
                .checkMessageText("ФИО: " + user.getLast_name() + " " + user.getFirst_name(),
                        "Должность: ",
                        "Мобильный телефон: ")
                .clickSend(true);
        step("Проверить содержание отправленного письма", () -> assertThat(
                mailHelper.getMessageBody(MessageFilter.builder()
                        .subject(subject).build()))
                .contains("ФИО: " + user.getLast_name() + " " + user.getFirst_name())
                .contains("Должность: ")
                .contains("Мобильный телефон: "));
    }

}
