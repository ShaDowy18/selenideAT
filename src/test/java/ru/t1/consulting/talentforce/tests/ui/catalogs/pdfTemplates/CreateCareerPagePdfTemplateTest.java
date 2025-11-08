package ru.t1.consulting.talentforce.tests.ui.catalogs.pdfTemplates;

import io.qameta.allure.*;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import ru.t1.consulting.talentforce.db.model.UserModel;
import ru.t1.consulting.talentforce.pages.administrationPanel.References.PdfTemplateEditViewPage;
import ru.t1.consulting.talentforce.utils.annotation.Priority;
import ru.t1.consulting.talentforce.utils.annotation.PriorityLevel;
import ru.t1.consulting.talentforce.utils.annotation.Ui;
import ru.t1.consulting.talentforce.utils.extentions.UiTestExtension;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;

import static ru.t1.consulting.talentforce.TFProject.sql;
import static ru.t1.consulting.talentforce.TFProject.userManager;
import static ru.t1.consulting.talentforce.steps.LoginSteps.openPage;

@Ui
@TmsLink("HRCRM-5138")
@Priority(PriorityLevel.MEDIUM)
@Epic("Справочники")
@Feature("Шаблоны PDF Для выгрузки")
@DisplayName("Создание pdf шаблона карьерной страницы")
public class CreateCareerPagePdfTemplateTest {

    private String templateName;
    private String content;
    private UserModel user;

    @BeforeEach
    @Step("Подготовка тестовых данных")
    public void setUp() throws IOException {
        user = userManager.createUser(UiTestExtension.idRoleAutoRecruiter);
        templateName = "Тестовый шаблон";
        content = Files.readString(Paths.get("src/test/resources/file/htmlCareerPageTemplate.txt"));
    }

    @AfterEach
    @Step("Удаление тестовых данных")
    public void cleanUp() {
        userManager.deleteUser(user);
        sql.deletePdfTemplate(templateName);
    }

    @Test
    @AllureId("282")
    @DisplayName("ТК. Создание pdf шаблона карьерной страницы")
    public void createCareerPagePdfTemplate() {
        openPage(user, PdfTemplateEditViewPage.class)
                .fillTemplateName(templateName)
                .selectType("Публикация")
                .checkSelectField("Вставка поля:", "HRPAC_PUBLISHED_VACANCY", "Опубликованные вакансии")
                .setCheckbox()
                .fillTemplateContent(content)
                .checkInputField("Ответственный(ая):", user.getLast_name() + " " + user.getFirst_name())
                .clickSave()
                .checkElem("//div[@class='t396__elem tn-elem tn-elem__3916878351470209944682']", "Работа в нашей компании");
    }
}
