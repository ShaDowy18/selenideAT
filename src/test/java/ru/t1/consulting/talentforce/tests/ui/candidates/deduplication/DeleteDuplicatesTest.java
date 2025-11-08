package ru.t1.consulting.talentforce.tests.ui.candidates.deduplication;

import io.qameta.allure.*;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import ru.t1.consulting.talentforce.db.model.CandidateModel;
import ru.t1.consulting.talentforce.db.model.UserModel;
import ru.t1.consulting.talentforce.pages.candidates.CandidateDuplicatePage;
import ru.t1.consulting.talentforce.pages.candidates.CandidatePage;
import ru.t1.consulting.talentforce.pages.candidates.CandidateViewPage;
import ru.t1.consulting.talentforce.pages.candidates.duplication.ComparingDuplicatesPage;
import ru.t1.consulting.talentforce.pages.elements.modalwindows.ModalWindow;
import ru.t1.consulting.talentforce.testdata.entitiesManager.CandidateManager;
import ru.t1.consulting.talentforce.tests.BaseTest;
import ru.t1.consulting.talentforce.utils.annotation.Ui;

import static com.codeborne.selenide.Selenide.page;
import static org.assertj.core.api.Assertions.assertThat;
import static ru.t1.consulting.talentforce.pages.elements.table.CandidateTable.CandidateTableColumns.FULL_NAME;
import static ru.t1.consulting.talentforce.steps.LoginSteps.openPage;
import static ru.t1.consulting.talentforce.utils.extentions.UiTestExtension.idRoleAutoRecruiter;

@Ui
@Owner("svfedorov")
@TmsLink("HRCRM-13788")
@Epic("Кандидаты")
@Feature("Дедупликация")
@DisplayName("Дубли")
@Story("Удаление дублей")
public class DeleteDuplicatesTest extends BaseTest {

    private UserModel user;
    private CandidateModel candidate;
    private CandidateModel duplicate;
    private String duplicateId;
    private String phone;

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
    @AllureId("27782")
    @DisplayName("Проверка удаления дубля при удалении кандидата")
    public void checkDeletingDuplicate() {
        openPage(user, CandidatePage.class)
                .addCandidateManual()
                .fillInputField("Фамилия", duplicate.getLast_name())
                .fillInputField("Имя", duplicate.getFirst_name())
                .fillInputField("Отчество", duplicate.getMiddle_name())
                .addCommunication("Телефон", phone)
                .clickSave(false);
        duplicateId = page(ComparingDuplicatesPage.class)
                .checkHeader("Кандидаты",duplicate.getName(), "Сравнить дубли")
                .clickSave()
                .getIdCandidateFromUrl();
        openPage(CandidatePage.class)
                .openDuplicatesOfCandidates()
                .checkHeader()
                .getDuplicatesTable()
                .checkVisibleByColumnName("Фамилия", duplicate.getLast_name(), true);
        openPage(CandidateViewPage.class, duplicateId)
                .clickMenuItem()
                .selectActionInMenu("Удалить кандидата");
        new ModalWindow("Удалить кандидата")
                .clickOk();
        refreshPage();
        page(CandidatePage.class)
                .getCandidateTable()
                .checkVisibleByColumnName(FULL_NAME.getName(), duplicate.getLast_name(), false);
        openPage(CandidateDuplicatePage.class)
                .getDuplicatesTable()
                .checkVisibleByColumnName("Фамилия", duplicate.getLast_name(), false);
        assertThat(sql.getSQLCandidates().getDeleteFieldCandidate(duplicateId)).isTrue()
                .as("Проверить, что у кандидата " + duplicate.getLast_name() + " флаг \"not_duplicate\" = 1");

        //уточнить в ТЗ по этой проверке
//        assertThat(sql.getSQLCandidates().getDuplicateDeleteFlag(candidateA, candidateB)).isTrue()
//                .as("Проверить, что у обоих кандидатов флаг \"deleted\" = 1");
    }
}
