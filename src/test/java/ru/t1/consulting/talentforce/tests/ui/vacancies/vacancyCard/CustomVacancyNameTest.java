package ru.t1.consulting.talentforce.tests.ui.vacancies.vacancyCard;

import io.qameta.allure.*;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import ru.t1.consulting.talentforce.db.model.UserModel;
import ru.t1.consulting.talentforce.db.model.VacancyModel;
import ru.t1.consulting.talentforce.pages.elements.table.VacancyTable;
import ru.t1.consulting.talentforce.pages.elements.tabs.vacancy.DescriptionTab;
import ru.t1.consulting.talentforce.pages.vacancies.VacancyEditPage;
import ru.t1.consulting.talentforce.pages.vacancies.VacancyEditPage.VacancyFormField;
import ru.t1.consulting.talentforce.pages.vacancies.VacancyPage;
import ru.t1.consulting.talentforce.pages.vacancies.VacancyViewPage;
import ru.t1.consulting.talentforce.utils.annotation.Priority;
import ru.t1.consulting.talentforce.utils.annotation.PriorityLevel;
import ru.t1.consulting.talentforce.utils.annotation.Ui;
import ru.t1.consulting.talentforce.utils.extentions.UiTestExtension;

import java.util.List;

import static ru.t1.consulting.talentforce.TFProject.*;
import static ru.t1.consulting.talentforce.pages.vacancies.VacancyEditPage.VacancyFormField.CUSTOM_NAME;
import static ru.t1.consulting.talentforce.steps.LoginSteps.openPage;

@Ui
@Owner("slavrentev")
@TmsLink("HRCRM-4742")
@Priority(PriorityLevel.HIGH)
@Epic("Вакансии")
@Feature("Карточка вакансии")
@DisplayName("Пользовательское наименование")
public class CustomVacancyNameTest {

    private final String userName = "Пользовательское наименование";
    private String title;
    private VacancyModel vacancy;
    private UserModel user;

    @BeforeEach
    @Step("Подготовка тестовых данных")
    public void setUp() {
        title = sql.getSQLVacancies().getRandomTitleVacancy().getName();
        vacancy = vacancyManager.createVacancy();
        user = userManager.createUser(UiTestExtension.idRoleAutoRecruiter);
    }

    @AfterEach
    @Step("Удаление тестовых данных")
    public void cleanUp() {
        userManager.deleteUser(user);
        vacancyManager.deleteVacancy(vacancy);
    }

    @Test
    @AllureId("368")
    @DisplayName("ТК1. Страница создания вакансии")
    public void addUserNameInVacancyCreationForm() {
        openPage(user, VacancyPage.class)
                .clickButtonCreateVacancy()
                .fillField(VacancyFormField.TITLE, title)
                .fillField(VacancyFormField.REASON, "Замена")
                .fillField(VacancyFormField.BUSINESS_UNIT, "Бизнес юнит A")
                .fillField(VacancyFormField.GRADE, "Грейд 1")
                .fillField(VacancyFormField.SALARY_MIN, "10")
                .fillField(VacancyFormField.SALARY_MAX, "100")
                .fillField(VacancyFormField.DEMANDS, "Отличный работник.")
                .fillField(VacancyFormField.RECRUITER, "Administrator Admin")
                .fillField(VacancyFormField.RESPONSIBILITIES, "Хорошо работать")
                .fillField(VacancyFormField.CUSTOM_NAME, userName)
                .fillField(VacancyFormField.STAGE_TEMPLATE, "Основной шаблон")
                .clickSave()
                .checkNameVacancy(title)
                .goToTab(DescriptionTab.class)
                .checkValue(DescriptionTab.DescriptionFields.CUSTOM_NAME, userName);
    }

    @Test
    @AllureId("889")
    @DisplayName("ТК2. Страница карточки вакансии")
    public void addUserNameInViewCard() {
        VacancyViewPage vacancyViewPage = openPage(user, VacancyViewPage.class, vacancy.getId());
        vacancyViewPage.goToTab(DescriptionTab.class)
                .inputCustomName(userName)
                .checkValue(DescriptionTab.DescriptionFields.CUSTOM_NAME, userName);
        vacancyViewPage
                .goToTab(DescriptionTab.class)
                .checkValue(DescriptionTab.DescriptionFields.CUSTOM_NAME, userName);
    }

    @Test
    @AllureId("890")
    @DisplayName("ТК3. Страница списка вакансий")
    public void addUserNameInVacancyList() {
        openPage(user, VacancyPage.class)
                .searchVacancyByName(vacancy.getHrpac_vacancy_user_name())
                .getVacancyTable()
                .checkListValues(VacancyTable.VacancyTableColumns.CUSTOM_NAME, List.of(vacancy.getHrpac_vacancy_user_name()))
                .inputUserName(vacancy, userName)
                .checkFieldValue(VacancyTable.VacancyTableColumns.CUSTOM_NAME, vacancy.getName(), userName);
        openPage(VacancyViewPage.class, vacancy.getId())
                .goToTab(DescriptionTab.class)
                .checkValue(DescriptionTab.DescriptionFields.CUSTOM_NAME, userName);
    }

    @Test
    @AllureId("888")
    @DisplayName("ТК4. Страница редактирования вакансии")
    public void addUserNameInEditViewForm() {
        openPage(user, VacancyEditPage.class, vacancy.getId())
                .fillField(CUSTOM_NAME, userName)
                .clickSave()
                .goToTab(DescriptionTab.class)
                .checkValue(DescriptionTab.DescriptionFields.CUSTOM_NAME, userName);
    }
}
