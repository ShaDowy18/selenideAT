package ru.t1.consulting.talentforce.tests.ui.administration.systemMail.variablesInSystemMails;

import io.qameta.allure.*;
import org.junit.jupiter.api.*;
import ru.t1.consulting.talentforce.api.service.candidate.CandidateVacancyApi;
import ru.t1.consulting.talentforce.config.TestConfig;
import ru.t1.consulting.talentforce.db.model.CandidateModel;
import ru.t1.consulting.talentforce.db.model.UserModel;
import ru.t1.consulting.talentforce.db.model.VacancyModel;
import ru.t1.consulting.talentforce.pages.candidates.CandidateViewPage;
import ru.t1.consulting.talentforce.pages.elements.tabs.candidates.SelectionStageCandidateTab;
import ru.t1.consulting.talentforce.testdata.SQL.SQLVacancies;
import ru.t1.consulting.talentforce.testdata.entitiesManager.CandidateManager;
import ru.t1.consulting.talentforce.tests.BaseTest;
import ru.t1.consulting.talentforce.utils.annotation.Priority;
import ru.t1.consulting.talentforce.utils.annotation.PriorityLevel;
import ru.t1.consulting.talentforce.utils.annotation.Ui;
import ru.t1.consulting.talentforce.utils.extentions.UiTestExtension;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.time.Instant;
import java.time.LocalDate;
import java.time.Period;
import java.time.ZoneId;
import java.util.List;

import static ru.t1.consulting.talentforce.pages.BasePage.*;
import static ru.t1.consulting.talentforce.pages.administrationPanel.References.selectionStages.SelectionStageEditViewPage.Actions.NO_ACTION;
import static ru.t1.consulting.talentforce.steps.LoginSteps.openPage;
import static ru.t1.consulting.talentforce.testdata.entitiesManager.CandidateManager.SelectionStage.CUSTOMER_RESUME;

@Ui
@Owner("atsurupa")
@TmsLink("HRCRM-5166")
@Priority(PriorityLevel.MEDIUM)
@Epic("Администрирование")
@Feature("Системная почта")
@DisplayName("Переменные в системных письмах")
@Story("Переменные кандидата, вакансии и этапа")
public class OldVariablesOfVacancyAndCandidateTest extends BaseTest {

    private static final String mailTemplate = "Автотестовое письмо для заказчика (old)";
    private static final String subject = "Тест подстановки старых переменных";
    private static final String workflowName = "Автотест уведомление заказчика (old)";
    private static String templateId;
    private UserModel user;
    private CandidateModel candidate;
    private VacancyModel vacancy;
    private UserModel addRecruiter;
    private UserModel projectDirector;
    private UserModel buDirector;
    private UserModel lineManager;
    private UserModel additionalManager;
    private UserModel spectators;
    private String skills;
    private String desirableSkill;
    private String date;
    private String project;
    private String city;
    private String gender;
    private String birthDate;
    private int age;
    private String email;
    private String phone;
    private List<String> tags;

    @BeforeAll
    public static void createTemplate() {
        String body = null;
        try {
            body = Files.readString(Paths.get("src/test/resources/file/mailTemplates/systemEmailTemplates/candidateVacancyStagesOldVariables.txt"))
                    .replace("url", TestConfig.config.url());
        } catch (IOException e) {
            e.printStackTrace();
        }
        templateId = sql.createEmailTemplate(mailTemplate, subject, body, "email");
    }

    @AfterAll
    public static void deleteTemplate() {
        sql.deleteEmailTemplate(mailTemplate);
    }

    @BeforeEach
    public void preparedTD() {
        user = userManager.createUser(UiTestExtension.idRoleAutoRecruiter);
        candidate = candidateManager.createCandidate();
        vacancy = vacancyManager.createVacancy(user);
        new CandidateVacancyApi(user).addCandidateToVacancy(candidate.getId(), vacancy.getId());
        addRecruiter = sql.getSQLVacancies().getVacancyMember(vacancy, SQLVacancies.Members.additional_assigned);
        additionalManager = sql.getSQLVacancies().getVacancyMember(vacancy, SQLVacancies.Members.additional_managers);
        spectators = sql.getSQLVacancies().getVacancyMember(vacancy, SQLVacancies.Members.spectators);
        lineManager = sql.getSQLUsers().getUserById(vacancy.getLine_manager_id());
        projectDirector = sql.getSQLVacancies().getVacancyProjectDirector(vacancy.getId());
        buDirector = sql.getSQLVacancies().getVacancyBUDirector(vacancy.getId());
        skills = sql.getSQLVacancies().getListKeySkillOnVacancy(vacancy.getId()).get(0);
        desirableSkill = sql.getSQLVacancies().getListDesirableSkillOnVacancy(vacancy.getId()).get(0);
        date = convertStringToLocalDateTime(String.valueOf(vacancy.getDate_entered()).substring(0, 19),
                "yyyy-MM-dd HH:mm:ss", "dd.MM.yyyy HH:mm", 3);
        project = sql.getSQLVacancies().getProject(vacancy.getProject_id_c());
        sql.getSQLVacancies().addProjectDescription(vacancy.getProject_id_c(), "Описание " + project);
        city = sql.getSQLVacancies().getLocationVacancy(vacancy.getId());
        gender = candidate.getGender();
        if (gender.equals("MALE")) gender = "Мужской";
        else if (gender.equals("FEMALE")) gender = "Женский";
        birthDate = convertDate(candidate.getBirth_date(), "yyyy-MM-dd", "dd.MM.yyyy");
        age = Period.between(Instant.ofEpochMilli(candidate.getBirth_date().getTime()).atZone(ZoneId.systemDefault())
                .toLocalDate(), LocalDate.now()).getYears();
        email = sql.getSQLCandidates().getValueCommunication(candidate.getId(), CandidateManager.MeansOfCommunication.EMAIL);
        phone = sql.getSQLCandidates().getValueCommunication(candidate.getId(), CandidateManager.MeansOfCommunication.PHONE_NUMBER);
        phone = gtd.convertPhoneTenNumber(phone);
        tags = sql.getSQLCandidates().getCandidateTags(candidate.getId());
        workflowManager.createWorkFlowCustomerResume(workflowName, user.getId(), templateId);
        sql.getSQLSelectionStage().changeStageAction(CUSTOMER_RESUME, NO_ACTION);
    }

