package ru.t1.consulting.talentforce.tests.api.candidates.vacancyActions;

import io.qameta.allure.AllureId;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Story;
import org.apache.poi.ss.formula.functions.T;
import org.junit.jupiter.api.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import ru.t1.consulting.talentforce.api.QueryParamsBuilder;
import ru.t1.consulting.talentforce.api.endpoint.Path;
import ru.t1.consulting.talentforce.api.schema.data.DataItem;
import ru.t1.consulting.talentforce.api.schema.stages.StageAttributesRespModel;
import ru.t1.consulting.talentforce.api.schema.vacancy.VacancyAttributesReqModel;
import ru.t1.consulting.talentforce.api.service.vacancy.VacancyRequestBuilder;
import ru.t1.consulting.talentforce.tests.api.candidates.CandidateApiTestBase;
import ru.t1.consulting.talentforce.utils.annotation.Api;
import ru.t1.consulting.talentforce.utils.extentions.ApiException;

import java.util.*;
import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static ru.t1.consulting.talentforce.TFProject.*;


@Api
@Epic("Кандидаты")
@Feature("Карточка кандидата")
@DisplayName("Действия с кандидатами по вакансиям")
@Story("Работа статусов этапов")
public class StageStatusApiTest extends CandidateApiTestBase {

    private static Map<String, StageAttributesRespModel> stages;
    private static List<String> stageIds;

    static Stream<Arguments> provideStageStatusTestData() {
        return stageIds.stream()
                .map(id -> Arguments.of(id, sql.getSQLSelectionStage().getStatusIdsByStageId(id)));
    }

    @BeforeAll
    static void setup() {
        Map<String, Object> queryParams = new QueryParamsBuilder()
                .addPageSize(99)
                .addPageNumber(1)
                .addFilter("deleted", QueryParamsBuilder.FilterConditionOperator.EQUALS, "0")
                .addFields(Path.Modules.HRPAC_SELECTION_STAGE, "name,stage_statuses_ids")
                .generateParams();

        // Получение данных
        stages = vacancyApiManager.getStages(user, queryParams);
        stageIds = new ArrayList<>(stages.keySet());
    }

    @ParameterizedTest(name = "Проверка статусов для этапа {0}")
    @AllureId("53429")
    @MethodSource("provideStageStatusTestData")
    void checkStageStatuses(String id, List<String> expectedStatuses) {
        List<String> actualStatuses = getStageStatusIds(stages, id);
        assertThat(actualStatuses).containsExactlyInAnyOrderElementsOf(expectedStatuses);

    }

    private List<String> getStageStatusIds(
            Map<String, StageAttributesRespModel> stages,
            String stageId
    ) {
        return Optional.ofNullable(stages.get(stageId))
                .map(StageAttributesRespModel::getStageStatusesIds)
                .filter(list -> !list.isEmpty())
                .orElse(Collections.emptyList());
    }

    @Api
    @Nested
    @Epic("Кандидаты")
    @Feature("Карточка кандидата")
    @DisplayName("Действия с кандидатами по вакансиям")
    @Story("Работа статусов этапов")
    class ChangingStatusTest {
        private String stageId;
        private String statusId;

        @BeforeEach
        public void createTD() {
            vacancy = vacancyManager.createVacancyModel(sql.getUniqueNumber() + 1);
            vacancy.setAmount(1);
            VacancyAttributesReqModel vacancyRequest = VacancyRequestBuilder.createFullVacancyRequest(vacancy);

            vacancyId = vacancyApiManager.createVacancy(user, vacancyRequest).getId();
            candidateId = candidateApiManager.createCandidate(user, candidate).getId();

            attaching();
            stageId = getStageId("Интервью с внут. зак.");
            statusId = getStageStatusIds(stages, stageId).get(0);
        }

        @Test
        @AllureId("53480")
        @DisplayName("Проверка смены статуса")
        public void checkStatusChange() {
            candidateVacancyApi.changeStage(user, candidateId, vacancyId, stageId);
            DataItem<T> changingStatusMessage = candidateVacancyApi.changeStatus(user, candidateId, vacancyId, stageId, statusId);

            assertThat(changingStatusMessage.getMessage()).isNotNull();
            assertThat(changingStatusMessage.getMessage()).isEqualTo("Статус этапа подбора '" + stageId
                    + "' изменён на '" + statusId + "'");
        }

        @Test
        @AllureId("53454")
        @DisplayName("Проверка неуспешной смены статуса при несовпадении этапа и статуса")
        public void checkStatusChangeFail() {
            candidateVacancyApi.changeStage(user, candidateId, vacancyId, stageId);

            String finalStageId = getStageId("Оффер");
            ApiException ex = assertThrows(ApiException.class,
                    () -> candidateVacancyApi.changeStatus(user, candidateId, vacancyId, finalStageId, statusId)
            );

            assertThat(ex.getErrorModel()).isNotNull();
            assertThat(ex.getErrorModel().getStatus()).isEqualTo("400");
            assertThat(ex.getErrorModel().getDetail()).isEqualTo("Некорректный статус этапа подбора.");
        }

        @Test
        @AllureId("53480")
        @DisplayName("Проверка неуспешной смены статуса этапа у несуществующего кандидата")
        void negativeDetachingNoExistCandidate() {

            ApiException ex = assertThrows(ApiException.class,
                    () -> candidateVacancyApi.changeStatus(user, gtd.generateRowId(), vacancyId, stageId, statusId)
            );
            assertThat(ex.getMessage()).isNotNull();
            assertThat(ex.getMessage()).contains("Candidate with this id was not found");
        }

        @Test
        @AllureId("53490")
        @DisplayName("Проверка неуспешной смены этапа у кандидата у несуществующей вакансии")
        void negativeDetachingNoExistVacancy() {
            ApiException ex = assertThrows(ApiException.class,
                    () -> candidateVacancyApi.changeStatus(user, candidateId, gtd.generateRowId(), stageId, statusId)
            );
            assertThat(ex.getMessage()).isNotNull();
            assertThat(ex.getMessage()).contains("Vacancy with this id was not found");
        }

        @Test
        @AllureId("53491")
        @DisplayName("Проверка неуспешной смены статуса некорректного этапа")
        void negativeDetachingNoExistStage() {
            ApiException ex = assertThrows(ApiException.class,
                    () -> candidateVacancyApi.changeStatus(user, candidateId, vacancyId, gtd.generateRowId(), statusId)
            );

            assertThat(ex.getErrorModel()).isNotNull();
            assertThat(ex.getErrorModel().getStatus()).isEqualTo("400");
            assertThat(ex.getErrorModel().getDetail()).isEqualTo("Некорректный этап подбора.");
        }

        @Test
        @AllureId("53497")
        @DisplayName("Проверка неуспешной смены некорректного статуса этапа")
        void negativeDetachingNoExistStatus() {
            ApiException ex = assertThrows(ApiException.class,
                    () -> candidateVacancyApi.changeStatus(user, candidateId, vacancyId, stageId, gtd.generateRowId())
            );

            assertThat(ex.getErrorModel()).isNotNull();
            assertThat(ex.getErrorModel().getStatus()).isEqualTo("400");
            assertThat(ex.getErrorModel().getDetail()).isEqualTo("Некорректный статус этапа подбора.");
        }
    }
}

