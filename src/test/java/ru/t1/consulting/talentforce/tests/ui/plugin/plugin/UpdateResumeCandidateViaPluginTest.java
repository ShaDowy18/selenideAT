package ru.t1.consulting.talentforce.tests.ui.plugin.plugin;

import io.qameta.allure.*;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import ru.t1.consulting.talentforce.config.TestConfig;
import ru.t1.consulting.talentforce.db.model.UserModel;
import ru.t1.consulting.talentforce.pages.HHruEmployeePage;
import ru.t1.consulting.talentforce.pages.HomePage;
import ru.t1.consulting.talentforce.pages.PluginPage;
import ru.t1.consulting.talentforce.pages.candidates.CandidateViewPage;
import ru.t1.consulting.talentforce.tests.BaseTest;
import ru.t1.consulting.talentforce.utils.annotation.Priority;
import ru.t1.consulting.talentforce.utils.annotation.PriorityLevel;
import ru.t1.consulting.talentforce.utils.annotation.Ui;

import java.util.ArrayList;
import java.util.List;

import static com.codeborne.selenide.Selenide.page;
import static org.assertj.core.api.Assertions.assertThat;
import static ru.t1.consulting.talentforce.pages.candidates.CandidateViewPage.CandidateValues.LOCATION;
import static ru.t1.consulting.talentforce.steps.LoginSteps.openPage;

@Ui
@TmsLink("HRCRM-3097")
@Priority(PriorityLevel.VERY_HIGH)
@Epic("Плагин")
@Feature("Плагин")
@DisplayName("Обновление резюме кандидата через плагин")
public class UpdateResumeCandidateViaPluginTest extends BaseTest {

    private final String rndSkill = sql.getRandomSkill().getName();
    private List<String> candidateInfo = new ArrayList<>();
    private UserModel admin;

    @BeforeEach
    public void createTD() {
        admin = userManager.createAdmin();
    }

    @AfterEach
    public void deleteTD() {
        userManager.deleteUser(admin);
    }


    @Test
    @AllureId("654")
    //@Disabled
    @DisplayName("ТК. Обновление резюме кандидата через плагин")
    public void updateResumeCandidateViaPlugin() {
        openPage(admin, HomePage.class);
        PluginPage pluginPage = page(PluginPage.class);
        PluginTest pluginTest = new PluginTest();
        pluginTest.goPluginOption();
        pluginPage.addSaveServer(TestConfig.config.url())
                .clickDisplayUserName()
                .clickDisplayHostName()
                .clickDisplayWorkExperience()
                .clickButtonSave();
        openPage(HHruEmployeePage.class).setCandidateLocation(sql.getRandomCities().getName())
                .setSkill(rndSkill);
        candidateInfo = page(HHruEmployeePage.class).saveCandidateInfo(candidateInfo);
        pluginPage.callPlugin();
        checkParsing();
        pluginPage.clickLoad()
                .selectCandidateForUpdate()
                .linkToCandidateAtStage();
        page(CandidateViewPage.class)
                .checkField(LOCATION, candidateInfo.get(4))
                .getResumeTab()
                .checkKeySkill(rndSkill);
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
        assertThat(pp.getFieldValue(PluginPage.FieldName.LastPost, "new")).as("Проверка Послденей должности").isEqualTo(candidateInfo.get(8));
        assertThat(pp.getFieldValue(PluginPage.FieldName.ResumeUrl, "new")).as("Проверка Ссылки на резюме").isEqualTo(candidateInfo.get(9));
    }
}
