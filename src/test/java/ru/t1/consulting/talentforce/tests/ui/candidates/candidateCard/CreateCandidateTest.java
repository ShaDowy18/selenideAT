package ru.t1.consulting.talentforce.tests.ui.candidates.candidateCard;

import io.qameta.allure.*;
import org.junit.jupiter.api.*;
import ru.t1.consulting.talentforce.db.model.CandidateModel;
import ru.t1.consulting.talentforce.db.model.UserModel;
import ru.t1.consulting.talentforce.pages.candidates.CandidateEditPage;
import ru.t1.consulting.talentforce.pages.candidates.CandidatePage;
import ru.t1.consulting.talentforce.pages.candidates.CandidateViewPage;
import ru.t1.consulting.talentforce.tests.BaseTest;
import ru.t1.consulting.talentforce.utils.annotation.Priority;
import ru.t1.consulting.talentforce.utils.annotation.PriorityLevel;
import ru.t1.consulting.talentforce.utils.annotation.Ui;

import static com.codeborne.selenide.Selenide.page;
import static io.qameta.allure.Allure.step;
import static org.assertj.core.api.Assertions.assertThat;
import static ru.t1.consulting.talentforce.pages.BasePage.convertDate;
import static ru.t1.consulting.talentforce.pages.candidates.CandidateEditPage.Currency.EURO;
import static ru.t1.consulting.talentforce.pages.candidates.CandidateEditPage.ResumeBlocks.*;
import static ru.t1.consulting.talentforce.steps.LoginSteps.openPage;
import static ru.t1.consulting.talentforce.utils.extentions.UiTestExtension.idRoleAutoRecruiter;

@Ui
@Owner("atsurupa")
@TmsLink("HRCRM-1254")
@Priority(PriorityLevel.VERY_HIGH)
@Epic("Кандидаты")
@Feature("Карточка кандидата")
@DisplayName("Создание кандидата")
@Story("Создание кандидата")
public class CreateCandidateTest extends BaseTest {

    private UserModel user;
    private CandidateModel candidateModel;
    private String gender;
    private String dateConverted;
    private String phone;
    private String email;
    private String periodBegin;
    private String yearEducation;
    private String yearEducationCourse;
    private String skill;
    private String skill2;
    private String idCandidate;


    @BeforeEach
    public void preparedTD() {
        user = userManager.createUser(idRoleAutoRecruiter);
        candidateModel = candidateManager.createCandidateModel();
        gender = gtd.getGender(candidateModel.getMiddle_name(), true);
        dateConverted = convertDate(String.valueOf(candidateModel.getBirth_date()), "yyyy-MM-dd", "dd.MM.yyyy");
        phone = gtd.getFullPhoneNumber();
        email = "test_T" + gtd.getValue1XX() + "@yahoooo.com";
        periodBegin = "26.10.2022";
        yearEducation = String.valueOf((2000 + (int) (Math.random() * 20)));
        yearEducationCourse = String.valueOf((2000 + (int) (Math.random() * 20)));
        skill = sql.getRandomSkill().getName();
        skill2 = sql.getRandomSkill().getName();
    }

    @AfterEach
    public void clearTD() {
        userManager.deleteUser(user);
        candidateManager.deleteAllCandidatesOfUser(user);
    }

    @Test
    @AllureId("597")
    @Tag("Smoke")
    @DisplayName("ТК1. Создание кандидата без резюме")
    public void creatingCandidate() {
        CandidateEditPage candidateEditViewPage = openPage(user, CandidatePage.class)
                .addCandidateManual()
                .checkBreadCrumbs("Кандидаты", "Создание")
                .checkResumeUploadBlock()
                .checkPhotoBlock(false)
                .uploadPhoto();
        step("Заполнение блока \"Основная информация\"", () ->
                candidateEditViewPage
                        .fillInputField("Фамилия", candidateModel.getLast_name())
                        .fillInputField("Дата рождения", dateConverted)
                        .fillInputField("Имя", candidateModel.getFirst_name())
                        .fillInputField("Отчество", candidateModel.getMiddle_name())
                        .fillSelectField("Пол", gender)
                        .fillInputField("Локация", candidateModel.getCity())
                        .fillFieldWithSomeValue("Гражданство", "РОССИЯ", "США"));
        step("Заполнение блока \"Средства связи\"", () ->
                candidateEditViewPage
                        .addCommunication("Телефон", phone)
                        .addCommunication("Почта", email)
                        .addCommunication("Skype", "testSkype")
                        .addCommunication("LinkedIn", "https://Linkedin.com")
                        .addCommunication("Telegram", "testTelegram")
                        .addCommunication("Facebook", "https://www.facebook.com/")
                        .addCommunication("Сайт", "https://www.website.com")
                        .addCommunication("Хабр.Карьера", "https://career.habr.com")
                        .addCommunication("Телефон", phone)
                        .addCommunication("Почта", email));
        candidateEditViewPage
                .clickSave(true)
                .checkCandidateFio(candidateModel.getName())
                .checkCandidatePhoto()
                .getResumeTab()
                .checkNoResume();
        idCandidate = page(CandidateViewPage.class).getIdCandidateFromUrl();
        CandidateModel createdCandidate = sql.getSQLCandidates().getCandidateByID(idCandidate);
        assertThat(createdCandidate.getName()).isEqualTo(candidateModel.getName());
    }

