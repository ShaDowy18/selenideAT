package ru.t1.consulting.talentforce.tests.ui.candidates.candidateCard.sendingEmail;

import io.qameta.allure.*;
import org.junit.jupiter.api.*;
import ru.t1.consulting.talentforce.config.TestConfig;
import ru.t1.consulting.talentforce.db.model.CandidateModel;
import ru.t1.consulting.talentforce.db.model.UserModel;
import ru.t1.consulting.talentforce.db.model.VacancyModel;
import ru.t1.consulting.talentforce.helper.mail.MailHelper;
import ru.t1.consulting.talentforce.helper.mail.MessageFilter;
import ru.t1.consulting.talentforce.pages.candidates.CandidateViewPage;
import ru.t1.consulting.talentforce.pages.elements.Alert;
import ru.t1.consulting.talentforce.pages.elements.modalwindows.candidates.NewEmailSendModalWindow;
import ru.t1.consulting.talentforce.pages.users.MailSettingsPage;
import ru.t1.consulting.talentforce.tests.BaseTest;
import ru.t1.consulting.talentforce.utils.annotation.Priority;
import ru.t1.consulting.talentforce.utils.annotation.PriorityLevel;
import ru.t1.consulting.talentforce.utils.annotation.Ui;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;

import static com.codeborne.selenide.Selenide.page;
import static io.qameta.allure.Allure.step;
import static org.assertj.core.api.Assertions.assertThat;
import static ru.t1.consulting.talentforce.pages.BasePage.convertStringToLocalDateTime;
import static ru.t1.consulting.talentforce.steps.LoginSteps.openPage;
import static ru.t1.consulting.talentforce.testdata.entitiesManager.VacancyManager.Grades.grade3;
import static ru.t1.consulting.talentforce.testdata.entitiesManager.VacancyManager.Grades.grade4;
import static ru.t1.consulting.talentforce.utils.extentions.UiTestExtension.adminAT;
import static ru.t1.consulting.talentforce.utils.extentions.UiTestExtension.idRoleAutoRecruiter;

@Ui
@Owner("atsurupa")
@TmsLink("HRCRM-11905")
@Priority(PriorityLevel.HIGH)
@Epic("Кандидаты")
@Feature("Карточка кандидата")
@DisplayName("Отправка письма из карточки кандидата")
@Story("Проверка подстановки значений переменных из шаблона письма")
public class VacancyVariablesFromEmailTemplateTest extends BaseTest {

    private static final String mailTemplate = "Автотест подстановки переменных вакансии";
    private static final String subject = "Уведомление кандидата ";
    private UserModel user;
    private CandidateModel candidate;
    private VacancyModel vacancy;
    private VacancyModel vacancy2;
    private String date;
    private String date2;
    private String project;
    private String project2;
    private MailHelper mailHelper;

    @BeforeAll
    public static void createTemplate() throws IOException {
        String body = Files.readString(Paths.get("src/test/resources/file/mailTemplates/Email_template_with_vacancy_variables.txt"));
        sql.createEmailTemplate(mailTemplate, subject + "$hrpac_candidates^name", body, "email");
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
        vacancy = vacancyManager.createVacancy();
        vacancy2 = vacancyManager.createVacancy(user);
        candidateManager.addCandidateToVacancy(candidate, vacancy);
        date = convertStringToLocalDateTime(String.valueOf(vacancy.getDate_entered()).substring(0, 19),
                "yyyy-MM-dd HH:mm:ss", "dd.MM.yyyy HH:mm", 3);
        project = sql.getSQLVacancies().getProject(vacancy.getProject_id_c());
        sql.getSQLVacancies().addProjectDescription(vacancy.getProject_id_c(), "Описание " + project);
    }

    @AfterEach
    public void deleteTD() {
        candidateManager.deleteCandidate(candidate);
        vacancyManager.deleteVacancy(vacancy);
        vacancyManager.deleteVacancy(vacancy2);
        userManager.deleteUser(user);
    }

