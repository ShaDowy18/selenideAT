package ru.t1.consulting.talentforce.tests.ui.vacancies.vacancyList.filters;

import io.qameta.allure.*;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import ru.t1.consulting.talentforce.api.service.administration.Recovery;
import ru.t1.consulting.talentforce.db.model.UserModel;
import ru.t1.consulting.talentforce.db.model.VacancyModel;
import ru.t1.consulting.talentforce.pages.elements.modalwindows.FilterModalWindow.VacancyFiller;
import ru.t1.consulting.talentforce.pages.vacancies.VacancyPage;
import ru.t1.consulting.talentforce.utils.annotation.Priority;
import ru.t1.consulting.talentforce.utils.annotation.PriorityLevel;
import ru.t1.consulting.talentforce.utils.annotation.Ui;
import ru.t1.consulting.talentforce.utils.extentions.UiTestExtension;

import java.util.List;
import java.util.stream.Collectors;

import static io.qameta.allure.Allure.step;
import static ru.t1.consulting.talentforce.TFProject.*;
import static ru.t1.consulting.talentforce.pages.elements.modalwindows.FilterModalWindow.Switcher.ARCHIVE;
import static ru.t1.consulting.talentforce.pages.elements.modalwindows.FilterModalWindow.Switcher.MY_VACANCY;
import static ru.t1.consulting.talentforce.pages.elements.table.Table.TableAlert.VACANCY_FILTERS;
import static ru.t1.consulting.talentforce.pages.elements.table.VacancyTable.VacancyTableColumns.TITLE;
import static ru.t1.consulting.talentforce.steps.LoginSteps.openPage;

@Ui
@TmsLink("HRCRM-4750")
@Owner("slavrentev")
@Priority(PriorityLevel.HIGH)
@Epic("Вакансии")
@Feature("Список вакансий")
@DisplayName("Фильтры")
@Story("Мои вакансии")
public class MyVacanciesTest {

    private UserModel admin;
    private UserModel user;
    private VacancyModel vacancyByRecruiter;
    private VacancyModel vacancyByNewUser;
    private int allVacancies;
    private List<String> myVacancies;
    private List<String> myArchiveVacancies;
    private VacancyPage vacancyPage;

    @BeforeEach
    @Step("Подготовка тестовых данных")
    public void setUp() {
        admin = userManager.createAdmin();
        user = userManager.createUser(UiTestExtension.idRoleAutoRecruiter);
        vacancyByRecruiter = vacancyManager.createVacancy();
        vacancyByNewUser = vacancyManager.createVacancy(user);
        allVacancies = sql.getSQLVacancies().getCountActiveVacancy();
        myVacancies = sql.getSQLVacancies()
                .getListVacanciesByFilter(VacancyFiller.RECRUITER, user.getId())
                .stream()
                .limit(25)
                .collect(Collectors.toList());
        myArchiveVacancies = sql.getSQLVacancies()
                .getListVacanciesByFilter(VacancyFiller.RECRUITER, user.getId(), true)
                .stream()
                .limit(25)
                .collect(Collectors.toList());
        new Recovery(admin).clearRedisCache();
        vacancyPage = openPage(user, VacancyPage.class)
                .checkHeader();
    }

    @AfterEach
    @Step("Удаление тестовых данных")
    public void cleanUp() {
        vacancyManager.deleteVacancy(vacancyByNewUser);
        vacancyManager.deleteVacancy(vacancyByRecruiter);
        userManager.deleteUser(user);
        userManager.deleteUser(admin);
    }

    @Test
    @AllureId("360")
    @DisplayName("ТК. Свитчер \"Только мои вакансии\"")
    public void showMyVacanciesCheckbox() {
        step("Проверка свитчера \"Только мои вакансии\"", () -> {
            vacancyPage.checkActiveFilterIcon(false)
                    .clickButtonFilter()
                    .setSwitch(MY_VACANCY, true)
                    .clickButton("Применить");
            vacancyPage.checkActiveFilterIcon(true)
                    .checkRecordCountVacancies(myVacancies.size())
                    .getVacancyTable()
                    .checkListValues(TITLE, myVacancies);
        });
        step("Проверка обоих свитчеров \"Архивные вакансии\" и \"Только мои вакансии\"", () -> {
            vacancyPage.clickButtonFilter()
                    .checkSwitch(MY_VACANCY, true)
                    .setSwitch(ARCHIVE, true)
                    .clickButton("Применить");
            vacancyPage.checkActiveFilterIcon(true)
                    .checkRecordCountVacancies(myArchiveVacancies.size())
                    .getVacancyTable()
                    .checkTableAlert(VACANCY_FILTERS);
        });
        step("Проверка сброса состояния свитчеров", () -> {
            vacancyPage.clickButtonFilter()
                    .checkSwitch(ARCHIVE, true)
                    .checkSwitch(MY_VACANCY, true)
                    .clickButton("Сбросить")
                    .clickButton("Применить");
            vacancyPage.checkActiveFilterIcon(false)
                    .clickButtonFilter();
        });
    }
}
