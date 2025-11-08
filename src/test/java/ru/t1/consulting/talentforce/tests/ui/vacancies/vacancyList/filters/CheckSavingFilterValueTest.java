package ru.t1.consulting.talentforce.tests.ui.vacancies.vacancyList.filters;

import io.qameta.allure.*;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import ru.t1.consulting.talentforce.db.model.UserModel;
import ru.t1.consulting.talentforce.db.model.VacancyModel;
import ru.t1.consulting.talentforce.pages.elements.table.VacancyTable;
import ru.t1.consulting.talentforce.pages.elements.tabs.MainNavigationSidebar;
import ru.t1.consulting.talentforce.pages.vacancies.VacancyPage;
import ru.t1.consulting.talentforce.tests.BaseTest;
import ru.t1.consulting.talentforce.utils.annotation.Priority;
import ru.t1.consulting.talentforce.utils.annotation.PriorityLevel;
import ru.t1.consulting.talentforce.utils.annotation.Ui;
import ru.t1.consulting.talentforce.utils.extentions.UiTestExtension;

import java.util.List;

import static com.codeborne.selenide.Selenide.page;
import static io.qameta.allure.Allure.step;
import static ru.t1.consulting.talentforce.pages.elements.modalwindows.FilterModalWindow.Switcher.MY_VACANCY;
import static ru.t1.consulting.talentforce.pages.elements.modalwindows.FilterModalWindow.VacancyFiller.CUSTOM_NAME;
import static ru.t1.consulting.talentforce.pages.elements.modalwindows.FilterModalWindow.VacancyFiller.NAME;
import static ru.t1.consulting.talentforce.steps.LoginSteps.openPage;

@Ui
@Owner("slavrentev")
@Priority(PriorityLevel.HIGH)
@Epic("Вакансии")
@Feature("Список вакансий")
@DisplayName("Фильтры")
@Story("Проверка сохранения значений")
public class CheckSavingFilterValueTest extends BaseTest {

    private VacancyModel vacancy;
    private VacancyPage vacancyPage;
    private UserModel user;
    private List<String> listVacanciesByFilter;

    @BeforeEach
    @Step("Подготовка тестовых данных")
    void setUp() {
        user = userManager.createUser(UiTestExtension.idRoleAutoRecruiter);
        vacancy = vacancyManager.createVacancy(user);
        listVacanciesByFilter = sql.getSQLVacancies()
                .getListVacanciesByTwoFilter(NAME, vacancy.getName(), CUSTOM_NAME, vacancy.getHrpac_vacancy_user_name(), user, false);
        vacancyPage = openPage(user, VacancyPage.class)
                .checkHeader();
    }

    @AfterEach
    @Step("Удаление тестовых данных")
    void cleanUp() {
        userManager.deleteUser(user);
        vacancyManager.deleteVacancy(vacancy);
    }

    @Test
    @AllureId("504")
    @DisplayName("TK1. Сохранение фильтра вакансий после перезахода в popup")
    public void checkSavingVacancyFilterState() {
        step("Ввод новых значений фильтра", () -> {
            vacancyPage
                    .checkActiveFilterIcon(false)
                    .clickButtonFilter()
                    .setSwitch(MY_VACANCY, true)
                    .setValue(NAME, vacancy.getName())
                    .setValue(CUSTOM_NAME, vacancy.getHrpac_vacancy_user_name())
                    .clickButton("Применить");
        });
        step("Проверка установленных значений", () -> {
            vacancyPage
                    .checkActiveFilterIcon(true)
                    .getVacancyTable()
                    .checkListValues(VacancyTable.VacancyTableColumns.TITLE, List.of(vacancy.getName()));
            vacancyPage.clickButtonFilter()
                    .checkSwitch(MY_VACANCY, true)
                    .checkCurrentFieldValue(NAME, vacancy.getName())
                    .checkCurrentFieldValue(CUSTOM_NAME, vacancy.getHrpac_vacancy_user_name())
                    .checkButtonClickable("Сбросить", true);
        });
    }

