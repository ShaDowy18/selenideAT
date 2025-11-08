package ru.t1.consulting.talentforce.tests.ui.candidates.candidatesList.filters;

import io.qameta.allure.*;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import ru.t1.consulting.talentforce.api.service.administration.Recovery;
import ru.t1.consulting.talentforce.db.model.CandidateModel;
import ru.t1.consulting.talentforce.db.model.UserModel;
import ru.t1.consulting.talentforce.pages.candidates.CandidatePage;
import ru.t1.consulting.talentforce.pages.elements.modalwindows.FilterModalWindow;
import ru.t1.consulting.talentforce.pages.elements.table.CandidateTable;
import ru.t1.consulting.talentforce.pages.elements.tabs.MainNavigationSidebar;
import ru.t1.consulting.talentforce.tests.BaseTest;
import ru.t1.consulting.talentforce.utils.annotation.Priority;
import ru.t1.consulting.talentforce.utils.annotation.PriorityLevel;
import ru.t1.consulting.talentforce.utils.annotation.Ui;
import ru.t1.consulting.talentforce.utils.extentions.UiTestExtension;

import java.util.List;

import static com.codeborne.selenide.Selenide.page;
import static io.qameta.allure.Allure.step;
import static ru.t1.consulting.talentforce.pages.elements.modalwindows.FilterModalWindow.CandidateFiller.*;
import static ru.t1.consulting.talentforce.steps.LoginSteps.openPage;

@Ui
@Owner("slavrentev")
@Priority(PriorityLevel.HIGH)
@Epic("Кандидаты")
@Feature("Список кандидатов")
@DisplayName("Фильтры")
@Story("Проверка сохранения состояния фильтра")
public class CheckSavingFiltersCandidateListTest extends BaseTest {

    private UserModel admin;
    private CandidateModel candidate;
    private CandidatePage candidatePage;
    private UserModel user;
    private String gender;
    private List<String> listCandidatesByFilter;

    @BeforeEach
    @Step("Подготовка тестовых данных")
    void setUp() {
        admin = userManager.createAdmin();
        user = userManager.createUser(UiTestExtension.idRoleAutoRecruiter);
        candidate = candidateManager.createCandidate(user);
        gender = candidate.getGender().equals("MALE") ? "Мужской" : "Женский";
        listCandidatesByFilter = sql.getSQLCandidates().getListCandidatesByTwoFilter(FULL_NAME, candidate.getName(), GENDER, candidate.getGender());
        new Recovery(admin).clearRedisCache();
        candidatePage = openPage(user, CandidatePage.class)
                .checkHeader();
    }

    @AfterEach
    @Step("Удаление тестовых данных")
    void cleanUp() {
        userManager.deleteUser(admin);
        userManager.deleteUser(user);
        candidateManager.deleteCandidate(candidate);
    }


    @Test
    @AllureId("761")
    @DisplayName("TK1. Сохранение фильтра кандидатов после перезахода в popup")
    public void checkSavingCandidatesFilterState() {
        step("Ввод новых значений фильтра", () -> {
            candidatePage
                    .checkActiveFilterIcon(false)
                    .clickButtonFilter()
                    .setValue(FilterModalWindow.CandidateFiller.FULL_NAME, candidate.getName())
                    .setValue(EXPERIENCE, candidate.getExperience())
                    .setValue(GENDER, gender)
                    .clickButton("Применить");
        });
        step("Проверка установленных значений", () -> {
            candidatePage
                    .checkActiveFilterIcon(true)
                    .getCandidateTable()
                    .scrollDown();
            candidatePage.clickButtonFilter()
                    .checkCurrentFieldValue(FilterModalWindow.CandidateFiller.FULL_NAME, candidate.getName())
                    .checkCurrentFieldValue(EXPERIENCE, candidate.getExperience())
                    .checkCurrentFieldValue(GENDER, gender)
                    .checkButtonClickable("Сбросить", true);
        });
    }

    @Test
    @AllureId("25135")
    @DisplayName("ТК2. Сохранение фильтра кандидатов после обновления страницы")
    public void checkSavingFilterAfterUpdate() {
        step("Ввод новых значений фильтра", () -> {
            candidatePage.checkActiveFilterIcon(false)
                    .clickButtonFilter()
                    .setValue(FULL_NAME, candidate.getName())
                    .setValue(GENDER, gender)
                    .clickButton("Применить");
            candidatePage.checkActiveFilterIcon(true)
                    .getCandidateTable()
                    .checkListValues(CandidateTable.CandidateTableColumns.FULL_NAME, listCandidatesByFilter);
        });
        refreshPage();
        step("Проверить установленные значения", () -> {
            candidatePage.checkActiveFilterIcon(true)
                    .clickButtonFilter()
                    .checkCurrentFieldValue(FULL_NAME, candidate.getName())
                    .checkCurrentFieldValue(GENDER, gender)
                    .checkButtonClickable("Сбросить", true);
            candidatePage.getCandidateTable()
                    .checkListValues(CandidateTable.CandidateTableColumns.FULL_NAME, listCandidatesByFilter);
        });
    }

    @Test
    @AllureId("25136")
    @DisplayName("ТК3. Сохранение фильтра кандидатов после перехода между модулями")
    public void checkSavingFilterAfterGoingModule() {
        step("Ввести новые значения фильтра", () -> {
            candidatePage.checkActiveFilterIcon(false)
                    .clickButtonFilter()
                    .setValue(FULL_NAME, candidate.getName())
                    .setValue(GENDER, gender)
                    .clickButton("Применить");
            candidatePage.checkActiveFilterIcon(true)
                    .getCandidateTable()
                    .checkListValues(CandidateTable.CandidateTableColumns.FULL_NAME, listCandidatesByFilter);
        });
        page(MainNavigationSidebar.class)
                .goToModule(MainNavigationSidebar.MainModule.VACANCIES);
        step("Проверить установленные значения", () -> {
            page(MainNavigationSidebar.class)
                    .goToModule(CandidatePage.class)
                    .checkActiveFilterIcon(true)
                    .clickButtonFilter()
                    .checkCurrentFieldValue(FULL_NAME, candidate.getName())
                    .checkCurrentFieldValue(GENDER, gender)
                    .checkButtonClickable("Сбросить", true);
            candidatePage.getCandidateTable()
                    .checkListValues(CandidateTable.CandidateTableColumns.FULL_NAME, listCandidatesByFilter);
        });
    }

    @Test
    @AllureId("25137")
    @DisplayName("ТК4. Сохранение фильтра кандидатов после перелогина")
    public void checkSavingFilterAfterRelogin() {
        step("Ввести новые значения фильтра", () -> {
            candidatePage.checkActiveFilterIcon(false)
                    .clickButtonFilter()
                    .setValue(FULL_NAME, candidate.getName())
                    .setValue(GENDER, gender)
                    .clickButton("Применить");
            candidatePage.checkActiveFilterIcon(true)
                    .getCandidateTable()
                    .checkListValues(CandidateTable.CandidateTableColumns.FULL_NAME, listCandidatesByFilter);
        });
        logOut();
        step("Проверить установленные значения", () -> {
            openPage(user, CandidatePage.class)
                    .checkActiveFilterIcon(true)
                    .clickButtonFilter()
                    .checkCurrentFieldValue(FULL_NAME, candidate.getName())
                    .checkCurrentFieldValue(GENDER, gender)
                    .checkButtonClickable("Сбросить", true);
            candidatePage.getCandidateTable()
                    .checkListValues(CandidateTable.CandidateTableColumns.FULL_NAME, listCandidatesByFilter);
        });
    }
}
