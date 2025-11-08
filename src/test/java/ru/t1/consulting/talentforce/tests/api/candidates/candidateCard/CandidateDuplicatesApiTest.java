package ru.t1.consulting.talentforce.tests.api.candidates.candidateCard;

import io.qameta.allure.AllureId;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Story;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import ru.t1.consulting.talentforce.api.schema.candidate.CandidateAttributesReqModel;
import ru.t1.consulting.talentforce.api.schema.candidate.DuplicatesModel;
import ru.t1.consulting.talentforce.api.service.administration.Scheduler;
import ru.t1.consulting.talentforce.api.service.candidate.CandidateRequestBuilder;
import ru.t1.consulting.talentforce.db.model.CandidateModel;
import ru.t1.consulting.talentforce.tests.api.candidates.CandidateApiTestBase;
import ru.t1.consulting.talentforce.utils.annotation.Api;
import ru.t1.consulting.talentforce.utils.extentions.ApiException;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static ru.t1.consulting.talentforce.TFProject.candidateManager;
import static ru.t1.consulting.talentforce.TFProject.gtd;

@Api
@Epic("Кандидаты")
@Feature("Дедупликация")
@DisplayName("Дубли")
@Story("Получение дублей")
public class CandidateDuplicatesApiTest extends CandidateApiTestBase {

    private CandidateModel duplicateCandidate;
    private String duplicateId;

    @BeforeEach
    public void createDuplicates() {
        candidateId = candidateApiManager.createCandidate(user, candidate).getId();

        duplicateCandidate = candidateManager.createDuplicateForCandidate(user, candidate);
        duplicateId = duplicateCandidate.getId();
    }

    @AfterEach
    void deleteDuplicates() {
        if (duplicateId != null) {
            candidateApiManager.deleteCandidate(user, duplicateId);
        }
    }

    @Test
    @AllureId("53489")
    @DisplayName("Проверка получения дублей у кандидата")
    void positiveGetDuplicates() {
        new Scheduler(user).searchDuplicates();
        List<DuplicatesModel> duplicatesList = candidateApiManager.getDuplicates(user, candidateId, true);
        assertThat(duplicatesList.stream().anyMatch(duplicate -> duplicate.getId().equals(duplicateId))).isTrue();
    }

    @Test
    @AllureId("53465")
    @DisplayName("Проверка отсутствия дублей у кандидата")
    void getEmptyDuplicates() {
//        ApiException ex = assertThrows(ApiException.class, () -> {
        Object response = candidateApiManager.getDuplicates(user, candidateId, true);
        assertThat(response.toString()).contains("[]");
//        });
//        assertThat(ex.getStatusCode()).isEqualTo(200);
//        assertThat(ex.getMessage()).contains("Request was successful, but there is no result");
    }

    @Test
    @AllureId("53461")
    @DisplayName("Попытка получения дубликатов у несуществующего кандидата")
    void getNonExistingCandidate() {
        ApiException ex = assertThrows(ApiException.class, () ->
                candidateApiManager.getDuplicates(user, gtd.generateRowId(), true)
        );

        assertThat(ex.getStatusCode()).isEqualTo(400);
        assertThat(ex.getErrorModel().getDetail()).contains("Candidate with this id was not found");
    }

    @Test
    @AllureId("53441")
    @DisplayName("Проверка поиска дублей с некорректными параметрами поиска")
    void getDuplicatesWithInvalidParameters() {
        // Создаем кандидата
        candidateId = candidateApiManager.createCandidate(user, candidate).getId();

        // Проверяем поиск с некорректным ID
        ApiException ex = assertThrows(ApiException.class, () ->
                candidateApiManager.getDuplicates(user, "invalid-id", true)
        );
        assertThat(ex.getStatusCode()).isEqualTo(400);
        assertThat(ex.getErrorModel().getDetail()).contains("The option \"id\" with value \"invalid-id\" is invalid.");
    }

    @Test
    @AllureId("53469")
    @DisplayName("Проверка приоритетов полей при поиске дублей")
    void getDuplicatesFieldPriorityTest() {
        List<DuplicatesModel> duplicatesList = candidateApiManager.getDuplicates(user, candidateId, true);
        assertThat(duplicatesList.stream()
                .anyMatch(duplicate -> duplicate.getId().equals(duplicateId)))
                .isTrue();
    }

    @Test
    @AllureId("53451")
    @DisplayName("Проверка обновления дублей после изменения данных кандидата")
    void getDuplicatesAfterCandidateUpdate() {
        // Создаем второго кандидата
        duplicateCandidate = candidateManager.createCandidateModel();
        duplicateCandidate.setFirst_name(candidate.getFirst_name());
        duplicateCandidate.setLast_name(candidate.getLast_name());
        duplicateId = candidateApiManager.createCandidate(user, duplicateCandidate).getId();

        // Запускаем поиск дублей
        new Scheduler(user).searchDuplicates();

        // Проверяем, что дубли найдены
        List<DuplicatesModel> initialDuplicates = candidateApiManager.getDuplicates(user, candidateId, true);
        assertThat(initialDuplicates.stream()
                .anyMatch(duplicate -> duplicate.getId().equals(duplicateId)))
                .isTrue();

        // Обновляем данные первого кандидата
        candidate.setFirst_name("НовоеИмя");
        CandidateAttributesReqModel updated = CandidateRequestBuilder.createDefaultCandidateRequest(candidate);
        candidateApiManager.updateCandidate(user, updated, candidateId);

        // Запускаем поиск дублей снова
        new Scheduler(user).searchDuplicates();

        // Проверяем, что дубли больше не найдены
        List<DuplicatesModel> updatedDuplicates = candidateApiManager.getDuplicates(user, candidateId, true);
        assertThat(updatedDuplicates.stream()
                .anyMatch(duplicate -> duplicate.getId().equals(duplicateId)))
                .isFalse();
    }
}
