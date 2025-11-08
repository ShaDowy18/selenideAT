package ru.t1.consulting.talentforce.tests.ui.candidates.candidateCard.events;

import io.qameta.allure.*;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import ru.t1.consulting.talentforce.api.service.candidate.CandidateVacancyApi;
import ru.t1.consulting.talentforce.db.model.CandidateModel;
import ru.t1.consulting.talentforce.db.model.UserModel;
import ru.t1.consulting.talentforce.db.model.VacancyModel;
import ru.t1.consulting.talentforce.pages.candidates.CandidateViewPage;
import ru.t1.consulting.talentforce.pages.elements.modalwindows.candidates.EventEditModalWindow;
import ru.t1.consulting.talentforce.testdata.SQL.SQLVacancies;
import ru.t1.consulting.talentforce.tests.BaseTest;
import ru.t1.consulting.talentforce.utils.annotation.Priority;
import ru.t1.consulting.talentforce.utils.annotation.PriorityLevel;
import ru.t1.consulting.talentforce.utils.annotation.Ui;
import ru.t1.consulting.talentforce.utils.extentions.UiTestExtension;

import java.io.IOException;

import static com.codeborne.selenide.Selenide.page;
import static ru.t1.consulting.talentforce.pages.elements.modalwindows.candidates.EventEditModalWindow.NewEventField.VACANCY;
import static ru.t1.consulting.talentforce.steps.LoginSteps.openPage;
import static ru.t1.consulting.talentforce.testdata.SQL.SQLVacancies.Members.additional_assigned;
import static ru.t1.consulting.talentforce.testdata.SQL.SQLVacancies.Members.technical_experts;

@Ui
@TmsLink("HRCRM-10900")
@Owner("atsurupa")
@Priority(PriorityLevel.HIGH)
@Epic("Кандидаты")
@Feature("Карточка кандидата")
@DisplayName("События")
@Story("Создание встречи (календарь TF)")
public class EventMembersTest extends BaseTest {

    UserModel lineManager;
    UserModel technicalExperts;
    UserModel additionalAssigned;
    UserModel spectators;
    UserModel additionalManagers;
    private UserModel user;
    private UserModel recruiter;
    private VacancyModel vacancy;
    private CandidateModel candidate;

    @BeforeEach
    public void createTD() throws IOException {
        user = userManager.createUser(UiTestExtension.idRoleAutoRecruiter);
        recruiter = userManager.createUser(UiTestExtension.idRoleAutoRecruiter);
        candidate = candidateManager.createCandidate();
        vacancy = vacancyManager.createVacancy(recruiter);
        new CandidateVacancyApi(user).addCandidateToVacancy(candidate.getId(), vacancy.getId());
        lineManager = sql.getSQLUsers().getUserById("1");
        technicalExperts = sql.getSQLVacancies().getVacancyMember(vacancy, technical_experts);
        additionalAssigned = sql.getSQLVacancies().getVacancyMember(vacancy, additional_assigned);
        spectators = sql.getSQLVacancies().getVacancyMember(vacancy, SQLVacancies.Members.spectators);
        additionalManagers = sql.getSQLVacancies().getVacancyMember(vacancy, SQLVacancies.Members.additional_managers);
        openPage(user, CandidateViewPage.class, candidate.getId());
    }

    @AfterEach
    public void deleteTD() {
        userManager.deleteUser(user);
        candidateManager.deleteCandidate(candidate);
        vacancyManager.deleteVacancy(vacancy);
    }

    @Test
    @AllureId("692")
    @DisplayName("ТК4. Выбор вакансии при назначении встречи")
    public void eventMembers() {
        page(CandidateViewPage.class)
                .clickCreateMeeting()
                .fillField(VACANCY, vacancy.getName());
        page(EventEditModalWindow.class)
                .checkMember(user, true)
                .checkMember(recruiter, true)
                .checkMember(lineManager, sql.getSQLUsers().getEmailSet(lineManager))
                .checkMember(spectators, sql.getSQLUsers().getEmailSet(spectators))
                .checkMember(additionalManagers, sql.getSQLUsers().getEmailSet(additionalManagers));
    }
}
