package ru.t1.consulting.talentforce.tests.ui.candidates.deduplication;

import io.qameta.allure.*;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import ru.t1.consulting.talentforce.db.model.CandidateModel;
import ru.t1.consulting.talentforce.db.model.UserModel;
import ru.t1.consulting.talentforce.pages.candidates.CandidateEditPage;
import ru.t1.consulting.talentforce.pages.candidates.CandidatePage;
import ru.t1.consulting.talentforce.pages.candidates.duplication.ComparingBlock;
import ru.t1.consulting.talentforce.pages.candidates.duplication.ComparingDuplicatesPage;
import ru.t1.consulting.talentforce.testdata.entitiesManager.CandidateManager;
import ru.t1.consulting.talentforce.tests.BaseTest;
import ru.t1.consulting.talentforce.utils.annotation.Ui;

import static com.codeborne.selenide.Selenide.page;
import static ru.t1.consulting.talentforce.steps.LoginSteps.openPage;
import static ru.t1.consulting.talentforce.utils.extentions.UiTestExtension.idRoleAutoRecruiter;

@Ui
@Owner("svfedorov")
@TmsLink("HRCRM-13788")
@Epic("Кандидаты")
@Feature("Дедупликация")
@DisplayName("Дубли")
@Story("Поиск дублей")
public class SearchingDuplicatesTest extends BaseTest {

    private CandidateModel candidate;
    private CandidateModel duplicate;
    private String duplicateId;
    private String phone;
    private UserModel user;

    @BeforeEach
    public void createTD() {
        user = userManager.createUser(idRoleAutoRecruiter);
        candidate = sql.getSQLCandidates().getRandomCandidateWithPhone();
        duplicate = candidateManager.createCandidateModel();
        phone = sql.getSQLCandidates().getValueCommunication(candidate.getId(), CandidateManager.MeansOfCommunication.PHONE_NUMBER);
    }

    @AfterEach
    public void clearTD() {
        candidateManager.deleteCandidate(duplicateId);
        userManager.deleteUser(user);
    }

    @Test
    @AllureId("27771")
    @DisplayName("Поиск дублей при создании/редактировании кандидата")
    public void searchForDuplicatesWhenCreating() {
        openPage(user, CandidatePage.class)
                .addCandidateManual();
        page(CandidateEditPage.class)
                .fillInputField("Фамилия", duplicate.getLast_name())
                .fillInputField("Имя", duplicate.getFirst_name())
                .fillInputField("Отчество", duplicate.getMiddle_name())
                .addCommunication("Телефон", phone)
                .clickSave(false);
        duplicateId = page(ComparingDuplicatesPage.class)
                .checkHeader("Кандидаты",duplicate.getName(), "Сравнить дубли")
                .checkFIO(ComparingBlock.CandidateType.MAIN, duplicate)
                .checkFIO(ComparingBlock.CandidateType.POTENTIAL, candidate)
                .clickSave()
                .checkDuplicateCountDisplayed(true, 1)
                .getIdCandidateFromUrl();
    }

    @Test
    @AllureId("27772")
    @DisplayName("Окно сравнения дублей")
    public void checkDuplicatesWindow() {
        openPage(user, CandidatePage.class)
                .addCandidateManual();
        page(CandidateEditPage.class)
                .fillInputField("Фамилия", duplicate.getLast_name())
                .fillInputField("Имя", duplicate.getFirst_name())
                .fillInputField("Отчество", duplicate.getMiddle_name())
                .addCommunication("Телефон", phone)
                .clickSave(false);
        page(ComparingDuplicatesPage.class)
                .checkHeader("Кандидаты",duplicate.getName(), "Сравнить дубли")
                .checkFIO(ComparingBlock.CandidateType.MAIN, duplicate)
                .checkFIO(ComparingBlock.CandidateType.POTENTIAL, candidate)
                .checkButtons();
    }
}
