package ru.t1.consulting.talentforce.tests.ui.coordinations.requests;


import io.qameta.allure.*;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.parallel.Isolated;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import ru.t1.consulting.talentforce.api.service.coordination.CoordinationApiManager;
import ru.t1.consulting.talentforce.db.model.CoordinationModel;
import ru.t1.consulting.talentforce.db.model.UserModel;
import ru.t1.consulting.talentforce.pages.coordinations.RequestsListPage;
import ru.t1.consulting.talentforce.pages.elements.modalwindows.FilterModalWindow;
import ru.t1.consulting.talentforce.pages.elements.modalwindows.SortingModalWindow;
import ru.t1.consulting.talentforce.pages.elements.table.RequestsTable;
import ru.t1.consulting.talentforce.testdata.entitiesManager.CoordinationScenarioManager;
import ru.t1.consulting.talentforce.tests.BaseTest;
import ru.t1.consulting.talentforce.utils.annotation.Ui;

import java.sql.Date;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;

import static com.codeborne.selenide.Selenide.page;
import static io.qameta.allure.Allure.parameter;
import static ru.t1.consulting.talentforce.pages.elements.modalwindows.FilterModalWindow.CoordinationFilter.*;
import static ru.t1.consulting.talentforce.pages.elements.modalwindows.FilterModalWindow.Switcher.REQUIRED_ACTION;
import static ru.t1.consulting.talentforce.pages.elements.table.Table.TableAlert.REQUESTS_FILTERS;
import static ru.t1.consulting.talentforce.pages.elements.table.Table.TableAlert.REQUESTS_NOT_EXIST;
import static ru.t1.consulting.talentforce.steps.LoginSteps.openPage;
import static ru.t1.consulting.talentforce.testdata.SQL.SQLCoordination.CoordinationType.COORDINATION;
import static ru.t1.consulting.talentforce.testdata.SQL.SQLCoordination.CoordinationType.REQUEST;
import static ru.t1.consulting.talentforce.utils.extentions.UiTestExtension.idRoleAutoRecruiter;

@Ui
@Isolated
@Owner("svfedorov")
@TmsLink("HRCRM-13791")
@Epic("Согласование 3.0")
@Feature("Согласование заявок")
@DisplayName("Список заявок")
public class RequestListTest extends BaseTest {

    private static final List<String> coordinationList = new ArrayList<>();
    private static UserModel user;
    private static UserModel recruiter;
    private static UserModel author1;
    private static UserModel author2;
    private CoordinationModel onApproval;
    private CoordinationModel revision;

    public static Stream<Arguments> filterStatus() {
        return Stream.of(
                Arguments.of("Черновик"),
                Arguments.of("На доработке"),
                Arguments.of("На согласовании"),
                Arguments.of("Согласовано"),
                Arguments.of("Отклонено"),
                Arguments.of("Отменено")
        );
    }

    @BeforeAll
    public static void createScenario() {
        scenarioManager.inactiveMainCoordinationScenario(CoordinationScenarioManager.EntityType.REQUEST);
        user = userManager.createUser(idRoleAutoRecruiter);
        recruiter = userManager.createUser(idRoleAutoRecruiter);
        author1 = userManager.createUser(idRoleAutoRecruiter);
        author2 = userManager.createUser(idRoleAutoRecruiter);
        scenarioManager.createScenario("Автотестовый", user.getId(), recruiter);

    }

    @AfterAll
    public static void deleteScenario() {
        scenarioManager.activeMainCoordinationScenario(CoordinationScenarioManager.EntityType.REQUEST);
        userManager.deleteUser(user);
        userManager.deleteUser(recruiter);
        userManager.deleteUser(author1);
        userManager.deleteUser(author2);
        for (String s : coordinationList) {
            sql.getSQLCoordination().deleteRequest(s);
        }
    }

    @BeforeEach
    public void preparedTD() {
        String onApprovalId = new CoordinationApiManager(user).createVacancyRequest(user, recruiter);
        new CoordinationApiManager(user).sendCoordination(onApprovalId);
        String revisionId = new CoordinationApiManager(user).createVacancyRequest(user, recruiter);
        new CoordinationApiManager(user).sendCoordination(revisionId);
        new CoordinationApiManager(recruiter).toRevision(revisionId);
        sql.getSQLCoordination().updateCoordinationTerm(COORDINATION, Date.valueOf(LocalDate.now()), onApprovalId);
        onApproval = sql.getSQLCoordination().getCoordination(onApprovalId);
        revision = sql.getSQLCoordination().getCoordination(revisionId);
    }
    @AfterEach
    public void cleanTD() {
        sql.getSQLCoordination().deleteRequest(onApproval.getId());
        sql.getSQLCoordination().deleteRequest(revision.getId());
    }

