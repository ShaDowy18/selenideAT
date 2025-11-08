package ru.t1.consulting.talentforce.api.service.requests;

import ru.t1.consulting.talentforce.api.schema.coordination.request.VacancyRequestModel;
import ru.t1.consulting.talentforce.api.schema.coordinationReq.CoordinationAttributesReqModel;

public class RequestsRequestBuilder {

    public static CoordinationAttributesReqModel createDefaultRequest(String scenarioId) {
        return CoordinationAttributesReqModel.builder()
                .publication(1)
                .hrpacCoordinationScenariosId(scenarioId)
                .build();
    }

    public static CoordinationAttributesReqModel createDefaultRequest(String scenarioId, VacancyRequestModel vacancy) {
        return CoordinationAttributesReqModel.builder()
                .publication(1)
                .hrpacCoordinationScenariosId(scenarioId)
                .nameId(vacancy.getNameId())
                .demands(vacancy.getDemands())
                .stageTemplatesId(vacancy.getStageTemplatesId())
                .reasonForOpeningId(vacancy.getReasonForOpeningId())
                .amount(vacancy.getAmount())
                .build();
    }
}