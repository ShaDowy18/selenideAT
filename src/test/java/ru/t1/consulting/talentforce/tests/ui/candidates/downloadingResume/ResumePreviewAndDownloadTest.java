package ru.t1.consulting.talentforce.tests.ui.candidates.downloadingResume;

import com.codeborne.pdftest.PDF;
import com.codeborne.selenide.Selenide;
import io.qameta.allure.*;
import org.assertj.core.api.Assertions;
import org.assertj.core.api.SoftAssertions;
import org.junit.jupiter.api.*;
import ru.t1.consulting.talentforce.api.service.candidate.CandidateVacancyApi;
import ru.t1.consulting.talentforce.db.model.CandidateModel;
import ru.t1.consulting.talentforce.db.model.UserModel;
import ru.t1.consulting.talentforce.db.model.VacancyModel;
import ru.t1.consulting.talentforce.pages.candidates.CandidateViewPage;
import ru.t1.consulting.talentforce.pages.elements.modalwindows.candidates.SaveResumeModalWindow;
import ru.t1.consulting.talentforce.testdata.SQL.SQL;
import ru.t1.consulting.talentforce.tests.BaseTest;
import ru.t1.consulting.talentforce.utils.annotation.Priority;
import ru.t1.consulting.talentforce.utils.annotation.PriorityLevel;
import ru.t1.consulting.talentforce.utils.annotation.Ui;
import ru.t1.consulting.talentforce.utils.extentions.UiTestExtension;

import java.io.File;
import java.io.IOException;
import java.time.LocalDate;
import java.util.List;

import static com.codeborne.pdftest.PDF.containsText;
import static io.qameta.allure.Allure.step;
import static org.hamcrest.MatcherAssert.assertThat;
import static ru.t1.consulting.talentforce.pages.BasePage.convertDate;
import static ru.t1.consulting.talentforce.steps.LoginSteps.openPage;

@Ui
@Owner("atsurupa")
@Epic("Кандидаты")
@Feature("Карточка кандидата")
@DisplayName("Выгрузка резюме из системы")
public class ResumePreviewAndDownloadTest extends BaseTest {

    private static final String templateName = "Автотестовый шаблон для выгрузки резюме";
    private UserModel user;
    private VacancyModel vacancySecond;
    private CandidateModel candidate;
    private VacancyModel vacancy;
    private String comment;
    private String age;
    private List<String> skillsList;

    @BeforeAll
    public static void beforeAll() {
        sql.createResumePdfTemplate(templateName);
    }

    @AfterAll
    public static void deleteTemplate() {
        sql.deletePdfTemplate(templateName);
    }

    @BeforeEach
    @Step("Подготовка тестовых данных")
    public void prepareTD() {
        user = userManager.createUser(UiTestExtension.idRoleAutoRecruiter);
        candidate = candidateManager.createCandidate();
        vacancy = vacancyManager.createVacancy();
        vacancySecond = vacancyManager.createVacancy();
        new CandidateVacancyApi(user).addCandidateToVacancy(candidate.getId(), vacancy.getId());
        new CandidateVacancyApi(user).addCandidateToVacancy(candidate.getId(), vacancySecond.getId());
        comment = "Выгрузка резюме кандидата с id = " + candidate.getId();
        skillsList = sql.getSQLCandidates().getCandidateSkills(candidate.getId());
        age = String.valueOf(LocalDate.now().minusYears(candidate.getBirth_date().toLocalDate().getYear()).getYear());
    }

    @AfterEach
    public void deleteTD() {
        userManager.deleteUser(user);
        candidateManager.deleteCandidate(candidate);
        vacancyManager.deleteVacancy(vacancy);
        vacancyManager.deleteVacancy(vacancySecond);
    }

    @Test
    @AllureId("276")
    @DisplayName("ТК1. Проверка поп-апа \"Сохранить резюме\" когда у кандидата одно резюме")
    public void checkingPopUpSaveResume() {
        openPage(user, CandidateViewPage.class, candidate.getId())
                .clickMenuItem()
                .selectActionInMenu("Сохранить резюме");
        new SaveResumeModalWindow()
                .checkVisible(true)
                .checkFormat("PDF")
                .checkField("Выберите резюме", false)
                .chooseVacancy(vacancy.getName())
                .chooseTemplate(templateName)
                .checkButtonActivity("Сохранить", true)
                .checkButtonActivity("Предпросмотр", true)
                .closeWindow()
                .checkVisible(false);
    }

    @Test
    @AllureId("25176")
    @DisplayName("ТК2. Проверка поп-апа \"Сохранить резюме\". У кандидата больше одного резюме")
    public void checkingPopUpSaveResumeWithoutResume() {
        SQL.NameId source = sql.getSourceCandidate();
        step("Подготовка ТД", () ->
                candidateManager.addResume(candidate.getId(), user.getId(), source.getId(), 0));
        openPage(user, CandidateViewPage.class, candidate.getId())
                .clickMenuItem()
                .selectActionInMenu("Сохранить резюме");
        new SaveResumeModalWindow()
                .checkVisible(true)
                .checkFormat("PDF")
                .chooseVacancy(vacancy.getName())
                .chooseTemplate(templateName)
                .chooseResume("GlobalCareer")
                .checkButtonActivity("Сохранить", true)
                .checkButtonActivity("Предпросмотр", true)
                .closeWindow()
                .checkVisible(false);
    }

