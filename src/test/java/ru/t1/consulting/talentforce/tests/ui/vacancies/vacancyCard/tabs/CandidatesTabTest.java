package ru.t1.consulting.talentforce.tests.ui.vacancies.vacancyCard.tabs;

import io.qameta.allure.*;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import ru.t1.consulting.talentforce.db.model.CandidateModel;
import ru.t1.consulting.talentforce.db.model.UserModel;
import ru.t1.consulting.talentforce.db.model.VacancyModel;
import ru.t1.consulting.talentforce.pages.candidates.CandidateViewPage;
import ru.t1.consulting.talentforce.pages.elements.modalwindows.ColumnSettingModalWindow;
import ru.t1.consulting.talentforce.pages.elements.modalwindows.FilterModalWindow;
import ru.t1.consulting.talentforce.pages.elements.modalwindows.candidates.EventEditModalWindow;
import ru.t1.consulting.talentforce.pages.elements.modalwindows.candidates.NewEmailSendModalWindow;
import ru.t1.consulting.talentforce.pages.elements.table.EventTable;
import ru.t1.consulting.talentforce.pages.elements.tabs.candidates.EventsTab;
import ru.t1.consulting.talentforce.pages.elements.tabs.vacancy.CandidatesListTab;
import ru.t1.consulting.talentforce.pages.vacancies.VacancyViewPage;
import ru.t1.consulting.talentforce.tests.BaseTest;
import ru.t1.consulting.talentforce.utils.annotation.Priority;
import ru.t1.consulting.talentforce.utils.annotation.PriorityLevel;
import ru.t1.consulting.talentforce.utils.annotation.Ui;
import ru.t1.consulting.talentforce.utils.extentions.UiTestExtension;

import java.time.LocalDateTime;
import java.util.LinkedList;
import java.util.List;

import static com.codeborne.selenide.Selenide.page;
import static io.qameta.allure.Allure.step;
import static ru.t1.consulting.talentforce.pages.elements.modalwindows.SortingModalWindow.SortField.DATE_CREATED;
import static ru.t1.consulting.talentforce.pages.elements.modalwindows.SortingModalWindow.SortField.LAST_NAME;
import static ru.t1.consulting.talentforce.pages.elements.modalwindows.SortingModalWindow.SortType.ASCENDING;
import static ru.t1.consulting.talentforce.pages.elements.modalwindows.SortingModalWindow.SortType.DESCENDING;
import static ru.t1.consulting.talentforce.pages.elements.modalwindows.candidates.EventEditModalWindow.EventSwitchers.SENT_EMAIL;
import static ru.t1.consulting.talentforce.pages.elements.modalwindows.candidates.EventEditModalWindow.NewEventField.MEETING_THEME;
import static ru.t1.consulting.talentforce.pages.elements.modalwindows.candidates.EventEditModalWindow.NewEventField.TIME_FROM;
import static ru.t1.consulting.talentforce.pages.elements.table.CandidateTable.CandidateTableColumns.FULL_NAME;
import static ru.t1.consulting.talentforce.pages.elements.table.Table.TableAlert.CANDIDATE_FILTERS;
import static ru.t1.consulting.talentforce.steps.LoginSteps.openPage;

@Ui
@Priority(PriorityLevel.MEDIUM)
@Epic("Вакансии")
@Feature("Карточка вакансии")
@DisplayName("Вкладки")
@Story("Вкладка \"Кандидаты\"")
public class CandidatesTabTest extends BaseTest {

    private final CandidateViewPage candidateViewPage = new CandidateViewPage();
    private final List<String> defaultColumns = new LinkedList<>(List.of("Полное имя", "Этап", "Телефон", "Почта",
            "Добавил", "Опыт работы (лет)", "Последнее место работы", "Последняя должность", "Тип добавления"));
    private final List<String> allColumns = List.of("Полное имя", "Уровень вакансии", "Телефон", "Почта", "Добавил", "Опыт работы (лет)",
            "Последнее место работы", "Последняя должность", "Тип добавления", "Возраст", "Локация", "Теги",
            "Источник резюме", "Желаемая должность", "Желаемая зарплата", "Гражданство", "Пол", "Дата изменения", "Дата создания");
    private UserModel user;
    private CandidateModel candidate1;
    private CandidateModel candidate2;
    private CandidateModel candidate3;
    private VacancyModel vacancy;
    private CandidatesListTab candidatesListTab;
    private List<String> listCandidatesByFilterAndSortOnVacancy;

