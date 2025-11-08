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
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.stream.Collectors;

import static io.qameta.allure.Allure.step;
import static org.assertj.core.api.Assertions.assertThat;
import static ru.t1.consulting.talentforce.pages.BasePage.convertDate;
import static ru.t1.consulting.talentforce.steps.LoginSteps.openPage;

@Ui
@Owner("atsurupa")
@TmsLink("HRCRM-11905")
@Priority(PriorityLevel.HIGH)
@Epic("Кандидаты")
@Feature("Карточка кандидата")
@DisplayName("Отправка письма из карточки кандидата")
@Story("Проверка подстановки значений переменных из шаблона письма")
public class CandidateVariablesFromEmailTemplateTest extends BaseTest {

    private static final String mailTemplate = "Автотест подстановки переменных кандидата";
    private static final String subject = "Уведомление кандидата ";
    private UserModel user;
    private CandidateModel candidate;
    private MailHelper mailHelper;
    private String gender;
    private String birthDate;
    private String communication;
    private String skill;
    private String tag;
    private String dateStartExp;
    private String dateEndExp;

    @BeforeAll
    public static void createTemplate() throws IOException {
        String body = Files.readString(Paths.get("src/test/resources/file/mailTemplates/Email_template_with_candidate_variables.txt"));
        sql.createEmailTemplate(mailTemplate, subject + "$hrpac_candidates^name", body, "email");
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
        gender = candidate.getGender();
        if (gender.equals("MALE")) gender = "Мужчина";
        else if (gender.equals("FEMALE")) gender = "Женщина";
        birthDate = convertDate(candidate.getBirth_date(), "yyyy-MM-dd", "dd.MM.yyyy");
        List<String> communications = sql.getSQLCandidates().getCommunications(candidate);
        communication = String.join("/", communications);
        communication = communication.substring(0, communication.length() - 1);
        dateStartExp = LocalDate.now().minusDays(1000).format(DateTimeFormatter.ofPattern("dd.MM.yyyy"));
        dateEndExp = LocalDate.now().minusDays(500).format(DateTimeFormatter.ofPattern("dd.MM.yyyy"));
        List<String> skills = sql.getSQLCandidates().getCandidateSkills(candidate.getId());
        skill = String.join(", ", skills);
        List<String> tags = sql.getSQLCandidates().getCandidateTags(candidate.getId()).stream()
                .distinct()
                .collect(Collectors.toList());
        tag = String.join("/", tags);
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
    @AllureId("25165")
    @DisplayName("ТК5. Проверка переменных шаблона письма по кандидату")
    public void checkVariablesFromTemplate() {
        mailHelper = new MailHelper(TestConfig.config.mailLogin()).startListening();
        openPage(CandidateViewPage.class, candidate.getId())
                .clickSendEmail()
                .selectTemplateEmail(mailTemplate)
                .checkFieldValueTheme(subject + candidate.getName())
                .checkMessageText(candidate.getName() + ", здравствуйте!",
                        "Ваши данные:",
                        "Пол: " + gender,
                        "Дата рождения: " + birthDate,
                        "Гражданство: РОССИЯ ",
                        "Локация: " + candidate.getCity(),
                        "Средства связи: " + communication,
                        "нач. периода: " + dateStartExp,
                        "конец периода: " + dateEndExp,
                        "Период: 1 год",
                        "Компания: TalentForce",
                        "Должность: Специалист по автотестированию",
                        "Описание опыта работы: Автотестил как мог",
                        "Желаемая ЗП: " + candidate.getSalary().setScale(0),
                        "Валюта: ₽",
                        "Тип: empty",
                        "Повышение квалификации: ",
                        "Организация: GeekBrains",
                        "Название курса: QA Automation",
                        "Год окончания: 2020",
                        "Учебное заведение: НИУ МЭИ",
                        "Специализация: Тестировщик от 0 до PRO",
                        "Год окончания: 2018",
                        "Уровень образования: Доктор наук",
                        "Владение языком: Йоруба",
                        "Уровень: B2",
                        "Навыки: " + skill,
                        "Теги: " + tag)
                .clickSend(true);
        step("Проверить содержание отправленного письма", () -> assertThat(mailHelper.getMessageBody(MessageFilter.builder()
                .subject(subject + candidate.getName()).build()))
                .contains(candidate.getName() + ", здравствуйте!")
                .contains("Ваши данные:")
                .contains("Пол: " + gender)
                .contains("Дата рождения: " + birthDate)
                .contains("Гражданство: РОССИЯ")
                .contains("Локация: " + candidate.getCity())
                .contains("Средства связи: " + communication)
                .contains("нач. периода: " + dateStartExp)
                .contains("конец периода: " + dateEndExp)
                .contains("Период: 1 год")
                .contains("Компания: TalentForce")
                .contains("Должность: Специалист по автотестированию")
                .contains("Описание опыта работы: Автотестил как мог")
                .contains("Желаемая ЗП: " + candidate.getSalary().setScale(0))
                .contains("Валюта: ₽")
                .contains("Тип: empty")
                .contains("Повышение квалификации:")
                .contains("Организация: GeekBrains")
                .contains("Название курса: QA Automation")
                .contains("Год окончания: 2020")
                .contains("Учебное заведение: НИУ МЭИ")
                .contains("Специализация: Тестировщик от 0 до PRO")
                .contains("Год окончания: 2018")
                .contains("Уровень образования: Доктор наук")
                .contains("Владение языком: Йоруба")
                .contains("Уровень: B2")
                .contains("Навыки: " + skill)
                .contains("Теги: " + tag));
    }
}
