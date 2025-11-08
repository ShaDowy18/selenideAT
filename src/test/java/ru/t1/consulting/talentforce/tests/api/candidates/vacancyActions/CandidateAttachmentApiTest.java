package ru.t1.consulting.talentforce.tests.api.candidates.vacancyActions;

import io.qameta.allure.AllureId;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Story;
import org.apache.poi.ss.formula.functions.T;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import ru.t1.consulting.talentforce.api.schema.data.DataItem;
import ru.t1.consulting.talentforce.api.schema.vacancy.VacancyAttributesReqModel;
import ru.t1.consulting.talentforce.api.service.vacancy.VacancyRequestBuilder;
import ru.t1.consulting.talentforce.tests.api.candidates.CandidateApiTestBase;
import ru.t1.consulting.talentforce.utils.annotation.Api;
import ru.t1.consulting.talentforce.utils.extentions.ApiException;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static ru.t1.consulting.talentforce.TFProject.*;
import static ru.t1.consulting.talentforce.testdata.entitiesManager.VacancyManager.VacancyStatus.OPEN;

@Api
@Epic("Кандидаты")
@Feature("Карточка кандидата")
@DisplayName("Действия с кандидатами по вакансиям")
@Story("Прикрепление/открепление кандидата")
public class CandidateAttachmentApiTest extends CandidateApiTestBase {

    private String newVacancyId;

    @BeforeEach
    public void createTD() {
        vacancy = vacancyManager.createVacancyModel(sql.getUniqueNumber() + 1);
        vacancy.setAmount(1);
        VacancyAttributesReqModel vacancyRequest = VacancyRequestBuilder.createFullVacancyRequest(vacancy);

        vacancyId = vacancyApiManager.createVacancy(user, vacancyRequest).getId();
        newVacancyId = vacancyApiManager.createVacancy(user, vacancyRequest).getId();
        candidateId = candidateApiManager.createCandidate(user, candidate).getId();
    }

    @AfterEach
    public void cleanUp() {
        vacancyManager.deleteVacancy(newVacancyId, false);
//        vacancyApiManager.deleteVacancy(user, vacancyId);
//        vacancyApiManager.deleteVacancy(user, newVacancyId);
    }

    @Test
    @AllureId("53473")
    @DisplayName("Проверка прикрепления кандидата к вакансии")
    void positiveAttaching() {
        vacancyManager.updateVacancyStatusById(OPEN.getName(), vacancyId);
        DataItem<T> message = candidateVacancyApi.addCandidateToVacancy(user, candidateId, vacancyId);
        assertThat(message.getMessage()).isNotNull();
        assertThat(message.getMessage()).isEqualTo("Кандидат " + candidateId
                + " успешно прикреплён к вакансии " + vacancyId + ".");
    }

    @Test
    @AllureId("53464")
    @DisplayName("Проверка прикрепления кандидата к нескольким вакансиям")
    void positiveMultiAttaching() {
        attaching();
        vacancyManager.updateVacancyStatusById(OPEN.getName(), newVacancyId);
        DataItem<T> message = candidateVacancyApi.addCandidateToVacancy(user, candidateId, newVacancyId);
        assertThat(message.getMessage()).isNotNull();
        assertThat(message.getMessage()).isEqualTo("Кандидат " + candidateId
                + " успешно прикреплён к вакансии " + newVacancyId + ".");
    }

    @Test
    @AllureId("53457")
    @DisplayName("Проверка неудачного прикрепления кандидата к нескольким вакансиям")
    void negativeMultiAttaching() {
        attaching();
        String stageId = getStageId("Интервью с внут. зак.");

        DataItem<T> changingStageMessage = candidateVacancyApi.changeStage(user, candidateId, vacancyId, stageId);
        assertThat(changingStageMessage.getMessage()).isNotNull();
        assertThat(changingStageMessage.getMessage()).isEqualTo("Кандидат '" + candidateId
                + "' по вакансии '" + vacancyId + "' успешно переведён на этап подбора '" + stageId + "'");


        vacancyManager.updateVacancyStatusById(OPEN.getName(), newVacancyId);

        ApiException ex = assertThrows(ApiException.class, () ->
                candidateVacancyApi.addCandidateToVacancy(user, candidateId, newVacancyId)
        );
        assertThat(ex.getMessage()).isNotNull();
        assertThat(ex.getMessage()).contains("Вы не можете прикрепить кандидата " + candidate.getName() + ", он рассматривается на вакансию ");
        assertThat(ex.getMessage()).contains(vacancy.getName());
        assertThat(ex.getMessage()).contains("этап Интервью с внут. зак.");
    }

