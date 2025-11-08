package ru.t1.consulting.talentforce.tests.ui.users.userList;

import io.qameta.allure.*;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import ru.t1.consulting.talentforce.db.model.UserModel;
import ru.t1.consulting.talentforce.pages.elements.modalwindows.SortingModalWindow;
import ru.t1.consulting.talentforce.pages.users.UsersPage;
import ru.t1.consulting.talentforce.tests.BaseTest;
import ru.t1.consulting.talentforce.utils.annotation.Priority;
import ru.t1.consulting.talentforce.utils.annotation.PriorityLevel;
import ru.t1.consulting.talentforce.utils.annotation.Ui;

import java.util.List;
import java.util.Objects;

import static io.qameta.allure.Allure.parameter;
import static io.qameta.allure.Allure.step;
import static ru.t1.consulting.talentforce.pages.elements.modalwindows.SortingModalWindow.FieldSortName.SORTING;
import static ru.t1.consulting.talentforce.pages.elements.modalwindows.SortingModalWindow.FieldSortName.VALUE;
import static ru.t1.consulting.talentforce.pages.elements.modalwindows.SortingModalWindow.SortField;
import static ru.t1.consulting.talentforce.pages.elements.modalwindows.SortingModalWindow.SortField.USER;
import static ru.t1.consulting.talentforce.pages.elements.modalwindows.SortingModalWindow.SortField.values;
import static ru.t1.consulting.talentforce.pages.elements.modalwindows.SortingModalWindow.SortType.ASCENDING;
import static ru.t1.consulting.talentforce.pages.elements.modalwindows.SortingModalWindow.SortType.DESCENDING;
import static ru.t1.consulting.talentforce.pages.users.UsersPage.UserListButton.USERS_SORTING;
import static ru.t1.consulting.talentforce.steps.LoginSteps.openPage;

@Ui
@Owner("slavrentev")
@TmsLinks({@TmsLink("HRCRM-13792"), @TmsLink("HRCRM-12811")})
@Priority(PriorityLevel.HIGH)
@Epic("Пользователи")
@Feature("Список пользователей")
@DisplayName("Сортировка")
public class UserListSortingTest extends BaseTest {

    private final List<String> listFieldsSorting = List.of("Пользователь", "Логин", "Статус", "Тип пользователя");
    private final List<String> listTypesSorting = List.of("По возрастанию", "По убыванию");
    private UserModel admin;
    private UsersPage usersPage;
    private List<String> sortingList;

    @BeforeEach
    public void setUp() {
        admin = userManager.createAdmin();
        usersPage = openPage(admin, UsersPage.class);
    }

    @AfterEach
    void cleanUp() {
        userManager.deleteUser(admin);
    }

    @Test
    @AllureId("28124")
    @DisplayName("ТК1. Отображение информации сортировки")
    public void checkUsersSortingInfo() {
        usersPage.checkHeader()
                .checkSortingActivityIcon(false)
                .clickButton(USERS_SORTING, SortingModalWindow.class)
                .checkCurrentValues(USER, DESCENDING)
                .checkListValues(VALUE, listTypesSorting)
                .checkListValues(SORTING, listFieldsSorting)
                .checkButtonClickable("Сбросить", false)
                .checkButtonClickable("Применить", true);
    }

    @AllureId("28126")
    @ParameterizedTest
    @ValueSource(strings = {"Логин", "Пользователь", "Статус", "Тип пользователя"})
    @DisplayName("ТК2. Проверка сортировки")
    public void checkUsersSorting(String field) {
        parameter("Поле сортировки", field);
        step("Проверить сортировку по полю \"" + field + "\" по возрастанию", () -> {
            sortingList = getSortingList(field, ASCENDING);
            usersPage.checkHeader()
                    .checkSortingActivityIcon(false)
                    .clickButton(USERS_SORTING, SortingModalWindow.class)
                    .setSorting(Objects.requireNonNull(getValueField(field)), ASCENDING)
                    .checkButtonClickable("Сбросить", true)
                    .clickButton("Применить");
            usersPage.checkSortingActivityIcon(true)
                    .getUserTable()
                    .checkListValues("Логин", sortingList);
        });
        step("Сбросить сортировку", () -> {
            usersPage.clickButton(USERS_SORTING, SortingModalWindow.class)
                    .clickButton("Сбросить")
                    .clickButton("Применить");
            usersPage.checkSortingActivityIcon(false);
        });
        step("Проверить сортировку по полю \"" + field + "\" по убыванию", () -> {
            sortingList = getSortingList(field, DESCENDING);
            usersPage.checkHeader()
                    .checkSortingActivityIcon(false)
                    .clickButton(USERS_SORTING, SortingModalWindow.class)
                    .setSorting(Objects.requireNonNull(getValueField(field)), DESCENDING)
                    .checkButtonClickable("Сбросить", !field.equals("Пользователь"))
                    .clickButton("Применить");
            usersPage.checkSortingActivityIcon(!field.equals("Пользователь"))
                    .getUserTable()
                    .checkListValues("Логин", sortingList);
        });
    }

    private List<String> getSortingList(String field, SortingModalWindow.SortType type) {
        return sql.getSQLUsers().getListUsersBySorting(Objects.requireNonNull(getValueField(field)), type)
                .stream()
                .map(UserModel::getUser_name)
                .toList();
    }

    private SortField getValueField(String field) {
        for (SortField sortField : values()) {
            if (sortField.getName().equals(field))
                return sortField;
        }
        return null;
    }
}
