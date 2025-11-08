package ru.t1.consulting.talentforce.tests.ui.candidates.resumeRecognition;

import io.qameta.allure.*;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import ru.t1.consulting.talentforce.db.model.CandidateModel;
import ru.t1.consulting.talentforce.db.model.UserModel;
import ru.t1.consulting.talentforce.pages.candidates.CandidateEditPage;
import ru.t1.consulting.talentforce.pages.candidates.CandidatePage;
import ru.t1.consulting.talentforce.tests.BaseTest;
import ru.t1.consulting.talentforce.utils.annotation.Priority;
import ru.t1.consulting.talentforce.utils.annotation.PriorityLevel;
import ru.t1.consulting.talentforce.utils.annotation.Ui;
import ru.t1.consulting.talentforce.utils.extentions.UiTestExtension;

import static com.codeborne.selenide.Selenide.page;
import static org.assertj.core.api.AssertionsForClassTypes.assertThat;
import static ru.t1.consulting.talentforce.pages.candidates.CandidateViewPage.CandidateValues.LOCATION;
import static ru.t1.consulting.talentforce.steps.LoginSteps.openPage;

@Ui
@Owner("atsurupa")
@TmsLink("HRCRM-9322")
@Priority(PriorityLevel.MEDIUM)
@Epic("Кандидаты")
@Feature("Распознавание резюме")
@DisplayName("Негативный сценарий. Проверка справочников")
public class CheckingCitiesCatalogWhenRecognitionOfResumeTest extends BaseTest {
    private static final String lastName = "Лепский";
    private static final String firstName = "Михаил";
    private static final String middleName = "Денисович";
    private static final String location = "Городкоторогонет";
    private UserModel user;
    private CandidateModel candidate;

    @BeforeEach
    public void createTD() {
        user = userManager.createUser(UiTestExtension.idRoleAutoRecruiter);
    }

    @AfterEach
    public void deleteTD() {
        userManager.deleteUser(user);
        candidateManager.deleteCandidate(candidate);
    }

    @Test
    @AllureId("1257")
    @DisplayName("ТК. Проверка, что не засоряется старый справочник с городами")
    public void checkingCitiesCatalogWhenRecognitionOfResume() {
        openPage(user, CandidatePage.class)
                .addCandidateManual()
                .uploadValidDocument("src/test/resources/file/resumes/Автотестовое_резюме_тест_города.docx")
                .checkField("Фамилия", lastName)
                .checkField("Имя", firstName)
                .checkField("Отчество", middleName)
                .checkField("Локация", location)
                .fillSelectField("Источник резюме", "Архив")
                .clickSave(true)
                .checkCandidateFio(lastName + " " + firstName)
                .checkField(LOCATION, location);
        String candidateId = page(CandidateEditPage.class).getIdFromUrl();
        candidate = sql.getSQLCandidates().getCandidateByID(candidateId);
        assertThat(candidate.getCity()).isEqualTo(location);
        assertThat(sql.checkPresenceCity(location)).isFalse();
    }
}