    @AfterEach
    public void deleteTD() {
        candidateManager.deleteCandidate(candidate);
        vacancyManager.deleteVacancy(vacancy);
        userManager.deleteUser(user);
        workflowManager.deleteWorkFlow(workflowName);
    }

    @Test
    @AllureId("25188")
    @DisplayName("ТК2. Переменные кандидата, вакансии и этапа старый тип")
    public void oldTypeInVacancy() {
        openPage(user, CandidateViewPage.class, candidate.getId())
                .openSelectionStagesPanel()
                .openStagesOnVacancy(vacancy)
                .goToStage(CUSTOMER_RESUME, SelectionStageCandidateTab.StageBlock.class);


        getMailHogHelper().openMessage(subject)
                .containsText("(" + candidate.getName())
                .containsText(candidate.getLast_name() + " " + candidate.getFirst_name() + " рассматривается на вакансию " + vacancy.getName())
                .containsText("(другой вариант переменной наименования: " + vacancy.getName())
                .containsText("Ответственный рекрутер: " + user.getLast_name() + " " + user.getFirst_name())
                .containsText("доп рекрутер " + addRecruiter.getLast_name() + " " + addRecruiter.getFirst_name().trim())
                .containsText("директор проекта " + projectDirector.getLast_name() + " " + projectDirector.getFirst_name())
                .containsText("директор бю " + buDirector.getLast_name() + " " + buDirector.getFirst_name())
                .containsText("лин рук " + lineManager.getLast_name() + " " + lineManager.getFirst_name())
                .containsText("доп менеджеры " + additionalManager.getLast_name() + " " + additionalManager.getFirst_name())
                .containsText("наблюдатели " + spectators.getLast_name() + " " + spectators.getFirst_name())
                .containsText("заказчик " + vacancy.getExternal_customer_contact())
                .containsText("статус Открыта")
                .containsText("ключевые навыки " + skills)
                .containsText("желательные навыки " + desirableSkill)
                .containsText("ур сложности " + sql.getSQLVacancies().getDifficultyLevel(vacancy.getId()))
                .containsText("дата создания " + date)
                .containsText("обязанности и задачи Работает? Не трогай.")
                .containsText("требования Охота на баги")
                .containsText("проект " + project)
                .containsText("описание проекта " + "Описание " + project)
                .containsText("локация " + city)
                .containsText("адрес " + vacancy.getOffice_adress())
                .containsText("оклад от " + convertSalary(vacancy.getSalary_min()).replaceAll("\u00a0", " "))
                .containsText(" и до " + convertSalary(vacancy.getSalary_max()).replaceAll("\u00a0", " "))
                .containsText("грейд Грейд 2")
                .containsText("Почта: " + email)
                .containsText("Телефон: +7 " + phone)
                .containsText("дата рождения " + birthDate)
                .containsText("возраст " + age)
                .containsText("пол " + gender)
                .containsText("локация " + candidate.getCity())
                .containsText("желаемая зп " + convertSalary(candidate.getSalary()).replaceAll("\u00a0", " "))
                .containsText("последнее место работы " + candidate.getLast_work())
                .containsText("последняя должность " + candidate.getLast_post())
                .containsText("опыт работы " + candidate.getExperience())
                .containsText("источник резюме GlobalCareer")
                .containsText("желаемая должность Специалист по автотестированию")
                .containsText("теги ")
                .containsText(tags.get(0))
                .containsText(tags.get(1))
                .containsText("гражданство РОССИЯ")
                .containsText("образование НИУ МЭИ Доктор наук 2018 Тестировщик от 0 до PRO")
                .containsText("языки Йоруба-B2")
                .containsText("курсы повышения квалификации GeekBrains QA Automation 2020")
                .containsText("этап подбора " + sql.getSQLCandidates().getCurrentStageOfCandidateOnVacancy(candidate, vacancy))
                .containsText("Перейти к кандидату " + TestConfig.config.url() + "/candidates/" + candidate.getId())
                .containsText("Перейти к вакансии " + TestConfig.config.url() + "/vacancies/" + vacancy.getId());
    }
}
