package ru.t1.consulting.talentforce.tests.ui.candidates.candidateCard.attachingToVacancy;

import io.qameta.allure.*;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import ru.t1.consulting.talentforce.api.service.administration.Recovery;
import ru.t1.consulting.talentforce.db.model.CandidateModel;
import ru.t1.consulting.talentforce.db.model.UserModel;
import ru.t1.consulting.talentforce.db.model.VacancyModel;
import ru.t1.consulting.talentforce.pages.candidates.CandidateAttachmentPage;
import ru.t1.consulting.talentforce.pages.candidates.CandidateViewPage;
import ru.t1.consulting.talentforce.tests.BaseTest;
import ru.t1.consulting.talentforce.utils.annotation.Priority;
import ru.t1.consulting.talentforce.utils.annotation.PriorityLevel;
import ru.t1.consulting.talentforce.utils.annotation.Ui;
import ru.t1.consulting.talentforce.utils.extentions.UiTestExtension;

import java.util.List;

import static com.codeborne.selenide.Selenide.page;
import static ru.t1.consulting.talentforce.pages.elements.table.Table.SelectAllCheckbox.EMPTY;
import static ru.t1.consulting.talentforce.pages.elements.table.VacancyTable.VacancyTableColumns.*;
import static ru.t1.consulting.talentforce.steps.LoginSteps.openPage;

@Ui
@Owner("slavrentev")
@TmsLink("HRCRM-4753")
@Priority(PriorityLevel.HIGH)
@Epic("Кандидаты")
@Feature("Карточка кандидата")
@DisplayName("Прикрепление к вакансии")
@Story("Отображение информации в popup")
public class CandidateAttachingPageTest extends BaseTest {

    private final List<String> columns = List.of("", "Наименование", "Пользовательское наименование", "Статус", "Причина открытия вакансии",
            "Ключевые навыки", "Локация");
    private UserModel admin;
    private VacancyModel vacancy;
    private CandidateModel candidate;
    private UserModel user;
    private String status;
    private List<String> keySkills;
    private String location;

    @BeforeEach
    @Step("Подготовка тестовых данных")
    public void setUp() {
        admin = userManager.createAdmin();
        user = userManager.createUser(UiTestExtension.idRoleAutoRecruiter);
        vacancy = vacancyManager.createVacancy();
        candidate = candidateManager.createCandidate();
        status = sql.getSQLVacancies().getNameStatusVacancy(vacancy.getId());
        keySkills = sql.getSQLVacancies().getListKeySkillOnVacancy(vacancy.getId());
        location = sql.getSQLVacancies().getLocationVacancy(vacancy.getId());
        new Recovery(admin).clearRedisCache();
    }

    @AfterEach
    @Step("Удаление тестовых данных")
    public void cleanUp() {
        userManager.deleteUser(user);
        candidateManager.deleteCandidate(candidate);
        vacancyManager.deleteVacancy(vacancy);
        userManager.deleteUser(admin);
    }

    @Test
    @AllureId("357")
    @DisplayName("ТК1. Отображение информации на странице")
    public void candidateAttachingPage() {
        openPage(user, CandidateViewPage.class, candidate.getId())
                .clickOnButtonTakeOn()
                .checkBreadCrumbs("Кандидаты", candidate.getName(), "Прикрепление к вакансии")
                .checkFieldSearchByName()
                .checkVacancyTable()
                .checkAttachButton(false)
                .checkCancelButton(true)
                .checkFilterButton(true)
                .checkSortButton(true)
                .getVacancyTable()
                .checkClickableSettingColumnsButton(true)
                .checkSelectAllCheckbox(EMPTY)
                .setCheckboxSelectAll(true);
        page(CandidateAttachmentPage.class)
                .getVacancyTable()
                .checkSelectionAllVacancies(true)
                .clickSelectAll(false)
                .checkSelectionAllVacancies(false);
        page(CandidateAttachmentPage.class)
                .clickCancelButton()
                .checkCandidateFio(candidate.getName());
    }

    @Test
    @AllureId("1491")
    @DisplayName("ТК2. Отображение информации о вакансии")
    public void vacancyInfo() {
        openPage(user, CandidateViewPage.class, candidate.getId())
                .clickOnButtonTakeOn()
                .checkBreadCrumbs(candidate.getName())
                .getVacancyTable()
                .checkHeadings(columns)
                .checkFieldValue(TITLE, vacancy, vacancy.getName())
                .checkFieldValue(CUSTOM_NAME, vacancy, vacancy.getHrpac_vacancy_user_name())
                .checkFieldValue(STATUS, vacancy, status)
                .checkFieldValue(KEY_SKILLS, vacancy, keySkills.get(0))
                .checkFieldValue(LOCATION, vacancy, location);
    }
}
