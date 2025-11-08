package ru.t1.consulting.talentforce.tests.api.candidates.candidateCard;

import io.qameta.allure.AllureId;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import ru.t1.consulting.talentforce.api.schema.candidate.response.CandidateAttributesRespModel;
import ru.t1.consulting.talentforce.api.schema.data.DataItem;
import ru.t1.consulting.talentforce.tests.api.candidates.CandidateApiTestBase;
import ru.t1.consulting.talentforce.utils.annotation.Api;
import ru.t1.consulting.talentforce.utils.extentions.ApiException;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static ru.t1.consulting.talentforce.TFProject.gtd;

@Api
@Epic("Кандидаты")
@Feature("Карточка кандидата")
@DisplayName("Получение информации о кандидате")
public class CandidateRetrievalApiTest extends CandidateApiTestBase {

    @Test
    @AllureId("53470")
    @DisplayName("Получение информации о существующем кандидате")
    void getExistingCandidate() {
        DataItem<CandidateAttributesRespModel> createdCandidate = candidateApiManager.createCandidate(user, candidate);
        candidateId = createdCandidate.getId();
        DataItem<CandidateAttributesRespModel> retrievedCandidate = candidateApiManager.getCandidate(user, candidateId);
        assertThat(retrievedCandidate.getAttributes()).isNotNull();
        assertThat(retrievedCandidate.getAttributes().getFirstName()).isEqualTo(candidate.getFirst_name());
        assertThat(retrievedCandidate.getAttributes().getLastName()).isEqualTo(candidate.getLast_name());
        assertThat(retrievedCandidate.getAttributes().getMiddleName()).isEqualTo(candidate.getMiddle_name());
        assertThat(retrievedCandidate.getAttributes().getHrpacSourcesIdC()).isEqualTo(candidate.getHrpac_sources_id_c());
    }

    @Test
    @AllureId("53493")
    @DisplayName("Попытка получения при некорректном id кандидата")
    void getWrongId() {
        ApiException ex = assertThrows(ApiException.class, () ->
                candidateApiManager.getCandidate(user, "non-existing-id")
        );

        assertThat(ex.getStatusCode()).isEqualTo(400);
        assertThat(ex.getErrorModel().getDetail()).contains("The option \"id\" with value \"non-existing-id\" is invalid.");
    }

    @Test
    @AllureId("53449")
    @DisplayName("Попытка получения несуществующего кандидата")
    void getNonExistingCandidate() {
        ApiException ex = assertThrows(ApiException.class, () ->
                candidateApiManager.getCandidate(user, gtd.generateRowId())
        );

        assertThat(ex.getStatusCode()).isEqualTo(400);
        assertThat(ex.getErrorModel().getDetail()).contains("not found");
    }
}
