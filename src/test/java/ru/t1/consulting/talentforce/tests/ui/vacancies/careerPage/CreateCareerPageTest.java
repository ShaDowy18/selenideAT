package ru.t1.consulting.talentforce.tests.ui.vacancies.careerPage;

import io.qameta.allure.*;
import org.junit.jupiter.api.*;
import ru.t1.consulting.talentforce.db.model.UserModel;
import ru.t1.consulting.talentforce.db.model.VacancyModel;
import ru.t1.consulting.talentforce.pages.vacancies.VacancyEditPage;
import ru.t1.consulting.talentforce.pages.vacancies.VacancyEditPage.VacancyFormField;
import ru.t1.consulting.talentforce.pages.vacancies.VacancyViewPage;
import ru.t1.consulting.talentforce.tests.BaseTest;
import ru.t1.consulting.talentforce.utils.annotation.Priority;
import ru.t1.consulting.talentforce.utils.annotation.PriorityLevel;
import ru.t1.consulting.talentforce.utils.annotation.Ui;
import ru.t1.consulting.talentforce.utils.extentions.UiTestExtension;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;

import static ru.t1.consulting.talentforce.steps.LoginSteps.openPage;

@Ui
@Owner("slavrentev")
@TmsLink("HRCRM-5139")
@Issues({@Issue("HRCRM-7120"), @Issue("HRCRM-8911")}) //Форматирование значения оклада при публикации
@Priority(PriorityLevel.HIGH)
@Epic("Вакансии")
@Feature("Карьерная страница")
@DisplayName("Создание карьерной страницы")
@Disabled("Карьерная страница перенесена в публикатор")
public class CreateCareerPageTest extends BaseTest {

    private String templateName;
    private String boldText;
    private UserModel user;
    private VacancyModel vacancy;

    @BeforeEach
    @Step("Подготовка тестовых данных")
    void setUp() throws IOException {
        user = userManager.createUser(UiTestExtension.idRoleAutoRecruiter);
        templateName = "Тестовый шаблон";
        String content = Files.readString(Paths.get("src/test/resources/file/htmlCareerPageTemplate.txt"));
        sql.createPdfTemplate(templateName, user.getId(), content);
        boldText = "bold text";
    }

    @AfterEach
    @Step("Удаление тестовых данных")
    void cleanUp() {
        userManager.deleteUser(user);
        sql.deletePdfTemplate(templateName);
        vacancyManager.deleteVacancy(vacancy);
    }

    @Test
    @AllureId("281")
    @DisplayName("ТК. Создание карьерной страницы")
    public void createCareerPage() {
        VacancyViewPage vacancyPage = openPage(user, VacancyEditPage.class)
                .choiceVacancyTemplate("Инженер")
                .fillField(VacancyFormField.REASON, "Замена")
                .fillField(VacancyFormField.COUNT_START, "1")
                .fillField(VacancyFormField.DEMANDS, "__" + boldText + "__\n test text")
                .fillField(VacancyFormField.RESPONSIBILITIES, "__" + boldText + "__\n test text")
                //  .setCheckbox(VacancyEditPage.CheckBoxes.PUBLICATION, true)
                // .clearField(VacancyFormField.PDF_TEMPLATE, templateName)
                .clickSave()
                .checkNameVacancy("Инженер");
        vacancy = sql.getSQLVacancies().getVacancyByID(vacancyPage.getIdFromUrl());
//        vacancyPage
//                .goToTab(DescriptionTab.class)
//                .checkValue(DescriptionTab.DescriptionFields.LINK_TO_CAREER_PAGE,TestConfig.config.urlProxy() + "/index.php?entryPoint=VacancyEntrypoint&vacancyId=" + vacancy.getId())
//                .goToCareerPage()
//                .checkHeader()
//                .checkVacancyName(vacancy.getName())
//                .checkBoldText(boldText);
        //.checkSalaryFrom("1 000"); //todo дефект
    }
}
