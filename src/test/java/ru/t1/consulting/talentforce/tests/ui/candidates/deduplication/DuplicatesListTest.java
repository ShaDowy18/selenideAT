package ru.t1.consulting.talentforce.tests.ui.candidates.deduplication;

import io.qameta.allure.*;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import ru.t1.consulting.talentforce.db.model.UserModel;
import ru.t1.consulting.talentforce.pages.candidates.CandidateDuplicatePage;
import ru.t1.consulting.talentforce.pages.candidates.CandidatePage;
import ru.t1.consulting.talentforce.pages.elements.modalwindows.SortingModalWindow;
import ru.t1.consulting.talentforce.tests.BaseTest;
import ru.t1.consulting.talentforce.utils.annotation.Ui;

import java.util.List;

import static ru.t1.consulting.talentforce.steps.LoginSteps.openPage;
import static ru.t1.consulting.talentforce.utils.extentions.UiTestExtension.idRoleAutoRecruiter;

@Ui
@Owner("svfedorov")
@TmsLink("HRCRM-13788")
@Epic("Кандидаты")
@Feature("Дедупликация")
@DisplayName("Дубли")
@Story("Список дублей")
public class DuplicatesListTest extends BaseTest {

    private final List<String> defaultFields = List.of("Фамилия", "Имя", "Отчество", "Телефон", "Почта");
    private UserModel admin;
    private UserModel user;

    @BeforeEach
    public void createTD() {
        admin = userManager.createAdmin();
        user = userManager.createUser(idRoleAutoRecruiter);
    }

    @AfterEach
    public void deleteTD() {
        userManager.deleteUser(user);
        userManager.deleteUser(admin);
    }

    @Test
    @AllureId("27781")
    @DisplayName("Список дублей в модуле найденные дубликаты")
    public void listOfDuplicates() {
        CandidateDuplicatePage duplicatesPage = openPage(user, CandidatePage.class).openDuplicatesOfCandidates();
        duplicatesPage
                .checkHeader()
                .clickButtonFilter()
                .checkFieldsClickable(defaultFields, true)
                .closeWindow();
        duplicatesPage
                .clickButtonSorting()
                .checkListValues(SortingModalWindow.FieldSortName.SORTING, List.of("Фамилия", "Имя"))
                .closeWindow();
        duplicatesPage
                .getDuplicatesTable()
                .checkHeadings();
    }
}
