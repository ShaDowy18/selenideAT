package ru.t1.consulting.talentforce.tests.api.candidates.stages;

import io.qameta.allure.AllureId;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Story;
import org.junit.jupiter.api.*;
import ru.t1.consulting.talentforce.api.schema.candidate.response.CandidateAttributesRespModel;
import ru.t1.consulting.talentforce.api.schema.data.DataItem;
import ru.t1.consulting.talentforce.api.service.administration.coordination.Scenario;
import ru.t1.consulting.talentforce.api.service.candidate.CandidateVacancyApi;
import ru.t1.consulting.talentforce.api.service.coordination.CoordinationApiManager;
import ru.t1.consulting.talentforce.api.service.offer.OfferApiManager;
import ru.t1.consulting.talentforce.db.model.UserModel;
import ru.t1.consulting.talentforce.testdata.entitiesManager.CandidateManager;
import ru.t1.consulting.talentforce.testdata.entitiesManager.CoordinationScenarioManager;
import ru.t1.consulting.talentforce.tests.api.candidates.CandidateApiTestBase;
import ru.t1.consulting.talentforce.utils.annotation.Api;

import static org.assertj.core.api.Assertions.assertThat;
import static ru.t1.consulting.talentforce.TFProject.*;
import static ru.t1.consulting.talentforce.utils.extentions.UiTestExtension.idRoleAutoRecruiter;

@Api
@Epic("Кандидаты")
@Feature("Карточка кандидата")
@DisplayName("Этапы подбора")
@Story("Оффер")
public class CandidateOfferApiTest extends CandidateApiTestBase {


    private static UserModel recruiter;

    @BeforeAll
    public static void createScenario() {
        scenarioManager.inactiveMainCoordinationScenario(CoordinationScenarioManager.EntityType.OFFER);
        recruiter = userManager.createUser(idRoleAutoRecruiter);
        new Scenario(user).createScenarioOneStage("Автотестовый_Оффер",
                CoordinationScenarioManager.EntityType.OFFER, "Автотестовый первый этап",
                CoordinationScenarioManager.Operator.AND, 1, recruiter.getId());
    }

    @AfterAll
    public static void deleteScenario() {
        scenarioManager.activeMainCoordinationScenario(CoordinationScenarioManager.EntityType.OFFER);
        userManager.deleteUser(recruiter);
    }

    @BeforeEach
    public void createTD() {
        candidate = candidateManager.createCandidate(user);
        vacancy = vacancyManager.createVacancy();
        new CandidateVacancyApi(user).addCandidateToVacancy(candidate.getId(), vacancy.getId());
        candidateManager.setStage(candidate, vacancy, CandidateManager.SelectionStage.OFFER);
    }

    @AllureId("53609")
    @DisplayName("Получение оффера кандидата")
    void getOffer() {
        String coordinationId = new CoordinationApiManager(user).createOfferCoordination(candidate, vacancy, "60 000");
        new CoordinationApiManager(user).sendCoordination(coordinationId);
//        new CoordinationApiManager(recruiter).approve(coordinationId);
//        DataItem<CandidateAttributesRespModel> response = candidateApiManager.createCandidate(user, candidate);
//        candidateId = response.getId();
        //todo оффер появляется, если на UI кликнуть "Сохранить и скачать"
        String offer = new OfferApiManager().getOffer(user, vacancy.getId(), candidate.getId());

        assertThat(offer.equals("")).isTrue();
    }

    @Test
    @AllureId("53608")
    @DisplayName("Получение несуществующего оффера кандидата")
    void getNoOffer() {
        DataItem<CandidateAttributesRespModel> response = candidateApiManager.createCandidate(user, candidate);
        candidateId = response.getId();

        String offer = new OfferApiManager().getOffer(user, vacancy.getId(), candidate.getId());

        assertThat(offer.equals("\"Document not found\"")).isTrue();
    }
}