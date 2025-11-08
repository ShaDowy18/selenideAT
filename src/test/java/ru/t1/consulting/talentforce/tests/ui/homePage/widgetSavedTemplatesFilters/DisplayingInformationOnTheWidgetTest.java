package ru.t1.consulting.talentforce.tests.ui.homePage.widgetSavedTemplatesFilters;

import io.qameta.allure.*;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import ru.t1.consulting.talentforce.db.model.UserModel;
import ru.t1.consulting.talentforce.pages.HomePage;
import ru.t1.consulting.talentforce.testdata.SQL.SQL;
import ru.t1.consulting.talentforce.tests.BaseTest;
import ru.t1.consulting.talentforce.utils.annotation.Priority;
import ru.t1.consulting.talentforce.utils.annotation.PriorityLevel;
import ru.t1.consulting.talentforce.utils.annotation.Ui;
import ru.t1.consulting.talentforce.utils.extentions.UiTestExtension;

import java.time.LocalDateTime;

import static io.qameta.allure.Allure.step;
import static ru.t1.consulting.talentforce.pages.HomePage.BlockNames.SAVED_FILTERS_CANDIDATES;
import static ru.t1.consulting.talentforce.pages.HomePage.BlockNames.SAVED_FILTERS_VACANCY;
import static ru.t1.consulting.talentforce.steps.LoginSteps.openPage;
import static ru.t1.consulting.talentforce.testdata.SQL.SQL.HrpacModule.HRPAC_CANDIDATES;
import static ru.t1.consulting.talentforce.testdata.SQL.SQL.HrpacModule.HRPAC_VACANCY;

@Ui
@Owner("apavlovichev")
@TmsLink("HRCRM-10184")
@Priority(PriorityLevel.MEDIUM)
@Epic("Главная страница")
@Feature("Виджет \"Сохраненные шаблоны фильтров\"")
@DisplayName("Отображение информации на виджете")
public class DisplayingInformationOnTheWidgetTest extends BaseTest {

    private UserModel user;

    @BeforeEach
    public void prepareTD() {
        user = userManager.createUser(UiTestExtension.idRoleAutoRecruiter);
        LocalDateTime dateModified = LocalDateTime.now().minusHours(3);
        for (int i = 0; i <= 5; i++) {
            sql.createFilterTemplateWithParam("Фильтр по вакансиям " + i, HRPAC_VACANCY,
                    dateModified.plusMinutes(i), user.getId(), SQL.SavedSearch.MY_OPENED_VACANCY);
        }
        for (int i = 0; i <= 5; i++) {
            sql.createFilterTemplateWithParam("Фильтр по кандидатам " + i, HRPAC_CANDIDATES,
                    dateModified.plusMinutes(i), user.getId(), SQL.SavedSearch.EIGHTEEN_YEARS_IS_OLD_CANDIDATES);
        }
    }

    @AfterEach
    public void afterEach() {
        userManager.deleteUser(user);
        sql.deleteFilterTemplate(user.getId());
    }

    @Test
    @AllureId("915")
    @DisplayName("ТК1. Отображение информации на виджете")
    public void checkHidingPartitionsWhenAccessBlocking() {
        HomePage homePage = openPage(user, HomePage.class)
                .checkVisibleWidget("Сохраненные шаблоны фильтров")
                .checkSavedSearchBlocks("Кандидаты", true)
                .checkSavedSearchBlocks("Вакансии", true);
        for (int i = 0; i <= 5; i++) {
            homePage.checkRecordsBlockOnSavedSearchWidget(SAVED_FILTERS_CANDIDATES, "Фильтр по кандидатам " + i);
        }
        for (int i = 0; i <= 5; i++) {
            homePage.checkRecordsBlockOnSavedSearchWidget(SAVED_FILTERS_VACANCY, "Фильтр по вакансиям " + i);
        }
    }

    @Test
    @AllureId("918")
    @DisplayName("ТК2. Отображение удаленных шаблонов фильтрации")
    public void displayingDeletedTemplates() {
        HomePage homePage = openPage(user, HomePage.class)
                .checkVisibleWidget("Сохраненные шаблоны фильтров")
                .checkSavedSearchBlocks("Кандидаты", true)
                .checkSavedSearchBlocks("Вакансии", true);
        for (int i = 0; i <= 5; i++) {
            homePage.checkRecordsBlockOnSavedSearchWidget(SAVED_FILTERS_CANDIDATES, "Фильтр по кандидатам " + i);
        }
        for (int i = 0; i <= 5; i++) {
            homePage.checkRecordsBlockOnSavedSearchWidget(SAVED_FILTERS_VACANCY, "Фильтр по вакансиям " + i);
        }
        step("Удаление шаблонов", () -> {
            sql.deleteFilterTemplateByName(user.getId(), "Фильтр по вакансиям 0");
            sql.deleteFilterTemplateByName(user.getId(), "Фильтр по кандидатам 0");
        });
        refreshPage();
        for (int i = 1; i <= 5; i++) {
            homePage.checkRecordsBlockOnSavedSearchWidget(SAVED_FILTERS_CANDIDATES, "Фильтр по кандидатам " + i);
        }
        for (int i = 1; i <= 5; i++) {
            homePage.checkRecordsBlockOnSavedSearchWidget(SAVED_FILTERS_VACANCY, "Фильтр по вакансиям " + i);
        }
        homePage.checkAbsenceRecord("Фильтр по вакансиям 0")
                .checkAbsenceRecord("Фильтр по кандидатам 0");

    }
}