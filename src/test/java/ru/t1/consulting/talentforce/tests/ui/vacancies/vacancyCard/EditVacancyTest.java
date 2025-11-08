package ru.t1.consulting.talentforce.tests.ui.vacancies.vacancyCard;

import io.qameta.allure.*;
import org.junit.jupiter.api.*;
import ru.t1.consulting.talentforce.api.service.candidate.CandidateVacancyApi;
import ru.t1.consulting.talentforce.db.model.CandidateModel;
import ru.t1.consulting.talentforce.db.model.UserModel;
import ru.t1.consulting.talentforce.db.model.VacancyModel;
import ru.t1.consulting.talentforce.pages.elements.tabs.vacancy.DescriptionTab;
import ru.t1.consulting.talentforce.pages.elements.tabs.vacancy.DescriptionTab.DescriptionFields;
import ru.t1.consulting.talentforce.pages.vacancies.VacancyEditPage;
import ru.t1.consulting.talentforce.pages.vacancies.VacancyEditPage.VacancyFormField;
import ru.t1.consulting.talentforce.pages.vacancies.VacancyViewPage;
import ru.t1.consulting.talentforce.testdata.entitiesManager.VacancyManager.VacancyStatus;
import ru.t1.consulting.talentforce.tests.BaseTest;
import ru.t1.consulting.talentforce.utils.annotation.Assignee;
import ru.t1.consulting.talentforce.utils.annotation.Priority;
import ru.t1.consulting.talentforce.utils.annotation.PriorityLevel;
import ru.t1.consulting.talentforce.utils.annotation.Ui;
import ru.t1.consulting.talentforce.utils.extentions.UiTestExtension;

import static io.qameta.allure.Allure.step;
import static ru.t1.consulting.talentforce.pages.vacancies.VacancyEditPage.VacancyFormField.*;
import static ru.t1.consulting.talentforce.pages.vacancies.VacancyViewPage.VacancyButton.EDIT_BUTTON;
import static ru.t1.consulting.talentforce.steps.LoginSteps.openPage;

@Ui
@Assignee("slavrentev")
@TmsLink("HRCRM-1273")
@Priority(PriorityLevel.VERY_HIGH)
@Epic("Вакансии")
@Feature("Карточка вакансии")
@DisplayName("Редактирование вакансии")
public class EditVacancyTest extends BaseTest {

    private static CandidateModel candidate;
    private UserModel user;
    private UserModel admin;
    private VacancyModel vacancy;
    private String stageTemplate;
    private String newBusiness;
    private String newProject;
    private String newDepartment;
    private String newLocation;
    private String business;
    private String project;
    private String department;
    private String location;

    @BeforeAll
    public static void createCandidarde() {
        candidate = candidateManager.createCandidate();
    }

    @AfterAll
    public static void deleteCandidate() {
        candidateManager.deleteCandidate(candidate);
    }

    @BeforeEach
    @Step("Подготовка тестовых данных")
    public void setUp() {
        admin = userManager.createUser(UiTestExtension.idRoleAutoRecruiter);
        user = userManager.createUser(UiTestExtension.idRoleAutoRecruiter);
        vacancy = vacancyManager.createVacancy(user);
        stageTemplate = sql.getStageTemplateName(vacancy.getId());
        newBusiness = sql.getRandomBusinessUnit().getName();
        newProject = sql.getRandomProject().getName();
        newDepartment = sql.getSQLVacancies().getRandomDepartment().getName();
        newLocation = sql.getRandomCities().getName();

        business = sql.getSQLVacancies().getBusinessUnitVacancy(vacancy.getId());
        project = sql.getSQLVacancies().getVacancyProject(vacancy.getId());
        department = sql.getSQLVacancies().getDepartment(vacancy.getId());
        location = sql.getSQLVacancies().getLocationVacancy(vacancy.getId());

    }

    @AfterEach
    @Step("Удаление тестовых данных")
    public void cleanUp() {
        userManager.deleteUser(user);
        userManager.deleteUser(admin);
        vacancyManager.deleteVacancy(vacancy);
    }