    @Test
    @AllureId("28545")
    @DisplayName("Отображение информации в списке заявок")
    public void displayingList() {
        //todo rework
        openPage(user, RequestsListPage.class)
                .checkVisiblePage()
                .checkSwitcher(false);
        page(RequestsListPage.class)
                .getRequestsTable()
                .checkTableAlert(REQUESTS_NOT_EXIST);
        page(RequestsListPage.class)
                .setSwitcher(true)
                .getRequestsTable()
                .checkHeadings()
                .checkTableAlert(REQUESTS_FILTERS);
    }

    @Test
    @AllureId("28475")
    @DisplayName("Пагинация списка заявок")
    public void paginationList() {
        while (sql.getSQLCoordination().getCountCoordination(REQUEST, true) < 50) {
            String coordId_1 = new CoordinationApiManager(author1).createVacancyRequest(author1, recruiter);
            new CoordinationApiManager(author1).sendCoordination(coordId_1);
            coordinationList.add(coordId_1);

            String coordId_2 = new CoordinationApiManager(author1).createVacancyRequest(author1, recruiter);
            new CoordinationApiManager(author1).sendCoordination(coordId_2);
            coordinationList.add(coordId_2);

            String coordId_3 = new CoordinationApiManager(author1).createVacancyRequest(author1, recruiter);
            new CoordinationApiManager(author1).sendCoordination(coordId_2);
            new CoordinationApiManager(recruiter).toRevision(coordId_2);
            coordinationList.add(coordId_3);
        }

        openPage(user, RequestsListPage.class)
                .getRequestsTable()
                .scrollDown();
        page(RequestsListPage.class)
                .getRequestsTable()
                .checkListValues(RequestsTable.RequestsTableColumns.TITLE,
                        sql.getSQLCoordination().getListBySorting(
                                REQUEST, SortingModalWindow.SortField.FINAL_DATE, SortingModalWindow.SortType.DESCENDING, 50)
                );
        refreshPage();
        page(RequestsListPage.class)
                .clickButtonSorting()
                .setSorting(SortingModalWindow.SortField.AUTHOR, SortingModalWindow.SortType.DESCENDING)
                .clickButton("Применить", RequestsListPage.class)
                .getRequestsTable()
                .scrollDown();
        page(RequestsListPage.class)
                .getRequestsTable()
                .checkListValues(RequestsTable.RequestsTableColumns.AUTHOR, sql.getSQLCoordination().getAuthorSortingList(
                        REQUEST, SortingModalWindow.SortType.DESCENDING, 50)
                );
        refreshPage();
        page(RequestsListPage.class)
                .clickButtonFilter()
                .setValue(FilterModalWindow.CoordinationFilter.STATUS, "На согласовании")
                .clickButton("Применить", RequestsListPage.class)
                .getRequestsTable()
                .checkListValues(RequestsTable.RequestsTableColumns.AUTHOR,
                        sql.getSQLCoordination().getAuthorFilterSortingList(
                                REQUEST, SortingModalWindow.SortType.DESCENDING, 25)
                );
    }

    @Test
    @AllureId("28550")
    @Story("Сортировка списка заявок")
    @DisplayName("Сортировка")
    public void sorting() {
        openPage(user, RequestsListPage.class)
                .clickButtonSorting()
                .checkListValues(SortingModalWindow.FieldSortName.SORTING,
                        List.of("Наименование",
                                "Автор",
                                "Статус согласования",
                                "Финальная дата согласования",
                                "Номер заявки"))
                .checkCurrentValues(SortingModalWindow.SortField.FINAL_DATE, SortingModalWindow.SortType.DESCENDING)
                .setSorting(SortingModalWindow.SortField.TITLE, SortingModalWindow.SortType.ASCENDING)
                .clickButton("Применить");
        page(RequestsListPage.class)
                .checkActiveSortingIcon(true)
                .getRequestsTable()
                .checkListValues(RequestsTable.RequestsTableColumns.TITLE, sql.getSQLCoordination().getCoordinationNameList(REQUEST)); //todo исправить запрос к БД
        refreshPage();
        page(RequestsListPage.class)
                .checkActiveSortingIcon(true)
                .getRequestsTable()
                .checkListValues(RequestsTable.RequestsTableColumns.TITLE, sql.getSQLCoordination().getCoordinationNameList(REQUEST));
        page(RequestsListPage.class)
                .clickButtonSorting()
                .clickButton("Сбросить")
                .checkCurrentValues(SortingModalWindow.SortField.FINAL_DATE, SortingModalWindow.SortType.DESCENDING)
                .clickButton("Применить");
        page(RequestsListPage.class)
                .checkActiveSortingIcon(false);
    }

    @Test
    @AllureId("28551")
    @Story("Фильтрация списка заявок")
    @DisplayName("ТК1. Проверка отображения информации фильтра")
    public void checkFilterDisplaying() {
        openPage(user, RequestsListPage.class)
                .clickButtonFilter()
                .checkFieldsClickable(List.of(
                        "Шаблон",
                        "Наименование",
                        "Статус согласования",
                        "Автор",
                        "Дата запуска согласования",
                        "Финальная дата согласования",
                        "Номер заявки"
                ), true)
                .checkSwitch(REQUIRED_ACTION, false)
                .checkButtonClickable("Сохранить как шаблон", false)
                .checkButtonClickable("Сбросить", false)
                .checkButtonClickable("Применить", true);
    }

