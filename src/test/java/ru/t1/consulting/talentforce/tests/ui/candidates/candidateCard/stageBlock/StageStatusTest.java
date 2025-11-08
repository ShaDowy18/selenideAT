package ru.t1.consulting.talentforce.tests.ui.candidates.candidateCard.stageBlock;

import io.qameta.allure.*;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import ru.t1.consulting.talentforce.api.service.candidate.CandidateVacancyApi;
import ru.t1.consulting.talentforce.db.model.CandidateModel;
import ru.t1.consulting.talentforce.db.model.UserModel;
import ru.t1.consulting.talentforce.db.model.VacancyModel;
import ru.t1.consulting.talentforce.pages.candidates.CandidateAttachmentPage;
import ru.t1.consulting.talentforce.pages.candidates.CandidateViewPage;
import ru.t1.consulting.talentforce.pages.elements.tabs.candidates.SelectionStageCandidateTab;
import ru.t1.consulting.talentforce.testdata.entitiesManager.CandidateManager;
import ru.t1.consulting.talentforce.tests.BaseTest;
import ru.t1.consulting.talentforce.utils.annotation.Priority;
import ru.t1.consulting.talentforce.utils.annotation.PriorityLevel;
import ru.t1.consulting.talentforce.utils.annotation.Ui;
import ru.t1.consulting.talentforce.utils.extentions.UiTestExtension;

import java.util.List;
import java.util.stream.Stream;

import static com.codeborne.selenide.Selenide.page;
import static io.qameta.allure.Allure.step;
import static org.junit.jupiter.api.Assertions.fail;
import static org.junit.jupiter.api.Named.named;
import static ru.t1.consulting.talentforce.steps.LoginSteps.openPage;
import static ru.t1.consulting.talentforce.testdata.entitiesManager.CandidateManager.SelectionStage.*;

@Ui
@Owner("slavrentev")
@TmsLink("HRCRM-13680")
@Priority(PriorityLevel.MEDIUM)
@Epic("Кандидаты")
@Feature("Карточка кандидата")
@DisplayName("Этапы подбора")
@Story("Статусы этапов")
public class StageStatusTest extends BaseTest {

    private UserModel user;
    private CandidateModel candidate;
    private VacancyModel vacancy;
    private VacancyModel vacancyNew;
    private CandidateViewPage candidateViewPage;

    private static Stream<Arguments> namedArguments() {
        return Stream.of(
                Arguments.of(named(PHONE_INTERVIEW.getName(), PHONE_INTERVIEW)),
                Arguments.of(named(CUSTOMER_RESUME.getName(), CUSTOMER_RESUME)),
                Arguments.of(named(INTERVIEW_INTERNAL_CUSTOMER.getName(), INTERVIEW_INTERNAL_CUSTOMER)),
                Arguments.of(named(APPROVED.getName(), APPROVED))
        );
    }

    @BeforeEach
    public void setUp() {
        user = userManager.createUser(UiTestExtension.idRoleAutoRecruiter);
        candidate = candidateManager.createCandidate();
        vacancy = vacancyManager.createVacancy();
        new CandidateVacancyApi(user).addCandidateToVacancy(candidate.getId(), vacancy.getId());
        candidateViewPage = openPage(user, CandidateViewPage.class, candidate.getId());
    }

    @AfterEach
    public void cleanUp() {
        userManager.deleteUser(user);
        candidateManager.deleteCandidate(candidate);
        vacancyManager.deleteVacancy(vacancy);
    }

    @Test
    @AllureId("26708")
    @DisplayName("ТК1. Проверка статуса этапа по умолчанию")
    public void checkDefaultStageStatus() {
        candidateViewPage
                .openSelectionStagesPanel()
                .openStagesOnVacancy(vacancy)
                .goToStage(CUSTOMER_RESUME, SelectionStageCandidateTab.StageBlock.class)
                .checkCurrentStatus(CUSTOMER_RESUME, "Не выбран");
    }

    @Test
    @AllureId("26707")
    @DisplayName("ТК2. Проверка затирания статуса при переходе назад")
    public void checkResetStatusWhenTransferBack() {
        candidateViewPage
                .openSelectionStagesPanel()
                .openStagesOnVacancy(vacancy)
                .goToStage(CUSTOMER_RESUME, SelectionStageCandidateTab.StageBlock.class)
                .selectStatus(CUSTOMER_RESUME, "Согласовано")
                .checkCurrentStatus(CUSTOMER_RESUME, "Согласовано")
                .goToStage(ADDED, SelectionStageCandidateTab.StageBlock.class)
                .checkCurrentStage(ADDED)
                .goToStage(CUSTOMER_RESUME, SelectionStageCandidateTab.StageBlock.class)
                .checkCurrentStatus(CUSTOMER_RESUME, "Отправлено на согласование");
    }

    @Test
    @AllureId("26709")
    @DisplayName("ТК3. Кандидат на этапе \"Принят\" в статусе \"Уволен\". Прикрепление к новой вакансии")
    public void candidateOnStageApproved() {
        step("Подготовка данных", () -> {
            vacancyNew = vacancyManager.createVacancy();
            candidateManager.setStage(candidate, vacancy, APPROVED);
        });
        candidateViewPage
                .openSelectionStagesPanel()
                .openStagesOnVacancy(vacancy)
                .selectStatus(APPROVED, "Уволен");
        candidateViewPage.clickOnButtonTakeOn()
                .inputVacancyName(vacancyNew.getHrpac_vacancy_user_name())
                .getVacancyTable()
                .selectRow(vacancyNew.getName());
        page(CandidateAttachmentPage.class)
                .clickAttachButton()
                .openSelectionStagesPanel()
                .checkVacancyStage(vacancyNew, ADDED);
    }

    @ParameterizedTest(name = " для этапа \"{0}\"")
    @AllureId("26710")
    @MethodSource("namedArguments")
    @DisplayName("ТК4. Проверка наличия статусов")
    public void checkStatusesPresence(CandidateManager.SelectionStage stage) {
        candidateManager.setStage(candidate, vacancy, stage);
        List<String> statuses = getStageStatuses(stage);
        candidateViewPage
                .openSelectionStagesPanel()
                .openStagesOnVacancy(vacancy)
                .checkAvailableStatuses(stage, statuses)
                .selectStatus(stage, statuses.get(0))
                .checkCurrentStatus(stage, statuses.get(0));
    }

    private List<String> getStageStatuses(CandidateManager.SelectionStage stage) {
        return switch (stage) {
            case PHONE_INTERVIEW -> List.of("Не дозвонился", "Проведено");
            case CUSTOMER_RESUME -> List.of("Отклонено", "Согласовано", "Отправлено на согласование");
            case INTERVIEW_INTERNAL_CUSTOMER -> List.of("Назначено", "Проведено", "Не удалось провести");
            case APPROVED -> List.of("Уволен");
            default -> fail("Для этапа " + stage.getName() + " нет статусов");
        };
    }
}