    @BeforeEach
    @Step("Подготовка тестовых данных")
    public void setUp() {
        user = userManager.createUser(UiTestExtension.idRoleAutoRecruiter);
        userManager.configureOutboundEmail(user);
        vacancy = vacancyManager.createVacancy(user);
        candidate1 = candidateManager.createCandidate(user);
        candidate2 = candidateManager.createCandidate(user);
        candidate3 = candidateManager.createCandidate(user);
        sql.getSQLCandidates().setCandidateFIO(candidate3);
        candidateManager.addCandidateToVacancy(candidate1, vacancy, user);
        candidateManager.addCandidateToVacancy(candidate2, vacancy, user);
        listCandidatesByFilterAndSortOnVacancy = sql.getSQLCandidates()
                .getListCandidatesByFilterAndSortOnVacancy(FilterModalWindow.CandidateFiller.FULL_NAME, "Автотест", LAST_NAME, ASCENDING, vacancy);
        candidatesListTab = openPage(user, VacancyViewPage.class, vacancy.getId())
                .goToTab(CandidatesListTab.class);
    }

    @AfterEach
    @Step("Удаление тестовых данных")
    public void cleanUp() {
        userManager.deleteUser(user);
        candidateManager.deleteCandidate(candidate1);
        candidateManager.deleteCandidate(candidate2);
        candidateManager.deleteCandidate(candidate3);
        vacancyManager.deleteVacancy(vacancy);
    }

    @Test
    @AllureId("1393")
    @DisplayName("ТК1. Настройка столбцов во вкладке \"Кандидаты\"")
    public void settingColumnsInCandidateTab() {
        candidatesListTab
                .getCandidateTable()
                .checkHeadings(defaultColumns)
                .clickSettingColumnsButton()
                .checkColumn("Полное имя", false, true)
                .checkColumn("Телефон", true, true)
                .checkColumn("Почта", true, true)
                .checkColumn("Добавил", true, true)
                .checkColumn("Возраст", true, false)
                .checkColumn("Локация", true, false)
                .checkColumn("Теги", true, false)
                .checkColumn("Гражданство", true, false)
                .checkColumn("Пол", true, false)
                .checkColumn("Дата создания", true, false)
                .checkButtonClickable("Сбросить", false)
                .checkButtonClickable("Применить", true);

        page(ColumnSettingModalWindow.class)
                .setColumnVisible("Телефон", false)
                .setColumnVisible("Возраст", true)
                .clickButton("Применить");
        defaultColumns.remove("Телефон");
        defaultColumns.add("Возраст");
        candidatesListTab
                .getCandidateTable()
                .checkHeadings(defaultColumns)
                .clickSettingColumnsButton()
                .checkColumn("Телефон", true, false)
                .checkColumn("Возраст", true, true);

        page(ColumnSettingModalWindow.class)
                .checkButtonClickable("Сбросить", false)
                .clickButton("Применить");

    }

    @Test
    @AllureId("1394")
    @DisplayName("ТК2. Поиск кандидата через строку ввода \"ФИО\"")
    public void searchCandidateBySearchField() {
        candidatesListTab.searchByFIO(candidate1.getName())
                .checkActiveFilterIcon(true)
                .checkCandidates(List.of(candidate1.getName()))
                .searchByFIO("Несуществующее ФИО")
                .checkActiveFilterIcon(true)
                .getCandidateTable()
                .checkTableAlert(CANDIDATE_FILTERS);
    }

    @Test
    @AllureId("1395")
    @DisplayName("ТК3. Проверка фильтрации и сортировки кандидатов")
    public void checkFilterAndSortingInCandidateTab() {
        candidatesListTab.checkActiveFilterIcon(true)
                .clickButtonFilter()
                .setValue(FilterModalWindow.CandidateFiller.FULL_NAME, "Автотест")
                .checkButtonClickable("Сбросить", true)
                .clickButton("Применить");
        candidatesListTab.checkActiveFilterIcon(true)
                .checkCandidates(List.of(candidate2.getName(), candidate1.getName()))
                .checkActiveSortingIcon(false)
                .clickButtonSorting()
                .checkCurrentValues(DATE_CREATED, DESCENDING)
                .setSorting(LAST_NAME, ASCENDING)
                .checkButtonClickable("Сбросить", true)
                .clickButton("Применить");
        candidatesListTab.checkActiveSortingIcon(true)
                .checkActiveFilterIcon(true)
                .checkCandidates(listCandidatesByFilterAndSortOnVacancy);
    }