    @Test
    @AllureId("275")
    @TmsLink("HRCRM-5212")
    @Priority(PriorityLevel.LOW)
    @DisplayName("ТК3. Предпросмотр резюме")
    public void resumePreview() {
        openPage(user, CandidateViewPage.class, candidate.getId())
                .clickMenuItem()
                .selectActionInMenu("Сохранить резюме");
        new SaveResumeModalWindow()
                .chooseVacancy(vacancy.getName())
                .chooseTemplate(templateName)
                .addComment(comment)
                .openResumePreview();
        //окно с предпросмотром резюме открывается как пустая страницы? похоже, что селенид не может распознать элементы
        new SaveResumeModalWindow.ResumePreviewWindow()
                .checkField("vacancy", vacancy.getName())
                .checkField("birthday", "Дата рождения: " + convertDate(candidate.getBirth_date().toString().substring(0, 10), "yyyy-MM-dd", "dd.MM.yyyy"))
                .checkField("comment", comment)
                .checkField("candidates_specialty", "Желаемая должность: " + candidate.getSpecialty())
                .checkField("skills", skillsList.get(0))
                .checkField("skills", skillsList.get(1))
                .checkField("about", candidate.getAbout_oneself())
                .checkFooter("Конфиденциально: Недопустимы любого рода ссылки, раскрытие данных или утечка информации.\n");
        Selenide.switchTo().window(0);
        new SaveResumeModalWindow()
                .closeWindow()
                .checkVisible(false);
    }

    @Test
    @AllureId("274")
    @TmsLink("HRCRM-5213")
    @DisplayName("ТК4. Сохранение резюме в формате pdf")
    @Priority(PriorityLevel.HIGH)
    public void savingResumeInPdfFormatTest() throws IOException {
        openPage(user, CandidateViewPage.class, candidate.getId())
                .clickMenuItem()
                .selectActionInMenu("Сохранить резюме");
        new SaveResumeModalWindow()
                .chooseVacancy(vacancy.getName())
                .chooseTemplate(templateName)
                .addComment(comment);
        File resume = new SaveResumeModalWindow().clickButtonSave();
        Assertions.assertThat(resume.getName())
                .contains(candidate.getLast_name())
                .contains(".pdf")
                .contains(vacancy.getName());
        PDF resumePdf = new PDF(resume);
        assertThat(resumePdf, containsText(candidate.getName()));
        assertThat(resumePdf, containsText("Возраст: " + age));
        assertThat(resumePdf, containsText("Комментарии: " + comment));
        assertThat(resumePdf, containsText("Желаемая должность " + candidate.getSpecialty()));
        assertThat(resumePdf, containsText("Специалист по автотестированию Автотестил как мог "));
        assertThat(resumePdf, containsText("Образование Доктор наук НИУ МЭИ Тестировщик от 0 до PRO 2018 "));
        assertThat(resumePdf, containsText("О себе: Если драка неизбежна, бить надо первым"));
    }

    @Test
    @AllureId("273")
    @TmsLink("HRCRM-5214")
    @Priority(PriorityLevel.MEDIUM)
    @DisplayName("ТК5. Сохранение резюме в формате docx")
    public void savingResumeInDocxFormat() {
        openPage(user, CandidateViewPage.class, candidate.getId())
                .clickMenuItem()
                .selectActionInMenu("Сохранить резюме");
        new SaveResumeModalWindow()
                .chooseVacancy(vacancy.getName())
                .chooseTemplate(templateName)
                .addComment(comment)
                .chooseFormat("DOCX")
                .checkFormat("DOCX");
        File resume = new SaveResumeModalWindow().clickButtonSave();
        Assertions.assertThat(resume.getName())
                .contains(candidate.getLast_name())
                .contains(vacancy.getName())
                .contains(".docx");
        String docText = getDownloadWordDocument(resume);
        SoftAssertions softAssertions = new SoftAssertions();
        softAssertions.assertThat(docText)
                .contains(candidate.getName())
                .contains("Дата рождения: " + convertDate(candidate.getBirth_date().toString().substring(0, 10), "yyyy-MM-dd", "dd.MM.yyyy"))
                .contains("Возраст: " + age)
                .contains("Комментарии:\n" + comment)
                .contains("Желаемая должность\n" + candidate.getSpecialty())
                .contains("Специалист по автотестированию\t\tАвтотестил как мог")
                .contains("Образование\nДоктор наук\t\t\nНИУ МЭИ\tТестировщик от 0 до PRO\t2018")
                .contains("О себе: Если драка неизбежна, бить надо первым");
        softAssertions.assertAll();
    }
}
