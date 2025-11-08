package ru.t1.consulting.talentforce.tests.ui.candidates.candidateCard.tabs;

import io.qameta.allure.*;
import org.junit.jupiter.api.*;
import ru.t1.consulting.talentforce.db.model.CandidateModel;
import ru.t1.consulting.talentforce.db.model.CandidateResumeModel;
import ru.t1.consulting.talentforce.db.model.UserModel;
import ru.t1.consulting.talentforce.pages.candidates.CandidateViewPage;
import ru.t1.consulting.talentforce.pages.candidates.CandidateViewPage.Tabs;
import ru.t1.consulting.talentforce.testdata.SQL.SQL;
import ru.t1.consulting.talentforce.tests.BaseTest;
import ru.t1.consulting.talentforce.utils.MoscowDateAndTimeConverter;
import ru.t1.consulting.talentforce.utils.annotation.Priority;
import ru.t1.consulting.talentforce.utils.annotation.PriorityLevel;
import ru.t1.consulting.talentforce.utils.annotation.Ui;
import ru.t1.consulting.talentforce.utils.extentions.UiTestExtension;

import java.util.ArrayList;
import java.util.List;

import static io.qameta.allure.Allure.step;
import static ru.t1.consulting.talentforce.pages.elements.tabs.candidates.ResumeTab.ResumeValues.*;
import static ru.t1.consulting.talentforce.steps.LoginSteps.openPage;


@Ui
@Owner("atsurupa")
@TmsLink("HRCRM-1669")
@Priority(PriorityLevel.MEDIUM)
@Epic("Кандидаты")
@Feature("Карточка кандидата")
@DisplayName("Вкладки")
@Story("Вкладка \"Резюме\"")
public class ResumeTabTest extends BaseTest {

    List<String> skills;
    private UserModel user;
    private CandidateModel candidate;
    private CandidateResumeModel resume;
    private String date;
    private String added;
    private String nameSource;

    @BeforeEach
    public void setUp() {
        step("Подготовка тестовых данных", () -> {
            user = userManager.createUser(UiTestExtension.idRoleAutoRecruiter);
            candidate = candidateManager.createCandidate(user);
            resume = sql.getSQLCandidates().getCandidateResume(candidate.getId());
            nameSource = sql.getSQLCandidates().getResumeSourceById(resume.getHrpac_sources_id());
            date = MoscowDateAndTimeConverter.formatDDMMYYYY();
            added = user.getLast_name();
            skills = sql.getSQLCandidates().getCandidateSkills(candidate.getId());
        });
    }

    @AfterEach
    public void clearTD() {
        userManager.deleteUser(user);
        candidateManager.deleteCandidate(candidate);
    }

    @Test
    @AllureId("540")
    @DisplayName("ТК1. Проверка отображения полей вкладки (У кандидата не указана ссылка на резюме)")
    public void candidateWithoutResumeLink() {
        step("Удаление ссылки на резюме у кандидата", () -> candidateManager.deleteResumeUrl(candidate.getId()));
        openPage(user, CandidateViewPage.class, candidate.getId())
                .goToTab(Tabs.RESUME)
                .getResumeTab()
                .checkDesiredPosition(candidate)
                .checkDesiredSalary(candidate)
                .checkField(ADDED, added)
                .checkField(RESUME_SOURCE, nameSource)
                .checkExperience(candidate)
                .checkKeySkills(skills)
                .checkAboutMe(candidate)
                .checkEducation()
                .checkTraining()
                .checkLanguages();
    }

    @Test
    @AllureId("607")
    @DisplayName("ТК2. Проверка отображения ссылки на резюме")
    public void candidateWithResumeLink() {
        openPage(user, CandidateViewPage.class, candidate.getId())
                .goToTab(Tabs.RESUME)
                .getResumeTab()
                .checkField(RESUME_SOURCE, nameSource)
                .checkField(RESUME_LINK, resume.getResume_url())
                .checkSourceResumeLink(resume.getResume_url().toLowerCase());
    }

    @Test
    @AllureId("2433")
    @DisplayName("ТК3. Проверка кнопки \"Открыть полный текст\"")
    public void fullResumeText() {
        openPage(user, CandidateViewPage.class, candidate.getId())
                .goToTab(Tabs.RESUME)
                .getResumeTab()
                .checkFullResumeTextButton(true)
                .clickViewFullTextResume();
    }

    @Test
    @AllureId("25172")
    @Tag("Smoke")
    @DisplayName("ТК4. Проверка табгруппы резюме")
    public void resumeTabGroup() {
        List<String> resumeList = new ArrayList<>(List.of("GlobalCareer"));
        step("Подготовка ТД", () -> {
            for (int i = 0; i < 10; i++) {
                SQL.NameId source = sql.getSourceCandidate();
                resumeList.add(0, source.getName());
                candidateManager.addResume(candidate.getId(), user.getId(), source.getId(), i);
            }
        });
        openPage(user, CandidateViewPage.class, candidate.getId())
                .goToTab(Tabs.RESUME)
                .getResumeTab()
                .checkResumeTabs(resumeList)
                .switchToOldestResume()
                .checkField(RESUME_SOURCE, "GlobalCareer");
    }
}
