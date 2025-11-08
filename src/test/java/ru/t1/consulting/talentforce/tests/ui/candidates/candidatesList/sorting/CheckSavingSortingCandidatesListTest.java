package ru.t1.consulting.talentforce.tests.ui.candidates.candidatesList.sorting;


import io.qameta.allure.*;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import ru.t1.consulting.talentforce.api.service.administration.Recovery;
import ru.t1.consulting.talentforce.db.model.CandidateModel;
import ru.t1.consulting.talentforce.db.model.UserModel;
import ru.t1.consulting.talentforce.pages.candidates.CandidatePage;
import ru.t1.consulting.talentforce.pages.elements.tabs.MainNavigationSidebar;
import ru.t1.consulting.talentforce.tests.BaseTest;
import ru.t1.consulting.talentforce.utils.annotation.Priority;
import ru.t1.consulting.talentforce.utils.annotation.PriorityLevel;
import ru.t1.consulting.talentforce.utils.annotation.Ui;
import ru.t1.consulting.talentforce.utils.extentions.UiTestExtension;

import java.util.List;

import static com.codeborne.selenide.Selenide.page;
import static io.qameta.allure.Allure.step;
import static ru.t1.consulting.talentforce.pages.elements.modalwindows.SortingModalWindow.SortField.LAST_NAME;
import static ru.t1.consulting.talentforce.pages.elements.modalwindows.SortingModalWindow.SortType.ASCENDING;
import static ru.t1.consulting.talentforce.pages.elements.table.CandidateTable.CandidateTableColumns.FULL_NAME;
import static ru.t1.consulting.talentforce.steps.LoginSteps.openPage;

@Ui
@Owner("slavrentev")
@Priority(PriorityLevel.HIGH)
@Epic("Кандидаты")
@Feature("Список кандидатов")
@DisplayName("Сортировка")
public class CheckSavingSortingCandidatesListTest extends BaseTest {

    private UserModel admin;
    private CandidateModel candidate;
    private CandidatePage candidatePage;
    private UserModel user;
    private List<String> listCandidatesSorting;

    @BeforeEach
    @Step("Подготовка тестовых данных")
    void setUp() {
        admin = userManager.createAdmin();
        user = userManager.createUser(UiTestExtension.idRoleAutoRecruiter);
        candidate = candidateManager.createCandidate(user);
        listCandidatesSorting = sql.getSQLCandidates().getListCandidateBySorting(LAST_NAME, ASCENDING);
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
    @AllureId("25138")
    @DisplayName("ТК1. Сохранение сортировки кандидатов после обновления страницы")
    public void checkSavingSortingAfterUpdate() {
        step("Ввести значения сортировки", () -> {
            candidatePage.checkActiveSortingIcon(false)
                    .clickButtonSorting()
                    .setSorting(LAST_NAME, ASCENDING)
                    .checkButtonClickable("Сбросить", true)
                    .clickButton("Применить");
            candidatePage.getCandidateTable()
                    .checkListValues(FULL_NAME, listCandidatesSorting);
        });
        refreshPage();
        step("Проверить установленные значения", () -> {
            candidatePage.checkActiveSortingIcon(true)
                    .clickButtonSorting()
                    .checkCurrentValues(LAST_NAME, ASCENDING)
                    .checkButtonClickable("Сбросить", true)
                    .closeWindow();
            candidatePage.getCandidateTable()
                    .checkListValues(FULL_NAME, listCandidatesSorting);
        });
    }

    @Test
    @AllureId("25139")
    @DisplayName("ТК2. Сохранение сортировки кандидатов после перехода между модулями")
    public void checkSavingSortingAfterGoingModule() {
        step("Ввести значения сортировки", () -> {
            candidatePage.checkActiveSortingIcon(false)
                    .clickButtonSorting()
                    .setSorting(LAST_NAME, ASCENDING)
                    .checkButtonClickable("Сбросить", true)
                    .clickButton("Применить");
            candidatePage.getCandidateTable()
                    .checkListValues(FULL_NAME, listCandidatesSorting);
        });
        page(MainNavigationSidebar.class)
                .goToModule(MainNavigationSidebar.MainModule.VACANCIES);
        step("Проверить установленные значения", () -> {
            page(MainNavigationSidebar.class)
                    .goToModule(CandidatePage.class)
                    .checkActiveSortingIcon(true)
                    .clickButtonSorting()
                    .checkCurrentValues(LAST_NAME, ASCENDING)
                    .checkButtonClickable("Сбросить", true)
                    .closeWindow();
            candidatePage.getCandidateTable()
                    .checkListValues(FULL_NAME, listCandidatesSorting);
        });
    }

    @Test
    @AllureId("25140")
    @DisplayName("ТК3. Сохранение сортировки кандидатов после перелогина")
    public void checkSavingSortingAfterRelogin() {
        step("Ввести значения сортировки", () -> {
            candidatePage.checkActiveSortingIcon(false)
                    .clickButtonSorting()
                    .setSorting(LAST_NAME, ASCENDING)
                    .checkButtonClickable("Сбросить", true)
                    .clickButton("Применить");
            candidatePage.getCandidateTable()
                    .checkListValues(FULL_NAME, listCandidatesSorting);
        });
        logOut();
        step("Проверить установленные значения", () -> {
            openPage(user, CandidatePage.class)
                    .checkActiveSortingIcon(true)
                    .clickButtonSorting()
                    .checkCurrentValues(LAST_NAME, ASCENDING)
                    .checkButtonClickable("Сбросить", true)
                    .closeWindow();
            candidatePage.getCandidateTable()
                    .checkListValues(FULL_NAME, listCandidatesSorting);
        });
    }

}
