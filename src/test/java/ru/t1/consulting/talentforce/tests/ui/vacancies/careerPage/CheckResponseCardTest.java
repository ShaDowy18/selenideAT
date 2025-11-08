package ru.t1.consulting.talentforce.tests.ui.vacancies.careerPage;

import com.codeborne.selenide.Selenide;
import io.qameta.allure.*;
import org.junit.jupiter.api.*;
import ru.t1.consulting.talentforce.config.TestConfig;
import ru.t1.consulting.talentforce.db.model.ResponseModel;
import ru.t1.consulting.talentforce.db.model.UserModel;
import ru.t1.consulting.talentforce.db.model.VacancyModel;
import ru.t1.consulting.talentforce.pages.elements.tabs.DocumentTab;
import ru.t1.consulting.talentforce.pages.elements.tabs.vacancy.ResponsesTab;
import ru.t1.consulting.talentforce.pages.vacancies.CareerPage;
import ru.t1.consulting.talentforce.pages.vacancies.VacancyViewPage;
import ru.t1.consulting.talentforce.tests.BaseTest;
import ru.t1.consulting.talentforce.utils.MoscowDateAndTimeConverter;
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
import static ru.t1.consulting.talentforce.pages.CandidateRespondsPage.ResponseFields.*;
import static ru.t1.consulting.talentforce.pages.elements.table.DocumentTable.DocumentTableColumns.AUTHOR;
import static ru.t1.consulting.talentforce.pages.elements.table.DocumentTable.DocumentTableColumns.DATE_AND_TIME;
import static ru.t1.consulting.talentforce.steps.LoginSteps.openPage;

@Ui
@Disabled
@Owner("slavrentev")
@TmsLink("HRCRM-8811")
@Priority(PriorityLevel.MEDIUM)
@Epic("Вакансии")
@Feature("Карьерная страница")
@DisplayName("Проверка карточки отклика")
public class CheckResponseCardTest extends BaseTest {

    private final static String documentName = "standard_resume.doc";
    private String templateName;
    private VacancyModel vacancy;
    private String candidateFirstName;
    private String candidateLastName;
    private String candidateEmail;
    private String candidatePhone;
    private ResponseModel response;
    private String date;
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
        vacancy = vacancyManager.createVacancy(user);
        vacancyManager.createPublication(vacancy, user.getId());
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
                    .addResume("src/test/resources/file/" + documentName)
                    .clickSend();
            Selenide.switchTo().alert().accept();
        });
        response = sql.getResponseByLastName(candidateLastName);
        date = MoscowDateAndTimeConverter.formatDDMMYYYY();
    }

    @AfterEach
    @Step("Удаление тестовых данных")
    public void deleteTD() {
        vacancyManager.deleteVacancy(vacancy);
        userManager.deleteUser(user);
        sql.deletePdfTemplate(templateName);
    }

    @Test
    @AllureId("891")
    @DisplayName("Проверка карточки отклика")
    public void checkResponseCard() {
        openPage(VacancyViewPage.class, vacancy.getId())
                .goToTab(ResponsesTab.class)
                .openResponse(candidateLastName + " " + candidateFirstName)
                .checkField(FULL_NAME, candidateLastName + " " + candidateFirstName)
                .checkField(PHONE, "7" + candidatePhone)
                .checkField(EMAIL, candidateEmail)
                .checkField(SOURCE, "Карьерная страница")
                .checkButton("Принять", true)
                .checkButton("Отклонить", true)
                .goToTab(DocumentTab.class)
                .getDocumentTable()
                .checkTableVisibility()
                .checkDocumentVisible(documentName, true)
                .checkDocumentField(AUTHOR, documentName, sql.getSQLUsers().getUserByUserName("admin").getFirst_name())
                .checkDocumentField(DATE_AND_TIME, documentName, date)
                .downloadDocument(documentName);
    }
}
