package ru.t1.consulting.talentforce.tests.ui.vacancies.vacancyList.filters;

import io.qameta.allure.*;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import ru.t1.consulting.talentforce.db.model.UserModel;
import ru.t1.consulting.talentforce.db.model.VacancyModel;
import ru.t1.consulting.talentforce.pages.vacancies.VacancyPage;
import ru.t1.consulting.talentforce.tests.BaseTest;
import ru.t1.consulting.talentforce.utils.annotation.Priority;
import ru.t1.consulting.talentforce.utils.annotation.PriorityLevel;
import ru.t1.consulting.talentforce.utils.annotation.Ui;
import ru.t1.consulting.talentforce.utils.extentions.UiTestExtension;

import java.util.List;

import static ru.t1.consulting.talentforce.pages.elements.modalwindows.FilterModalWindow.VacancyFiller.*;
import static ru.t1.consulting.talentforce.pages.elements.table.Table.TableAlert.VACANCY_FILTERS;
import static ru.t1.consulting.talentforce.pages.elements.table.VacancyTable.VacancyTableColumns.TITLE;
import static ru.t1.consulting.talentforce.steps.LoginSteps.openPage;
import static ru.t1.consulting.talentforce.testdata.SQL.SQL.HrpacModule.HRPAC_VACANCY;

@Ui
@Owner("slavrentev")
@TmsLink("HRCRM-4399")
@Priority(PriorityLevel.MEDIUM)
@Epic("Вакансии")
@Feature("Список вакансий")
@DisplayName("Фильтры")
@Story("Шаблон фильтра")
public class FilterTemplateTest extends BaseTest {

    private VacancyPage vacancyPage;
    private VacancyModel vacancy;
    private UserModel user;
    private String nameTemplate;
    private List<String> listResult;

    @BeforeEach
    @Step("Подготовка тестовых данных")
    public void setUp() {
        vacancy = vacancyManager.createVacancy();
        user = userManager.createUser(UiTestExtension.idRoleAutoRecruiter);
        nameTemplate = vacancy.getName();
        sql.createFilterTemplate(nameTemplate, HRPAC_VACANCY, user.getId());
        listResult = sql.getSQLVacancies().getListVacanciesByTwoFilter(NAME, vacancy.getName(), false, CUSTOM_NAME,
                vacancy.getHrpac_vacancy_user_name(), false, false);
        vacancyPage = openPage(user, VacancyPage.class).checkHeader();
    }

    @AfterEach
    @Step("Удаление тестовых данных")
    public void cleanUp() {
        vacancyManager.deleteVacancy(vacancy);
        sql.deleteFilterTemplate(user.getId());
        userManager.deleteUser(user);
    }

    @Test
    @AllureId("396")
    @DisplayName("ТК1. Создание шаблона")
    public void createFilterTemplate() {
        vacancyPage.checkActiveFilterIcon(false)
                .clickButtonFilter()
                .checkCurrentFieldValue(TEMPLATE, "")
                .setValue(NAME, vacancy.getName())
                .setValue(CUSTOM_NAME, vacancy.getHrpac_vacancy_user_name())
                .saveTemplate(nameTemplate, true)
                .checkCurrentFieldValue(TEMPLATE, nameTemplate)
                .checkCurrentFieldValue(NAME, vacancy.getName())
                .checkCurrentFieldValue(CUSTOM_NAME, vacancy.getHrpac_vacancy_user_name())
                .checkButtonClickable("Сбросить", true)
                .clickButton("Применить");
        vacancyPage.checkActiveFilterIcon(true)
                .getVacancyTable()
                .checkListValues(TITLE, listResult);
    }

    @Test
    @AllureId("1389")
    @DisplayName("ТК2. Редактирование шаблона")
    public void editFilterTemplate() {
        vacancyPage.checkActiveFilterIcon(false)
                .clickButtonFilter()
                .setValue(TEMPLATE, nameTemplate)
                .setValue(CUSTOM_NAME, "Перезаписать шаблон")
                .saveTemplate(nameTemplate, false)
                .checkCurrentFieldValue(TEMPLATE, nameTemplate)
                .checkCurrentFieldValue(CUSTOM_NAME, "Перезаписать шаблон")
                .setValue(CUSTOM_NAME, "Сохранить шаблон как новый")
                .saveTemplate("Новый шаблон", true)
                .checkCurrentFieldValue(TEMPLATE, "Новый шаблон")
                .checkCurrentFieldValue(CUSTOM_NAME, "Сохранить шаблон как новый");
    }

    @Test
    @AllureId("1388")
    @DisplayName("ТК3. Удаление шаблона")
    public void deleteFilterTemplate() {
        vacancyPage.checkActiveFilterIcon(false)
                .clickButtonFilter()
                .setValue(TEMPLATE, nameTemplate)
                .checkCurrentFieldValue(TEMPLATE, nameTemplate)
                .deleteTemplate(nameTemplate)
                .checkCurrentFieldValue(TEMPLATE, "");
    }

    @Test
    @AllureId("1387")
    @DisplayName("ТК4. Проверка сохранения состояния")
    public void checkSaveCondition() {
        vacancyPage.checkActiveFilterIcon(false)
                .clickButtonFilter()
                .setValue(TEMPLATE, nameTemplate)
                .checkButtonClickable("Сбросить", true)
                .clickButton("Применить");
        vacancyPage.checkActiveFilterIcon(true)
                .getVacancyTable()
                .checkTableAlert(VACANCY_FILTERS);
        vacancyPage.checkActiveFilterIcon(true)
                .clickButtonFilter()
                .checkCurrentFieldValue(TEMPLATE, nameTemplate)
                .checkCurrentFieldValue(CUSTOM_NAME, "Пользовательское наименование");
    }
}
