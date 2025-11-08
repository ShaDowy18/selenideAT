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
import ru.t1.consulting.talentforce.pages.elements.modalwindows.SortingModalWindow;
import ru.t1.consulting.talentforce.tests.BaseTest;
import ru.t1.consulting.talentforce.utils.annotation.Priority;
import ru.t1.consulting.talentforce.utils.annotation.PriorityLevel;
import ru.t1.consulting.talentforce.utils.annotation.Ui;
import ru.t1.consulting.talentforce.utils.extentions.UiTestExtension;

import java.util.List;

import static io.qameta.allure.Allure.step;
import static ru.t1.consulting.talentforce.pages.elements.modalwindows.SortingModalWindow.FieldSortName.SORTING;
import static ru.t1.consulting.talentforce.pages.elements.modalwindows.SortingModalWindow.FieldSortName.VALUE;
import static ru.t1.consulting.talentforce.pages.elements.modalwindows.SortingModalWindow.SortField.DATE_CREATED;
import static ru.t1.consulting.talentforce.pages.elements.modalwindows.SortingModalWindow.SortField.LOCATION;
import static ru.t1.consulting.talentforce.pages.elements.modalwindows.SortingModalWindow.SortType.ASCENDING;
import static ru.t1.consulting.talentforce.pages.elements.modalwindows.SortingModalWindow.SortType.DESCENDING;
import static ru.t1.consulting.talentforce.pages.elements.table.CandidateTable.CandidateTableColumns.FULL_NAME;
import static ru.t1.consulting.talentforce.steps.LoginSteps.openPage;

@Ui
@TmsLink("HRCRM-1819")
@Owner("slavrentev")
@Priority(PriorityLevel.HIGH)
@Epic("Кандидаты")
@Feature("Список кандидатов")
@DisplayName("Сортировка")
public class SortingTest extends BaseTest {

    private final List<String> listFieldsSorting = List.of("Дата создания", "Локация", "Фамилия", "Имя", "Дата изменения");
    private final List<String> listTypesSorting = List.of("По возрастанию", "По убыванию");
    private UserModel admin;
    private CandidateModel candidate;
    private UserModel user;
    private CandidatePage page;
    private List<String> sortingByDateCreated;
    private List<String> sortingByLocation;

    @BeforeEach
    @Step("Подготовка тестовых данных")
    void setUp() {
        admin = userManager.createAdmin();
        user = userManager.createUser(UiTestExtension.idRoleAutoRecruiter);
        candidate = candidateManager.createCandidate();
        sortingByDateCreated = sql.getSQLCandidates().getListCandidateBySorting(DATE_CREATED, ASCENDING);
        sortingByLocation = sql.getSQLCandidates().getListCandidateBySorting(LOCATION, DESCENDING);
        page = openPage(user, CandidatePage.class);
        page.getCandidateTable()
                .clickSettingColumnsButton()
                .setColumnVisible("Дата изменения", true)
                .clickButton("Применить");
        new Recovery(admin).clearRedisCache();
    }

    @AfterEach
    @Step("Удаление тестовых данных")
    void cleanUp() {
        userManager.deleteUser(user);
        userManager.deleteUser(admin);
        candidateManager.deleteCandidate(candidate);
    }

    @Test
    @AllureId("759")
    @DisplayName("ТК4. Проверка сортировки")
    public void checkCandidatesSorting() {
        step("Проверка отображения элементов", () -> {
            page.checkHeader()
                    .checkActiveSortingIcon(false)
                    .clickButtonSorting()
                    .checkListValues(SORTING, listFieldsSorting)
                    .checkListValues(VALUE, listTypesSorting)
                    .checkCurrentValues(DATE_CREATED, DESCENDING)
                    .checkButton("Сбросить", false)//дефект
                    .checkButton("Применить", true);
        });
        step("Сортировка \"По возрастанию\" по полю \"Дата изменения\"", () -> {
            new SortingModalWindow()
                    .setSorting(DATE_CREATED, ASCENDING)
                    .checkButtonClickable("Сбросить", true)
                    .clickButton("Применить");
            page.checkActiveSortingIcon(true)
                    .getCandidateTable()
                    .checkListValues(FULL_NAME, sortingByDateCreated);
        });
        step("Сортировка \"По убыванию\" по полю \"Локация\"", () -> {
            page.clickButtonSorting()
                    .checkCurrentValues(DATE_CREATED, ASCENDING)
                    .clickButton("Сбросить")
                    .clickButton("Применить");
            page.checkActiveSortingIcon(false)
                    .clickButtonSorting()
                    .checkCurrentValues(DATE_CREATED, DESCENDING) //дефект
                    .checkButton("Сбросить", false)
                    .setSorting(LOCATION, DESCENDING)
                    .clickButton("Применить");
            page.checkActiveSortingIcon(true)
                    .getCandidateTable()
                    .checkListValues(FULL_NAME, sortingByLocation);
        });
    }
}
