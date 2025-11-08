package ru.t1.consulting.talentforce.tests.ui.candidates.deduplication;

import com.codeborne.selenide.Selenide;
import io.qameta.allure.*;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.parallel.Isolated;
import ru.t1.consulting.talentforce.api.service.administration.Scheduler;
import ru.t1.consulting.talentforce.db.model.CandidateModel;
import ru.t1.consulting.talentforce.db.model.UserModel;
import ru.t1.consulting.talentforce.pages.administrationPanel.Administration.AdministrationPage;
import ru.t1.consulting.talentforce.pages.administrationPanel.Administration.DuplicateSettingPage;
import ru.t1.consulting.talentforce.pages.candidates.CandidateDuplicatePage;
import ru.t1.consulting.talentforce.pages.candidates.CandidatePage;
import ru.t1.consulting.talentforce.pages.candidates.duplication.ComparingBlock;
import ru.t1.consulting.talentforce.pages.candidates.duplication.ComparingDuplicatesPage;
import ru.t1.consulting.talentforce.tests.BaseTest;
import ru.t1.consulting.talentforce.utils.annotation.Ui;

import static io.qameta.allure.Allure.step;
import static org.assertj.core.api.Assertions.assertThat;
import static ru.t1.consulting.talentforce.pages.administrationPanel.Administration.AdministrationPage.AdministrationSections.DUPLICATES_SETTINGS;
import static ru.t1.consulting.talentforce.steps.LoginSteps.openPage;
import static ru.t1.consulting.talentforce.utils.extentions.UiTestExtension.idRoleAutoRecruiter;

@Ui
@Isolated
@Owner("svfedorov")
@TmsLink("HRCRM-13788")
@Epic("Кандидаты")
@Feature("Дедупликация")
@DisplayName("Планировщик")
public class DuplicatesSchedulerTest extends BaseTest {

    private CandidateModel candidate;
    private CandidateModel duplicate;
    private UserModel user;
    private UserModel admin;

    @BeforeEach
    public void createTD() {
        user = userManager.createUser();
        userManager.setRole(user, idRoleAutoRecruiter);
        candidate = candidateManager.createCandidateForDeduplication(user);
        duplicate = candidateManager.createDuplicateForCandidate(user, candidate);
        admin = userManager.createAdmin();
    }

    @AfterEach
    public void clearTD() {
        candidateManager.deleteCandidate(candidate);
        candidateManager.deleteCandidate(duplicate);
        userManager.deleteUser(user);
        userManager.deleteUser(admin);
    }

    @Test
    @AllureId("27776")
    @DisplayName("Поиск дублей через планировщик")
    public void manualSearchDuplicatesByScheduler() {
        new Scheduler(admin).searchDuplicates();
        openPage(user, CandidateDuplicatePage.class)
                .getDuplicatesTable()
                .checkVisibleByColumnName("Фамилия", candidate.getLast_name(), true)
                .clickRow(candidate.getLast_name(), ComparingDuplicatesPage.class)
                .checkFIO(ComparingBlock.CandidateType.POTENTIAL, duplicate);
    }

    @Test
    @AllureId("27777")
    @DisplayName("Поиск дублей через планировщик с автоматическим слиянием")
    public void autoSearchDuplicatesByScheduler() {
        step("Провести автоматическое слияние дублей", () -> {
            openPage(admin, AdministrationPage.class)
                    .checkAdministrationPageIsOpen()
                    .goToSubsection(DUPLICATES_SETTINGS, DuplicateSettingPage.class)
                    .clickAutoMerge()
                    .clickSave()
                    .logOut();
            new Scheduler(admin).searchDuplicates();
            openPage(admin, AdministrationPage.class)
                    .checkAdministrationPageIsOpen()
                    .goToSubsection(DUPLICATES_SETTINGS, DuplicateSettingPage.class)
                    .clickAutoMerge()
                    .clickSave()
                    .logOut();
            Selenide.closeWindow();
        });
        openPage(user, CandidatePage.class)
                .openDuplicatesOfCandidates()
                .checkHeader()
                .getDuplicatesTable()
                .checkTableVisible(true)
                .checkVisibleByColumnName("Фамилия", candidate.getLast_name(), false);
        assertThat(sql.getSQLCandidates().getLastDuplicateDeleteFlag()).isTrue()
                .as("Проверить, что у последней записи дубля флаг \"deleted\" = 1");
    }

    @Test
    @AllureId("27778")
    @DisplayName("Проверка письма с отчетом после работы задания планировщика")
    public void checkEmailAfterScheduler() {
        getMailHogHelper().openMessage("Отчет о найденных дубликатах")
                .containsText("была проведена проверка на дубли кандидатов.")
                .containsText("Результаты проверки:")
                .containsText("Обнаружено дубликатов:")
                .containsText("Автоматически объединено дубликатов:");
    }
}
