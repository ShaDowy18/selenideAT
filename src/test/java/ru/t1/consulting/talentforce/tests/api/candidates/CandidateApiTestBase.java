package ru.t1.consulting.talentforce.tests.api.candidates;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import ru.t1.consulting.talentforce.api.schema.stages.PossibleStagesRespModel;
import ru.t1.consulting.talentforce.api.service.candidate.CandidateApiManager;
import ru.t1.consulting.talentforce.api.service.candidate.CandidateVacancyApi;
import ru.t1.consulting.talentforce.api.service.candidate.DocumentsApi;
import ru.t1.consulting.talentforce.api.service.vacancy.VacancyApiManager;
import ru.t1.consulting.talentforce.db.model.CandidateModel;
import ru.t1.consulting.talentforce.db.model.UserModel;
import ru.t1.consulting.talentforce.db.model.VacancyModel;

import java.util.Map;

import static ru.t1.consulting.talentforce.TFProject.*;
import static ru.t1.consulting.talentforce.testdata.entitiesManager.VacancyManager.VacancyStatus.OPEN;
import static ru.t1.consulting.talentforce.utils.extentions.ApiTestExtension.idRoleAutoRecruiter;

public abstract class CandidateApiTestBase {
    protected static UserModel user;

    protected static CandidateApiManager candidateApiManager;
    protected static CandidateVacancyApi candidateVacancyApi;
    protected static DocumentsApi documentsApiManager;
    protected static VacancyApiManager vacancyApiManager;
    protected CandidateModel candidate;
    protected String candidateId;
    protected VacancyModel vacancy;
    protected String vacancyId;

    @BeforeAll
    public static void createUser() {
        user = userManager.createUser(idRoleAutoRecruiter);
        candidateApiManager = new CandidateApiManager();
        vacancyApiManager = new VacancyApiManager();
        candidateVacancyApi = new CandidateVacancyApi();
        documentsApiManager = new DocumentsApi();
    }

    @AfterAll
    static void deleteUser() {
        userManager.deleteUser(user);
    }

    @BeforeEach
    void setUp() {
        candidate = candidateManager.createCandidateModel();
    }

    @AfterEach
    void tearDown() {
        if (candidateId != null) {
            candidateManager.deleteCandidate(candidateId);
//            candidateApiManager.deleteCandidate(user, candidateId);
        }
        vacancyManager.deleteVacancy(vacancyId, false);
    }

    protected void attaching() {
        vacancyManager.updateVacancyStatusById(OPEN.getName(), vacancyId);
        candidateVacancyApi.addCandidateToVacancy(user, candidateId, vacancyId);
    }

    protected String getStageId(String stageName) {
        Map<String, PossibleStagesRespModel> possibleStages = vacancyApiManager.getPossibleStages(user, candidateId, vacancyId);
        return possibleStages.entrySet()
                .stream()
                .filter(entry -> entry.getValue().getHrpacSelectionStageName().equals(stageName))
                .map(Map.Entry::getKey)
                .findFirst()
                .orElseThrow();
    }
}

