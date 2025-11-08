package ru.t1.consulting.talentforce.tests.ui.vacancies.vacancyList;

import io.qameta.allure.*;
import org.junit.jupiter.api.*;
import ru.t1.consulting.talentforce.api.schema.role.request.EditRoleRequestModel;
import ru.t1.consulting.talentforce.api.schema.rolesPermissions.CommonRolePermission;
import ru.t1.consulting.talentforce.api.service.administration.Recovery;
import ru.t1.consulting.talentforce.api.service.administration.Role;
import ru.t1.consulting.talentforce.db.model.UserModel;
import ru.t1.consulting.talentforce.db.model.VacancyModel;
import ru.t1.consulting.talentforce.pages.HomePage;
import ru.t1.consulting.talentforce.pages.elements.modalwindows.ColumnSettingModalWindow;
import ru.t1.consulting.talentforce.pages.vacancies.VacancyPage;
import ru.t1.consulting.talentforce.tests.BaseTest;
import ru.t1.consulting.talentforce.utils.annotation.Priority;
import ru.t1.consulting.talentforce.utils.annotation.PriorityLevel;
import ru.t1.consulting.talentforce.utils.annotation.Ui;
import ru.t1.consulting.talentforce.utils.extentions.UiTestExtension;

import java.util.List;

import static com.codeborne.selenide.Selenide.page;
import static io.qameta.allure.Allure.step;
import static ru.t1.consulting.talentforce.pages.elements.table.Table.TableAlert.VACANCY_NOT_EXIST;
import static ru.t1.consulting.talentforce.pages.elements.table.VacancyTable.VacancyTableColumns.*;
import static ru.t1.consulting.talentforce.steps.LoginSteps.openPage;

@Ui
@Owner("slavrentev")
@TmsLinks({@TmsLink("HRCRM-2137"), @TmsLink("HRCRM-10121")})
@Priority(PriorityLevel.HIGH)
@Issue("HRCRM-6333") //Нарушен порядок отображения ФИ пользователей в разных модулях системы
@Epic("Вакансии")
@Feature("Список вакансий")
@DisplayName("Отображение информации")
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
public class DisplayingInformationTest extends BaseTest {

    private final List<String> defaultColumns = List.of("Наименование", "Локация", "Номер вакансии",
            "Пользовательское наименование", "Статус", "Ключевые навыки");
    private final List<String> allColumns = List.of("Уровень вакансии", "Наименование", "Бизнес Юнит", "Триггер дата",
            "Дата изменения", "Грейд", "Локация", "Номер вакансии", "Направление/блок", "Пользовательское наименование",
            "Статус", "Ключевые навыки", "Уровень сложности вакансии", "Желательные навыки", "Директор БЮ/Зам. директора БЮ",
            "Проект", "Отдел", "Директор проекта/Руководитель проекта", "Линейный руководитель", "Рекрутер",
            "Дополнительные рекрутеры", "Наблюдатели", "Дополнительные менеджеры", "Дата смены статуса вакансии",
            "Опыт работы от", "Опыт работы до", "Оклад, от", "Оклад, до", "Публикации");
    private final List<String> allColumnsWithoutStatus = List.of("Наименование", "Бизнес Юнит", "Триггер дата",
            "Дата изменения", "Грейд", "Локация", "Номер вакансии", "Направление/блок", "Пользовательское наименование",
            "Ключевые навыки", "Уровень сложности вакансии", "Желательные навыки", "Директор БЮ/Зам. директора БЮ",
            "Проект", "Отдел", "Директор проекта/Руководитель проекта", "Линейный руководитель", "Рекрутер",
            "Дополнительные рекрутеры", "Наблюдатели", "Дополнительные менеджеры", "Дата смены статуса вакансии",
            "Опыт работы от", "Опыт работы до", "Оклад, от", "Оклад, до", "Публикации");
    private UserModel admin;
    private String roleId;
    private List<String> keySkills;
    private String reasonForOpening;
    private String location;
    private String status;
    private int countVacancies;
    private VacancyModel vacancy;
    private UserModel user;

