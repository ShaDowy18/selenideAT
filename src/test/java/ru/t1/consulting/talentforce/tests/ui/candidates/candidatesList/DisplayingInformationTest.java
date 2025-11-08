package ru.t1.consulting.talentforce.tests.ui.candidates.candidatesList;

import io.qameta.allure.*;
import org.junit.jupiter.api.*;
import ru.t1.consulting.talentforce.api.schema.role.request.EditRoleRequestModel;
import ru.t1.consulting.talentforce.api.schema.rolesPermissions.CommonRolePermission;
import ru.t1.consulting.talentforce.api.service.administration.Recovery;
import ru.t1.consulting.talentforce.api.service.administration.Role;
import ru.t1.consulting.talentforce.db.model.CandidateModel;
import ru.t1.consulting.talentforce.db.model.UserModel;
import ru.t1.consulting.talentforce.db.model.VacancyModel;
import ru.t1.consulting.talentforce.pages.candidates.CandidatePage;
import ru.t1.consulting.talentforce.pages.elements.modalwindows.ColumnSettingModalWindow;
import ru.t1.consulting.talentforce.tests.BaseTest;
import ru.t1.consulting.talentforce.utils.annotation.Priority;
import ru.t1.consulting.talentforce.utils.annotation.PriorityLevel;
import ru.t1.consulting.talentforce.utils.annotation.Ui;

import java.util.List;

import static com.codeborne.selenide.Selenide.page;
import static io.qameta.allure.Allure.step;
import static java.lang.Math.min;
import static ru.t1.consulting.talentforce.pages.elements.table.CandidateTable.CandidateTableColumns.*;
import static ru.t1.consulting.talentforce.pages.elements.table.Table.TableAlert.CANDIDATE_NOT_EXIST;
import static ru.t1.consulting.talentforce.steps.LoginSteps.openPage;
import static ru.t1.consulting.talentforce.testdata.entitiesManager.CandidateManager.MeansOfCommunication.PHONE_NUMBER;
import static ru.t1.consulting.talentforce.utils.extentions.UiTestExtension.idRoleAutoRecruiter;

@Ui
@TmsLinks({@TmsLink("HRCRM-1929"), @TmsLink("HRCRM-10111")})
@Owner("slavrentev")
@Priority(PriorityLevel.HIGH)
@Epic("Кандидаты")
@Feature("Список кандидатов")
@DisplayName("Отображение информации")
public class DisplayingInformationTest extends BaseTest {

    private static String roleId;
    private static UserModel admin;
    private final List<String> allColumns = List.of("Полное имя", "Телефон", "Почта", "Добавил", "Опыт работы (лет)",
            "Последнее место работы", "Последняя должность", "Тип добавления", "Возраст", "Локация", "Теги", "Резюме, Источник (Связано с ID Модуля )",
            "Желаемая должность", "Желаемая зарплата", "Гражданство", "Пол", "Этап", "Дата изменения", "Дата создания");
    private final List<String> allColumnsWithoutPhone = List.of("Полное имя", "Почта", "Добавил", "Опыт работы (лет)",
            "Последнее место работы", "Последняя должность", "Тип добавления", "Возраст", "Локация", "Теги", "Резюме, Источник (Связано с ID Модуля )",
            "Желаемая должность", "Желаемая зарплата", "Гражданство", "Пол", "Этап", "Дата изменения", "Дата создания");
    private final List<String> defaultColumns = List.of("Полное имя", "Телефон", "Почта",
            "Добавил", "Опыт работы (лет)", "Последнее место работы", "Последняя должность", "Тип добавления");
    private CandidateModel candidate;
    private VacancyModel vacancy;
    private UserModel user;
    private String phoneNumber;
    private String email;
    private int maxRowCount;
    private UserModel createdBy;

    @BeforeAll
    public static void createRole() {
        admin = userManager.createAdmin();
        roleId = userManager.createRole("view candidate list");
    }

    @AfterAll
    public static void deleteRole() {
        userManager.deleteRole(roleId);
        userManager.deleteUser(admin);
    }

    @BeforeEach
    @Step("Подготовка тестовых данных")
    public void setUp() {
        user = userManager.createUser(idRoleAutoRecruiter);
        candidate = candidateManager.createCandidate();
        vacancy = vacancyManager.createVacancy();
        candidateManager.addCandidateToVacancy(candidate, vacancy);

        createdBy = sql.getSQLUsers().getUserById(candidate.getCreated_by());
        email = sql.getSQLCandidates().getCandidateMainEmail(candidate.getId());
        phoneNumber = sql.getSQLCandidates().getValueCommunication(candidate.getId(), PHONE_NUMBER);
        phoneNumber = "+" + phoneNumber.charAt(0) + " (" + phoneNumber.substring(1, 4) + ") " +
                phoneNumber.substring(4, 7) + "-" + phoneNumber.substring(7, 9) + "-" + phoneNumber.substring(9, 11);
        maxRowCount = 25;//todo значение взять из конфига(через апи)
        new Recovery(admin).clearRedisCache();
    }

    @AfterEach
    @Step("Удаление тестовых данных")
    public void cleanUp() {
        candidateManager.deleteCandidate(candidate);
        userManager.deleteUser(user);
        vacancyManager.deleteVacancy(vacancy);
    }

