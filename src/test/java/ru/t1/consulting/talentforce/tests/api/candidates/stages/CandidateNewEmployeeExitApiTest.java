package ru.t1.consulting.talentforce.tests.api.candidates.stages;

import io.qameta.allure.AllureId;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Story;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import ru.t1.consulting.talentforce.api.QueryParamsBuilder;
import ru.t1.consulting.talentforce.api.schema.application.ApplicationEmpExitAttributesRespModel;
import ru.t1.consulting.talentforce.api.schema.data.DataItem;
import ru.t1.consulting.talentforce.api.service.applications.ApplicationApiManager;
import ru.t1.consulting.talentforce.api.service.candidate.CandidateVacancyApi;
import ru.t1.consulting.talentforce.testdata.entitiesManager.CandidateManager;
import ru.t1.consulting.talentforce.tests.api.candidates.CandidateApiTestBase;
import ru.t1.consulting.talentforce.utils.annotation.Api;

import java.util.*;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static ru.t1.consulting.talentforce.TFProject.candidateManager;
import static ru.t1.consulting.talentforce.TFProject.vacancyManager;
import static ru.t1.consulting.talentforce.api.endpoint.Path.Modules.HRPAC_NEW_EPLOYEE_EXIT;

@Api
@Epic("Кандидаты")
@Feature("Карточка кандидата")
@DisplayName("Этапы подбора")
@Story("Заявка на выход нового сотрудника")
public class CandidateNewEmployeeExitApiTest extends CandidateApiTestBase {

    private String employeeExitId;

    @BeforeEach
    public void createTD() {
        candidate = candidateManager.createCandidate(user);
        vacancy = vacancyManager.createVacancy();
        new CandidateVacancyApi(user).addCandidateToVacancy(candidate.getId(), vacancy.getId());
        candidateManager.setStage(candidate, vacancy, CandidateManager.SelectionStage.EXIT_PREPARATION);
        new ApplicationApiManager(user).createRequestExitPreparation(candidate, vacancy);
        employeeExitId = candidateManager.getEmployeeExitId(candidate.getId(), vacancy.getId());
    }

    @Test
    @AllureId("53636")
    @DisplayName("Успешное получение заявки на выход кандидата")
    public void checkGetExitApplicationSuccess() {
        DataItem<ApplicationEmpExitAttributesRespModel> response = new ApplicationApiManager().getExitApplication(user, employeeExitId);

        assertThat(response).isNotNull();
        assertThat(response.getAttributes()).isNotNull();
        assertThat(response.getId()).isNotNull();
    }

    @Test
    @AllureId("53641")
    @DisplayName("Проверка полей заявки на выход кандидата")
    public void checkExitApplicationFields() {
        DataItem<ApplicationEmpExitAttributesRespModel> response = new ApplicationApiManager().getExitApplication(user, employeeExitId);

        assertThat(response.getAttributes().getFirstName()).isEqualTo(candidate.getFirst_name());
        assertThat(response.getAttributes().getLastName()).isEqualTo(candidate.getLast_name());
        assertThat(response.getAttributes().getMiddleName()).isEqualTo(candidate.getMiddle_name());
        assertThat(response.getAttributes().getVacancyId()).isEqualTo(vacancy.getId());
    }

    @Test
    @AllureId("53639")
    @DisplayName("Попытка получения заявки на выход для несуществующей вакансии")
    public void checkGetExitApplicationForNonExistentVacancy() {

        assertThrows(Exception.class, () -> new ApplicationApiManager().getExitApplication(user, "nonExistentId"));
    }

    @Test
    @AllureId("53619")
    @DisplayName("Проверка обязательных полей в ответе")
    public void checkRequiredFieldsInResponse() {
        DataItem<ApplicationEmpExitAttributesRespModel> response = new ApplicationApiManager().getExitApplication(user, employeeExitId);

        assertAll(
                () -> assertThat(response.getAttributes().getFirstName()).isNotEmpty(),
                () -> assertThat(response.getAttributes().getLastName()).isNotEmpty(),
                () -> assertThat(response.getAttributes().getBirthDate()).isNotNull()
        );
    }

    @Test
    @AllureId("53617")
    @DisplayName("Проверка получения всех заявок на выход")
    public void checkGetAllExitApplications() {
        Map<String, Object> queryParams = new HashMap<>();
        queryParams.put("filter[candidate_id]", List.of(candidate.getId()));

        Map<String, ApplicationEmpExitAttributesRespModel> response = new ApplicationApiManager().getExitApplications(user, queryParams);

        assertThat(response).isNotEmpty();
        assertThat(response).containsKey(candidate.getId());
    }

    @Test
    @AllureId("53623")
    @DisplayName("Проверка содержимого ответа заявки на выход")
    public void checkExitApplicationResponseContent() {
        DataItem<ApplicationEmpExitAttributesRespModel> response = new ApplicationApiManager().getExitApplication(user, employeeExitId);
        assertThat(response.getAttributes().getDescription()).isEqualTo("Заявка создана автоматически");
        assertThat(response.getAttributes().getLayoutForm()).isEqualTo("main_job");
    }

    @Test
    @AllureId("53630")
    @DisplayName("Проверка отсутствия дубликатов в заявках на выход")
    public void checkNoDuplicateExitApplications() {
        Map<String, Object> queryParams = new QueryParamsBuilder()
                .addPageSize(4)
                .addPageNumber(1)
//                .addFields(HRPAC_NEW_EPLOYEE_EXIT, "id")
                .generateParams();

        Map<String, ApplicationEmpExitAttributesRespModel> response = new ApplicationApiManager().getExitApplications(user, queryParams);
        Set<String> uniqueIds = new HashSet<>(response.keySet());
        assertThat(uniqueIds.size()).isEqualTo(response.size());
    }

    @Test
    @AllureId("53624")
    @DisplayName("Проверка списка заявок на выход у кандидата")
    public void checkListExitApplicationsOnCandidate() {
        Map<String, Object> queryParams = new QueryParamsBuilder()
                .addPageSize(4)
                .addPageNumber(1)
                .addFilter("candidate_id", QueryParamsBuilder.FilterConditionOperator.EQUALS, candidate.getId())
                .addFields(HRPAC_NEW_EPLOYEE_EXIT, "id")
                .generateParams();

        Map<String, ApplicationEmpExitAttributesRespModel> response = new ApplicationApiManager().getExitApplications(user, queryParams);
        Set<String> uniqueIds = new HashSet<>(response.keySet());
        assertThat(uniqueIds.size()).isEqualTo(response.size());
    }


    @Test
    @AllureId("53638")
    @DisplayName("Проверка формата даты в ответе")
    public void checkDateFormatInResponse() {
        DataItem<ApplicationEmpExitAttributesRespModel> response = new ApplicationApiManager().getExitApplication(user, employeeExitId);
        assertThat(response.getAttributes().getDateExit()).matches("\\d{2}-\\d{2}-\\d{4}");
    }
}