    @Test
    @AllureId("25173")
    @Issue("HRCRM-11832")
    @DisplayName("ТК2. Создание кандидата с резюме")
    public void creatingCandidateWithResume() {
        CandidateEditPage candidateEditViewPage = openPage(user, CandidatePage.class)
                .addCandidateManual()
                .checkBreadCrumbs("Кандидаты", "Создание")
                .checkResumeUploadBlock()
                .checkPhotoBlock(false)
                .uploadPhoto();
        candidateEditViewPage
                .fillInputField("Фамилия", candidateModel.getLast_name())
                .fillInputField("Имя", candidateModel.getFirst_name())
                .fillInputField("Отчество", candidateModel.getMiddle_name())
                .addCommunication("Телефон", phone);
        step("Добавить резюме и проверить отображение блоков резюме", () ->
                candidateEditViewPage
                        .addResume()
                        .checkBlock(SALARY_AND_EXP)
                        .checkBlock(DETAIL_EXPERIENCE)
                        .checkBlock(EDUCATION)
                        .checkBlock(LANGUAGE)
                        .checkBlock(TRAINING)
                        .checkBlock(ABOUT_ME)
                        .checkBlock(SKILLS));
        step("Заполнить основную информацию резюме", () ->
                candidateEditViewPage
                        .fillSelectField("Источник резюме", "Linkedin")
                        .fillInputField("Ссылка на резюме", "http://Linkedin.com")
                        .editResumeDateUpd());
        step("Заполнение блока \"Желаемая зарплата и опыт\"", () ->
                candidateEditViewPage
                        .fillInputField("Желаемая должность", candidateModel.getSpecialty())
                        .fillInputField("Опыт работы (лет)", "1,5")
                        .fillInputField("Желаемая зарплата", String.valueOf(candidateModel.getSalary()))
                        .fillSelectField("Валюта", EURO.getSign())
                        .fillSelectField("Тип ожидаемого дохода", "net"));
        candidateEditViewPage
                .addDetailedExperience(candidateModel.getLast_work(), candidateModel.getSpecialty(), periodBegin)
                .addEducation(yearEducation)
                .addLang("Английский", "B2")
                .addSkillsTraining(1, "Otus", yearEducationCourse, "Java QA Engineer. Professional")
                .inputAboutField("баг моего врага - мой друг")
                .inputSkillField(skill, skill2)
                .clickSave(true)
                .checkCandidateFio(candidateModel.getName())
                .checkCandidatePhoto()
                .getResumeTab()
                .checkResumeTabs("Linkedin");
        idCandidate = page(CandidateViewPage.class).getIdCandidateFromUrl();
        CandidateModel createdCandidate = sql.getSQLCandidates().getCandidateByID(idCandidate);
        assertThat(createdCandidate.getName()).isEqualTo(candidateModel.getName());
    }

    @Test
    @AllureId("25270")
    @Tag("Smoke")
    @DisplayName("ТК3. Создание кандидата с несколькими резюме")
    public void creatingCandidateWithSomeResume() {
        CandidateEditPage candidateEditViewPage = openPage(user, CandidatePage.class)
                .addCandidateManual()
                .checkBreadCrumbs("Кандидаты", "Создание");
        candidateEditViewPage
                .fillInputField("Фамилия", candidateModel.getLast_name())
                .fillInputField("Имя", candidateModel.getFirst_name())
                .fillInputField("Отчество", candidateModel.getMiddle_name())
                .addResume()
                .fillSelectField("Источник резюме", "Avito")
                .addNewResume()
                .checkResumeTabs("Новое резюме", "Avito")
                .fillSelectField("Источник резюме", "Linkedin")
                .addNewResume()
                .checkResumeTabs("Новое резюме", "Linkedin", "Avito")
                .fillSelectField("Источник резюме", "HH.ru")
                .switchToResumeTab("Avito")
                .checkField("Источник резюме", "Avito")
                .deleteActiveResumeTab("Avito")
                .checkResumeTabs("HH.ru", "Linkedin")
                .clickSave(true)
                .getResumeTab()
                .checkResumeTabs("HH.ru", "Linkedin");
    }

    @Test
    @AllureId("1480")
    @DisplayName("ТК4. Проверка корректности валидации добавляемых обязательных полей")
    public void checkValidationField() {
        openPage(user, CandidatePage.class)
                .addCandidateManual()
                .addResume()
                .addEducation(yearEducation)
                .checkField("Учебное заведение", "МГУ");
    }

    @Test
    @AllureId("1479")
    @DisplayName("ТК5. Проверка предзаполнения поля \"Дата рождения\"")
    public void checkPreFillingOfFieldBirthDate() {
        openPage(user, CandidatePage.class)
                .addCandidateManual()
                .checkField("Дата рождения", "");
    }

    @Test
    @AllureId("1478")
    @DisplayName("ТК6. Проверка правильности заполнения полей, с несколькими значениями")
    public void checkFillingFieldsWithSomeValue() {
        openPage(user, CandidatePage.class)
                .addCandidateManual()
                .addResume()
                .inputSkillField(skill, skill2)
                .checkSkillsField(skill, skill2);
    }
}
