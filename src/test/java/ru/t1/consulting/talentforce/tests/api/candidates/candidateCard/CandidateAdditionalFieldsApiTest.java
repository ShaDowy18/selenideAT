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

@Api
@Epic("Кандидаты")
@Feature("Карточка кандидата")
@DisplayName("Создание кандидата")
@Story("Создание кандидата с дополнительными полями")
public class CandidateAdditionalFieldsApiTest extends CandidateApiTestBase {

    @Test
    @AllureId("53479")
    @DisplayName("Создание кандидата с валидным значением gender")
    void createCandidateWithValidGender() {
        CandidateModel candidateWithGender = CandidateModel.builder()
                .first_name("Иван")
                .hrpac_sources_id_c("1eaecbdc-8ddd-a57c-c2f9-633a89e5aa22")
                .gender("MALE")
                .build();
        DataItem<CandidateAttributesRespModel> response = candidateApiManager.createCandidate(user, candidateWithGender);
        candidateId = response.getId();
        assertThat(response.getAttributes()).isNotNull();
        assertThat(response.getAttributes().getGender()).isEqualTo("MALE");
    }

    @Test
    @AllureId("53462")
    @DisplayName("Создание кандидата с валидным форматом nationality")
    void createCandidateWithValidNationality() {
        CandidateModel candidateWithNationality = CandidateModel.builder()
                .first_name("Иван")
                .hrpac_sources_id_c("1eaecbdc-8ddd-a57c-c2f9-633a89e5aa22")
                .nationality("^RUSSIA^,^BELARUS^")
                .build();
        DataItem<CandidateAttributesRespModel> response = candidateApiManager.createCandidate(user, candidateWithNationality);
        candidateId = response.getId();
        assertThat(response.getAttributes()).isNotNull();
        assertThat(response.getAttributes().getNationality()).isEqualTo("^RUSSIA^,^BELARUS^");
    }

    @Test
    @AllureId("53433")
    @DisplayName("Создание кандидата с валидным форматом income_type")
    void createCandidateWithValidIncomeType() {
        CandidateModel candidateWithIncomeType = CandidateModel.builder()
                .first_name("Иван")
                .hrpac_sources_id_c("1eaecbdc-8ddd-a57c-c2f9-633a89e5aa22")
                .income_type("net")
                .build();
        DataItem<CandidateAttributesRespModel> response = candidateApiManager.createCandidate(user, candidateWithIncomeType);
        candidateId = response.getId();
        assertThat(response.getAttributes()).isNotNull();
        assertThat(response.getAttributes().getIncomeType()).isEqualTo("net");
    }
}
