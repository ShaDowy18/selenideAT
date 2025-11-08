package ru.t1.consulting.talentforce.tests.ui.catalogs.selectionStagesTemplate;

import io.qameta.allure.*;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import ru.t1.consulting.talentforce.api.service.candidate.CandidateVacancyApi;
import ru.t1.consulting.talentforce.db.model.CandidateModel;
import ru.t1.consulting.talentforce.db.model.UserModel;
import ru.t1.consulting.talentforce.db.model.VacancyModel;
import ru.t1.consulting.talentforce.pages.administrationPanel.References.StageTemplatesEditViewPage;
import ru.t1.consulting.talentforce.pages.vacancies.VacancyViewPage;
import ru.t1.consulting.talentforce.testdata.entitiesManager.CandidateManager;
import ru.t1.consulting.talentforce.tests.BaseTest;
import ru.t1.consulting.talentforce.utils.annotation.Priority;
import ru.t1.consulting.talentforce.utils.annotation.PriorityLevel;
import ru.t1.consulting.talentforce.utils.annotation.Ui;
import ru.t1.consulting.talentforce.utils.extentions.UiTestExtension;

import java.util.stream.Stream;

import static io.qameta.allure.Allure.parameter;
import static io.qameta.allure.Allure.step;
import static org.junit.jupiter.api.Named.named;
import static ru.t1.consulting.talentforce.steps.LoginSteps.openPage;

@Ui
@TmsLink("HRCRM-1684")
@Priority(PriorityLevel.MEDIUM)
@Epic("Справочники")
@Feature("Шаблоны этапов подбора")
@DisplayName("Добавление этапов подбора")
public class AddSelectionStageToTemplateTest extends BaseTest {

    static private VacancyModel vacancy;
    private CandidateModel candidate;
    private UserModel user;
    private String stagesTemplateId;

    static Stream<Arguments> namedArguments() {
        return Stream.of(
                Arguments.of(named("Добавлен", CandidateManager.SelectionStage.ADDED)),
                Arguments.of(named("Отказ", CandidateManager.SelectionStage.REJECTION)),
                Arguments.of(named("Принят", CandidateManager.SelectionStage.APPROVED)),
                Arguments.of(named("Оффер", CandidateManager.SelectionStage.OFFER)),
                Arguments.of(named("Служба безопасности", CandidateManager.SelectionStage.SECURITY_SERVICE)),
                Arguments.of(named("Резюме у Заказчика", CandidateManager.SelectionStage.CUSTOMER_RESUME)),
                Arguments.of(named("Подготовка к выходу", CandidateManager.SelectionStage.EXIT_PREPARATION)),
                Arguments.of(named("Тестовое задание", CandidateManager.SelectionStage.TEST_TASK))
        );
    }

    @BeforeEach
    @Step("Подготовка тестовых данных")
    public void setUp() {
        user = userManager.createUser(UiTestExtension.idRoleAutoRecruiter);
        candidate = candidateManager.createCandidate();
        vacancy = vacancyManager.createVacancy();
        stagesTemplateId = vacancyManager.createStageTemplate("test_613");
        vacancyManager.setStageTemplate(vacancy.getId(), stagesTemplateId);
    }

    @AfterEach
    @Step("Удаление тестовых данных")
    public void cleanUp() {
        vacancyManager.deleteVacancyTemplate(vacancy.getHrpac_vacancy_user_name());
        userManager.deleteUser(user);
        candidateManager.deleteCandidate(candidate);
        vacancyManager.deleteVacancy(vacancy);
    }

    @ParameterizedTest(name = "Кандидат на этапе \"{0}\"")
    @AllureId("613")
    @MethodSource("namedArguments")
    @DisplayName("ТК. Добавление этапов в шаблон;")
    public void moveSelectionStageInStageTemplateTest(CandidateManager.SelectionStage stageName) {
        parameter("Этап", stageName.getName());
        step("Подготовка ТД, кандидат на этапе " + stageName.getName(), () -> {
            new CandidateVacancyApi(user).addCandidateToVacancy(candidate.getId(), vacancy.getId());
            candidateManager.setStage(candidate, vacancy, stageName);
        });
        step("Добавление одного этапа подбора", () -> {
            openPage(user, StageTemplatesEditViewPage.class, stagesTemplateId)
                    .addRandomStage(stagesTemplateId)
                    .clickSave();
            openPage(VacancyViewPage.class, vacancy.getId())
                    .openSelectionStagesPanel()
                    .checkCandidatesCountOnStage(stageName, 1);
        });

        step("Добавление нескольких этапов подбора", () -> {
            openPage(StageTemplatesEditViewPage.class, stagesTemplateId)
                    .addRandomStage(stagesTemplateId)
                    .addRandomStage(stagesTemplateId)
                    .addRandomStage(stagesTemplateId)
                    .clickSave();
            openPage(VacancyViewPage.class, vacancy.getId())
                    .openSelectionStagesPanel()
                    .checkCandidatesCountOnStage(stageName, 1);
        });
    }
}