    @Test
    @AllureId("25495")
    @DisplayName("ТК4. Корректное отображение списка кандидатов после назначения встречи в кандидате")
    public void setEventCrashCandidatesList() {
        candidatesListTab.checkCandidates(List.of(candidate2.getName(), candidate1.getName()))
                .getCandidateTable()
                .checkCandidateCount(listCandidatesByFilterAndSortOnVacancy.size())
                .clickRow(candidate1.getName());
        candidateViewPage.checkExactCandidateFio(candidate1.getName())
                .checkButtonActivity("Прикрепить к вакансии", true)
                .clickCreateMeeting()
                .checkButtons(true)
                .fillField(MEETING_THEME, "Автотест")
                .selectDate(3)
                .fillField(TIME_FROM, "12:00")
                .clickSaveMeeting(true);
        candidatesListTab.getCandidateTable().clickRow(candidate1.getName());
        candidateViewPage.goToTab(CandidateViewPage.Tabs.EVENTS, EventsTab.class)
                .checkPresenceEvents(true)
                .getEventTable()
                .checkCountEvents(1)
                .checkEventDateField("Автотест", LocalDateTime.now().plusDays(3))
                .checkEventField(EventTable.Headers.TIME, "Автотест", "12:00");
        page(VacancyViewPage.class).goToTab(CandidatesListTab.class);
        candidatesListTab.checkCandidates(List.of(candidate2.getName(), candidate1.getName()));
        candidatesListTab.getCandidateTable().checkCandidateCount(listCandidatesByFilterAndSortOnVacancy.size());
    }

    @Test
    @AllureId("1341")
    @DisplayName("ТК. Отображение информации в сабпанели \"Кандидаты\"")
    public void candidatesDisplaying() {
        candidatesListTab.checkSearchByFIO()
                .checkCandidateFilterBtn()
                .checkCandidateSortingBtn()
                .checkMassActionsBtn()
                .getCandidateTable()
                .checkButtonColumnsSettings()
                .checkListValues(FULL_NAME, List.of(candidate2.getName(), candidate1.getName()));
        page(VacancyViewPage.class)
//                .checkBreadCrumbs("Вакансии", vacancy.getName())
                .goToTab(CandidatesListTab.class)
                .checkCandidates(List.of(candidate2.getName(), candidate1.getName()))
                .getCandidateTable().checkHeadings(defaultColumns)
                .clickRow(candidate2.getName());
        candidateViewPage.checkExactCandidateFio(candidate2.getName())
                .checkButtonActivity("Прикрепить к вакансии", true)
                .checkButtonActivity("Почта", true);
    }

    @Test
    @AllureId("29119")
    @DisplayName("ТК5. Проверка отображения поля \"Шаблон письма\" в попапе создания встречи")
    public void checkDisplayFieldTemplateEmailInEventPopup() {
        step("Перейти к кандидату", () -> {
            candidatesListTab.getCandidateTable()
                    .clickRow(candidate1.getName());
        });
        step("Проверить отображение поля \"Шаблон письма\"", () -> {
            candidateViewPage
                    .clickCreateMeeting()
                    .checkSwitcher(SENT_EMAIL)
                    .setSwitch(SENT_EMAIL, true)
                    .checkField(EventEditModalWindow.NewEventField.EMAIL_TEMPLATE, true)
                    .checkPlaceholder(EventEditModalWindow.NewEventField.EMAIL_TEMPLATE,null);
        });
    }

    @Test
    @AllureId("29122")
    @DisplayName("ТК6. Проверка отображения поля \"Шаблон письма\" в попапе отправки письма")
    public void checkDisplayFieldTemplateEmailInMailPopup() {
        step("Перейти к кандидату", () -> {
            candidatesListTab.getCandidateTable()
                    .clickRow(candidate1.getName());
        });
        step("Проверить отображение поля \"Шаблон письма\"", () -> {
            candidateViewPage
                    .clickSendEmail()
                    .checkPlaceholder(NewEmailSendModalWindow.NewEmailSendField.EMAIL_TEMPLATE, null);
        });
    }
}
