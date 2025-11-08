package ru.t1.consulting.talentforce.tests.ui.homePage.widgetSavedTemplatesFilters;

import io.qameta.allure.*;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import ru.t1.consulting.talentforce.api.service.administration.Recovery;
import ru.t1.consulting.talentforce.db.model.CandidateModel;
import ru.t1.consulting.talentforce.db.model.UserModel;
import ru.t1.consulting.talentforce.db.model.VacancyModel;
import ru.t1.consulting.talentforce.pages.HomePage;
import ru.t1.consulting.talentforce.pages.candidates.CandidatePage;
import ru.t1.consulting.talentforce.pages.vacancies.VacancyPage;
import ru.t1.consulting.talentforce.testdata.SQL.SQL;
import ru.t1.consulting.talentforce.tests.BaseTest;
import ru.t1.consulting.talentforce.utils.annotation.Priority;
import ru.t1.consulting.talentforce.utils.annotation.PriorityLevel;
import ru.t1.consulting.talentforce.utils.annotation.Ui;
import ru.t1.consulting.talentforce.utils.extentions.UiTestExtension;

import java.time.LocalDateTime;
import java.util.List;

import static com.codeborne.selenide.Selenide.page;
import static io.qameta.allure.Allure.step;
import static ru.t1.consulting.talentforce.pages.elements.modalwindows.FilterModalWindow.Switcher.MY_VACANCY;
import static ru.t1.consulting.talentforce.pages.elements.modalwindows.FilterModalWindow.VacancyFiller.STATUS;
import static ru.t1.consulting.talentforce.pages.elements.modalwindows.FilterModalWindow.VacancyFiller.TAGS;
import static ru.t1.consulting.talentforce.pages.elements.table.CandidateTable.CandidateTableColumns.FULL_NAME;
import static ru.t1.consulting.talentforce.pages.elements.table.VacancyTable.VacancyTableColumns.TITLE;
import static ru.t1.consulting.talentforce.steps.LoginSteps.openPage;
import static ru.t1.consulting.talentforce.testdata.SQL.SQL.HrpacModule.HRPAC_CANDIDATES;
import static ru.t1.consulting.talentforce.testdata.SQL.SQL.HrpacModule.HRPAC_VACANCY;
import static ru.t1.consulting.talentforce.testdata.entitiesManager.VacancyManager.VacancyStatus.OPEN;

@Ui
@Owner("apavlovichev")
@TmsLink("HRCRM-10184")
@Priority(PriorityLevel.MEDIUM)
@Epic("Главная страница")
@Feature("Виджет \"Сохраненные шаблоны фильтров\"")
@DisplayName("Переход в список из виджета")
public class TransitionToListFromWidgetTest extends BaseTest {

    private CandidateModel candidate;
    private VacancyModel vacancy;
    private UserModel user;
    private List<String> vacancies;
    private List<String> candidates;

    @BeforeEach
    public void prepareTD() {
        user = userManager.createUser(UiTestExtension.idRoleAutoRecruiter);
        vacancy = vacancyManager.createVacancy(OPEN, user);
        candidate = candidateManager.createCandidate(user);
        String tagReserve = sql.getTagId("Резерв");
        candidateManager.addTag(candidate.getId(), tagReserve);

        sql.createFilterTemplateWithParam("Мои открытые вакансии", HRPAC_VACANCY,
                LocalDateTime.now(), user.getId(), SQL.SavedSearch.MY_OPENED_VACANCY);
        sql.createFilterTemplateByTag("Кадровый резерв", HRPAC_CANDIDATES,
                LocalDateTime.now(), user.getId(), tagReserve);

        String statusId = sql.getSQLVacancies().getIdStatusVacancy("Открыта");
        vacancies = sql.getSQLVacancies()
                .getListVacanciesByFilter(STATUS, statusId, user.getId(), true, false);
        candidates = sql.getSQLCandidates().getListOfCandidatesWithTag("Резерв");
        new Recovery(user).clearRedisCache();
    }

    @AfterEach
    public void afterEach() {
        userManager.deleteUser(user);
        candidateManager.deleteCandidate(candidate);
        vacancyManager.deleteVacancy(vacancy);
    }

    @Test
    @AllureId("919")
    @DisplayName("ТК. Переход в список из виджета")
    public void checkHidingPartitionsWhenAccessBlocking() {
        step("Проверка перехода к списку вакансий", () -> {
            openPage(user, HomePage.class)
                    .checkVisibleWidget("Сохраненные шаблоны фильтров")
                    .clickSavedSearchTemplate("Мои открытые вакансии", VacancyPage.class)
                    .clickButtonFilter()
                    .checkCurrentFieldValue(STATUS, "Открыта")
                    .checkSwitch(MY_VACANCY, true)
                    .closeWindow();
            page(VacancyPage.class)
                    .getVacancyTable()
                    .checkListValues(TITLE, vacancies);
        });
        step("Проверка перехода к списку кандидтов", () -> {
            openPage(HomePage.class)
                    .checkVisibleWidget("Сохраненные шаблоны фильтров")
                    .clickSavedSearchTemplate("Кадровый резерв", CandidatePage.class)
                    .clickButtonFilter()
                    .checkCurrentFieldValue(TAGS, "Резерв")
                    .closeWindow();
            page(CandidatePage.class)
                    .getCandidateTable()
                    .checkListValues(FULL_NAME, candidates);
        });

    }
}
