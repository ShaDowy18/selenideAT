package ru.t1.consulting.talentforce.tests.api.candidates.candidateCard;

import io.qameta.allure.AllureId;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import ru.t1.consulting.talentforce.api.schema.candidate.CandidateAttributesReqModel;
import ru.t1.consulting.talentforce.api.schema.candidate.response.CandidateAttributesRespModel;
import ru.t1.consulting.talentforce.api.schema.data.DataItem;
import ru.t1.consulting.talentforce.tests.api.candidates.CandidateApiTestBase;
import ru.t1.consulting.talentforce.utils.annotation.Api;
import ru.t1.consulting.talentforce.utils.extentions.ApiException;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static ru.t1.consulting.talentforce.TFProject.gtd;

@Api
@Epic("Кандидаты")
@Feature("Карточка кандидата")
@DisplayName("Обновление информации о кандидате")
public class CandidateUpdateApiTest extends CandidateApiTestBase {


    @Test
    @AllureId("53476")
    @DisplayName("Обновление всех полей кандидата")
    void updateCandidateWithAllFields() {
        // Создаем кандидата с минимальными данными
        DataItem<CandidateAttributesRespModel> response = candidateApiManager.createCandidate(user, candidate);
        candidateId = response.getId();

        // Создаем модель для обновления
        CandidateAttributesReqModel updateModel = CandidateAttributesReqModel.builder()
                .lastName("Иванов")
                .firstName(candidate.getFirst_name())
                .middleName("Иванович")
                .birthDate(OffsetDateTime.of(LocalDate.of(1990, 1, 1), LocalTime.NOON, ZoneOffset.UTC))
                .gender("М")
                .hrpacCitiesIdC("1")
                .salary("100000")
                .currencyId("1")
                .incomeType("1")
                .experience("5")
                .resumeUrl("https://example.com/resume.pdf")
                .specialty("Java Developer")
                .nationality("РФ")
                .build();

        candidateApiManager.updateCandidate(user, updateModel, candidateId);

        // Получаем обновленного кандидата
        DataItem<CandidateAttributesRespModel> updatedCandidate = candidateApiManager.getCandidate(user, candidateId);
        CandidateAttributesRespModel attributes = updatedCandidate.getAttributes();

        assertAll(
                () -> assertThat(attributes.getLastName()).isEqualTo("Иванов"),
                () -> assertThat(attributes.getFirstName()).isEqualTo(candidate.getFirst_name()),
                () -> assertThat(attributes.getMiddleName()).isEqualTo("Иванович"),
                () -> assertThat(attributes.getBirthDate()).isEqualTo("1990-01-01"),
                () -> assertThat(attributes.getGender()).isEqualTo("М"),
                () -> assertThat(attributes.getHrpacCitiesIdC()).isEqualTo("1"),
                () -> assertThat(attributes.getSalary()).contains("100000"),
                () -> assertThat(attributes.getCurrencyId()).isEqualTo("1"),
                () -> assertThat(attributes.getIncomeType()).isEqualTo("1"),
                () -> assertThat(attributes.getExperience()).isEqualTo("5"),
                () -> assertThat(attributes.getResumeUrl()).isEqualTo("https://example.com/resume.pdf"),
                () -> assertThat(attributes.getSpecialty()).isEqualTo("Java Developer"),
                () -> assertThat(attributes.getNationality()).isEqualTo("РФ")
        );
    }

    @Test
    @AllureId("53434")
    @DisplayName("Обновление только обязательных полей кандидата")
    void updateCandidateWithRequiredFields() {
        // Создаем кандидата с минимальными данными
        DataItem<CandidateAttributesRespModel> response = candidateApiManager.createCandidate(user, candidate);
        candidateId = response.getId();

        // Создаем модель для обновления только обязательных полей
        CandidateAttributesReqModel updateModel = CandidateAttributesReqModel.builder()
                .firstName("Петр")
                .hrpacSourcesIdC("2")
                .build();

        candidateApiManager.updateCandidate(user, updateModel, candidateId);

        // Получаем обновленного кандидата
        DataItem<CandidateAttributesRespModel> updatedCandidate = candidateApiManager.getCandidate(user, candidateId);
        CandidateAttributesRespModel attributes = updatedCandidate.getAttributes();

        assertAll(
                () -> assertThat(attributes.getFirstName()).isEqualTo("Петр"),
                () -> assertThat(attributes.getHrpacSourcesIdC()).isEqualTo("2")
        );
    }

    @Test
    @AllureId("53468")
    @DisplayName("Попытка обновления несуществующего кандидата")
    void updateNonExistingCandidate() {

        // Создаем модель для обновления
        CandidateAttributesReqModel updateModel = CandidateAttributesReqModel.builder()
                .firstName("Новое имя")
                .build();
        ApiException ex = assertThrows(ApiException.class, () -> {
            candidateApiManager.updateCandidate(user, updateModel, gtd.generateRowId());
        });

        assertThat(ex.getStatusCode()).isEqualTo(400);
        assertThat(ex.getErrorModel().getDetail()).contains("not found");
    }

    @Test
    @AllureId("53478")
    @DisplayName("Попытка обновления с некорректным ID кандидата")
    void updateWrongIdCandidate() {

        // Создаем модель для обновления
        CandidateAttributesReqModel updateModel = CandidateAttributesReqModel.builder()
                .firstName("Новое имя")
                .build();
        ApiException ex = assertThrows(ApiException.class, () -> {
            candidateApiManager.updateCandidate(user, updateModel, "non-existing-id");
        });

        assertThat(ex.getStatusCode()).isEqualTo(400);
        assertThat(ex.getErrorModel().getDetail()).contains("invalid");
    }
}