    @BeforeAll
    @Step("Получение данных")
    void beforeAll() {
        admin = userManager.createAdmin();
        roleId = userManager.createRole("view vacancy list");
        vacancy = vacancyManager.createVacancy();
        status = sql.getSQLVacancies().getNameStatusVacancy(vacancy.getId());
        reasonForOpening = sql.getSQLVacancies().getReasonForOpening(vacancy.getId());
        keySkills = sql.getSQLVacancies().getListKeySkillOnVacancy(vacancy.getId());
        location = sql.getSQLVacancies().getLocationVacancy(vacancy.getId());
        countVacancies = sql.getSQLVacancies().getCountActiveVacancy();
        new Recovery(admin).clearRedisCache();
    }

    @BeforeEach
    @Step("Подготовка тестовых данных")
    void setUp() {
        user = userManager.createUser(UiTestExtension.idRoleAutoRecruiter);
    }

    @AfterEach
    @Step("Удаление тестовых данных")
    public void cleanUp() {
        userManager.deleteUser(user);
    }

    @AfterAll
    @Step("Удаление тестовых данных")
    public void afterAll() {
        userManager.deleteRole(roleId);
        userManager.deleteUser(admin);
        vacancyManager.deleteVacancy(vacancy);
    }

    @Test
    @AllureId("638")
    @Tag("Smoke")
    @DisplayName("ТК1. Отображение элементов")
    public void checkElementsVisible() {
        openPage(user, VacancyPage.class).checkHeader()
                .checkFieldSearchByVacancyName()
                .checkButtonFilter(true)
                .checkButtonSorting(true)
                .checkButtonCreateVacancy(true)
                .checkRecordCountVacancies(countVacancies)
                .getVacancyTable()
                .checkButtonColumnsSettings()
                .checkHeadings(defaultColumns)
                .checkVacancyCount(25);
    }

    @Test
    @AllureId("929")
    @Tag("Smoke")
    @DisplayName("ТК2. Отображение информации вакансии")
    public void checkVacancyInfo() {
        openPage(user, VacancyPage.class)
                .searchVacancyByName(vacancy.getName())
                .getVacancyTable()
                .checkListValues(TITLE, List.of(vacancy.getName()))
                .checkFieldValue(CUSTOM_NAME, vacancy, vacancy.getHrpac_vacancy_user_name())
                .checkFieldValue(STATUS, vacancy, status)
                .checkFieldValue(KEY_SKILLS, vacancy, keySkills.get(0))
                .checkFieldValue(LOCATION, vacancy, location);
    }

    @Test
    @AllureId("1438")
    @DisplayName("ТК3. Отображение информации при отсутствии вакансий")
    public void thereAreNoVacancies() {
        step("Подготовка ТД", () -> {
            new Role(admin).editRole(roleId);
            userManager.setRole(user, roleId);
            EditRoleRequestModel recruiter = EditRoleRequestModel.builder()
                    .record(roleId)
                    .returnRecord(roleId)
                    .hrpacVacancyList(CommonRolePermission.CREATOR.getValue())
                    .build();
            new Role(admin).editRole(roleId, recruiter);
        });
        openPage(user, VacancyPage.class);
        refreshPage();
        page(VacancyPage.class).getVacancyTable()
                .checkTableAlert(VACANCY_NOT_EXIST);
    }

