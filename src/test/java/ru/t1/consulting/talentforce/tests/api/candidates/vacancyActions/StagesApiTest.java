package ru.t1.consulting.talentforce.tests.api.candidates.vacancyActions;

import io.qameta.allure.AllureId;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Story;
import org.apache.poi.ss.formula.functions.T;
import org.assertj.core.api.SoftAssertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import ru.t1.consulting.talentforce.api.QueryParamsBuilder;
import ru.t1.consulting.talentforce.api.schema.data.DataItem;
import ru.t1.consulting.talentforce.api.schema.stages.PossibleStagesRespModel;
import ru.t1.consulting.talentforce.api.schema.stages.StageAttributesRespModel;
import ru.t1.consulting.talentforce.api.schema.vacancy.VacancyAttributesReqModel;
import ru.t1.consulting.talentforce.api.service.vacancy.VacancyRequestBuilder;
import ru.t1.consulting.talentforce.tests.api.candidates.CandidateApiTestBase;
import ru.t1.consulting.talentforce.utils.annotation.Api;
import ru.t1.consulting.talentforce.utils.extentions.ApiException;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static ru.t1.consulting.talentforce.TFProject.*;

@Api
@Epic("Кандидаты")
@Feature("Карточка кандидата")
@DisplayName("Действия с кандидатами по вакансиям")
@Story("Работа этапов вакансий")
public class StagesApiTest extends CandidateApiTestBase {
    private String stageId;

    @BeforeEach
    public void createTD() {
        vacancy = vacancyManager.createVacancyModel(sql.getUniqueNumber() + 1);
        vacancy.setAmount(1);
        VacancyAttributesReqModel vacancyRequest = VacancyRequestBuilder.createFullVacancyRequest(vacancy);

        vacancyId = vacancyApiManager.createVacancy(user, vacancyRequest).getId();
        candidateId = candidateApiManager.createCandidate(user, candidate).getId();
        attaching();
    }

    @Test
    @AllureId("53426")
    @DisplayName("Проверка получения всех этапов")
    void getAllStages() {
        Map<String, Object> queryParams = new QueryParamsBuilder().addPageSize(99).addPageNumber(1).generateParams();

        Map<String, StageAttributesRespModel> stages = vacancyApiManager.getStages(user, queryParams);
        List<String> stageNames = new ArrayList<>(stages.values()
                .stream()
                .filter(stageAttributesRespModel -> stageAttributesRespModel.getDeleted() == 0)
                .map(StageAttributesRespModel::getName)
                .toList());
        SoftAssertions softAssertions = new SoftAssertions();
        List<String> stageNamesDb = sql.getSQLSelectionStage().getAllStageNames();
        Collections.sort(stageNames);
        Collections.sort(stageNamesDb);
        softAssertions.assertThat(stageNames.size()).isEqualTo(stageNamesDb.size());
        softAssertions.assertThat(stageNames).containsAll(stageNamesDb);
        softAssertions.assertThat(stageNames.equals(stageNamesDb)).isTrue();
        softAssertions.assertAll();
    }

    @Test
    @AllureId("53460")
    @DisplayName("Проверка получения доступных для перевода этапов")
    void getPossibleStages() {
        Map<String, PossibleStagesRespModel> possibleStages = vacancyApiManager.getPossibleStages(user, candidateId, vacancyId);
        List<String> stageNames = possibleStages.entrySet()
                .stream()
                .distinct()
                .map(entry -> entry.getValue().getHrpacSelectionStageName())
                .toList();
        assertThat(stageNames).contains("Добавлен", "Телефонное интервью", "Резюме у Заказчика", "Тестовое задание",
                "Интервью с внут. зак.", "Резюме у внешнего Заказчика", "Оффер", "Медкомиссия",
                "Служба безопасности", "Сбор документов (анкета)", "Подготовка к выходу", "Принят", "Отказ");
    }

    @Test
    @AllureId("53475")
    @DisplayName("Проверка успешной смена этапов на вакансии")
    void positiveChangeStage() {
        stageId = getStageId("Интервью с внут. зак.");

        DataItem<T> changingStageMessage = candidateVacancyApi.changeStage(user, candidateId, vacancyId, stageId);
        assertThat(changingStageMessage.getMessage()).isNotNull();
        assertThat(changingStageMessage.getMessage()).isEqualTo("Кандидат '" + candidateId
                + "' по вакансии '" + vacancyId + "' успешно переведён на этап подбора '" + stageId + "'");
    }

    @Test
    @AllureId("53450")
    @DisplayName("Проверка неуспешной смены этапа на вакансии (минуя обязательные)")
    void negativeChangeStage() {
        stageId = getStageId("Оффер");

        ApiException ex = assertThrows(ApiException.class,
                () -> candidateVacancyApi.changeStage(user, candidateId, vacancyId, stageId)
        );
        assertThat(ex.getErrorModel().getDetail()).isNotNull();
        assertThat(ex.getErrorModel().getDetail()).isEqualTo("Нельзя перевести кандидата на указанный этап подбора.");
    }

    @Test
    @AllureId("53471")
    @DisplayName("Проверка неуспешной смены несуществующего этапа на вакансии")
    void negativeChangeNotExistStage() {
        ApiException ex = assertThrows(ApiException.class,
                () -> candidateVacancyApi.changeStage(user, candidateId, vacancyId, gtd.generateRowId())
        );
        assertThat(ex.getErrorModel().getDetail()).isNotNull();
        assertThat(ex.getErrorModel().getDetail()).isEqualTo("Некорректный этап подбора.");
    }

    @Test
    @AllureId("53484")
    @DisplayName("Проверка неуспешной смены этапа у несуществующего кандидата у вакансии")
    void negativeDetachingNoExistCandidate() {
        stageId = getStageId("Интервью с внут. зак.");

        ApiException ex = assertThrows(ApiException.class,
                () -> candidateVacancyApi.changeStage(user, gtd.generateRowId(), vacancyId, stageId)
        );
        assertThat(ex.getMessage()).isNotNull();
        assertThat(ex.getMessage()).contains("Candidate with this id was not found");
    }

    @Test
    @AllureId("53495")
    @DisplayName("Проверка неуспешной смены этапа у кандидата у несуществующей вакансии")
    void negativeDetachingNoExistVacancy() {
        stageId = getStageId("Интервью с внут. зак.");

        ApiException ex = assertThrows(ApiException.class,
                () -> candidateVacancyApi.changeStage(user, candidateId, gtd.generateRowId(), stageId)
        );
        assertThat(ex.getMessage()).isNotNull();
        assertThat(ex.getMessage()).contains("Vacancy with this id was not found");
    }
}
