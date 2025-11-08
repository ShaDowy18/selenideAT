package ru.t1.consulting.talentforce.api.service.candidate;

import ru.t1.consulting.talentforce.api.endpoint.Path;
import ru.t1.consulting.talentforce.api.endpoint.standart.ApiV8ModuleModuleName;
import ru.t1.consulting.talentforce.api.schema.candidate.response.SelectionStageAttributesRespModel;
import ru.t1.consulting.talentforce.db.model.UserModel;

import java.util.Map;

import static ru.t1.consulting.talentforce.api.endpoint.Path.Modules.HRPAC_SELECTION_STAGE_CANDIDATES_1;

public class SelectionStageApiManager extends Path {
    private final Path.Modules module = HRPAC_SELECTION_STAGE_CANDIDATES_1;

    public SelectionStageApiManager() {
        super("/index.php");
    }

    public Map<String, SelectionStageAttributesRespModel> getCandidateOnStage(UserModel user, Map<String, Object> queryParams) {
        return new ApiV8ModuleModuleName(module).getItems(user, SelectionStageAttributesRespModel.class, queryParams);
    }
}
