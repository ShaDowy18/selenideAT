package ru.t1.consulting.talentforce.tests.ui.vacancies.careerPage;

import com.codeborne.selenide.Selenide;
import io.qameta.allure.*;
import org.assertj.core.api.SoftAssertions;
import org.junit.jupiter.api.*;
import ru.t1.consulting.talentforce.config.TestConfig;
import ru.t1.consulting.talentforce.db.model.ResponseModel;
import ru.t1.consulting.talentforce.db.model.UserModel;
import ru.t1.consulting.talentforce.db.model.VacancyModel;
import ru.t1.consulting.talentforce.pages.vacancies.CareerPage;
import ru.t1.consulting.talentforce.utils.annotation.Priority;
import ru.t1.consulting.talentforce.utils.annotation.PriorityLevel;
import ru.t1.consulting.talentforce.utils.annotation.Ui;
import ru.t1.consulting.talentforce.utils.extentions.UiTestExtension;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;

import static com.codeborne.selenide.Selenide.open;
import static com.codeborne.selenide.Selenide.page;
import static io.qameta.allure.Allure.step;
import static ru.t1.consulting.talentforce.TFProject.*;
import static ru.t1.consulting.talentforce.steps.LoginSteps.openPage;

@Ui
@Disabled
@Owner("slavrentev")
@TmsLink("HRCRM-5141")
@Priority(PriorityLevel.HIGH)
@Epic("Вакансии")
@Feature("Карьерная страница")
@DisplayName("Проверка создания и отображения отклика")
public class CheckCreationAndDisplayPfResponseTest {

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
        step("Создание pdf-шаблона", () -> {
            templateName = "Тестовый шаблон" + gtd.getValue1X();
            String content = Files.readString(Paths.get("src/test/resources/file/htmlCareerPageTemplate.txt"));
            sql.createPdfTemplate(templateName, user.getId(), content);
        });
        vacancy = vacancyManager.createVacancy();
        sql.getSQLVacancies().editPdfTemplateOfVacancy(sql.getPdfTemplateIdByName(templateName), vacancy.getId());
        candidateFirstName = gtd.getRandomFirstName();
        candidateLastName = gtd.getRandomLastName();
        candidateEmail = "talent.force@yandex.ru";
        candidatePhone = gtd.getPhoneTenNumber();
        step("Отправка отклика", () -> {
            openPage(user, CareerPage.class, vacancy.getId());
            open(TestConfig.config.urlProxy() + "/index.php?entryPoint=VacancyEntrypoint&vacancyId=" + vacancy.getId());
            page(CareerPage.class).checkVacancyName(vacancy.getName())
                    .fillField("Ваше имя", candidateFirstName)
                    .fillField("Ваша фамилия", candidateLastName)
                    .fillField("Ваш Email", candidateEmail)
                    .fillField("Ваш телефон", candidatePhone)
                    .addResume("src/test/resources/file/standard_resume.doc")
                    .clickSend();
            Selenide.switchTo().alert().accept();
        });
    }

    @AfterEach
    @Step("Удаление тестовых данных")
    public void cleanUp() {
        sql.deletePdfTemplate(templateName);
        vacancyManager.deleteVacancy(vacancy);
        userManager.deleteUser(user);
    }

    @Test
    @AllureId("279")
    @DisplayName("Проверка создания и отображения отклика")
    public void checkResponseSubmissionForm() {
        ResponseModel response = sql.getResponseByLastName(candidateLastName);
        SoftAssertions softAssertions = new SoftAssertions();
        softAssertions.assertThat(response.getFirst_name()).isEqualTo(candidateFirstName);
        softAssertions.assertThat(response.getEmail()).isEqualTo(candidateEmail);
        softAssertions.assertThat(response.getPhone()).isEqualTo("7" + candidatePhone);
        softAssertions.assertThat(response.getCheck_status()).isEqualTo("new");
        softAssertions.assertThat(response.getVacancy_id()).isEqualTo(vacancy.getId());
        softAssertions.assertThat(response.getVacancy_job_type()).isEqualTo("career");
        softAssertions.assertThat(sql.getDeletedOfResponseDocument(response.getId())).isEqualTo(false);
        softAssertions.assertAll();
    }
}
