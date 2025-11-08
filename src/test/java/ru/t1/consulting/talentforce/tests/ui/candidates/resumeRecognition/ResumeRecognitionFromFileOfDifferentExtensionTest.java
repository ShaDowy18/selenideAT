package ru.t1.consulting.talentforce.tests.ui.candidates.resumeRecognition;

import io.qameta.allure.*;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import ru.t1.consulting.talentforce.db.model.UserModel;
import ru.t1.consulting.talentforce.pages.candidates.CandidatePage;
import ru.t1.consulting.talentforce.tests.BaseTest;
import ru.t1.consulting.talentforce.utils.annotation.Priority;
import ru.t1.consulting.talentforce.utils.annotation.PriorityLevel;
import ru.t1.consulting.talentforce.utils.annotation.Ui;
import ru.t1.consulting.talentforce.utils.extentions.UiTestExtension;

import static ru.t1.consulting.talentforce.steps.LoginSteps.openPage;

@Ui
@Owner("atsurupa")
@TmsLink("HRCRM-9322")
@Priority(PriorityLevel.MEDIUM)
@Epic("Кандидаты")
@Feature("Распознавание резюме")
@DisplayName("Распознавание резюме из файлов")
public class ResumeRecognitionFromFileOfDifferentExtensionTest extends BaseTest {
    private static final String lastName = "Ковалёва";
    private static final String firstName = "Екатерина";
    private static final String salary = "230 000";
    private static final String phone = "+375339003738";
    private static final String mail = "skatja.kovaljova1001@mail.ru";
    private static final String telegram = "katekov1";
    private static final String vk = "artegoman";
    private static final String site = "https://career.habr.com/artegoman";
    private UserModel user;

    @BeforeEach
    public void createTD() {
        user = userManager.createUser(UiTestExtension.idRoleAutoRecruiter);
    }

    @AfterEach
    public void deleteTD() {
        userManager.deleteUser(user);
    }

    @ParameterizedTest(name = " {0}.")
    @ValueSource(strings = {"doc"})
    @AllureId("351")
    @DisplayName("ТК1. Распознавание резюме из файлов. Расширение файла")
    public void resumeRecognitionFromFileOfDifferentFormatsTest(String format) {
        openPage(user, CandidatePage.class)
                .addCandidateManual()
                .checkResumeUploadBlock()
                .uploadValidDocument("src/test/resources/file/different_resume_formats/katerinakov." + format)
                .checkField("Фамилия", lastName)
                .checkField("Имя", firstName)
                .checkField("Локация", "Минск")
                .checkCommunications(phone)
                .checkCommunications(mail)
                .checkCommunications(telegram)
//                .checkCommunications(vk)
//                .checkCommunications(site)
                .checkField("Желаемая должность", "Front-end developer")
                .checkField("Опыт работы (лет)", "2 года")
                .checkField("Валюта", "₽");
    }

    @Test
    @AllureId("25179")
    @DisplayName("ТК2. Распознавание нескольких файлов резюме")
    public void recognitionOfSeveralResumes() {
        openPage(user, CandidatePage.class)
                .addCandidateManual()
                .checkResumeUploadBlock()
                .uploadValidDocument("src/test/resources/file/different_resume_formats/katerinakov.doc")
                .checkField("Фамилия", lastName)
                .checkField("Имя", firstName)
                .checkResumeTabs("Новое резюме")
                .uploadValidDocument("src/test/resources/file/standard_resume.doc")
                .checkHighlightingRequiredField("Источник резюме")
                .fillSelectField("Источник резюме", "Avito")
                .uploadValidDocument("src/test/resources/file/standard_resume.doc")
                .checkField("Фамилия", "Дасаев")
                .checkField("Имя", "Михаил")
                .checkResumeTabs("Новое резюме", "Avito")
                .checkField("Желаемая зарплата", "30 000");
    }
}
