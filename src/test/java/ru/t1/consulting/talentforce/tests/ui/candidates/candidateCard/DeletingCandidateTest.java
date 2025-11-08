package ru.t1.consulting.talentforce.tests.ui.candidates.candidateCard;

import io.qameta.allure.*;
import org.junit.jupiter.api.*;
import ru.t1.consulting.talentforce.api.service.candidate.CandidateVacancyApi;
import ru.t1.consulting.talentforce.db.model.CandidateModel;
import ru.t1.consulting.talentforce.db.model.UserModel;
import ru.t1.consulting.talentforce.db.model.VacancyModel;
import ru.t1.consulting.talentforce.pages.candidates.CandidatePage;
import ru.t1.consulting.talentforce.pages.candidates.CandidateViewPage;
import ru.t1.consulting.talentforce.pages.elements.Alert;
import ru.t1.consulting.talentforce.pages.elements.modalwindows.ModalWindow;
import ru.t1.consulting.talentforce.tests.BaseTest;
import ru.t1.consulting.talentforce.utils.annotation.Priority;
import ru.t1.consulting.talentforce.utils.annotation.PriorityLevel;
import ru.t1.consulting.talentforce.utils.annotation.Ui;
import ru.t1.consulting.talentforce.utils.extentions.UiTestExtension;

import static com.codeborne.selenide.Selenide.page;
import static io.qameta.allure.Allure.step;
import static ru.t1.consulting.talentforce.steps.LoginSteps.openPage;

@Ui
@Owner("atsurupa")
@TmsLink("HRCRM-1668")
@Priority(PriorityLevel.LOW)
@Epic("Кандидаты")
@Feature("Карточка кандидата")
@DisplayName("Удаление кандидата")
public class DeletingCandidateTest extends BaseTest {

    private UserModel user;
    private CandidateModel candidate;
    private VacancyModel vacancy;

    @BeforeEach
    public void prepareTD() {
        user = userManager.createUser(UiTestExtension.idRoleAutoRecruiter);
        candidate = candidateManager.createCandidate();
        vacancy = vacancyManager.createVacancy();
    }

    @AfterEach
    public void deleteTD() {
        userManager.deleteUser(user);
        candidateManager.deleteCandidate(candidate);
        vacancyManager.deleteVacancy(vacancy);
    }

    @Test
    @AllureId("606")
    @Tag("Smoke")
    @DisplayName("ТК1. Кандидат не привязан к вакансии")
    public void noLinkToVacancy() {
        openPage(user, CandidateViewPage.class, candidate.getId())
                .clickMenuItem()
                .selectActionInMenu("Удалить кандидата");
        new ModalWindow("Удалить кандидата")
                .clickOk();
        page(CandidatePage.class)
                .checkHeader()
                .checkCandidateTable(true);
        openPage(CandidateViewPage.class, candidate.getId());
        new Alert().checkText("Ошибка получения записи. Вероятно, эта запись не существует или удалена").checkStatus(false);
        page(CandidatePage.class)
                .checkHeader()
                .checkCandidateTable(true);
    }

    @Test
    @AllureId("556")
    @DisplayName("ТК2. Кандидат привязан к вакансии")
    public void thereIsLinkToVacancy() {
        step("Подготовка ТД", () ->
                new CandidateVacancyApi(user).addCandidateToVacancy(candidate.getId(), vacancy.getId()));
        openPage(user, CandidateViewPage.class, candidate.getId())
                .clickMenuItem()
                .checkActionVisibility("Удалить", false);
    }
}
