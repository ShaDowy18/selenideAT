package ru.t1.consulting.talentforce.tests.ui.vacancies.vacancyCard.attachCandidates;

import io.qameta.allure.*;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import ru.t1.consulting.talentforce.api.service.administration.Recovery;
import ru.t1.consulting.talentforce.db.model.CandidateModel;
import ru.t1.consulting.talentforce.db.model.UserModel;
import ru.t1.consulting.talentforce.db.model.VacancyModel;
import ru.t1.consulting.talentforce.pages.elements.tabs.vacancy.CandidatesListTab;
import ru.t1.consulting.talentforce.pages.vacancies.VacancyAttachmentPage;
import ru.t1.consulting.talentforce.pages.vacancies.VacancyViewPage;
import ru.t1.consulting.talentforce.testdata.entitiesManager.CandidateManager;
import ru.t1.consulting.talentforce.testdata.entitiesManager.VacancyManager;
import ru.t1.consulting.talentforce.utils.annotation.Priority;
import ru.t1.consulting.talentforce.utils.annotation.PriorityLevel;
import ru.t1.consulting.talentforce.utils.annotation.Ui;
import ru.t1.consulting.talentforce.utils.extentions.UiTestExtension;

import static com.codeborne.selenide.Selenide.page;
import static ru.t1.consulting.talentforce.TFProject.*;
import static ru.t1.consulting.talentforce.pages.elements.table.Table.SelectAllCheckbox.EMPTY;
import static ru.t1.consulting.talentforce.pages.elements.table.Table.SelectAllCheckbox.SELECTED_SOME;
import static ru.t1.consulting.talentforce.pages.vacancies.VacancyAttachmentPage.AttachmentButton.*;
import static ru.t1.consulting.talentforce.pages.vacancies.VacancyViewPage.VacancyButton.ATTACH_CANDIDATE_BUTTON;
import static ru.t1.consulting.talentforce.steps.LoginSteps.openPage;

@Ui
@Owner("slavrentev")
@TmsLink("HRCRM-4746")
@Priority(PriorityLevel.HIGH)
@Epic("Вакансии")
@Feature("Карточка вакансии")
@DisplayName("Прикрепление кандидатов")
@Story("Отображение информации")
public class AttachCandidateDisplayingInfoTest {

    private CandidateModel candidate;
    private UserModel user;
    private UserModel admin;
    private VacancyModel vacancy;
    private int maxEntries;

    @BeforeEach
    @Step("Подготовка тестовых данных")
    public void setUp() {
        admin = userManager.createAdmin();
        user = userManager.createUser(UiTestExtension.idRoleAutoRecruiter);
        candidate = CandidateManager.candidateManager.createCandidate();
        vacancy = VacancyManager.vacancyManager.createVacancy();
        maxEntries = 25;  //new ConfigurationSettings().getMaxEntries(); //todo заменить на получение через апи
        new Recovery(admin).clearRedisCache();
    }

    @AfterEach
    public void deleteTD() {
        userManager.deleteUser(admin);
        userManager.deleteUser(user);
        candidateManager.deleteCandidate(candidate);
        vacancyManager.deleteVacancy(vacancy);
    }

    @Test
    @AllureId("364")
    @DisplayName("ТК. Отображение информации в форме прикрепления")
    public void displayingInformationInPopUp() {
        openPage(user, VacancyViewPage.class, vacancy.getId())
                .clickButton(ATTACH_CANDIDATE_BUTTON, VacancyAttachmentPage.class)
                .checkBreadCrumbs("Вакансии", vacancy.getName(), "Прикрепление кандидатов")
                .checkButtonText(ATTACH_BUTTON, " Прикрепить ")
                .checkButton(ATTACH_BUTTON, false)
                .checkButton(CANCEL_BUTTON, true)
                .checkButtonByIcon(FILTER_BUTTON, true)
                .checkButtonByIcon(SORT_BUTTON, true)
                .checkInputSearch(true)
                .getCandidateTable()
                .checkSelectAllCheckbox(EMPTY);
        page(VacancyAttachmentPage.class)
                .getCandidateTable()
                .setCheckboxSelectAll(true)
                .checkSelectionAllRows(true);
        page(VacancyAttachmentPage.class)
                .checkButton(ATTACH_BUTTON, true)
                .checkButton(CANCEL_BUTTON, true)
                .checkCountCandidatesSelected(maxEntries)
                .getCandidateTable()
                .setCheckboxSelectAll(false)
                .checkSelectionAllRows(false);
        page(VacancyAttachmentPage.class)
                .checkButton(ATTACH_BUTTON, false)
                .checkButton(CANCEL_BUTTON, true)
                .getCandidateTable()
                .selectRow(candidate.getName())
                .checkRowSelected(true, candidate.getName())
                .checkSelectAllCheckbox(SELECTED_SOME);
        page(VacancyAttachmentPage.class).checkButton(ATTACH_BUTTON, true)
                .checkButton(CANCEL_BUTTON, true)
                .checkCountCandidatesSelected(1)
                .clickButton(ATTACH_BUTTON);
        page(VacancyViewPage.class)
//                .checkBreadCrumbs("Вакансии", vacancy.getName())
                .goToTab(CandidatesListTab.class)
                .getCandidateTable()
                .clickRow(candidate.getName());
        page(VacancyViewPage.class)
                .checkSplitScreen();
    }
}
