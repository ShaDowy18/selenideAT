package ru.t1.consulting.talentforce.tests.ui.vacancies.careerPage;

import com.codeborne.selenide.Selenide;
import io.qameta.allure.*;
import org.junit.jupiter.api.*;
import ru.t1.consulting.talentforce.config.TestConfig;
import ru.t1.consulting.talentforce.db.model.UserModel;
import ru.t1.consulting.talentforce.db.model.VacancyModel;
import ru.t1.consulting.talentforce.pages.vacancies.CareerPage;
import ru.t1.consulting.talentforce.tests.BaseTest;
import ru.t1.consulting.talentforce.utils.annotation.Priority;
import ru.t1.consulting.talentforce.utils.annotation.PriorityLevel;
import ru.t1.consulting.talentforce.utils.annotation.Ui;
import ru.t1.consulting.talentforce.utils.extentions.UiTestExtension;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;

import static com.codeborne.selenide.Selenide.open;
import static com.codeborne.selenide.Selenide.page;
import static org.assertj.core.api.AssertionsForClassTypes.assertThat;
import static ru.t1.consulting.talentforce.steps.LoginSteps.openPage;

@Ui
@Disabled
@Owner("slavrentev")
@TmsLink("HRCRM-5140")
@Priority(PriorityLevel.HIGH)
@Epic("Вакансии")
@Feature("Карьерная страница")
@DisplayName("Проверка формы отправки отклика")
public class CheckResponseSubmissionFormTest extends BaseTest {

    private String templateName;
    private VacancyModel vacancy;
    private String candidateFirstName;
    private String candidateLastName;
    private String candidateEmail;
    private String candidatePhone;
    private UserModel user;


    @BeforeEach
    @Step("Подготовка тестовых данных")
    public void setUp() throws IOException {
        user = userManager.createUser(UiTestExtension.idRoleAutoRecruiter);
        templateName = "Тестовый шаблон" + gtd.getValue1X();
        String content = Files.readString(Paths.get("src/test/resources/file/htmlCareerPageTemplate.txt"));
        sql.createPdfTemplate(templateName, user.getId(), content);
        vacancy = vacancyManager.createVacancy();
        sql.getSQLVacancies().editPdfTemplateOfVacancy(sql.getPdfTemplateIdByName(templateName), vacancy.getId());
        candidateFirstName = gtd.getRandomFirstName();
        candidateLastName = gtd.getRandomLastName();
        candidateEmail = gtd.generateRealEmail(gtd.getValue1X());
        candidatePhone = gtd.getPhoneTenNumber();

    }

    @AfterEach
    @Step("Удаление тестовых данных")
    public void cleanUp() {
        userManager.deleteUser(user);
        vacancyManager.deleteVacancy(vacancy);
        sql.deletePdfTemplate(templateName);
    }

    @Test
    @AllureId("280")
    @DisplayName("Проверка формы отправки отклика")
    public void checkResponseSubmissionForm() {
        openPage(user, CareerPage.class, vacancy.getId());
        open(TestConfig.config.urlProxy() + "/index.php?entryPoint=VacancyEntrypoint&vacancyId=" + vacancy.getId());
        page(CareerPage.class).checkVacancyName(vacancy.getName())
                .checkFormErrorMessage("Ваше имя", false)
                .checkFormErrorMessage("Ваш телефон", false)
                .checkFormErrorMessage("Ваше резюме", false)
                .clickSend()
                .checkFormErrorMessage("Ваше имя", true)
                .checkFormErrorMessage("Ваш телефон", true)
                .checkFormErrorMessage("Ваше резюме", true)
                .fillField("Ваше имя", candidateFirstName)
                .fillField("Ваша фамилия", candidateLastName)
                .fillField("Ваш Email", candidateEmail)
                .fillField("Ваш телефон", candidatePhone)
                .addResume("src/test/resources/file/standard_resume.doc")
                .clickSend();
        assertThat(Selenide.switchTo().alert().getText()).isEqualTo("Данные успешно отправлены");
        Selenide.switchTo().alert().accept();
    }
}
