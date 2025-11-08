package ru.t1.consulting.talentforce.tests.ui.candidates.candidateCard.attachingToVacancy;

import io.qameta.allure.*;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import ru.t1.consulting.talentforce.db.model.CandidateModel;
import ru.t1.consulting.talentforce.db.model.UserModel;
import ru.t1.consulting.talentforce.db.model.VacancyModel;
import ru.t1.consulting.talentforce.pages.candidates.CandidateAttachmentPage;
import ru.t1.consulting.talentforce.pages.candidates.CandidateViewPage;
import ru.t1.consulting.talentforce.pages.elements.modalwindows.FilterModalWindow;
import ru.t1.consulting.talentforce.tests.BaseTest;
import ru.t1.consulting.talentforce.utils.annotation.Priority;
import ru.t1.consulting.talentforce.utils.annotation.PriorityLevel;
import ru.t1.consulting.talentforce.utils.annotation.Ui;
import ru.t1.consulting.talentforce.utils.extentions.UiTestExtension;

import java.util.List;
import java.util.stream.Collectors;

import static io.qameta.allure.Allure.step;
import static ru.t1.consulting.talentforce.pages.elements.modalwindows.FilterModalWindow.Switcher.MY_VACANCY;
import static ru.t1.consulting.talentforce.pages.elements.table.VacancyTable.VacancyTableColumns.TITLE;
import static ru.t1.consulting.talentforce.steps.LoginSteps.openPage;

@Ui
@Owner("slavrentev")
@TmsLink("HRCRM-4584")
@Priority(PriorityLevel.MEDIUM)
@Epic("Кандидаты")
@Feature("Карточка кандидата")
@DisplayName("Прикрепление к вакансии")
@Story("Фильтры")
public class MyVacancyTest extends BaseTest {

    private UserModel user;
    private CandidateAttachmentPage attachmentPage;
    private List<String> myVacancies;
    private List<String> allVacancies;
    private VacancyModel vacancyByRecruiter;
    private VacancyModel vacancyByNewUser;
    private CandidateModel candidate;

    @BeforeEach
    public void prepareTD() {
        user = userManager.createUser(UiTestExtension.idRoleAutoRecruiter);
        candidate = candidateManager.createCandidate();
        vacancyByRecruiter = vacancyManager.createVacancy();
        vacancyByNewUser = vacancyManager.createVacancy(user);
        myVacancies = sql.getSQLVacancies()
                .getListVacanciesByFilterInOpenStatus(FilterModalWindow.VacancyFiller.RECRUITER, user.getId())
                .stream()
                .limit(25)
                .collect(Collectors.toList());
        String statusID = sql.getSQLVacancies().getIdStatusVacancy("Открыта");
        allVacancies = sql.getSQLVacancies()
                .getListVacanciesByFilter(FilterModalWindow.VacancyFiller.STATUS, statusID);
        attachmentPage = openPage(user, CandidateViewPage.class, candidate.getId())
                .clickOnButtonTakeOn()
                .checkBreadCrumbs("Кандидаты", candidate.getName(), "Прикрепление к вакансии");
    }

    @AfterEach
    public void cleanUp() {
        userManager.deleteUser(user);
        candidateManager.deleteCandidate(candidate);
        vacancyManager.deleteVacancy(vacancyByRecruiter);
        vacancyManager.deleteVacancy(vacancyByNewUser);
    }


    @Test
    @AllureId("755")
    @DisplayName("ТК2. Свитчер \"Только мои вакансии\"")
    public void attachingToVacancyCheckSwitchMyVacancy() {
        step("Проверка свитчера \"Только мои вакансии\"", () -> {
            attachmentPage
                    .checkActiveFilterIcon(false)
                    .getVacancyTable();
            attachmentPage
                    .clickButtonFilter()
                    .setSwitch(MY_VACANCY, true)
                    .clickButton("Применить")
                    .checkVisible(false);
            attachmentPage
                    .checkActiveFilterIcon(true)
                    .getVacancyTable()
                    .checkListValues(TITLE, myVacancies);
        });
    }

}
