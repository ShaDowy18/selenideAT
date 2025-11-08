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
@DisplayName("Удаление кандидата")
public class CandidateDeletionApiTest extends CandidateApiTestBase {

    @Test
    @AllureId("53453")
    @DisplayName("Удаление существующего кандидата")
    void deleteExistingCandidate() {
        DataItem<CandidateAttributesRespModel> createdCandidate = candidateApiManager.createCandidate(user, candidate);
        candidateId = createdCandidate.getId();
        candidateApiManager.deleteCandidate(user, candidateId);
        candidateId = null;

        ApiException ex = assertThrows(ApiException.class, () ->
                candidateApiManager.getCandidate(user, gtd.generateRowId())
        );

        assertThat(ex.getStatusCode()).isEqualTo(400);
        assertThat(ex.getErrorModel().getDetail()).contains("not found");
    }

    @Test
    @AllureId("53487")
    @DisplayName("Попытка удаления несуществующего кандидата")
    void deleteNonExistingCandidate() {
        ApiException ex = assertThrows(ApiException.class, () -> {
            candidateApiManager.deleteCandidate(user, gtd.generateRowId());
        });

        assertThat(ex.getStatusCode()).isEqualTo(400);
        assertThat(ex.getErrorModel().getDetail()).contains("not found");
    }

    @Test
    @AllureId("53463")
    @DisplayName("Попытка удаления с некорректным ID кандидата")
    void deleteWrongIdCandidate() {
        ApiException ex = assertThrows(ApiException.class, () -> {
            candidateApiManager.deleteCandidate(user, "non-existing-id");
        });

        assertThat(ex.getStatusCode()).isEqualTo(400);
        assertThat(ex.getErrorModel().getDetail()).contains("invalid");
    }
}