    @Test
    @AllureId("666")
    @Tag("Smoke")
    @DisplayName("ТК1. Отображение элементов")
    public void checkElementsVisible() {
        openPage(user, CandidatePage.class)
                .checkButtonAddCandidate(true)
                .checkButtonMassAction(true)
                .checkButtonSort(true)
                .checkButtonFilter(true)
                .checkDuplicatesButton(true)
                .checkHeader()
                .checkFieldSearchByFIO()
                .getCandidateTable()
                .checkButtonColumnsSettings()
                .checkHeadings(defaultColumns)
                .checkCandidateCount(min(maxRowCount, sql.getSQLCandidates().getCountCandidates()));
    }

    @Test
    @AllureId("1489")
    @Tag("Smoke")
    @DisplayName("ТК2. Отображение информации кандидата")
    public void checkCandidateInfo() {
        openPage(user, CandidatePage.class)
                .searchCandidateByFio(candidate.getName())
                .getCandidateTable()
                .checkListValues(FULL_NAME, List.of(candidate.getName()))
                .checkFieldValue(FULL_NAME, candidate, candidate.getName())
                .checkFieldValue(PHONE, candidate, phoneNumber)
                .checkFieldValue(EMAIL, candidate, email)
                .checkFieldValue(ADDED, candidate, createdBy.getLast_name() + " " + createdBy.getFirst_name())
                .checkFieldValue(EXPERIENCE, candidate, candidate.getExperience())
                .checkFieldValue(LAST_WORK, candidate, candidate.getLast_work())
                .checkFieldValue(LAST_POST, candidate, candidate.getLast_post());
    }

    @Test
    @AllureId("1363")
    @DisplayName("ТК3. Отображение информации при отсутствии кандидатов")
    public void thereAreNoCandidates() {
        step("Подготовка ТД", () -> {
            new Role(admin).editRole(roleId);
            userManager.setRole(user, roleId);
            EditRoleRequestModel recruiter = EditRoleRequestModel.builder()
                    .record(roleId)
                    .returnRecord(roleId)
                    .hrpacCandidatesList(CommonRolePermission.CREATOR.getValue())
                    .build();
            new Role(admin).editRole(roleId, recruiter);
        });
        openPage(user, CandidatePage.class)
                .getCandidateTable()
                .checkTableAlert(CANDIDATE_NOT_EXIST);
    }

    @Test
    @AllureId("1398")
    @DisplayName("ТК4. Настройка отображения столбцов")
    public void settingColumns() {
            openPage(user, CandidatePage.class)
                    .getCandidateTable()
                    .checkHeadings(defaultColumns)
                    .clickSettingColumnsButton()
                    .checkColumns(allColumns)
                    .checkColumn(FULL_NAME, false, true)
                    .checkColumn(PHONE, true, true)
                    .checkColumn(EMAIL, true, true)
                    .checkColumn(ADDED, true, true)
                    .checkColumn(EXPERIENCE, true, true)
                    .checkColumn(LAST_WORK, true, true)
                    .checkColumn(LAST_POST, true, true)
                    .checkColumn(AGE, true, false)
                    .checkColumn(LOCATION, true, false)
                    .checkColumn(TAGS, true, false)
                    .checkColumn(RESUME_SOURCE, true, false)
                    .checkColumn(SPECIALITY, true, false)
                    .checkColumn(SALARY, true, false)
                    .checkColumn(NATIONALITY, true, false)
                    .checkColumn(GENDER, true, false)
                    .checkColumn(DATE_MODIFIED, true, false)
                    .checkColumn(DATE_CREATED, true, false)
                    .checkButtonClickable("Сбросить", false)
                    .checkButtonClickable("Применить", true);
            page(ColumnSettingModalWindow.class)
                    .setColumnVisible(PHONE, false)
                    .setColumnVisible(AGE, true)
                    .setColumnVisible(LOCATION, true)
                    .setColumnVisible(TAGS, true)
                    .setColumnVisible(RESUME_SOURCE, true)
                    .setColumnVisible(SPECIALITY, true)
                    .setColumnVisible(SALARY, true)
                    .setColumnVisible(NATIONALITY, true)
                    .setColumnVisible(GENDER, true)
                    .setColumnVisible(DATE_MODIFIED, true)
                    .setColumnVisible(DATE_CREATED, true)
                    .setColumnVisible(STAGE, true)
                    .checkButtonClickable("Сбросить", true)
                    .clickButton("Применить");
            page(CandidatePage.class)
                    .getCandidateTable()
                    .checkHeadings(allColumnsWithoutPhone)
                    .clickSettingColumnsButton()
                    .checkColumn(PHONE, true, false)
                    .checkColumn(AGE, true, true);
            page(ColumnSettingModalWindow.class)
                    .setColumnVisible(PHONE, true)
                    .setColumnVisible(LOCATION, false)
                    .setColumnVisible(NATIONALITY, false)
                    .clickButton("Сбросить")
                    .clickButton("Применить");
            page(CandidatePage.class).getCandidateTable()
                    .checkHeadings(allColumnsWithoutPhone);
    }
}
