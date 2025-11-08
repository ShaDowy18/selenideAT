package ru.t1.consulting.talentforce.tests.ui.plugin.plugin;

import io.qameta.allure.*;
import org.junit.jupiter.api.*;
import ru.t1.consulting.talentforce.config.TestConfig;
import ru.t1.consulting.talentforce.db.model.UserModel;
import ru.t1.consulting.talentforce.pages.HHruEmployeePage;
import ru.t1.consulting.talentforce.pages.HomePage;
import ru.t1.consulting.talentforce.pages.PluginPage;
import ru.t1.consulting.talentforce.testdata.faker.Fio;
import ru.t1.consulting.talentforce.testdata.faker.GeneratorTestData;
import ru.t1.consulting.talentforce.tests.BaseTest;
import ru.t1.consulting.talentforce.utils.annotation.Priority;
import ru.t1.consulting.talentforce.utils.annotation.PriorityLevel;
import ru.t1.consulting.talentforce.utils.annotation.Ui;

import java.util.ArrayList;
import java.util.List;

import static com.codeborne.selenide.Selenide.page;
import static org.assertj.core.api.Assertions.assertThat;
import static ru.t1.consulting.talentforce.steps.LoginSteps.openPage;

@Ui
@TmsLink("HRCRM-1157")
@Priority(PriorityLevel.VERY_HIGH)
@Epic("Плагин")
@Feature("Плагин")
@DisplayName("Загрузка кандидата")
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
public class CandidateUploadingTest extends BaseTest {

    private final Fio rndFio = new GeneratorTestData().getFullNameAutotest();
    private UserModel user;
    //private final String file = "src/main/resources/TestData/CandidateHH.json";
    private List<String> candidateInfo = new ArrayList<>();

    @BeforeAll
    void beforeAll() {
        user = userManager.createAdmin();
    }

    @AfterAll
    void afterAll() {
        userManager.deleteUser(user);
    }

    @Test
    @AllureId("592")
    //@Disabled
    @DisplayName("ТК. Загрузка кандидата через плагин")
    public void candidateUploading() {
        openPage(user, HomePage.class);
        PluginPage pluginPage = page(PluginPage.class);
        PluginTest pluginTest = new PluginTest();
        pluginTest.goPluginOption();
        pluginPage.addSaveServer(TestConfig.config.url())
                .clickDisplayUserName()
                .clickDisplayHostName()
                .clickDisplayWorkExperience()
                .clickButtonSave();
        openPage(HHruEmployeePage.class).setCandidateFIO(rndFio.getFullName());
        candidateInfo = page(HHruEmployeePage.class).saveCandidateInfo(candidateInfo);
        pluginPage.callPlugin();
        checkParsing();
        pluginPage.addComment("Загружен с hh.ru")
                .clickRespond()
                .selectVacancy(user.getLast_name() + " " + user.getFirst_name())
                .clickLoad()
                .clickLoad()
                .linkToCandidateAtStage();
    }

    @Step("Проверка правильности парсинга данных")
    public void checkParsing() {
        PluginPage pp = page(PluginPage.class);
        assertThat(pp.getFieldValue(PluginPage.FieldName.LastName, "new")).as("Проверка Фамилии").isEqualTo(candidateInfo.get(0));
        assertThat(pp.getFieldValue(PluginPage.FieldName.FirstName, "new")).as("Проверка Имени").isEqualTo(candidateInfo.get(1));
        assertThat(pp.getFieldValue(PluginPage.FieldName.MiddleName, "new")).as("Проверка Отчества").isEqualTo(candidateInfo.get(2));
        assertThat(pp.getFieldValue(PluginPage.FieldName.Gender, "new")).as("Проверка Пола").isEqualTo(candidateInfo.get(3));
        assertThat(pp.getFieldValue(PluginPage.FieldName.Location, "new")).as("Проверка Локации").isEqualTo(candidateInfo.get(4));
        assertThat(pp.getFieldValue(PluginPage.FieldName.Specialty, "new")).as("Проверка Специальности").isEqualTo(candidateInfo.get(5));
        assertThat(pp.getFieldValue(PluginPage.FieldName.WorkExperience, "new")).as("Проверка Опыта работы").isEqualTo(candidateInfo.get(6));
        assertThat(pp.getFieldValue(PluginPage.FieldName.LastWork, "new")).as("Проверка Последнего места работы").isEqualTo(candidateInfo.get(7));
        assertThat(pp.getFieldValue(PluginPage.FieldName.LastPost, "new")).as("Проверка Последней должности").isEqualTo(candidateInfo.get(8));
        assertThat(pp.getFieldValue(PluginPage.FieldName.ResumeUrl, "new")).as("Проверка Ссылки на резюме").isEqualTo(candidateInfo.get(9));
    }

}
