package ru.t1.consulting.talentforce.tests.ui.LKK.questionnaireSecurity;

import io.qameta.allure.*;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import ru.t1.consulting.talentforce.api.service.candidate.CandidateVacancyApi;
import ru.t1.consulting.talentforce.config.TestConfig;
import ru.t1.consulting.talentforce.db.model.CandidateModel;
import ru.t1.consulting.talentforce.db.model.UserModel;
import ru.t1.consulting.talentforce.db.model.VacancyModel;
import ru.t1.consulting.talentforce.pages.candidateQuestionnaire.CandidateQuestionnaireDetailViewPage;
import ru.t1.consulting.talentforce.pages.lkk.LKKLoginPage;
import ru.t1.consulting.talentforce.pages.lkk.LKKQuestionnairePage;
import ru.t1.consulting.talentforce.testdata.entitiesManager.CandidateManager;
import ru.t1.consulting.talentforce.tests.BaseTest;
import ru.t1.consulting.talentforce.utils.annotation.Priority;
import ru.t1.consulting.talentforce.utils.annotation.PriorityLevel;
import ru.t1.consulting.talentforce.utils.annotation.Ui;
import ru.t1.consulting.talentforce.utils.extentions.UiTestExtension;

import java.io.File;

import static com.codeborne.selenide.Selenide.open;
import static com.codeborne.selenide.Selenide.page;
import static io.qameta.allure.Allure.step;
import static ru.t1.consulting.talentforce.pages.BasePage.convertDate;
import static ru.t1.consulting.talentforce.pages.candidatesVerification.BoardVerificationStagesPage.BoardsPages.SECURITY;
import static ru.t1.consulting.talentforce.steps.LoginSteps.openPage;
import static ru.t1.consulting.talentforce.testdata.entitiesManager.CandidateManager.VerificationStage.PENDING_VERIFICATION;

@Ui
@Owner("slavrentev")
@TmsLink("HRCRM-4777")
@Priority(PriorityLevel.MEDIUM)
@Epic("ЛКК")
@Feature("Анкета СБ")
@DisplayName("Заполнение анкеты")
public class QuestionnaireIncompleteFillingTest extends BaseTest {

    private final String fileMini = "src/test/resources/file/test_document.docx";
    private UserModel user;
    private CandidateModel candidate;
    private VacancyModel vacancy;
    private String birthDate;
    private String idQuestionnaire;

    @BeforeEach
    public void setUp() {
        step("Проверка процессов СБ", () -> {
            workflowManager.activateWorkflow("Анкета СБ: Создание анкеты службы безопасности");
            workflowManager.activateWorkflow("Проверка СБ: Разовый пароль для входа в ЛКК");
        });
        user = userManager.createUser(UiTestExtension.idRoleAutoRecruiter);
        candidate = candidateManager.createCandidate();
        vacancy = vacancyManager.createVacancy();
        new CandidateVacancyApi(user).addCandidateToVacancy(candidate.getId(), vacancy.getId());
        candidateManager.setStage(candidate, vacancy, CandidateManager.SelectionStage.SECURITY_SERVICE);
        idQuestionnaire = sql.getIdCandidateQuestionnaire(candidate.getId(), SECURITY);
        birthDate = convertDate(candidate.getBirth_date(), "yyyy-MM-dd", "dd.MM.yyyy");
    }

    @AfterEach
    @Step("Удаление тестовых данных")
    void cleanUp() {
        userManager.deleteUser(user);
        candidateManager.deleteCandidate(candidate);
        vacancyManager.deleteVacancy(vacancy);
    }

