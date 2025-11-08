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

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;

@Api
@Epic("Кандидаты")
@Feature("Карточка кандидата")
@DisplayName("Создание кандидата")
@Story("Создание кандидата")
public class CandidateCreationApiTest extends CandidateApiTestBase {

    @Test
    @AllureId("53481")
    @DisplayName("Создание кандидата с валидными данными")
    void createCandidateWithValidData() {
        DataItem<CandidateAttributesRespModel> response = candidateApiManager.createCandidate(user, candidate);
        candidateId = response.getId();
        assertThat(response.getAttributes()).isNotNull();
        assertThat(response.getAttributes().getFirstName()).isEqualTo(candidate.getFirst_name());
        assertThat(response.getAttributes().getLastName()).isEqualTo(candidate.getLast_name());
        assertThat(response.getAttributes().getMiddleName()).isEqualTo(candidate.getMiddle_name());
        assertThat(response.getAttributes().getHrpacSourcesIdC()).isEqualTo(candidate.getHrpac_sources_id_c());
    }

    @Test
    @AllureId("53440")
    @DisplayName("Создание кандидата с минимальным набором обязательных полей")
    void createCandidateWithMinimalRequiredFields() {
        CandidateModel minimalCandidate = CandidateModel.builder()
                .first_name("Иван")
                .hrpac_sources_id_c("1eaecbdc-8ddd-a57c-c2f9-633a89e5aa22")
                .build();
        DataItem<CandidateAttributesRespModel> response = candidateApiManager.createCandidate(user, minimalCandidate);
        candidateId = response.getId();
        assertThat(response.getAttributes()).isNotNull();
        assertThat(response.getAttributes().getFirstName()).isEqualTo("Иван");
        assertThat(response.getAttributes().getHrpacSourcesIdC()).isEqualTo("1eaecbdc-8ddd-a57c-c2f9-633a89e5aa22");
    }

    @Test
    @AllureId("53452")
    @DisplayName("Создание кандидата с валидным форматом даты рождения")
    void createCandidateWithValidBirthDate() {
        CandidateModel candidateWithBirthDate = CandidateModel.builder()
                .first_name("Иван")
                .hrpac_sources_id_c("1eaecbdc-8ddd-a57c-c2f9-633a89e5aa22")
                .birth_date(java.sql.Date.valueOf(LocalDate.of(1990, 1, 1)))
                .build();
        DataItem<CandidateAttributesRespModel> response = candidateApiManager.createCandidate(user, candidateWithBirthDate);
        candidateId = response.getId();
        assertThat(response.getAttributes()).isNotNull();
        assertThat(response.getAttributes().getBirthDate()).isNotNull();
    }

    @Test
    @AllureId("53492")
    @DisplayName("Создание кандидата с валидным форматом зарплаты")
    void createCandidateWithValidSalary() {
        CandidateModel candidateWithSalary = CandidateModel.builder()
                .first_name("Иван")
                .hrpac_sources_id_c("1eaecbdc-8ddd-a57c-c2f9-633a89e5aa22")
                .salary(new BigDecimal("100000.00"))
                .currency_id("-99")
                .build();
        DataItem<CandidateAttributesRespModel> response = candidateApiManager.createCandidate(user, candidateWithSalary);
        candidateId = response.getId();
        assertThat(response.getAttributes()).isNotNull();
        assertThat(response.getAttributes().getSalary()).isEqualTo("100000.000000");
        assertThat(response.getAttributes().getCurrencyId()).isEqualTo("-99");
    }

    @Test
    @AllureId("53437")
    @DisplayName("Создание кандидата с валидным форматом URL резюме")
    void createCandidateWithValidResumeUrl() {
        CandidateModel candidateWithResumeUrl = CandidateModel.builder()
                .first_name("Иван")
                .hrpac_sources_id_c("1eaecbdc-8ddd-a57c-c2f9-633a89e5aa22")
                .resume_url("https://hh.ru/resume/77?hhtm")
                .build();
        DataItem<CandidateAttributesRespModel> response = candidateApiManager.createCandidate(user, candidateWithResumeUrl);
        candidateId = response.getId();
        assertThat(response.getAttributes()).isNotNull();
        assertThat(response.getAttributes().getResumeUrl()).isEqualTo("https://hh.ru/resume/77?hhtm");
    }

    @Test
    @AllureId("53458")
    @DisplayName("Создание кандидата с валидным значением self_response")
    void createCandidateWithValidSelfResponse() {
        CandidateModel candidateWithSelfResponse = CandidateModel.builder()
                .first_name("Иван")
                .hrpac_sources_id_c("1eaecbdc-8ddd-a57c-c2f9-633a89e5aa22")
                .self_response(true)
                .build();
        DataItem<CandidateAttributesRespModel> response = candidateApiManager.createCandidate(user, candidateWithSelfResponse);
        candidateId = response.getId();
        assertThat(response.getAttributes()).isNotNull();
        assertThat(response.getAttributes().getSelfResponse()).isEqualTo("1");
    }
}
