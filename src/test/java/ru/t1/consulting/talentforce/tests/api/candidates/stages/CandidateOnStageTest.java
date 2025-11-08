package ru.t1.consulting.talentforce.tests.api.candidates.stages;

import io.qameta.allure.AllureId;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Story;
import org.junit.jupiter.api.*;
import ru.t1.consulting.talentforce.api.QueryParamsBuilder;
import ru.t1.consulting.talentforce.api.schema.candidate.response.SelectionStageAttributesRespModel;
import ru.t1.consulting.talentforce.api.schema.rolesPermissions.AccessToStagesPermission;
import ru.t1.consulting.talentforce.api.service.candidate.CandidateVacancyApi;
import ru.t1.consulting.talentforce.api.service.candidate.SelectionStageApiManager;
import ru.t1.consulting.talentforce.db.model.VacancyModel;
import ru.t1.consulting.talentforce.testdata.entitiesManager.CandidateManager;
import ru.t1.consulting.talentforce.tests.api.candidates.CandidateApiTestBase;
import ru.t1.consulting.talentforce.utils.annotation.Api;

import java.util.HashMap;
import java.util.Map;

import static ru.t1.consulting.talentforce.TFProject.candidateManager;
import static ru.t1.consulting.talentforce.TFProject.vacancyManager;

@Api
@Epic("Кандидаты")
@Feature("Карточка кандидата")
@DisplayName("Этапы подбора")
@Story("Заявка на выход нового сотрудника")
@Disabled
public class CandidateOnStageTest extends CandidateApiTestBase {

    private VacancyModel vacancy;

    @BeforeEach
    public void createTD() {
        vacancy = vacancyManager.createVacancy();
        new CandidateVacancyApi(user).addCandidateToVacancy(candidate.getId(), vacancy.getId());
        candidateManager.setStage(candidate, vacancy, CandidateManager.SelectionStage.OFFER);
    }

    @AfterEach
    public void cleanUp() {
        vacancyApiManager.deleteVacancy(user, vacancy.getId());
    }

    @Test
    @AllureId("53631")
    @DisplayName("")
    public void checkGetStageOnCandidate() {
        String stageId;
        stageId = AccessToStagesPermission.OFFER.getIdStage();
        Map<String, Object> queryParams;
        queryParams = new QueryParamsBuilder()
                .addFilter(QueryParamsBuilder.FilterOperator.AND)
                .addFilter("stage", QueryParamsBuilder.FilterConditionOperator.EQUALS, stageId)
                .addPageSize(4)
                .addPageNumber(1)
                .generateParams();

        Map<String, SelectionStageAttributesRespModel> vacancies = new HashMap<>();
        vacancies = new SelectionStageApiManager().getCandidateOnStage(user, queryParams);


        stageId = AccessToStagesPermission.ADDED.getIdStage();
        queryParams = new QueryParamsBuilder()
                .addFilter(QueryParamsBuilder.FilterOperator.AND)
                .addFilter("name", QueryParamsBuilder.FilterConditionOperator.EQUALS, stageId)
                .addPageSize(4)
                .addPageNumber(1)
                .generateParams();

        vacancies = new SelectionStageApiManager().getCandidateOnStage(user, queryParams);
//todo дописать проверки
    }
}