    @Test
    @AllureId("28553")
    @Story("Фильтрация списка заявок")
    @DisplayName("ТК2. Шаблон фильтра")
    public void filterTemplate() {
        openPage(user, RequestsListPage.class)
                .clickButtonFilter()
                .checkFieldsClickable(List.of(
                        "Шаблон",
                        "Наименование",
                        "Статус согласования",
                        "Автор",
                        "Дата запуска согласования",
                        "Финальная дата согласования",
                        "Номер заявки"
                ), true)
                .setValue(STATUS, "Черновик")
                .clickButton("Сохранить как шаблон")
                .inputText("Название шаблона", "Шаблон АТ")
                .clickButton("Сохранить");
        refreshPage();
        page(RequestsListPage.class)
                .clickButtonFilter()
                .setValue(TEMPLATE, "Шаблон АТ")
                .checkFieldEmpty(TEMPLATE, true)
                .checkFieldEmpty(STATUS, true)
                .checkFieldEmpty(TITLE, false)
                .checkFieldEmpty(AUTHOR, false)
                .checkFieldEmpty(LAUNCH_DATE, false)
                .checkFieldEmpty(FINAL_DATE, false)
                .checkFieldEmpty(REQUEST_NUMBER, false);
    }

    @ParameterizedTest(name = "\"{0}\"")
    @MethodSource("filterStatus")
    @AllureId("28592")
    @Story("Фильтрация списка заявок")
    @DisplayName("ТК3. Фильтрация по полю \"Статус согласования\" - ")
    public void filteringByStatus(String value) {
        parameter("Статус ", value);
        openPage(user, RequestsListPage.class)
                .clickButtonFilter()
                .checkListDropDownValues(STATUS, List.of(
                        "Черновик",
                        "На доработке",
                        "На согласовании",
                        "Согласовано",
                        "Отклонено",
                        "Отменено"
                ))
                .setValue(FilterModalWindow.CoordinationFilter.STATUS, value)
                .clickButton("Применить", RequestsListPage.class)
                .getRequestsTable()
                .checkListValues(RequestsTable.RequestsTableColumns.STATUS, value);
    }

    @Test
    @AllureId("28647")
    @Story("Фильтрация списка заявок")
    @DisplayName("ТК4. Фильтрация по нескольким полям")
    public void filteringByMultipleFields() {
        CoordinationModel model = onApproval;
        sql.getSQLCoordination().updateCoordinationTerm(COORDINATION, Date.valueOf(LocalDate.now().plusDays(1)), onApproval.getId());
        UserModel author = sql.getSQLUsers().getUserById(model.getCreated_by());
        String title = model.getName();
        Date date = model.getCoordination_term();
        Integer number = model.getCoordination_requests_number();

        openPage(user, RequestsListPage.class)
                .clickButtonFilter()
                .setValue(AUTHOR, author.getLast_name() + " " + author.getFirst_name())
                .setValue(TITLE, title)
                .clickButton("Применить", RequestsListPage.class)
                .getRequestsTable()
                .checkListValues(RequestsTable.RequestsTableColumns.TITLE,
                        sql.getSQLCoordination().getListBySorting(REQUEST, author, title, date)); //todo исправить запрос к БД
        page(RequestsListPage.class)
                .clickButtonFilter()
                .setValue(REQUEST_NUMBER, number.toString())
                .clickButton("Применить", RequestsListPage.class)
                .getRequestsTable()
                .checkListValues(RequestsTable.RequestsTableColumns.TITLE,
                        sql.getSQLCoordination().getListBySorting(REQUEST, author, title, date, number));
    }

    @Test
    @AllureId("28639")
    @Story("Фильтрация списка заявок")
    @DisplayName("ТК5. Свитчер \"Показать требующие действия\"")
    public void checkSwitcher() {
        String userName = user.getLast_name() + " " + user.getFirst_name();
        openPage(user, RequestsListPage.class)
                .setSwitcher(true)
                .checkFilterActivityIcon(true)
                .getRequestsTable()
                .checkListValues(RequestsTable.RequestsTableColumns.TITLE, List.of(onApproval.getName(), revision.getName()))
                .checkListValues(RequestsTable.RequestsTableColumns.AUTHOR, List.of(userName, userName));
        page(RequestsListPage.class)
                .setSwitcher(false)
                .clickButtonFilter()
                .setSwitch(REQUIRED_ACTION, true)
                .clickButton("Применить", RequestsListPage.class)
                .checkSwitcher(true);
        page(RequestsListPage.class)
                .getRequestsTable()
                .checkListValues(RequestsTable.RequestsTableColumns.TITLE, List.of(onApproval.getName(), revision.getName()))
                .checkListValues(RequestsTable.RequestsTableColumns.AUTHOR, List.of(userName, userName));
    }
}