    @Test
    @AllureId("53474")
    @DisplayName("Проверка неудачного прикрепления кандидата к вакансии, статус отличен от \"Открыта\"")
    void negativeAttaching() {
        ApiException ex = assertThrows(ApiException.class, () ->
                candidateVacancyApi.addCandidateToVacancy(user, candidateId, vacancyId)
        );
        assertThat(ex.getMessage()).isNotNull();
        assertThat(ex.getMessage()).contains("Некорректный статус вакансии. Можно прикрепить к вакансии только в статусе 'Открыта'");
    }

    @Test
    @AllureId("53466")
    @DisplayName("Проверка неудачного повторного прикрепления кандидата к вакансии")
    void negativeRepeatedAttaching() {
        attaching();
        ApiException ex = assertThrows(ApiException.class, () ->
                candidateVacancyApi.addCandidateToVacancy(user, candidateId, vacancyId)
        );
        assertThat(ex.getMessage()).isNotNull();
        assertThat(ex.getMessage()).contains("Нельзя прикрепить кандидата к вакансии");
    }

    @Test
    @AllureId("53446")
    @DisplayName("Проверка неудачного прикрепления несуществующего кандидата к вакансии")
    void negativeAttachingNoExistCandidate() {
        attaching();
        ApiException ex = assertThrows(ApiException.class, () ->
                candidateVacancyApi.addCandidateToVacancy(user, gtd.generateRowId(), vacancyId)
        );
        assertThat(ex.getMessage()).isNotNull();
        assertThat(ex.getMessage()).contains("Candidate with this id was not found");
    }

    @Test
    @AllureId("53430")
    @DisplayName("Проверка неудачного прикрепления кандидата к несуществующей вакансии")
    void negativeAttachingNoExistVacancy() {
        attaching();
        ApiException ex = assertThrows(ApiException.class, () ->
                candidateVacancyApi.addCandidateToVacancy(user, candidateId, gtd.generateRowId())
        );
        assertThat(ex.getMessage()).isNotNull();
        assertThat(ex.getMessage()).contains("Vacancy with this id was not found");
    }

    @Test
    @AllureId("53483")
    @DisplayName("Проверка открепления кандидата к вакансии")
    void positiveDetaching() {
        attaching();
        DataItem<T> message = candidateVacancyApi.detachFromVacancy(user, candidateId, vacancyId);
        assertThat(message.getMessage()).isNotNull();
        assertThat(message.getMessage()).isEqualTo("Кандидат " + candidateId
                + " успешно откреплён от вакансии " + vacancyId + ".");
    }

    @Test
    @AllureId("53427")
    @DisplayName("Проверка неудачного открепления кандидата, который не прикреплен к вакансии")
    void negativeDetaching() {
        ApiException ex = assertThrows(ApiException.class, () ->
                candidateVacancyApi.detachFromVacancy(user, candidateId, newVacancyId)
        );
        //TODO Неинформативный ответ от сервиса
        assertThat(ex.getMessage()).isNotNull();
        assertThat(ex.getMessage()).contains("Candidate with this id was not found");
    }

    @Test
    @AllureId("53436")
    @DisplayName("Проверка неудачного открепления кандидата, находящегося на этапе")
    void negativeDetachingOnStage() {
        attaching();
        String stageId = getStageId("Интервью с внут. зак.");

        DataItem<T> changingStageMessage = candidateVacancyApi.changeStage(user, candidateId, vacancyId, stageId);
        assertThat(changingStageMessage.getMessage()).isNotNull();
        assertThat(changingStageMessage.getMessage()).isEqualTo("Кандидат '" + candidateId
                + "' по вакансии '" + vacancyId + "' успешно переведён на этап подбора '" + stageId + "'");

        ApiException ex = assertThrows(ApiException.class, () ->
                candidateVacancyApi.detachFromVacancy(user, candidateId, vacancyId)
        );
        assertThat(ex.getMessage()).isNotNull();
        assertThat(ex.getMessage()).contains("Нельзя открепить кандидата, находящегося на текущем этапе подбора по вакансии");
    }

    @Test
    @AllureId("53482")
    @DisplayName("Проверка неудачного открепления несуществующего кандидата от вакансии")
    void negativeDetachingNoExistCandidate() {
        attaching();
        ApiException ex = assertThrows(ApiException.class, () ->
                candidateVacancyApi.detachFromVacancy(user, gtd.generateRowId(), vacancyId)
        );
        assertThat(ex.getMessage()).isNotNull();
        assertThat(ex.getMessage()).contains("Candidate with this id was not found");
    }

    @Test
    @AllureId("53442")
    @DisplayName("Проверка неудачного открепления кандидата от несуществующей вакансии")
    void negativeDetachingNoExistVacancy() {
        attaching();
        ApiException ex = assertThrows(ApiException.class, () ->
                candidateVacancyApi.detachFromVacancy(user, candidateId, gtd.generateRowId())
        );
        assertThat(ex.getMessage()).isNotNull();
        assertThat(ex.getMessage()).contains("Vacancy with this id was not found");
    }
}