    @Test
    @AllureId("334")
    @DisplayName("ТК1. Заполнение обязательных полей")
    public void questionnaireIncompleteFilling() {
        open(TestConfig.config.urlLkk());
        page(LKKLoginPage.class).checkConsentPersonalDataProcessing()
                .inputLogin(candidate.getLogin())
                .clickSendOneTimePassword()
                .checkAlertMessage("Пароль отправлен вам на почту");
        String passLKK = sql.getPasswordLKK(candidate.getId());
        page(LKKLoginPage.class)
                .inputPassword(passLKK)
                .clickLogIn();
        LKKQuestionnairePage questionnaire = page(LKKQuestionnairePage.class);

        step("Проверка предзаполнения полей", () -> {
            questionnaire.checkCurrentPage("Личные данные")
                    .checkValueField("Фамилия", sql.getSQLCandidates().getCandidateByID(candidate.getId()).getLast_name())
                    .checkValueField("Имя", sql.getSQLCandidates().getCandidateByID(candidate.getId()).getFirst_name())
                    .checkValueField("Отчество", sql.getSQLCandidates().getCandidateByID(candidate.getId()).getMiddle_name())
                    .checkValueField("Дата рождения", birthDate)
                    .checkValueField("Гражданство", candidate.getNationality());
        });

        step("Заполнение блока \"Личные данные\"", () -> {
            questionnaire
                    .inputValue("Страна", "Россия")
                    .inputValue("Населенный пункт", candidate.getCity())
                    .inputValue("Улица", "Карла Маркса")
                    .inputValue("Дом", "1")
                    .setRadioButton("Имеете отношение к воинскому учету?", "Нет")
                    .inputValue("Номер/почта/другой контакт", candidate.getLogin())
                    .inputValue("Удобное время для связи", "Всегда")
                    .clickNext();
        });

        step("Заполнение блока \"Образование\"", () -> {
            questionnaire.checkCurrentPage("Образование")
                    .setRadioButton("У Вас есть высшее/незаконченное высшее/сред.техническое/сред.профессиональное образование?", "Да")
                    .inputDate("Дата начала обучения", "01.01.2001", 1)
                    .inputDate("Дата окончания обучения", "01.01.2021", 1)
                    .inputValue("Полное название учебного заведения", "Massachusetts Institute of Technology")
                    .inputValue("Специальность", "Автотостер")
                    .inputValue("Форма обучения", "Очная")
                    .inputValue("Квалификация", "Высшая")
                    .clickNext();
        });

        step("Заполнение блока \"Опыт работы\"", () -> {
            questionnaire.checkCurrentPage("Опыт работы")
                    .selectCheckbox("Нет опыта работы")
                    .checkFieldVisible("Дата поступления", false)
                    .clickNext();
        });

        step("Заполнение блока \"Научные труды\"", () -> {
            questionnaire.checkCurrentPage("Научные труды")
                    .selectCheckbox("Нет научных достижений")
                    .clickNext();
        });

        step("Заполнение блока \"Знание программных продуктов, языков\"", () -> {
            questionnaire.checkCurrentPage("Знание программных продуктов, языков")
                    .clickNext();
        });

        step("Заполнение блока \"Семья, место жительства\"", () -> {
            questionnaire.checkCurrentPage("Семья, место жительства")
                    .inputValue("Страна", "Россия")
                    .inputValue("Почтовый индекс", "000001")
                    .inputValue("Регион", candidate.getCity())
                    .inputValue("Населенный пункт", candidate.getCity())
                    .inputValue("Улица, дом, квартира", "1")
                    .inputValue("Страна", "Россия", 2)
                    .inputValue("Почтовый индекс", "000001", 2)
                    .inputValue("Регион", candidate.getCity(), 2)
                    .inputValue("Населенный пункт", candidate.getCity(), 2)
                    .inputValue("Улица, дом, квартира", "1", 2)
                    .uploadDocument(fileMini)
                    .checkDocumentVisible(new File(fileMini).getName(), true)
                    .clickSendQuestionnaire()
                    .checkCurrentPage("Анкета отправлена");
        });

        step("Проверка отправки анкеты", () -> {
            openPage(user, CandidateQuestionnaireDetailViewPage.class, idQuestionnaire)
                    .checkStageSecurity(PENDING_VERIFICATION);
        });
    }


}
