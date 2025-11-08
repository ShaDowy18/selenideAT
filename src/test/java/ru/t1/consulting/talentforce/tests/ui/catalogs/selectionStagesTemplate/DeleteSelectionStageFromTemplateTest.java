package ru.t1.consulting.talentforce.tests.ui.catalogs.selectionStagesTemplate;

import io.qameta.allure.AllureId;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.TmsLink;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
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
@TmsLink("HRCRM-1685")
@Priority(PriorityLevel.MEDIUM)
@Epic("Справочники")
@Feature("Шаблоны этапов подбора")
@DisplayName("Удаление этапов подбора")
public class DeleteSelectionStageFromTemplateTest extends BaseTest {

    static private VacancyModel vacancy;
    private static String stagesTemplateId;
    private static CandidateModel candidate;
    private static UserModel user;

    @BeforeAll
    public static void init() {
        user = userManager.createUser(UiTestExtension.idRoleAutoRecruiter);
        candidate = candidateManager.createCandidate();
        vacancy = vacancyManager.createVacancy();
        stagesTemplateId = vacancyManager.createStageTemplate("test_614");
        vacancyManager.setStageTemplate(vacancy.getId(), stagesTemplateId);
        new CandidateVacancyApi(user).addCandidateToVacancy(candidate.getId(), vacancy.getId());
    }

    @AfterAll
    public static void cleanUp() {
        vacancyManager.deleteVacancyTemplate(vacancy.getHrpac_vacancy_user_name());
        userManager.deleteUser(user);
        candidateManager.deleteCandidate(candidate);
        vacancyManager.deleteVacancy(vacancy);
    }


    static Stream<Arguments> namedArguments() {
        return Stream.of(
                Arguments.of(named("Добавлен", CandidateManager.SelectionStage.ADDED)),
                Arguments.of(named("Принят", CandidateManager.SelectionStage.APPROVED))
        );
    }

    @ParameterizedTest(name = "Кандидат на этапе \"{0}\"")
    @AllureId("614")
    @MethodSource("namedArguments")
    @DisplayName("ТК. Удаление этапов из шаблона;")
    public void deleteSelectionStageFromStageTemplate(CandidateManager.SelectionStage stageName) {
        parameter("Этап", stageName.getName());
        step("Подготовка ТД, кандидат на этапе " + stageName.getName(), () -> {
            candidateManager.setStage(candidate, vacancy, stageName);
        });
        step("Удаление одного этапа подбора", () -> {
            openPage(user, StageTemplatesEditViewPage.class, stagesTemplateId)
                    .deleteRandomStage(stagesTemplateId)
                    .clickSave();
            openPage(VacancyViewPage.class, vacancy.getId())
                    .openSelectionStagesPanel()
                    .checkCandidatesCountOnStage(stageName, 1);
        });

        step("Удаление нескольких этапов подбора", () -> {
            openPage(StageTemplatesEditViewPage.class, stagesTemplateId)
                    .deleteRandomStage(stagesTemplateId)
                    .deleteRandomStage(stagesTemplateId)
                    .deleteRandomStage(stagesTemplateId)
                    .clickSave();
            openPage(VacancyViewPage.class, vacancy.getId())
                    .openSelectionStagesPanel()
                    .checkCandidatesCountOnStage(stageName, 1);
        });
    }
}