    @Test
    @AllureId("25115")
    @DisplayName("ТК1. Проверка переменных шаблона письма (у кандидата 1 вакансия)")
    public void checkVariablesFromTemplate() {
        step("Подготовка ТД ", () -> {
            openPage(adminAT, MailSettingsPage.class, user.getId())
                    .inputSelectField("Почтовая служба", "Yandex")
                    .inputField("Имя пользователя", TestConfig.config.mailLogin())
                    .inputField("Почта", TestConfig.config.mailLogin())
                    .inputField("Пароль для приложений", TestConfig.config.mailPassword())
                    .clickSave()
                    .openNavigationSidebar()
                    .logOut();
        });
        mailHelper = new MailHelper(TestConfig.config.mailLogin()).startListening();
        openPage(user, CandidateViewPage.class, candidate.getId())
                .clickSendEmail()
                .selectTemplateEmail(mailTemplate)
                .checkFieldValueTheme(subject + candidate.getName())
                .checkMessageText("Вы рассматриваетесь на вакансию " + vacancy.getName(),
                        "Дата создания: " + date,
                        "Статус вакансии: Открыта",
                        "Обязанности: " + vacancy.getDescription(),
                        "Требования и обязанности: " + vacancy.getDemands(),
                        "Локация: " + sql.getCities(vacancy.getHrpac_cities_id_c()),
                        "Адрес: " + vacancy.getOffice_adress(),
                        "БЮ: " + sql.getSQLVacancies().getBusinessUnitVacancy(vacancy.getId()),
                        "Отдел: " + sql.getSQLVacancies().getDepartmentById(vacancy.getHrpac_departments_id_c()),
                        "Проект: " + project,
                        "Описание проекта: " + "Описание " + project,
                        "Грейд: " + sql.getSQLVacancies().getGradeVacancy(vacancy.getId()),
                        "Сложность: " + sql.getSQLVacancies().getDifficultyLevel(vacancy.getId()),
                        "Опыт работы от " + vacancy.getJob_experience_from() + " до " + vacancy.getJob_experience_to(),
                        "Оклад от " + vacancy.getSalary_min() + " и до " + vacancy.getSalary_max(),
                        "Валюта валюта ₽",
                        "Бонусы " + vacancy.getFrequency())
                .clickSend(true);
        step("Проверить содержание отправленного письма", () -> assertThat(mailHelper.getMessageBody(MessageFilter.builder()
                .subject(subject + candidate.getName()).build()))
                .contains("Вы рассматриваетесь на вакансию " + vacancy.getName())
                .contains("Дата создания: " + date)
                .contains("Статус вакансии: Открыта")
                .contains("Обязанности: " + vacancy.getDescription())
                .contains("Требования и обязанности: " + vacancy.getDemands())
                .contains("Локация: " + sql.getCities(vacancy.getHrpac_cities_id_c()))
                .contains("Адрес: " + vacancy.getOffice_adress())
                .contains("БЮ: " + sql.getSQLVacancies().getBusinessUnitVacancy(vacancy.getId()))
                .contains("Отдел: " + sql.getSQLVacancies().getDepartmentById(vacancy.getHrpac_departments_id_c()))
                .contains("Проект: " + project)
                .contains("Описание проекта: " + "Описание " + project)
                .contains("Грейд: " + sql.getSQLVacancies().getGradeVacancy(vacancy.getId()))
                .contains("Сложность: " + sql.getSQLVacancies().getDifficultyLevel(vacancy.getId()))
                .contains("Опыт работы от " + vacancy.getJob_experience_from() + " до " + vacancy.getJob_experience_to())
                .contains("Оклад от " + vacancy.getSalary_min() + " и до " + vacancy.getSalary_max())
                .contains("Валюта валюта ₽")
                .contains("Бонусы " + vacancy.getFrequency()));
    }

    @Test
    @AllureId("25117")
    @DisplayName("ТК2. Проверка переменных шаблона письма (у кандидата >1 вакансии)")
    public void checkVariablesFromTemplateWithSomeVacancy() {
        step("Подготовка ТД", () -> {
            date2 = convertStringToLocalDateTime(String.valueOf(vacancy2.getDate_entered()).substring(0, 19),
                    "yyyy-MM-dd HH:mm:ss", "dd.MM.yyyy HH:mm", 3);
            project2 = sql.getSQLVacancies().getProject(vacancy2.getProject_id_c());
            sql.getSQLVacancies().addProjectDescription(vacancy2.getProject_id_c(), "Описание " + project2);
            vacancyManager.addGrade(vacancy2, grade3, grade4);
            candidateManager.addCandidateToVacancy(candidate, vacancy2);
        });
        openPage(user, CandidateViewPage.class, candidate.getId())
                .clickSendEmail()
                .selectTemplateEmail(mailTemplate);
        new Alert()
                .checkVisible()
                .checkText("Для некоторых переменных найдено несколько значений. Оставьте нужные варианты");
        page(NewEmailSendModalWindow.class)
                .checkFieldValueTheme(subject + candidate.getName())
                .checkMessageText("Вы рассматриваетесь на вакансию " + vacancy.getName() + "/" + vacancy2.getName(),
                        "Дата создания: " + date + "/" + date2,
                        "Статус вакансии: Открыта/Открыта",
                        "Обязанности: " + vacancy.getDescription() + "/" + vacancy2.getDescription(),
                        "Требования и обязанности: " + vacancy.getDemands() + "/" + vacancy2.getDemands(),
                        "Локация: " + sql.getCities(vacancy.getHrpac_cities_id_c()) + "/" + sql.getCities(vacancy2.getHrpac_cities_id_c()),
                        "Адрес: " + vacancy.getOffice_adress() + "/" + vacancy2.getOffice_adress(),
                        "БЮ: " + sql.getSQLVacancies().getBusinessUnitVacancy(vacancy.getId()) + "/" + sql.getSQLVacancies().getBusinessUnitVacancy(vacancy2.getId()),
                        "Отдел: " + sql.getSQLVacancies().getDepartmentById(vacancy.getHrpac_departments_id_c()) + "/" +
                                sql.getSQLVacancies().getDepartmentById(vacancy2.getHrpac_departments_id_c()),
                        "Проект: " + project + "/" + project2,
                        "Описание проекта: " + "Описание " + project + "/" + "Описание " + project2,
                        "Грейд: " + sql.getSQLVacancies().getGradeVacancy(vacancy.getId()) + "/" +
                                grade3.getUiGrade() + ", " + grade4.getUiGrade(),
                        "Сложность: " + sql.getSQLVacancies().getDifficultyLevel(vacancy.getId()) + "/" +
                                sql.getSQLVacancies().getDifficultyLevel(vacancy2.getId()),
                        "Опыт работы от " + vacancy.getJob_experience_from() + "/" + vacancy2.getJob_experience_from(),
                        "до " + vacancy.getJob_experience_to() + "/" + vacancy2.getJob_experience_to(),
                        "Оклад от " + vacancy.getSalary_min() + "/" + vacancy2.getSalary_min(),
                        "и до " + vacancy.getSalary_max() + "/" + vacancy2.getSalary_max(),
                        "Валюта валюта ₽/₽",
                        "Бонусы " + vacancy.getFrequency() + "/" + vacancy2.getFrequency());
    }
}