    @Test
    @AllureId("2448")
    @DisplayName("ТК1. К вакансии не прикреплен ни один кандидат")
    public void vacancyEditFormWithoutAttachedCandidate() {
        openPage(user, VacancyViewPage.class, vacancy.getId())
                .checkStatus(VacancyStatus.OPEN, true)
                .clickButton(EDIT_BUTTON, VacancyEditPage.class)
                .checkBreadCrumbs("Вакансии", vacancy.getName(), "Редактирование")
                .checkAllFieldVacancy(vacancy)
                .checkFieldVisible(COUNT_START, false)
                .checkField(AUTHOR, user.getLast_name() + " " + user.getFirst_name(), false);
    }

    @Test
    @AllureId("2449")
    @DisplayName("ТК2. Форма редактирования вакансии. К вакансии прикреплен кандидат")
    public void vacancyEditFormWithAttachedCandidate() {
        step("Подготовка ТД: прикрепление кандидата к вакансии", () ->
                new CandidateVacancyApi(user).addCandidateToVacancy(candidate.getId(), vacancy.getId()));
        openPage(user, VacancyViewPage.class, vacancy.getId())
                .checkStatus(VacancyStatus.OPEN, true)
                .clickButton(EDIT_BUTTON, VacancyEditPage.class)
                .checkBreadCrumbs("Вакансии", vacancy.getName(), "Редактирование")
                .checkAllFieldVacancy(vacancy)
                .checkFieldVisible(COUNT_START, false)
                .checkField(STAGE_TEMPLATE, stageTemplate, false);
    }

    @Test
    @AllureId("599")
    @Tag("Smoke")
    @DisplayName("ТК3. Редактирование вакансии")
    public void editVacancy() {
        openPage(user, VacancyEditPage.class, vacancy.getId())
                .fillField(VacancyFormField.BUSINESS_UNIT, newBusiness)
                .fillField(VacancyFormField.PROJECT, newProject)
                .fillField(VacancyFormField.LOCATION, newLocation)
                .clickSave()
                .checkStatus(VacancyStatus.OPEN, true)
                .goToTab(DescriptionTab.class)
                .checkValue(DescriptionFields.BUSINESS_UNIT, newBusiness)
                .checkValue(DescriptionFields.PROJECT, newProject)
                .checkValue(DescriptionFields.LOCATION, newLocation);
    }

    @Test
    @AllureId("2450")
    @DisplayName("ТК4. Выход из редактирования на список вакансий (через навигацию)")
    public void exitVacancyEditPageToVacancyList() {
        openPage(user, VacancyEditPage.class, vacancy.getId())
                .fillField(VacancyFormField.BUSINESS_UNIT, newBusiness)
                .fillField(VacancyFormField.PROJECT, newProject)
                .fillField(VacancyFormField.DEPARTMENT, newDepartment)
                .fillField(VacancyFormField.LOCATION, newLocation)
                .goToVacancyList()
                .getVacancyTable()
                .goToVacancy(vacancy)
                .checkStatus(VacancyStatus.OPEN, true)
                .goToTab(DescriptionTab.class)
                .checkValue(DescriptionFields.BUSINESS_UNIT, business)
                .checkValue(DescriptionFields.DEPARTMENT, department)
                .checkValue(DescriptionFields.PROJECT, project)
                .checkValue(DescriptionFields.LOCATION, location);
    }

    @Test
    @AllureId("2451")
    @DisplayName("ТК5. Выход из редактирования на карточку вакансии (через навигацию)")
    public void exitVacancyEditPageToVacancyCard() {
        openPage(user, VacancyEditPage.class, vacancy.getId())
                .fillField(VacancyFormField.BUSINESS_UNIT, newBusiness)
                .fillField(VacancyFormField.PROJECT, newProject)
                .fillField(VacancyFormField.DEPARTMENT, newDepartment)
                .fillField(VacancyFormField.LOCATION, newLocation)
                .goToVacancyCard(vacancy.getName())
                .checkStatus(VacancyStatus.OPEN, true)
                .goToTab(DescriptionTab.class)
                .checkValue(DescriptionFields.BUSINESS_UNIT, business)
                .checkValue(DescriptionFields.DEPARTMENT, department)
                .checkValue(DescriptionFields.PROJECT, project)
                .checkValue(DescriptionFields.LOCATION, location);
    }
}
