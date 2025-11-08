package ru.t1.consulting.talentforce.tests.api.candidates.candidateCard;

import io.qameta.allure.AllureId;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Story;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import ru.t1.consulting.talentforce.api.schema.candidate.response.CandidateAttributesRespModel;
import ru.t1.consulting.talentforce.api.schema.data.DataItem;
import ru.t1.consulting.talentforce.db.model.CandidateModel;
import ru.t1.consulting.talentforce.tests.api.candidates.CandidateApiTestBase;
import ru.t1.consulting.talentforce.utils.annotation.Api;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;

@Api
@Epic("Кандидаты")
@Feature("Карточка кандидата")
@DisplayName("Создание кандидата")
@Story("Валидация данных кандидата при создании")
public class CandidateValidationApiTest extends CandidateApiTestBase {

    @Test
    @AllureId("53448")
    @DisplayName("Попытка создания кандидата без обязательных полей")
    void createCandidateWithoutRequiredFields() {
        CandidateModel invalidCandidate = CandidateModel.builder()
                .last_name("Иванов")
                .middle_name("Иванович")
                .build();
        DataItem<CandidateAttributesRespModel> response = candidateApiManager.createCandidate(user, invalidCandidate);
        candidateId = response.getId();
        assertThat(response.getAttributes()).isNotNull();
        assertThat(response.getAttributes().getLastName()).isEqualTo("Иванов");
        assertThat(response.getAttributes().getMiddleName()).isEqualTo("Иванович");
    }

    @Test
    @AllureId("53496")
    @DisplayName("Попытка создания кандидата с превышением максимальной длины полей")
    void createCandidateWithExceededFieldLengths() {
        String longString = "a".repeat(101);
        CandidateModel invalidCandidate = CandidateModel.builder()
                .first_name(longString)
                .last_name(longString)
                .middle_name(longString)
                .hrpac_sources_id_c("1eaecbdc-8ddd-a57c-c2f9-633a89e5aa22")
                .build();
        assertThrows(Exception.class, () -> candidateApiManager.createCandidate(user, invalidCandidate));
    }

    @Test
    @AllureId("53477")
    @DisplayName("Попытка создания кандидата с невалидным значением gender")
    void createCandidateWithInvalidGender() {
        CandidateModel candidateWithInvalidGender = CandidateModel.builder()
                .first_name("Иван")
                .hrpac_sources_id_c("1eaecbdc-8ddd-a57c-c2f9-633a89e5aa22")
                .gender("INVALID_GENDER")
                .build();
        assertThrows(Exception.class, () -> candidateApiManager.createCandidate(user, candidateWithInvalidGender));
    }


    @Test
    @AllureId("53445")
    @DisplayName("Создание кандидата с минимально допустимой длиной строк")
    void createCandidateWithMinFieldLengths() {
        CandidateModel candidateWithMinLengths = CandidateModel.builder()
                .first_name("A")
                .last_name("B")
                .middle_name("C")
                .hrpac_sources_id_c("1")
                .build();

        DataItem<CandidateAttributesRespModel> response = candidateApiManager.createCandidate(user, candidateWithMinLengths);
        candidateId = response.getId();

        assertThat(response.getAttributes()).isNotNull();
        assertThat(response.getAttributes().getFirstName()).isEqualTo("A");
        assertThat(response.getAttributes().getLastName()).isEqualTo("B");
        assertThat(response.getAttributes().getMiddleName()).isEqualTo("C");
    }
}