    @Test
    @AllureId("25124")
    @DisplayName("ТК2. Сохранение фильтра вакансий после обновления страницы")
    public void checkSavingFilterAfterUpdate() {
        step("Ввод новых значений фильтра", () -> {
            vacancyPage.checkActiveFilterIcon(false)
                    .clickButtonFilter()
                    .setValue(NAME, vacancy.getName())
                    .setValue(CUSTOM_NAME, vacancy.getHrpac_vacancy_user_name())
                    .setSwitch(MY_VACANCY, true)
                    .clickButton("Применить");
            vacancyPage.checkActiveFilterIcon(true)
                    .getVacancyTable()
                    .checkListValues(VacancyTable.VacancyTableColumns.TITLE, listVacanciesByFilter);
        });
        refreshPage();
        step("Проверить установленные значения", () -> {
            vacancyPage.getVacancyTable()
                    .checkListValues(VacancyTable.VacancyTableColumns.TITLE, listVacanciesByFilter);
            vacancyPage.checkActiveFilterIcon(true)
                    .clickButtonFilter()
                    .checkCurrentFieldValue(NAME, vacancy.getName())
                    .checkCurrentFieldValue(CUSTOM_NAME, vacancy.getHrpac_vacancy_user_name())
                    .checkSwitch(MY_VACANCY, true)
                    .checkButtonClickable("Сбросить", true);
        });
    }

    @Test
    @AllureId("25130")
    @DisplayName("ТК3. Сохранение фильтра вакансий после перехода между модулями")
    public void checkSavingFilterAfterGoingModule() {
        step("Ввести новые значения фильтра", () -> {
            vacancyPage.checkActiveFilterIcon(false)
                    .clickButtonFilter()
                    .setValue(NAME, vacancy.getName())
                    .setValue(CUSTOM_NAME, vacancy.getHrpac_vacancy_user_name())
                    .setSwitch(MY_VACANCY, true)
                    .clickButton("Применить");
            vacancyPage.checkActiveFilterIcon(true)
                    .getVacancyTable()
                    .checkListValues(VacancyTable.VacancyTableColumns.TITLE, listVacanciesByFilter);
        });
        page(MainNavigationSidebar.class)
                .goToModule(MainNavigationSidebar.MainModule.CANDIDATES);
        step("Проверить установленные значения", () -> {
            page(MainNavigationSidebar.class)
                    .goToModule(VacancyPage.class)
                    .getVacancyTable()
                    .checkListValues(VacancyTable.VacancyTableColumns.TITLE, listVacanciesByFilter);
            vacancyPage.checkActiveFilterIcon(true)
                    .clickButtonFilter()
                    .checkCurrentFieldValue(NAME, vacancy.getName())
                    .checkCurrentFieldValue(CUSTOM_NAME, vacancy.getHrpac_vacancy_user_name())
                    .checkSwitch(MY_VACANCY, true)
                    .checkButtonClickable("Сбросить", true);
        });
    }

    @Test
    @AllureId("25131")
    @DisplayName("ТК4. Сохранение фильтра вакансий после перелогина")
    public void checkSavingFilterAfterRelogin() {
        step("Ввести новые значения фильтра", () -> {
            vacancyPage.checkActiveFilterIcon(false)
                    .clickButtonFilter()
                    .setValue(NAME, vacancy.getName())
                    .setValue(CUSTOM_NAME, vacancy.getHrpac_vacancy_user_name())
                    .setSwitch(MY_VACANCY, true)
                    .clickButton("Применить");
            vacancyPage.checkActiveFilterIcon(true)
                    .getVacancyTable()
                    .checkListValues(VacancyTable.VacancyTableColumns.TITLE, listVacanciesByFilter);
        });
        page(MainNavigationSidebar.class).logOut();
        step("Проверить установленные значения", () -> {
            openPage(user, VacancyPage.class).getVacancyTable()
                    .checkListValues(VacancyTable.VacancyTableColumns.TITLE, listVacanciesByFilter);
            vacancyPage.checkActiveFilterIcon(true)
                    .clickButtonFilter()
                    .checkCurrentFieldValue(NAME, vacancy.getName())
                    .checkCurrentFieldValue(CUSTOM_NAME, vacancy.getHrpac_vacancy_user_name())
                    .checkSwitch(MY_VACANCY, true)
                    .checkButtonClickable("Сбросить", true);
        });
    }
}