    @Test
    @AllureId("1356")
    @DisplayName("ТК4. Настройка отображения столбцов")
    public void settingColumns() {
        step("Проверка столбцов", () -> {
            openPage(user, VacancyPage.class)
                    .getVacancyTable()
                    .checkHeadings(defaultColumns)
                    .clickSettingColumnsButton()
                    .checkColumns(allColumns)
                    .checkColumn(TITLE, false, false)
                    .checkColumn(CUSTOM_NAME, true, true)
                    .checkColumn(STATUS, true, true)
//                    .checkColumn(REASON_FOR_OPENING, true, true)
                    .checkColumn(KEY_SKILLS, true, true)
                    .checkColumn(GRADE, true, true)
                    .checkColumn(LOCATION, true, true)
                    .checkColumn(DIFFICULTY_LEVEL, true, false)
//                    .checkColumn(DESIRABLE_SKILLS, true, false)
                    .checkColumn(BUSINESS_DIRECTOR, true, false)
                    .checkColumn(BUSINESS_UNIT, true, true)
                    .checkColumn(PROJECT, true, false)
                    .checkColumn(DEPARTMENT, true, false)
                    .checkColumn(DIRECTION, true, true)
                    .checkColumn(PROJECT_DIRECTOR, true, false)
                    .checkColumn(LINE_MANAGER, true, false)
                    .checkColumn(RECRUITER, true, false)
                    .checkColumn(ADDITIONAL_RECRUITERS, true, false)
                    .checkColumn(SPECTATORS, true, false)
                    .checkColumn(ADDITIONAL_MANAGERS, true, false)
                    .checkColumn(DATE_CHANGE_STATUS, true, false)
                    .checkColumn(EXPERIENCE_FROM, true, false)
                    .checkColumn(EXPERIENCE_TO, true, false)
                    .checkColumn(SALARY_FROM, true, false)
                    .checkColumn(SALARY_TO, true, false)
                    .checkColumn(PUBLICATION, true, false)
                    .checkButtonClickable("Сбросить", false)
                    .checkButtonClickable("Применить", true);
        });
        step("Проверка изменения столбцов", () -> {
            page(ColumnSettingModalWindow.class)
                    .setColumnVisible(STATUS, false)
                    .setColumnVisible(GRADE, true)
                    .setColumnVisible(DIFFICULTY_LEVEL, true)
                    .setColumnVisible(DESIRABLE_SKILLS, true)
                    .setColumnVisible(BUSINESS_DIRECTOR, true)
                    .setColumnVisible(BUSINESS_UNIT, true)
                    .setColumnVisible(PROJECT, true)
                    .setColumnVisible(DEPARTMENT, true)
                    .setColumnVisible(DIRECTION, true)
                    .setColumnVisible(PROJECT_DIRECTOR, true)
                    .setColumnVisible(LINE_MANAGER, true)
                    .setColumnVisible(RECRUITER, true)
                    .setColumnVisible(ADDITIONAL_RECRUITERS, true)
                    .setColumnVisible(SPECTATORS, true)
                    .setColumnVisible(ADDITIONAL_MANAGERS, true)
                    .setColumnVisible(DATE_CHANGE_STATUS, true)
                    .setColumnVisible(EXPERIENCE_FROM, true)
                    .setColumnVisible(EXPERIENCE_TO, true)
                    .setColumnVisible(SALARY_FROM, true)
                    .setColumnVisible(SALARY_TO, true)
                    .setColumnVisible(PUBLICATION, true)
                    .checkButtonClickable("Сбросить", true)
                    .clickButton("Применить");
            page(VacancyPage.class)
                    .getVacancyTable()
                    .checkHeadings(allColumnsWithoutStatus)
                    .clickSettingColumnsButton()
                    .checkColumn(STATUS, true, false)
                    .checkColumn(DEPARTMENT, true, true)
                    .checkColumn(SPECTATORS, true, true)
                    .checkColumn(LOCATION, true, true)
                    .checkButtonClickable("Сбросить", false)
                    .checkButtonClickable("Применить", true);
        });
        step("Проверка сброса настройки столбцов", () -> {
            page(ColumnSettingModalWindow.class)
                    .setColumnVisible(STATUS, true)
                    .setColumnVisible(DIFFICULTY_LEVEL, false)
                    .setColumnVisible(DESIRABLE_SKILLS, false)
                    .clickButton("Сбросить")
                    .clickButton("Применить");
            page(VacancyPage.class).getVacancyTable()
                    .checkHeadings(allColumnsWithoutStatus);
        });
    }

    @Test
    @AllureId("25217")
    @DisplayName("ТК5. Отображение панели title в списке вакансий")
    public void titleDisplayingOkAfterVisitAnotherPage() {
        openPage(user, HomePage.class)
                .openNavigationSidebar()
                .goToModule(VacancyPage.class)
                .checkHeader()
//                .checkRecordCountVacancies(countVacancies)
                .checkButtonCreateVacancy(true)
                .checkFieldSearchByVacancyName()
                .checkButtonFilter(true)
                .checkButtonSorting(true);
    }
}
