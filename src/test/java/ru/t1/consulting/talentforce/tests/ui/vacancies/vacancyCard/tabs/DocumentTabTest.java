package ru.t1.consulting.talentforce.tests.ui.vacancies.vacancyCard.tabs;

import io.qameta.allure.*;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import ru.t1.consulting.talentforce.db.model.UserModel;
import ru.t1.consulting.talentforce.db.model.VacancyModel;
import ru.t1.consulting.talentforce.pages.elements.tabs.DocumentTab;
import ru.t1.consulting.talentforce.pages.vacancies.VacancyViewPage;
import ru.t1.consulting.talentforce.tests.BaseTest;
import ru.t1.consulting.talentforce.utils.MoscowDateAndTimeConverter;
import ru.t1.consulting.talentforce.utils.annotation.Priority;
import ru.t1.consulting.talentforce.utils.annotation.PriorityLevel;
import ru.t1.consulting.talentforce.utils.annotation.Ui;
import ru.t1.consulting.talentforce.utils.extentions.UiTestExtension;

import java.io.File;

import static io.qameta.allure.Allure.step;
import static ru.t1.consulting.talentforce.steps.LoginSteps.openPage;

@Ui
@Owner("slavrentev")
@TmsLink("HRCRM-2503")
@Priority(PriorityLevel.HIGH)
@Epic("Вакансии")
@Feature("Карточка вакансии")
@DisplayName("Вкладки")
@Story("Вкладка \"Документы\"")
public class DocumentTabTest extends BaseTest {

    private final String directoryPath = "src/test/resources/file/";
    private VacancyModel vacancy;
    private UserModel user;
    private int countDocuments;
    private VacancyViewPage vacancyPage;

    @BeforeEach
    @Step("Подготовка тестовых данных")
    public void setUp() {
        user = userManager.createUser(UiTestExtension.idRoleAutoRecruiter);
        vacancy = vacancyManager.createVacancy();
        countDocuments = 0;
        vacancyPage = openPage(user, VacancyViewPage.class, vacancy.getId());
    }

    @AfterEach
    @Step("Удаление тестовых данных")
    public void cleanUp() {
        userManager.deleteUser(user);
        vacancyManager.deleteVacancy(vacancy);
    }

    @Test
    @AllureId("420")
    @Issue("HRCRM-12629")
    @DisplayName("ТК. Работа с документами")
    public void documentHandling() {
        DocumentTab documentTab = vacancyPage.goToTab(DocumentTab.class);
        step("Проверка отсутствия документов", () -> {
            documentTab.checkPresenceDocuments(false);
        });
        step("Прикрепление файла > 20мб", () -> {
            documentTab.checkPresenceDocuments(false)
                    .uploadDocument(directoryPath + "29mb-file.docx")
                    .checkErrorMessage()
                    .checkPresenceDocuments(false);
        });
        step("Прикрепление PDF файла", () -> {
            documentTab.uploadDocument(directoryPath + "1mb.pdf")
                    .getDocumentTable()
                    .checkCountDocuments(countDocuments + 1)
                    .checkDocumentFields("1mb.pdf", MoscowDateAndTimeConverter.getCurrentMoscowTime().toLocalDateTime(), user);
        });
        step("Прикрепление TXT файла", () -> {
            documentTab.uploadDocument(directoryPath + "1mb.txt")
                    .getDocumentTable()
                    .checkCountDocuments(countDocuments + 2)
                    .checkDocumentFields("1mb.txt", MoscowDateAndTimeConverter.getCurrentMoscowTime().toLocalDateTime(), user);
        });
        step("Прикрепление DOCX файла", () -> {
            documentTab.uploadDocument(directoryPath + "test_document.docx")
                    .getDocumentTable()
                    .checkCountDocuments(countDocuments + 3)
                    .checkDocumentFields("test_document.docx", MoscowDateAndTimeConverter.getCurrentMoscowTime().toLocalDateTime(), user);
        });
        step("Скачивание документа", () -> {
            File file = documentTab.getDocumentTable()
                    .downloadDocument("test_document.docx");
            checkDownloadWordDocument(file, "Тест");
        });
        step("Удаление документа", () -> {
            documentTab.getDocumentTable()
                    .deleteDocument("test_document.docx")
                    .checkDocumentVisible("test_document.docx", false)
                    .checkCountDocuments(countDocuments + 2);
        });

    }

}
